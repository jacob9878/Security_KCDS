package com.secrab.na.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.secrab.na.util.ConfigUtil;


@Service
public class MailService {
	private static Logger logger = LoggerFactory.getLogger(MailService.class);
	
	@Autowired
	private JavaMailSender javaMailSender;
	
	@Async
	public void sendMail(String mailAddr) {
		logger.info("MailService Start");
		
		ArrayList<String> userList = new ArrayList<>();
		userList.add(mailAddr);
		
		int userSize = userList.size();
		
		try {
			SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
			
			simpleMailMessage.setTo((String[]) userList.toArray(new String[userSize]));
			simpleMailMessage.setFrom("sales@secrabs.com");
			
			simpleMailMessage.setSubject("[KCDS-Guard] 계정 잠금 알림");
			
			simpleMailMessage.setText("안녕하세요. 관리자님\n\n관리자님의 KCDS-Guard 계정이 지정된 로그인 실패 횟수를 초과하여 잠금 상태로 변경 되었습니다.\n\n시스템 이용 시 참고 부탁드립니다.\n");
			
			HashMap<String, String> config = ConfigUtil.getConfigData("web", "admin-email");
			String username = config.get("user");
			Properties properties = new Properties();
			
			if(!username.equals("")) {
				properties.setProperty("mail.smtp.auth", "false");
			} else {
				properties.setProperty("mail.smtp.auth", "true");
			}
			
			javaMailSender.send(simpleMailMessage);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		logger.info("MailService End");
	}
}
