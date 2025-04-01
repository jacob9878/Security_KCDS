package com.secrab.na.controller.policy;

import java.io.IOException;
import java.io.PrintWriter;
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

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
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
import com.secrab.na.mapper.cds.CdsSnatIpMapper;
import com.secrab.na.mapper.cds.ProxyMapper;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.SnatIpMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.scheduler.SchedulerRunner;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CdsSnatIpListVO;
import com.secrab.na.vo.CdsSnatIpVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.CommonConfigProxyListVO;
import com.secrab.na.vo.CommonConfigProxyVO;
import com.secrab.na.vo.ConfigProxyVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.NaConfigProxyListVO;
import com.secrab.na.vo.NaConfigProxyVO;
import com.secrab.na.vo.NaSnatIpListVO;
import com.secrab.na.vo.NaSnatIpVO;
import com.secrab.na.vo.ProxyListVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.SnatIpListVO;
import com.secrab.na.vo.SnatIpVO;
import com.secrab.na.vo.AdmSessionVO;

@EnableScheduling
@Controller
public class SnatIpController {
	private static Logger logger = LoggerFactory.getLogger(SnatIpController.class);
	private static String os = System.getProperty("os.name").toLowerCase();
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
	@Resource(name = "cdsDatasource")
	private DataSource cdsDatasource;
	
	@Autowired
	SchedulerRunner runner;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.SnatIpMapper")
	SnatIpMapper snatIpMapper;
	
	@Resource(name="com.secrab.na.mapper.cds.CdsSnatIpMapper")
	CdsSnatIpMapper cdsSnatIpMapper;
	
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
	@RequestMapping(value={"/snatIp"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView snatIpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("snatIpListInfo")SnatIpListVO vo, @ModelAttribute("naSnatIpListInfo") NaSnatIpListVO navo, @ModelAttribute("cdsSnatIpListInfo") CdsSnatIpListVO cdsvo, HttpSession httpSession) throws Exception {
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
			logger.info("snatIpList Session ID Check Start");
			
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
				logger.info("snatIpList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/snatIp");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("snatIpList Start");
						
						mav.setViewName("policy/snat_ip_list");
						
						// snat_ip list start
						int sTotalCount = snatIpMapper.selectSnatCnt(vo);
						
						int sTotalPages = (sTotalCount%vo.getListCount()) > 0 ?(sTotalCount/vo.getListCount()) + 1 : (sTotalCount/vo.getListCount());
					
						if ( sTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						logger.info("pageIndex : " + vo.getPageIndex()+ ", page : " + vo.getPage());
						
						List<SnatIpVO> snatIpList = snatIpMapper.selectSnatIp(vo);
						
						vo.setSnatIpList(snatIpList);
						vo.setCount(sTotalCount);
						vo.setPages(sTotalPages);
						
						int naSTotalCount = snatIpMapper.selectNaSnatCnt(navo);
						
						int naSTotalPages = (naSTotalCount%navo.getNaListCount()) > 0 ?(naSTotalCount/navo.getNaListCount()) + 1 : (naSTotalCount/navo.getNaListCount());
						
						if(naSTotalPages < navo.getNaPage()) {
							navo.setNaPage(1);
						}
						
						List<NaSnatIpVO> naSnatIpList = snatIpMapper.selectNaSnatIp(navo);
						
						navo.setNaSnatIpList(naSnatIpList);
						navo.setNaCount(naSTotalCount);
						navo.setNaPages(naSTotalPages);
						
						logger.info("naSnatIp : " + naSnatIpList.toString());
						
						//DB Conn Test
						try (Connection connection = cdsDatasource.getConnection()) {
							// cds proxy_config list start
							int cdsSTotalCount = cdsSnatIpMapper.selectCdsSnatIpCnt(cdsvo);
							int cdsSnatPages = (cdsSTotalCount%cdsvo.getCdsListCount()) > 0 ? (cdsSTotalCount/cdsvo.getCdsListCount()) + 1 : (cdsSTotalCount/cdsvo.getCdsListCount()) ;
							
							if ( cdsSnatPages < cdsvo.getCdsPage() ) {
								cdsvo.setCdsPage(1);
							}
							
							List<CdsSnatIpVO> cdsSnatIpList = cdsSnatIpMapper.selectCdsSnatIp(cdsvo);
							
							cdsvo.setCdsSnatIpList(cdsSnatIpList);
							cdsvo.setCdsCount(cdsSTotalCount);
							cdsvo.setCdsPage(cdsSnatPages);
							mav.addObject("cdsSnatIpListInfo", cdsvo);
						}
						
						mav.addObject("snatIpListInfo", vo);
						mav.addObject("naSnatIpListInfo", navo);
						
					}
				}else {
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
	
	@RequestMapping(value={"/snatIp"}, method= {RequestMethod.POST})
	public String snatIpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("snatIpListInfo") SnatIpListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("snatIpList Redirect Start");
		
		if(null != params) {
			vo = (SnatIpListVO) params.get("snatIpListInfo");
		}
		
		redirectAttributes.addFlashAttribute("snatIpListInfo", vo);
		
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
		
		logger.info("snatIpList Redirect End");
		
		return "redirect:/snatIp?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/naSnatIp"}, method= {RequestMethod.POST})
	public String naSnatIpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("naSnatIpListInfo") NaSnatIpListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("snatIpList Redirect Start");
		
		if(null != params) {
			vo = (NaSnatIpListVO) params.get("naSnatIpListInfo");
		}
		
		redirectAttributes.addFlashAttribute("naSnatIpListInfo", vo);
		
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
		
		logger.info("snatIpList Redirect End");
		
		return "redirect:/snatIp?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/cdsSnatIp"}, method= {RequestMethod.POST})
	public String cdsSnatIpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("cdsSnatIpListInfo") CdsSnatIpListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("snatIpList Redirect Start");
		
		if(null != params) {
			vo = (CdsSnatIpListVO) params.get("cdsSnatIpListInfo");
		}
		
		redirectAttributes.addFlashAttribute("cdsSnatIpListInfo", vo);
		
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
		
		logger.info("snatIpList Redirect End");
		
		return "redirect:/snatIp?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/snatIpRegist"}, method = {RequestMethod.POST})
	public ModelAndView snatIpRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> snat, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) snat.get("msg");
		String strResult = "fail";
		String tabId = (String) snat.get("tabId");
		
		Map<String, Object> naMap = new HashMap<>(snat);
		Map<String, Object> cdsMap = new HashMap<>(snat);
		try {
			logger.info("SnatIp Insert Start");
			if ( (int)snat.get("idx") == 0 ){
				int idx = snatIpMapper.selectMaxIdx();
				int cdsIdx = cdsSnatIpMapper.selectMaxIdx();
				snat.put("idx", (idx >= cdsIdx ? ++idx : ++cdsIdx));
				naMap.replace("idx", idx);
				cdsMap.replace("idx", idx);
			}
		} catch (Exception e) {
			logger.error("SnatIp Insert Err 1 : " + e);
		}
		
		try {
			//공통일 경우 변경
			if ( snat.get("tabId").toString().equals("#snatip") ) {
				naMap.replace("location", "");
				naMap.replace("location", snat.get("location"));
				
				naMap.replace("enabled", "");
				naMap.replace("enabled", snat.get("enabled"));
				
				naMap.replace("label","");
				naMap.replace("label", snat.get("label"));
				
				naMap.replace("org_ip","");
				naMap.replace("org_ip",snat.get("org_ip"));
				
				naMap.replace("nat_ip","");
				naMap.replace("nat_ip",snat.get("nat_ip"));
			}

			logger.debug("NA MAP :: "+naMap.toString());
			logger.debug("CDS MAP :: "+cdsMap.toString());
			
			snatIpMapper.insNaSnatIp(naMap);
			cdsSnatIpMapper.insCdsSnatIp(cdsMap);
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		
		}catch (Exception e) {
			logger.error("SnatIp Insert Err 2 " + e);
		}
		return new ModelAndView("policy/snat_ip_list");
		
	}
	
	@RequestMapping(value={"/cdsSnatIpRegist"}, method = {RequestMethod.POST})
	public ModelAndView cdsSnatIpRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> snat, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) snat.get("msg");
		String strResult = "fail";
		
		try {
			//DB Conn Test
			try (Connection connection = cdsDatasource.getConnection()) {
				cdsSnatIpMapper.insCdsSnatIp(snat);
				strResult = "success";
				
				JSONObject jsonObj1 = new JSONObject();
				jsonObj1.put("result", strResult);
				
				PrintWriter out1 = res.getWriter(); 
				out1.print(jsonObj1.toJSONString());
				out1.flush();
				out1.close();
				logger.info("SnatIp Insert End");
			}
			
			
		}catch (Exception e) {
			logger.error("SnatIp Insert Err " + e);
		}
		return new ModelAndView("policy/snat_ip_list");
		
	}
	
	@RequestMapping(value={"/snatModifyView"}, method= {RequestMethod.POST})
	public @ResponseBody List<SnatIpVO> snatIpModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> snat, HttpSession httpSession) throws Exception {
		List<SnatIpVO> snatIpList = new ArrayList<SnatIpVO>();
		
		try {
			logger.info("snatModifyView Start");
			snatIpList = snatIpMapper.selectSnatIpModifyView(snat);
			
		}catch (Exception e) {
			logger.error("snatModifyView Err " + e);
		} 
		
		logger.info("snatModifyView End");
		
		return snatIpList;
	}
	
	@RequestMapping(value={"/cdsSnatModifyView"}, method= {RequestMethod.POST})
	public @ResponseBody List<CdsSnatIpVO> cdsSnatIpModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> snat, HttpSession httpSession) throws Exception {
		List<CdsSnatIpVO> cdsSnatIpList = new ArrayList<CdsSnatIpVO>();
		
		try {
			logger.info("CDS snatModifyView Start");
			cdsSnatIpList = cdsSnatIpMapper.selectCdsSnatIpModifyView(snat);
			
		}catch (Exception e) {
			logger.error("CDS snatModifyView Err " + e);
		} 
		
		logger.info("CDS snatModifyView End");
		
		return cdsSnatIpList;
	}
	
	@RequestMapping(value={"/snatModify"}, method= {RequestMethod.POST})
	public ModelAndView snatIpModify (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> snat, HttpSession httpSession) throws Exception {

		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		try {
			logger.info("snatModify Start");
			
			snatIpMapper.snatIpModify(snat);
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		}catch (Exception e) {
			logger.error("snatModify Err " + e);
		} 
		
		logger.info("snatModify End");
		
		return new ModelAndView("policy/snat_ip_list");
	}
	
	@RequestMapping(value={"/cdsSnatModify"}, method= {RequestMethod.POST})
	public ModelAndView cdsSnatIpModify (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> snat, HttpSession httpSession) throws Exception {

		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		try {
			logger.info("cdsSnatModify Start");
			//DB Conn Test
			try (Connection connection = cdsDatasource.getConnection()) {
				
				logger.info("snat : " + snat.toString());
				cdsSnatIpMapper.cdsSnatIpModify(snat);
				
				strResult = "success";
				
				JSONObject jsonObj = new JSONObject();
				jsonObj.put("result", strResult);
				
				PrintWriter out = res.getWriter(); 
				out.print(jsonObj.toJSONString());
				out.flush();
				out.close();
			}
			
		}catch (Exception e) {
			logger.error("cdsSnatModify Err " + e);
		} 
		
		logger.info("cdsSnatModify End");
		
		return new ModelAndView("policy/snat_ip_list");
	}
	
	@RequestMapping(value={"/snatDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> snatDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> snat, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		int idx = (int) snat.get("idx");
		String msg = (String) snat.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("CDS Snat-IP Delete Start");
			logger.info("idx : " + idx);
			//snat-ip정보 삭제
			snatIpMapper.delSnatIp(idx);

			strResult = "success";
		} catch (Exception e) {
			logger.error("CDSSnat-IP Delete Err " + e);
			retMap.put("msg", e.getMessage());
		}
		
		logger.info("Snat-IP Delete End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	@RequestMapping(value={"/cdsSnatDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> cdsSnatDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> snat, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		int idx = (int) snat.get("idx");
		String msg = (String) snat.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			//DB Conn Test
			try (Connection connection = cdsDatasource.getConnection()) {
				logger.info("Snat-IP Delete Start");
				//snat-ip정보 삭제
				cdsSnatIpMapper.cdsDelSnatIp(idx);

				strResult = "success";
			}
		} catch (Exception e) {
			logger.error("Snat-IP Delete Err " + e);
			retMap.put("msg", e.getMessage());
		}
		
		logger.info("Snat-IP Delete End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	@RequestMapping(value={"/snatSync"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policySyncProcess (HttpServletRequest req, HttpServletResponse res, 
																@RequestBody Map<String, Object> snat, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) snat.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			String[] na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("mysql", "host"), "localhost").split(",");
			String cds_ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
			String command = ConstUtil.getCommand("db", "policy");
			String socketRet = "fail";
			
			logger.info(snat.get("tabId").toString());
			//CDS 동기화
			if ( !snat.get("tabId").toString().equals("#nasnatip")) {
				socketRet =SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, command, cds_ip);
				if ( socketRet.contains("ok") ) {
					socketRet = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, command, cds_ip);
				}else {
					 strResult = "ReloadPolicy config : Fail CDS (H)";
				}
			}
			
			//NA 동기화
			if (snat.get("tabId").toString() != "#cdssnatip") {
				logger.info("Policy Sync Start Mode("+userVO.getNa_pairmode()+")");
				if ( socketRet.contains("ok") || snat.get("tabId").toString().equals("#naPolicy")) {
					String reloadPolicy = SocketUtil.nasyncRequest(1022,ConstUtil.RPC_POLICY, na_ip[0], ConstUtil.CONNECT_FAIL_CNT0);
					if(!CommonUtil.isRequestSuccessful(reloadPolicy)) {
						 strResult = "ReloadPolicy config : Fail NA (H)";
					}else {
			               if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE ) {
			            	   reloadPolicy = SocketUtil.nasyncRequest(1033,ConstUtil.RPC_POLICY, cds_ip, ConstUtil.CONNECT_FAIL_CNT0);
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
				else {
					strResult = "ReloadPolicy config : Fail CDS (N)";
				}
			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
		} catch (Exception e) {
			logger.error("SNAT-IP Sync Err " + e);
			retMap.put("msg", e.getMessage());
		}
		
		logger.info("SNAT-IP Sync End");
		retMap.put("result", strResult);
		return retMap;
	}
	
}
