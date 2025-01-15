package com.secrab.na.controller.main;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmPolicyVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class ViewController {
	private static Logger logger = LoggerFactory.getLogger(ViewController.class);
	private final ElasticService elasticService;
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@RequestMapping(value= {"/","/login"})
	public String index() throws Exception {
		return "login/login";
	}
	
	@RequestMapping(value= {"/duplicate"})
	public String duplicate(HttpServletRequest req) throws Exception {
		ReturnVO retVO = (ReturnVO) req.getSession().getAttribute("ret");
		AdmUserVO admUserVO = (AdmUserVO) req.getSession().getAttribute("user");
		String msg = retVO.getError().replace("<br>", "");
		
		//로그아웃 이력 기록
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(admUserVO.getId(), admUserVO.getIp(), "Logout", msg));
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		req.getSession().removeAttribute("user");
		
		return "login/duplicate";
	}
	
	@RequestMapping(value= {"/errlogout"})
	public String errlogout(HttpServletRequest req, HttpServletResponse res) throws Exception {
		String userid = (String) req.getSession().getAttribute(SessionConfig.USER_ID_KEY);
		String ip = CommonUtil.getIp(req);
		ReturnVO retVO = new ReturnVO();
		
		retVO.setError(MsgUtil.getCodeMsg("SE002", 0, ip, 1, userid));
		
		String msg = retVO.getError().replace("<br>", "");
		
		//사용자 세션 삭제
    	userMapper.delAdmSession(userid);
    	
    	//로그아웃 이력 기록
		logMapper.insAdmActionLog(new AdmActionLogVO(userid, ip, "Logout", msg));
		
		SessionConfig.removeSession(req.getSession().getId());
		req.getSession().setAttribute("ret", retVO);
		
		return "redirect:/login";
	}
	
	@RequestMapping(value= "/firstLogin")
	public String firstLogin() throws Exception {
		return "login/firstLogin";
	}
	
	@RequestMapping(value= "/error/error4")
	public String err404(HttpServletRequest req) throws Exception {
		ReturnVO retVO = (ReturnVO) req.getSession().getAttribute("ret");
		String msg = (retVO != null ? retVO.getError().replace("<br>", "") : "");
		
		//로그아웃 이력 기록
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO("unknown", CommonUtil.getIp(req), "Logout", msg));
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return "error/404";
	}
	
	@RequestMapping(value= "/error/error")
	public String err() throws Exception {
		return "error/error";
	}
	
	@RequestMapping(value= "/error/error5")
	public String err405() throws Exception {
		return "error/405";
	}
	
	@RequestMapping(value= "/error/error3")
	public String err403() throws Exception {
		return "error/403";
	}
	
	@RequestMapping(value= "/error/error_access")
	public String noAccess() throws Exception {
		return "error/error_access";
	}
	
	@RequestMapping(value= "/pswdChange")
	public String pswdChange() throws Exception {
		return "login/pswdChange";
	}
    
    @RequestMapping(value= "/main")
    public String dashboard(HttpServletRequest req, HttpServletResponse res, HttpSession httpSession) throws Exception {
    	String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		if(sessionChk.equals("OK") == false) {
			return sessionChk;
		}
//		else {
//			//ip setting
//			String cdsIp = proxyConfigMapper.selectProxyConfigValue("cds_ip");
//			String naIp = CommonUtil.getHostAddr("localhost");
//			
//			//na pair mode 0 : single, 1: pair
//            int pairMode = userMapper.selNaPairMode();
//			
//			MultiThreadUtil.start(cdsIp, naIp, pairMode);
//		}
        return "main/dashboard";
    }
	
	@RequestMapping(value= "/trafficStats")
	public String trafficStats() throws Exception {
		return "stats/traffic_stats";
	}
	
	@RequestMapping(value= "/accessControlStats")
	public String accessControlStats() throws Exception {
		return "stats/access_control_stats";
	}
	
	@RequestMapping(value= "/securityControlStats")
	public String securityControlStats() throws Exception {
		return "stats/security_control_stats";
	}
	
	@RequestMapping(value= "/pswdDictionary")
	public Map<String, Object> pswdDictionary() throws Exception {
		List<String> pswdDictionaryList = new ArrayList<String>();
		Map<String, Object> map = new HashMap<>();
		String array[] = {"qwe123!@#", "qwe123#@!", "1q2w3e4r", "q1w2e3r4", "q1w2e3r4t5y6", "~!@#$%^&*()", "admin12345678!", "admin12345678@", "idc!QASW@"}; //사전 정의 Password
		
		for (int i = 0; i < array.length; i++) {
			pswdDictionaryList.add(i, array[i]);
		}
		
		map.put("pswdDictionaryList", pswdDictionaryList);
		
		return map;
	}
	
	@RequestMapping(value={"/admPswdChange"}, method=RequestMethod.POST)
	public @ResponseBody int admPswdChangeProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> param, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) param.get("msg");
		int result = 0;
		
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		if(sessionChk.equals("OK")) {
			AdmUserVO vo = new AdmUserVO();
			AdmUserVO userLogVO = new AdmUserVO();
			String id = (String) param.get("id");
			String pswd = (String) param.get("pswd");
			String beforePswd = (String) param.get("pswd_before");
			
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
			
			try {
				logger.info("Admin Password Change Start");
				
				String usePswd = userMapper.selAdmPswdChk(param);
				
				boolean isValidPassword = false;
				try {
					isValidPassword = Pbkdf2PasswordEncoderUtil.matches(beforePswd, usePswd);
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
				
				if(isValidPassword != false) {
					//비밀번호 정책 가져오기
					List<AdmPolicyVO> pswdPolicyList = userMapper.selAdmPolicy(new AdmPolicyVO());
					Map<String, String> pswdPolicy = pswdPolicyList.stream().collect(Collectors.toMap(AdmPolicyVO::getPkey, AdmPolicyVO::getValue));
					vo.setAdm_history(Integer.parseInt(pswdPolicy.get("pswd_history")));
					vo.setId(id);
					
					//비밀번호 정책 설정이 0이 아닌경우에 체크한다.
					if (vo.getAdm_history() > 0) {
						//비밀번호 변경 이력 확인
						List<String> pswdHistoryList = logMapper.selAdminPswdHistoryChk(vo);
						
						for (String pswdHash : pswdHistoryList) {
							try {
								isValidPassword = Pbkdf2PasswordEncoderUtil.matches(pswd, pswdHash);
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
							
							if (isValidPassword) {
								result = -2;
								break;
							}
						}
					}
					
					if (result == 0) {
						vo.setId(id);
						vo.setPswd(encdePswd);
						
						userLogVO.setId2(id);
						userLogVO.setPswd(encdePswd);
						
						userMapper.updAdmPswd(vo);
						logMapper.insAdmPswdHistory(userLogVO);
						logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
						result = 1;
					}
				} else {
					result = -1;
				}
				
			} catch (Exception e) {
				logger.error("Admin Password Change Err " + e);
			}
			
			logger.info("Admin Password Change End");
		} else {
			res.sendRedirect(sessionChk);
		}
		
		return result;
	}
}
