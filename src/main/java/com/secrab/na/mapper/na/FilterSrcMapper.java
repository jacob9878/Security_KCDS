package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.FilterSrcVO;
import com.secrab.na.vo.NaIpMacListVO;


@Repository("com.secrab.na.mapper.na.FilterSrcMapper")
public interface FilterSrcMapper {
	public List<FilterSrcVO> selectFilterSrc(NaIpMacListVO vo) throws Exception;
	public int selectFilterSrcCnt(NaIpMacListVO vo) throws Exception;
	public List<FilterSrcVO> selectFilterSrcModifyView(Map<String, Object> srcMap) throws Exception;
	public int selectFilterSrcDuplicateCnt(Map<String, Object> srcMap) throws Exception;
	public void insFilterSrc(Map<String, Object> srcMap) throws Exception;
	public void updFilterSrc(Map<String, Object> srcMap) throws Exception;
	public void delFilterSrc(int policyNo) throws Exception;
}
