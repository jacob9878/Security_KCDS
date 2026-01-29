package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AdmIpVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.AdmPolicyVO;

@Repository("com.secrab.na.mapper.na.UserMapper")
public interface UserMapper {
	public List<AdmUserVO> selectTest() throws Exception;
	public List<AdmPolicyVO> selAdmPolicy(AdmPolicyVO admPolicy) throws Exception;
	public AdmUserVO selAdmin(AdmUserVO admUser) throws Exception;
	public String selAdmin2(AdmUserVO admUser) throws Exception;
	public AdmIpVO selAdminIp(AdmIpVO admIp) throws Exception;
	public void updAdmFailCnt(AdmUserVO admUser) throws Exception;
	public void updAdmIdPswd(AdmUserVO admUser) throws Exception;
	public void updAdmIpId(AdmUserVO admUser) throws Exception;
	public void updAdmUseYN(AdmUserVO admUser) throws Exception;
	public String selAdmPswdChk(Map<String, Object> param) throws Exception;
	public void updAdmPswd(AdmUserVO vo) throws Exception;
	public void insAdmSession(AdmSessionVO vo) throws Exception;
	public void updAdmSession(AdmSessionVO vo) throws Exception;
	public void delAdmSession(String id) throws Exception;
	public List<AdmSessionVO> selAdmSession(String id) throws Exception;
	public List<AdmSessionVO> selAdmSessionIp(String ip) throws Exception;
	
	public List<String> selAdmSessionLv1User(String id) throws Exception;
	public void updAdmSessionDuplicateLv1(String id) throws Exception;
	public void updNaPairMode(int mode) throws Exception;
	public String selectCleanupTime() throws Exception;
	
	public int selNaPairMode() throws Exception;
}
