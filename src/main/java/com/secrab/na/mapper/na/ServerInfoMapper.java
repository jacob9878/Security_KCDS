package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.KcdsIpVO;

@Repository("com.secrab.na.mapper.na.ServerInfoMapper")
public interface ServerInfoMapper {

	public List<KcdsIpVO> selectKcdsIpDirect( int direct ) throws Exception;
	
	public int selectKcdsIpCnt() throws Exception;
	
	public void insServerInfo(Map<String, Object>modalVal) throws Exception;
	
	public void delServerInfo(Map<String, Object> modeVal) throws Exception;
	
	public void delModeChangeServerInfo(Map<String, Object> modalVal) throws Exception;
	
	public String selectCdsIp()throws Exception;
	public String selectCdsIpNAll()throws Exception;
	
}
