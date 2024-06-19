package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("JsonTypeUriListVO")
public class JsonTypeUriListVO {
	private List<JsonTypeUriVO> jsonTypeUriList;	
	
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
	
	/* 프로토콜 버전 초기화 막기*/
	private int uriselectedVersion = -1;
	
	/* JSON URI '전체'로 등록 시 정보 */
	private int version_idx = 0;		/* 프로토콜 버전  */
	private int uri_key = 0;			/* uri_key */
	private int selected_version_idx = -1; 	/* 기존에 선택한 프로토콜 버전 유지 위함 (-1 : '선택' 기본 값) */
	private String uri = "";			/* URI 내용 */ 
	private String note = "";			/* 비고 */ 
	private int uriFlag = 0;
}
