package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.FilterSrcVO;


@Repository("com.secrab.na.mapper.na.FilterSrcMapper")
public interface FilterSrcMapper {
	public List<FilterSrcVO> selectFilterSrc(Map<String, Object> filterIp) throws Exception;
	public void insFilterSrc(FilterSrcVO srcVO) throws Exception;
	public void delFilterSrc(int policyNo) throws Exception;
}
