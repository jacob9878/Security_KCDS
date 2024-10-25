package com.secrab.na.controller.log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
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
import com.secrab.na.mapper.na.TableEventSyncMapper;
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
import com.secrab.na.vo.TableEventSyncListVO;
import com.secrab.na.vo.TableEventSyncVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class TableEventSyncController {
	private static Logger logger = LoggerFactory.getLogger(TableEventSyncController.class);
	private final ElasticService elasticService;
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.TableEventSyncMapper")
	TableEventSyncMapper tableEventSyncMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/table_event_sync"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView tableEventSyncView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("tableEventSyncListInfo") TableEventSyncListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("tableEventSyncList Session ID Check Start");
			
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
				logger.info("tableEventSyncList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/table_event_sync");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("tableEventSyncList Start");
						
						mav.setViewName("log/table_event_sync");
						
						String tableEventSyncDate = vo.getSelectTableEventSyncDate();
						
						if(tableEventSyncDate != null && tableEventSyncDate != "") {
							String tableEventSyncDateArr[] = tableEventSyncDate.split("-");
							String startDate = tableEventSyncDateArr[0].trim();
							String endDate = tableEventSyncDateArr[1].trim();
							
							String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+" "+startDate.substring(9,17)+".000";
							String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+" "+endDate.substring(9,17)+".999";
							
							vo.setFilterStartDate(startfullDate);
							vo.setFilterEndDate(endfullDate);
						}
						
						int nTotalCount = tableEventSyncMapper.selectTableEventSyncCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<TableEventSyncVO> tableEventSyncList =  tableEventSyncMapper.selectTableEventSync(vo);
						
						vo.setTableEventSyncList(tableEventSyncList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						mav.addObject("tableEventSyncListInfo", vo);
						
						logger.info("tableEventSyncList End");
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
	
	@RequestMapping(value={"/table_event_sync"}, method= {RequestMethod.POST})
	public String TableEventSyncView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("tableEventSyncListInfo") TableEventSyncListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("tableEventSyncList Redirect Start");
		
		if(null != params) {
			vo = (TableEventSyncListVO) params.get("tableEventSyncListInfo");
		}
		
		redirectAttributes.addFlashAttribute("tableEventSyncListInfo", vo);
		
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
		
		logger.info("tableEventSyncListInfo Redirect End");
		
		return "redirect:/table_event_sync?"+encdeSessionID;
	}
	
	
	@RequestMapping(value = "/table_event_sync_Excel", method = RequestMethod.POST)
	public ModelAndView tableEventSyncExcelProcess(HttpServletRequest request, HttpServletResponse response, TableEventSyncListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("log/table_event_sync");

		String tableEventSyncDate = vo.getSelectTableEventSyncDate();
		
		if(tableEventSyncDate != null && tableEventSyncDate != "") {
			String tableEventSyncDateArr[] = tableEventSyncDate.split("-");
			String startDate = tableEventSyncDateArr[0].trim();
			String endDate = tableEventSyncDateArr[1].trim();
			
			String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+" "+startDate.substring(9,17)+".000";
			String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+" "+endDate.substring(9,17)+".999";
			
			vo.setFilterStartDate(startfullDate);
			vo.setFilterEndDate(endfullDate);
		}

		List<TableEventSyncVO> tableEventSyncList = tableEventSyncMapper.selectTableEventSyncExcel(vo);
		
		try {
			String realName = "tableEventSyncLog.xls";
			SaveExcel(tableEventSyncList, realName);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "tableEventSyncLog.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setTableEventSyncList(tableEventSyncList);
		mav.addObject("tableEventSyncListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<TableEventSyncVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("동기화 로그");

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
			sheet.setColumnWidth(1, 3500);
			sheet.setColumnWidth(2, 6000);
			sheet.setColumnWidth(3, 6000);
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "테이블명", "상태", "등록일시", "수정일시"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (TableEventSyncVO vo : listVO) {
				row = sheet.createRow(i+1);

				Cell cell = row.createCell(0);
				cell.setCellValue(vo.getEvent());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(1);
				if(vo.getStatus() == 0) {
					cell.setCellValue("완료");
				}else if(vo.getStatus() == 1) {
					cell.setCellValue("요청");
				}
				cell.setCellStyle(cellStyle);

				cell = row.createCell(2);
				cell.setCellValue(vo.getIns_date());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(3);
				cell.setCellValue(vo.getUpd_date());
				cell.setCellStyle(cellStyle);

				i++;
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
