package com.secrab.na.mapper.cds;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CdsKcdsIpVO;
import com.secrab.na.vo.KcdsIpVO;


@Repository("com.secrab.na.mapper.cds.CdsServerInfoMapper")
public interface CdsServerInfoMapper {

	public List<KcdsIpVO> selectKcdsIpDirect( int direct ) throws Exception;
	public int selServerKcdsIpCnt() throws Exception;
	public void insServerInfo(Map<String, Object> policy) throws Exception;
	public void delServerInfo(Map<String, Object> policy);
	public void delModeChangeServerInfo(Map<String, Object> policy);
	public List<CdsKcdsIpVO> selServerKcdsIp() throws Exception;
}
