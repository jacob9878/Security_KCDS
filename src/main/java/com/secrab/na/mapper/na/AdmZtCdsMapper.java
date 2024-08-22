package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AdmZtCdsListVO;
import com.secrab.na.vo.AdmZtCdsVO;


@Repository("com.secrab.na.mapper.na.AdmZtCdsMapper")
public interface AdmZtCdsMapper {
	public List<AdmZtCdsVO> selectZtUser(AdmZtCdsListVO vo) throws Exception;
	public int selectZtUserCnt(AdmZtCdsListVO vo) throws Exception;
	public int chkZtUserId(Map<String, Object> ztUser) throws Exception;
	public void insZtUser(AdmZtCdsVO vo) throws Exception;
	public List<AdmZtCdsVO> selectAdmZtCdsModifyView(Map<String, Object> adm) throws Exception;
	public void updZtUser(AdmZtCdsVO vo)throws Exception;
	public void delZtUser(AdmZtCdsVO vo)throws Exception;
}
