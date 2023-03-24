package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.ProtocolListVO;
import com.secrab.na.vo.RawsMemberVO;
import com.secrab.na.vo.RawsTypeVO;


@Repository("com.secrab.na.mapper.na.ProtocolMapper")
public interface ProtocolMapper {
	public List<RawsTypeVO> selectProtocol(ProtocolListVO vo) throws Exception;
	public int selectProtocolCnt(ProtocolListVO vo) throws Exception;
	public void insProtocol(Map<String, Object> protocol) throws Exception;
	public List<RawsTypeVO> selectProtocolModifyView(Map<String, Object> protocol) throws Exception;
	public void uptProtocol(Map<String, Object> protocol) throws Exception;
	public void delProtocol(Map<String, Object> protocol) throws Exception;
	public List<RawsTypeVO> selectProtocolExcel(ProtocolListVO vo) throws Exception;
	
	public List<RawsMemberVO> selectProtocolHeader(ProtocolListVO vo) throws Exception;
	public int selectProtocolHeaderCnt(ProtocolListVO vo) throws Exception;
	
	public List<RawsMemberVO> selectProtocolBody(ProtocolListVO vo) throws Exception;
	public int selectProtocolBodyCnt(ProtocolListVO vo) throws Exception;
	
	public void insProtocolHeaderBody(Map<String, Object> protocol) throws Exception;
	public List<RawsMemberVO> selectProtocolHeaderBodyModifyView(Map<String, Object> protocol) throws Exception;
	public void uptProtocolHeaderBody(Map<String, Object> protocol) throws Exception;
	public void delProtocolHeaderBody(Map<String, Object> protocol) throws Exception;
	
	public void syncRawsType() throws Exception;
	public void syncRawsMember() throws Exception;
	
	public void cntProtocolBodySize(Map<String, Object> protocol) throws Exception;
}
