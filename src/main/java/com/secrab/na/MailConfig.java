package com.secrab.na;

import java.util.HashMap;
import java.util.Properties;

import jakarta.annotation.Resource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import com.secrab.na.mapper.na.AdmPolicyMapper;
import com.secrab.na.util.ConfigUtil;


@Configuration
public class MailConfig {
	@Resource(name="com.secrab.na.mapper.na.AdmPolicyMapper")
	AdmPolicyMapper admPolicyMapper;
	
	@Bean
	public JavaMailSender getMailSender() throws Exception {
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		String useyn = admPolicyMapper.selectAdmPolicyValue("mail_user_useyn");
		String username = "";
		String password = "";
		
		if(useyn.equals("Y")) { //메일 계정 인증 사용 시
			HashMap<String, String> config = ConfigUtil.getConfigData("web", "admin-email");
			username = config.get("user");
			password = config.get("password");
		}
		
		mailSender.setUsername(username);
		mailSender.setPassword(password);
		mailSender.setJavaMailProperties(getMailProperties());
		
		return mailSender;
	}
	
	private Properties getMailProperties() throws Exception{
        String host = (admPolicyMapper.selectAdmPolicyValue("mail_server") != null) ? admPolicyMapper.selectAdmPolicyValue("mail_server") : "smtp.gmail.com";
        String port = (admPolicyMapper.selectAdmPolicyValue("mail_port") != null) ? admPolicyMapper.selectAdmPolicyValue("mail_port") : "587";
        String tls = (admPolicyMapper.selectAdmPolicyValue("mail_tls_useyn") != null) ? admPolicyMapper.selectAdmPolicyValue("mail_tls_useyn") : "Y";
		String tlsYn = (tls.equals("Y")) ? "true" : "false";
		
		Properties properties = new Properties();
		properties.setProperty("mail.transport.protocol", "smtp");
		properties.setProperty("mail.smtp.starttls.enable", tlsYn);
		properties.setProperty("mail.smtp.ssl.trust", host);
		properties.setProperty("mail.smtp.host", host);
		properties.setProperty("mail.smtp.port", port);
		properties.setProperty("mail.smtp.socketFactory.port", port);
		properties.setProperty("mail.smtp.socketFactory.class", "jakarta.net.ssl.SSLSocketFactory");
		
		return properties;
	}
}
