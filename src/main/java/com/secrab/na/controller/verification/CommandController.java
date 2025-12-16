package com.secrab.na.controller.verification;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CommandMapper;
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
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CommandListVO;
import com.secrab.na.vo.CommandVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class CommandController {
	private static Logger logger = LoggerFactory.getLogger(CommandController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CommandMapper")
	CommandMapper commandMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	/**
	 * command setting get list
	 * @param req
	 * @param res
	 * @param vo
	 * @param httpSession
	 * @return
	 */
	@GetMapping({"/command"})
	public @ResponseBody ModelAndView menuListView (HttpServletRequest req, HttpServletResponse res, 
													@ModelAttribute("commandListInfo") CommandListVO vo, HttpSession httpSession){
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
				logger.info("commandList Session ID Check Start");
				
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
					logger.info("commandList Session ID Check End");
					
					if(sessionChk.equals("OK")) {
						AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
						
						menuVO.setUrl("/command");
						menuLevel = menuMapper.chkUserAuth(menuVO);
						
						if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
							logger.info("commandListInfo Start");
							
							mav.setViewName("verification/command_list");
							
							int nTotalCount = commandMapper.selectCommandCnt(vo);
							int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
							
							if ( nTotalPages < vo.getPage() ) {
								vo.setPage(1);
							}
							
							// 현재 페이지 시작점
							vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
							
							List<CommandVO> commandList = commandMapper.selectCommand(vo);
							vo.setCommandList(commandList);
							vo.setCommandCount(nTotalCount);
							vo.setPages(nTotalPages);
							
							logger.info("commandList End");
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
	
	@RequestMapping(value={"/command"}, method= {RequestMethod.POST})
	public String menuListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("commandListInfo") CommandListVO vo, 
								RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("CommandList Redirect Start");
		redirectAttributes.addFlashAttribute("commandListInfo", vo);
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
		logger.info("CommandList Redirect End");
		return "redirect:/command?"+encdeSessionID;
	}
	
	/**
	 * command_list insert
	 * @param req
	 * @param res
	 * @param command
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/commandRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> mimeTypeRegist (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> command, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = command.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("command Insert Start");
			commandMapper.insCommand(command);
			strResult = "success";
		} catch (Exception e) {
			logger.error("command Insert Err " + e);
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
		logger.info("command Insert End");
		return retMap;
	}
	
	/**
	 * command_list update
	 * @param req
	 * @param res
	 * @param command
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/commandModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> mimeTypeModify (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> command, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = command.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("command Update Start");
			commandMapper.updCommand(command);
			strResult = "success";
		} catch (Exception e) {
			logger.error("command Update Err " + e);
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
		logger.info("command Update End");
		return retMap;
	}
	/**
	 * command_list delete
	 * @param req
	 * @param res
	 * @param command
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/commandDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> mimeTypeDelete (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> command, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = command.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("command Delete Start");
			commandMapper.delCommand(command);
			commandMapper.delFilterCommand(command);
			strResult = "success";
		} catch (Exception e) {
			logger.error("command Delete Err " + e);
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
		logger.info("command Delete End");
		return retMap;
	}
}
