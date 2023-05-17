package com.secrab.na.controller.protocol;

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

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProtocolValidGrpMapper;
import com.secrab.na.mapper.na.ProtocolValidMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.FileView;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ProtocolValidListVO;
import com.secrab.na.vo.RegxFilterGrpVO;
import com.secrab.na.vo.RegxFilterVO;
import com.secrab.na.vo.ReturnVO;


@Controller
public class ProtocolValidController {
	private static Logger logger = LoggerFactory.getLogger(ProtocolValidController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolValidMapper")
	ProtocolValidMapper protocolValidMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolValidGrpMapper")
	ProtocolValidGrpMapper protocolValidGrpMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/protocolValid"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView protocolValidListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("protocolValidListInfo") ProtocolValidListVO vo, Map<String, Object> params, HttpSession httpSession) throws Exception {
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
			logger.info("protocolValidList Session ID Check Start");
			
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
				logger.info("protocolValidList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/protocolValid");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("protocolValidList Start");
						
						mav.setViewName("protocol/protocol_valid_list");
						
						int grpKey = vo.getGrp_key();
						int nTotalCount = protocolValidGrpMapper.selectProtocolValidGrpCnt(vo);
						List<RegxFilterGrpVO> protocolValidGrpList =  protocolValidGrpMapper.selectProtocolValidGrp(vo);
						
						vo.setProtocolValidGrpList(protocolValidGrpList);
						vo.setCount(nTotalCount);
						
						if (grpKey > -1) {
							vo.setGrp_key(grpKey);
							
							int nTotalCount2 = protocolValidMapper.selectProtocolValidCnt(vo);
							List<RegxFilterVO> protocolValidList =  protocolValidMapper.selectProtocolValid(vo);
							
							vo.setProtocolValidList(protocolValidList);
							vo.setCount2(nTotalCount2);
						} else {
							vo.setCount2(0);	
						}
						
						mav.addObject("protocolValidListInfo", vo);
						
						logger.info("protocolValidList End");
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
	
	@RequestMapping(value={"/protocolValid"}, method= {RequestMethod.POST})
	public String protocolValidListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("protocolValidListInfo") ProtocolValidListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("protocolValidList Redirect Start");
		
		if(null != params) {
			vo = (ProtocolValidListVO) params.get("protocolValidListInfo");
		}
		
		redirectAttributes.addFlashAttribute("protocolValidListInfo", vo);
		
		String encdeSessionID = "";
		try {
			encdeSessionID = Pbkdf2PasswordEncoderUtil.encode(httpSession.getId());
			
		} catch (Exception e) {
			try {
				elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
				         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
			} catch (IOException ioe) {
				logger.error(ioe.getMessage());
			}
		}
		
		logger.info("protocolValidList Redirect End");
		
		return "redirect:/protocolValid?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/protocolVaildGrpRegist"}, method=RequestMethod.POST)
	public ModelAndView protocolVaildGrpRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolValidGrp, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocolValidGrp.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Vaild Grp Start");
			
			protocolValidGrpMapper.insProtocolValidGrp(protocolValidGrp);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Protocol Vaild Grp Err " + e);
		}
		
		logger.info("Protocol Vaild Grp End");
		
		return new ModelAndView("protocol/protocol_valid_list");
	}
	
	@RequestMapping(value={"/protocolVaildGrpModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<RegxFilterGrpVO> protocolVaildGrpModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolValidGrp) throws Exception {
		List<RegxFilterGrpVO> protocolValidGrpList = new ArrayList<RegxFilterGrpVO>();
		
		try {
			logger.info("protocolVaildGrpModifyView Start");
			
			protocolValidGrpList = protocolValidGrpMapper.selectProtocolValidGrpModifyView(protocolValidGrp);
			
		} catch (Exception e) {
			logger.error("protocolVaildGrpModifyView Err " + e);
		} 
		
		logger.info("protocolVaildGrpModifyView End");
		
		return protocolValidGrpList;
	}
	
	@RequestMapping(value={"/protocolVaildGrpModify"}, method=RequestMethod.POST)
	public ModelAndView protocolVaildGrpModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolValidGrp, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocolValidGrp.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Vaild Grp Modify Start");
			
			protocolValidGrpMapper.uptProtocolValidGrp(protocolValidGrp);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Protocol Vaild Grp Modify Err " + e);
		}
		
		logger.info("Protocol Vaild Grp Modify End");
		
		return new ModelAndView("protocol/protocol_valid_list");
	}
	
	@RequestMapping(value={"/protocolVaildGrpDelete"}, method=RequestMethod.POST)
	public ModelAndView protocolVaildGrpDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolValidGrp, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocolValidGrp.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Vaild Grp Delete Start");
			
			protocolValidMapper.delProtocolValidGrp(protocolValidGrp);
			protocolValidGrpMapper.delProtocolValidGrp(protocolValidGrp);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Protocol Vaild Grp Delete Err " + e);
		}
		
		logger.info("Protocol Vaild Grp Delete End");
		
		return new ModelAndView("protocol/protocol_valid_list");
	}
	
	@RequestMapping(value={"/protocolVaildRegist"}, method=RequestMethod.POST)
	public ModelAndView protocolVaildRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolValid, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocolValid.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Vaild Start");
			
			protocolValidMapper.insProtocolValid(protocolValid);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Protocol Vaild Err " + e);
		}
		
		logger.info("Protocol Vaild End");
		
		return new ModelAndView("protocol/protocol_valid_list");
	}
	
	@RequestMapping(value={"/protocolVaildModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<RegxFilterVO> protocolVaildModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolValid) throws Exception {
		List<RegxFilterVO> protocolValidList = new ArrayList<RegxFilterVO>();
		
		try {
			logger.info("protocolVaildModifyView Start");
			
			protocolValidList = protocolValidMapper.selectProtocolValidModifyView(protocolValid);
			
		} catch (Exception e) {
			logger.error("protocolVaildModifyView Err " + e);
		} 
		
		logger.info("protocolVaildModifyView End");
		
		return protocolValidList;
	}
	
	@RequestMapping(value={"/protocolVaildModify"}, method=RequestMethod.POST)
	public ModelAndView protocolVaildModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolValid, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocolValid.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Vaild Modify Start");
			
			protocolValidMapper.uptProtocolValid(protocolValid);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Protocol Vaild Modify Err " + e);
		}
		
		logger.info("Protocol Vaild Modify End");
		
		return new ModelAndView("protocol/protocol_valid_list");
	}
	
	@RequestMapping(value={"/protocolVaildDelete"}, method=RequestMethod.POST)
	public ModelAndView protocolVaildDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolValid, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocolValid.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Vaild Delete Start");
			
			protocolValidMapper.delProtocolValid(protocolValid);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Protocol Vaild Delete Err " + e);
		}
		
		logger.info("Protocol Vaild Delete End");
		
		return new ModelAndView("protocol/protocol_valid_list");
	}
	
	@RequestMapping(value={"/protocolVaildSync"}, method=RequestMethod.POST)
	public ModelAndView protocolVaildSyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolValid, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocolValid.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Vaild Sync Start");
			
			protocolValidGrpMapper.syncRegxFilterGrp();
			protocolValidMapper.syncRegxFilter();
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Protocol Vaild Sync Err " + e);
		}
		
		logger.info("Protocol Vaild Sync End");
		
		return new ModelAndView("protocol/protocol_valid_list");
	}
	
	@RequestMapping(value = "/protocolValidExcel", method = RequestMethod.POST)
	public ModelAndView admLogExcelProcess(HttpServletRequest request, HttpServletResponse response, ProtocolValidListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("protocol/protocol_valid_list");

		int grpKey = vo.getGrp_key();
		List<RegxFilterVO> protocolValidList = null;
		List<RegxFilterGrpVO> protocolValidGrpList = null;
		
		if (grpKey > 0) {
			vo.setGrp_key(grpKey);
			
			protocolValidGrpList = protocolValidGrpMapper.selectProtocolValidGrpExcel(vo);
			protocolValidList =  protocolValidMapper.selectProtocolValid(vo);
			
			try {
				String realName = "protocolValid.xls";
				SaveExcel(protocolValidGrpList,protocolValidList, realName);
				File fileContext = new File(realName);
				if (fileContext.exists()) {
					mav = new ModelAndView(new FileView());
					mav.addObject("sv_name", realName);
					mav.addObject("dw_name", "protocolValid.xls");
					mav.addObject("dw_type", "attachment");
					return mav;
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			
			vo.setProtocolValidList(protocolValidList);
		} else {
			protocolValidGrpList = protocolValidGrpMapper.selectProtocolValidGrp(vo);
			
			try {
				String realName = "protocolValid.xls";
				SaveExcel(protocolValidGrpList, realName);
				File fileContext = new File(realName);
				if (fileContext.exists()) {
					mav = new ModelAndView(new FileView());
					mav.addObject("sv_name", realName);
					mav.addObject("dw_name", "protocolValid.xls");
					mav.addObject("dw_type", "attachment");
					return mav;
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}

		vo.setProtocolValidGrpList(protocolValidGrpList);
		mav.addObject("protocolValidListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<RegxFilterGrpVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("프로토콜 유효성 관리");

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
			sheet.setColumnWidth(0, 7000); //그룹명
			sheet.setColumnWidth(1, 3500); //사용여부
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "그룹명", "사용여부"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (RegxFilterGrpVO vo : listVO) {
				row = sheet.createRow(i+1);

				Cell cell = row.createCell(0);
				cell.setCellValue(vo.getGrp_name());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(1);
				if (vo.getUse_yn() == 1 ) {
		        	cell.setCellValue("사용");
		        } else {
		        	cell.setCellValue("미사용");
		        }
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
	
	private void SaveExcel(List<RegxFilterGrpVO> listVO, List<RegxFilterVO> listVO2, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("프로토콜 유효성 관리");
			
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
			sheet.setColumnWidth(0, 7000); //그룹명, REGX
			sheet.setColumnWidth(1, 3500); //사용여부
			sheet.setColumnWidth(2, 3500); //허용여부
			sheet.setColumnWidth(4, 7000); //비고
			sheet.setColumnWidth(5, 7000); //등록일시
			
			//Row 생성
			Row row = sheet.createRow(0);
			
			// Cell 생성
			String [] colNames = { "그룹명", "사용여부"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}
			
			int i = 0;
			for (RegxFilterGrpVO vo : listVO) {
				row = sheet.createRow(i+1);
				
				Cell cell = row.createCell(0);
				cell.setCellValue(vo.getGrp_name());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(1);
				if (vo.getUse_yn() == 1 ) {
					cell.setCellValue("사용");
				} else {
					cell.setCellValue("미사용");
				}
				cell.setCellStyle(cellStyle);
				
				i++;
			}
			
			row = sheet.createRow(3);
			
			// Cell 생성
			String [] colNames2 = { "REGX", "사용여부", "허용여부", "비고", "등록일시"};
			for (int j = 0; j < colNames2.length; j++) {
				Cell cell = row.createCell(j);
				cell.setCellValue(colNames2[j]);
				cell.setCellStyle(titleCellStyle);
			}
			
			int j = 3;
			for (RegxFilterVO vo : listVO2) {
				row = sheet.createRow(j+1);
				
				Cell cell = row.createCell(0);
				cell.setCellValue(vo.getRegx());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(1);
				if (vo.getUse_yn() == 1 ) {
					cell.setCellValue("사용");
				} else {
					cell.setCellValue("미사용");
				}
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(2);
				if (vo.getAllow() == 1 ) {
					cell.setCellValue("허용");
				} else {
					cell.setCellValue("차용");
				}
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(3);
				cell.setCellValue(vo.getNote());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(4);
				cell.setCellValue(vo.getIns_date());
				cell.setCellStyle(cellStyle);
				
				j++;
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
