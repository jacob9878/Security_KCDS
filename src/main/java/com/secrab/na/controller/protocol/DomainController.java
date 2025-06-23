package com.secrab.na.controller.protocol;

import java.io.IOException;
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
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.DomainMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.DomainListVO;
import com.secrab.na.vo.DomainVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.UriVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class DomainController {
	private static Logger logger = LoggerFactory.getLogger(DomainController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.DomainMapper")
	DomainMapper domainMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();

	@RequestMapping(value={"/protocol/domain"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView domainListView (HttpServletRequest req, HttpServletResponse res,
													  @ModelAttribute("domainListInfo") DomainListVO vo, HttpSession httpSession) {
		ModelAndView mav = new ModelAndView();
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		try {
			logger.info("DomainList Start");
			String sessionId = userMapper.selAdmSessionIp(userVO.getIp()).get(0).getAdm_session_id();
			int errCode = CommonUtil.checkSecurity(req, res, userVO, sessionId, 0);
			if (  errCode > 200 ) {
				mav.setViewName(CommonUtil.errorPage(errCode));
			}else {
				if(sessionChk.equals("OK")) {
					mav.setViewName("protocol/domain_list");
					
					// domain 목록
					List<DomainVO> domainList = domainMapper.selectDomainList(vo);
					vo.setDomainCount(domainList.size());
					vo.setDomainList(domainList);
					vo.setUrlUsed(domainMapper.selectUrlUsed(vo.getVersion_idx()));
					if ( vo.getUrlUsed() > 0  && vo.getSelectDomainIdx() > 0) {
						//  URI 목록
						List<UriVO> uriList = domainMapper.selectUriList(vo);
						vo.setUriCount(uriList.size());
						vo.setUriList(uriList);
					}
					Map<String, Object> codeMap = new HashMap<>();
					codeMap.put("grp_name", "domain");
					codeMap.put("grp", "verifie_type_options");
					vo.setVerifieTypeOptions(codeMapper.selectCodeLists(codeMap));
					codeMap.put("grp", "division_options");
					codeMap.put("version_idx", Integer.toString(vo.getVersion_idx()));
					vo.setDivisionOptions(codeMapper.selectCodeNoteOption(codeMap));
					logger.info(vo.toString());
					mav.addObject("domainListInfo", vo);
				}else {
					if(sessionChk.equals("duplicate")) {
						//사용자 세션 삭제
				    	userMapper.delAdmSession(userVO.getId());
				    	ReturnVO retVO = new ReturnVO();
						SessionConfig.removeSession(req.getSession().getId());
		    			retVO.setError(MsgUtil.getCodeMsg("LO021"));
		    			req.getSession().setAttribute("ret", retVO);
		    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), userVO.getIp(), ConstUtil.ADM_LOGOUT, MsgUtil.getCodeMsg("LO021")));
						req.getSession().removeAttribute("user");
						mav.setViewName("login/duplicate");
					} else {
						mav.setViewName(sessionChk);
					}
				}
			}
		}catch(Exception e) {
			e.printStackTrace();
			logger.error("domainList select Error : " + e.getMessage());
		}
		logger.info("domainList End");
		return mav;
	}
	
	@RequestMapping(value={"/protocol/domain"}, method = {RequestMethod.POST})
	public String domainListView(HttpServletRequest req, HttpServletResponse rep, @ModelAttribute("domainListInfo") DomainListVO vo, RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("domainList Redirect Start");
		redirectAttributes.addFlashAttribute("domainListInfo", vo);
		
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
		logger.info("domainList Redirect End");
		return "redirect:/protocol/domain?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/domainRegist"}, method = {RequestMethod.POST})
	public @ResponseBody Map<String, String> domainRegist (HttpServletRequest req, @RequestBody Map<String, Object> domain, HttpSession httpSession){
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) domain.get("msg");
		String strResult = "fail";
		try {
			logger.info("Domain Insert Start");
			domainMapper.insDomain(domain);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), CommonUtil.getIp(req), ConstUtil.ADM_INS, msg));
			strResult = "success";
		}catch (Exception e) {
			msg = e.getMessage();
			logger.error("Domain Insert Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Domain Insert End");
		return retMap;
	}

	@RequestMapping(value={"/domainModify"}, method = {RequestMethod.POST})
	public @ResponseBody Map<String, String> domainModify (HttpServletRequest req, @RequestBody Map<String, Object> domain, HttpSession httpSession){
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) domain.get("msg");
		String strResult = "fail";
		try {
			logger.info("Domain Update Start");
			domainMapper.uptDomain(domain);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), CommonUtil.getIp(req), ConstUtil.ADM_UPD, msg));
			strResult = "success";
		}catch (Exception e) {
			msg = e.getMessage();
			logger.error("Domain Update Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Domain Update End");
		return retMap;
	}
	
	@RequestMapping(value= {"/domainDelete"},  method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> domainDeleteProcess (HttpServletRequest req, HttpServletResponse res, 
			@RequestBody Map<String, Object> domain, HttpSession httpSession){
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		Map<String, Object> retMap = new HashMap<>();
		String msg = (String) domain.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Domain Delete Start");
			domainMapper.delDomain(domain);
			domain.put("domain_idx", domain.get("idx"));
			domain.remove("idx");
			domainMapper.delUri(domain);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), CommonUtil.getIp(req), ConstUtil.ADM_DEL, msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Domain Delete Err " + e);
			msg = e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Domain Delete End");
		return retMap;
	}
	
	@RequestMapping(value={"/uriRegist"}, method = {RequestMethod.POST})
	public @ResponseBody Map<String, String> uriRegist (HttpServletRequest req, @RequestBody Map<String, Object> uri, HttpSession httpSession){
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) uri.get("msg");
		String strResult = "fail";
		try {
			logger.info("URI Insert Start");
			domainMapper.insUri(uri);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), CommonUtil.getIp(req), ConstUtil.ADM_INS, msg));
			strResult = "success";
		}catch (Exception e) {
			msg = e.getMessage();
			logger.error("URI Insert Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("URI Insert End");
		return retMap;
	}

	@RequestMapping(value={"/uriModify"}, method = {RequestMethod.POST})
	public @ResponseBody Map<String, String> uriModify (HttpServletRequest req, @RequestBody Map<String, Object> uri, HttpSession httpSession){
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) uri.get("msg");
		String strResult = "fail";
		try {
			logger.info("URI Update Start");
			domainMapper.uptUri(uri);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), CommonUtil.getIp(req), ConstUtil.ADM_UPD, msg));
			strResult = "success";
		}catch (Exception e) {
			msg = e.getMessage();
			logger.error("URI Update Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("URI Update End");
		return retMap;
	}
	
	@RequestMapping(value= {"/uriDelete"},  method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> uriDelete (HttpServletRequest req, @RequestBody Map<String, Object> uri, HttpSession httpSession){
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		Map<String, Object> retMap = new HashMap<>();
		String msg = (String) uri.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("URI Delete Start");
			domainMapper.delUri(uri);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), CommonUtil.getIp(req), ConstUtil.ADM_DEL, msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("URI Delete Err " + e);
			msg = e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("URI Delete End");
		return retMap;
	}
}
