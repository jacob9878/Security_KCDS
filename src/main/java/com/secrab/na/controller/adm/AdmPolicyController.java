package com.secrab.na.controller.adm;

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
import lombok.RequiredArgsConstructor;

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
import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.AdmPolicyMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.scheduler.SchedulerRunner;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.AdmPolicyListVO;
import com.secrab.na.vo.AdmPolicyVO;
import com.secrab.na.vo.AdmSessionVO;

@EnableScheduling
@Controller
@RequiredArgsConstructor
public class AdmPolicyController {
	private static Logger logger = LoggerFactory.getLogger(AdmPolicyController.class);
	private final ElasticService elasticService;
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
	SchedulerRunner runner;
	
	@Resource(name="com.secrab.na.mapper.na.AdmPolicyMapper")
	AdmPolicyMapper admPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/admPolicy"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView admPolicyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("admPolicyListInfo") AdmPolicyListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("admPolicyList Session ID Check Start");
			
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
				logger.info("admPolicyList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/admPolicy");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("admPolicyList Start");
						
						mav.setViewName("adm/adm_policy_list");
						
						int nTotalCount = admPolicyMapper.selectAdmPolicyCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<AdmPolicyVO> admPolicyList = admPolicyMapper.selectAdmPolicy(vo);
						
						HashMap<String, String> config = ConfigUtil.getConfigData("web");
						String username = config.get("user");
						vo.setAdmPolicyMailUser(username);
						
						vo.setAdmPolicyList(admPolicyList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						//RSA
						SecureRandom secureRandom = new SecureRandom();
						KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
						generator.initialize(2048, secureRandom);
						KeyPair keyPair = generator.genKeyPair();
						KeyFactory keyFactory = KeyFactory.getInstance("RSA");
						PublicKey publicKey = keyPair.getPublic();
						PrivateKey privateKey = keyPair.getPrivate();
							
						httpSession.setAttribute("_RSA_WEB_Key_", privateKey);   //세션에 RSA 개인키를 세션에 저장한다.
						RSAPublicKeySpec publicSpec = (RSAPublicKeySpec) keyFactory.getKeySpec(publicKey, RSAPublicKeySpec.class);
						String publicKeyModulus = publicSpec.getModulus().toString(16);
						String publicKeyExponent = publicSpec.getPublicExponent().toString(16);
					 
						req.setAttribute("RSAModulus", publicKeyModulus); 
						req.setAttribute("RSAExponent", publicKeyExponent);
						
						mav.addObject("admPolicyListInfo", vo);
						
						logger.info("admPolicyList End");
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
	
	@RequestMapping(value={"/admPolicy"}, method= {RequestMethod.POST})
	public String admPolicyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("admPolicyListInfo") AdmPolicyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("admPolicyList Redirect Start");
		
		if(null != params) {
			vo = (AdmPolicyListVO) params.get("admPolicyListInfo");
		}
		
		redirectAttributes.addFlashAttribute("admPolicyListInfo", vo);
		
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
		
		logger.info("admPolicyList Redirect End");
		
		return "redirect:/admPolicy?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/admPolicyModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<AdmPolicyVO> admPolicyModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy) throws Exception {
		List<AdmPolicyVO> admPolicyList = new ArrayList<AdmPolicyVO>();
		int pswdLen = 0;
		
		try {
			logger.info("AdmPolicyModifyView Start");
			
			admPolicyList = admPolicyMapper.selectAdmPolicyModifyView(policy);
			
			//password 최대길이
			pswdLen = admPolicyMapper.selectPswdLength();
			admPolicyList.get(0).setPswd_len(pswdLen);
			
			//메일 서버 계정
			HashMap<String, String> config = ConfigUtil.getConfigData("web");
			String username = config.get("user");
			admPolicyList.get(0).setMail_user(username);
		} catch (Exception e) {
			logger.error("AdmPolicyModifyView Err " + e);
		} 
		
		logger.info("AdmPolicyModifyView End");
		
		return admPolicyList;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/admPolicyModify"}, method=RequestMethod.POST)
	public ModelAndView admPolicyModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg = (String) policy.get("msg");
		int confChk = 0; //0일 시 DB 저장
		
		AdmPolicyVO vo = new AdmPolicyVO();
		int value_chk = (int) policy.get("value_chk");
		
		if(value_chk == 1) {
			String pswd = (String) policy.get("value");
			String encdePswd = "";
			try {
				encdePswd = Pbkdf2PasswordEncoderUtil.encode(pswd);
				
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
			
			vo.setValue(encdePswd);
		} else if(value_chk == 3 ) {
			String pswd = (String) policy.get("value");
			PrivateKey privateKey = (PrivateKey) httpSession.getAttribute("_RSA_WEB_Key_"); //세션에 저장된 개인키를 가져온다.
			pswd = CommonUtil.decryptRsa(privateKey, pswd); //복호화
			vo.setValue(pswd);
			
			confChk = 1; 
		}
		else {
			vo.setValue((String) policy.get("value"));
		}
		
		String pkey = (String) policy.get("pkey");
		
		vo.setPkey_note((String) policy.get("pkey_note"));
		vo.setUse_yn((int) policy.get("use_yn"));
		vo.setNote((String) policy.get("note"));
		vo.setPkey(pkey);
		
		if(vo.getPkey().equals("mail_user")) {
			confChk = 2;
		}
		
		try {
			logger.info("AdmPolicy Modify Start");
			
			if(confChk > 0) {
				if(confChk > 1) {
					strResult = ConfigUtil.setWebConfigData("admin-email", "user",vo.getValue());
				} else {
					strResult = ConfigUtil.setWebConfigData("admin-email", "password",vo.getValue());
				}
			} else {
				admPolicyMapper.uptAdmPolicy(vo);
								
				if (value_chk == 2) {
					runner.restartScheduler();
				}
				
				//패스워드 최대길이 변경 시 
				if(pkey.equals("pswd_length")) {
					HttpSession session = req.getSession();
					AdmUserVO pswdVO = (AdmUserVO) session.getAttribute(SessionConfig.USER_INFO_KEY);
					pswdVO.setPswd_len(admPolicyMapper.selectPswdLength());
				}
				
                //세션타임아웃 변경 시
                if(pkey.equals("session_time")) {
                    Map<String, String> pswdPolicy = new HashMap<String, String>();
                    List<AdmPolicyVO> pswdPolicyList = userMapper.selAdmPolicy(new AdmPolicyVO());
                    pswdPolicy = pswdPolicyList.stream().collect(Collectors.toMap(AdmPolicyVO::getPkey, AdmPolicyVO::getValue));
                    pswdPolicy.remove("default_pswd");
                    req.getSession().setAttribute("adm_policy", new ObjectMapper().writeValueAsString(pswdPolicy));
                }
                
				strResult = "success";
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("AdmPolicy Modify Err " + e);
		}
		
		logger.info("AdmPolicy Modify End");
		
		return new ModelAndView("adm/adm_policy_list");
	}
}
