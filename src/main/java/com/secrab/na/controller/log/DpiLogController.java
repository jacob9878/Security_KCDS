package com.secrab.na.controller.log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.FileView;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.DpiLogListVO;
import com.secrab.na.vo.DpiLogVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class DpiLogController {
	private static Logger logger = LoggerFactory.getLogger(DpiLogController.class);
	private final ElasticService elasticService;
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;

	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/dpiLog"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView dpiLogView (HttpServletRequest req, HttpServletResponse res, 
												  @ModelAttribute("dpiLogListInfo") DpiLogListVO vo, HttpSession httpSession) {
		int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		//referer Check
		String refererURL = req.getHeader("referer");
		String urlStr[] = refererURL.split("\\?");
		
		AdmUserVO userVO2 = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String sessonIp = (userVO2.getIp());

		try {
			if(req.getHeader("referer") != "") {
				logger.info("dpiLogList Session ID Check Start");
				
				List<AdmSessionVO> sessionList = userMapper.selAdmSessionIp(sessonIp);
				String sessionId = sessionList.get(0).getAdm_session_id();
				
				boolean isValidSessionID = false;
				try {
					isValidSessionID = Pbkdf2PasswordEncoderUtil.matches(sessionId, urlStr[1]);
				} catch (Exception e) {
					try {
						elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
						         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
					} catch (IOException ioe) {
						logger.error(ioe.getMessage());
					}
				}
				
				if(isValidSessionID == false) {
					mav.setViewName("error/405");
				} else {
					logger.info("dpiLogList Session ID Check End");
					if(sessionChk.equals("OK")) {
						AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
						menuVO.setUrl("/dpiLog");
						menuLevel = menuMapper.chkUserAuth(menuVO);
						
						if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
							logger.info("dpiLogList Start");
							
							mav.setViewName("log/dpi_log_list");
							boolean firstSearch = (vo.getSelectDate() == null || vo.getSelectDate().equals("") ? true: false);
							LocalDate today = LocalDate.now();
							DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
							String nowDate = today.format(formatter)+" 00:00:00"+" - "+today.format(formatter)+" 23:59:59";
							if ( !firstSearch ) {
								firstSearch = vo.getSelectDate().equals(nowDate);
							}
							String logDate = ( firstSearch ? nowDate : vo.getSelectDate());
							String systemLogDateArr[] = logDate.split("-");
							String startDate = systemLogDateArr[0].trim();
							String endDate = systemLogDateArr[1].trim();
							
							String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+"T"+startDate.substring(9,17)+".000KST";
							String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+"T"+endDate.substring(9,17)+".999KST";
							
							vo.setFilterStartDate(startfullDate);
							vo.setFilterEndDate(endfullDate);
							vo.setSelectDate(logDate);

							int nTotalCount = 0;
							int nTotalPages = 0;
							// 현재 페이지 시작점
							if( vo.getExportTag() ) {
								vo.setPageIndex(0);
								vo.setListCount(vo.getListCount()*1000);
							}
							else {
								vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
							}
							if ( vo.getPageIndex() >= ConstUtil.ES_MAX_COUNT ) {
								vo.setErrCode(400);
								vo.setPage(1);
							}
							else {
								Map<String, Object> map = elasticService.dpiLogSearch(vo.getPageIndex(), vo.getListCount(), vo);
								nTotalCount = (int) map.get("total");
								nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
								if( !vo.getExportTag() ) {
									if ( nTotalCount <= ConstUtil.ES_MAX_COUNT || firstSearch) {
										if ( nTotalPages > 0 && nTotalPages < vo.getPage() ) {
											vo.setPage(1);
											map = elasticService.dpiLogSearch(0, vo.getListCount(), vo);
										}
									}else {
										vo.setErrCode(400);
										nTotalCount = 0;
									}
								}
								if(nTotalCount > -1) {
									vo.setDpiLogList((List<DpiLogVO>) map.get("logList"));
									vo.setErrCode(200);
								} else {
									if(nTotalCount == -2) { //no such index
										vo.setErrCode(404);	
									} else { //Timeout connecting
										vo.setErrCode(500);
									}
									
									nTotalCount = 0;
								}
							}
							vo.setCount(nTotalCount);
							vo.setPages(nTotalPages);
							vo.setProtocolList(codeMapper.selectLogProtocolCodeList("SRC_PROTOCOL"));
							vo.setTypeList(codeMapper.selectLogProtocolCodeList("dpi_type"));
							vo.setCodeList(codeMapper.selectLogProtocolCodeList("dpi_code"));
							vo.setLevelList(codeMapper.selectLogProtocolCodeList("LEVEL"));
							//엑셀 다운로드
							if (vo.getExportTag()) {
								try {
									String realName = "dpiLog.xls";
									SaveExcel(vo, realName, vo.getSelectServer());
									File fileContext = new File(realName);
									if (fileContext.exists()) {
										mav = new ModelAndView(new FileView());
										mav.addObject("sv_name", realName);
										mav.addObject("dw_name", realName);
										mav.addObject("dw_type", "attachment");
									}
									vo.setExportTag(false);
								} catch (Exception ex) {
									ex.printStackTrace();
								}
							}
							mav.addObject("dpiLogListInfo", vo);
							
							logger.info("dpiLogList End");
						} else {
							mav.setViewName("error/405");
						}
					} else {
						if(sessionChk.equals("duplicate")) {
							//사용자 세션 삭제
					    	userMapper.delAdmSession(userVO2.getId());
					    	
					    	ReturnVO retVO = new ReturnVO();
							SessionConfig.removeSession(req.getSession().getId());
			    			retVO.setError(MsgUtil.getCodeMsg("LO021"));
			    			req.getSession().setAttribute("ret", retVO);
			    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO2.getId(), userVO2.getIp(), "Logout", MsgUtil.getCodeMsg("LO021")));
							req.getSession().removeAttribute("user");
							mav.setViewName("login/duplicate");
						} else {
							mav.setViewName(sessionChk);
						}
					}
				}
			} else {
				mav.setViewName("error/405");
			}
		}catch( Exception e ) {
			logger.error(e.getMessage());
			mav.setViewName("error/405");
		}
		return mav;
	}
	
	@RequestMapping(value={"/dpiLog"}, method= {RequestMethod.POST})
	public String dpiLogView (@ModelAttribute("dpiLogListInfo") DpiLogListVO vo, RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("dpiLogList Redirect Start");
		redirectAttributes.addFlashAttribute("dpiLogListInfo", vo);
		String encdeSessionID = "";
		try {
			encdeSessionID = Pbkdf2PasswordEncoderUtil.encode(httpSession.getId());
			
		} catch (Exception e) {
			try {
				elasticService.insertElsLogs(ConstUtil.ES_SYSTEM, ConstUtil.NA, 
						ElasticLogVO.builder().level(ConstUtil.ERROR).node(1).location(ConstUtil.LOC_H)
						.type(ConstUtil.GENERAL).message("Pbkdf2PasswordEncoder Could not create hash")
						.module("kcds_web").build());
			} catch (IOException ioe) {
				logger.error(ioe.getMessage());
			} catch (ParseException e1) {
				logger.error(e1.getMessage());
			}
		}
		logger.info("dpiLogList Redirect End");
		return "redirect:/dpiLog?"+encdeSessionID;
	}
	//Excel download
	private void SaveExcel(DpiLogListVO listVO, String filePath, int server) {
		try { 
		  Workbook workbook = new XSSFWorkbook();
		  Sheet sheet = workbook.createSheet(MsgUtil.getCodeMsg("MN050"));
		  
		  for (int i=0;i<100;i++) {
			  sheet.autoSizeColumn(i);
			  sheet.setColumnWidth(i, (sheet.getColumnWidth(i))+1500 ); 
		  }
		  
		  //기본 설정
		  CellStyle cellStyle = workbook.createCellStyle();
		  cellStyle.setAlignment(HorizontalAlignment.CENTER);
		  cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		  cellStyle.setBorderTop(BorderStyle.THIN);
		  cellStyle.setBorderBottom(BorderStyle.THIN);
		  cellStyle.setBorderLeft(BorderStyle.THIN);
		  cellStyle.setBorderRight(BorderStyle.THIN); 
		  cellStyle.setWrapText(true);
		  
		  //타이틀 설정
		  XSSFCellStyle titleCellStyle = (XSSFCellStyle)workbook.createCellStyle();
		  titleCellStyle.setAlignment(HorizontalAlignment.CENTER);
		  titleCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		  titleCellStyle.setBorderTop(BorderStyle.THIN);
		  titleCellStyle.setBorderBottom(BorderStyle.THIN);
		  titleCellStyle.setBorderLeft(BorderStyle.THIN);
		  titleCellStyle.setBorderRight(BorderStyle.THIN);
		  titleCellStyle.setWrapText(true);

		  //font 설정
		  XSSFFont font = (XSSFFont) workbook.createFont();
		  font.setFontName("맑은 고딕"); 
		  titleCellStyle.setFont(font);
		  titleCellStyle.setFillForegroundColor(new XSSFColor(new byte[] {(byte)234,(byte) 234,(byte) 234}, null));
		  titleCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		  
		  sheet.setDisplayGridlines(false);
		  sheet.setColumnWidth(1, 3000);
		  sheet.setColumnWidth(2, 4000); 
		  sheet.setColumnWidth(3, 3500);
		  sheet.setColumnWidth(4, 4000); 
		  sheet.setColumnWidth(5, 4000);
		  sheet.setColumnWidth(6, 3500);
		  sheet.setColumnWidth(7, 7000);
		  sheet.setColumnWidth(8, 9000);
		  sheet.setColumnWidth(9, 5000);
		  sheet.setColumnWidth(10,4000);
		  

		  //Cell 생성 
		  String [] colNames = { 
				  MsgUtil.getCodeMsg("TX071"),
				  MsgUtil.getCodeMsg("TX065"),
				  MsgUtil.getCodeMsg("DI010"), 
				  MsgUtil.getCodeMsg("TX059"),
				  MsgUtil.getCodeMsg("TX081"), 
				  MsgUtil.getCodeMsg("TX076"),
				  MsgUtil.getCodeMsg("TX107"), 
				  MsgUtil.getCodeMsg("TX040"),
				  MsgUtil.getCodeMsg("TX066"),
				  MsgUtil.getCodeMsg("TX070"),
				  MsgUtil.getCodeMsg("TX020")
		  };
		  
		  //Row 생성
		  Row row = sheet.createRow(0);
		  for(int j=0; j < colNames.length; j++) { 
			  Cell cell= row.createCell(j);
			  if(j==0) { 
				  if (server < 2 ) { 
					  cell.setCellValue(MsgUtil.getCodeMsg("MN034")); 
				  }else { 
					  cell.setCellValue(MsgUtil.getCodeMsg("MN035")); 
				  }
			  }
			  cell.setCellStyle(titleCellStyle); 
		  } 
		  sheet.addMergedRegion(new CellRangeAddress(0,0, 0, (colNames.length-1)));
		  
		  row = sheet.createRow(1);
		  for (int i = 0; i < colNames.length; i++) {
			  Cell cell = row.createCell(i);
			  cell.setCellValue(colNames[i]);
			  cell.setCellStyle(titleCellStyle); 
		  }
		  int i = 1; 
		  if(listVO != null) { 
			  for (DpiLogVO vo : listVO.getDpiLogList()) { 
				  row = sheet.createRow(i+1);
				  int ci = 0;
				  Cell cell = row.createCell(ci);
				  if (vo.getLocation() == ConstUtil.CONN_HN ) {
					  cell.setCellValue("H>N"); } 
				  else if(vo.getLocation() == ConstUtil.CONN_NH) {
					  cell.setCellValue("N>H"); 
				  } else { 
					  cell.setCellValue(vo.getLocation()); 
				  }
				  cell.setCellStyle(cellStyle);
				  
				  cell = row.createCell(++ci); 
				  cell.setCellValue(vo.getNode());
				  cell.setCellStyle(cellStyle);
				  
				  cell = row.createCell(++ci);
				  for ( CodeVO type : listVO.getTypeList()) {
					  if ( type.getKey_code().equals(Integer.toString(vo.getType()))) {
						  cell.setCellValue(MsgUtil.getCodeMsg(type.getMsg_code()));
					  }
				  }
				  cell.setCellStyle(cellStyle);
				  
				  cell = row.createCell(++ci); 
				  for ( CodeVO level : listVO.getLevelList()) {
					  if ( level.getKey_code().equals(Integer.toString(vo.getLevel()))) {
						  cell.setCellValue(MsgUtil.getCodeMsg(level.getMsg_code()));
					  }
				  }
				  cell.setCellStyle(cellStyle);
				  
				  cell = row.createCell(++ci); 
				  int codeKey = (vo.getCode() > 100? 100 : vo.getCode());
				  for ( CodeVO code : listVO.getCodeList()) {
					  if ( code.getKey_code().equals(Integer.toString(codeKey))) {
						  cell.setCellValue(MsgUtil.getCodeMsg(code.getMsg_code())+( codeKey == 100 ? "("+vo.getCode()+")" : ""));
					  }
				  }
				  cell.setCellStyle(cellStyle);
	  
				  cell = row.createCell(++ci); 
				  cell.setCellValue(vo.getSession_id());
				  cell.setCellStyle(cellStyle);
	  
				  cell = row.createCell(++ci); 
				  for ( CodeVO protocol : listVO.getProtocolList()) {
					  if ( protocol.getKey_code().equals(Integer.toString(vo.getProtocol()))) {
						  cell.setCellValue(protocol.getMsg_code());
					  }
				  }
				  cell.setCellStyle(cellStyle);
	  
				  cell = row.createCell(++ci); 
				  cell.setCellValue(vo.getVersion());
				  cell.setCellStyle(cellStyle);
				  
				  cell = row.createCell(++ci); 
				  cell.setCellValue(vo.getDetail());
				  cell.setCellStyle(cellStyle);
				  
				  cell = row.createCell(++ci); 
				  cell.setCellValue(vo.getFilename());
				  cell.setCellStyle(cellStyle);

				  cell = row.createCell(++ci); 
				  cell.setCellValue(vo.getTimestamp());
				  cell.setCellStyle(cellStyle);
				  
				  i++; 
				  } 
			  } else { 
				  row = sheet.createRow(2); 
				  for(int j=0; j < colNames.length; j++) { 
					  Cell cell= row.createCell(j);
					  
					  if(j==0) { cell.setCellValue(MsgUtil.getCodeMsg("TX022")); }
					  cell.setCellStyle(cellStyle); 
				  } 
				  sheet.addMergedRegion(new CellRangeAddress(2,2, 0, (colNames.length-1))); 
			  }
			  File file = new File(filePath); 
			  FileOutputStream fileOutput = new FileOutputStream(file); 
			  workbook.write(fileOutput); 
			  fileOutput.close();
			  workbook.close(); 
		  } catch(Exception ex) { 
			  ex.printStackTrace(); 
		  } 
	}
}
