package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.ProtocolValidListVO;
import com.secrab.na.vo.RegxFilterGrpVO;


@Repository("com.secrab.na.mapper.na.ProtocolValidGrpMapper")
public interface ProtocolValidGrpMapper {
	public List<RegxFilterGrpVO> selectProtocolValidGrp(ProtocolValidListVO vo) throws Exception;
	public int selectProtocolValidGrpCnt(ProtocolValidListVO vo) throws Exception;
	public void insProtocolValidGrp(Map<String, Object> protocolValidGrp) throws Exception;
	public List<RegxFilterGrpVO> selectProtocolValidGrpModifyView(Map<String, Object> protocolValidGrp) throws Exception;
	public void uptProtocolValidGrp(Map<String, Object> protocolValidGrp) throws Exception;
	public void delProtocolValidGrp(Map<String, Object> protocolValidGrp) throws Exception;
	public List<RegxFilterGrpVO> selectProtocolValidGrpExcel(ProtocolValidListVO vo) throws Exception;
	public void syncRegxFilterGrp() throws Exception;
	
	public List<RegxFilterGrpVO> selectProtocolValidGrp2() throws Exception;
}
