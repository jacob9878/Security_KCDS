package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.JsonTypeUriVO;
import com.secrab.na.vo.JsonTypeUriListVO;

@Repository("com.secrab.na.mapper.na.JsonTypeUriMapper")
public interface JsonTypeUriMapper {
	public List<JsonTypeUriVO> selectJsonUri() throws Exception;
	public List<JsonTypeUriVO> selectJsonTypeUriList(JsonTypeUriListVO vo) throws Exception;
	public int selectJsonTypeUriCnt(JsonTypeUriListVO vo) throws Exception;
	public void insJsonUri(Map<String, Object> json) throws Exception;    
	public List<JsonTypeUriVO> selectJsonUriModifyViewer(Map<String, Object> json) throws Exception;
	public void uptJsonUri(Map<String, Object> json) throws Exception;
	public void delJsonUri(Map<String, Object> json) throws Exception;
	
}
