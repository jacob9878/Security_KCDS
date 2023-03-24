package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.CvipFrameMembVO;
import com.secrab.na.vo.CvipFrameVO;
import com.secrab.na.vo.CvipListVO;
import com.secrab.na.vo.CvipTypeMembVO;
import com.secrab.na.vo.CvipTypeVO;


@Repository("com.secrab.na.mapper.na.CvipMapper")
public interface CvipMapper {
	public List<CvipFrameVO> selectCvipFrame(CvipListVO vo) throws Exception;
	public int selectCvipFrameCnt(CvipListVO vo) throws Exception;
	public void insCvipFrame(Map<String, Object> cvip) throws Exception;
	public List<CvipFrameVO> selectCvipFrameModifyView(Map<String, Object> cvip) throws Exception;
	public void uptCvipFrame(Map<String, Object> cvip) throws Exception;
	public void delCvipFrame(Map<String, Object> cvip) throws Exception;
	public void delCvipTypeGrp(Map<String, Object> cvip) throws Exception;
	public void delCvipFrameMemberGrp(Map<String, Object> cvip) throws Exception;
	public List<CvipFrameVO> selectCvipFrameExcel(CvipListVO vo) throws Exception;
	
	public List<CvipFrameMembVO> selectCvipFrameMember(CvipListVO vo) throws Exception;
	public int selectCvipFrameMemberCnt(CvipListVO vo) throws Exception;
	public void insCvipFrameMember(Map<String, Object> cvip) throws Exception;
	public void uptCvipFrameMemberCheck(Map<String, Object> cvip) throws Exception;
	public List<CvipFrameMembVO> selectCvipFrameMemberModifyView(Map<String, Object> cvip) throws Exception;
	public void uptCvipFrameMember(Map<String, Object> cvip) throws Exception;
	public void delCvipFrameMember(Map<String, Object> cvip) throws Exception;
	public int selectCvipFrameMemberChkCnt(Map<String, Object> vo) throws Exception;
	
	public List<CvipTypeVO> selectCvipType(CvipListVO vo) throws Exception;
	public int selectCvipTypeCnt(CvipListVO vo) throws Exception;
	public void insCvipType(Map<String, Object> cvip) throws Exception;
	public List<CvipTypeVO> selectCvipTypeModifyView(Map<String, Object> cvip) throws Exception;
	public void uptCvipType(Map<String, Object> cvip) throws Exception;
	public void delCvipType(Map<String, Object> cvip) throws Exception;
	public void delCvipTypeMemberGrp(Map<String, Object> cvip) throws Exception;

	public List<CvipTypeMembVO> selectCvipTypeMember(CvipListVO vo) throws Exception;
	public int selectCvipTypeMemberCnt(CvipListVO vo) throws Exception;
	public void insCvipTypeMember(Map<String, Object> cvip) throws Exception;
	public void uptCvipTypeMemberHCheck(Map<String, Object> cvip) throws Exception;
	public void uptCvipTypeMemberBCheck(Map<String, Object> cvip) throws Exception;
	public List<CvipTypeMembVO> selectCvipTypeMemberModifyView(Map<String, Object> cvip) throws Exception;
	public void uptCvipTypeMember(Map<String, Object> cvip) throws Exception;
	public void delCvipTypeMember(Map<String, Object> cvip) throws Exception;
	public int selectCvipTypeMemberHChkCnt(Map<String, Object> vo) throws Exception;
	public int selectCvipTypeMemberBChkCnt(Map<String, Object> vo) throws Exception;
	
	public void syncCvip(String table_name) throws Exception;
	
	public int selectCvipFrameMemberHeadCnt(Map<String, Object> vo) throws Exception;
	public void uptCvipFrameHeadSize(CvipFrameVO vo) throws Exception;
	
	public int selectCvipTypeMemberHeadBodyCnt(Map<String, Object> vo) throws Exception;
	public void uptCvipTypeHeadSize(CvipTypeVO vo) throws Exception;
	public void uptCvipTypeBodySize(CvipTypeVO vo) throws Exception;
}
