package com.secrab.na.mapper.na;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.DataMgmtListVO;


@Repository("com.secrab.na.mapper.na.DataMgmtMapper")
public interface DataMgmtMapper {
	public List<AdmActionLogVO> selectDataMgmt(DataMgmtListVO vo) throws Exception;
	public int selectDataMgmtCnt(DataMgmtListVO vo) throws Exception;
}
