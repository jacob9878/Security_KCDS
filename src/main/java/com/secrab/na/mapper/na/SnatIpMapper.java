package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.NaSnatIpListVO;
import com.secrab.na.vo.NaSnatIpVO;
import com.secrab.na.vo.SnatIpListVO;
import com.secrab.na.vo.SnatIpVO;

@Repository("com.secrab.na.mapper.na.SnatIpMapper")
public interface SnatIpMapper {
	
	public List<SnatIpVO> selectSnatIp(SnatIpListVO vo) throws Exception;
	
	public List<NaSnatIpVO> selectNaSnatIp(NaSnatIpListVO vo) throws Exception;
	
	public int selectSnatCnt(SnatIpListVO vo) throws Exception;
	
	public int selectNaSnatCnt(NaSnatIpListVO vo) throws Exception;
	
	List<SnatIpVO> selectSnatIpModifyView(Map<String, Object> snat)throws Exception; 
	
	public void snatIpModify(Map<String, Object> snat)throws Exception; 
	
	public int selectMaxIdx()throws Exception;
	
	public void insNaSnatIp(Map<String, Object> snat) throws Exception;
	
	public void delSnatIp(int idx) throws Exception;
}
