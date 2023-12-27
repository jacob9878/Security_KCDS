package com.secrab.na.controller.system;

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
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.mapper.na.MessageMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuListVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.MessagesVO;
import com.secrab.na.vo.MsgListVO;


@Controller
public class MenuController {
	private static Logger logger = LoggerFactory.getLogger(MenuController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MessageMapper")
	MessageMapper msgMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/menu"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView menuListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("menuListInfo") MenuListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("menuList Session ID Check Start");
			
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
				logger.info("menuList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/menu");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("menuList Start");
						
						mav.setViewName("system/menu_list");
						
						int nTotalCount = menuMapper.selectMenuCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<MenuVO> menuList = menuMapper.selectMenu(vo);
						vo.setMenuList(menuList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						logger.info("menuList in GET : "+menuList);
						
						mav.addObject("menuInfo", vo);
						
						logger.info("menuList End");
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
	
	@RequestMapping(value={"/menu"}, method= {RequestMethod.POST})
	public String menuListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("menuListInfo") MenuListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("menuList Redirect Start");
		
		if(null != params) {	
			vo = (MenuListVO) params.get("menuListInfo");	
		}
		
		redirectAttributes.addFlashAttribute("menuListInfo", vo);
		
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
		
		logger.info("menuList Redirect End");
		
		return "redirect:/menu?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/menuRegist"}, method=RequestMethod.POST)
	public ModelAndView menuRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> menu) throws Exception {
		String strResult = "fail";
		
		try {
			logger.info("Menu Insert Start");
			
			menuMapper.insMenu(menu);
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Menu Insert Err " + e);
		}
		
		logger.info("Menu Insert End");
		
		return new ModelAndView("system/menu_list");
	}
	
	@RequestMapping(value={"/menuModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<MenuVO> menuModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> menu) throws Exception {
		List<MenuVO> menuList = new ArrayList<MenuVO>();
		
		try {
			logger.info("menuModifyView Start");
			
			menuList = menuMapper.selectMenuModifyView(menu);
			
		} catch (Exception e) {
			logger.error("menuModifyView Err " + e);
		} 
		
		logger.info("menuModifyView End");
		
		return menuList;
	}
	
	@RequestMapping(value={"/menuModify"}, method=RequestMethod.POST)
	public ModelAndView menuModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> menu) throws Exception {
		String strResult = "fail";
		
		try {
			logger.info("Menu Modify Start");
			
			menuMapper.uptMenu(menu);
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Menu Modify Err " + e);
		}
		
		logger.info("Menu Modify End");
		
		return new ModelAndView("system/menu_list");
	}
	
	@RequestMapping(value={"/menuDelete"}, method=RequestMethod.POST)
	public ModelAndView menuDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> menu) throws Exception {
		String strResult = "fail";
		
		try {
			logger.info("Menu Delete Start");
			
			menuMapper.delMenu(menu);
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Menu Delete Err " + e);
		}
		
		logger.info("Menu Delete End");
		
		return new ModelAndView("system/menu_list");
	}
	
	@RequestMapping(value={"/menuTopList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> menuTopListAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> menu) throws Exception {
		List<MenuVO> menuTopList = new ArrayList<MenuVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("menuTopList Start");
			
			MenuListVO vo = new MenuListVO();
			vo.setSelectMenuDiv(Integer.parseInt(menu.get("menu_div").toString()) );
			vo.setSelectMenuName((String)menu.get("menu_name"));		
			
			logger.info("menu : "+menu);
			
			menuTopList = menuMapper.selectMenu(vo); //String menu_top_name = (menu.get("menu_top_name") == null) ? "" : menu.get("menu_top_name").toString();
			logger.info("(menuMapper) vo : "+vo);
			logger.info("(menuMapper) menuTopList : "+menuTopList);
			
			map.put("menuTopList", menuTopList);
			logger.info("(put) menuTopList : "+menuTopList);
			
		} catch (Exception e) {
			logger.error("menuTopList Err " + e);
		}
		
		logger.info("menuTopList End");
		
		return map;
	}
	
	@RequestMapping(value={"/messageCodeList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> messageCodeListAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> menu) throws Exception {
		List<MessagesVO> messageCodeList = new ArrayList<MessagesVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("messageCodeList Start");
			
			MsgListVO msgListVO = new MsgListVO();
			
			msgListVO.setSelectMsgCode("2"); 		// 상위메뉴 : 1, 메뉴 : 2 
			
			messageCodeList = msgMapper.selectMessageCodeList(msgListVO);
			map.put("messageCodeList", messageCodeList); 	 
			
		} catch (Exception e) {
			logger.error("messageCodeList Err " + e);
		}
		
		logger.info("messageCodeList End");
		
		return map;
	}
	
}
