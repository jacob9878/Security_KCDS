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
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.ResContentMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.ResContentVO;
import com.secrab.na.vo.ReturnVO;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class ResContentController {
	private static Logger logger = LoggerFactory.getLogger(ResContentController.class);

	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ResContentMapper")
	ResContentMapper resContentMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	
	@RequestMapping(value={"/protocol/res_content"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView resContentView (HttpServletRequest req, HttpServletResponse res,
													  @ModelAttribute("resContentVO") ResContentVO vo, HttpSession httpSession) {
		ModelAndView mav = new ModelAndView();
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		try {
			logger.info("res_content Start");
			String sessionId = userMapper.selAdmSessionIp(userVO.getIp()).get(0).getAdm_session_id();
			int errCode = CommonUtil.checkSecurity(req, res, userVO, sessionId, 0);
			if (  errCode > 200 ) {
				mav.setViewName(CommonUtil.errorPage(errCode));
			}else {
				if(sessionChk.equals("OK")) {
					mav.setViewName("protocol/res_content_list");
					
					// res_content
					String resContentInfo = resContentMapper.selectResContentInfo();
					mav.addObject("resContentVO", resContentInfo);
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
			logger.error("res_content select Error : " + e.getMessage());
		}
		logger.info("res_content End");
		return mav;
		
	}
	
	@RequestMapping(value={"/protocol/res_content"}, method= {RequestMethod.POST})
	public String resContentView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("resContentVO") ResContentVO vo, RedirectAttributes redirectAttributes, HttpSession httpSession) {
		logger.info("res_contentInfo Redirect Start");
		redirectAttributes.addFlashAttribute("resContentVO", vo);
		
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
		logger.info("res_contentInfo Redirect End");
		return "redirect:/protocol/res_content?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/resContentModify"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, String> resContentModify (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> resContent, RedirectAttributes redirectAttributes, HttpSession httpSession) {
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) resContent.get("msg");
		String strResult = "fail";
		try {
			logger.info("res_contentInfo Update Start");
			resContentMapper.uptResContent(resContent);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), CommonUtil.getIp(req), ConstUtil.ADM_UPD, msg));
			strResult = "success";
		}catch (Exception e) {
			msg = e.getMessage();
			logger.error("res_contentInfo Update Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("res_contentInfo Update End");
		return retMap;
	}
}
