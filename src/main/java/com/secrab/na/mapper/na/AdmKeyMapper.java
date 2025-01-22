package com.secrab.na.mapper.na;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmKeyListVO;


@Repository("com.secrab.na.mapper.na.AdmKeyMapper")
public interface AdmKeyMapper {
	public List<AdmActionLogVO> selectAdmKey(AdmKeyListVO vo) throws Exception;
	public int selectAdmKeyCnt(AdmKeyListVO vo) throws Exception;
	public String selectPairmodeUseYN() throws Exception;
}
