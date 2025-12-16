package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CommandListVO;
import com.secrab.na.vo.CommandVO;

@Repository("com.secrab.na.mapper.na.CommandMapper")
public interface CommandMapper {
	public List<CommandVO> selectCommand(CommandListVO vo) throws Exception;
	public int selectCommandCnt(CommandListVO vo) throws Exception;
	public void insCommand(Map<String, Object> command);
	public void updCommand(Map<String, Object> command);
	public void delCommand(Map<String, Object> command);
	public void delFilterCommand(Map<String, Object> command);
}
