package com.secrab.na.controller.system;

import java.io.IOException;
import java.io.PrintWriter;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.RSAPublicKeySpec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.util.ConfigUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.scheduler.SchedulerRunner;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ProxyConfigListVO;
import com.secrab.na.vo.ProxyConfigVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.AdmSessionVO;

@EnableScheduling
@Controller
public class ProxyConfigController {
	private static Logger logger = LoggerFactory.getLogger(ProxyConfigController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
	SchedulerRunner runner;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/proxyConfig"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView proxyConfigListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("proxyConfigListInfo") ProxyConfigListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("proxyConfigList Session ID Check Start");
			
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
				logger.info("proxyConfigList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/proxyConfig");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("proxyConfigList Start");
						
						mav.setViewName("system/proxy_config_list");
						
						int nTotalCount = proxyConfigMapper.selectProxyConfigCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<ProxyConfigVO> proxyConfigList = proxyConfigMapper.selectProxyConfig(vo);
						
						vo.setProxyConfigList(proxyConfigList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						mav.addObject("proxyConfigListInfo", vo);
						
						logger.info("proxyConfigList End");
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
	
	@RequestMapping(value={"/proxyConfig"}, method= {RequestMethod.POST})
	public String proxyConfigListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("proxyConfigListInfo") ProxyConfigListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("proxyConfigList Redirect Start");
		
		if(null != params) {
			vo = (ProxyConfigListVO) params.get("proxyConfigListInfo");
		}
		
		redirectAttributes.addFlashAttribute("proxyConfigListInfo", vo);
		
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
		
		logger.info("proxyConfigList Redirect End");
		
		return "redirect:/proxyConfig?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/proxyConfigModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<ProxyConfigVO> proxyConfigModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy) throws Exception {
		List<ProxyConfigVO> proxyConfigList = new ArrayList<ProxyConfigVO>();
		int pswdLen = 0;
		
		try {
			logger.info("ProxyConfigModifyView Start");
			
			proxyConfigList = proxyConfigMapper.selectProxyConfigModifyView(policy);
			
			//password 최대길이
			pswdLen = proxyConfigMapper.selectPswdLength();
			proxyConfigList.get(0).setPswd_len(pswdLen);
			
			//메일 서버 계정
			HashMap<String, String> config = ConfigUtil.getConfigData("web");
			String username = config.get("user");
			proxyConfigList.get(0).setMail_user(username);
		} catch (Exception e) {
			logger.error("ProxyConfigModifyView Err " + e);
		} 
		
		logger.info("ProxyConfigModifyView End");
		
		return proxyConfigList;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/proxyConfigModify"}, method=RequestMethod.POST)
	public ModelAndView proxyConfigModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg = (String) policy.get("msg");
		int confChk = 0; //0일 시 DB 저장
		
		ProxyConfigVO vo = new ProxyConfigVO();
		int value_chk = (int) policy.get("value_chk");
		
		if(value_chk == 1) {
			String pswd = (String) policy.get("value");
			String encdePswd = "";
			try {
				encdePswd = Pbkdf2PasswordEncoderUtil.encode(pswd);
				
			} catch (Exception e) {
				try {
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
					         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
				} catch (IOException ioe) {
					logger.error(ioe.getMessage());
				}
			}
			
			vo.setValue(encdePswd);
		} else {
			vo.setValue((String) policy.get("value"));
		}
		
		String pkey = (String) policy.get("pkey");
		
		vo.setPkey_note((String) policy.get("pkey_note"));
		vo.setUse_yn((int) policy.get("use_yn"));
		vo.setNote((String) policy.get("note"));
		vo.setPkey(pkey);
		
		try {
			logger.info("ProxyConfig Modify Start");
			
			proxyConfigMapper.uptProxyConfig(vo);
							
			if (value_chk == 2) {
				runner.restartScheduler();
			}
            
			strResult = "success";
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("ProxyConfig Modify Err " + e);
		}
		
		logger.info("ProxyConfig Modify End");
		
		return new ModelAndView("system/proxy_config_list");
	}
}
