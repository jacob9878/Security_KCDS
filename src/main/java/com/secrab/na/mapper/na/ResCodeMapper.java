package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.ResCodeListVO;
import com.secrab.na.vo.ResCodeVO;

@Repository("com.secrab.na.mapper.na.ResCodeMapper")
public interface ResCodeMapper {
	public List<ResCodeVO> selectResCodeList(ResCodeListVO vo) throws Exception;
	public void insUptResCode(Map<String, Object> word) throws Exception;
	public void delResCode(Map<String, Object> word) throws Exception;
}
