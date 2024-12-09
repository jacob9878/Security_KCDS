package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;


import com.secrab.na.vo.KmtfListVO;
import com.secrab.na.vo.KmtfVO;


@Repository("com.secrab.na.mapper.na.KmtfMapper")
public interface KmtfMapper {

	public List<KmtfVO> selectKmtfList(KmtfListVO vo) throws Exception;
	
	public int selectKmtfCnt(KmtfListVO vo) throws Exception;
	
	public void insKmtf(Map<String, Object> kmtf) throws Exception;
	
	public List<KmtfVO> selectKmtfModifyView(Map<String, Object> kmtfIdx) throws Exception;
	
	public void uptKmtf(Map<String, Object> kmtf) throws Exception;
	
	public void delKmtf(Map<String, Object> kmtf) throws Exception;
}
