package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.FilterUserListVO;
import com.secrab.na.vo.FilterUserVO;

@Repository("com.secrab.na.mapper.na.FilterUserMapper")
public interface FilterUserMapper {
	public List<FilterUserVO> selectFilterUserList(FilterUserListVO vo) throws Exception;
	
	public void insUptFilterUser(Map<String, Object> filteruser) throws Exception;
	
	public void delFilterUser(Map<String, Object> filteruser) throws Exception;
	
	public List<FilterUserVO> selectFilterUserModifyView(Map<String, Object> idx) throws Exception;
	
	public void uptFilterUser(Map<String, Object> filteruser) throws Exception;
}
