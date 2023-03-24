package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.FilterIpVO;


@Repository("com.secrab.na.mapper.na.FilterIpMapper")
public interface FilterIpMapper {
	public List<FilterIpVO> selectFilterIp(Map<String, Object> filterIp) throws Exception;
	public void insFilterIp(FilterIpVO ipVO) throws Exception;
	public void delFilterIp(int policyNo) throws Exception;
}
