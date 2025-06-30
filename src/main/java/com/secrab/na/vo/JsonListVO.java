package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("JsonListVO")
public class JsonListVO {
	private List<JsonVO> uriList;
	private List<JsonVO> schemaList;
	
	/* JSON URI '전체'로 등록 시 정보 */
	private int version_idx = 0;		/* 프로토콜 버전  */
	private int uri_key = 0;			/* uri_key */
	private String uri = "";			/* URI 내용 */ 
	private String note = "";			/* 비고 */ 
	private int uriFlag = 0;
	private int selectUriIdx = -1;
	private int selectSchemaIdx = -1;
	
	private int uriCount;
	private int schemaCount;
	
}
