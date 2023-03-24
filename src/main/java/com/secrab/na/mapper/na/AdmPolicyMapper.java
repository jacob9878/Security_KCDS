package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AdmPolicyListVO;
import com.secrab.na.vo.AdmPolicyVO;


@Repository("com.secrab.na.mapper.na.AdmPolicyMapper")
public interface AdmPolicyMapper {
	public List<AdmPolicyVO> selectAdmPolicy(AdmPolicyListVO vo) throws Exception;
	public int selectAdmPolicyCnt(AdmPolicyListVO vo) throws Exception;
	public List<AdmPolicyVO> selectAdmPolicyModifyView(Map<String, Object> policy) throws Exception;
	public void uptAdmPolicy(AdmPolicyVO vo) throws Exception;
	public int selectLogDiskPercent(String pkey) throws Exception;
	public int selectPswdLength() throws Exception;
	
	public String initPassword() throws Exception;
	public String selectAdmPolicyValue(String pkey) throws Exception;
}
