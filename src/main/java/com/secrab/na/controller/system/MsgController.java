package com.secrab.na.controller.system;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.json.simple.JSONObject;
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
import com.secrab.na.mapper.na.MessageMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.MessagesVO;
import com.secrab.na.vo.MsgListVO;
import com.secrab.na.vo.ReturnVO;


@Controller
public class MsgController {
	private static Logger logger = LoggerFactory.getLogger(MsgController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MessageMapper")
	MessageMapper msgMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/msg"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView msgListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("msgListInfo") MsgListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("msgList Session ID Check Start");
			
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
				logger.info("msgList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/adm");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("msgList Start");
						
						mav.setViewName("system/msg_list");
						
						int nTotalCount = msgMapper.selectMsgCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<MessagesVO> msgList = msgMapper.selectMsg(vo);
						vo.setMsgList(msgList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						mav.addObject("msgListInfo", vo);
						
						logger.info("msgList End");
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
	
	@RequestMapping(value={"/msg"}, method= {RequestMethod.POST})
	public String msgListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("msgListInfo") MsgListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("msgList Redirect Start");
		
		if(null != params) {
			vo = (MsgListVO) params.get("msgListInfo");
		}
		
		redirectAttributes.addFlashAttribute("msgListInfo", vo);
		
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
		
		logger.info("msgList Redirect End");
		
		return "redirect:/msg?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/msgCodeChk"}, method=RequestMethod.POST)
	public @ResponseBody int msgCodeChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> msg) throws Exception {
		int chkValue = 0;
		
		try {
			logger.info("msgCodeChk Start");
			
			chkValue = msgMapper.chkMsgCode(msg);
			
		} catch (Exception e) {
			logger.error("msgCodeChk Err " + e);
		} 
		
		logger.info("msgCodeChk End");
		
		return chkValue;
	}
	
	@RequestMapping(value={"/msgRegist"}, method=RequestMethod.POST)
	public ModelAndView msgRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> msg) throws Exception {
		String strResult = "fail";
		
		try {
			logger.info("Messages Insert Start");
			
			msgMapper.insMsg(msg);
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Messages Insert Err " + e);
		}
		
		logger.info("Messages Insert End");
		
		return new ModelAndView("system/msg_list");
	}
	
	@RequestMapping(value={"/msgModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<MessagesVO> msgModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> msg) throws Exception {
		List<MessagesVO> msgList = new ArrayList<MessagesVO>();
		
		try {
			logger.info("msgModifyView Start");
			
			msgList = msgMapper.selectMsgModifyView(msg);
			
		} catch (Exception e) {
			logger.error("msgModifyView Err " + e);
		} 
		
		logger.info("msgModifyView End");
		
		return msgList;
	}
	
	@RequestMapping(value={"/msgModify"}, method=RequestMethod.POST)
	public ModelAndView msgModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> msg) throws Exception {
		String strResult = "fail";
		
		try {
			logger.info("Messages Modify Start");
			
			msgMapper.uptMsg(msg);
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Messages Modify Err " + e);
		}
		
		logger.info("Messages Modify End");
		
		return new ModelAndView("system/msg_list");
	}
	
	@RequestMapping(value={"/msgDelete"}, method=RequestMethod.POST)
	public ModelAndView msgDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> msg) throws Exception {
		String strResult = "fail";
		
		try {
			logger.info("Messages Delete Start");
			
			msgMapper.delMsg(msg);
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Messages Delete Err " + e);
		}
		
		logger.info("Messages Delete End");
		
		return new ModelAndView("system/msg_list");
	}
}
