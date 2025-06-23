package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CodeListVO;
import com.secrab.na.vo.CodeVO;

@Repository("com.secrab.na.mapper.na.CodeMapper")
public interface CodeMapper {
	public List<CodeVO> selectAllCodeList() throws Exception;
	
	public List<CodeVO> selectCode(CodeListVO vo) throws Exception;
	public int selectCodeCnt(CodeListVO vo) throws Exception;
	public void insCode(Map<String, Object> code) throws Exception;
	public List<CodeVO> selectCodeModifyView(Map<String, Object> code) throws Exception;
	public void uptCode(Map<String, Object> code) throws Exception;
	public void delCode(Map<String, Object> code) throws Exception;
	
	public List<CodeVO> selectCodeLists(Map<String, Object> code) throws Exception;
	
	public List<CodeVO> selectPolicyCode() throws Exception;
	public List<CodeVO> selectCvipCode() throws Exception;
	public List<CodeVO> selectLogDistCode() throws Exception;
	public List<CodeVO> selectPolicyCodeKey(CodeVO vo) throws Exception;
	public List<CodeVO> selectPolicyCodeList(String grp_name) throws Exception;
	public List<CodeVO> selectLogProtocolCodeList(String grp_name) throws Exception;
	public List<CodeVO> selectProxyCodeList(String grp_name)throws Exception;
	
	public List<CodeVO> selectKmtfCurdList(String grp_name) throws Exception;
	public List<CodeVO> selectKmtfModeList(String grp_name) throws Exception;
	public List<CodeVO> selectKmtfVersionList(String grp_name) throws Exception;
	public List<CodeVO> selectKmtfSendTimeList(String grp_name) throws Exception;
	
	
	//공통 영역
	public List<CodeVO> selectCodeNoteOption(Map<String, Object> codeMap);
}
