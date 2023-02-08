package com.secrab.na;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer{
	
	//private static Logger logger = LoggerFactory.getLogger(WebConfig.class);
	
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new CheckUrlInterceptor()).addPathPatterns("/**")
		.excludePathPatterns("/css/**", "/fonts/**", "/js/**", "/WEB-INF/**","**/login/**", "**/loginChk/**", "/img/**","/error/**");
	}
	

}
