package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.IpmacListVO;
import com.secrab.na.vo.IpmacVO;


@Repository("com.secrab.na.mapper.na.NaIpmacMapper")
public interface NaIpmacMapper {
	public List<IpmacVO> selectPolicyIpMac(IpmacListVO vo) throws Exception;
	public int selectPolicyIpMacCnt(IpmacListVO vo) throws Exception;
	
	public List<IpmacVO> selectNaIpMac(IpmacListVO vo) throws Exception;
	public int selectNaIpMacCnt(IpmacListVO vo) throws Exception;
	
	public List<IpmacVO> selectPolicyIpMacModifyView(Map<String, Object> ipMac);
	public List<IpmacVO> selectnaIpMacModifyView(Map<String, Object> ipMac)throws Exception;
	
	public int selectMaxIdx()throws Exception;
	public int selectNaPolicyIpMACOne( Map<String, Object> ipMac )throws Exception;
	public void insNaPolicyIp(Map<String, Object> ipMac)throws Exception;
	public void insUpdFilterSrc(Map<String, Object> ipMac)throws Exception;
	public void updNaPolicyIp(Map<String, Object> ipMac)throws Exception;
	public void delNaPolicyIp(Map<String, Object> ipMac)throws Exception;
	public void delFilterSrc(Map<String, Object> ipMac)throws Exception;
}
