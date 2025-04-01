package com.secrab.na.mapper.cds;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CdsSnatIpListVO;
import com.secrab.na.vo.CdsSnatIpVO;
import com.secrab.na.vo.CommonConfigProxyListVO;
import com.secrab.na.vo.CommonConfigProxyVO;
import com.secrab.na.vo.NaConfigProxyListVO;
import com.secrab.na.vo.NaConfigProxyVO;

@Repository("com.secrab.na.mapper.cds.CdsSnatIpMapper")
public interface CdsSnatIpMapper {
	public List<CdsSnatIpVO> selectCdsSnatIp(CdsSnatIpListVO vo) throws Exception; 
	
	public int selectCdsSnatIpCnt(CdsSnatIpListVO vo) throws Exception; 
	
	public void cdsSnatIpModify(Map<String, Object> snat)throws Exception; 
	
	public int selectMaxIdx()throws Exception;
	
	public void insCdsSnatIp(Map<String, Object> snat) throws Exception;	
	
	public void insUpdSnat(Map<String, Object> snat) throws Exception;	
	
	public void cdsDelSnatIp(int idx) throws Exception;
	
	public List<CdsSnatIpVO> selectCdsSnatIpModifyView(Map<String, Object> snat)throws Exception;
	
}
