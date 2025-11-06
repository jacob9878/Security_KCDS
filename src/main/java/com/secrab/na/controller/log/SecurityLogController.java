package com.secrab.na.controller.log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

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
import com.secrab.na.mapper.cds.CdsCodeMapper;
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
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.SecurityLogListVO;
import com.secrab.na.vo.SecurityLogVO;

import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class SecurityLogController {
	private static Logger logger = LoggerFactory.getLogger(SecurityLogController.class);
	private final ElasticService elasticService;
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper naCodeMapper;
	
	@Resource(name="com.secrab.na.mapper.cds.CdsCodeMapper")
	CdsCodeMapper cdsCodeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/securityLog"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView securityLogView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("securityLogListInfo") SecurityLogListVO vo, HttpSession httpSession){
		int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		//referer Check
		String refererURL = req.getHeader("referer");
		String urlStr[] = refererURL.split("\\?");
		AdmUserVO userVO2 = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String sessonIp = (userVO2.getIp());
		boolean isValidSessionID = false;
		
		try {
			if(req.getHeader("referer") != "") {
				logger.info("securityLogList Session ID Check Start");
				
				List<AdmSessionVO> sessionList = userMapper.selAdmSessionIp(sessonIp);
				String sessionId = sessionList.get(0).getAdm_session_id();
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
					logger.info("securityLogList Session ID Check End");
					
					if(sessionChk.equals("OK")) {
						AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
						
						menuVO.setUrl("/securityLog");
						menuLevel = menuMapper.chkUserAuth(menuVO);
						
						if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
							logger.info("securityLogList Start");
							
							mav.setViewName("log/security_log_list");
							boolean firstSearch = (vo.getSelectSecurityLogDate() == null || vo.getSelectSecurityLogDate().equals("") ? true: false);
							LocalDate today = LocalDate.now();
							DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
							String nowDate = today.format(formatter)+" 00:00:00"+" - "+today.format(formatter)+" 23:59:59";
							if ( !firstSearch ) {
								firstSearch = vo.getSelectSecurityLogDate().equals(nowDate);
							}
							String securityLogDate = ( firstSearch ? nowDate : vo.getSelectSecurityLogDate());
							String securityLogSrcIp = (vo.getSelectSecurityLogSrcIp() == null) ? "" : vo.getSelectSecurityLogSrcIp();
							String securityLogDateArr[] = securityLogDate.split("-");
							String startDate = securityLogDateArr[0].trim();
							String endDate = securityLogDateArr[1].trim();
							
							String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+"T"+startDate.substring(9,17)+".000KST";
							String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+"T"+endDate.substring(9,17)+".999KST";
							
							vo.setFilterStartDate(startfullDate);
							vo.setFilterEndDate(endfullDate);
							vo.setSelectSecurityLogSrcIp(securityLogSrcIp);
							vo.setSelectSecurityLogDate(securityLogDate);
							
							// 현재 페이지 시작점
							vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
							int nTotalCount = 0;
							int nTotalPages = 0;

							if ( vo.getPageIndex() >= ConstUtil.ES_MAX_COUNT ) {
								vo.setErrCode(400);
								vo.setPage(1);
							}
							else {
								int securityLogServer = vo.getSelectSecurityLogServer();
								
								Map<String, Object> map = elasticService.securityLogSearch(ConstUtil.ES_CONNECTION, vo.getPageIndex(), vo.getListCount(), vo, securityLogServer);
								nTotalCount = (int) map.get("total");
								nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
								
								if ( nTotalPages < vo.getPage() ) {
									vo.setPage(1);
									map = elasticService.securityLogSearch(ConstUtil.ES_CONNECTION, 0, vo.getListCount(), vo, securityLogServer);
								}
								
								if ( nTotalCount <= ConstUtil.ES_MAX_COUNT || firstSearch) {
									if(nTotalCount > -1) {
										List<CodeVO> srcProtocolList = new ArrayList<>();
										List<CodeVO> dstProtocolList= new ArrayList<>();
										if ( securityLogServer == ConstUtil.CDS ) {
											srcProtocolList= cdsCodeMapper.selectLogProtocolCodeList("SRC_PROTOCOL");
											dstProtocolList = cdsCodeMapper.selectLogProtocolCodeList("DST_PROTOCOL");
										}
										else {
											srcProtocolList= naCodeMapper.selectLogProtocolCodeList("SRC_PROTOCOL");
											dstProtocolList = naCodeMapper.selectLogProtocolCodeList("DST_PROTOCOL");
										}
										
										vo.setSecurityLogList((List<SecurityLogVO>) map.get("logList"));
										vo.setSrcProtocolList(srcProtocolList);
										vo.setDstProtocolList(dstProtocolList);
										Map<String, Object> codeMap = new HashMap<>();
										codeMap.put("grp", "log");
										codeMap.put("grp_name", "sec_code_options");
										vo.setCodeList(naCodeMapper.selectCodeLists(codeMap));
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
									nTotalCount = 0;
									vo.setPage(1);
								}
							}
							vo.setCount(nTotalCount);
							vo.setPages(nTotalPages);
							
							mav.addObject("securityLogListInfo", vo);
							
							logger.info("securityLogList End");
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
		}catch(Exception e) {
			e.getStackTrace();
			logger.error(e.getMessage());
			mav.setViewName("error/405");
		}
		return mav;
	}
	
	@RequestMapping(value={"/securityLog"}, method= {RequestMethod.POST})
	public String securityLogListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("securityLogListInfo") SecurityLogListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("securityLogList Redirect Start");
		
		if(null != params) {
			vo = (SecurityLogListVO) params.get("securityLogListInfo");
		}
		
		redirectAttributes.addFlashAttribute("securityLogListInfo", vo);
		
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
			}
		}
		
		logger.info("securityLogList Redirect End");
		
		return "redirect:/securityLog?"+encdeSessionID;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/securityLogExcel", method = RequestMethod.POST)
	public ModelAndView admLogExcelProcess(HttpServletRequest request, HttpServletResponse response, SecurityLogListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("log/security_log_list");
		List<SecurityLogVO> securityLogList = null;
		String securityLogDate = (vo.getSelectSecurityLogDate() == null) ? "" : vo.getSelectSecurityLogDate();
		
		List<CodeVO> srcProtocolList = naCodeMapper.selectLogProtocolCodeList("SRC_PROTOCOL");
		List<CodeVO> dstProtocolList = naCodeMapper.selectLogProtocolCodeList("DST_PROTOCOL");
		
		if(securityLogDate != null && securityLogDate != "") {
			String securityLogDateArr[] = securityLogDate.split("-");
			String startDate = securityLogDateArr[0].trim();
			String endDate = securityLogDateArr[1].trim();
			
			String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+"T"+startDate.substring(9,17)+".000KST";
			String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+"T"+endDate.substring(9,17)+".999KST";
			
			vo.setFilterStartDate(startfullDate);
			vo.setFilterEndDate(endfullDate);
		}
		
		vo.setSelectSecurityLogDate(securityLogDate);
		
		int securityLogServer = vo.getSelectSecurityLogServer();
		
		Map<String, Object> map = elasticService.securityLogSearch("secrab-connection", 0, 10000, vo, securityLogServer);
		
		int nTotalCount = (int) map.get("total");
		
		if(nTotalCount > -1) {
			securityLogList = (List<SecurityLogVO>) map.get("logList");
		}
		
		try {
			String realName = "securityLog.xls";
			SaveExcel(securityLogList, realName, srcProtocolList, dstProtocolList, securityLogServer);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "securityLog.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setSecurityLogList(securityLogList);
		mav.addObject("securityLogListInfo", vo);
		
		return mav;
	}
	
	private void SaveExcel(List<SecurityLogVO> listVO, String filePath, List<CodeVO> srcProtocolList, List<CodeVO> dstProtocolList, int server)  {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("보안 통제 로그");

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
		    sheet.setColumnWidth(0, 3500); //구분
		    sheet.setColumnWidth(1, 3500); //접속 방향
		    sheet.setColumnWidth(2, 3500); //Node
		    sheet.setColumnWidth(3, 5000); //Type
		    sheet.setColumnWidth(4, 3500); //Code
		    sheet.setColumnWidth(5, 3500); //권한
		    sheet.setColumnWidth(6, 5000); //반입
		    sheet.setColumnWidth(7, 5000); //출발지 ip
		    sheet.setColumnWidth(8, 3500); //bind port
		    sheet.setColumnWidth(9, 5000); //반출
		    sheet.setColumnWidth(10, 5000); //목적지 ip
		    sheet.setColumnWidth(11, 5000); //목적지 port
		    sheet.setColumnWidth(12, 5000); //tx 
		    sheet.setColumnWidth(13, 5000); //rx
			sheet.setColumnWidth(14, 19000); 
			sheet.setColumnWidth(15, 7000);
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "구분", "접속 방향", "Node", "Type", "Code", "권한", "반입", "출발지 IP", "중계 PORT", "반출", "목적지 IP", "목적지 PORT", "송신 bytes", "수신 bytes", "메세지", "등록일시"};
			String [] colNames2 = { "구분", "접속 방향", "Node", "Type", "Code", "권한", "출발지 프로토콜", "출발지 IP", "중계 PORT", "목적지 프로토콜", "목적지 IP", "목적지 PORT", "송신 bytes", "수신 bytes", "메세지", "등록일시"};
			
			if (server < 2 ) { //범용
				for (int i = 0; i < colNames2.length; i++) {
					Cell cell = row.createCell(i);
					cell.setCellValue(colNames2[i]);
					cell.setCellStyle(titleCellStyle);
				}
			} else {
				for (int i = 0; i < colNames.length; i++) {
					Cell cell = row.createCell(i);
					cell.setCellValue(colNames[i]);
					cell.setCellStyle(titleCellStyle);
				}
			}

			int i = 0;
			if(listVO != null) {				
				for (SecurityLogVO vo : listVO) {
					row = sheet.createRow(i+1);

					Cell cell = row.createCell(0);
					if (server < 2 ) {
			        	cell.setCellValue("범용");
			        } else {
			        	cell.setCellValue("체계");	
			        }
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(1);
					if (vo.getLocation() == 1 ) {
			        	cell.setCellValue("H->N");
			        } else if(vo.getLocation() == 2) {
			        	cell.setCellValue("N->H");
			        } else {
			        	cell.setCellValue(vo.getLocation());	
			        }
					cell.setCellStyle(cellStyle);

					cell = row.createCell(2);
					cell.setCellValue(vo.getNode());
					if (vo.getNode() == -1 ) {
			        	cell.setCellValue("");
			        } else {
			        	cell.setCellValue(vo.getNode());	
			        }
					cell.setCellStyle(cellStyle);

					cell = row.createCell(3);
					if (vo.getType() == 1 ) {
			        	cell.setCellValue("general");
			        } else if(vo.getType() == 2) {
			        	cell.setCellValue("unauthorized access");
			        } else if(vo.getType() == 3) {
			        	cell.setCellValue("accept");
			        } else if(vo.getType() == 4) {
			        	cell.setCellValue("establish");
			        } else if(vo.getType() == 5) {
			        	cell.setCellValue("packet");
			        } else if(vo.getType() == 6) {
			        	cell.setCellValue("disconnect");
			        } else {
			        	cell.setCellValue(vo.getType());	
			        }
					cell.setCellStyle(cellStyle);

					cell = row.createCell(4);
					if (vo.getType() == 2 && vo.getCode() == 0) {
			        	cell.setCellValue("Normal");
			        } else if(vo.getType() == 2 && vo.getCode() == 1) {
			        	cell.setCellValue("IP");
			        } else if(vo.getType() == 2 && vo.getCode() == 2) {
			        	cell.setCellValue("MAC");
			        } else {
			        	cell.setCellValue(vo.getCode());	
			        }
					cell.setCellStyle(cellStyle);

					cell = row.createCell(5);
					if (vo.getPermission() == 1 ) {
			        	cell.setCellValue("송신");
			        } else if(vo.getPermission() == 2) {
			        	cell.setCellValue("수신");
			        } else if(vo.getPermission() == 3) {
			        	cell.setCellValue("송수신");
			        } else if(vo.getPermission() == -1) {
			        	cell.setCellValue("");
			        } else {
			        	cell.setCellValue(vo.getPermission());	
			        }
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(6);
					String temp = "";
					
					for (CodeVO vo2 : srcProtocolList) { 
						if(Integer.toString(vo.getSrc_protocol()).equals(vo2.getKey_code())) { 
							temp = vo2.getMsg_code(); 
						} 
					}
					
					if (temp != "") {
			        	cell.setCellValue(temp);
			        } else if(vo.getDst_protocol() == -1) {
			        	cell.setCellValue("");	
			        } else {
			        	cell.setCellValue(vo.getSrc_protocol());	
			        }
					
					
					cell.setCellStyle(cellStyle);

					cell = row.createCell(7);
					cell.setCellValue(vo.getSrc_ip());
					cell.setCellStyle(cellStyle);

					cell = row.createCell(8);
					if (vo.getProxy_port() == -1 ) {
			        	cell.setCellValue("");
			        } else {
			        	cell.setCellValue(vo.getProxy_port());	
			        }
					cell.setCellStyle(cellStyle);

					cell = row.createCell(9);
					String temp02 = "";
					
					for (CodeVO vo2 : dstProtocolList) { 
						if(Integer.toString(vo.getDst_protocol()).equals(vo2.getKey_code())) { 
							temp02 = vo2.getMsg_code(); 
						} 
					}
					
					if (temp02 != "") {
						cell.setCellValue(temp02);
			        } else if(vo.getDst_protocol() == -1) {
			        	cell.setCellValue("");	
			        } else {
			        	cell.setCellValue(vo.getDst_protocol());	
			        }
					cell.setCellStyle(cellStyle);

					cell = row.createCell(10);
					cell.setCellValue(vo.getDst_ip());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(11);
					if (vo.getDst_port() == -1 ) {
			        	cell.setCellValue("");
			        } else {
			        	cell.setCellValue(vo.getDst_port());	
			        }
					cell.setCellStyle(cellStyle);

					cell = row.createCell(12);
					if (vo.getTx_bytes() == -1 ) {
			        	cell.setCellValue("");
			        } else {
			        	cell.setCellValue(vo.getTx_bytes());	
			        }
					cell.setCellStyle(cellStyle);

					cell = row.createCell(13);
					if (vo.getRx_bytes() == -1 ) {
			        	cell.setCellValue("");
			        } else {
			        	cell.setCellValue(vo.getRx_bytes());	
			        }
					cell.setCellStyle(cellStyle);

					cell = row.createCell(14);
					cell.setCellValue(vo.getMessage());
					cell.setCellStyle(cellStyle);

					cell = row.createCell(15);
					cell.setCellValue(vo.getTimestamp());
					cell.setCellStyle(cellStyle);

					i++;
				}
			} else {
				row = sheet.createRow(1);
				for(int j=0; j<=14; j++) {
					Cell cell = row.createCell(j);
					
					if(j==0) {
						cell.setCellValue("검색 결과가 없습니다.");	
					}
					
					cell.setCellStyle(cellStyle);
				}
				sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 14));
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
