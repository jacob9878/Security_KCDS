package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CommonConfigProxyListVO;
import com.secrab.na.vo.CommonConfigProxyVO;
import com.secrab.na.vo.NaConfigProxyListVO;
import com.secrab.na.vo.NaConfigProxyVO;

@Repository("com.secrab.na.mapper.na.ProxyConfigMapper")
public interface ProxyConfigMapper {
	public List<NaConfigProxyVO> selectProxyConfig(NaConfigProxyListVO vo) throws Exception;
	public List<CommonConfigProxyVO> selectCommonProxyConfig(CommonConfigProxyListVO vo) throws Exception;
	public int selectProxyConfigCnt(NaConfigProxyListVO vo) throws Exception;
	public int selectCommonProxyConfigCnt(CommonConfigProxyListVO vo) throws Exception;
	public List<NaConfigProxyVO> selectProxyConfigModifyView(Map<String, Object> policy) throws Exception;
	public void uptProxyConfig(Map<String, Object> proxy) throws Exception;
	public int selectLogDiskPercent(String pkey) throws Exception;
	public int selectPswdLength() throws Exception;
	public int selectMaxIdx()throws Exception;
	
	public String selectProxyConfigValue(String pkey) throws Exception;
}
