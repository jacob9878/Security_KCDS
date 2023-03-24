package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AdmListVO;
import com.secrab.na.vo.AdmUserVO;


@Repository("com.secrab.na.mapper.na.AdmMapper")
public interface AdmMapper {
	public List<AdmUserVO> selectAdm(AdmListVO vo) throws Exception;
	public int selectAdmCnt(AdmListVO vo) throws Exception;
	public void insAdm(AdmUserVO vo) throws Exception;
	public void insAdmIp(Map<String, Object> adm) throws Exception;
	public void uptAdmIp(AdmUserVO vo) throws Exception;
	public void uptAdmIp2(AdmUserVO vo) throws Exception;
	public void uptAdmLvIp(AdmUserVO vo) throws Exception;
	public void delAdmIp(AdmUserVO vo) throws Exception;
	public void delAdmIp2(AdmUserVO vo) throws Exception;
	public List<AdmUserVO> selectAdmModifyView(Map<String, Object> adm) throws Exception;
	public void uptAdm(AdmUserVO vo) throws Exception;
	public void uptAdm2(Map<String, Object> adm) throws Exception;
	public void delAdm(Map<String, Object> adm) throws Exception;
	public void initAdm(Map<String, Object> adm) throws Exception;
	public int chkAdmId(Map<String, Object> adm) throws Exception;
	public int chkAdmLvNum(Map<String, Object> adm) throws Exception;
	public List<AdmUserVO> selectAdmExcel(AdmListVO vo) throws Exception;
}
