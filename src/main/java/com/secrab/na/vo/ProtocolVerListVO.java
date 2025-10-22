package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("ProtocolVerListVO")
public class ProtocolVerListVO {
	private List<ProtocolVersionVO> protocolVerList;
	private List<CodeVO> l4ProtocolCodeList;
	private List<CodeVO> l7ProtocolCodeList;
	private List<CodeVO> commonOptions;
	private List<CodeVO> detailOptions;
	//private String filterLanguage;
	
	private String selectL4Protocol;
	private String selectL7Protocol;
	private String selectProtocolVer;
	private Boolean syncTag;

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
	
	private String protocol_version = "";
}
