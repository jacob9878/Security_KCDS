package com.secrab.na.controller.protocol;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.FilterUserMapper;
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
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.FilterUserListVO;
import com.secrab.na.vo.FilterUserVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class FilterUserController {
	private static Logger logger = LoggerFactory.getLogger(FilterUserController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;

	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.FilterUserMapper")
	FilterUserMapper filterUserMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/protocol/user"}, method = {RequestMethod.GET})
	public @ResponseBody ModelAndView resCodeListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("filterUserListInfo")FilterUserListVO vo, HttpSession httpSession){
		ModelAndView mav = new ModelAndView();
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		try {
			logger.info("filterUserList Start");
			String sessionId = userMapper.selAdmSessionIp(userVO.getIp()).get(0).getAdm_session_id();
			int errCode = CommonUtil.checkSecurity(req, res, userVO, sessionId, 0);
			if (  errCode > 200 ) {
				mav.setViewName(CommonUtil.errorPage(errCode));
			}else {
				if(sessionChk.equals("OK")) {
					logger.info("filterUserList Session Id Check End");
					if(sessionChk.equals("OK")) {
						logger.info("filterUserList Start");
						mav.setViewName("protocol/filter_user_list");
						List<FilterUserVO> filterUserList = filterUserMapper.selectFilterUserList(vo);
						vo.setFilterUserList(filterUserList);
						vo.setCount(filterUserList.size());
						mav.addObject("today", new java.util.Date());
						mav.addObject("filterUserListInfo", vo);
						logger.info("filterUserList END !!");
					}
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
			logger.error("filterUserListInfo select Error : " + e.getMessage());
		}
		return mav;
	}
	
	@RequestMapping(value={"/protocol/user"}, method= {RequestMethod.POST})
	public String resCodeListView(HttpServletRequest req, HttpServletResponse res, @ModelAttribute("filterUserListInfo") FilterUserListVO vo, RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("filterUserList Redirect Start");
		redirectAttributes.addFlashAttribute("filterUserListInfo", vo);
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
		logger.info("filterUserList Redirect End");
		return "redirect:/protocol/user?"+encdeSessionID;
	}
	
	@RequestMapping(value= {"/filterUserModifyView"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> filterUserModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> idx) throws Exception {
		List<FilterUserVO> filterUserInfo = new ArrayList<FilterUserVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("filterUserModifyView Start");
			
			filterUserInfo = filterUserMapper.selectFilterUserModifyView(idx);
			
			map.put("userData", filterUserInfo);
			
		}catch (Exception e) {
			logger.error("filterUserModifyView Err " + e);
		} 
		
		logger.info("filterUserModifyView End");
		
		return map;
	}
	
	@RequestMapping(value= {"/filterUserIns"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, String> resCodeModify (HttpServletRequest req, @RequestBody Map<String, Object> filteruser, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) filteruser.get("msg");
		String strResult = "fail";
		try {
			logger.info("filterUser Update Start");
			
			  // 1) 문자열 꺼내기
		    String startStr = (String) filteruser.get("start_date");
		    String endStr   = (String) filteruser.get("end_date");

		    // 2) 파싱 (프론트에서 YYYY-MM-DD만 보내도록 하세요)
		    DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE; // "yyyy-MM-dd"

		    // 빈문자 → null, 값 있으면 LocalDate -> java.sql.Date 로 변환
		    if (startStr != null && !startStr.isBlank()) {
		        LocalDate ld = LocalDate.parse(startStr, F);
		        filteruser.put("start_date", java.sql.Date.valueOf(ld));
		    } else {
		        filteruser.put("start_date", null);
		    }

		    if (endStr != null && !endStr.isBlank()) {
		        LocalDate ld = LocalDate.parse(endStr, F);
		        filteruser.put("end_date", java.sql.Date.valueOf(ld));
		    } else {
		        filteruser.put("end_date", null);
		    }
			
			filterUserMapper.insUptFilterUser(filteruser);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, ConstUtil.ADM_UPD, msg));
			strResult = "success";
		}catch (Exception e) {
			e.printStackTrace();
			msg = e.getMessage();
			logger.error("filterUser Update Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("filterUser Update End");
		return retMap;
	}
	
	
	@RequestMapping(value= {"/filterUserModify"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, String> filterUserModify (HttpServletRequest req, @RequestBody Map<String, Object> filteruser, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) filteruser.get("msg");
		String strResult = "fail";
		try {
			logger.info("filterUser Modify Start");
			
			 // 1) 문자열 꺼내기
		    String startStr = (String) filteruser.get("start_date");
		    String endStr   = (String) filteruser.get("end_date");

		    // 2) 파싱 (프론트에서 YYYY-MM-DD만 보내도록 하세요)
		    DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE; // "yyyy-MM-dd"

		    // 빈문자 → null, 값 있으면 LocalDate -> java.sql.Date 로 변환
		    if (startStr != null && !startStr.isBlank()) {
		        LocalDate ld = LocalDate.parse(startStr, F);
		        filteruser.put("start_date", java.sql.Date.valueOf(ld));
		    } else {
		        filteruser.put("start_date", null);
		    }

		    if (endStr != null && !endStr.isBlank()) {
		        LocalDate ld = LocalDate.parse(endStr, F);
		        filteruser.put("end_date", java.sql.Date.valueOf(ld));
		    } else {
		        filteruser.put("end_date", null);
		    }
			
			filterUserMapper.uptFilterUser(filteruser);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, ConstUtil.ADM_UPD, msg));
			strResult = "success";
		}catch (Exception e) {
			e.printStackTrace();
			msg = e.getMessage();
			logger.error("filterUser Modify Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("filterUser Modify End");
		return retMap;
	}
	
	// filterUser 삭제
	@RequestMapping(value={"/filterUserDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> filterUserDeleteProcess (HttpServletRequest req, HttpServletResponse res, 
																	@RequestBody Map<String, Object> filterUser, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		Map<String, Object> retMap = new HashMap<>();
		String msg = (String) filterUser.get("msg");
		String strResult = "fail";
			
		try {
			logger.info("filterUser Delete Start");
			filterUserMapper.delFilterUser(filterUser);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, ConstUtil.ADM_DEL, msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("filterUser Delete Err " + e);
			msg = e.getMessage();
		}

		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("filterUser Delete End");
		return retMap;	
	}	
}
