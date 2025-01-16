package com.secrab.na.controller.policy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.FilterSrcMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.FilterSrcVO;
import com.secrab.na.vo.NaIpMacListVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class NaIpMacController {
	private static Logger logger = LoggerFactory.getLogger(NaIpMacController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.FilterSrcMapper")
	FilterSrcMapper filterSrcMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/naIpMac"}, method= {RequestMethod.POST})
	public String policyListView (HttpServletRequest req, HttpServletResponse res, 
								  @ModelAttribute("NaIpMacListInfo") NaIpMacListVO vo,
								  Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("naIpMacList Redirect Start");
		
		if(null != params) {
			vo = (NaIpMacListVO) params.get("NaIpMacListInfo");
		}
		redirectAttributes.addFlashAttribute("NaIpMacListInfo", vo);
		redirectAttributes.addFlashAttribute("tabId", "naIpMac");
		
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
		
		logger.info("naIpMacList Redirect End");
		
		return "redirect:/policy?"+encdeSessionID;
	}
	/**
	 * NA 정책 IP/MAC 등록
	 * @param req
	 * @param res
	 * @param naIpMac
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/naIpMacRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> naIpMacRegistProcess (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> naIpMac, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) naIpMac.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("naIpMac Insert Start");
			filterSrcMapper.insFilterSrc(naIpMac);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("naIpMac Insert Err " + e);
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("naIpMac Insert End");
		
		return retMap;
	}
	
	/**
	 * NA 정책 IP/MAC 수정
	 * @param req
	 * @param res
	 * @param naIpMac
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/naIpMacModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> naIpMacModifyProcess (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> naIpMac, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) naIpMac.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("naIpMac Modify Start");
			filterSrcMapper.updFilterSrc(naIpMac);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("naIpMac Modify Err " + e);
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("naIpMac Modify End");
		
		return retMap;
	}
	
	/**
	 * NA 정책 IP/MAC 삭제
	 * @param req
	 * @param res
	 * @param naIpMac
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/naIpMacDel"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> naIpMacDelProcess (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> naIpMac, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) naIpMac.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("naIpMac Delete Start");
			filterSrcMapper.delFilterSrc((int)naIpMac.get("idx"));
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("naIpMac Delete Err " + e);
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("naIpMac Delete End");
		
		return retMap;
	}
	
	/**
	 * 정책관리 > IP/MAC관리 수정 팝업 조회 
	 * @param req
	 * @param res
	 * @param svrPolicy
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/naIpMacModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<FilterSrcVO> codeModifyView (HttpServletRequest req, HttpServletResponse res, 
														   @RequestBody Map<String, Object> naIpMac) throws Exception {
		List<FilterSrcVO> naIpMacList = new ArrayList<FilterSrcVO>();
		
		try {
			logger.info("naIpMacModifyView Start");
			naIpMacList = filterSrcMapper.selectFilterSrcModifyView(naIpMac);
			
		} catch (Exception e) {
			logger.error("naIpMacModifyView Err " + e);
		} 
		logger.info("naIpMacModifyView End");
		return naIpMacList;
	}
	/**
	 * 동일 IP, MAC 등록여부 확인
	 * @param req
	 * @param res
	 * @param naIpMac
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/naIpMacDuplicateChk"}, method=RequestMethod.POST)
	public @ResponseBody int svrPolicyKeyChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> naIpMac) throws Exception {
		int chkValue = 0;
		
		try {
			logger.info("naIpMacDuplicateChk Start");
			
			chkValue = filterSrcMapper.selectFilterSrcDuplicateCnt(naIpMac);
			
		} catch (Exception e) {
			logger.error("naIpMacDuplicateChk Err " + e);
		} 
		logger.info("naIpMacDuplicateChk End");
		
		return chkValue;
	}
}
