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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.PolicyMapper;
import com.secrab.na.mapper.na.SvrPolicyMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.PolicyConfigVO;
import com.secrab.na.vo.SvrPolicyListVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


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
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/svrPolicy"}, method= {RequestMethod.POST})
	public String policyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("svrPolicyListInfo") SvrPolicyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("svrPolicyList Redirect Start");
		
		if(null != params) {
			vo = (SvrPolicyListVO) params.get("svrPolicyListInfo");
		}
		redirectAttributes.addFlashAttribute("svrPolicyListInfo", vo);
		redirectAttributes.addFlashAttribute("tabId", "naproxy");
		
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
		
		return "redirect:/policy?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/svrPolicyCodeKeyList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> policySourceIpListAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy) throws Exception {
		List<CodeVO> keyList = new ArrayList<CodeVO>();
		List<PolicyConfigVO> detailsList = new ArrayList<PolicyConfigVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("svrPolicyCodeKeyList Start");
			
			CodeVO codeVO = new CodeVO();
			
			int policyNo = (int) svrPolicy.get("policy_no");
			String process = (String) svrPolicy.get("process");
			
			codeVO.setGrp_name(process);
			keyList = codeMapper.selectPolicyCodeKey(codeVO);
			
			PolicyConfigVO policyConfigVO = new PolicyConfigVO();
			policyConfigVO.setPolicy_no(policyNo);
			
			detailsList = svrPolicyMapper.selectSvrPolicyAll(policyConfigVO);
			
			map.put("keyList", keyList);
			map.put("detailsList", detailsList);
			
		} catch (Exception e) {
			logger.error("svrPolicyCodeKeyList Err " + e);
		}
		
		logger.info("svrPolicyCodeKeyList End");
		
		return map;
	}
	
	@RequestMapping(value={"/svrPolicyRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> codeRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) svrPolicy.get("msg");
		String strResult = "fail";
		Map<String, Object> retMap = new HashMap<>();
		
		try {
			logger.info("Server Policy Insert Start");
			svrPolicyMapper.insSvrPolicy(svrPolicy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Server Policy Insert Err " + e);
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("Server Policy Insert End");
		return retMap;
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
	public @ResponseBody Map<String, Object> codeModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) svrPolicy.get("msg");
		String strResult = "fail";
		Map<String, Object> retMap = new HashMap<>();
		
		try {
			logger.info("Server Policy Modify Start");
			svrPolicyMapper.uptSvrPolicy(svrPolicy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Server Policy Modify Err " + e);
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("Server Policy Modify End");
		
		return retMap;
	}
	
	@RequestMapping(value={"/svrPolicyDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> codeDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) svrPolicy.get("msg");
		String strResult = "fail";
		Map<String, Object> retMap = new HashMap<>();
		
		try {
			logger.info("Server Policy Delete Start");
			svrPolicyMapper.delSvrPolicy(svrPolicy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Server Policy Delete Err " + e);
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("Server Policy Delete End");
		
		return retMap;
	}
	
	@RequestMapping(value={"/svrPolicySync"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> svrPolicySynccProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) svrPolicy.get("msg");
		String strResult = "fail";
		Map<String, Object> retMap = new HashMap<>();
		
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
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
		} catch (Exception e) {
			logger.error("Server Policy Sync Err " + e);
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("Server Policy Sync End");
		return retMap;
	}
	
	@RequestMapping(value={"/svrPolicyKeyChk"}, method=RequestMethod.POST)
	public @ResponseBody int svrPolicyKeyChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy) throws Exception {
		int chkValue = 0;
		
		try {
			logger.info("svrPolicyKeyChk Start");
			
			chkValue = svrPolicyMapper.selectDuplicateKey(svrPolicy);
			
		} catch (Exception e) {
			logger.error("svrPolicyKeyChk Err " + e);
		} 
		logger.info("svrPolicyKeyChk End");
		
		return chkValue;
	}
	
	@RequestMapping(value={"/svrPolicyInsert"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> svrPolicyInsertProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> svrPolicy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		Map<String, Object> retMap = new HashMap<>();
		
		try {
			logger.info("Server Policy Insert Start");
			
			ObjectMapper mapper = new ObjectMapper();
			List<PolicyConfigVO> item = mapper.convertValue(svrPolicy.get("jsonArray"), 
															new TypeReference<List<PolicyConfigVO>>(){});
			
			Map<String, Object> map = new HashMap<>();
			map.put("list", item);
			
			int policyNo = item.get(0).getPolicy_no();
			svrPolicyMapper.delSvrPolicy2(policyNo);
			svrPolicyMapper.insertSvrPolicy(map);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", "상세 정책 등록 : 정책 번호 = "+policyNo ));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Server Policy Insert Err " + e);
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("Server Policy Insert End");
		
		return retMap;
	}
}
