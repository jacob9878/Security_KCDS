package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("MimeTypeListVO")
public class MimeTypeListVO {
	private List<MimeTypeVO> mimeTypeList;
	
	private List<MimeTypeVO> filterMimeList;
	
	private int version_idx;
	
	private String selectGroupName;
	private String selectMime;
	private String selectMimeType;
	private String selectFilterMime;
	private String selectEditable;
	private int selectMimeIdx;
	private int selectfilterMimeIdx;

	/* 현재 페이지 */
	private int page = 1;
	/* 한페이지에 보여줄 목록수 */
	private int listCount = 20;
	/* mime 리스트 총 개수 */
	private int mimeCount = 0;
	/* filter mime 리스트 총 개수 */
	private int filterMimeCount = 0;
	/* 페이지 총 개수 */
	private int pages = 0;
	/* 현재 페이지 시작점 */
	private int pageIndex = 0;
}
