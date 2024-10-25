package com.secrab.na.controller.adm;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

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
import org.json.simple.JSONObject;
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
import com.secrab.na.mapper.na.AdmIpMapper;
import com.secrab.na.mapper.na.AdmPolicyMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.FileView;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmIpListVO;
import com.secrab.na.vo.AdmIpVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;


@Controller
@RequiredArgsConstructor
public class AdmIpController {
	private static Logger logger = LoggerFactory.getLogger(AdmIpController.class);
	private final ElasticService elasticService;
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.AdmIpMapper")
	AdmIpMapper admIpMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.AdmPolicyMapper")
	AdmPolicyMapper admPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/admIp"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView admIpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("admIpListInfo") AdmIpListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("admIpList Session ID Check Start");
			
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
				logger.info("admIpList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/admIp");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("admIpList Start");
						
						mav.setViewName("adm/adm_ip_list");
						
//						String admDate = vo.getSelectAdmDate();
//						
//						if(admDate != null && admDate != "") {
//							String admLogDateArr[] = admDate.split("-");
//							
//							vo.setFilterStartDate(admLogDateArr[0].trim());
//							vo.setFilterEndDate(admLogDateArr[1].trim());
//						}
						
						int nTotalCount = admIpMapper.selectAdmIpCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<AdmIpVO> admIpList = admIpMapper.selectAdmIp(vo);
						vo.setAdmIpList(admIpList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						vo.setLocalIp(userVO.getIp());
						
						mav.addObject("admIpListInfo", vo);
						
						logger.info("admIpList End");
						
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
	
	@RequestMapping(value={"/admIp"}, method= {RequestMethod.POST})
	public String admIpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("admIpListInfo") AdmIpListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("admIpList Redirect Start");
		
		if(null != params) {
			vo = (AdmIpListVO) params.get("admIpListInfo");
		}
		
		redirectAttributes.addFlashAttribute("admIpListInfo", vo);
		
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
		
		logger.info("admIpList Redirect End");
		
		return "redirect:/admIp?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/admIpRegist"}, method=RequestMethod.POST)
	public ModelAndView admIpRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admIp, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg = (String) admIp.get("msg");
		
		try {
			logger.info("Adm Ip Insert Start");
			
			admIpMapper.insAdmIp(admIp);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Adm Ip Insert Err " + e);
		}
		
		logger.info("Adm Ip Insert End");
		
		return new ModelAndView("adm/adm_ip_list");
	}
	
	@RequestMapping(value={"/admIpModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<AdmIpVO> proxyModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admIp) throws Exception {
		List<AdmIpVO> admIpList = new ArrayList<AdmIpVO>();
		
		try {
			logger.info("admIpModifyView Start");
			
			admIpList = admIpMapper.selectAdmIpModifyView(admIp);
			
		} catch (Exception e) {
			logger.error("admIpModifyView Err " + e);
		} 
		
		logger.info("admIpModifyView End");
		
		return admIpList;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/admIpModify"}, method=RequestMethod.POST)
	public ModelAndView admIpModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admIp, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) admIp.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Admin Ip Modify Start");
			
			admIpMapper.uptAdmIp(admIp);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Admin Ip Modify Err " + e);
		}
		
		logger.info("Admin Ip Modify End");
		
		return new ModelAndView("adm/adm_ip_list");
	}

	@RequestMapping(value={"/admIpDelete"}, method=RequestMethod.POST)
	public ModelAndView admIpDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admIp, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg = (String) admIp.get("msg");
		
		try {
			logger.info("Adm Ip Delete Start");
			
			admIpMapper.delAdmIp(admIp);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Adm Delete Err " + e);
		}
		
		logger.info("Adm Delete End");
		
		return new ModelAndView("adm/adm_list");
	}
	
	@RequestMapping(value = "/admIpExcel", method = RequestMethod.POST)
	public ModelAndView admLogExcelProcess(HttpServletRequest request, HttpServletResponse response, AdmIpListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("adm/adm_ip_list");

//		String admDate = vo.getSelectAdmDate();
//		
//		if(admDate != null && admDate != "") {
//			String admDateArr[] = admDate.split("-");
//			
//			vo.setFilterStartDate(admDateArr[0].trim());
//			vo.setFilterEndDate(admDateArr[1].trim());
//		}

		List<AdmIpVO> admIpList = admIpMapper.selectAdmIpExcel(vo);
		
		try {
			String realName = "admIp.xls";
			SaveExcel(admIpList, realName);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "adm.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setAdmIpList(admIpList);
		mav.addObject("admIpListInfo", vo);
		return mav;
	}
	
	@RequestMapping(value={"/admIpChk"}, method=RequestMethod.POST)
	public @ResponseBody int admIpChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admIp) throws Exception {
		int chkValue = 0;
		
		try {
			logger.info("admIpChk Start");
			
			chkValue = admIpMapper.selectAdmIpChk(admIp);
			
		} catch (Exception e) {
			logger.error("admIpChk Err " + e);
		} 
		
		logger.info("admIpChk End");
		
		return chkValue;
	}
	
	@RequestMapping(value={"/admIpLvNumCnt"}, method=RequestMethod.POST)
	public @ResponseBody int admIpLv1CntAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admIp) throws Exception {
		int chkValue = 0;
		
		try {
			logger.info("admIpLvNumCnt Start");
			
			chkValue = admIpMapper.selectAdmIpLvNumCnt(admIp);
			
		} catch (Exception e) {
			logger.error("admIpLvNumCnt Err " + e);
		} 
		
		logger.info("admIpLvNumCnt End");
		
		return chkValue;
	}
	
	private void SaveExcel(List<AdmIpVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("관리자");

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
			sheet.setColumnWidth(0, 5000); //id
			sheet.setColumnWidth(1, 5000); //성명
			sheet.setColumnWidth(2, 5000); //hp
			sheet.setColumnWidth(3, 3500); //권한
			sheet.setColumnWidth(4, 7000); //부서
			sheet.setColumnWidth(5, 10000); //이메일
			sheet.setColumnWidth(6, 3500); //사용여부
			sheet.setColumnWidth(7, 7000); //ip
			sheet.setColumnWidth(8, 4000); //로그인실패횟수
			sheet.setColumnWidth(9, 7000); //등록일시
			sheet.setColumnWidth(10, 7000); //수정일시
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "ID", "성명", "HP", "권한", "부서", "이메일", "사용여부", "IP", "로그인 실패 횟수", "등록일시", "수정일시"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (AdmIpVO vo : listVO) {
				row = sheet.createRow(i+1);

//				Cell cell = row.createCell(0);
//				cell.setCellValue(vo.getId());
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(1);
//				cell.setCellValue(vo.getName());
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(2);
//				cell.setCellValue(vo.getHp());
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(3);
//				if (vo.getLevel() == 1 ) {
//		        	cell.setCellValue("Lv1");
//		        } else if (vo.getLevel() == 2 ) {
//		        	cell.setCellValue("Lv2");
//		        } else if (vo.getLevel() == 9 ) {
//		        	cell.setCellValue("엔지니어");
//		        } else {
//		        	cell.setCellValue(vo.getLevel());
//		        }
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(4);
//				cell.setCellValue(vo.getDept());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(5);
//				cell.setCellValue(vo.getMail());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(6);
//				if (vo.getUse_yn() == 1 ) {
//		        	cell.setCellValue("사용");
//		        } else {
//		        	cell.setCellValue("미사용");
//		        }
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(7);
//				cell.setCellValue(vo.getIp());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(8);
//				cell.setCellValue(vo.getFail_cnt());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(9);
//				cell.setCellValue(vo.getIns_date());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(10);
//				cell.setCellValue(vo.getUpd_date());
//				cell.setCellStyle(cellStyle);
				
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
