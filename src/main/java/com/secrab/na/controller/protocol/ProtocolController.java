package com.secrab.na.controller.protocol;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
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
import com.secrab.na.mapper.na.ProtocolMapper;
import com.secrab.na.mapper.na.ProtocolValidGrpMapper;
import com.secrab.na.mapper.na.ProtocolVerMapper;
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
import com.secrab.na.vo.ProtocolListVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.RawsMemberVO;
import com.secrab.na.vo.RawsTypeVO;
import com.secrab.na.vo.RegxFilterGrpVO;
import com.secrab.na.vo.ReturnVO;


@Controller
public class ProtocolController {
	private static Logger logger = LoggerFactory.getLogger(ProtocolController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolMapper")
	ProtocolMapper protocolMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolVerMapper")
	ProtocolVerMapper protocolVerMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolValidGrpMapper")
	ProtocolValidGrpMapper protocolValidGrpMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/protocol"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView protocolListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("protocolListInfo") ProtocolListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("protocolList Session ID Check Start");
			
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
				logger.info("protocolList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/protocol");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("protocolList Start");
						
						mav.setViewName("protocol/protocol_list");
						
						String type = vo.getType();
						
						int nTotalCount = protocolMapper.selectProtocolCnt(vo);
						
						List<RawsTypeVO> protocolList = protocolMapper.selectProtocol(vo);
						
						String protocol_version = protocolVerMapper.selectPolicyProtocolVerName(vo);
						
						vo.setProtocolList(protocolList);
						vo.setCount(nTotalCount);
						vo.setProtocol_version(protocol_version);
						
						if(!type.equals("type")) {
							int nTotalCount2 = protocolMapper.selectProtocolHeaderCnt(vo);
							List<RawsMemberVO> protocolHeaderList = protocolMapper.selectProtocolHeader(vo);
							
							int nTotalCount3 = protocolMapper.selectProtocolBodyCnt(vo);
							List<RawsMemberVO> protocolBodyList = protocolMapper.selectProtocolBody(vo);
							
							vo.setProtocolHeaderList(protocolHeaderList);
							vo.setProtocolBodyList(protocolBodyList);
							vo.setCount2(nTotalCount2);
							vo.setCount3(nTotalCount3);
						} else {
							vo.setCount2(0);
							vo.setCount3(0);
						}
						
						mav.addObject("protocolListInfo", vo);
						
						logger.info("protocolList End");
						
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
	
	@RequestMapping(value={"/protocol"}, method= {RequestMethod.POST})
	public String protocolListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("protocolListInfo") ProtocolListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("protocolList Redirect Start");
		
		if(null != params) {
			vo = (ProtocolListVO) params.get("protocolListInfo");
		}
		
		redirectAttributes.addFlashAttribute("protocolListInfo", vo);
		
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
		
		logger.info("protocolList Redirect End");
		
		return "redirect:/protocol?"+encdeSessionID;
	}
	
	//프로토콜 버전 선택 Select Box
	@RequestMapping(value={"/protocolVerSelectList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res) throws Exception {
		List<ProtocolVersionVO> protocolVerSelectList = new ArrayList<ProtocolVersionVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("protocolSelectList Start");
			
			protocolVerSelectList = protocolVerMapper.selectRaswsProtocolVer();
			
			map.put("protocolVerSelectList", protocolVerSelectList);

		} catch (Exception e) {
			logger.error("protocolSelectList Err " + e);
		}
		
		logger.info("protocolSelectList End");
		
		return map;
	}
	
	@RequestMapping(value={"/protocolRegist"}, method=RequestMethod.POST)
	public ModelAndView protocolRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocol, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocol.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Type Insert Start");
			
			protocolMapper.insProtocol(protocol);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Protocol Type Insert Err " + e);
		}
		
		logger.info("Protocol Type Insert End");
		
		return new ModelAndView("protocol/protocol_list");
	}
	
	@RequestMapping(value={"/protocolModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<RawsTypeVO> protocolModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocol) throws Exception {
		List<RawsTypeVO> protocolList = new ArrayList<RawsTypeVO>();
		
		try {
			logger.info("protocolModifyView Start");
			
			protocolList = protocolMapper.selectProtocolModifyView(protocol);
			
		} catch (Exception e) {
			logger.error("protocolModifyView Err " + e);
		} 
		
		logger.info("protocolModifyView End");
		
		return protocolList;
	}
	
	@RequestMapping(value={"/protocolModify"}, method=RequestMethod.POST)
	public ModelAndView protocolModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocol, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocol.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Type Modify Start");
			
			protocolMapper.uptProtocol(protocol);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Protocol Type Modify Err " + e);
		}
		
		logger.info("Protocol Type Modify End");
		
		return new ModelAndView("protocol/protocol_list");
	}
	
	@RequestMapping(value={"/protocolDelete"}, method=RequestMethod.POST)
	public ModelAndView protocolDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocol, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocol.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Type Delete Start");
			
			protocolMapper.delProtocol(protocol);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Protocol Type Delete Err " + e);
		}
		
		logger.info("Protocol Type Delete End");
		
		return new ModelAndView("protocol/protocol_list");
	}
	
	@RequestMapping(value={"/protocolHeaderBodyRegist"}, method=RequestMethod.POST)
	public ModelAndView protocolHeaderBodyRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocol, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocol.get("msg");
		String strResult = "fail";
		
		int col_kind  = (int) protocol.get("col_kind");
		
		try {
			logger.info("Protocol HeaderBody Insert Start");
			
			protocolMapper.insProtocolHeaderBody(protocol);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			//bodysize
			if(col_kind == 2) {
				protocolMapper.cntProtocolBodySize(protocol);
			}
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Protocol HeaderBody Insert Err " + e);
		}
		
		logger.info("Protocol HeaderBody Insert End");
		
		return new ModelAndView("protocol/protocol_list");
	}
	
	@RequestMapping(value={"/protocolHeaderBodyModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<RawsMemberVO> protocolHeaderBodyModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocol) throws Exception {
		List<RawsMemberVO> protocolList = new ArrayList<RawsMemberVO>();
		
		try {
			logger.info("protocolHeaderBodyModifyView Start");
			
			protocolList = protocolMapper.selectProtocolHeaderBodyModifyView(protocol);
			
		} catch (Exception e) {
			logger.error("protocolHeaderBodyModifyView Err " + e);
		} 
		
		logger.info("protocolHeaderBodyModifyView End");
		
		return protocolList;
	}
	
	@RequestMapping(value={"/protocolHeaderBodyModify"}, method=RequestMethod.POST)
	public ModelAndView protocolHeaderBodyModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocol, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocol.get("msg");
		String strResult = "fail";
		
		int col_kind  = (int) protocol.get("col_kind");
		
		try {
			logger.info("Protocol HeaderBody Modify Start");
			
			protocolMapper.uptProtocolHeaderBody(protocol);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			//bodysize
			if(col_kind == 2) {
				protocolMapper.cntProtocolBodySize(protocol);
			}
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Protocol HeaderBody Modify Err " + e);
		}
		
		logger.info("Protocol HeaderBody Modify End");
		
		return new ModelAndView("protocol/protocol_list");
	}
	
	@RequestMapping(value={"/protocolHeaderBodyDelete"}, method=RequestMethod.POST)
	public ModelAndView protocolHeaderBodyDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocol, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocol.get("msg");
		String strResult = "fail";
		
		int col_kind  = (int) protocol.get("col_kind");
		
		try {
			logger.info("Protocol HeaderBody Delete Start");
			
			protocolMapper.delProtocolHeaderBody(protocol);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			//bodysize
			if(col_kind == 2) {
				protocolMapper.cntProtocolBodySize(protocol);
			}
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Protocol HeaderBody Delete Err " + e);
		}
		
		logger.info("Protocol HeaderBody Delete End");
		
		return new ModelAndView("protocol/protocol_list");
	}
	
	@RequestMapping(value={"/protocolSync"}, method=RequestMethod.POST)
	public ModelAndView protocolSyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocol, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) protocol.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Protocol Sync Start");
			
			protocolMapper.syncRawsType();
			protocolMapper.syncRawsMember();
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Protocol Sync Err " + e);
		}
		
		logger.info("Protocol Sync End");
		
		return new ModelAndView("protocol/protocol_list");
	}
	
	//필터 범위 선택 Select Box
	@RequestMapping(value={"/protocolFilterSelectList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> protocolFilterSelectListView (HttpServletRequest req, HttpServletResponse res) throws Exception {
		List<RegxFilterGrpVO> protocolFilterSelectList = new ArrayList<RegxFilterGrpVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("protocolFilterSelectList Start");
			
			protocolFilterSelectList = protocolValidGrpMapper.selectProtocolValidGrp2();
			
			map.put("protocolFilterSelectList", protocolFilterSelectList);

		} catch (Exception e) {
			logger.error("protocolFilterSelectList Err " + e);
		}
		
		logger.info("protocolFilterSelectList End");
		
		return map;
	}
	
	@RequestMapping(value = "/protocolExcel", method = RequestMethod.POST)
	public ModelAndView admLogExcelProcess(HttpServletRequest request, HttpServletResponse response, ProtocolListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("protocol/protocol_list");
		
		String type = vo.getType();
		List<RawsTypeVO> protocolList = null;
		List<RawsMemberVO> protocolHeaderList = null;
		List<RawsMemberVO> protocolBodyList = null;
		
		if (!type.equals("type")) {
			protocolList = protocolMapper.selectProtocolExcel(vo);
			protocolHeaderList = protocolMapper.selectProtocolHeader(vo);
			protocolBodyList = protocolMapper.selectProtocolBody(vo);
			
			try {
				String realName = "protocol.xls";
				SaveExcel(protocolList,protocolHeaderList, protocolBodyList, realName);
				File fileContext = new File(realName);
				if (fileContext.exists()) {
					mav = new ModelAndView(new FileView());
					mav.addObject("sv_name", realName);
					mav.addObject("dw_name", "protocol.xls");
					mav.addObject("dw_type", "attachment");
					return mav;
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			
			vo.setProtocolHeaderList(protocolHeaderList);
			vo.setProtocolBodyList(protocolBodyList);
		} else {
			protocolList = protocolMapper.selectProtocol(vo);
			
			try {
				String realName = "protocol.xls";
				SaveExcel(protocolList, realName);
				File fileContext = new File(realName);
				if (fileContext.exists()) {
					mav = new ModelAndView(new FileView());
					mav.addObject("sv_name", realName);
					mav.addObject("dw_name", "protocol.xls");
					mav.addObject("dw_type", "attachment");
					return mav;
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}

		vo.setProtocolList(protocolList);
		mav.addObject("protocolListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<RawsTypeVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("프로토콜 관리");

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
			sheet.setColumnWidth(0, 5000); //Header 길이
			sheet.setColumnWidth(1, 3500); //Body 길이 위치
			
			//Row 생성
			Row row = sheet.createRow(0);

			Cell cell = row.createCell(0);
			cell.setCellValue("Header 길이");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(1);
			cell.setCellValue("Body");
			cell.setCellStyle(titleCellStyle);
			cell = row.createCell(2);
			cell.setCellStyle(titleCellStyle);
			cell = row.createCell(3);
			cell.setCellStyle(titleCellStyle);
			
			row = sheet.createRow(1);
			
			cell = row.createCell(0);
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(1);
			cell.setCellValue("길이 위치");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(2);
			cell.setCellValue("Type 위치");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(3);
			cell.setCellValue("Type");
			cell.setCellStyle(titleCellStyle);
			
			sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 0));
			sheet.addMergedRegion(new CellRangeAddress(0, 0, 1, 3));

			int i = 1;
			for (RawsTypeVO vo : listVO) {
				row = sheet.createRow(i+1);

				Cell cell2 = row.createCell(0);
				cell2.setCellValue(vo.getHeader_size());
				cell2.setCellStyle(cellStyle);

				cell2 = row.createCell(1);
				cell2.setCellValue(vo.getLen_col_no());
				cell2.setCellStyle(cellStyle);
				
				cell2 = row.createCell(2);
				cell2.setCellValue(vo.getType_col_no());
				cell2.setCellStyle(cellStyle);
				
				cell2 = row.createCell(3);
				cell2.setCellValue(vo.getType_value());
				cell2.setCellStyle(cellStyle);
				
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
	
	private void SaveExcel(List<RawsTypeVO> listVO, List<RawsMemberVO> listVO2, List<RawsMemberVO> listVO3, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("프로토콜 관리");
			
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
			sheet.setColumnWidth(0, 5000); //Header 길이
			sheet.setColumnWidth(1, 3500); //Body 길이 위치
			
			//Row 생성
			Row row = sheet.createRow(0);

			Cell cell = row.createCell(0);
			cell.setCellValue("Header 길이");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(1);
			cell.setCellValue("Body");
			cell.setCellStyle(titleCellStyle);
			cell = row.createCell(2);
			cell.setCellStyle(titleCellStyle);
			cell = row.createCell(3);
			cell.setCellStyle(titleCellStyle);
			
			row = sheet.createRow(1);
			
			cell = row.createCell(0);
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(1);
			cell.setCellValue("길이 위치");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(2);
			cell.setCellValue("Type 위치");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(3);
			cell.setCellValue("Type");
			cell.setCellStyle(titleCellStyle);
			
			sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 0));
			sheet.addMergedRegion(new CellRangeAddress(0, 0, 1, 3));

			int i = 1;
			for (RawsTypeVO vo : listVO) {
				row = sheet.createRow(i+1);

				cell = row.createCell(0);
				cell.setCellValue(vo.getHeader_size());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(1);
				cell.setCellValue(vo.getLen_col_no());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(2);
				cell.setCellValue(vo.getType_col_no());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(3);
				cell.setCellValue(vo.getType_value());
				cell.setCellStyle(cellStyle);
				
				i++;
			}
			
			row = sheet.createRow(5);
			
			// Cell 생성
			cell = row.createCell(0);
			cell.setCellValue("Header");
			cell.setCellStyle(titleCellStyle);
			for (int j = 1; j < 7; j++) {
				cell = row.createCell(j);
				cell.setCellStyle(titleCellStyle);
			}
			
			cell = row.createCell(7);
			cell.setCellValue("Body");
			cell.setCellStyle(titleCellStyle);
			for (int j = 8; j < 7+7; j++) {
				cell = row.createCell(j);
				cell.setCellStyle(titleCellStyle);
			}
			
			row = sheet.createRow(6);
			
			cell = row.createCell(0);
			cell.setCellValue("정렬");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(1);
			cell.setCellValue("형식");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(2);
			cell.setCellValue("길이");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(3);
			cell.setCellValue("Member명");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(4);
			cell.setCellValue("필터 Type");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(5);
			cell.setCellValue("필터 정보");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(6);
			cell.setCellValue("허용여부");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(7);
			cell.setCellValue("정렬");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(8);
			cell.setCellValue("형식");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(9);
			cell.setCellValue("길이");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(10);
			cell.setCellValue("Member명");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(11);
			cell.setCellValue("필터 Type");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(12);
			cell.setCellValue("필터 정보");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(13);
			cell.setCellValue("허용여부");
			cell.setCellStyle(titleCellStyle);
			
			sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 6));
			sheet.addMergedRegion(new CellRangeAddress(5, 5, 7, 13));
			
			int j = 6;
			int headerLength = listVO2.size();
			int bodyLength = listVO3.size();
			int totalLength = 0;
			
			totalLength = (headerLength > bodyLength) ? headerLength : bodyLength;
			
			logger.info("headerLength : "+headerLength);
			logger.info("bodyLength : "+bodyLength);
			logger.info("totalLength : "+totalLength);
			
			//for (RawsMemberVO vo : listVO2) {
			for(int k = 0; k < totalLength; k++) {
				List<RawsMemberVO> vo = listVO2;
				List<RawsMemberVO> vo2 = listVO3;
				
				row = sheet.createRow(j+1);
				
				if(k != headerLength) {
					cell = row.createCell(0);
					cell.setCellValue(vo.get(k).getCol_no());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(1);
					if (vo.get(k).getCol_type() == 1 ) {
						cell.setCellValue("Integer");
					} else if (vo.get(k).getCol_type() == 2 ) {
						cell.setCellValue("Float");
					} else if (vo.get(k).getCol_type() == 3 ) {
						cell.setCellValue("Double");
					} else if (vo.get(k).getCol_type() == 4 ) {
						cell.setCellValue("Text");
					} else if (vo.get(k).getCol_type() == 5 ) {
						cell.setCellValue("Hexa");
					} else {
						cell.setCellValue(vo.get(k).getCol_type());
					}
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(2);
					cell.setCellValue(vo.get(k).getCol_len());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(3);
					cell.setCellValue(vo.get(k).getCol_name());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(4);
					if (vo.get(k).getValid_type() == 0 ) {
						cell.setCellValue("None");
					} else if (vo.get(k).getValid_type() == 1 ) {
						cell.setCellValue("List");
					} else if (vo.get(k).getValid_type() == 2 ) {
						cell.setCellValue("Regx");
					} else {
						cell.setCellValue(vo.get(k).getValid_type());
					}
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(5);
					cell.setCellValue(vo.get(k).getValid_value());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(6);
					if (vo.get(k).getAllow() == 0) {
			        	cell.setCellValue("미사용");
			        } else if (vo.get(k).getAllow() == 1) {
			        	cell.setCellValue("허용");
			        } else if (vo.get(k).getAllow() == 2) {
			        	cell.setCellValue("차단");
			        } else {
			        	cell.setCellValue(vo.get(k).getAllow());
			        }
					cell.setCellStyle(cellStyle);
				} 
				
				//body
				if(k != bodyLength) {
					cell = row.createCell(7);
					cell.setCellValue(vo2.get(k).getCol_no());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(8);
					if (vo2.get(k).getCol_type() == 1 ) {
						cell.setCellValue("Integer");
					} else if (vo2.get(k).getCol_type() == 2 ) {
						cell.setCellValue("Float");
					} else if (vo2.get(k).getCol_type() == 3 ) {
						cell.setCellValue("Double");
					} else if (vo2.get(k).getCol_type() == 4 ) {
						cell.setCellValue("Text");
					} else if (vo2.get(k).getCol_type() == 5 ) {
						cell.setCellValue("Hexa");
					} else {
						cell.setCellValue(vo2.get(k).getCol_type());
					}
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(9);
					cell.setCellValue(vo2.get(k).getCol_len());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(10);
					cell.setCellValue(vo2.get(k).getCol_name());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(11);
					if (vo2.get(k).getValid_type() == 0 ) {
						cell.setCellValue("None");
					} else if (vo2.get(k).getValid_type() == 1 ) {
						cell.setCellValue("List");
					} else if (vo2.get(k).getValid_type() == 2 ) {
						cell.setCellValue("Regx");
					} else {
						cell.setCellValue(vo2.get(k).getValid_type());
					}
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(12);
					cell.setCellValue(vo2.get(k).getValid_value());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(13);
					if (vo2.get(k).getAllow() == 0) {
						cell.setCellValue("미사용");
					} else if (vo2.get(k).getAllow() == 1) {
						cell.setCellValue("허용");
					} else if (vo2.get(k).getAllow() == 2) {
						cell.setCellValue("차단");
					} else {
						cell.setCellValue(vo2.get(k).getAllow());
					}
					cell.setCellStyle(cellStyle);
				}
				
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
