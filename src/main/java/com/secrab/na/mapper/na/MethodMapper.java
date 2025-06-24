package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.MethodListVO;
import com.secrab.na.vo.MethodVO;

@Repository("com.secrab.na.mapper.na.MethodMapper")
public interface MethodMapper {
	public List<MethodVO> selectMethodList(MethodListVO vo) throws Exception;
	public void insUptMethod(Map<String, Object> word) throws Exception;
	public void delMethod(Map<String, Object> word) throws Exception;
}
