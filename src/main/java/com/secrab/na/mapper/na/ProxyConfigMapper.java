package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.ConfigProxyVO;
import com.secrab.na.vo.ProxyListVO;

@Repository("com.secrab.na.mapper.na.ProxyConfigMapper")
public interface ProxyConfigMapper {
	public List<ConfigProxyVO> selectProxyConfig(ProxyListVO vo) throws Exception;
	public List<ConfigProxyVO> selectCommonProxyConfig(ProxyListVO vo) throws Exception;
	public int selectProxyConfigCnt(ProxyListVO vo) throws Exception;
	public int selectCommonProxyConfigCnt(ProxyListVO vo) throws Exception;
	public List<ConfigProxyVO> selectProxyConfigModifyView(Map<String, Object> policy) throws Exception;
	public void uptProxyConfig(Map<String, Object> proxy) throws Exception;
	public int selectLogDiskPercent(String pkey) throws Exception;
	public int selectPswdLength() throws Exception;
	public int selectMaxIdx()throws Exception;
	
	public String selectProxyConfigValue(String pkey) throws Exception;
}
