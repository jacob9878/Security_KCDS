package com.secrab.na.controller.policy;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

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
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.PolicyMapper;
import com.secrab.na.mapper.na.SvrPolicyMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.PolicyConfigVO;
import com.secrab.na.vo.PolicyIpVO;
import com.secrab.na.vo.PolicyVO;
import com.secrab.na.vo.RetuenVO;
import com.secrab.na.vo.SvrPolicyListVO;


@Controller
public class SvrPolicyController {
	private static Logger logger = LoggerFactory.getLogger(SvrPolicyController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.SvrPolicyMapper")
	SvrPolicyMapper svrPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.PolicyMapper")
	PolicyMapper policyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/svrPolicy"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView codeListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("svrPolicyListInfo") SvrPolicyListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("admList Session ID Check Start");
			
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
				logger.info("admList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/svrPolicy");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("svrPolicyList Start");
						
						mav.setViewName("policy/svr_policy_list");
						
						int nTotalCount = svrPolicyMapper.selectSvrPolicyCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPages() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<PolicyConfigVO> svrPolicyList =  svrPolicyMapper.selectSvrPolicy(vo);
						vo.setSvrPolicyList(svrPolicyList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						mav.addObject("svrPolicyListInfo", vo);
						
						logger.info("svrPolicyList End");
					} else {
						mav.setViewName("error/405");
					}
				} else {
					if(sessionChk.equals("duplicate")) {
						//사용자 세션 삭제
				    	userMapper.delAdmSession(userVO2.getId());
				    	
				    	RetuenVO retVO = new RetuenVO();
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
	
	@RequestMapping(value={"/svrPolicy"}, method= {RequestMethod.POST})
	public String codeListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("svrPolicyListInfo") SvrPolicyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("svrPolicyList Redirect Start");
		
		if(null != params) {
			vo = (SvrPolicyListVO) params.get("svrPolicyListInfo");
		}
		
		redirectAttributes.addFlashAttribute("svrPolicyListInfo", vo);
		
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
		
		logger.info("svrPolicyList Redirect End");
		
		return "redirect:/svrPolicy?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/svrPolicyCodeKeyList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> policySourceIpListAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy) throws Exception {
		List<CodeVO> keyList = new ArrayList<CodeVO>();
		List<PolicyVO> policyList = new ArrayList<PolicyVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("svrPolicyCodeKeyList Start");
			
			CodeVO codeVO = new CodeVO();
			
			String process = "all";
			if( !svrPolicy.get("policy_no").toString().equals("0")) {
				policyList = policyMapper.selectPolicyConfigProtocol(svrPolicy);
				process = policyList.get(0).getProcess();
			}
			codeVO.setGrp_name(process);
			keyList = codeMapper.selectPolicyCodeKey(codeVO);
			
			map.put("keyList", keyList);
			
		} catch (Exception e) {
			logger.error("svrPolicyCodeKeyList Err " + e);
		}
		
		logger.info("svrPolicyCodeKeyList End");
		
		return map;
	}
	
	@RequestMapping(value={"/svrPolicyRegist"}, method=RequestMethod.POST)
	public ModelAndView codeRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) svrPolicy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Server Policy Insert Start");
			
			svrPolicyMapper.insSvrPolicy(svrPolicy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Server Policy Insert Err " + e);
		}
		
		logger.info("Server Policy Insert End");
		
		return new ModelAndView("policy/svr_policy_list");
	}
	
	@RequestMapping(value={"/svrPolicyModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<PolicyConfigVO> codeModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy) throws Exception {
		List<PolicyConfigVO> svrPolicyList = new ArrayList<PolicyConfigVO>();
		
		try {
			logger.info("svrPolicyModifyView Start");
			
			svrPolicyList = svrPolicyMapper.selectSvrPolicyModifyView(svrPolicy);
			
		} catch (Exception e) {
			logger.error("svrPolicyModifyView Err " + e);
		} 
		
		logger.info("svrPolicyModifyView End");
		
		return svrPolicyList;
	}
	
	@RequestMapping(value={"/svrPolicyModify"}, method=RequestMethod.POST)
	public ModelAndView codeModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) svrPolicy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Server Policy Modify Start");
			
			svrPolicyMapper.uptSvrPolicy(svrPolicy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Server Policy Modify Err " + e);
		}
		
		logger.info("Server Policy Modify End");
		
		return new ModelAndView("policy/svr_policy_list");
	}
	
	@RequestMapping(value={"/svrPolicyDelete"}, method=RequestMethod.POST)
	public ModelAndView codeDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) svrPolicy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Server Policy Delete Start");
			
			svrPolicyMapper.delSvrPolicy(svrPolicy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Server Policy Delete Err " + e);
		}
		
		logger.info("Server Policy Delete End");
		
		return new ModelAndView("policy/svr_policy_list");
	}
	
	@RequestMapping(value={"/svrPolicySync"}, method=RequestMethod.POST)
	public ModelAndView svrPolicySynccProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) svrPolicy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Server Policy Sync Start");
			
			String confResult = SocketUtil.syncRequest(1031, "policy_config\n", 3, "");
			JSONParser jsonParser = new JSONParser();
			JSONObject inJsonObject = (JSONObject) jsonParser.parse(confResult);
			confResult = inJsonObject.get("result").toString();
			
			if(!confResult.equals("ok")) {
				strResult = "policy config : "+confResult;
			} else {
				strResult = "success";
			}
			
			//svrPolicyMapper.syncSvrPolicy();
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Server Policy Sync Err " + e);
		}
		
		logger.info("Server Policy Sync End");
		
		return new ModelAndView("policy/svr_policy_list");
	}
}
