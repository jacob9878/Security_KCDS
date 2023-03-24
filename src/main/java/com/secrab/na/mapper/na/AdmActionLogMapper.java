package com.secrab.na.mapper.na;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmLogListVO;


@Repository("com.secrab.na.mapper.na.AdmActionLogMapper")
public interface AdmActionLogMapper {
	public List<AdmActionLogVO> selectAdmLog(AdmLogListVO vo) throws Exception;
	public int selectAdmLogCnt(AdmLogListVO vo) throws Exception;
	public List<AdmActionLogVO> selectAdmLogExcel(AdmLogListVO vo) throws Exception;
}
