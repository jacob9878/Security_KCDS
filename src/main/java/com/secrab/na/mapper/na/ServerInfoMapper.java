package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.KcdsIpVO;

@Repository("com.secrab.na.mapper.na.ServerInfoMapper")
public interface ServerInfoMapper {
	public List<KcdsIpVO> selectCdsHighKcdsIp() throws Exception; 
	
	public List<KcdsIpVO> selectOriginaCdsHighList() throws Exception;
	
	public List<KcdsIpVO> selectOriginaCdsNormalList() throws Exception;
	
	public int selectKcdsIpAllCount() throws Exception;
	
	public int selectKcdsIpCount() throws Exception;
	
	public List<KcdsIpVO> selectCdsNormalKcdsIp() throws Exception; 
	
	public List<KcdsIpVO> selectCdsPairNormalKcdsList() throws Exception;
	
	public List<KcdsIpVO> selectCdsPairHighKcdsList() throws Exception;
	
	public List<KcdsIpVO> selectKcdsHighPairCdsOriginIp() throws Exception;
	
	public List<KcdsIpVO> selectKcdsNormalPairCdsOriginIp() throws Exception;
	
	public int selectCdsNormalKcdsIpCount()throws Exception;
	
	public int selectCdsHighPairKcdsIpCount()throws Exception;
	
	public int selectCdsNormalPairKcdsIpCount()throws Exception;
	
	public void insServerInfo(String ip, String name, String mode, String direct) throws Exception;
	
	public List<KcdsIpVO> selectServerInfoModifyView(Map<String, Object> serverInfo)throws Exception;
	
	public void delServerInfo(Map<String, Object> modeVal) throws Exception;
	
	public void delModeChangeServerInfo(Map<String, Object>modalVal) throws Exception;
	
	public String selectCdsIp()throws Exception;
}
