package com.secrab.na.controller.policy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.cds.IpmacMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.NaIpmacMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.RpcUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.IpmacListVO;
import com.secrab.na.vo.IpmacVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class PolicyIpmacController {
	private static Logger logger = LoggerFactory.getLogger(PolicyIpmacController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;

	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.NaIpmacMapper")
	NaIpmacMapper naIpmacMapper;
	
	@Resource(name="com.secrab.na.mapper.cds.IpmacMapper")
	IpmacMapper cdsIpmacMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/policyIpMac"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView policyListView (HttpServletRequest req, HttpServletResponse res, 
													  @ModelAttribute("ipMacListInfo") IpmacListVO vo, HttpSession httpSession) 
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
			logger.info("ipMacList Session ID Check Start");
			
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
				logger.info("ipMacList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/policyIpMac");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("ipPoolList Start");
						
						mav.setViewName("policy/policy_ipmac_list");
						
						//common
						int nTotalCount = naIpmacMapper.selectPolicyIpMacCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						else {
							vo.setNaPage(nTotalPages);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						List<IpmacVO> ipMacList =  naIpmacMapper.selectPolicyIpMac(vo);
						
						//na
						int naTotalCount = naIpmacMapper.selectNaIpMacCnt(vo);
						int naTotalPages = (naTotalCount%vo.getNaListCount()) > 0 ? (naTotalCount/vo.getNaListCount()) + 1 : (naTotalCount/vo.getNaListCount());
						
						if ( naTotalPages < vo.getNaPage() ) {
							vo.setNaPage(1);
						}
						else {
							vo.setNaPage(naTotalPages);
						}
						// 현재 페이지 시작점
						vo.setNaPageIndex((vo.getNaPage() - 1) * vo.getNaListCount());
						List<IpmacVO> naIpMacList =  naIpmacMapper.selectNaIpMac(vo);
						
						//cds
						//common
						int cdsTotalCount = 0;
						try {
							cdsTotalCount = cdsIpmacMapper.selectIpmacCnt(vo);
						}catch (Exception e) {
							logger.error("CDS IP IS NULL!");
						}
						int cdsTotalPages = (cdsTotalCount%vo.getIpmacListCount()) > 0 ? (cdsTotalCount/vo.getIpmacListCount()) + 1 : (cdsTotalCount/vo.getIpmacListCount());
						
						if ( cdsTotalPages < vo.getIpmacPage() ) {
							vo.setIpmacPage(1);
						}
						else {
							vo.setIpmacPage(cdsTotalPages);
						}
						
						// 현재 페이지 시작점
						vo.setIpmacPageIndex((vo.getIpmacPage() - 1) * vo.getIpmacListCount());
						List<IpmacVO> cdsIpMacList =  new ArrayList<>();
						try {
							cdsIpMacList = cdsIpmacMapper.selectIpmac(vo);
						}catch (Exception e) {
							logger.error("CDS IP IS NULL!");
						}
						vo.setIpmacList(ipMacList);
						vo.setNaIpmacList(naIpMacList);
						vo.setCdsIpmacList(cdsIpMacList);
						vo.setCount(nTotalCount);
						vo.setNaCount(naTotalCount);
						vo.setIpmacCount(cdsTotalPages);
						vo.setSyncTag(vo.getSyncTag() == null ? true : vo.getSyncTag());
						mav.addObject("ipMacListInfo", vo);
						req.getSession().setAttribute("ipMacTabId",(vo.getIpMacTabId() == ""? "commonIpMac" : vo.getIpMacTabId()));
						logger.info("ipMacListInfo End");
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
	
	@RequestMapping(value={"/policyIpMac"}, method= {RequestMethod.POST})
	public String policyListView (HttpServletRequest req, HttpServletResponse res, 
								  @ModelAttribute("ipMacListInfo") IpmacListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) 
								  throws Exception {
		logger.info("policyIpMacList Redirect Start");
		
		if(null != params) {
			vo = (IpmacListVO) params.get("ipMacListInfo");
		}
		redirectAttributes.addFlashAttribute("ipMacListInfo", vo);
		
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
		
		logger.info("policyIpMacList Redirect End");
		
		return "redirect:/policyIpMac?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/policyIpMacRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyIpMacRegist (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> ipMac, HttpSession httpSession) throws Exception{
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) ipMac.get("msg");
		String tabId = (String) ipMac.get("tabId");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		try {
			logger.info("policyIpMacRegist Insert Start");
			int updIdx = CommonUtil.getIntToIntDefault(naIpmacMapper.selectNaPolicyIpMACOne(ipMac), 0);
			if ( updIdx > 0 ) {
				ipMac.put("idx",updIdx);
			}
			else {
				int idx = CommonUtil.getIntToIntDefault(naIpmacMapper.selectMaxIdx(), 0);
				int cdsIdx = CommonUtil.getIntToIntDefault(cdsIpmacMapper.selectMaxIdx(), 0);
				ipMac.put("idx", (idx >= cdsIdx ? ++idx : ++cdsIdx));
			}
		} catch (Exception e) {
			logger.error("policyIpMacRegist Insert Err 1 : " + e);
			retMap.put("msg", e.getMessage());
		}
		
		//mac 정보가 있는지 확인
		if ( ipMac.get("mac") != null && !ipMac.get("mac").toString().equals("")) {
			try {
				if ( !tabId.equals("#naIpMac")) {
					cdsIpmacMapper.insUpdIpmac(ipMac);
				}
			}catch (Exception e) {
				logger.error("policyIpMacRegist Insert Err  2 : "+e.getMessage());
				retMap.put("msg", e.getMessage());
			}
			try {
				if ( !tabId.equals("#cdsIpMac")) {
					naIpmacMapper.insUpdFilterSrc(ipMac);
				}
			}catch (Exception e) {
				logger.error("policyIpMacRegist Insert Err  3 : "+e.getMessage());
				retMap.put("msg", e.getMessage());
			}
		}
		try {
			naIpmacMapper.insNaPolicyIp(ipMac);
			strResult = "success";
		}catch (Exception e) {
			logger.error("policyIpMacRegist Insert Err  4 : "+e.getMessage());
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg+"/ Result : "+strResult));
		logger.info("policyIpMacRegist Insert End");
		
		return retMap;
	}
	
	/**
	 * 수정 데이터 조회
	 * @param req
	 * @param res
	 * @param ipMac
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policyIpMacModifyView"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> policyIpMacModifyView (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> ipMac, HttpSession httpSession) throws Exception{
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) ipMac.get("msg");
		String tabId = (String) ipMac.get("tabId");
		String strResult = "fail";
		HashMap<String, Object> retMap = new HashMap<>();
		
		try {
			if ( tabId.equals("#cdsIpMac")) {
				retMap.put("IpmacVO", cdsIpmacMapper.selectIpmacModifyView(ipMac));
			}
			else if ( tabId.equals("#naIpMac")) {
				retMap.put("IpmacVO", naIpmacMapper.selectnaIpMacModifyView(ipMac));
			}
			else {
				retMap.put("IpmacVO", naIpmacMapper.selectPolicyIpMacModifyView(ipMac));
			}
			strResult = "success";
		}catch (Exception e) {
			logger.error("policyIpMacModify Update Err  4 : "+e.getMessage());
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg+"/ Result : "+strResult));
		logger.info("policyIpMacModify Update End");
		
		return retMap;
	}
	
	/**
	 * 수정
	 * @param req
	 * @param res
	 * @param ipMac
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policyIpMacModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyIpMacModify (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> ipMac, HttpSession httpSession) throws Exception{
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) ipMac.get("msg");
		String strResult = "fail";
		String tabId = (String) ipMac.get("tabId");
		HashMap<String, String> retMap = new HashMap<>();
		
		//mac 정보가 있는지 확인
		if ( ipMac.get("mac") != null && !ipMac.get("mac").toString().equals("")) {
			try {
				if ( !tabId.equals("#naIpMac")) {
					cdsIpmacMapper.insUpdIpmac(ipMac);
				}
			}catch (Exception e) {
				logger.error("policyIpMacModify Update Err  2 : "+e.getMessage());
				retMap.put("msg", e.getMessage());
			}
			try {
				if ( !tabId.equals("#cdsIpMac")) {
					naIpmacMapper.insUpdFilterSrc(ipMac);
				}
			}catch (Exception e) {
				logger.error("policyIpMacModify Update Err  3 : "+e.getMessage());
				retMap.put("msg", e.getMessage());
			}
		}
		try {
			naIpmacMapper.updNaPolicyIp(ipMac);
			strResult = "success";
		}catch (Exception e) {
			logger.error("policyIpMacModify Update Err  4 : "+e.getMessage());
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg+"/ Result : "+strResult));
		logger.info("policyIpMacModify Update End");
		
		return retMap;
	}
	
	@RequestMapping(value={"/policyIpMacDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyIpMacDelete (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> ipMac, HttpSession httpSession) throws Exception{
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) ipMac.get("msg");
		String strResult = "fail";
		String tabId = (String) ipMac.get("tabId");
		HashMap<String, String> retMap = new HashMap<>();
		
		//mac 정보가 있는지 확인
		if ( ipMac.get("mac") != null && !ipMac.get("mac").toString().equals("")) {
			try {
				if ( !tabId.equals("#naIpMac")) {
					cdsIpmacMapper.delIpmac(ipMac);
				}
			}catch (Exception e) {
				logger.error("policyIpMacDelete Update Err  2 : "+e.getMessage());
				retMap.put("msg", e.getMessage());
			}
			try {
				if ( !tabId.equals("#cdsIpMac")) {
					naIpmacMapper.delFilterSrc(ipMac);
				}
			}catch (Exception e) {
				logger.error("policyIpMacModify Update Err  3 : "+e.getMessage());
				retMap.put("msg", e.getMessage());
			}
		}
		try {
			naIpmacMapper.delNaPolicyIp(ipMac);
			strResult = "success";
		}catch (Exception e) {
			logger.error("policyIpMacModify Update Err  4 : "+e.getMessage());
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg+"/ Result : "+strResult));
		logger.info("policyIpMacDelete Update End");
		
		return retMap;
	}
	
	//동기화
	@RequestMapping(value={"/policIpMacSync"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policIpMacSync (HttpServletRequest req, HttpServletResponse res, 
																@RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			String[] na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",");
			String cds_ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
			String command = ConstUtil.getCommand("db", "ipmac");
			String socketRet = "fail";

			//CDS 동기화
			if ( !policy.get("tabId").toString().equals("#naIpMac")) {
				socketRet =SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, command, cds_ip);
				if ( socketRet.contains("ok") ) {
					socketRet = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, command, cds_ip);
					if ( !socketRet.contains("ok") ){
						strResult = "ReloadPolicy config : Fail CDS (H)";
					}
				}else {
					 strResult = "ReloadPolicy config : Fail CDS (N)";
				}
			}
			
			//NA 동기화
			if (policy.get("tabId").toString() != "#cdsIpMac") {
				logger.info("Policy Sync Start Mode("+userVO.getNa_pairmode()+")");
				if ( socketRet.contains("ok") || policy.get("tabId").toString().equals("#naIpMac")) {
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
			logger.error("policIpMacSync Sync Err " + e);
			retMap.put("msg", e.getMessage());
		}
		
		logger.info("policIpMacSync Sync End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	/**
	 * ip,domain list get
	 * @param req
	 * @param res
	 * @param ipmac
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/netneighList"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> netneighList (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> ipmac, HttpSession httpSession) throws Exception {
		List<IpmacVO> netList = new ArrayList<IpmacVO>();
		Map<String, Object> map = new HashMap<>();
		int location = Integer.parseInt((String) ipmac.get("location"));
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		RpcUtil rpcUtil = new RpcUtil();
		JSONParser parser = new JSONParser();
		String in = "";
		
		try {
			logger.info("netneighList Start");
			String ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
			String[] naIp = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",");
			
			// H:1, N:2
			if(userVO.getNa_pairmode() == ConstUtil.SINGLE_MODE) {
				if (  location == ConstUtil.LOC_H) {
					String retRpc = rpcUtil.getRpcResultStr(ConstUtil.RPC_NETNEIGH, naIp[0],ConstUtil.CONN_IN_H_PORT);
		            JSONObject jsonObject = (JSONObject) parser.parse(retRpc);
		            for (Object key : jsonObject.keySet()) {
		                String keyStr = (String) key;
		                Object value = jsonObject.get(keyStr);
		                if (value instanceof JSONObject) {
		                    JSONObject innerObj = (JSONObject) value;
	                    	IpmacVO vo = new IpmacVO();
							vo.setIp(innerObj.get("ip").toString());
							vo.setMac(innerObj.get("mac").toString());
							netList.add(vo);
		                }
		            }
				}
				else {
					in = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "si netneigh\n", ip);	
					JSONParser jsonParser = new JSONParser();
					JSONObject inJsonObject = (JSONObject) jsonParser.parse(in);
					
					for(int i=1; i<inJsonObject.size(); i++) {
						//001~999
						String idx = String.format("%03d%n",i).trim();
						
						JSONObject temp = (JSONObject) jsonParser.parse(inJsonObject.get(idx).toString());
						
						IpmacVO vo = new IpmacVO();
						vo.setIp(temp.get("ip").toString());
						vo.setMac(temp.get("mac").toString());
						netList.add(vo);
					}
				}
			} else {
				if (  location == ConstUtil.LOC_H) {
					String retRpc = rpcUtil.getRpcResultStr(ConstUtil.RPC_NETNEIGH, naIp[0],ConstUtil.CONN_IN_H_PORT);
		            JSONObject jsonObject = (JSONObject) parser.parse(retRpc);
		            for (Object key : jsonObject.keySet()) {
		                String keyStr = (String) key;
		                Object value = jsonObject.get(keyStr);
		                if (value instanceof JSONObject) {
		                    JSONObject innerObj = (JSONObject) value;
	                    	IpmacVO vo = new IpmacVO();
							vo.setIp(innerObj.get("ip").toString());
							vo.setMac(innerObj.get("mac").toString());
							netList.add(vo);
		                }
		            }
				}
				else {
					String retRpc = rpcUtil.getRpcResultStr(ConstUtil.RPC_NETNEIGH, ip,ConstUtil.CONN_IN_N_PORT);
		            JSONObject jsonObject = (JSONObject) parser.parse(retRpc);
		            for (Object key : jsonObject.keySet()) {
		                String keyStr = (String) key;
		                Object value = jsonObject.get(keyStr);
		                if (value instanceof JSONObject) {
		                    JSONObject innerObj = (JSONObject) value;
	                    	IpmacVO vo = new IpmacVO();
							vo.setIp(innerObj.get("ip").toString());
							vo.setMac(innerObj.get("mac").toString());
							netList.add(vo);
		                }
		            }
				}
			}
			map.put("netList", netList);
			
		} catch (Exception e) {
			logger.error("netneighList Err " + e);
		}
		
		logger.info("netneighList End");
		
		return map;
	}
}
