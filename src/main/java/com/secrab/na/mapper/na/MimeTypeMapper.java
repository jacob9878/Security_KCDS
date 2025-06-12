package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.MimeTypeListVO;
import com.secrab.na.vo.MimeTypeVO;


@Repository("com.secrab.na.mapper.na.MimeTypeMapper")
public interface MimeTypeMapper {
	public List<MimeTypeVO> selectMimeType(MimeTypeListVO vo) throws Exception;
	public int selectMimeTypeCnt(MimeTypeListVO vo) throws Exception;
	public void insMimeType(Map<String, Object> mimeType);
	public void updMimeType(Map<String, Object> mimeType);
	public void delMimeType(Map<String, Object> mimeType);
}
