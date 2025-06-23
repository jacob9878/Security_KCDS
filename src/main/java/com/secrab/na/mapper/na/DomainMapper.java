package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.DomainListVO;
import com.secrab.na.vo.DomainVO;
import com.secrab.na.vo.UriVO;

@Repository("com.secrab.na.mapper.na.DomainMapper")
public interface DomainMapper {
	//도메인 영역
	public List<DomainVO> selectDomainList(DomainListVO vo) throws Exception;
	public int selectDomainCnt(DomainListVO vo) throws Exception;
	public void insDomain(Map<String, Object> domain) throws Exception;
	public List<DomainVO> selectDomainModifyView(Map<String, Object> domainIdx) throws Exception;
	public void uptDomain(Map<String, Object> domain) throws Exception;
	public void delDomain(Map<String, Object> domain) throws Exception;
	public int selectUrlUsed(int version_idx);

	//URI 영역
	public List<UriVO> selectUriList(DomainListVO vo);
	public void insUri(Map<String, Object> uri) throws Exception;
	public void uptUri(Map<String, Object> uri) throws Exception;
	public void delUri(Map<String, Object> uri) throws Exception;
}
