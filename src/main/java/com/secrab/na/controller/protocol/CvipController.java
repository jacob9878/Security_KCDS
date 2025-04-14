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
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.CvipMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProtocolValidGrpMapper;
import com.secrab.na.mapper.na.ProtocolVerMapper;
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
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.CvipFrameMembVO;
import com.secrab.na.vo.CvipFrameVO;
import com.secrab.na.vo.CvipListVO;
import com.secrab.na.vo.CvipTypeMembVO;
import com.secrab.na.vo.CvipTypeVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.ReturnVO;


@Controller
public class CvipController {
	private static Logger logger = LoggerFactory.getLogger(CvipController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.CvipMapper")
	CvipMapper cvipMapper;
	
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
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	
	//프로토콜 선택 Select Box
	@RequestMapping(value={"/protocolCvipSelectList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res) throws Exception {
		List<CodeVO> protocolSelectList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("protocolCvipSelectList Start");
			
			protocolSelectList = codeMapper.selectCvipCode();
			
			map.put("protocolCvipSelectList", protocolSelectList);

		} catch (Exception e) {
			logger.error("protocolCvipSelectList Err " + e);
		}
		
		logger.info("protocolCvipSelectList End");
		
		return map;
	}
	
	@RequestMapping(value={"/cvip"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView cvipListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("cvipListInfo") CvipListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("cvipList Session ID Check Start");
			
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
				logger.info("cvipList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/cvip");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("cvipList Start");
						
						mav.setViewName("protocol/cvip_list");
						
						String type = vo.getType();
						
						int nTotalCount = cvipMapper.selectCvipFrameCnt(vo);
						
						List<CvipFrameVO> cvipList = cvipMapper.selectCvipFrame(vo);
						
						String protocol_version = protocolVerMapper.selectCvipProtocolVerName(vo);
						
						vo.setCvipFrameList(cvipList);
						vo.setFrameCount(nTotalCount);
						vo.setProtocol_version(protocol_version);
						vo.setProtocol(vo.getProtocol());
						
						System.out.println("CVIP Protocol ::::::::::::::"+vo.getProtocol());
						
						if(vo.getVersion_idx() > 0 && nTotalCount > 0) {
							vo.setFrame_idx(cvipList.get(0).getFrame_idx());
							
							int nTotalCount2 = cvipMapper.selectCvipFrameMemberCnt(vo);
							List<CvipFrameMembVO> cvipFrameMemberList = cvipMapper.selectCvipFrameMember(vo);
							
							int nTotalCount3 = cvipMapper.selectCvipTypeCnt(vo);
							List<CvipTypeVO> cvipTypeList = cvipMapper.selectCvipType(vo);
							
							vo.setCvipFrameMemberList(cvipFrameMemberList);
							vo.setCvipTypeList(cvipTypeList);
							
							vo.setFrameMemCount(nTotalCount2);
							vo.setTypeCount(nTotalCount3);
						} else {
							vo.setFrameMemCount(0);
							vo.setTypeCount(0);
						}
						
						if(type.equals("typeMember")) {
							int nTotalCount4 = cvipMapper.selectCvipTypeMemberCnt(vo);
							List<CvipTypeMembVO> cvipTypeMemberList = cvipMapper.selectCvipTypeMember(vo);
							
							vo.setCvipTypeMemberList(cvipTypeMemberList);
							vo.setTypeMemCount(nTotalCount4);
						} else {
							vo.setTypeMemCount(0);
						}
					
						mav.addObject("cvipListInfo", vo);
						
						logger.info("cvipList End");
						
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
	
	@RequestMapping(value={"/cvip"}, method= {RequestMethod.POST})
	public String cvipListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("cvipListInfo") CvipListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("cvipList Redirect Start");
		
		if(null != params) {
			vo = (CvipListVO) params.get("cvipListInfo");
		}
		
		redirectAttributes.addFlashAttribute("cvipListInfo", vo);
		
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
		
		logger.info("cvipList Redirect End");
		
		return "redirect:/cvip?"+encdeSessionID;
	}
	
	//CVIP 프로토콜 버전 선택 Select Box
	@RequestMapping(value={"/cvipProtocolVerSelectList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip) throws Exception {
		List<ProtocolVersionVO> protocolVerSelectList = new ArrayList<ProtocolVersionVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("cvipProtocolVerSelectList Start");
			
			protocolVerSelectList = protocolVerMapper.selectCvipProtocolVer(cvip);
			
			map.put("protocolVerSelectList", protocolVerSelectList);

		} catch (Exception e) {
			logger.error("cvipProtocolVerSelectList Err " + e);
		}
		
		logger.info("cvipProtocolVerSelectList End");
		
		return map;
	}

	//CVIP Frame Count
	@RequestMapping(value={"/cvipFrameCnt"}, method= {RequestMethod.POST})
	public @ResponseBody int cvipFrameCntProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip) throws Exception {
		int count = 0;
		
		try {
			logger.info("cvipFrameCnt Start");
			
			CvipListVO listVO = new CvipListVO();
			listVO.setVersion_idx(Integer.parseInt(cvip.get("version_idx").toString()));
			
			count = cvipMapper.selectCvipFrameCnt(listVO);
			
		} catch (Exception e) {
			logger.error("cvipFrameCnt Err " + e);
		}
		
		logger.info("cvipFrameCnt End");
		
		return count;
	}
	
	@RequestMapping(value={"/cvipFrameRegist"}, method=RequestMethod.POST)
	public ModelAndView cvipFrameRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Frame Insert Start");
			
			cvipMapper.insCvipFrame(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Cvip Frame Insert Err " + e);
		}
		
		logger.info("Cvip Frame Insert End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipFrameModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<CvipFrameVO> cvipFrameModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip) throws Exception {
		List<CvipFrameVO> cvipFrameList = new ArrayList<CvipFrameVO>();
		
		try {
			logger.info("cvipFrameModifyView Start");
			
			cvipFrameList = cvipMapper.selectCvipFrameModifyView(cvip);
			
		} catch (Exception e) {
			logger.error("cvipFrameModifyView Err " + e);
		} 
		
		logger.info("cvipFrameModifyView End");
		
		return cvipFrameList;
	}
	
	@RequestMapping(value={"/cvipFrameModify"}, method=RequestMethod.POST)
	public ModelAndView cvipFrameModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Frame Modify Start");
			
			cvipMapper.uptCvipFrame(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Cvip Frame Modify Err " + e);
		}
		
		logger.info("Cvip Frame Modify End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipFrameDelete"}, method=RequestMethod.POST)
	public ModelAndView cvipFrameDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Frame Delete Start");
			
			cvipMapper.delCvipFrame(cvip);
			cvipMapper.delCvipTypeGrp(cvip);
			cvipMapper.delCvipFrameMemberGrp(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Cvip Frame Delete Err " + e);
		}
		
		logger.info("Cvip Frame Delete End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipFrameMemberRegist"}, method=RequestMethod.POST)
	public ModelAndView cvipFrameMemberRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Frame Member Insert Start");
			
			int frameIdx = Integer.parseInt(cvip.get("frame_idx").toString());
			
			cvipMapper.insCvipFrameMember(cvip);
			
			//cvipFrame table update TODO: Cvip Frame Member Check 직접 등록으로 인해 주석처리
			//cvip.put("frame_memb_check", 1);
			//cvipMapper.uptCvipFrameMemberCheck(cvip);
			
			//cvipFrame header size update
			int len = cvipMapper.selectCvipFrameMemberHeadCnt(cvip);
			
			CvipFrameVO vo = new CvipFrameVO();
			vo.setFrame_head_size(len);
			vo.setFrame_idx(frameIdx);
			cvipMapper.uptCvipFrameHeadSize(vo);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Cvip Frame Member Insert Err " + e);
		}
		
		logger.info("Cvip Frame Member Insert End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipFrameMemberModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<CvipFrameMembVO> cvipFrameMemberModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip) throws Exception {
		List<CvipFrameMembVO> cvipFrameMemberList = new ArrayList<CvipFrameMembVO>();
		
		try {
			logger.info("cvipFrameMemberModifyView Start");
			
			cvipFrameMemberList = cvipMapper.selectCvipFrameMemberModifyView(cvip);
			
		} catch (Exception e) {
			logger.error("cvipFrameMemberModifyView Err " + e);
		} 
		
		logger.info("cvipFrameMemberModifyView End");
		
		return cvipFrameMemberList;
	}
	
	@RequestMapping(value={"/cvipFrameMemberModify"}, method=RequestMethod.POST)
	public ModelAndView cvipFrameMemberModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Frame Member Modify Start");
			
			int frameIdx = Integer.parseInt(cvip.get("frame_idx").toString());
			
			cvipMapper.uptCvipFrameMember(cvip);
			
			//cvipFrame header size update
			int len = cvipMapper.selectCvipFrameMemberHeadCnt(cvip);
			
			CvipFrameVO vo = new CvipFrameVO();
			vo.setFrame_head_size(len);
			vo.setFrame_idx(frameIdx);
			cvipMapper.uptCvipFrameHeadSize(vo);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Cvip Frame Member Modify Err " + e);
		}
		
		logger.info("Cvip Frame Modify Member End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipFrameMemberDelete"}, method=RequestMethod.POST)
	public ModelAndView cvipFrameMemberDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Frame Member Delete Start");
			
			int frameIdx = Integer.parseInt(cvip.get("frame_idx").toString());
			CvipListVO listVO = new CvipListVO();
			listVO.setFrame_idx(frameIdx);
			
			cvipMapper.delCvipFrameMember(cvip);
			
			//cvipFrame header size update
			int len = cvipMapper.selectCvipFrameMemberHeadCnt(cvip);
			
			CvipFrameVO vo = new CvipFrameVO();
			vo.setFrame_head_size(len);
			vo.setFrame_idx(frameIdx);
			cvipMapper.uptCvipFrameHeadSize(vo);

			//cvipFrame table update TODO: Cvip Frame Member Check 직접 등록으로 인해 주석처리 
//			int memberCount = cvipMapper.selectCvipFrameMemberCnt(listVO);
//			if(memberCount < 1) {
//				cvip.put("frame_memb_check", 0);
//				cvipMapper.uptCvipFrameMemberCheck(cvip);
//			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Cvip Frame Member Delete Err " + e);
		}
		
		logger.info("Cvip Frame Member Delete End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipTypeRegist"}, method=RequestMethod.POST)
	public ModelAndView cvipTypeRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Type Insert Start");
			
			cvipMapper.insCvipType(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Cvip Type Insert Err " + e);
		}
		
		logger.info("Cvip Type Insert End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipTypeModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<CvipTypeVO> cvipTypeModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip) throws Exception {
		List<CvipTypeVO> cvipTypeList = new ArrayList<CvipTypeVO>();
		
		try {
			logger.info("cvipTypeModifyView Start");
			
			cvipTypeList = cvipMapper.selectCvipTypeModifyView(cvip);
			
		} catch (Exception e) {
			logger.error("cvipTypeModifyView Err " + e);
		} 
		
		logger.info("cvipTypeModifyView End");
		
		return cvipTypeList;
	}
	
	@RequestMapping(value={"/cvipTypeModify"}, method=RequestMethod.POST)
	public ModelAndView cvipTypeModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Type Modify Start");
			
			cvipMapper.uptCvipType(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Cvip Type Modify Err " + e);
		}
		
		logger.info("Cvip Type Modify End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipTypeDelete"}, method=RequestMethod.POST)
	public ModelAndView cvipTypeDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Type Delete Start");
			
			cvipMapper.delCvipType(cvip);
			//type member 삭제
			cvipMapper.delCvipTypeMemberGrp(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Cvip Type Delete Err " + e);
		}
		
		logger.info("Cvip Type Delete End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipTypeMemberRegist"}, method=RequestMethod.POST)
	public ModelAndView cvipTypeMemberRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Type Member Insert Start");
			
			int typeIdx = Integer.parseInt(cvip.get("type_idx").toString());
			int colKind = Integer.parseInt(cvip.get("col_kind").toString());
			
			cvipMapper.insCvipTypeMember(cvip);
			
			//cvipFrame header size update
			cvip.put("col_kind", colKind);
			int len = cvipMapper.selectCvipTypeMemberHeadBodyCnt(cvip);
			
			CvipTypeVO vo = new CvipTypeVO();
			vo.setHead_size(len);
			vo.setBody_size(len);
			vo.setType_idx(typeIdx);

			//cvipFrame table update TODO: Cvip Type Member Check 직접 등록으로 인해 주석처리
//			if(colKind == 1) {
//				cvip.put("typeh_memb_check", 1);
//				cvipMapper.uptCvipTypeMemberHCheck(cvip);
//				cvipMapper.uptCvipTypeHeadSize(vo);
//			} else {
//				cvip.put("typeb_memb_check", 1);
//				cvipMapper.uptCvipTypeMemberBCheck(cvip);
//				cvipMapper.uptCvipTypeBodySize(vo);
//			}
			
			if(colKind == 1) {
				cvipMapper.uptCvipTypeHeadSize(vo);
			} else {
				cvipMapper.uptCvipTypeBodySize(vo);
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Cvip Type Member Insert Err " + e);
		}
		
		logger.info("Cvip Type Member Insert End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipTypeMemberModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<CvipTypeMembVO> cvipTypeMemberModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip) throws Exception {
		List<CvipTypeMembVO> cvipTypeMemberList = new ArrayList<CvipTypeMembVO>();
		
		try {
			logger.info("cvipTypeMemberModifyView Start");
			
			cvipTypeMemberList = cvipMapper.selectCvipTypeMemberModifyView(cvip);
			
		} catch (Exception e) {
			logger.error("cvipTypeMemberModifyView Err " + e);
		} 
		
		logger.info("cvipTypeMemberModifyView End");
		
		return cvipTypeMemberList;
	}
	
	@RequestMapping(value={"/cvipTypeMemberModify"}, method=RequestMethod.POST)
	public ModelAndView cvipTypeMemberModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Type Member Modify Start");
			
			int typeIdx = Integer.parseInt(cvip.get("type_idx").toString());
			int colKind = Integer.parseInt(cvip.get("col_kind").toString());
			
			cvipMapper.uptCvipTypeMember(cvip);
			
			//cvipFrame header size update
			cvip.put("col_kind", colKind);
			int len = cvipMapper.selectCvipTypeMemberHeadBodyCnt(cvip);
			
			CvipTypeVO vo = new CvipTypeVO();
			vo.setHead_size(len);
			vo.setBody_size(len);
			vo.setType_idx(typeIdx);

			//cvipFrame table update
			if(colKind == 1) {
				cvipMapper.uptCvipTypeHeadSize(vo);
			} else {
				cvipMapper.uptCvipTypeBodySize(vo);
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Cvip Type Member Modify Err " + e);
		}
		
		logger.info("Cvip Type Member Modify End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipTypeMemberDelete"}, method=RequestMethod.POST)
	public ModelAndView cvipTypeMemberDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Type Member Delete Start");
			
			int typeIdx = Integer.parseInt(cvip.get("type_idx").toString());
			int colKind = Integer.parseInt(cvip.get("col_kind").toString());
			
			CvipListVO listVO = new CvipListVO();
			listVO.setType_idx(typeIdx);
			
			cvipMapper.delCvipTypeMember(cvip);
			
			//cvipFrame header size update
			cvip.put("col_kind", colKind);
			int len = cvipMapper.selectCvipTypeMemberHeadBodyCnt(cvip);
			
			CvipTypeVO vo = new CvipTypeVO();
			vo.setHead_size(len);
			vo.setBody_size(len);
			vo.setType_idx(typeIdx);
			
			//cvipFrame table update TODO: Cvip Type Member Check 직접 등록으로 인해 주석처리
//			if(colKind == 1) {
//				cvipMapper.uptCvipTypeHeadSize(vo);
//				
//				if(len < 1) {
//					cvip.put("typeh_memb_check", 0);
//					cvipMapper.uptCvipTypeMemberHCheck(cvip);
//				}
//			} else {
//				cvipMapper.uptCvipTypeBodySize(vo);
//				
//				if(len < 1) {
//					cvip.put("typeb_memb_check", 0);
//					cvipMapper.uptCvipTypeMemberBCheck(cvip);
//				}
//			}
			
			if(colKind == 1) {
				cvipMapper.uptCvipTypeHeadSize(vo);
			} else {
				cvipMapper.uptCvipTypeBodySize(vo);
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Cvip Type Member Delete Err " + e);
		}
		
		logger.info("Cvip Type Member Delete End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value={"/cvipSync"}, method=RequestMethod.POST)
	public ModelAndView cvipSyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Cvip Sync Start");
			
			//na pair mode 확인 0 : single, 1: pair
            int pairMode = userMapper.selNaPairMode();
			
			String na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",")[0];
			String cds_ip = serverInfoMapper.selectCdsIp();
			
			if(pairMode == ConstUtil.PAIR_MODE) { //pair
				String naHreloadPolicy = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_H_PORT,ConstUtil.RPC_POLICY, na_ip, ConstUtil.CONNECT_FAIL_CNT0);
				if(!CommonUtil.isRequestSuccessful(naHreloadPolicy)) {
					strResult = "ReloadPolicy config : fail";
				}else {
			           
		               String naNreloadPolicy = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_N_PORT,ConstUtil.RPC_POLICY, cds_ip, ConstUtil.CONNECT_FAIL_CNT0);
		               
		               if(!CommonUtil.isRequestSuccessful(naNreloadPolicy)) {
		            	   strResult = "ReloadPolicy config : fail";
		               }else {
		            	   strResult = "success";
		               }
		        }
			}else { //single
				String reloadPolicy = SocketUtil.nasyncRequest(1022,ConstUtil.RPC_POLICY, na_ip, ConstUtil.CONNECT_FAIL_CNT0);
				
				if(!CommonUtil.isRequestSuccessful(reloadPolicy)) {
					 strResult = "ReloadPolicy config : fail";
				}else {
		               strResult = "success";
		        }
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Cvip Sync Err " + e);
		}
		
		logger.info("Cvip Sync End");
		
		return new ModelAndView("protocol/cvip_list");
	}
	
	@RequestMapping(value = "/cvipExcel", method = RequestMethod.POST)
	public ModelAndView admLogExcelProcess(HttpServletRequest request, HttpServletResponse response, CvipListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("protocol/protocol_list");
		
		String type = vo.getType();
		List<CvipFrameVO> cvipFrameList = null;
		List<CvipFrameMembVO> cvipFrameMemberList = null;
		List<CvipTypeVO> cvipTypeList = null;
		List<CvipTypeMembVO> cvipTypeMemberList = null;
		
		if (!type.equals("type")) {
			cvipFrameList = cvipMapper.selectCvipFrameExcel(vo);
			cvipFrameMemberList = cvipMapper.selectCvipFrameMember(vo);
			cvipTypeList = cvipMapper.selectCvipType(vo);
			cvipTypeMemberList = cvipMapper.selectCvipTypeMember(vo);
			
			try {
				String realName = "cvip.xls";
				SaveExcel(cvipFrameList, cvipFrameMemberList, cvipTypeList, cvipTypeMemberList, realName);
				File fileContext = new File(realName);
				if (fileContext.exists()) {
					mav = new ModelAndView(new FileView());
					mav.addObject("sv_name", realName);
					mav.addObject("dw_name", "cvip.xls");
					mav.addObject("dw_type", "attachment");
					return mav;
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			
			vo.setCvipFrameMemberList(cvipFrameMemberList);
			vo.setCvipTypeList(cvipTypeList);
			vo.setCvipTypeMemberList(cvipTypeMemberList);
		} else {
			cvipFrameList = cvipMapper.selectCvipFrame(vo);
			
			try {
				String realName = "cvip.xls";
				SaveExcel(cvipFrameList, realName);
				File fileContext = new File(realName);
				if (fileContext.exists()) {
					mav = new ModelAndView(new FileView());
					mav.addObject("sv_name", realName);
					mav.addObject("dw_name", "cvip.xls");
					mav.addObject("dw_type", "attachment");
					return mav;
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}

		vo.setCvipFrameList(cvipFrameList);
		mav.addObject("cvipListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<CvipFrameVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("CVIP 관리");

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
			for (CvipFrameVO vo : listVO) {
				row = sheet.createRow(i+1);

//				Cell cell2 = row.createCell(0);
//				cell2.setCellValue(vo.getHeader_size());
//				cell2.setCellStyle(cellStyle);
//
//				cell2 = row.createCell(1);
//				cell2.setCellValue(vo.getLen_col_no());
//				cell2.setCellStyle(cellStyle);
//				
//				cell2 = row.createCell(2);
//				cell2.setCellValue(vo.getType_col_no());
//				cell2.setCellStyle(cellStyle);
//				
//				cell2 = row.createCell(3);
//				cell2.setCellValue(vo.getType_value());
//				cell2.setCellStyle(cellStyle);
				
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
	
	private void SaveExcel(List<CvipFrameVO> listVO, List<CvipFrameMembVO> listVO2, List<CvipTypeVO> listVO3, List<CvipTypeMembVO> listVO4, String filePath) {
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
			for (CvipFrameVO vo : listVO) {
				row = sheet.createRow(i+1);

				cell = row.createCell(0);
//				cell.setCellValue(vo.getHeader_size());
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(1);
//				cell.setCellValue(vo.getLen_col_no());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(2);
//				cell.setCellValue(vo.getType_col_no());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(3);
//				cell.setCellValue(vo.getType_value());
//				cell.setCellStyle(cellStyle);
				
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
				List<CvipFrameMembVO> vo = listVO2;
				List<CvipTypeVO> vo2 = listVO3;
				List<CvipTypeMembVO> vo3 = listVO4;
				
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
//					cell.setCellValue(vo2.get(k).getCol_no());
//					cell.setCellStyle(cellStyle);
//					
//					cell = row.createCell(8);
//					if (vo2.get(k).getCol_type() == 1 ) {
//						cell.setCellValue("Integer");
//					} else if (vo2.get(k).getCol_type() == 2 ) {
//						cell.setCellValue("Float");
//					} else if (vo2.get(k).getCol_type() == 3 ) {
//						cell.setCellValue("Double");
//					} else if (vo2.get(k).getCol_type() == 4 ) {
//						cell.setCellValue("Text");
//					} else if (vo2.get(k).getCol_type() == 5 ) {
//						cell.setCellValue("Hexa");
//					} else {
//						cell.setCellValue(vo2.get(k).getCol_type());
//					}
//					cell.setCellStyle(cellStyle);
//					
//					cell = row.createCell(9);
//					cell.setCellValue(vo2.get(k).getCol_len());
//					cell.setCellStyle(cellStyle);
//					
//					cell = row.createCell(10);
//					cell.setCellValue(vo2.get(k).getCol_name());
//					cell.setCellStyle(cellStyle);
//					
//					cell = row.createCell(11);
//					if (vo2.get(k).getValid_type() == 0 ) {
//						cell.setCellValue("None");
//					} else if (vo2.get(k).getValid_type() == 1 ) {
//						cell.setCellValue("List");
//					} else if (vo2.get(k).getValid_type() == 2 ) {
//						cell.setCellValue("Regx");
//					} else {
//						cell.setCellValue(vo2.get(k).getValid_type());
//					}
//					cell.setCellStyle(cellStyle);
//					
//					cell = row.createCell(12);
//					cell.setCellValue(vo2.get(k).getValid_value());
//					cell.setCellStyle(cellStyle);
//					
//					cell = row.createCell(13);
//					if (vo2.get(k).getAllow() == 0) {
//						cell.setCellValue("미사용");
//					} else if (vo2.get(k).getAllow() == 1) {
//						cell.setCellValue("허용");
//					} else if (vo2.get(k).getAllow() == 2) {
//						cell.setCellValue("차단");
//					} else {
//						cell.setCellValue(vo2.get(k).getAllow());
//					}
//					cell.setCellStyle(cellStyle);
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
