package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CommandListVO;
import com.secrab.na.vo.CommandVO;

@Repository("com.secrab.na.mapper.na.FilterCommandMapper")
public interface FilterCommandMapper {
	public List<CommandVO> selectCommand(CommandListVO vo) throws Exception;
	public List<CommandVO> selectFilterCommand(CommandListVO vo) throws Exception;
	public void insFilterCommand(Map<String, Object> filterCommand);
	public void delFilterCommand(Map<String, Object> filterCommand);
}
