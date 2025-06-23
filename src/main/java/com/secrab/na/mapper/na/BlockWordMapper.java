package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.BlockWordListVO;
import com.secrab.na.vo.BlockWordVO;

@Repository("com.secrab.na.mapper.na.BlockWordMapper")
public interface BlockWordMapper {
	public List<BlockWordVO> selectBlockWordList(BlockWordListVO vo) throws Exception;
	public void insBlockWord(Map<String, Object> word) throws Exception;
	public void uptBlockWord(Map<String, Object> word) throws Exception;
	public void delBlockWord(Map<String, Object> word) throws Exception;
}
