package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.ProtocolValidListVO;
import com.secrab.na.vo.RegxFilterVO;


@Repository("com.secrab.na.mapper.na.ProtocolValidMapper")
public interface ProtocolValidMapper {
	public List<RegxFilterVO> selectProtocolValid(ProtocolValidListVO vo) throws Exception;
	public int selectProtocolValidCnt(ProtocolValidListVO vo) throws Exception;
	public void insProtocolValid(Map<String, Object> protocolValid) throws Exception;
	public List<RegxFilterVO> selectProtocolValidModifyView(Map<String, Object> protocolValid) throws Exception;
	public void uptProtocolValid(Map<String, Object> protocolValid) throws Exception;
	public void delProtocolValid(Map<String, Object> protocolValid) throws Exception;
	public void syncRegxFilter() throws Exception;
	public void delProtocolValidGrp(Map<String, Object> protocolValidGrp);
}
