package com.secrab.na.mapper.cds;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CdsPolicyListVO;
import com.secrab.na.vo.PolicyListVO;
import com.secrab.na.vo.PolicyVO;


@Repository("com.secrab.na.mapper.cds.CdsPolicyMapper")
public interface CdsPolicyMapper {
	public List<PolicyVO> selectPolicy(PolicyListVO vo) throws Exception;
	public List<PolicyVO> selectUnionPolicy(PolicyListVO vo) throws Exception;
	public int selectPolicyCnt(PolicyListVO vo) throws Exception;
	public void insPolicy(Map<String, Object> policy) throws Exception;
	public void insCopyPolicy(PolicyVO policy) throws Exception;
	public void insUpdPolicy(Map<String, Object> policy) throws Exception;
	public List<PolicyVO> selectPolicyModifyView(Map<String, Object> policy) throws Exception;
	public List<PolicyVO> selectPolicyData(int idx) throws Exception;
	public int checkPolicyInfo(Map<String, Object> policy) throws Exception;
	public void uptPolicy(Map<String, Object> policy) throws Exception;
	public void delPolicy(int idx) throws Exception;
	public void demandPolicy(Map<String, Object> policy) throws Exception;
	public void policyUseYnModify(Map<String, Object> policy) throws Exception;
	public void syncPolicy() throws Exception;
	public void syncPolicyConfig() throws Exception;
	public void syncFilterIp() throws Exception;
	public List<PolicyVO> selectPolicyExcel(CdsPolicyListVO vo) throws Exception;
	public int selectCdsPolicyNo() throws Exception;
	public int selectCdsNodePolicyNo(Map<String, Object> node) throws Exception;
	public List<PolicyVO> selectBlockedOnlyPolicy() throws Exception;
}
