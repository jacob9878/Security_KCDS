package com.secrab.na.session;

import java.util.List;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.RetuenVO;

@Component
public class UserSessionChk {
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	private static Logger logger = LoggerFactory.getLogger(UserSessionChk.class);

	public String getUserSessionInfo(HttpServletRequest request, HttpServletResponse response, HttpSession reqSession){
		//login session 체크
		AdmUserVO userVO = (AdmUserVO) reqSession.getAttribute(SessionConfig.USER_INFO_KEY);
		RetuenVO retVO = new RetuenVO();
		String result = "OK";
		
		try {
			List<AdmSessionVO> sessionVO = userMapper.selAdmSession(userVO.getId());
			
			if(sessionVO == null || sessionVO.isEmpty()) {
				//로그아웃 이력 기록
    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), userVO.getIp(), "Logout", MsgUtil.getCodeMsg("LO005", 0, userVO.getIp())));
				
				SessionConfig.removeSession(request.getSession().getId());
    			retVO.setError(MsgUtil.getCodeMsg("LO005", 0, userVO.getIp()));
    			
        		request.getSession().setAttribute("ret", retVO);
        		result = "/login";
			} else {
				String userIp = sessionVO.get(0).getAdm_ip();
				String userSession = sessionVO.get(0).getAdm_session_id();
				String userBrowser = sessionVO.get(0).getAdm_browser();
				
				if(userIp.equals(userVO.getIp()) == false) {
	    			//로그아웃 이력 기록
	    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), userVO.getIp(), "Logout", MsgUtil.getCodeMsg("LO005", 0, userVO.getIp())));
					
					SessionConfig.removeSession(request.getSession().getId());
	    			retVO.setError(MsgUtil.getCodeMsg("LO005", 0, userIp));
	    			
	        		request.getSession().setAttribute("ret", retVO);
	        		result = "/login";
				} else {
					logger.info(">> getUserSessionInfo IP Pass");
				}
				
				if(userSession.equals(reqSession.getId()) == false) {
					//로그아웃 이력 기록
	    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), userVO.getIp(), "Logout", MsgUtil.getCodeMsg("LO005", 0, userVO.getIp())));
					
					SessionConfig.removeSession(request.getSession().getId());
	    			retVO.setError(MsgUtil.getCodeMsg("LO005", 0, userIp));
	    			
	        		request.getSession().setAttribute("ret", retVO);
	        		result = "/login";
				} else {
					logger.info(">> getUserSessionInfo Session Pass");
				}
				
				if(userBrowser.equals("duplicate")) {
	        		result = "duplicate";
				} else {
					logger.info(">> Lv1 User Duplicate Login Pass");
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return result;
	}
}
