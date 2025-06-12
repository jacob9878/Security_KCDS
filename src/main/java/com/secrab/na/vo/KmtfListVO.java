package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("KmtfListVO")
public class KmtfListVO {
	private List<KmtfVO> kmtfList;	
	private int version_idx = -1; 	/* 기존에 선택한 프로토콜 버전 유지 위함 (-1 : '선택' 기본 값) */
	private String protocol_version = "";
	private String selectMid;
	
	/* 현재 페이지 */
	private int page = 1;
	/* 한페이지에 보여줄 목록수 */
	private int listCount = 10;
	/* 리스트 총 개수 */
	private int count = 0;
	/* 페이지 총 개수 */
	private int pages = 0;
	/* 현재 페이지 시작점 */
	private int pageIndex = 0;
}
