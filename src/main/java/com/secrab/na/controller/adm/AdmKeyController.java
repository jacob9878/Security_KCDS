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
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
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
import com.secrab.na.mapper.na.AdmKeyMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmKeyListVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;


@Controller
@RequiredArgsConstructor
public class AdmKeyController {
	private static Logger logger = LoggerFactory.getLogger(AdmKeyController.class);
	private static String os = System.getProperty("os.name").toLowerCase();
	private final ElasticService elasticService;
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.AdmKeyMapper")
	AdmKeyMapper admKeyMapper;
	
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
	
	@RequestMapping(value={"/admKey"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView admKeyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("admKeyListInfo") AdmKeyListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("admKeyList Session ID Check Start");
			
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
				logger.info("admKeyList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/admKey");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("admKeyList Start");
						
						mav.setViewName("adm/adm_key_list");
						
						switch (vo.getSelectAdmKeyMsg()) {
						case 1: vo.setSelectAdmKeyMsg2("키 생성");
							break;
						case 2: vo.setSelectAdmKeyMsg2("전체 키가져오기");
							break;
						case 3: vo.setSelectAdmKeyMsg2("전체 키내보내기");
							break;
						case 4: vo.setSelectAdmKeyMsg2("보안저장매체 키수령");
							break;
						default: vo.setSelectAdmKeyMsg2(" ");
							break;
						}
						
						int nTotalCount = admKeyMapper.selectAdmKeyCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						List<AdmActionLogVO> admKeyList = admKeyMapper.selectAdmKey(vo);
						vo.setSelectAdmKeyMsg2("보안저장매체 키 정보 변경");
						vo.setAdmKeyList(admKeyList);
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
					 
						
						//2025.1.21 추가 PAIR 모드 여부 체크
						String pair_useyn = admKeyMapper.selectPairmodeUseYN();
						
						
						req.setAttribute("RSAModulus", publicKeyModulus); 
						req.setAttribute("RSAExponent", publicKeyExponent);
						req.setAttribute("use_yn", pair_useyn);
						
						mav.addObject("admKeyListInfo", vo);
						
						logger.info("admKeyList End");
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
	
	@RequestMapping(value={"/admKey"}, method= {RequestMethod.POST})
	public String ipmacIpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("admKeyListInfo") AdmKeyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("admKeyList Redirect Start");
		
		if(null != params) {
			vo = (AdmKeyListVO) params.get("admKeyListInfo");
		}
		
		redirectAttributes.addFlashAttribute("admKeyListInfo", vo);
		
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
		
		logger.info("admKeyList Redirect End");
		
		return "redirect:/admKey?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/admKeyConn"}, method=RequestMethod.POST)
	public ModelAndView checkSumProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admKey, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String command = (String) admKey.get("command");
		String server = (String) admKey.get("server");
		String msg = (String) admKey.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("admKeyConn Start");
			
			if (os.contains("win")) { 
				strResult = "conn_fail";
			} else {
				String in = "";
				String ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
				
				
				if (command.equals("generate")) {
					// cds H를 선택한 경우
					if(server.equals("1")) {
						in = SocketUtil.syncRequest(1022, "sk "+command+"\n", ip);
					}
					// cds N를 선택한 경우
					else if(server.equals("2")) {
						in = SocketUtil.syncRequest(1023, "sk "+command+"\n", ip);
					}
					// Single 모드인 경우
					else {
						in = SocketUtil.syncRequest(1022, "sk "+command+"\n", ip);
					}
				} else {
					String pswd = (String) admKey.get("pswd");
					int index = (int) admKey.get("index");
					
					PrivateKey privateKey = (PrivateKey) httpSession.getAttribute("_RSA_WEB_Key_"); //세션에 저장된 개인키를 가져온다.
					pswd = CommonUtil.decryptRsa(privateKey, pswd);
					
					if (command.equals("issue")) {
						// cds H를 선택한 경우
						if(server.equals("1")) {
							in = SocketUtil.syncRequest(1022, "sk "+command+" "+pswd+" aria "+index+"\n", 2, ip);
							//na-sud.conf 값 저장
							ConfigUtil.setSudConfigData(index, pswd);
						}
						// cds N를 선택한 경우
						else if(server.equals("2")) {
							in = SocketUtil.syncRequest(1023, "sk "+command+" "+pswd+" aria "+index+"\n", 2, ip);
							//na-sud.conf 값 저장
							ConfigUtil.setSudConfigData(index, pswd);
						}
						
						else {
							in = SocketUtil.syncRequest(1022, "sk "+command+" "+pswd+" aria "+index+"\n", 2, ip);
							//na-sud.conf 값 저장
							ConfigUtil.setSudConfigData(index, pswd);
						}
					} else {
						// cds H를 선택한 경우
						if(server.equals("1")) {
							in = SocketUtil.syncRequest(1022, "sk "+command+" "+pswd+"\n", 62, ip);
						}// cds N를 선택한 경우
						else if(server.equals("2")) {
							in = SocketUtil.syncRequest(1023, "sk "+command+" "+pswd+"\n", 62, ip);
						}// Single 모드인 경우
						else {
							in = SocketUtil.syncRequest(1022, "sk "+command+" "+pswd+"\n", 62, ip);
						}
					}		
				}
				
				JSONParser jsonParser = new JSONParser();
				JSONObject inJsonObject = (JSONObject) jsonParser.parse(in);
				
				if(inJsonObject.get("result").toString().equals("ok")) {
					strResult = inJsonObject.get("result").toString();
				} else {
					strResult = inJsonObject.get("result").toString()+" "+inJsonObject.get("cause").toString();
				}
			}
			
			msg += " : "+strResult;
		} catch (Exception e) {
			msg += " : "+strResult;
			logger.error("admKeyConn Err " + e);
		}
		
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Key", msg));
		
		JSONObject jsonObj = new JSONObject();
		jsonObj.put("result", strResult);
		
		PrintWriter out = res.getWriter(); 
		out.print(jsonObj.toJSONString());
		out.flush();
		out.close();
		
		logger.info("admKeyConn End");
		
		return new ModelAndView("adm/adm_key_list");
	}
}
