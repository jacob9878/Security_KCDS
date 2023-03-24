package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.ProxyConfigListVO;
import com.secrab.na.vo.ProxyConfigVO;


@Repository("com.secrab.na.mapper.na.ProxyConfigMapper")
public interface ProxyConfigMapper {
	public List<ProxyConfigVO> selectProxyConfig(ProxyConfigListVO vo) throws Exception;
	public int selectProxyConfigCnt(ProxyConfigListVO vo) throws Exception;
	public List<ProxyConfigVO> selectProxyConfigModifyView(Map<String, Object> policy) throws Exception;
	public void uptProxyConfig(ProxyConfigVO vo) throws Exception;
	public int selectLogDiskPercent(String pkey) throws Exception;
	public int selectPswdLength() throws Exception;
	
	public String selectProxyConfigValue(String pkey) throws Exception;
}
