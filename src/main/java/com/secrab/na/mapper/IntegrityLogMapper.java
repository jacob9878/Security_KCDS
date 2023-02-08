package com.secrab.na.mapper;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.IntegrityLogListVO;
import com.secrab.na.vo.IntegrityLogVO;


@Repository("com.secrab.na.mapper.IntegrityLogMapper")
public interface IntegrityLogMapper {
	public List<IntegrityLogVO> selectIntegrityLog(IntegrityLogListVO vo) throws Exception;
	public int selectIntegrityLogCnt(IntegrityLogListVO vo) throws Exception;
}
