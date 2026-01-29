package com.secrab.na;

import java.io.IOException;
import java.util.Arrays;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ReturnVO;

import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@Component
public class CheckUrlInterceptor implements HandlerInterceptor {
	private static final String[] allowedUrls = new String[] {"/","/login", "/loginChk", "/static", "/main", "/firstLogin", "/firstLoginUpd", "/pswdChange", "/pswdChangeUpd"
															 ,"/login/logout", "/duplicate"
															 };
	private static final String[] loginUrls = new String[] {"/","/login", "/loginChk", "/firstLogin", "/firstLoginUpd", "/pswdChange", "/pswdChangeUpd", "/duplicate"};
	private static Logger logger = LoggerFactory.getLogger(CheckUrlInterceptor.class);
	private final IpAddressMatcherManager ipAddressMatcherManager;
	
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler){
    	//접근 IP
    	String clientIpAddress = CommonUtil.getIp(request);
    	String requestURI = request.getRequestURI();
    	
//    	if(requestURI.startsWith("/health_check")) {
//    		response.sendRedirect("/health_check");
//    		return true;
//    	}
    	
    	try {
    	if(!ipAddressMatcherManager.isAccessible(clientIpAddress)) { //웹페이지 접근 IP 제어.
    		requestURI = request.getRequestURI();
    		logger.warn("Forbidden access. request uri={}, client ip={}", requestURI, clientIpAddress);
    		response.sendRedirect("/error/error_access");
    		return false;
    	}
    	
    	String urlPath = request.getServletPath();
    	ReturnVO retVO = new ReturnVO();
		String ip = CommonUtil.getIp(request);
    	
        for (String urls : allowedUrls) {
            if(urls.startsWith(urlPath) || urls.equalsIgnoreCase("/")) {
            	//login 관련 예외처리
            	if ( Arrays.asList(loginUrls).contains(urlPath) ) {
            		if ( SessionConfig.sessionChk(request.getSession().getId()) ) {
            			request.getSession().setAttribute("ret", null);
                	}
            		logger.debug("url path : {}, pass success1", urlPath);
            		request.getSession().setAttribute("scriptMsgs", new ObjectMapper().writeValueAsString(MsgUtil.getMsgMap()));
                	request.getSession().setAttribute("msgs", MsgUtil.getMsgMap());
            		return true;
            	}
            	else{
            		HttpSession reqSession = request.getSession();
            		String isLogin = (String) reqSession.getAttribute(SessionConfig.IS_LOGIN_KEY);
            		
            		if ( isLogin == null) { //로그인 한적이 없는 경우 오류 페이지 전송
            			retVO.setError(MsgUtil.getCodeMsg("LO020", 0, ip));
            			request.getSession().setAttribute("ret", retVO);
            			
            			if(urlPath.equals("/errlogout")) {
            				response.sendRedirect("/login");
            			} else {
            				response.sendRedirect("/error/error4");
            			}
            			
            	        return false;
            		}
            		else if (isLogin.equals("duplicate")) {//세션 확인 후 중복로그인 처리
            			AdmUserVO admUserVO = (AdmUserVO) reqSession.getAttribute(SessionConfig.USER_INFO_KEY);
            			
            			SessionConfig.removeSession(request.getSession().getId());
            			retVO.setError(MsgUtil.getCodeMsg("LO005", 0, ip));
                		request.getSession().setAttribute("ret", retVO);
                		request.getSession().setAttribute("user", admUserVO);
                		//response.sendRedirect("/login");
                		response.sendRedirect("/duplicate");
                		
                        return false;
            		}
            		
            		//referer 체크
            		String referer = (String) request.getHeader("REFERER");
            		if(referer == null) {
            			retVO.setError(MsgUtil.getCodeMsg("LO020", 0, ip));
            			request.getSession().setAttribute("ret", retVO);
            			
            			response.sendRedirect("/error/error4");
            	        return false;
            		}
            	}
            	
            	HttpSession session = request.getSession();
            	AdmUserVO vo = (AdmUserVO) session.getAttribute(SessionConfig.USER_INFO_KEY);
            	
            	//메시지 넘겨주기
            	request.getSession().setAttribute("userlevel", vo.getLevel());
            	request.getSession().setAttribute("menuList", vo.getUserMenuList());
            	request.getSession().setAttribute("scriptMsgs", new ObjectMapper().writeValueAsString(MsgUtil.getMsgMap()));
            	request.getSession().setAttribute("msgs", MsgUtil.getMsgMap());
            	
            	if(!urlPath.equals("/getSessionCount")) { //dashboard interval 시 log 남기지 않도록.
            		if(!urlPath.equals("/getServerState")) {
            			logger.info("url path : {}, pass success2", urlPath);
            		}
            	}
            	return true;
            }
        }
        
        retVO.setError(MsgUtil.getCodeMsg("LO020", 0, ip));
		request.getSession().setAttribute("ret", retVO);
        response.sendRedirect("/error/error4");
        return false;
    	}
    	catch (Exception e) {
			e.printStackTrace();
	        try {
				response.sendRedirect("/error/error4");
			} catch (IOException e1) {
				e1.printStackTrace();
			}
	        return false;
			
		}
    }
    
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
    	logger.debug("request >> "+request+", response >> "+response+", handler >> "+handler+", modelAndView >> "+(modelAndView == null ? "" : modelAndView.getViewName()));
    }
}
 
