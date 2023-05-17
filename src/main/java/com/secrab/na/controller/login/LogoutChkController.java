package com.secrab.na.controller.login;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ReturnVO;

@Controller
public class LogoutChkController {
	
	@SuppressWarnings("unused")
	private static Logger logger = LoggerFactory.getLogger(LogoutChkController.class);
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@RequestMapping(value= {"/login/logout"}, method = RequestMethod.GET) 
	public String loginChkError() { return "error/405"; }
	
	//리턴 메시지
	ReturnVO retVO = new ReturnVO();
	@RequestMapping(value= {"/login/logout"}, method = RequestMethod.POST)
	public ModelAndView logOut( HttpServletRequest req, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		String msg = "";
		String sourceIP = CommonUtil.getIp(req);
		String key = req.getParameter("key");
		ModelAndView mav = new ModelAndView( "redirect:/login" );
		AdmUserVO admUser= (AdmUserVO) req.getSession().getAttribute(SessionConfig.USER_INFO_KEY);
		
		switch (key) { 
			case "timeout": 
				msg = MsgUtil.getCodeMsg("SE001");
				retVO.setError(msg);
				break;
			case "restart": 
				msg = MsgUtil.getCodeMsg("LO019");
				retVO.setError(msg);
				break;
			default: 
				msg = MsgUtil.getCodeMsg("LO017");
				retVO.setError("");
				break; 
		}
		
		redirectAttributes.addFlashAttribute("ret", retVO);
		
		//로그아웃 이력 기록
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(admUser.getId(), sourceIP, "Logout", msg));
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		//사용자 세션 삭제
    	userMapper.delAdmSession(admUser.getId());
		
		SessionConfig.removeSession(req.getSession().getId());
		
		if(key.equals("restart")) {
			System.out.println("============ WEB service restart ============");
			Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "systemctl restart kcds-web"});
		}
		
		return mav;
	}
}
