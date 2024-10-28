package com.secrab.na.controller.system;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

//import org.graphstream.graph.Graph;
//import org.graphstream.graph.implementations.SingleGraph;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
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
import com.secrab.na.mapper.cds.CdsServerInfoMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.PolicyMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.RpcUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CdsKcdsIpListVO;
import com.secrab.na.vo.CdsKcdsIpVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.KcdsIpListVO;
import com.secrab.na.vo.KcdsIpVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.PolicyListVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class ServerInfoController {

	private static Logger logger = LoggerFactory.getLogger(ServerInfoController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
	@Resource(name = "cdsDatasource")
	private DataSource cdsDatasource;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.cds.CdsServerInfoMapper")
	CdsServerInfoMapper cdsServerInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.PolicyMapper")
	PolicyMapper policyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value = "/serverInfo", method= {RequestMethod.GET})
	public @ResponseBody ModelAndView serverInfo(HttpServletRequest req, HttpServletResponse res, @ModelAttribute("naSingleServerInfoList") CdsKcdsIpListVO vo, @ModelAttribute("cdsHighSingleServerInfo")KcdsIpListVO cdsVo, @ModelAttribute("cdsNormalSingleServerInfo")KcdsIpListVO cdsNVo,@ModelAttribute("naPairHighServerInfoList") CdsKcdsIpListVO naPairHVo, @ModelAttribute("naPairNormalServerInfoList") CdsKcdsIpListVO naPairNVo, @ModelAttribute("cdsPairHighServerInfoList")KcdsIpListVO cdsPairHVo, @ModelAttribute("cdsPairNormalServerInfoList")KcdsIpListVO cdsPairNVo, HttpSession httpSession) throws Exception {
	    String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
	    int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		
		//referer Check
		String refererURL = req.getHeader("referer");
		String urlStr[] = refererURL.split("\\?");
		
		AdmUserVO userVO2 = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String sessonIp = (userVO2.getIp());
		
		if(req.getHeader("referer") != "") {
			logger.info("KcdsIp Session ID Check Start");
	   
			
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
			}else {
				if (sessionChk.equals("OK")) {
					
						AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
				    	mav.setViewName(sessionChk);
				    	menuVO.setUrl("/serverInfo");
						menuLevel = menuMapper.chkUserAuth(menuVO);
						
						if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
				    
						    mav.setViewName("system/server_info");
						    // naSingleServer 목록 start
						    int mode = 0;
						    List<CdsKcdsIpVO> naServerInfoList = cdsServerInfoMapper.naSinlgeServerInfoSelectKcdsIp();
						  
						    int naServerInfoCnt = cdsServerInfoMapper.naSinlgeServerInfoSelectKcdsIpCount();
						    vo.setCdsKcdsIpList(naServerInfoList);
						    
						    vo.setCount(naServerInfoCnt);
						    
						    // cdsSingleHighSingleServer 목록 start
						    List<KcdsIpVO> cdsHighSingleInfoList = serverInfoMapper.selectCdsHighKcdsIp();
						    
						    int cdsHighSingleInfoCnt = serverInfoMapper.selectKcdsIpCount();
						    
						    cdsVo.setKcdsIpList(cdsHighSingleInfoList);
						    
						    cdsVo.setCount(cdsHighSingleInfoCnt);
						    
						    // cdsSingleNormalSingleServer 목록 start
						    List<KcdsIpVO> cdsNormalSingleInfoList = serverInfoMapper.selectCdsNormalKcdsIp();
						    
						    int cdsNormalSingleInfoCnt = serverInfoMapper.selectCdsNormalKcdsIpCount();
						    
						    cdsNVo.setKcdsIpList(cdsNormalSingleInfoList);
						    
						    cdsNVo.setCount(cdsNormalSingleInfoCnt);
						    
						    // naPairHighServer 목록 start
						    
						    List<CdsKcdsIpVO> naPairHighServerInfoList = cdsServerInfoMapper.naPairHighServerInfoSelectKcdsIp();
						  
						    int naPairHighServerInfoCnt = cdsServerInfoMapper.naPairHighServerInfoCount();
						    
						    naPairHVo.setCdsKcdsIpList(naPairHighServerInfoList);
						    
						    naPairHVo.setCount(naPairHighServerInfoCnt);
						    
						    // naPairNormalServer 목록 start
						    
						    List<CdsKcdsIpVO> naPairNormalServerInfoList = cdsServerInfoMapper.naPairNormalServerInfoSelectKcdsIp();
							  
						    int naPairNormalServerInfoCnt = cdsServerInfoMapper.naPairNormalServerInfoCount();
						    
						    naPairNVo.setCdsKcdsIpList(naPairNormalServerInfoList);
						    
						    naPairNVo.setCount(naPairNormalServerInfoCnt);
						    
						    //cds pair High Server 목록 start
						    List<KcdsIpVO> cdsPairHighServerInfoList = serverInfoMapper.selectCdsPairHighKcdsList();
						    
						    int cdsPairHighServerInfoCount = serverInfoMapper.selectCdsHighPairKcdsIpCount();
						    
						    cdsPairHVo.setKcdsIpList(cdsPairHighServerInfoList);
						    
						    cdsPairHVo.setCount(cdsPairHighServerInfoCount);
						    
						    // cds pair Normal server 목록 start
						    List<KcdsIpVO> cdsPairNormalServerInfoList = serverInfoMapper.selectCdsPairNormalKcdsList();
						    
						    int cdsPairNormalServerCount = serverInfoMapper.selectCdsNormalPairKcdsIpCount();
						    
						    cdsPairNVo.setKcdsIpList(cdsPairNormalServerInfoList);
						    
						    cdsPairNVo.setCount(cdsPairNormalServerCount);
						    
						    
						    if(naPairHighServerInfoCnt !=0 || naPairNormalServerInfoCnt !=0 || cdsPairHighServerInfoCount !=0 || cdsPairNormalServerCount != 0) {
						    	mode = 1;
						    }
						    
						    // pair 모드를 사용하는 경우 policy_config의 pair모드 구분값을 pair모드로 변경한다.
						    userMapper.updNaPairMode(mode);
						    
						    mav.addObject("naSingleServerInfo", vo);
						  
						    mav.addObject("mode", mode);
						    
						    mav.addObject("naHighPairServerInfo", naPairHVo);
						    
						    mav.addObject("naPairNormalServerInfoList", naPairNVo);
						    
						    mav.addObject("cdsHighSingleServerInfo", cdsVo);
						    
						    mav.addObject("cdsNormalSingleServerInfo", cdsNVo);
						    
						    mav.addObject("cdsPairHighServerInfoList", cdsPairHVo);
						    
						    mav.addObject("cdsPairNormalServerInfoList", cdsPairNVo);
						   
						    logger.info("kcdsList End");
					}
				}
				else {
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
	
	
//	@RequestMapping(value={"/naSingleServerInfo"}, method= {RequestMethod.POST})
//	public String policyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("policyListInfo") PolicyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
//		logger.info("policyList Redirect Start");
//		
//		if(null != params) {
//			vo = (PolicyListVO) params.get("policyListInfo");
//		}
//		
//		redirectAttributes.addFlashAttribute("policyListInfo", vo);
//		
//		String encdeSessionID = "";
//		try {
//			encdeSessionID = Pbkdf2PasswordEncoderUtil.encode(httpSession.getId());
//			
//		} catch (Exception e) {
//			try {
//				elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
//				         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
//			} catch (IOException ioe) {
//				logger.error(ioe.getMessage());
//			}
//		}
//		
//		logger.info("policyList Redirect End");
//		
//		return "redirect:/policy?"+encdeSessionID;
//	}

	@RequestMapping(value={"/naServerPolicySync"}, method=RequestMethod.POST)
	public ModelAndView policySyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String nameData = policy.get("nameData").toString();
		String ipData = policy.get("ipData").toString();
		
		try {
			
			logger.info("ipdate : {}", ipData.toString());
			
			logger.info("nameData : {}", nameData.toString());
			
			JSONObject ipJsonData = new JSONObject(ipData);
			
			JSONObject nameJsonData = new JSONObject(nameData);
			
			JSONArray naHServerIpArray = ipJsonData.getJSONArray("naHIpArray");
			
			JSONArray naHServerNameArray = nameJsonData.getJSONArray("naHNameArray");
			
			String arrays ="";
			for (int i = 0; i < naHServerIpArray.length(); i++) {
				if ( i != (naHServerIpArray.length() -1)) {
					arrays+=naHServerIpArray.getString(i)+",";
				}
				else {
					arrays+=naHServerIpArray.getString(i);
				}
			}
			
			String arrays2 ="";
			for (int i = 0; i < naHServerNameArray.length(); i++) {
				if ( i != (naHServerNameArray.length() -1)) {
					arrays2+=naHServerNameArray.getString(i)+",";
				}
				else {
					arrays2+=naHServerNameArray.getString(i);
				}
			}
			
			logger.info("arrays : " + arrays + ", arrays2 : " + arrays2);
			       
		    //DB Conn Test 동기화 전 cds db에 na정보를 저장한다.
			try (Connection connection = cdsDatasource.getConnection()) {
				
				// 기존 데이터를 구한다.
				List<CdsKcdsIpVO> originServerInfoList =  cdsServerInfoMapper.naSinlgeServerInfoSelectKcdsIp();
					         
					logger.info("policy : " + policy.toString());
				
					logger.info("naHServerIpArray : " + naHServerIpArray + ", naHServerNameArray : " + naHServerNameArray);
					
					// 기존 데이터를 삭제 시킨다
					cdsServerInfoMapper.delServerInfo(policy);
					
					
					
					// 사용자가 입력한 값을 insert한다.
					cdsServerInfoMapper.insServerInfo(arrays, arrays2, policy.get("mode").toString(), "1");
					
					
					// 웹에서 사용하는 cds_ip로 동기화를 요청한다.
					String cds_ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
					
					// cdsN 서버로 동기화 요청을 보낸다.
					String cdsN_sync_result = SocketUtil.syncRequest(1023, "db refresh policy\n", cds_ip);
					
					
					// cdsN 동기화 실패시 로직
					if(cdsN_sync_result == null || cdsN_sync_result.equals("") || cdsN_sync_result.contains("error")) {
						
						// cdsN 동기화 실패 시 입력 데이터 삭제
						cdsServerInfoMapper.delServerInfo(policy);
						
						// cdsN 동기화 실패 시 기존 데이터 다시 추가
						for (int i = 0; i < originServerInfoList.size();) {
							String originalIpData = originServerInfoList.get(i).getIp();
							String originalNameData = originServerInfoList.get(i).getName();
							int originMode = originServerInfoList.get(i).getMode();
							int originDirct = originServerInfoList.get(i).getDirect();
							
							cdsServerInfoMapper.insServerInfo(originalIpData, originalNameData, String.valueOf(originMode), String.valueOf(originDirct));
							
							logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "cdsNSync", MsgUtil.getCodeMsg("TX005")));
							
							return new ModelAndView("system/server_info");
						}	
					}else {
						// cdsN 동기화 성공 시 로직
						String cdsH_sync_result = SocketUtil.syncRequest(1022, "db refresh policy\n", cds_ip);
						
						if(cdsH_sync_result == null || cdsH_sync_result.equals("") || cdsH_sync_result.contains("error")) {
							// cdsH 동기화 실패 시 입력 데이터 삭제
							cdsServerInfoMapper.delServerInfo(policy);
							
							// cdsH 동기화 실패 시 기존 데이터 다시 추가
							for (int i = 0; i < originServerInfoList.size();) {
								String originalIpData = originServerInfoList.get(i).getIp();
								String originalNameData = originServerInfoList.get(i).getName();
								int originMode = originServerInfoList.get(i).getMode();
								int originDirct = originServerInfoList.get(i).getDirect();
								
								cdsServerInfoMapper.insServerInfo(originalIpData, originalNameData, String.valueOf(originMode), String.valueOf(originDirct));
								
								logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "cdsHSync", MsgUtil.getCodeMsg("TX005")));
								
								return new ModelAndView("system/server_info");
							}		
						}else {
							
							// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
							logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "cdsHSync", MsgUtil.getCodeMsg("TX004")));
							
							org.json.simple.JSONObject jsonObj = new org.json.simple.JSONObject();
							
							jsonObj.put("result", "ok");
							
							PrintWriter out = res.getWriter(); 
							out.print(jsonObj.toJSONString());
							out.flush();
							out.close();
						}
					}
				}
			
		} catch (Exception e) {
			logger.error("Policy Sync Err " + e);
		}
		
		logger.info("Policy Sync End");
		
		return new ModelAndView("system/server_info");
	}
	
	
	@RequestMapping(value={"/naHighPairServerPolicySync"}, method=RequestMethod.POST)
	public ModelAndView naHighPairServerPolicySync (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String nameData = policy.get("nameData").toString();
		String ipData = policy.get("ipData").toString();
		
		try {
			
			logger.info("ipdate : {}", ipData.toString());
			
			logger.info("nameData : {}", nameData.toString());
			
			JSONObject ipJsonData = new JSONObject(ipData);
			
			JSONObject nameJsonData = new JSONObject(nameData);
			
			JSONArray naHServerIpArray = ipJsonData.getJSONArray("naHIpArray");
			
			
			JSONArray naHServerNameArray = nameJsonData.getJSONArray("naHNameArray");
			
			
			String arrays ="";
			for (int i = 0; i < naHServerIpArray.length(); i++) {
				if ( i != (naHServerIpArray.length() -1)) {
					arrays+=naHServerIpArray.getString(i)+",";
				}
				else {
					arrays+=naHServerIpArray.getString(i);
				}
			}
			
			String arrays2 ="";
			
			for (int i = 0; i < naHServerNameArray.length(); i++) {
				if ( i != (naHServerNameArray.length() -1)) {
					arrays2+=naHServerNameArray.getString(i)+",";
				}
				else {
					arrays2+=naHServerNameArray.getString(i);
				}
			}
		
			
		         
		    //DB Conn Test 동기화 전 cds db에 na정보를 저장한다.
			try (Connection connection = cdsDatasource.getConnection()) {
				
				// 기존 데이터를 구한다.
				List<CdsKcdsIpVO> originServerInfoList =  cdsServerInfoMapper.naPairServerInfoSelectKcdsIp();
					         
					logger.info("policy : " + policy.toString());
				
					logger.info("naHServerIpArray : " + naHServerIpArray + ", naHServerNameArray : " + naHServerNameArray);
					
					// 기존 데이터를 삭제 시킨다
					cdsServerInfoMapper.delServerInfo(policy);
					
					// 사용자가 입력한 값을 insert한다.
					cdsServerInfoMapper.insServerInfo(arrays, arrays2, policy.get("mode").toString(), "1");
					
					
					// 웹에서 사용하는 cds_ip로 동기화를 요청한다.
					String cds_ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
					
					// cdsN 서버로 동기화 요청을 보낸다.
					String cdsN_sync_result = SocketUtil.syncRequest(1023, "db refresh policy\n", cds_ip);
					
					
					// cdsN 동기화 실패시 로직
					if(cdsN_sync_result == null || cdsN_sync_result.equals("") || cdsN_sync_result.contains("error")) {
						
						// cdsN 동기화 실패 시 입력 데이터 삭제
						cdsServerInfoMapper.delServerInfo(policy);
						
						// cdsN 동기화 실패 시 기존 데이터 다시 추가
						for (int i = 0; i < originServerInfoList.size();) {
							String originalIpData = originServerInfoList.get(i).getIp();
							String originalNameData = originServerInfoList.get(i).getName();
							int originMode = originServerInfoList.get(i).getMode();
							int originDirct = originServerInfoList.get(i).getDirect();
							
							cdsServerInfoMapper.insServerInfo(originalIpData, originalNameData, String.valueOf(originMode), String.valueOf(originDirct));
							
							logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "cdsNSync", MsgUtil.getCodeMsg("TX005")));
							
							return new ModelAndView("system/server_info");
						}	
					}else {
						// cdsN 동기화 성공 시 로직
						String cdsH_sync_result = SocketUtil.syncRequest(1022, "db refresh policy\n", cds_ip);
						
						if(cdsH_sync_result == null || cdsH_sync_result.equals("") || cdsH_sync_result.contains("error")) {
							// cdsH 동기화 실패 시 입력 데이터 삭제
							cdsServerInfoMapper.delServerInfo(policy);
							
							// cdsH 동기화 실패 시 기존 데이터 다시 추가
							for (int i = 0; i < originServerInfoList.size();) {
								String originalIpData = originServerInfoList.get(i).getIp();
								String originalNameData = originServerInfoList.get(i).getName();
								int originMode = originServerInfoList.get(i).getMode();
								int originDirct = originServerInfoList.get(i).getDirect();
								
								cdsServerInfoMapper.insServerInfo(originalIpData, originalNameData, String.valueOf(originMode), String.valueOf(originDirct));
								
								logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "cdsHSync", MsgUtil.getCodeMsg("TX005")));
								
								return new ModelAndView("system/server_info");
							}		
						}else {
							
							// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
							logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "cdsHSync", MsgUtil.getCodeMsg("TX004")));
							
							org.json.simple.JSONObject jsonObj = new org.json.simple.JSONObject();
							
							jsonObj.put("result", "ok");
							
							PrintWriter out = res.getWriter(); 
							out.print(jsonObj.toJSONString());
							out.flush();
							out.close();
						}
					}
				}
			
		} catch (Exception e) {
			logger.error("Policy Sync Err " + e);
		}
		
		logger.info("Policy Sync End");
		
		
		return new ModelAndView("system/server_info");
	}
	
	@RequestMapping(value={"/naNormalPairServerPolicySync"}, method=RequestMethod.POST)
	public ModelAndView naNormalPairServerPolicySync (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String nameData = policy.get("nameData").toString();
		String ipData = policy.get("ipData").toString();
		
		try {
			
			logger.info("ipdate : {}", ipData.toString());
			
			logger.info("nameData : {}", nameData.toString());
			
			JSONObject ipJsonData = new JSONObject(ipData);
			
			JSONObject nameJsonData = new JSONObject(nameData);
			
			JSONArray naNServerIpArray = ipJsonData.getJSONArray("naNIpArray");
			
			JSONArray naNServerNameArray = nameJsonData.getJSONArray("naNNameArray");
			
			String arrays ="";
			for (int i = 0; i < naNServerIpArray.length(); i++) {
				if ( i != (naNServerIpArray.length() -1)) {
					arrays+=naNServerIpArray.getString(i)+",";
				}
				else {
					arrays+=naNServerIpArray.getString(i);
				}
			}
			
			String arrays2 ="";
			
			for (int i = 0; i < naNServerNameArray.length(); i++) {
				if ( i != (naNServerNameArray.length() -1)) {
					arrays2+=naNServerNameArray.getString(i)+",";
				}
				else {
					arrays2+=naNServerNameArray.getString(i);
				}
			}
			
			logger.info("arrays : " + arrays);
		         
		    //DB Conn Test 동기화 전 cds db에 na정보를 저장한다.
			try (Connection connection = cdsDatasource.getConnection()) {
				
				// 기존 데이터를 구한다.
				List<CdsKcdsIpVO> originServerInfoList =  cdsServerInfoMapper.naPairServerInfoSelectKcdsIp();
					         
					logger.info("policy : " + policy.toString());
				
					logger.info("naHServerIpArray : " + naNServerIpArray + ", naHServerNameArray : " + naNServerNameArray);
					
					// 기존 데이터를 삭제 시킨다
					cdsServerInfoMapper.delServerInfo(policy);
					
					// 사용자가 입력한 값을 insert한다.
					cdsServerInfoMapper.insServerInfo(arrays, arrays2, policy.get("mode").toString(), "2");
					
					
					// 웹에서 사용하는 cds_ip로 동기화를 요청한다.
					String cds_ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
					
					// cdsN 서버로 동기화 요청을 보낸다.
					String cdsN_sync_result = SocketUtil.syncRequest(1023, "db refresh policy\n", cds_ip);
					
					
					// cdsN 동기화 실패시 로직
					if(cdsN_sync_result == null || cdsN_sync_result.equals("") || cdsN_sync_result.contains("error")) {
						
						// 기존 데이터를 삭제 시킨다
						cdsServerInfoMapper.delServerInfo(policy);
						
						// cdsN 동기화 실패 시 기존 데이터 다시 추가
						for (int i = 0; i < originServerInfoList.size();) {
							String originalIpData = originServerInfoList.get(i).getIp();
							String originalNameData = originServerInfoList.get(i).getName();
							int originMode = originServerInfoList.get(i).getMode();
							int originDirct = originServerInfoList.get(i).getDirect();
							
							cdsServerInfoMapper.insServerInfo(originalIpData, originalNameData, String.valueOf(originMode), String.valueOf(originDirct));
							
							logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "cdsNSync", MsgUtil.getCodeMsg("TX005")));
							
							return new ModelAndView("system/server_info");
						}	
					}else {
						// cdsN 동기화 성공 시 로직
						String cdsH_sync_result = SocketUtil.syncRequest(1022, "db refresh policy\n", cds_ip);
						
						if(cdsH_sync_result == null || cdsH_sync_result.equals("") || cdsH_sync_result.contains("error")) {
							// 기존 데이터를 삭제 시킨다
							cdsServerInfoMapper.delServerInfo(policy);
							
							// cdsH 동기화 실패 시 기존 데이터 다시 추가
							for (int i = 0; i < originServerInfoList.size();) {
								String originalIpData = originServerInfoList.get(i).getIp();
								String originalNameData = originServerInfoList.get(i).getName();
								int originMode = originServerInfoList.get(i).getMode();
								int originDirct = originServerInfoList.get(i).getDirect();
								
								cdsServerInfoMapper.insServerInfo(originalIpData, originalNameData, String.valueOf(originMode), String.valueOf(originDirct));
								
								logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "cdsHSync", MsgUtil.getCodeMsg("TX005")));
								
								return new ModelAndView("system/server_info");
							}		
						}else {
							
							// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
							logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "cdsHSync", MsgUtil.getCodeMsg("TX004")));
							
							org.json.simple.JSONObject jsonObj = new org.json.simple.JSONObject();
							
							jsonObj.put("result", "ok");
							
							PrintWriter out = res.getWriter(); 
							out.print(jsonObj.toJSONString());
							out.flush();
							out.close();
						}
					}
				}
			
		} catch (Exception e) {
			logger.error("Policy Sync Err " + e);
		}
		
		logger.info("Policy Sync End");
		
		return new ModelAndView("system/server_info");
	}
	
	
	@RequestMapping(value={"/cdsHighSingleServerPolicySync"}, method=RequestMethod.POST)
	public ModelAndView cdsHighSingleServerPolicySync (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String nameData = policy.get("nameData").toString();
		String ipData = policy.get("ipData").toString();
		String strResult = "fail";
		
		try {
			
			JSONObject ipJsonData = new JSONObject(ipData);
			
			JSONObject nameJsonData = new JSONObject(nameData);
			
			JSONArray cdsHServerIpArray = ipJsonData.getJSONArray("cdsHIpArray");
			
			JSONArray cdsHServerNameArray = nameJsonData.getJSONArray("cdsHNameArray");
			
			List<KcdsIpVO> originServerInfoList = serverInfoMapper.selectOriginaCdsHighList();
			
			serverInfoMapper.delServerInfo(policy);
			
			String arrays ="";
			for (int i = 0; i < cdsHServerIpArray.length(); i++) {
				if ( i != (cdsHServerIpArray.length() -1)) {
					arrays+=cdsHServerIpArray.getString(i)+",";
				}
				else {
					arrays+=cdsHServerIpArray.getString(i);
				}
			}
			
			String arrays2 ="";
			
			for (int i = 0; i < cdsHServerNameArray.length(); i++) {
				if ( i != (cdsHServerNameArray.length() -1)) {
					arrays2+=cdsHServerNameArray.getString(i)+",";
				}
				else {
					arrays2+=cdsHServerNameArray.getString(i);
				}
			}

			serverInfoMapper.insServerInfo(arrays, arrays2, policy.get("mode").toString(), String.valueOf(ConstUtil.LOC_H));
			// 웹에서 사용하는 na_ip로 동기화를 요청한다.
			String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
			
			RpcUtil rpcUtil = new RpcUtil();
			
			HashMap<String, String> naH_sync_result = rpcUtil.getRpcResult(ConstUtil.RPC_POLICY, na_ip);
			
			if(naH_sync_result == null) {
				strResult = "ReloadPolicy config : fail";
				
				serverInfoMapper.delServerInfo(policy);
				
				for (int i = 0; i < originServerInfoList.size(); i++) {
					String originIpData = originServerInfoList.get(i).getIp();
					String originNameData = originServerInfoList.get(i).getName();
					int originMode = originServerInfoList.get(i).getMode();
					int originDirect = originServerInfoList.get(i).getDirect();
					
					serverInfoMapper.insServerInfo(originIpData, originNameData, String.valueOf(originMode), String.valueOf(originDirect));
				}
				
				// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX005")));
			}
			else if(naH_sync_result.get("result").equals("ok")) {
				strResult = "success";
				// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX004")));
			}else {
				strResult = "ReloadPolicy config : fail";
			
				serverInfoMapper.delServerInfo(policy);
				
				for (int i = 0; i < originServerInfoList.size(); i++) {
					String originIpData = originServerInfoList.get(i).getIp();
					String originNameData = originServerInfoList.get(i).getName();
					int originMode = originServerInfoList.get(i).getMode();
					int originDirect = originServerInfoList.get(i).getDirect();
					
					serverInfoMapper.insServerInfo(originIpData, originNameData, String.valueOf(originMode), String.valueOf(originDirect));
				}
				
				// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX005")));
			}
			
			Map<String, Object> parameter = new HashMap<>();
			parameter.put("event", "na_proxy2");
			policyMapper.insTableSync(parameter);
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toString());
			out.flush();
			out.close();
			
			
		} catch (Exception e) {
			logger.error("CDS High server single Policy Sync Err " + e);
		}
		
		logger.info("CDS High server single Policy Sync End");
		
		return new ModelAndView("system/server_info");
	}
	
	@RequestMapping(value={"/cdsNormalSingleServerPolicySync"}, method=RequestMethod.POST)
	public ModelAndView cdsNormalSingleServerPolicySync (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String nameData = policy.get("nameData").toString();
		String ipData = policy.get("ipData").toString();
		String strResult = "fail";
		
		try {
		
			logger.info("ipdate : {}", ipData.toString());
			
			logger.info("nameData : {}", nameData.toString());
			
			JSONObject ipJsonData = new JSONObject(ipData);
			
			JSONObject nameJsonData = new JSONObject(nameData);
			
			JSONArray cdsNServerIpArray = ipJsonData.getJSONArray("cdsNIpArray");
			
			JSONArray cdsNServerNameArray = nameJsonData.getJSONArray("cdsNNameArray");
			
			List<KcdsIpVO> originServerInfoList = serverInfoMapper.selectCdsNormalKcdsIp();
			
			serverInfoMapper.delServerInfo(policy);
			
			String arrays ="";
			for (int i = 0; i < cdsNServerIpArray.length(); i++) {
				if ( i != (cdsNServerIpArray.length() -1)) {
					arrays+=cdsNServerIpArray.getString(i)+",";
				}
				else {
					arrays+=cdsNServerIpArray.getString(i);
				}
			}
			
			String arrays2 ="";
			
			for (int i = 0; i < cdsNServerNameArray.length(); i++) {
				if ( i != (cdsNServerNameArray.length() -1)) {
					arrays2+=cdsNServerNameArray.getString(i)+",";
				}
				else {
					arrays2+=cdsNServerNameArray.getString(i);
				}
			}
			
			serverInfoMapper.insServerInfo(arrays, arrays2, policy.get("mode").toString(),String.valueOf(ConstUtil.LOC_N));
			
			// 웹에서 사용하는 na_ip로 동기화를 요청한다.
			String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
			
			RpcUtil rpcUtil = new RpcUtil();
			
			HashMap<String, String> naH_sync_result = rpcUtil.getRpcResult(ConstUtil.RPC_POLICY, na_ip);
			
			if(naH_sync_result == null) {
				strResult = "ReloadPolicy config : fail";
				
				serverInfoMapper.delServerInfo(policy);
				
				for (int i = 0; i < originServerInfoList.size(); i++) {
					String originIp = originServerInfoList.get(i).getIp();
					
					String originName = originServerInfoList.get(i).getName();
					
					int originMode = originServerInfoList.get(i).getMode();
					
					int originDirect = originServerInfoList.get(i).getDirect();
					
					serverInfoMapper.insServerInfo(originIp, originName, String.valueOf(originMode), String.valueOf(originDirect));
				}
		
				// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX005")));
			}
			else if(naH_sync_result.get("result").equals("ok")) {
				strResult = "success";
				// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX004")));
			}else {
				strResult = "ReloadPolicy config : fail";
				
				serverInfoMapper.delServerInfo(policy);
				
				for (int i = 0; i < originServerInfoList.size(); i++) {
					String originIp = originServerInfoList.get(i).getIp();
					
					String originName = originServerInfoList.get(i).getName();
					
					int originMode = originServerInfoList.get(i).getMode();
					
					int originDirect = originServerInfoList.get(i).getDirect();
					
					serverInfoMapper.insServerInfo(originIp, originName, String.valueOf(originMode), String.valueOf(originDirect));
				}
				
				// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX005")));
			}
			
			Map<String, Object> parameter = new HashMap<>();
			parameter.put("event", "na_proxy2");
			policyMapper.insTableSync(parameter);
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toString());
			out.flush();
			out.close();
			
			
		} catch (Exception e) {
			logger.error("CDS High server single Policy Sync Err " + e);
		}
		
		logger.info("CDS High server single Policy Sync End");
		
		return new ModelAndView("system/server_info");
	}
	
	@RequestMapping(value={"/cdsHighPairServerPolicySync"}, method=RequestMethod.POST)
	public ModelAndView cdsHighPairServerPolicySync (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String nameData = policy.get("nameData").toString();
		String ipData = policy.get("ipData").toString();
		String strResult = "fail";
		
		try {
			
			JSONObject ipJsonData = new JSONObject(ipData);
			
			JSONObject nameJsonData = new JSONObject(nameData);
			
			JSONArray cdsHServerIpArray = ipJsonData.getJSONArray("cdsPairHIpArray");
			
			JSONArray cdsHServerNameArray = nameJsonData.getJSONArray("cdsPairHNameArray");
			
			List<KcdsIpVO> originServerInfoList = serverInfoMapper.selectKcdsHighPairCdsOriginIp();
			
			serverInfoMapper.delServerInfo(policy);
			
			String arrays ="";
			for (int i = 0; i < cdsHServerIpArray.length(); i++) {
				if ( i != (cdsHServerIpArray.length() -1)) {
					arrays+=cdsHServerIpArray.getString(i)+",";
				}
				else {
					arrays+=cdsHServerIpArray.getString(i);
				}
			}
			
			String arrays2 ="";
			
			for (int i = 0; i < cdsHServerNameArray.length(); i++) {
				if ( i != (cdsHServerNameArray.length() -1)) {
					arrays2+=cdsHServerNameArray.getString(i)+",";
				}
				else {
					arrays2+=cdsHServerNameArray.getString(i);
				}
			}
			
			serverInfoMapper.insServerInfo(arrays, arrays2, policy.get("mode").toString(), String.valueOf(ConstUtil.LOC_H));
			
			// 웹에서 사용하는 na_ip로 동기화를 요청한다.
			String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
			
			RpcUtil rpcUtil = new RpcUtil();
				
			HashMap<String, String> naH_sync_result = rpcUtil.getRpcResult(ConstUtil.RPC_POLICY, na_ip);
			
					if(naH_sync_result == null) {
						strResult = "ReloadPolicy config : fail";
						
						serverInfoMapper.delServerInfo(policy);
						
						for (int i = 0; i < originServerInfoList.size(); i++) {
							String originIpData = originServerInfoList.get(i).getIp();
							String originNameData = originServerInfoList.get(i).getName();
							int originMode = originServerInfoList.get(i).getMode();
							int originDirect = originServerInfoList.get(i).getDirect();
							
							serverInfoMapper.insServerInfo(originIpData, originNameData, String.valueOf(originMode), String.valueOf(originDirect));
						}
						// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
						logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naNSync", MsgUtil.getCodeMsg("TX005")));
					}
					else if(naH_sync_result.get("result").equals("ok")) {
						strResult = "success";
						// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
						logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX004")));
					}else {
						strResult = "ReloadPolicy config : fail";
						
						serverInfoMapper.delServerInfo(policy);
						
						for (int i = 0; i < originServerInfoList.size(); i++) {
							String originIpData = originServerInfoList.get(i).getIp();
							String originNameData = originServerInfoList.get(i).getName();
							int originMode = originServerInfoList.get(i).getMode();
							int originDirect = originServerInfoList.get(i).getDirect();
							
							serverInfoMapper.insServerInfo(originIpData, originNameData, String.valueOf(originMode), String.valueOf(originDirect));
						}
						// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
						logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX005")));
					
					} 

			Map<String, Object> parameter = new HashMap<>();
			parameter.put("event", "na_proxy2");
			policyMapper.insTableSync(parameter);
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toString());
			out.flush();
			out.close();
			
			
		} catch (Exception e) {
			logger.error("CDS High server single Policy Sync Err " + e);
		}
		
		logger.info("CDS High server single Policy Sync End");
		
		return new ModelAndView("system/server_info");
	}
	
	
	@RequestMapping(value={"/cdsNormalPairServerPolicySync"}, method=RequestMethod.POST)
	public ModelAndView cdsNormalPairServerPolicySync (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String nameData = policy.get("nameData").toString();
		String ipData = policy.get("ipData").toString();
		String strResult = "fail";
		
		try {
			
			logger.info("ipdate : {}", ipData.toString());
			
			logger.info("nameData : {}", nameData.toString());
			
			JSONObject ipJsonData = new JSONObject(ipData);
			
			JSONObject nameJsonData = new JSONObject(nameData);
			
			JSONArray cdsNServerIpArray = ipJsonData.getJSONArray("cdsPairNIpArray");
			
			JSONArray cdsNServerNameArray = nameJsonData.getJSONArray("cdsPairNNameArray");
			
			
			String arrays ="";
			for (int i = 0; i < cdsNServerIpArray.length(); i++) {
				if ( i != (cdsNServerIpArray.length() -1)) {
					arrays+=cdsNServerIpArray.getString(i)+",";
				}
				else {
					arrays+=cdsNServerIpArray.getString(i);
				}
			}
			
			String arrays2 ="";
			for (int i = 0; i < cdsNServerNameArray.length(); i++) {
				if ( i != (cdsNServerNameArray.length() -1)) {
					arrays2+=cdsNServerNameArray.getString(i)+",";
				}
				else {
					arrays2+=cdsNServerNameArray.getString(i);
				}
			}
			
			
			// 기존 데이터를 구한다.
			List<KcdsIpVO> originServerInfoList =  serverInfoMapper.selectKcdsNormalPairCdsOriginIp();
			
			serverInfoMapper.delServerInfo(policy);
			
			serverInfoMapper.insServerInfo(arrays, arrays2, policy.get("mode").toString(), "2");
			
			
			// 웹에서 사용하는 na_ip로 동기화를 요청한다.
			String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
						
			RpcUtil rpcUtil = new RpcUtil();
						
			HashMap<String, String> naH_sync_result = rpcUtil.getRpcResult(ConstUtil.RPC_POLICY, na_ip);
			if(naH_sync_result == null) {
				strResult = "ReloadPolicy config : fail";
				
				serverInfoMapper.delServerInfo(policy);
				
				for (int i = 0; i < originServerInfoList.size(); i++) {
					String originIp = originServerInfoList.get(i).getIp();
					
					String originName = originServerInfoList.get(i).getName();
					
					int originMode = originServerInfoList.get(i).getMode();
					
					int originDirect = originServerInfoList.get(i).getDirect();
					
					serverInfoMapper.insServerInfo(originIp, originName, String.valueOf(originMode), String.valueOf(originDirect));
				}
		
				// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX005")));
			}
			else if(naH_sync_result.get("result").equals("ok")) {
				strResult = "success";
				// 관리자 로그에 최종 동기화 성공 로그를 남긴다.
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "naHSync", MsgUtil.getCodeMsg("TX004")));
			}else {
				strResult = "ReloadPolicy config : fail";
				
				serverInfoMapper.delServerInfo(policy);
				
				for (int i = 0; i < originServerInfoList.size(); i++) {
					String originIp = originServerInfoList.get(i).getIp();
					
					String originName = originServerInfoList.get(i).getName();
					
					int originMode = originServerInfoList.get(i).getMode();
					
					int originDirect = originServerInfoList.get(i).getDirect();
					
					serverInfoMapper.insServerInfo(originIp, originName, String.valueOf(originMode), String.valueOf(originDirect));
				}
			}
			
			Map<String, Object> parameter = new HashMap<>();
			parameter.put("event", "na_proxy2");
			policyMapper.insTableSync(parameter);
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("CDS Pair Normal server single Policy Sync Err " + e);
		}
		
		logger.info("CDS Pair Normal server single Policy Sync End");
		
		return new ModelAndView("system/server_info");
	}
	
	@RequestMapping(value={"/modeChangeDelete"}, method=RequestMethod.POST)
	public ModelAndView modeChangeDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> modeVal, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		
		logger.info("modeVal : " + modeVal.toString());
		//int mode = (int) modeVal.get("mode");
		String msg = (String) modeVal.get("msg");
		
		String strResult = "fail";
		
		try {
			logger.info("Mode Chanage Delete Start");
		
			logger.info("mode : " + modeVal.get("mode").toString());
			
			serverInfoMapper.delModeChangeServerInfo(modeVal);
		
			 //DB Conn Test 동기화 전 cds db에 존재하는 정보를 삭제한다.
			try (Connection connection = cdsDatasource.getConnection()) {
				cdsServerInfoMapper.delModeChangeServerInfo(modeVal);
				
			}	
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Policy Delete Err " + e);
		}
		
		logger.info("Policy Delete End");
		
		return new ModelAndView("system/server_info");
	}
	
	
	public boolean isRequestSuccessful(String response) {
        try {
        	JSONParser jsonParser = new JSONParser();
            org.json.simple.JSONObject inJsonObject = (org.json.simple.JSONObject) jsonParser.parse(response);
            String result = inJsonObject.get("result").toString();
            return "ok".equalsIgnoreCase(result);
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }
}
