package com.secrab.na.controller.protocol;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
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
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CvipFrameMembVO;
import com.secrab.na.vo.CvipFrameVO;
import com.secrab.na.vo.CvipListVO;
import com.secrab.na.vo.CvipTypeMembVO;
import com.secrab.na.vo.CvipTypeVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class CvipController {
	private static Logger logger = LoggerFactory.getLogger(CvipController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.CvipMapper")
	CvipMapper cvipMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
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
	
	@RequestMapping(value={"/protocol/cvip"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView cvipListView (HttpServletRequest req, HttpServletResponse res, 
													@ModelAttribute("cvipListInfo") CvipListVO vo, HttpSession httpSession){
		ModelAndView mav = new ModelAndView();
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		
		try {
			logger.info("cvipList Start");
			String sessionId = userMapper.selAdmSessionIp(userVO.getIp()).get(0).getAdm_session_id();
			int errCode = CommonUtil.checkSecurity(req, res, userVO, sessionId, 0);
			if (  errCode > 200 ) {
				mav.setViewName(CommonUtil.errorPage(errCode));
			}else {
				if(sessionChk.equals("OK")) {
					mav.setViewName("protocol/cvip_list");
					if ( vo.getVersion_idx() > 0) {
						// frame
						vo.setFrameCount(cvipMapper.selectCvipFrameCnt(vo));
						List<CvipFrameVO> frameList = cvipMapper.selectCvipFrame(vo);
						vo.setCvipFrameList(frameList);
						if (vo.getFrameCount() > 0 ) {
							//frame member
							vo.setFrame_idx(frameList.get(0).getFrame_idx());
							vo.setFrameMemCount(cvipMapper.selectCvipFrameMemberCnt(vo));
							vo.setCvipFrameMemberList(cvipMapper.selectCvipFrameMember(vo));
							//type
							vo.setTypeCount(cvipMapper.selectCvipTypeCnt(vo));
							vo.setCvipTypeList(cvipMapper.selectCvipType(vo));
							//type member
							if ( vo.getType_idx() > 0 || vo.getTypeCount() > 0) {
								if ( vo.getType_idx() < 1 ) {
									vo.setType_idx(vo.getCvipTypeList().get(0).getType_idx());
								}
								vo.setTypeMemCount(cvipMapper.selectCvipTypeMemberCnt(vo));
								vo.setCvipTypeMemberList(cvipMapper.selectCvipTypeMember(vo));
							}
							else {
								vo.setTypeMemCount(0);
							}
						}
					}
					mav.addObject("cvipListInfo", vo);
				}else {
					if(sessionChk.equals("duplicate")) {
						//사용자 세션 삭제
				    	userMapper.delAdmSession(userVO.getId());
				    	ReturnVO retVO = new ReturnVO();
						SessionConfig.removeSession(req.getSession().getId());
		    			retVO.setError(MsgUtil.getCodeMsg("LO021"));
		    			req.getSession().setAttribute("ret", retVO);
		    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), userVO.getIp(), "Logout", MsgUtil.getCodeMsg("LO021")));
						req.getSession().removeAttribute("user");
						mav.setViewName("login/duplicate");
					} else {
						mav.setViewName(sessionChk);
					}
				}
			}
		}
		catch (Exception e) {
			e.printStackTrace();
			logger.error("cvipList select Error : "+e.getMessage());
			mav.setViewName("error/405");
		}
		logger.info("cvipList End");
		return mav;
	}
	
	@RequestMapping(value={"/protocol/cvip"}, method= {RequestMethod.POST})
	public String cvipListView (HttpServletRequest req, HttpServletResponse res, 
								@ModelAttribute("cvipListInfo") CvipListVO vo, RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("cvipList Redirect Start");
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
		return "redirect:/protocol/cvip?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/cvipFrameRegist"}, method=RequestMethod.POST)
	public @ResponseBody HashMap<String, String> cvipFrameRegistProcess (HttpServletRequest req, HttpServletResponse res, 
																	@RequestBody Map<String, Object> cvip, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		logger.info("Cvip Frame Insert Start");
		try {
			cvipMapper.insCvipFrame(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			strResult = "success";
			
		} catch (Exception e) {
			logger.error("Cvip Frame Insert Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Frame Insert End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipFrameModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<CvipFrameVO> cvipFrameModifyView (HttpServletRequest req, HttpServletResponse res, 
																@RequestBody Map<String, Object> cvip) {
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
	public @ResponseBody HashMap<String, String> cvipFrameModifyProcess (HttpServletRequest req, HttpServletResponse res, 
																		@RequestBody Map<String, Object> cvip, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		logger.info("Cvip Frame Modify Start");
		try {
			cvipMapper.uptCvipFrame(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Cvip Frame Modify Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Frame Modify End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipFrameDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> cvipFrameDeleteProcess (HttpServletRequest req, HttpServletResponse res, 
												@RequestBody Map<String, Object> cvip, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		logger.info("Cvip Frame Delete Start");
		try {
			cvipMapper.delCvipFrame(cvip);
			cvipMapper.delCvipTypeGrp(cvip);
			cvipMapper.delCvipFrameMemberGrp(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Cvip Frame Delete Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Frame Delete End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipFrameMemberRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> cvipFrameMemberRegistProcess (HttpServletRequest req, HttpServletResponse res, 
														@RequestBody Map<String, Object> cvip, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		logger.info("Cvip Frame Member Insert Start");
		try {
			int frameIdx = Integer.parseInt(cvip.get("frame_idx").toString());
			cvipMapper.insCvipFrameMember(cvip);
			//cvipFrame header size update
			int len = cvipMapper.selectCvipFrameMemberHeadCnt(cvip);
			CvipFrameVO vo = new CvipFrameVO();
			vo.setFrame_head_size(len);
			vo.setFrame_idx(frameIdx);
			cvipMapper.uptCvipFrameHeadSize(vo);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Cvip Frame Member Insert Err " + e);
			msg = e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Frame Member Insert End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipFrameMemberModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<CvipFrameMembVO> cvipFrameMemberModifyView (@RequestBody Map<String, Object> cvip) {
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
	public @ResponseBody Map<String, String> cvipFrameMemberModifyProcess (HttpServletRequest req, HttpServletResponse res, 
																			@RequestBody Map<String, Object> cvip, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		logger.info("Cvip Frame Member Modify Start");
		try {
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
		} catch (Exception e) {
			logger.error("Cvip Frame Member Modify Err " + e);
		}

		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Frame Modify Member End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipFrameMemberDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> cvipFrameMemberDeleteProcess (HttpServletRequest req, HttpServletResponse res, 
													 @RequestBody Map<String, Object> cvip, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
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
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
		} catch (Exception e) {
			logger.error("Cvip Frame Member Delete Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Frame Member Delete End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipTypeRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> cvipTypeRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> cvip, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		logger.info("Cvip Type Insert Start");
		try {
			cvipMapper.insCvipType(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			strResult = "success";
			
		} catch (Exception e) {
			logger.error("Cvip Type Insert Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Type Insert End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipTypeModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<CvipTypeVO> cvipTypeModifyView (@RequestBody Map<String, Object> cvip) {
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
	public @ResponseBody Map<String, String> cvipTypeModifyProcess (HttpServletRequest req, HttpServletResponse res, 
																	@RequestBody Map<String, Object> cvip, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("Cvip Type Modify Start");
			cvipMapper.uptCvipType(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
		} catch (Exception e) {
			logger.error("Cvip Type Modify Err " + e);
		}

		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Type Modify End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipTypeDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> cvipTypeDeleteProcess (HttpServletRequest req, @RequestBody Map<String, Object> cvip, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("Cvip Type Delete Start");
			
			cvipMapper.delCvipType(cvip);
			//type member 삭제
			cvipMapper.delCvipTypeMemberGrp(cvip);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Cvip Type Delete Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Type Delete End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipTypeMemberRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> cvipTypeMemberRegistProcess (HttpServletRequest req, HttpServletResponse res, 
																		 @RequestBody Map<String, Object> cvip, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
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
			
			if(colKind == 1) {
				cvipMapper.uptCvipTypeHeadSize(vo);
			} else {
				cvipMapper.uptCvipTypeBodySize(vo);
			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
		} catch (Exception e) {
			logger.error("Cvip Type Member Insert Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		
		logger.info("Cvip Type Member Insert End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipTypeMemberModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<CvipTypeMembVO> cvipTypeMemberModifyView (@RequestBody Map<String, Object> cvip) {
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
	public @ResponseBody Map<String, String> cvipTypeMemberModifyProcess (HttpServletRequest req, HttpServletResponse res, 
													@RequestBody Map<String, Object> cvip, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		logger.info("Cvip Type Member Modify Start");
		try {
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
		} catch (Exception e) {
			logger.error("Cvip Type Member Modify Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Type Member Modify End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipTypeMemberDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> cvipTypeMemberDeleteProcess (HttpServletRequest req, HttpServletResponse res, 
																		@RequestBody Map<String, Object> cvip, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		logger.info("Cvip Type Member Delete Start");
		try {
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
			
			if(colKind == 1) {
				cvipMapper.uptCvipTypeHeadSize(vo);
			} else {
				cvipMapper.uptCvipTypeBodySize(vo);
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
		} catch (Exception e) {
			logger.error("Cvip Type Member Delete Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Type Member Delete End");
		return retMap;
	}
	
	@RequestMapping(value={"/cvipSync"}, method=RequestMethod.POST)
	public @ResponseBody HashMap<String, String> cvipSyncProcess (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> cvip, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) cvip.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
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
		} catch (Exception e) {
			logger.error("Cvip Sync Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Cvip Sync End");
		return retMap;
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

			for (int i = 1; i < listVO.size(); i++) {
				row = sheet.createRow(i+1);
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

			for (int i = 1; i < listVO.size(); i++) {
				row = sheet.createRow(i+1);
				cell = row.createCell(0);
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
