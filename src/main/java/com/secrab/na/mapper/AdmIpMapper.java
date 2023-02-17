package com.secrab.na.mapper;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AdmIpListVO;
import com.secrab.na.vo.AdmIpVO;
import com.secrab.na.vo.CodeVO;


@Repository("com.secrab.na.mapper.AdmIpMapper")
public interface AdmIpMapper {
	public List<AdmIpVO> selectAdmIp(AdmIpListVO vo) throws Exception;
	public int selectAdmIpCnt(AdmIpListVO vo) throws Exception;
	public void insAdmIp(Map<String, Object> admIp) throws Exception;
	public List<AdmIpVO> selectAdmIpModifyView(Map<String, Object> admIp) throws Exception;
	public void uptAdmIp(Map<String, Object> admIp) throws Exception;
	public void delAdmIp(Map<String, Object> admIp) throws Exception;
	public List<AdmIpVO> selectAdmIpExcel(AdmIpListVO vo) throws Exception;
	public int selectAdmIpChk(Map<String, Object> admIp) throws Exception;
	public int selectAdmIpLvNumCnt(Map<String, Object> admIp) throws Exception;
	
	public List<AdmIpVO> selectAdmIpList(Map<String, Object> admIp) throws Exception;
	public List<AdmIpVO> selectAdmIdChk(Map<String, Object> admIp) throws Exception;
	public List<AdmIpVO> selectAdmIdIpModifyChk(Map<String, Object> admIp) throws Exception;
	public int selectAdmIdCnt(AdmIpVO vo) throws Exception;
	public int selectAdmIpCnt2(AdmIpVO vo) throws Exception;
	
	public List<String> selectAccessAdmIp() throws Exception;
}
