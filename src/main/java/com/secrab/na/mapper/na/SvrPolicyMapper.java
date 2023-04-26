package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.PolicyConfigVO;
import com.secrab.na.vo.SvrPolicyListVO;


@Repository("com.secrab.na.mapper.na.SvrPolicyMapper")
public interface SvrPolicyMapper {
	public List<PolicyConfigVO> selectSvrPolicy(SvrPolicyListVO vo) throws Exception;
	public int selectSvrPolicyCnt(SvrPolicyListVO vo) throws Exception;
	public void insSvrPolicy(Map<String, Object> svrPolicy) throws Exception;
	public List<PolicyConfigVO> selectSvrPolicyModifyView(Map<String, Object> svrPolicy) throws Exception;
	public void uptSvrPolicy(Map<String, Object> svrPolicy) throws Exception;
	public void delSvrPolicy(Map<String, Object> svrPolicy) throws Exception;
	public void syncSvrPolicy() throws Exception;
	
	public void delSvrPolicy2(int policy_no) throws Exception;
	public List<PolicyConfigVO> selectSvrPolicyAll(PolicyConfigVO vo) throws Exception;
	public int selectDuplicateKey(Map<String, Object> svrPolicy) throws Exception;
	public void insertSvrPolicy(Map<String, Object> map) throws Exception;
}
