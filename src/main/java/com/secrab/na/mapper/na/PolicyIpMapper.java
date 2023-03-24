package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.PolicyIpListVO;
import com.secrab.na.vo.PolicyIpVO;


@Repository("com.secrab.na.mapper.na.PolicyIpMapper")
public interface PolicyIpMapper {
	public List<PolicyIpVO> selectPolicyIp(PolicyIpListVO vo) throws Exception;
	public int selectPolicyIpCnt(PolicyIpListVO vo) throws Exception;
	public void insPolicyIp(Map<String, Object> policyIp) throws Exception;
	public List<PolicyIpVO> selectPolicyIpModifyView(Map<String, Object> policyIp) throws Exception;
	public void uptPolicyIp(Map<String, Object> policyIp) throws Exception;
	public void delPolicyIp(Map<String, Object> policyIp) throws Exception;
	public List<PolicyIpVO> selectPolicyIpExcel(PolicyIpListVO vo) throws Exception;
	
	public List<PolicyIpVO> selectSourceIp() throws Exception;
}
