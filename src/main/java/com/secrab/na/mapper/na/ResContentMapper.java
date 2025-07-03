package com.secrab.na.mapper.na;

import java.util.Map;

import org.springframework.stereotype.Repository;

@Repository("com.secrab.na.mapper.na.ResContentMapper")
public interface ResContentMapper {
	public String selectResContentInfo() throws Exception;
	
	public void uptResContent(Map<String, Object> domain) throws Exception;
}
