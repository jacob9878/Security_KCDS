package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;
import com.secrab.na.vo.MimeTypeListVO;
import com.secrab.na.vo.MimeTypeVO;

@Repository("com.secrab.na.mapper.na.FilterMimeMapper")
public interface FilterMimeMapper {
	public List<MimeTypeVO> selectMimeTypeList(MimeTypeListVO vo) throws Exception;
	public List<MimeTypeVO> selectMimeTypeRegList(MimeTypeListVO vo) throws Exception;
	public int selectMimeTypeLCnt(MimeTypeListVO vo) throws Exception;
	public List<MimeTypeVO> selectFilterMime(MimeTypeListVO vo) throws Exception;
	public int selectFilterMimeCnt(MimeTypeListVO vo) throws Exception;
	public void insFilterMime(Map<String, Object> filterMime);
	public void updFilterMime(Map<String, Object> filterMime);
	public void delFilterMime(Map<String, Object> filterMime);
	public void delBothFilterMime(Map<String, Object> filterMime);
}
