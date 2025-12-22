package com.secrab.na.controller.system;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.common.CommonService;
import com.secrab.na.controller.dashboard.ServerStateController;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CodeMapper;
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
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.ServiceDataMgmtListVO;
import com.secrab.na.vo.ServiceDataMgmtVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class ServiceDataMgmtController {
	private static Logger logger = LoggerFactory.getLogger(ServiceDataMgmtController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/serviceDataMgmt"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView serviceDataMgmtView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("serviceDataMgmtListInfo") ServiceDataMgmtListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("serviceDataMgmt Session ID Check Start");
			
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
				logger.info("serviceDataMgmt Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/serviceDataMgmt");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("serviceDataMgmt Start");
						
						mav.setViewName("system/service_data_mgmt_list");
						
						List<ServiceDataMgmtVO> serviceDataMgmtList = new ArrayList<ServiceDataMgmtVO>();
						int serverType = vo.getSelectServiceDataMgmtType();
						int serverDomain = vo.getSelectServiceDataMgmtDomain();
						String svrStrArr[] = {MsgUtil.getCodeMsg("MN034"), MsgUtil.getCodeMsg("MN035")};
						String domainStrArr[] = {MsgUtil.getCodeMsg("TX225"), MsgUtil.getCodeMsg("TX226")};
						String cdsNameStrArr[] = { MsgUtil.getCodeMsg("TX260")+" "+MsgUtil.getCodeMsg("TX045"), 
												  MsgUtil.getCodeMsg("TX260")+" "+MsgUtil.getCodeMsg("TX261"), 
												  MsgUtil.getCodeMsg("TX165")+" "+MsgUtil.getCodeMsg("TX045"), 
												  MsgUtil.getCodeMsg("DS005")+" "+MsgUtil.getCodeMsg("TX262"), 
												  MsgUtil.getCodeMsg("DS005")+" "+MsgUtil.getCodeMsg("TX263"), 
												  MsgUtil.getCodeMsg("DS006")+" "+MsgUtil.getCodeMsg("TX264"), 
												  MsgUtil.getCodeMsg("DS007")+" "+MsgUtil.getCodeMsg("TX264"), 
												  MsgUtil.getCodeMsg("TX265")+" "+MsgUtil.getCodeMsg("TX266")};
						String naNameStrArr[] = { MsgUtil.getCodeMsg("TX260")+" "+MsgUtil.getCodeMsg("TX045"), 
												  MsgUtil.getCodeMsg("TX260")+" "+MsgUtil.getCodeMsg("TX261"), 
												  MsgUtil.getCodeMsg("DS005")+" "+MsgUtil.getCodeMsg("TX262"), 
												  MsgUtil.getCodeMsg("DS005")+" "+MsgUtil.getCodeMsg("TX263"), 
												  MsgUtil.getCodeMsg("DS006")+" "+MsgUtil.getCodeMsg("TX264"), 
												  MsgUtil.getCodeMsg("DS007")+" "+MsgUtil.getCodeMsg("TX264"), 
												  MsgUtil.getCodeMsg("TX265")+" "+MsgUtil.getCodeMsg("TX266")};
						
						//cds정보
						if(serverType == 0 | serverType == 1) {
							Map<String, Object> inSysMap = ServerStateController.getCdsHwData(ConstUtil.LOC_H);
							Map<String, Object> outSysMap = ServerStateController.getCdsHwData(ConstUtil.LOC_N);
							
							String inInfoStrArr[] = {CommonUtil.getStringDefault(inSysMap.get("vaccine"), "Unkown"), 
													 CommonUtil.getStringDefault(inSysMap.get("vaccine_db"), "Unkown"), 
													 CommonUtil.getStringDefault(inSysMap.get("scm_ver"), "Unkown"), 
													 CommonUtil.getStringDefault(inSysMap.get("model"), "Unkown"), 
													 CommonUtil.getStringDefault(inSysMap.get("temperature"), "0")+"℃", 
													 CommonUtil.getStringDefault(inSysMap.get("memory"), "0")+"MB", 
													 CommonUtil.getStringDefault(inSysMap.get("disk"), "0")+"GB", 
													 CommonUtil.getStringDefault(inSysMap.get("sud"), "Unkown")};
							
							String outInfoStrArr[] = {CommonUtil.getStringDefault(outSysMap.get("vaccine"), "Unkown"), 
													  CommonUtil.getStringDefault(outSysMap.get("vaccine_db"), "Unkown"), 
													  CommonUtil.getStringDefault(outSysMap.get("scm_ver"), "Unkown"), 
													  CommonUtil.getStringDefault(outSysMap.get("model"), "Unkown"), 
													  CommonUtil.getStringDefault(outSysMap.get("temperature"), "0")+"℃", 
													  CommonUtil.getStringDefault(outSysMap.get("memory"), "0")+"MB", 
													  CommonUtil.getStringDefault(outSysMap.get("disk"), "0")+"GB", 
													  CommonUtil.getStringDefault(outSysMap.get("sud"), "Unkown")};
							
							if(serverDomain == 0 | serverDomain == 1) {
								for(int i = 0; i < cdsNameStrArr.length; i++) {
									ServiceDataMgmtVO dataVO = new ServiceDataMgmtVO();
									dataVO.setService_server(svrStrArr[0]);
									dataVO.setService_domain(domainStrArr[0]);
									dataVO.setService_name(cdsNameStrArr[i]);
									dataVO.setService_info(inInfoStrArr[i]);
									serviceDataMgmtList.add(dataVO);
								}
							}
							
							if(serverDomain == 0 | serverDomain == 2) {
								for(int i = 0; i < cdsNameStrArr.length; i++) {
									ServiceDataMgmtVO dataVO = new ServiceDataMgmtVO();
									dataVO.setService_server(svrStrArr[0]);
									dataVO.setService_domain(domainStrArr[1]);
									dataVO.setService_name(cdsNameStrArr[i]);
									dataVO.setService_info(outInfoStrArr[i]);
									serviceDataMgmtList.add(dataVO);
								}
							}
						}
						
						if(serverType == 0 | serverType > 1) {//na
							//AdmUserVO naInfo = CommonService.getInProxyVersion(na_ip, ConstUtil.NA);
							Map<String, Object> naInSysMap = ServerStateController.getNaHwData(ConstUtil.LOC_H);
							String naInfoStrArr[] = {
												CommonUtil.getStringDefault(naInSysMap.get("vaccine"), "Unkown"), 
												CommonUtil.getStringDefault(naInSysMap.get("vaccine_db").toString(), "Unkown"), 
												CommonUtil.getStringDefault(naInSysMap.get("model").toString(), "Unkown"), 
												CommonUtil.getStringDefault(naInSysMap.get("temperature").toString(),"0")+"℃", 
												CommonUtil.getStringDefault(naInSysMap.get("memory").toString(),"0")+"MB", 
												CommonUtil.getStringDefault(naInSysMap.get("disk").toString(),"0")+"GB", 
												CommonUtil.getStringDefault(naInSysMap.get("sud").toString(), "Unkown")};
							
							if(serverDomain == 0 | serverDomain == 1) {
								for(int i = 0; i < naNameStrArr.length; i++) {
									ServiceDataMgmtVO dataVO = new ServiceDataMgmtVO();
									dataVO.setService_server(svrStrArr[1]);
									dataVO.setService_domain(domainStrArr[0]);
									dataVO.setService_name(naNameStrArr[i]);
									dataVO.setService_info(naInfoStrArr[i]);
									serviceDataMgmtList.add(dataVO);
								}
							}
							
							if(userVO.getNa_pairmode() > 0) { 
								if(serverDomain == 0 | serverDomain == 2) {
									//AdmUserVO naOutInfo = CommonService.getNaOutProxyVersion(cds_ip, ConstUtil.NA);
									Map<String, Object> naOutSysMap = ServerStateController.getNaHwData(ConstUtil.LOC_N);
									String naOutInfoStrArr[] = {
											CommonUtil.getStringDefault(naOutSysMap.get("vaccine"), "Unkown"), 
											CommonUtil.getStringDefault(naOutSysMap.get("vaccine_db").toString(), "Unkown"), 
											CommonUtil.getStringDefault(naOutSysMap.get("model").toString(), "Unkown"), 
											CommonUtil.getStringDefault(naOutSysMap.get("temperature").toString(),"0")+"℃", 
											CommonUtil.getStringDefault(naOutSysMap.get("memory").toString(),"0")+"MB", 
											CommonUtil.getStringDefault(naOutSysMap.get("disk").toString(),"0")+"GB", 
											CommonUtil.getStringDefault(naOutSysMap.get("sud").toString(), "Unkown")};

									for(int i = 0; i < naOutInfoStrArr.length; i++) {
										ServiceDataMgmtVO dataVO = new ServiceDataMgmtVO();
										dataVO.setService_server(svrStrArr[1]);
										dataVO.setService_domain(domainStrArr[1]);
										dataVO.setService_name(naNameStrArr[i]);
										dataVO.setService_info(naOutInfoStrArr[i]);
										serviceDataMgmtList.add(dataVO);
									}
								}
							}
						}
						
						int nTotalCount = serviceDataMgmtList.size();
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						vo.setServiceDataMgmtList(serviceDataMgmtList);
						vo.setCount(nTotalCount);
						
						mav.addObject("serviceDataMgmtListInfo", vo);
						
						logger.info("serviceDataMgmt End");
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
	
	@RequestMapping(value={"/serviceDataMgmt"}, method= {RequestMethod.POST})
	public String admLogListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("serviceDataMgmtListInfo") ServiceDataMgmtListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("serviceDataMgmt Redirect Start");
		
		if(null != params) {
			vo = (ServiceDataMgmtListVO) params.get("serviceDataMgmtListInfo");
		}
		
		redirectAttributes.addFlashAttribute("serviceDataMgmtListInfo", vo);
		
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
		
		logger.info("serviceDataMgmt Redirect End");
		
		return "redirect:/serviceDataMgmt?"+encdeSessionID;
	}
}
