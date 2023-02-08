package com.secrab.na.mapper.cds;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CdsPolicyListVO;
import com.secrab.na.vo.CdsPolicyVO;


@Repository("com.secrab.na.mapper.cds.CdsPolicyMapper")
public interface CdsPolicyMapper {
	public List<CdsPolicyVO> selectPolicy(CdsPolicyListVO vo) throws Exception;
	public int selectPolicyCnt(CdsPolicyListVO vo) throws Exception;
	public void insPolicy(Map<String, Object> policy) throws Exception;
	public List<CdsPolicyVO> selectPolicyModifyView(Map<String, Object> policy) throws Exception;
	public void uptPolicy(Map<String, Object> policy) throws Exception;
	public void delPolicy(Map<String, Object> policy) throws Exception;
	public void demandPolicy(Map<String, Object> policy) throws Exception;
	public void syncPolicy() throws Exception;
	public void syncPolicyConfig() throws Exception;
	public void syncFilterIp() throws Exception;
	public List<CdsPolicyVO> selectPolicyExcel(CdsPolicyListVO vo) throws Exception;
	
	public int selectPolicyNo() throws Exception;
}
