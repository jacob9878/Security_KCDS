package com.secrab.na.controller.log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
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
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.FileView;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.IntegrityLogListVO;
import com.secrab.na.vo.IntegrityLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class IntegrityLogController {
	private static Logger logger = LoggerFactory.getLogger(IntegrityLogController.class);
	private final ElasticService elasticService;
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/integrityLog"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView integrityLogView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("integrityLogListInfo") IntegrityLogListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("integrityLogList Session ID Check Start");
			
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
				logger.info("integrityLogList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/integrityLog");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("integrityLogList Start");
						
						mav.setViewName("log/integrity_log_list");
						boolean firstSearch = (vo.getSelectIntegrityLogDate() == null || vo.getSelectIntegrityLogDate().equals("") ? true: false);
						LocalDate today = LocalDate.now();
						DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
						String nowDate = today.minusDays(7).format(formatter)+" 00:00:00"+" - "+today.format(formatter)+" 23:59:59";
						if ( !firstSearch ) {
							firstSearch = vo.getSelectIntegrityLogDate().equals(nowDate);
						}
						String integrityLogDate = ( firstSearch ? nowDate : vo.getSelectIntegrityLogDate());
						String integrityLogDateArr[] = integrityLogDate.split("-");
						String startDate = integrityLogDateArr[0].trim();
						String endDate = integrityLogDateArr[1].trim();
						String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+"T"+startDate.substring(9,17)+".000KST";
						String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+"T"+endDate.substring(9,17)+".999KST";
						vo.setFilterStartDate(startfullDate);
						vo.setFilterEndDate(endfullDate);
						
						vo.setSelectIntegrityLogDate(integrityLogDate);
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						int nTotalCount = 0;
						int nTotalPages = 0;
						if ( vo.getPageIndex() >= ConstUtil.ES_MAX_COUNT ) {
							vo.setErrCode(400);
							vo.setPage(1);
						}
						else {
							int integrityLogServer = vo.getSelectIntegrityLogServer();
							Map<String, Object> map = elasticService.integrityLogSearch(ConstUtil.ES_INTEGRITY, vo.getPageIndex(), vo.getListCount(), vo, integrityLogServer);
							nTotalCount = (int) map.get("total");
							nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
							if ( nTotalCount <= ConstUtil.ES_MAX_COUNT || firstSearch) {
								if ( nTotalPages < vo.getPage() ) {
									vo.setPage(1);
									map = elasticService.integrityLogSearch(ConstUtil.ES_INTEGRITY, 0, vo.getListCount(), vo, integrityLogServer);
								}
								
								if(nTotalCount > -1) {
									vo.setIntegrityLogList((List<IntegrityLogVO>) map.get("logList"));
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
							else {
								vo.setErrCode(400);
								vo.setPage(1);
								nTotalCount = 0;
							}
						}
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						mav.addObject("integrityLogListInfo", vo);
						logger.info("integrityLogList End");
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
	
	@RequestMapping(value={"/integrityLog"}, method= {RequestMethod.POST})
	public String integrityLogView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("integrityLogListInfo") IntegrityLogListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("integrityLogList Redirect Start");
		
		if(null != params) {
			vo = (IntegrityLogListVO) params.get("integrityLogListInfo");
		}
		
		redirectAttributes.addFlashAttribute("integrityLogListInfo", vo);
		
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
		
		logger.info("integrityLogList Redirect End");
		
		return "redirect:/integrityLog?"+encdeSessionID;
	}
	
	@RequestMapping(value = "/integrityLogExcel", method = RequestMethod.POST)
	public ModelAndView integrityLogExcelProcess(HttpServletRequest request, HttpServletResponse response, IntegrityLogListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("log/integrity_log_list");
		List<IntegrityLogVO> integrityLogList = null;
		String integrityLogDate = (vo.getSelectIntegrityLogDate() == null) ? "" : vo.getSelectIntegrityLogDate();
		
		if(integrityLogDate != null && integrityLogDate != "") {
			String integrityLogDateArr[] = integrityLogDate.split("-");
			String startDate = integrityLogDateArr[0].trim();
			String endDate = integrityLogDateArr[1].trim();
			
			String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+"T"+startDate.substring(9,17)+".000KST";
			String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+"T"+endDate.substring(9,17)+".999KST";
			
			vo.setFilterStartDate(startfullDate);
			vo.setFilterEndDate(endfullDate);
		}
		
		vo.setSelectIntegrityLogDate(integrityLogDate);
		
		int integrityLogServer = vo.getSelectIntegrityLogServer();
		
		Map<String, Object> map = elasticService.integrityLogSearch("secrab-integrity", 0, 10000, vo, integrityLogServer);
		
		int nTotalCount = (int) map.get("total");
		
		if(nTotalCount > -1) {
			integrityLogList = (List<IntegrityLogVO>) map.get("logList");
		}
		
		try {
			String realName = "integrityLog.xls";
			SaveExcel(integrityLogList, realName, integrityLogServer);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "integrityLog.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setIntegrityLogList(integrityLogList);
		mav.addObject("integrityLogListInfo", vo);
		
		return mav;
	}
	
	@RequestMapping(value={"/checkSum"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> checkSumProcess (HttpServletRequest req, HttpServletResponse res, HttpSession httpSession, @RequestBody Map<String, Object> param) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = MsgUtil.getCodeMsg("TX069")+MsgUtil.getCodeMsg("TX054");
		String strResult = "fail";
		String outResult = "fail";
		int server = (int) param.get("server");
		String cdsIp = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("checkSum Start");
			if(server == ConstUtil.CDS) { //cds
				String in = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, ConstUtil.Commead.get("integrity"), 60, cdsIp);
				String out = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, ConstUtil.Commead.get("integrity"), 60, cdsIp);
				
				JSONParser jsonParser = new JSONParser();
				JSONObject inJsonObject = (JSONObject) jsonParser.parse(in);
				JSONObject outJsonObject = (JSONObject) jsonParser.parse(out);
				
				strResult = inJsonObject.get("result").toString();
				outResult = outJsonObject.get("result").toString();
				
				if(strResult.equals("fail")) {
					elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.CDS, 
							ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H)
							.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
							.module("kcds_web").build());
				}
				if(outResult.equals("fail")) {
					elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.CDS, 
							ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_N)
							.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
							.module("kcds_web").build());
				}
				
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg)); // 관리자 로그
			} else {
				String naIp = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",")[0];
				String in = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_H_PORT, ConstUtil.RPC_INTEGRITY, naIp, ConstUtil.CONNECT_FAIL_CNT0);
				String out ="{'result': 'ok'}";
				if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE ) {
					out = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_N_PORT, ConstUtil.RPC_INTEGRITY, cdsIp, ConstUtil.CONNECT_FAIL_CNT0);
				}
				JSONParser jsonParser = new JSONParser();
				JSONObject jsonObject = (JSONObject) jsonParser.parse(in);
				strResult = jsonObject.get("result").toString();
				jsonObject = (JSONObject) jsonParser.parse(out);
				outResult= jsonObject.get("result").toString();
				logger.info("result toString : " + strResult+"/ out : "+outResult);
				if(strResult.equals("fail")) {
					elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.NA, 
							ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H)
							.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
							.module("kcds_web").build());
				}else if(strResult.equals("error")) {
					elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.NA, 
							ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H)
							.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
							.module("kcds_web").build());
				}
				
				if(outResult.equals("fail")) {
					elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.NA, 
							ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_N)
							.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
							.module("kcds_web").build());
				}else if(outResult.equals("error")) {
					elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.NA, 
							ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_N)
							.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
							.module("kcds_web").build());
				}
				
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg)); // 관리자 로그
			}
		} catch (Exception e) {
			logger.error("checkSum Err " + e);
			if(server == ConstUtil.CDS) {
				elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.CDS, 
						ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H)
						.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
						.module("kcds_web").build());
				elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.CDS, 
						ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_N)
						.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
						.module("kcds_web").build());
			} else {
				elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.NA, 
						ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H)
						.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
						.module("kcds_web").build());
				if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE ) {
					elasticService.insertElsLogs(ConstUtil.ES_INTEGRITY, ConstUtil.NA, 
							ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_N)
							.type(ConstUtil.START).code(ConstUtil.ELS_CODE_FAIL).message(msg)
							.module("kcds_web").build());
				}
			}
		}

		retMap.put("result", strResult);
		retMap.put("outResult", outResult);
		logger.info("checkSum End");
		return retMap;
	}
	
	private void SaveExcel(List<IntegrityLogVO> listVO, String filePath, int server) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("무결성 검증 로그");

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
			sheet.setColumnWidth(0, 5000);
			sheet.setColumnWidth(1, 5000);
			sheet.setColumnWidth(2, 5000);
			sheet.setColumnWidth(3, 5000);
			sheet.setColumnWidth(4, 5000); //상태코드
			sheet.setColumnWidth(5, 12000);
			sheet.setColumnWidth(6, 5000);
			sheet.setColumnWidth(7, 7000);
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "구분", "Node", "도메인", "요청자", "상태코드", "메세지", "파일명", "등록일시" };
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			if(listVO != null) {
				for (IntegrityLogVO vo : listVO) {
					row = sheet.createRow(i+1);
					
					Cell cell = row.createCell(0);
					if (server < 2 ) {
			        	cell.setCellValue("범용");
			        } else {
			        	cell.setCellValue("체계");	
			        }
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(1);
					cell.setCellValue(vo.getNode());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(2);
					if (vo.getLocation() == 1 ) {
			        	cell.setCellValue("N");
			        } else if(vo.getLocation() == 2) {
			        	cell.setCellValue("C");
			        } else {
			        	cell.setCellValue(vo.getLocation());	
			        }
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(3);
					if (vo.getType() == 1 ) {
			        	cell.setCellValue("자동");
			        } else if(vo.getType() == 2) {
			        	cell.setCellValue("수동");
			        } else {
			        	cell.setCellValue(vo.getType());	
			        }
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(4);
					if (vo.getCode() == 1 ) {
			        	cell.setCellValue(MsgUtil.getCodeMsg("TX004"));
			        } else if(vo.getCode() == 2) {
			        	cell.setCellValue(MsgUtil.getCodeMsg("TX005"));
			        } else {
			        	cell.setCellValue(vo.getCode());	
			        }
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(5);
					cell.setCellValue(vo.getMessage());
					cell.setCellStyle(cellStyle);

					cell = row.createCell(6);
					cell.setCellValue(vo.getFilename());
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
				sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 5));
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
