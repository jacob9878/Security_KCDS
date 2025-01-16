package com.secrab.na.controller.policy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.IpPoolMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.IpPoolListVO;
import com.secrab.na.vo.IpPoolVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class IpPoolController {
	private static Logger logger = LoggerFactory.getLogger(IpPoolController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.IpPoolMapper")
	IpPoolMapper ipPoolMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	/**
	 * IP 대역 조회
	 * @param req
	 * @param res
	 * @param vo
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/ipPool"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView policyListView (HttpServletRequest req, HttpServletResponse res, 
													  @ModelAttribute("ipPoolListInfo") IpPoolListVO vo, HttpSession httpSession) 
													throws Exception {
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
			logger.info("ipPoolList Session ID Check Start");
			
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
				logger.info("ipPoolList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/ipPool");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("ipPoolList Start");
						
						mav.setViewName("policy/ip_pool_list");
						
						int nTotalCount = ipPoolMapper.selectIpPoolCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						List<IpPoolVO> ipPoolList =  ipPoolMapper.selectIpPool(vo);
						vo.setIpPoolList(ipPoolList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						mav.addObject("ipPoolListInfo", vo);
						logger.info("ipPoolListInfo End");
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
	
	/**
	 * IP 대역 조회
	 * @param req
	 * @param res
	 * @param vo
	 * @param params
	 * @param redirectAttributes
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/ipPool"}, method= {RequestMethod.POST})
	public String ipPoolListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("ipPoolListInfo") IpPoolListVO vo, 
								  Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("ipPoolList Redirect Start");
		if(null != params) {
			vo = (IpPoolListVO) params.get("ipPoolListInfo");
		}
		
		redirectAttributes.addFlashAttribute("ipPoolListInfo", vo);
		
		String encdeSessionID = "";
		try {
			encdeSessionID = Pbkdf2PasswordEncoderUtil.encode(httpSession.getId());
			
		} catch (Exception e) {
			try {
				elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1)
						 .type(ConstUtil.GENERAL).code(0).message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
			} catch (IOException ioe) {
				logger.error(ioe.getMessage());
			}
		}
		
		logger.info("ipPoolList Redirect End");
		
		return "redirect:/ipPool?"+encdeSessionID;
	}
	
	/**
	 * IP 대역 수정 값 가져오기
	 * @param req
	 * @param res
	 * @param ipPool
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/ipPoolModifyView"}, method= {RequestMethod.POST})
	public @ResponseBody List<IpPoolVO> ipPoolModifyView (HttpServletRequest req, HttpServletResponse res, 
			@RequestBody Map<String, Object> ipPool) throws Exception {
		List<IpPoolVO> ipPoolList = new ArrayList<IpPoolVO>();
		
		try {
		logger.info("ipPoolModifyView Start");
		ipPoolList =  ipPoolMapper.selectIpPoolModifyView(ipPool);
		} catch (Exception e) {
		logger.error("ipPoolModifyView Err " + e);
		} 
		logger.info("ipPoolModifyView End");
		
		return ipPoolList;
	}
	
	/**
	 * IP 대역 등록
	 * @param req
	 * @param res
	 * @param ipPool
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/ipPoolRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> ipPoolRegist (HttpServletRequest req, HttpServletResponse res, 
														   @RequestBody Map<String, Object> ipPool, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		
		IpPoolVO vo = new IpPoolVO();
		ObjectMapper objectMapper = new ObjectMapper();
		vo = objectMapper.convertValue(ipPool, IpPoolVO.class);
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			ipPoolMapper.insIpPool(vo);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", vo.getMsg()));
			strResult = "success";
		} catch (Exception e) {
			logger.error(e.getMessage());
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		return retMap;
	}
	
	/**
	 * IP 대역 수정
	 * @param req
	 * @param res
	 * @param ipPool
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/ipPoolModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> ipPoolModify (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> ipPool, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		
		IpPoolVO vo = new IpPoolVO();
		ObjectMapper objectMapper = new ObjectMapper();
		vo = objectMapper.convertValue(ipPool, IpPoolVO.class);
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			ipPoolMapper.updIpPool(vo);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Udp", vo.getMsg()));
			strResult = "success";
		} catch (Exception e) {
			logger.error(e.getMessage());
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		return retMap;
	}
	
	@RequestMapping(value={"/ipPoolDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> ipPoolDelete (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> ipPool, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		
		IpPoolVO vo = new IpPoolVO();
		ObjectMapper objectMapper = new ObjectMapper();
		vo = objectMapper.convertValue(ipPool, IpPoolVO.class);
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			ipPoolMapper.delIpPool(vo);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Udp", vo.getMsg()));
			strResult = "success";
		} catch (Exception e) {
			logger.error(e.getMessage());
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		return retMap;
	}
}
