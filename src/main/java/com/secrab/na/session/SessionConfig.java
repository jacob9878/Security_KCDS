package com.secrab.na.session;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.secrab.na.vo.AdmSessionVO;

@WebListener
public class SessionConfig implements HttpSessionListener{
	
	private static final Map<String, HttpSession> sessions = new ConcurrentHashMap<>();
	public static final String USER_ID_KEY = "user_id";
	public static final String USER_INFO_KEY = "user_info";
	public static final String IS_LOGIN_KEY = "isLogin";
	
	private int loginCount=0;
	private static Logger logger = LoggerFactory.getLogger(SessionConfig.class);
	
    @Override
    public void sessionCreated(HttpSessionEvent hse) {
        sessions.put(hse.getSession().getId(), hse.getSession());
        setLoginCount(getLoginCount() + 1);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent hse) {
        if(sessions.get(hse.getSession().getId()) != null){
            sessions.get(hse.getSession().getId()).invalidate();
            sessions.remove(hse.getSession().getId());	
            setLoginCount(getLoginCount() - 1);
        }
    }
    
    /**
     * 세션 업데이트
     * @param type
     * @param compareId
     * @return
     */
    public synchronized static String setSessionid(String id, HttpSession session){
    	if ( sessions.get(id) != null ) {
    		sessions.replace(id, session);
    	}
    	else {
    		sessions.put(id, session);
    	}
        return "";
    }
    
    /**
     * 세션 중복 체크
     * @param type
     * @param compareId
     * @return
     */
    public synchronized static String getSessionIdCheck(HttpSession session, String compareId){
        String duplicateId = "";
        String sessionId= session.getId();
        for( String key : sessions.keySet() ){
            HttpSession value = sessions.get(key);
            
            if ( !sessionId.equals(value.getId())) {
            	if(value != null &&  value.getAttribute(USER_ID_KEY) != null 
                	&& value.getAttribute(USER_ID_KEY).toString().equals(compareId) ){
            		duplicateId =  key.toString();
                }
            }
        }
        
        //중복 로그인
        if(duplicateId != null && duplicateId.length() > 0){
        	sessions.get(duplicateId).setAttribute(IS_LOGIN_KEY, "duplicate");
        }
        
        return duplicateId;
    }
    
    /**
     * 세션 삭제
     * @param userId
     */
    public synchronized static void removeSession(String sessionId){    	
        logger.info("remove session Id : " + sessionId);
        if(sessionId != null && sessionId.length() > 0 && sessions.get(sessionId) != null){
            sessions.get(sessionId).invalidate();
            sessions.remove(sessionId);
        }
    }
    
    /**
     * session 존재여부 체크
     * @param session
     * @return
     */
    public static boolean sessionChk(String sessionId) {
    	
    	HttpSession session = sessions.get(sessionId);
    	if ( session == null) {
    		return false;
    	}
    	if ( session.getAttribute(USER_ID_KEY) == null && session.getAttribute(USER_INFO_KEY) == null ) {
  			return false;
  		}
  		return true;
  				
  	}

  	/**
  	 * 접속중인 사용자 Count
  	 * @return
  	 */
	public int getLoginCount() {
		return loginCount;
	}

	public void setLoginCount(int loginCount) {
		this.loginCount = loginCount;
	}

    
    
}
