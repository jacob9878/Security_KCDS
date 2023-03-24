package com.secrab.na;

import jakarta.annotation.Resource;

import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.stereotype.Component;

import com.secrab.na.mapper.na.AdmIpMapper;



@Component
public class IpAddressMatcherManager {
	
	@Resource(name="com.secrab.na.mapper.na.AdmIpMapper")
	AdmIpMapper admIpMapper;
	
	public boolean isAccessible(String ipAddress) throws Exception {
		boolean ipChk; 
		
		ipChk = admIpMapper.selectAccessAdmIp().stream().anyMatch(cidr ->(new IpAddressMatcher(cidr)).matches(ipAddress));
		
		return ipChk;
	}
}
