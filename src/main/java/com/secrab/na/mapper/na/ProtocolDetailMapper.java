package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CvipListVO;
import com.secrab.na.vo.JsonTypeSchemaListVO;
import com.secrab.na.vo.JsonTypeUriListVO;
import com.secrab.na.vo.ProtocolListVO;
import com.secrab.na.vo.ProtocolVerListVO;
import com.secrab.na.vo.ProtocolVersionVO;


@Repository("com.secrab.na.mapper.na.ProtocolDetailMapper")
public interface ProtocolDetailMapper {
	public List<ProtocolVersionVO> selectProtocolVer(ProtocolVerListVO vo) throws Exception;
	public int selectProtocolVerCnt(ProtocolVerListVO vo) throws Exception;
	public void insProtocolVer(Map<String, Object> protocolVer) throws Exception;
	public List<ProtocolVersionVO> selectProtocolVerModifyView(Map<String, Object> protocolVer) throws Exception;
	public void uptProtocolVer(Map<String, Object> protocolVer) throws Exception;
	public void delProtocolVer(Map<String, Object> protocolVer) throws Exception;
	public List<ProtocolVersionVO> selectProtocolVerExcel(ProtocolVerListVO vo) throws Exception;
	
	public List<ProtocolVersionVO> selectPolicyFilter(Map<String, Object> protocol) throws Exception;
	public List<ProtocolVersionVO> selectPolicyProtocolVer(Map<String, Object> protocol) throws Exception;
	public List<ProtocolVersionVO> selectProtocolVer2(Map<String, Object> protocol) throws Exception;
	public List<ProtocolVersionVO> selectRaswsProtocolVer() throws Exception;
	public List<ProtocolVersionVO> selectCvipProtocolVer(Map<String, Object> protocol) throws Exception;
	public List<ProtocolVersionVO> selectJsonProtocolVer(String jsonProtocol) throws Exception;
	public String selectPolicyProtocolVerName(ProtocolListVO vo) throws Exception;
	public String selectCvipProtocolVerName(CvipListVO vo) throws Exception;
	public String selectJsonProtocolVerName(JsonTypeUriListVO vo) throws Exception;

	
	public String selectJsonSchemaProtocolVerName(JsonTypeSchemaListVO vo) throws Exception;
	
	public int chkProcotolVer(Map<String, Object> protocolVer) throws Exception;
}
