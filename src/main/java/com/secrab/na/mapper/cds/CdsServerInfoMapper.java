package com.secrab.na.mapper.cds;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CdsKcdsIpVO;


@Repository("com.secrab.na.mapper.cds.CdsServerInfoMapper")
public interface CdsServerInfoMapper {
	public void insServerInfo(String ip, String name, String mode, String direct) throws Exception;
	
	public List<CdsKcdsIpVO> naSinlgeServerInfoSelectKcdsIp() throws Exception;
	
	public List<CdsKcdsIpVO> naPairServerInfoSelectKcdsIp() throws Exception;
	
	public List<CdsKcdsIpVO> naPairHighServerInfoSelectKcdsIp() throws Exception;
	
	public List<CdsKcdsIpVO> naPairNormalServerInfoSelectKcdsIp() throws Exception;
	
	public void delServerInfo(Map<String, Object> policy);
	
	public void delModeChangeServerInfo(Map<String, Object> policy);
	
	public int naSinlgeServerInfoSelectKcdsIpCount() throws Exception;
	
	public int naSinlgeServerInfoAllCount() throws Exception;
	
	public int naPairHighServerInfoCount() throws Exception;
	
	public int naPairNormalServerInfoCount() throws Exception;
	
	public List<CdsKcdsIpVO> selServerKcdsIp() throws Exception;
	
}
