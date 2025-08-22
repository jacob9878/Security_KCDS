package com.secrab.na.mapper.cds;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.ConfigProxyVO;
import com.secrab.na.vo.ProxyListVO;


@Repository("com.secrab.na.mapper.cds.ProxyMapper")
public interface ProxyMapper {
	public List<ConfigProxyVO> selectProxy(ProxyListVO vo) throws Exception;
	public int selectProxyCnt(ProxyListVO vo) throws Exception;
	public void insProxy(Map<String, Object> proxy) throws Exception;
	public List<ConfigProxyVO> selectProxyModifyView(Map<String, Object> proxy) throws Exception;
	public int selectMaxIdx()throws Exception;
	public void uptProxy(Map<String, Object> proxy) throws Exception;
	public void delProxy(Map<String, Object> proxy) throws Exception;
	public List<ConfigProxyVO> selectProxyExcel(ProxyListVO vo) throws Exception;
	public void uptProxyConfigNtp(Map<String, Object> proxy);
}
