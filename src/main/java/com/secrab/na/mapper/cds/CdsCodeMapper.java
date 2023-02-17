package com.secrab.na.mapper.cds;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CodeVO;


@Repository("com.secrab.na.mapper.cds.CdsCodeMapper")
public interface CdsCodeMapper {
	public List<CodeVO> selectLogDistCode() throws Exception;
	public List<CodeVO> selectPolicyCodeList(String grp_name) throws Exception;
	public List<CodeVO> selectSrcProtocolList(String grp_name) throws Exception;
	public List<CodeVO> selectProxyCodeList(String grp_name) throws Exception;
	public List<CodeVO> selectLogProtocolCodeList(String grp_name) throws Exception;
	
	public List<String> selTables() throws Exception;
}
