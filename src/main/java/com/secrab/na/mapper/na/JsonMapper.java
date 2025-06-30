package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.JsonListVO;
import com.secrab.na.vo.JsonVO;

@Repository("com.secrab.na.mapper.na.JsonMapper")
public interface JsonMapper {
	public List<JsonVO> selectJsonUri() throws Exception;
	public List<JsonVO> selectJsonTypeUriList(JsonListVO vo) throws Exception;
	public int selectJsonTypeUriCnt(JsonListVO vo) throws Exception;
	public void insJsonUri(Map<String, Object> json) throws Exception;    
	public List<JsonVO> selectJsonUriModifyViewer(Map<String, Object> json) throws Exception;
	public void uptJsonUri(Map<String, Object> json) throws Exception;
	public void delJsonUri(Map<String, Object> json) throws Exception;
	
	public List<JsonVO> selectJsonSchemaList(JsonListVO vo) throws Exception;
	public void insJsonSchema(Map<String, Object> json) throws Exception;
	public void updJsonSchema(Map<String, Object> json) throws Exception;
	public void delJsonSchema(Map<String, Object> json);
	
}
