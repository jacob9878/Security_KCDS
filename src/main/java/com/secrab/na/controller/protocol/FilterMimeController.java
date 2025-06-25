package com.secrab.na.controller.protocol;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.simple.JSONArray;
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
import com.secrab.na.mapper.na.FilterMimeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.MimeTypeMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.FilterMimeListVO;
import com.secrab.na.vo.FilterMimeVO;
import com.secrab.na.vo.MimeTypeListVO;
import com.secrab.na.vo.MimeTypeVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class FilterMimeController {
	private static Logger logger = LoggerFactory.getLogger(FilterMimeController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.FilterMimeMapper")
	FilterMimeMapper filterMimeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MimeTypeMapper")
	MimeTypeMapper mimeTypeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	/**
	 * mime type setting get list
	 * @param req
	 * @param res
	 * @param vo
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/protocol/mime_type"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView menuListView (HttpServletRequest req, HttpServletResponse res, 
													@ModelAttribute("mimeTypeListInfo") MimeTypeListVO vo, @ModelAttribute("filterMimeListInfo") MimeTypeListVO fmVO, HttpSession httpSession){
		ModelAndView mav = new ModelAndView();
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		
		try {
			logger.info("filterMimeList Start");
			String sessionId = userMapper.selAdmSessionIp(userVO.getIp()).get(0).getAdm_session_id();
			int errCode = CommonUtil.checkSecurity(req, res, userVO, sessionId, 0);
			if (  errCode > 200 ) {
				mav.setViewName(CommonUtil.errorPage(errCode));
			}else {
				if(sessionChk.equals("OK")) {
					mav.setViewName("protocol/filter_mime_list");
					
					// mime_type_list 목록
					List<MimeTypeVO> mimeList = filterMimeMapper.selectMimeTypeList(vo);
					
					int nTotalCount = filterMimeMapper.selectMimeTypeLCnt(vo);
					vo.setMimeTypeList(mimeList);
					vo.setCount(nTotalCount);
					
					//filter_mime list 목록
					List<MimeTypeVO> filterMimeList = filterMimeMapper.selectFilterMime(fmVO);
					
					int nFmTotalCount = filterMimeMapper.selectFilterMimeCnt(fmVO);
					
					fmVO.setFilterMimeList(filterMimeList);
					fmVO.setCount(nFmTotalCount);
					
						
					
					mav.addObject("mimeTypeListInfo", vo);
					
					mav.addObject("filterMimeListInfo", fmVO);
				        
					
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
		}catch( Exception e ) {
			logger.error(e.getMessage());
			mav.setViewName("error/405");
		}
		logger.info("filterMimeList End");
		return mav;
	}
	
	@RequestMapping(value={"/protocol/mime_type"}, method= {RequestMethod.POST})
	public String menuListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("mimeListInfo") MimeTypeListVO vo, 
								RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("mimeListInfo Redirect Start");
		redirectAttributes.addFlashAttribute("mimeListInfo", vo);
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
		logger.info("mimeListInfo Redirect End");
		return "redirect:/protocol/mime_type?"+encdeSessionID;
	}
	
	/**
	 * mime_type_list insert
	 * @param req
	 * @param res
	 * @param mimeType
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/filterMimeRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> mimeTypeRegist (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> filterMime, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = filterMime.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("filterMime Insert Start");
			filterMimeMapper.insFilterMime(filterMime);
			strResult = "success";
		} catch (Exception e) {
			logger.error("filterMime Insert Err " + e);
			strResult = "error";
			msg =e.getMessage();
		}
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
		}catch (Exception e) {
			logger.error("insAdmActionLog err :"+e.getMessage());
			strResult = "error";
			msg = "insAdmActionLog err :"+e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("filterMime Insert End");
		return retMap;
	}
	
	/**
	 * mime_type_list update
	 * @param req
	 * @param res
	 * @param mimeType
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/filterMimeModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> mimeTypeModify (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> filterMime, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = filterMime.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("filterMime Update Start");
			filterMimeMapper.updFilterMime(filterMime);
			strResult = "success";
		} catch (Exception e) {
			logger.error("filterMime Update Err " + e);
			strResult = "error";
			msg = e.getMessage();
		}
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
		}catch (Exception e) {
			logger.error("insAdmActionLog err :"+e.getMessage());
			strResult = "error";
			msg = "insAdmActionLog err :"+e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("filterMime Update End");
		return retMap;
	}
	/**
	 * mime_type_list delete
	 * @param req
	 * @param res
	 * @param mimeType
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/filterMimeDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> mimeTypeDelete (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> filterMime, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = filterMime.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("filterMime Delete Start");
			filterMimeMapper.delFilterMime(filterMime);
			strResult = "success";
		} catch (Exception e) {
			logger.error("filterMime Delete Err " + e);
			strResult = "error";
			msg = e.getMessage();
		}
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
		}catch (Exception e) {
			logger.error("insAdmActionLog err :"+e.getMessage());
			strResult = "error";
			msg = "insAdmActionLog err :"+e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("filterMime Delete End");
		return retMap;
	}
}
