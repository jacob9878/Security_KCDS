package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.SignificantArchiveListVO;
import com.secrab.na.vo.SignificantArchiveVO;


@Repository("com.secrab.na.mapper.na.SignificantArchiveMapper")
public interface SignificantArchiveMapper {
	public List<SignificantArchiveVO> selectSignificantArchive(SignificantArchiveListVO vo) throws Exception;
	public int selectSignificantArchiveCnt(SignificantArchiveListVO vo) throws Exception;
	public void insSignificantArchive(Map<String, Object> mimeType);
	public void updSignificantArchive(Map<String, Object> mimeType);
	public void delSignificantArchive(Map<String, Object> mimeType);
}
