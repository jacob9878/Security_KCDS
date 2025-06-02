package com.secrab.na.mapper.cds;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.SnatIpListVO;
import com.secrab.na.vo.SnatIpVO;

@Repository("com.secrab.na.mapper.cds.CdsSnatIpMapper")
public interface CdsSnatIpMapper {
	public List<SnatIpVO> selectCdsSnatIp(SnatIpListVO vo) throws Exception; 
	
	public int selectCdsSnatIpCnt(SnatIpListVO vo) throws Exception; 
	
	public void cdsSnatIpModify(Map<String, Object> snat)throws Exception; 
	
	public int selectMaxIdx()throws Exception;
	
	public void insCdsSnatIp(Map<String, Object> snat) throws Exception;	
	
	public void insUpdSnat(Map<String, Object> snat) throws Exception;	
	
	public void cdsDelSnatIp(int idx) throws Exception;
	
	public List<SnatIpVO> selectCdsSnatIpModifyView(Map<String, Object> snat)throws Exception;
	
}
