package com.secrab.na.mapper.na;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.HttpConfigVO;
import com.secrab.na.vo.HttpListVO;
import com.secrab.na.vo.HttpMimeVO;
import com.secrab.na.vo.HttpUriVO;


@Repository("com.secrab.na.mapper.na.HttpMapper")
public interface HttpMapper {
	public List<HttpMimeVO> selectHttpMime(HttpListVO vo) throws Exception;
	public int selectHttpMimeCnt(HttpListVO vo) throws Exception;
	public List<HttpUriVO> selectHttpUri(HttpListVO vo) throws Exception;
	public int selectHttpUriCnt(HttpListVO vo) throws Exception;
	public List<HttpConfigVO> selectHttpConfig(HttpListVO vo) throws Exception;
	public int selectHttpConfigCnt(HttpListVO vo) throws Exception;
	
	public void insHttpConfig(Map<String, Object> http) throws Exception;
	public List<HttpConfigVO> selectHttpConfigModifyViewer(Map<String, Object> http) throws Exception;
	public void uptHttpConfig(Map<String, Object> http);
	public void delHttpConfig(Map<String, Object> http);
	
	public List<HttpMimeVO> selectMimeType(Map<String, Object> http);
	public void delHttpMime(Map<String, Object> http);
	public void insHttpMime(HashMap<String, Object> mimeObj);
	
	public void insHttpUri(Map<String, Object> http);
	public List<HttpUriVO> selectHttpUriModifyViewer(Map<String, Object> http);
	public void uptHttpUri(Map<String, Object> http);
	public void delHttpUri(Map<String, Object> http);
	
}
