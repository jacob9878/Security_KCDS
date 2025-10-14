package com.secrab.na.controller.verification;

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
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.SignificantArchiveMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.SignificantArchiveListVO;
import com.secrab.na.vo.SignificantArchiveVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class SignificantArchiveController {
	private static Logger logger = LoggerFactory.getLogger(SignificantArchiveController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.SignificantArchiveMapper")
	SignificantArchiveMapper significantArchiveMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	/**
	 * mime type setting get list
	 * @param req
	 * @param res
	 * @param vo
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/significantArchive"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView menuListView (HttpServletRequest req, HttpServletResponse res, 
													@ModelAttribute("significantArchiveListInfo") SignificantArchiveListVO vo, HttpSession httpSession){
		int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		//referer Check
		String refererURL = req.getHeader("referer");
		String urlStr[] = refererURL.split("\\?");
		
		AdmUserVO userVO2 = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String sessonIp = (userVO2.getIp());
		
		try {
			if(req.getHeader("referer") != "") {
				logger.info("mimeTypeList Session ID Check Start");
				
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
					logger.info("mimeTypeList Session ID Check End");
					
					if(sessionChk.equals("OK")) {
						AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
						
						menuVO.setUrl("/significantArchive");
						menuLevel = menuMapper.chkUserAuth(menuVO);
						
						if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
							logger.info("significantArchiveListInfo Start");
							
							mav.setViewName("verification/significant_archive_list");
							
							int nTotalCount = significantArchiveMapper.selectSignificantArchiveCnt(vo);
							int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
							
							if ( nTotalPages < vo.getPage() ) {
								vo.setPage(1);
							}
							
							// 현재 페이지 시작점
							vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
							
							List<SignificantArchiveVO> list = significantArchiveMapper.selectSignificantArchive(vo);
							vo.setSignificantArchiveList(list);
							vo.setCount(nTotalCount);
							vo.setPages(nTotalPages);
							logger.debug("SignificantArchivList in GET : "+list);
							mav.addObject("significantArchiveListInfo", vo);
							logger.info("SignificantArchivList End");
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
		}catch( Exception e ) {
			logger.error(e.getMessage());
			mav.setViewName("error/405");
		}
		
		return mav;
	}
	
	@RequestMapping(value={"/significantArchive"}, method= {RequestMethod.POST})
	public String menuListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("significantArchiveListInfo") SignificantArchiveListVO vo, 
								RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("mimeTypeList Redirect Start");
		redirectAttributes.addFlashAttribute("significantArchiveListInfo", vo);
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
		logger.info("mimeTypeList Redirect End");
		return "redirect:/significantArchive?"+encdeSessionID;
	}
	
	/**
	 * mime_type_list insert
	 * @param req
	 * @param res
	 * @param mimeType
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/significantArchiveRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> significantArchiveRegist (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> significant, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = significant.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("significant Insert Start");
			significantArchiveMapper.insSignificantArchive(significant);
			strResult = "success";
		} catch (Exception e) {
			logger.error("significant Insert Err " + e);
			strResult = "error";
			msg =e.getMessage();
		}
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
		}catch (Exception e) {
			logger.error("insAdmActionLog err :"+e.getMessage());
			strResult = "error";
			msg = "insAdmActionLog err :"+e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("mimeType Insert End");
		return retMap;
	}
	
	/**
	 * mime_type_list update
	 * @param req
	 * @param res
	 * @param mimeType
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/significantArchiveModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> significantArchiveModify (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> significant, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = significant.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("significant Update Start");
			significantArchiveMapper.updSignificantArchive(significant);
			strResult = "success";
		} catch (Exception e) {
			logger.error("significant Update Err " + e);
			strResult = "error";
			msg = e.getMessage();
		}
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
		}catch (Exception e) {
			logger.error("insAdmActionLog err :"+e.getMessage());
			strResult = "error";
			msg = "insAdmActionLog err :"+e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("significant Update End");
		return retMap;
	}
	/**
	 * mime_type_list delete
	 * @param req
	 * @param res
	 * @param mimeType
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/significantArchiveDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> significantArchiveDelete (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> significant, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = significant.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("significant Delete Start");
			significantArchiveMapper.delSignificantArchive(significant);
			strResult = "success";
		} catch (Exception e) {
			logger.error("significant Delete Err " + e);
			strResult = "error";
			msg = e.getMessage();
		}
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
		}catch (Exception e) {
			logger.error("insAdmActionLog err :"+e.getMessage());
			strResult = "error";
			msg = "insAdmActionLog err :"+e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("significant Delete End");
		return retMap;
	}
}
