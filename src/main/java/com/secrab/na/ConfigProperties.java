package com.secrab.na;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@RequiredArgsConstructor
@PropertySource("classpath:application.properties")
public class ConfigProperties {

	private final Environment env;
	
	public String getProperty(String key) {
		return env.getProperty(key);
	}
}
