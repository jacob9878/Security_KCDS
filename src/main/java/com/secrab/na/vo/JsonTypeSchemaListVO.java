package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("JsonTypeSchemaListVO")
public class JsonTypeSchemaListVO {
	private List<JsonTypeSchemaVO> jsonTypeSchemaList;	
	
	/* 현재 페이지 */
	private int schemaPage = 1;
	/* 한페이지에 보여줄 목록수 */
	private int listCount = 10;
	/* 리스트 총 개수 */
	private int count = 0;
	/* 페이지 총 개수 */
	private int schemaPages = 0;
	/* 현재 페이지 시작점 */
	private int schemaPageIndex = 0;
	
	/* 프로토콜 버전 */
	private String protocol_version = "";
	private int schema_version_idx = -1;
	
	/* 탭초기화 막기 */
	private String jsonSchemaTab = "";
	
	/* 프로토콜 버전 초기화 막기*/
	private int selectedVersion = -1;
	
	private String jsonProtocol = "";
	
	private int flag = 0;

}
