package com.secrab.na.controller.policy;

import java.io.IOException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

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
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.cds.CdsCodeMapper;
import com.secrab.na.mapper.cds.ProxyMapper;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.scheduler.SchedulerRunner;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.ConfigProxyVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ProxyListVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.AdmSessionVO;

@EnableScheduling
@Controller
public class ProxyConfigController {
	private static Logger logger = LoggerFactory.getLogger(ProxyConfigController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
	@Resource(name = "cdsDatasource")
	private DataSource cdsDatasource;
	
	@Autowired
	SchedulerRunner runner;
	
	@Autowired
	private ProxyMapper proxyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Autowired
	private CdsCodeMapper cdsCodeMapper;
	
	@Autowired
	private CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/proxyConfig"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView proxyConfigListView (HttpServletRequest req, HttpServletResponse res, 
															@ModelAttribute("proxyConfigListInfo") ProxyListVO vo, 
															HttpSession httpSession) {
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
			
			List<AdmSessionVO> sessionList = null;
			try {
				sessionList = userMapper.selAdmSessionIp(sessonIp);
			} catch (Exception e) {
				logger.error(e.getMessage());
			}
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
					try {
						menuLevel = menuMapper.chkUserAuth(menuVO);
					} catch (Exception e) {
						logger.error(e.getMessage());
					}
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("proxyConfigList Start");
						
						mav.setViewName("policy/proxy_config_list");

						
						// 공통 config_proxy list start 
						int commonTotalCount = 0;
						try {
							commonTotalCount = proxyConfigMapper.selectCommonProxyConfigCnt(vo);
						} catch (Exception e) {
							logger.error(e.getMessage());;
						}
						int commonTotalPages = (commonTotalCount%vo.getListCount()) > 0 ? (commonTotalCount/vo.getListCount()) + 1 : (commonTotalCount/vo.getListCount());
						
						if ( commonTotalPages <vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<ConfigProxyVO> commonProxyConfigList = null;
						try {
							commonProxyConfigList = proxyConfigMapper.selectCommonProxyConfig(vo);
						} catch (Exception e) {
							logger.error(e.getMessage());
						}
						
						vo.setProxyConfigList(commonProxyConfigList);
						vo.setCount(commonTotalCount);
						vo.setPages(commonTotalPages);
						
						
						
						//  na_proxy_config list start
						int nTotalCount = 0;
						try {
							nTotalCount = proxyConfigMapper.selectProxyConfigCnt(vo);
						} catch (Exception e) {
							logger.error(e.getMessage());
						}
						int nTotalPages = (nTotalCount%vo.getNaListCount()) > 0 ? (nTotalCount/vo.getNaListCount()) + 1 : (nTotalCount/vo.getNaListCount());
						
						if ( nTotalPages < vo.getNaPage() ) {
							vo.setNaPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setNaPageIndex((vo.getNaPage() - 1) * vo.getNaListCount());
						
						List<ConfigProxyVO> naProxyConfigList = null;
						try {
							naProxyConfigList = proxyConfigMapper.selectProxyConfig(vo);
						} catch (Exception e) {
							logger.error(e.getMessage());
						}
						
						vo.setNaProxyConfigList(naProxyConfigList);
						vo.setNaCount(nTotalCount);
						vo.setNaPages(nTotalPages);
					

						// cds proxy_config list start
						int cdsProxyTotalCount = 0;
						try {
							cdsProxyTotalCount = proxyMapper.selectProxyCnt(vo);
						} catch (Exception e) {
							logger.error(e.getMessage());
						}
						int cdsProxyPages = (cdsProxyTotalCount%vo.getProxyListCount()) > 0 ? (cdsProxyTotalCount/vo.getProxyListCount()) + 1 : (cdsProxyTotalCount/vo.getProxyListCount()) ;
							
						if ( cdsProxyPages < vo.getProxyPage() ) {
							vo.setProxyPage(1);
						}
						vo.setProxyPageIndex((vo.getProxyPage() - 1) * vo.getProxyListCount());
						List<ConfigProxyVO> cdsProxyConfigList = null;
						try {
							cdsProxyConfigList = proxyMapper.selectProxy(vo);
						} catch (Exception e) {
							logger.error(e.getMessage());
						}
							
						vo.setCdsProxyConfigList(cdsProxyConfigList);
						vo.setProxyCount(cdsProxyTotalCount);
						vo.setProxyPages(cdsProxyPages);
							
						req.getSession().setAttribute("tabId", (vo.getTabId() == "" ? "#commonproxy" : vo.getTabId()));
						vo.setSyncTag((vo.getSyncTag() == null ? true : vo.getSyncTag()));
						mav.addObject("proxyConfigListInfo", vo);
						
						logger.info("proxyConfigList End");
					} else {
						mav.setViewName("error/405");
					}
				} else {
					if(sessionChk.equals("duplicate")) {
						//사용자 세션 삭제
				    	try {
							userMapper.delAdmSession(userVO2.getId());
						} catch (Exception e) {
							logger.error(e.getMessage());
						}
				    	
				    	ReturnVO retVO = new ReturnVO();
						SessionConfig.removeSession(req.getSession().getId());
		    			retVO.setError(MsgUtil.getCodeMsg("LO021"));
		    			req.getSession().setAttribute("ret", retVO);
		    			try {
							logMapper.insAdmActionLog(new AdmActionLogVO(userVO2.getId(), userVO2.getIp(), "Logout", MsgUtil.getCodeMsg("LO021")));
						} catch (Exception e) {
							logger.error(e.getMessage());
						}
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
	
	@RequestMapping(value={"/proxyCdsCodeList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res)  {
		List<CodeVO> logMaskList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("proxyCodeList Start");
			
			logMaskList = cdsCodeMapper.selectProxyCodeList("G_LOG_MASK");
			
			map.put("logMaskList", logMaskList);
			
		} catch (Exception e) {
			logger.error("proxyCodeList Err " + e);
		}
		
		logger.info("proxyCodeList End");
		
		return map;
	}
	
	@RequestMapping(value={"/naCodeList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> naSelectAjaxView (HttpServletRequest req, HttpServletResponse res) {
		List<CodeVO> logMaskList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("proxyCodeList Start");
			
			logMaskList = codeMapper.selectProxyCodeList("G_LOG_MASK");
			
			map.put("logMaskList", logMaskList);
			
		} catch (Exception e) {
			logger.error("proxyCodeList Err " + e);
		}
		
		logger.info("proxyCodeList End");
		
		return map;
	}
	
	@RequestMapping(value={"/proxyConfig"}, method= {RequestMethod.POST})
	public String proxyConfigListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("proxyConfigListInfo") ProxyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) {
		logger.info("proxyConfigList Redirect Start");
		
		if(null != params) {
			vo = (ProxyListVO) params.get("proxyConfigListInfo");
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
	
	@RequestMapping(value={"/naproxyconfig"}, method= {RequestMethod.POST})
	public String naProxyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("proxyConfigListInfo") ProxyListVO  vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) {
		logger.info("naProxyList Redirect Start");
		
		if(null != params) {
			vo = (ProxyListVO) params.get("proxyConfigListInfo");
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
		
		logger.info("naProxyList Redirect End");
		
		return "redirect:/proxyConfig?"+encdeSessionID;
	}
	@RequestMapping(value={"/cdsproxy"}, method= {RequestMethod.POST})
	public String cdsProxyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("proxyConfigListInfo") ProxyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) {
		logger.info("proxyList Redirect Start");
		
		if(null != params) {
			vo = (ProxyListVO) params.get("proxyConfigListInfo");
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
		
		logger.info("proxyList Redirect End");
		
		return "redirect:/proxyConfig?"+encdeSessionID;
	}
	
	
	@RequestMapping(value={"/proxyConfigModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<ConfigProxyVO> proxyConfigModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy){
		List<ConfigProxyVO> proxyConfigList = new ArrayList<ConfigProxyVO>();
		
		try {
			logger.info("ProxyConfigModifyView Start");
			
			proxyConfigList = proxyConfigMapper.selectProxyConfigModifyView(policy);
			
		} catch (Exception e) {
			logger.error("ProxyConfigModifyView Err " + e);
		} 
		
		logger.info("ProxyConfigModifyView End");
		
		return proxyConfigList;
	}
	
	@RequestMapping(value={"/proxyConfigModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> proxyConfigModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> proxy, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) proxy.get("msg");
		String strResult = "fail";
		String tabId = (String) proxy.get("tabId");
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			
			if ( tabId.equals("#naproxy")) {
				proxyConfigMapper.uptProxyConfig(proxy);
			}
			
			else if ( tabId.equals("#cdsproxy")) {
				proxyMapper.uptProxy(proxy);
			}else {
				proxy.put("name", proxy.get("pkey").toString());
				proxyMapper.uptProxy(proxy);
				proxyConfigMapper.uptProxyConfig(proxy);
			}
			strResult = "success";
			
		}catch (Exception e) {
			logger.error("Proxy Modify Err  2 : "+e.toString() + ", err message : " + e.getMessage());
			retMap.put("msg", e.toString());
			strResult = "fail";
		}
		retMap.put("result", strResult);
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Udp", msg+"/ Result : "+strResult));
		} catch (Exception e) {
			logger.error(e.getMessage());
		}
		logger.info("Proxy Modify End");	
		
		return retMap;
	}
	
	@RequestMapping(value={"/cdsProxyConfigModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<ConfigProxyVO> proxyModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> proxy) {
		List<ConfigProxyVO> proxyList = new ArrayList<ConfigProxyVO>();
		
		try {
			logger.info("proxyCdsModifyView Start");
			
			proxyList = proxyMapper.selectProxyModifyView(proxy);
			
		} catch (Exception e) {
			logger.error("proxyCdsModifyView Err " + e);
		} 
		
		logger.info("proxyModifyView End");
		
		return proxyList;
	}
	
	@RequestMapping(value={"/proxyConfigSync"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> naproxySyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> proxy, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) proxy.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			String[] na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",");
			String cds_ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
			String command = ConstUtil.getCommand("db", "config_proxy");
			String socketRet = "fail";

			//CDS 동기화
			if ( !proxy.get("tabId").toString().equals("#naproxy")) {
				socketRet =SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, command, cds_ip);
				if ( socketRet.contains("ok") ) {
					socketRet = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, command, cds_ip);
					if ( !socketRet.contains("ok") ) {
						strResult = "ReloadPolicy config : Fail CDS (N)";
					}
				}else {
					 strResult = "ReloadPolicy config : Fail CDS (H)";
				}
			}
			
			//NA 동기화
			if (proxy.get("tabId").toString() != "#cdsproxy") {
				logger.info("Proxy Sync Start Mode("+userVO.getNa_pairmode()+")");
				if ( socketRet.contains("ok") || proxy.get("tabId").toString().equals("#naproxy")) {
					String reloadPolicy = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_H_PORT,ConstUtil.RPC_POLICY, na_ip[0], ConstUtil.CONNECT_FAIL_CNT0);
					if(!CommonUtil.isRequestSuccessful(reloadPolicy)) {
						 strResult = "ReloadPolicy config : Fail NA (H)";
					}else {
			               if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE ) {
			            	   reloadPolicy = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_N_PORT,ConstUtil.RPC_POLICY, cds_ip, ConstUtil.CONNECT_FAIL_CNT0);
			            	   if(!CommonUtil.isRequestSuccessful(reloadPolicy)) {
			            		   strResult = "ReloadPolicy config : fail (N)";
			            	   }
			            	   else {
				            	   strResult = "success";
			            	   }
			               }
			               else {
			            	   strResult = "success";
			               }
			        }
				}
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
			
		} catch (Exception e) {
			logger.error("Proxy Sync Err " + e);
			retMap.put("msg", e.toString());
			
		}
		
		logger.info("Proxy Sync End");
		retMap.put("result", strResult);
		return retMap;
		
	}
}
