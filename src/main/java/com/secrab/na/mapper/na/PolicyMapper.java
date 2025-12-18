package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.PolicyListVO;
import com.secrab.na.vo.PolicyVO;


@Repository("com.secrab.na.mapper.na.PolicyMapper")
public interface PolicyMapper {
	public List<PolicyVO> selectPolicy(PolicyListVO vo) throws Exception;
	public int selectPolicyCnt(PolicyListVO vo) throws Exception;
	public List<PolicyVO> selectUnionPolicy(PolicyListVO vo) throws Exception;
	
	public void insPolicy(Map<String, Object> policy) throws Exception;
	public void insCopyPolicy(PolicyVO policy) throws Exception;
	public void insUpdPolicy(Map<String, Object> policy) throws Exception;
	public List<PolicyVO> selectPolicyModifyView(Map<String, Object> policy) throws Exception;
	public List<PolicyVO> selectPolicyData(int idx) throws Exception;
	public int checkPolicyInfo(Map<String, Object> policy) throws Exception;
	public void uptPolicy(Map<String, Object> policy) throws Exception;
	public void uptUsedPolicy() throws Exception;
	public void delPolicy(int idx) throws Exception;
	public void demandPolicy(Map<String, Object> policy) throws Exception;
	public void syncPolicy() throws Exception;
	public void syncPolicyConfig() throws Exception;
	public void syncFilterNat() throws Exception;
	public void policyUseYnModify(Map<String, Object> policy) throws Exception;
	public List<PolicyVO> selectPolicyExcel(PolicyListVO vo) throws Exception;
	
	public int selectPolicyNo( Map<String, Object> node ) throws Exception;
	
	public List<PolicyVO> selectPolicyConfigProtocol(Map<String, Object> policy) throws Exception;
	public void insTableSync(Map<String, Object> syncVO);
	public void insDuplicatePolicy(Map<String, Object> duplicateMap);
	public void delDuplicatePolicy(int idx);
	public int checkPolicyProxyport(Map<String, Object> policy);
}
