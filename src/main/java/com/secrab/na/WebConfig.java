package com.secrab.na;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer{
	
	//private static Logger logger = LoggerFactory.getLogger(WebConfig.class);
	private final CheckUrlInterceptor ipaddressAccessControlInterceptor;
	
	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(ipaddressAccessControlInterceptor).addPathPatterns("/**")
		.excludePathPatterns("/css/**", "/fonts/**", "/js/**", "/WEB-INF/**","**/login/**", "**/loginChk/**", "/img/**","/error/**");
	}
}
