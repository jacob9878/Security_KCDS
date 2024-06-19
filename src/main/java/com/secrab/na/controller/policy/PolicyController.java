package com.secrab.na.controller.policy;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.FilterSrcMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.PolicyIpMapper;
import com.secrab.na.mapper.na.PolicyMapper;
import com.secrab.na.mapper.na.ProtocolVerMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.SvrPolicyMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.FileView;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.FilterSrcVO;
import com.secrab.na.vo.IpmacVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.PolicyConfigVO;
import com.secrab.na.vo.PolicyIpVO;
import com.secrab.na.vo.PolicyListVO;
import com.secrab.na.vo.PolicyVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.SvrPolicyListVO;


@Controller
public class PolicyController {
	private static Logger logger = LoggerFactory.getLogger(PolicyController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.PolicyMapper")
	PolicyMapper policyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolVerMapper")
	ProtocolVerMapper protocolVerMapper;
	
	@Resource(name="com.secrab.na.mapper.na.PolicyIpMapper")
	PolicyIpMapper policyIpMapper;
	
	@Resource(name="com.secrab.na.mapper.na.FilterSrcMapper")
	FilterSrcMapper filterSrcMapper;
	
	@Resource(name="com.secrab.na.mapper.na.SvrPolicyMapper")
	SvrPolicyMapper svrPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/policy"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView policyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("policyListInfo") PolicyListVO vo, @ModelAttribute("svrPolicyListInfo") SvrPolicyListVO svrPolicyVO, HttpSession httpSession) throws Exception {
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
			logger.info("policyList Session ID Check Start");
			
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
				logger.info("policyList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/policy");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("policyList Start");
						
						mav.setViewName("policy/policy_list");
						
						int nTotalCount = policyMapper.selectPolicyCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<PolicyVO> policyList =  policyMapper.selectPolicy(vo);
						List<CodeVO> protocolCodeList = codeMapper.selectPolicyCode();
						
						vo.setPolicyList(policyList);
						vo.setProtocolCodeList(protocolCodeList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						logger.info("svrPolicyList Start");
						
						int svrPolicyTotalCount = svrPolicyMapper.selectSvrPolicyCnt(svrPolicyVO);
						int svrPolicyTotalPages = (svrPolicyTotalCount % svrPolicyVO.getSvrListCount()) > 0 ? (svrPolicyTotalCount / svrPolicyVO.getSvrListCount()) + 1 : (svrPolicyTotalCount / svrPolicyVO.getSvrListCount());
						
						if ( svrPolicyTotalPages < svrPolicyVO.getSvrPages() ) {
							svrPolicyVO.setSvrPage(1);
						}
						
						// 현재 페이지 시작점
						svrPolicyVO.setSvrPageIndex((svrPolicyVO.getSvrPage() - 1) * svrPolicyVO.getSvrListCount());
						
						List<PolicyConfigVO> svrPolicyList =  svrPolicyMapper.selectSvrPolicy(svrPolicyVO);
						svrPolicyVO.setSvrPolicyList(svrPolicyList);
						svrPolicyVO.setSvrCount(svrPolicyTotalCount);
						svrPolicyVO.setSvrPages(svrPolicyTotalPages);
						
						mav.addObject("svrPolicyListInfo", svrPolicyVO);
						logger.info("svrPolicyList End");
						
						mav.addObject("policyListInfo", vo);
						logger.info("policyList End");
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
	
	@RequestMapping(value={"/policy"}, method= {RequestMethod.POST})
	public String policyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("policyListInfo") PolicyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("policyList Redirect Start");
		
		if(null != params) {
			vo = (PolicyListVO) params.get("policyListInfo");
		}
		
		redirectAttributes.addFlashAttribute("policyListInfo", vo);
		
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
		
		logger.info("policyList Redirect End");
		
		return "redirect:/policy?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/policyProtocolList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> policyProtocolList (HttpServletRequest req, HttpServletResponse res) throws Exception {
		List<CodeVO> policyProtocolList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("policyProtocolList Start");
			
			policyProtocolList = codeMapper.selectPolicyCode();
			
			map.put("policyProtocolList", policyProtocolList);

		} catch (Exception e) {
			logger.error("policyProtocolList Err " + e);
		}
		
		logger.info("policyProtocolList End");
		
		return map;
	}
	
	@RequestMapping(value={"/policyProtocolVerList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy) throws Exception {
		List<ProtocolVersionVO> protocolVerList = new ArrayList<ProtocolVersionVO>();
		List<CodeVO> policyProtocolList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("policyProtocolVerList Start");
			
			protocolVerList = protocolVerMapper.selectCvipProtocolVer(policy);
			policyProtocolList = codeMapper.selectPolicyCode();
			
			map.put("protocolVerList", protocolVerList);
			map.put("policyProtocolList", policyProtocolList);
			
		} catch (Exception e) {
			logger.error("policyProtocolVerList Err " + e);
		}
		
		logger.info("policyProtocolVerList End");
		
		return map;
	}
	
	@RequestMapping(value={"/policySourceIpList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> policySourceIpListAjax (HttpServletRequest req, HttpServletResponse res) throws Exception {
		List<PolicyIpVO> sourceIpList = new ArrayList<PolicyIpVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("policySourceIpList Start");
			
			sourceIpList = policyIpMapper.selectSourceIp();
			
			map.put("sourceIpList", sourceIpList);
			
		} catch (Exception e) {
			logger.error("policySourceIpList Err " + e);
		}
		
		logger.info("policySourceIpList End");
		
		return map;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/policyRegist"}, method=RequestMethod.POST)
	public ModelAndView policyRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		FilterSrcVO srcVO = new FilterSrcVO();
		ArrayList<HashMap<String, String>> filteSrcList = (ArrayList<HashMap<String, String>>) policy.get("sourceIpList");

		try {
			logger.info("Policy Insert Start");
			policyMapper.insPolicy(policy);
			int policyNo = policyMapper.selectPolicyNo();
			
			for(int i = 0; i <filteSrcList.size(); i++) {
				srcVO.setPolicy_no(policyNo);
				srcVO.setS_ip(filteSrcList.get(i).get("sip"));
				srcVO.setS_mac(filteSrcList.get(i).get("smac"));
				filterSrcMapper.insFilterSrc(srcVO);
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Policy Insert Err " + e);
		}
		
		logger.info("Policy Insert End");
		
		return new ModelAndView("policy/policy_list");
	}

	@RequestMapping(value = "/getSrcList", method = RequestMethod.POST)
	public @ResponseBody Map<String, Object> getSrcList(HttpServletRequest req, HttpServletResponse res) throws Exception {
		Map<String, Object> map = new HashMap<>();
		ArrayList<FilterSrcVO> srcList = new ArrayList<FilterSrcVO>();
		String in = "";
		
		try {
			String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
			
			in = SocketUtil.nasyncRequest(1022, "si netneigh\n", na_ip);
			
			logger.info("in : {}", in);
			
			JSONParser jsonParser = new JSONParser();
			JSONObject inJsonObject = (JSONObject) jsonParser.parse(in);
			
			
			// 번지수말고 성공 결과와 사유도 객체로 하나 더남아서 해당 객체까지 불러오려고할 때 null이 발생하여 -1 해줌.
			for(int i=1; i<inJsonObject.size() -1; i++) {
				//001~999
				String idx = String.format("%03d%n",i).trim();
				
				logger.info("idx : " + idx);
				
				JSONObject temp = (JSONObject) jsonParser.parse(inJsonObject.get(idx).toString());
				
				logger.info("temp  : {}", temp.toJSONString());
				
				FilterSrcVO vo = new FilterSrcVO();
				vo.setS_ip(temp.get("ip").toString());
				vo.setS_mac(temp.get("mac").toString());
				srcList.add(vo);
			}

		} catch (Exception e) {
			logger.error("Get Src List Err " + e);
		}
		map.put("srcList", srcList);
		return map;
	}
	
	@RequestMapping(value={"/policyModifyView"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> policyModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policyNo) throws Exception {
		List<PolicyVO> policyList = new ArrayList<PolicyVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("policyModifyView Start");
			
			policyList = policyMapper.selectPolicyModifyView(policyNo);
			List<FilterSrcVO> policyIpList = filterSrcMapper.selectFilterSrc(policyNo);
			map.put("policyList", policyList);
			map.put("policyIpList", policyIpList);
			
		} catch (Exception e) {
			logger.error("policyModifyView Err " + e);
		} 
		
		logger.info("policyModifyView End");
		
		return map;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/policyModify"}, method=RequestMethod.POST)
	public ModelAndView policyModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		int policyNo = (int) policy.get("policy_no");
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		FilterSrcVO srcVO = new FilterSrcVO();
		ArrayList<HashMap<String, String>> filteSrcList = (ArrayList<HashMap<String, String>>) policy.get("sourceIpList");
		
		try {
			logger.info("Policy Modify Start");

			policyMapper.uptPolicy(policy);
			
			filterSrcMapper.delFilterSrc(policyNo);
			
			for(int i = 0; i <filteSrcList.size(); i++) {
				srcVO.setPolicy_no(policyNo);
				srcVO.setS_ip(filteSrcList.get(i).get("sip"));
				srcVO.setS_mac(filteSrcList.get(i).get("smac"));
				filterSrcMapper.insFilterSrc(srcVO);
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Policy Modify Err " + e);
		}
		
		logger.info("Policy Modify End");
		
		return new ModelAndView("policy/policy_list");
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/policyDelete"}, method=RequestMethod.POST)
	public ModelAndView policyDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		int policyNo = (int) policy.get("policy_no");
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Policy Delete Start");
			
			filterSrcMapper.delFilterSrc(policyNo);
			//상세 정책 삭제
			svrPolicyMapper.delSvrPolicy2(policyNo);
			policyMapper.delPolicy(policy);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Policy Delete Err " + e);
		}
		
		logger.info("Policy Delete End");
		
		return new ModelAndView("policy/policy_list");
	}
	
	@RequestMapping(value={"/policyDemand"}, method=RequestMethod.POST)
	public ModelAndView policyDemandProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Policy Demand Start");

			policyMapper.demandPolicy(policy);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Demand", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Policy Demand Err " + e);
		}
		
		logger.info("Policy Demand End");
		
		return new ModelAndView("policy/policy_list");
	}
	
	@RequestMapping(value={"/policySync"}, method=RequestMethod.POST)
	public ModelAndView policySyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Policy Sync Start");
			JSONParser jsonParser = new JSONParser();
			JSONObject inJsonObject;
			
			String logResult = SocketUtil.syncRequest(1031, "log_mode\n", 3, "");
			inJsonObject = (JSONObject) jsonParser.parse(logResult);
			logResult = inJsonObject.get("result").toString();
			
			if(!logResult.equals("ok")) {
				strResult = "log made : "+logResult;
			} else {
				String policyResult = SocketUtil.syncRequest(1031, "policy\n", 3, "");
				inJsonObject = (JSONObject) jsonParser.parse(policyResult);
				policyResult = inJsonObject.get("result").toString();
				
				if(!policyResult.equals("ok")) {
					strResult = "policy : "+policyResult;
				} else {
					String statusResult = SocketUtil.syncRequest(1031, "policy_status\n", 3, "");
					inJsonObject = (JSONObject) jsonParser.parse(statusResult);
					statusResult = inJsonObject.get("result").toString();
					
					if(!statusResult.equals("ok")) {
						strResult = "policy status : "+statusResult;
					} else {
						String filterNatResult = SocketUtil.syncRequest(1031, "filter_nat\n", 3, "");
						inJsonObject = (JSONObject) jsonParser.parse(filterNatResult);
						filterNatResult = inJsonObject.get("result").toString();
						
						if(!filterNatResult.equals("ok")) {
							strResult = "filter nat : "+filterNatResult;
						} else {
							String filterSrcResult = SocketUtil.syncRequest(1031, "filter_src\n", 3, "");
							inJsonObject = (JSONObject) jsonParser.parse(filterSrcResult);
							filterSrcResult = inJsonObject.get("result").toString();
							
							if(!filterSrcResult.equals("ok")) {
								strResult = "filter src : "+filterSrcResult;
							} else {
								String confResult = SocketUtil.syncRequest(1031, "policy_config\n", 3, "");
								inJsonObject = (JSONObject) jsonParser.parse(confResult);
								confResult = inJsonObject.get("result").toString();
								
								if(!confResult.equals("ok")) {
									logger.info("policy_config Start");
									strResult = "policy config : "+confResult;
								} else {
									logger.info("ReloadPolicy Start");
									String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
									msg = "ReloadPolicy\n";
									String reloadPolicy = SocketUtil.nasyncRequest(1022, msg, na_ip);
									inJsonObject = (JSONObject) jsonParser.parse(reloadPolicy);
									confResult = inJsonObject.get("result").toString();
									
									if(!confResult.equalsIgnoreCase("ok")) {
										strResult = "ReloadPolicy config : "+ confResult;
									}
									
									strResult = "success";
								}
							}
						}
					}
				}
			}
			
//			policyMapper.syncPolicy();
//			policyMapper.syncPolicyConfig();
//			policyMapper.syncFilterNat();
			Map<String, Object> parameter = new HashMap<>();
			parameter.put("event", "na_proxy2");
			policyMapper.insTableSync(parameter);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Policy Sync Err " + e);
		}
		
		logger.info("Policy Sync End");
		
		return new ModelAndView("policy/policy_list");
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/policyDetailsRegist"}, method=RequestMethod.POST)
	public ModelAndView policyDetailsRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";

		try {
			logger.info("Policy Details Insert Start");
			
			policyMapper.insPolicy(policy);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Policy Details Insert Err " + e);
		}
		
		logger.info("Policy Details Insert End");
		
		return new ModelAndView("policy/policy_list");
	}
	
	@RequestMapping(value = "/policyExcel", method = RequestMethod.POST)
	public ModelAndView policyExcelProcess(HttpServletRequest request, HttpServletResponse response, PolicyListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("policy/policy_list");

		List<PolicyVO> policyList = policyMapper.selectPolicyExcel(vo);
		
		try {
			String realName = "policy.xls";
			SaveExcel(policyList, realName);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "policy.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setPolicyList(policyList);
		mav.addObject("policyListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<PolicyVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("정책 관리");

			for (int i=0;i<100;i++) { // 너비를 자동으로 맞춰줌 
				sheet.autoSizeColumn(i);
				sheet.setColumnWidth(i, (sheet.getColumnWidth(i))+1500 );
		    }

		    //기본 설정
			CellStyle cellStyle = workbook.createCellStyle();
			cellStyle.setAlignment(HorizontalAlignment.CENTER);
			cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
			cellStyle.setBorderTop(BorderStyle.THIN);
			cellStyle.setBorderBottom(BorderStyle.THIN);
			cellStyle.setBorderLeft(BorderStyle.THIN);
			cellStyle.setBorderRight(BorderStyle.THIN);
		    cellStyle.setWrapText(true);
		    
		    //타이틀 설정
		    XSSFCellStyle titleCellStyle = (XSSFCellStyle) workbook.createCellStyle();
		    titleCellStyle.setAlignment(HorizontalAlignment.CENTER);
		    titleCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		    titleCellStyle.setBorderTop(BorderStyle.THIN);
		    titleCellStyle.setBorderBottom(BorderStyle.THIN);
		    titleCellStyle.setBorderLeft(BorderStyle.THIN);
		    titleCellStyle.setBorderRight(BorderStyle.THIN);
		    titleCellStyle.setWrapText(true);
		    
		    //font 설정
		    XSSFFont font = (XSSFFont) workbook.createFont();
		    font.setFontName("맑은 고딕");
		    titleCellStyle.setFont(font);
		    titleCellStyle.setFillForegroundColor(new XSSFColor(new byte[] {(byte) 234,(byte) 234,(byte) 234}, null));
		    titleCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		    
		    sheet.setDisplayGridlines(false);

			// Column 너비 지정
			sheet.setColumnWidth(0, 3500); //서비스 번호
			sheet.setColumnWidth(1, 3500); //방향
			sheet.setColumnWidth(2, 3500); //요청 상태
			sheet.setColumnWidth(3, 3500); //기동 상태
			sheet.setColumnWidth(4, 3500); //사용 여부
			sheet.setColumnWidth(5, 7000); //정책명
			sheet.setColumnWidth(6, 4000); //반입
			sheet.setColumnWidth(7, 4000); //반출
			sheet.setColumnWidth(8, 7000); //Bind IP
			sheet.setColumnWidth(9, 4000); //Bind PORT
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "서비스 번호", "방향", "요청 상태", "기동 상태", "사용 여부", "정책명", "반입", "반출", "Bind IP", "Bind PORT"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (PolicyVO vo : listVO) {
				row = sheet.createRow(i+1);

				Cell cell = row.createCell(0);
				cell.setCellValue(vo.getPolicy_no());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(1);
				if (vo.getDirect() == 1 ) {
					cell.setCellValue("체계->연동");
		        } else {
		        	cell.setCellValue("연동->체계");
		        }
				cell.setCellStyle(cellStyle);

				cell = row.createCell(2);
				if (vo.getDemand() == 1 ) {
		        	cell.setCellValue("기동요청");
		        } else {
		        	cell.setCellValue("정지요청");
		        }
				cell.setCellStyle(cellStyle);

				cell = row.createCell(3);
				if (vo.getStatus() == 1 ) {
		        	cell.setCellValue("기동");
		        } else {
		        	cell.setCellValue("정지");
		        }
				cell.setCellStyle(cellStyle);

				cell = row.createCell(4);
				if (vo.getUse_yn() == 1 ) {
		        	cell.setCellValue("사용");
		        } else {
		        	cell.setCellValue("미사용");
		        }
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(5);
				cell.setCellValue(vo.getName());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(6);
				if (vo.getFlow_in() == 1 ) {
		        	cell.setCellValue("ByPass");
		        } else if (vo.getFlow_in() == 2 ) {
		        	cell.setCellValue("Block");
		        } else {
		        	cell.setCellValue(vo.getFlow_in_ver());
		        }
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(7);
				if (vo.getFlow_out() == 1 ) {
		        	cell.setCellValue("ByPass");
		        } else if (vo.getFlow_out() == 2 ) {
		        	cell.setCellValue("Block");
		        } else {
		        	cell.setCellValue(vo.getFlow_out_ver());
		        }
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(8);
				cell.setCellValue(vo.getB_ip());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(9);
				cell.setCellValue(vo.getB_port());
				cell.setCellStyle(cellStyle);
				
				i++;
			}

			File file = new File(filePath);
			FileOutputStream fileOutput = new FileOutputStream(file);
			workbook.write(fileOutput);
			fileOutput.close();

			workbook.close();
		} catch(Exception ex) {
			ex.printStackTrace();
		}
	}
}
