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
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.SystemLogListVO;
import com.secrab.na.vo.SystemLogVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class SystemLogController {
	private static Logger logger = LoggerFactory.getLogger(SystemLogController.class);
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
	@RequestMapping(value={"/systemLog"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView admLogView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("systemLogListInfo") SystemLogListVO vo, HttpSession httpSession) throws Exception {
		int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		//referer Check
		String refererURL = req.getHeader("referer");
		String urlStr[] = refererURL.split("\\?");
		
		AdmUserVO userVO2 = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String sessonIp = (userVO2.getIp());
		
		if(req.getHeader("referer") != "") {
			logger.info("systemLogList Session ID Check Start");
			
			List<AdmSessionVO> sessionList = userMapper.selAdmSessionIp(sessonIp);
			String sessionId = sessionList.get(0).getAdm_session_id();
			
			boolean isValidSessionID = false;
			try {
				isValidSessionID = Pbkdf2PasswordEncoderUtil.matches(sessionId, urlStr[1]);
			} catch (Exception e) {
				try {
					elasticService.insertElsLogs(ConstUtil.ES_SYSTEM, ConstUtil.NA, 
							ElasticLogVO.builder().level(ConstUtil.ERROR).node(1).location(ConstUtil.LOC_H)
							.type(ConstUtil.GENERAL).message("Pbkdf2PasswordEncoder Could not create hash")
							.module("kcds_web").build());
				} catch (IOException ioe) {
					logger.error(ioe.getMessage());
				}
			}
			
			if(isValidSessionID == false) {
				mav.setViewName("error/405");
			} else {
				logger.info("systemLogList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/systemLog");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("systemLogList Start");
						mav.setViewName("log/system_log_list");
						boolean firstSearch = (vo.getSelectSystemLogDate() == null || vo.getSelectSystemLogDate().equals("") ? true: false);
						LocalDate today = LocalDate.now();
						DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
						String nowDate = today.minusDays(7).format(formatter)+" 00:00:00"+" - "+today.format(formatter)+" 23:59:59";
						if ( !firstSearch ) {
							firstSearch = vo.getSelectSystemLogDate().equals(nowDate);
						}
						String logDate = ( firstSearch ? nowDate : vo.getSelectSystemLogDate());
						String systemLogDateArr[] = logDate.split("-");
						String startDate = systemLogDateArr[0].trim();
						String endDate = systemLogDateArr[1].trim();
						
						String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+"T"+startDate.substring(9,17)+".000KST";
						String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+"T"+endDate.substring(9,17)+".999KST";
						
						vo.setFilterStartDate(startfullDate);
						vo.setFilterEndDate(endfullDate);
						vo.setSelectSystemLogDate(logDate);
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						int nTotalCount = 0;
						int nTotalPages = 0;
						if ( vo.getPageIndex() >= ConstUtil.ES_MAX_COUNT ) {
							vo.setErrCode(400);
							vo.setPage(1);
						}
						else {
							int systemLogServer = vo.getSelectSystemLogServer();
							Map<String, Object> map = elasticService.systemLogSearch(ConstUtil.ES_SYSTEM, vo.getPageIndex(), vo.getListCount(), vo, systemLogServer);
							
							nTotalCount = (int) map.get("total");
							nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
							
							if ( nTotalCount <= ConstUtil.ES_MAX_COUNT || firstSearch ) {
								if ( nTotalPages < vo.getPage() ) {
									vo.setPage(1);
									map = elasticService.systemLogSearch(ConstUtil.ES_SYSTEM, 0, vo.getListCount(), vo, systemLogServer);
								}
								
								if(nTotalCount > -1) {
									vo.setSystemLogList((List<SystemLogVO>) map.get("logList"));
									vo.setErrCode(200);
								} else {
									if(nTotalCount == -2) { //no such index
										vo.setErrCode(404);	
									} else { //Timeout connecting
										vo.setErrCode(500);
									}
									nTotalCount = 0;
								}
							}else {
								vo.setErrCode(400);
								vo.setPage(1);
								nTotalCount = 0;
							}
						}
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						vo.setLevelList(codeMapper.selectLogProtocolCodeList("LEVEL"));
						mav.addObject("systemLogListInfo", vo);
						
						logger.info("systemLogList End");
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
		
		return mav;
	}
	
	@RequestMapping(value={"/systemLog"}, method= {RequestMethod.POST})
	public String admLogListView ( @ModelAttribute("systemLogListInfo") SystemLogListVO vo, RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("systemLogList Redirect Start");
		redirectAttributes.addFlashAttribute("systemLogListInfo", vo);
		
		String encdeSessionID = "";
		try {
			encdeSessionID = Pbkdf2PasswordEncoderUtil.encode(httpSession.getId());
			
		} catch (Exception e) {
			try {
				elasticService.insertElsLogs(ConstUtil.ES_SYSTEM, ConstUtil.NA, 
						ElasticLogVO.builder().level(ConstUtil.ERROR).node(1).location(ConstUtil.LOC_H)
						.type(ConstUtil.GENERAL).message("Pbkdf2PasswordEncoder Could not create hash")
						.module("kcds_web").build());
			} catch (IOException | ParseException ioe) {
				logger.error(ioe.getMessage());
			}
		}
		
		logger.info("systemLogList Redirect End");
		
		return "redirect:/systemLog?"+encdeSessionID;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/systemLogExcel", method = RequestMethod.POST)
	public ModelAndView admLogExcelProcess(HttpServletRequest request, HttpServletResponse response, SystemLogListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("log/system_log_list");
		List<SystemLogVO> systemLogList = null;
		String systemLogDate = (vo.getSelectSystemLogDate() == null) ? "" : vo.getSelectSystemLogDate();
		
		if(systemLogDate != null && systemLogDate != "") {
			String systemLogDateArr[] = systemLogDate.split("-");
			String startDate = systemLogDateArr[0].trim();
			String endDate = systemLogDateArr[1].trim();
			
			String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+"T"+startDate.substring(9,17)+".000KST";
			String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+"T"+endDate.substring(9,17)+".999KST";
			
			vo.setFilterStartDate(startfullDate);
			vo.setFilterEndDate(endfullDate);
		}
		
		vo.setSelectSystemLogDate(systemLogDate);
		
		int systemLogServer = vo.getSelectSystemLogServer();
		
		Map<String, Object> map = elasticService.systemLogSearch("secrab-system", 0, 10000, vo, systemLogServer);
		
		int nTotalCount = (int) map.get("total");
		
		if(nTotalCount > -1) {
			systemLogList = (List<SystemLogVO>) map.get("logList");
		}
		
		try {
			String realName = "systemLog.xls";
			SaveExcel(systemLogList, realName, systemLogServer);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "systemLog.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setSystemLogList(systemLogList);
		mav.addObject("systemLogListInfo", vo);
		
		return mav;
	}
	
	private void SaveExcel(List<SystemLogVO> listVO, String filePath, int server) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("시스템 로그");

			for (int i=0;i<100;i++) { // 너비를 자동으로 맞춰줌 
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
		    XSSFCellStyle titleCellStyle = (XSSFCellStyle) workbook.createCellStyle();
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
		    titleCellStyle.setFillForegroundColor(new XSSFColor(new byte[] {(byte) 234,(byte) 234,(byte) 234}, null));
		    titleCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		    
		    sheet.setDisplayGridlines(false);

		    // Column 너비 지정
 			sheet.setColumnWidth(0, 3500);
 			sheet.setColumnWidth(1, 3500);
 			sheet.setColumnWidth(2, 3500);
 			sheet.setColumnWidth(3, 3500);
 			sheet.setColumnWidth(4, 5000);
 			sheet.setColumnWidth(5, 12000);
 			sheet.setColumnWidth(6, 5000);
 			sheet.setColumnWidth(7, 7000);
 			
 			//Row 생성
 			Row row = sheet.createRow(0);

 			// Cell 생성
 			String [] colNames = { MsgUtil.getCodeMsg("DI009"),MsgUtil.getCodeMsg("TX059"), MsgUtil.getCodeMsg("TX065"), MsgUtil.getCodeMsg("TX038"), MsgUtil.getCodeMsg("DI010"), MsgUtil.getCodeMsg("TX066"), MsgUtil.getCodeMsg("TX058"), MsgUtil.getCodeMsg("TX020") };
 			for (int i = 0; i < colNames.length; i++) {
 				Cell cell = row.createCell(i);
 				cell.setCellValue(colNames[i]);
 				cell.setCellStyle(titleCellStyle);
 			}

 			int i = 0;
 			if(listVO != null) {
 				for (SystemLogVO vo : listVO) {
 	 				row = sheet.createRow(i+1);

 	 				Cell cell = row.createCell(0);
					if (server < 2 ) {
			        	cell.setCellValue("범용");
			        } else {
			        	cell.setCellValue("체계");	
			        }
					cell.setCellStyle(cellStyle);
 	 				
					cell = row.createCell(1);
 	 				cell.setCellValue(vo.getLevel());
 	 				cell.setCellStyle(cellStyle);
 	 				
 	 				cell = row.createCell(2);
 	 				cell.setCellValue(vo.getNode());
 	 				cell.setCellStyle(cellStyle);
 	 				
 	 				cell = row.createCell(3);
 	 				if (vo.getLocation() == 1 ) {
 	 		        	cell.setCellValue("H");
 	 		        } else if(vo.getLocation() == 2) {
 	 		        	cell.setCellValue("N");
 	 		        } else {
 	 		        	cell.setCellValue(vo.getLocation());	
 	 		        }
 	 				cell.setCellStyle(cellStyle);
 	 				
 	 				cell = row.createCell(4);
 	 				if (vo.getType() == 1 ) {
 	 		        	cell.setCellValue("General");
 	 		        } else if(vo.getType() == 2) {
 	 		        	cell.setCellValue("Start");
 	 		        } else if(vo.getType() == 3) {
 	 		        	cell.setCellValue("Stop");
 	 		        } else {
 	 		        	cell.setCellValue(vo.getType());	
 	 		        }
 	 				cell.setCellStyle(cellStyle);
 	 				
 	 				cell = row.createCell(5);
 	 				cell.setCellValue(vo.getMessage());
 	 				cell.setCellStyle(cellStyle);

 	 				cell = row.createCell(6);
 	 				cell.setCellValue(vo.getModule());
 	 				cell.setCellStyle(cellStyle);

 	 				cell = row.createCell(7);
 	 				cell.setCellValue(vo.getTimestamp());
 	 				cell.setCellStyle(cellStyle);

 	 				i++;
 	 			}
 			} else {
				row = sheet.createRow(1);
				for(int j=0; j<=6; j++) {
					Cell cell = row.createCell(j);
					
					if(j==0) {
						cell.setCellValue(MsgUtil.getCodeMsg("TX022"));	
					}
					
					cell.setCellStyle(cellStyle);
				}
				sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 6));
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
