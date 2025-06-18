package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.DomainListVO;
import com.secrab.na.vo.DomainVO;

@Repository("com.secrab.na.mapper.na.DomainMapper")
public interface DomainMapper {
	public List<DomainVO> selectDomainList(DomainListVO vo) throws Exception;
	
	public int selectDomainCnt(DomainListVO vo) throws Exception;
	
	public void insDomain(Map<String, Object> domain) throws Exception;
	
	public List<DomainVO> selectDomainModifyView(Map<String, Object> domainIdx) throws Exception;
	
	public void uptDomain(Map<String, Object> domain) throws Exception;
	
	public void delDomain(Map<String, Object> domain) throws Exception;
}
