package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("CdsPolicyListVO")
public class CdsPolicyListVO {
	private List<CdsPolicyVO> cdsPolicyList;
	private List<CodeVO> srcProtocolList;
	private List<CodeVO> srcOptionsList;
	private List<CodeVO> dstProtocolList;
	private List<CodeVO> dstOptionsList;
	private List<CodeVO> logMaskList;
	//private String filterLanguage;
	
	private String selectCdsPolicyName;
	private int selectCdsPolicyAllow;
	private String selectCdsPolicySrcIp;
	private String selectCdsPolicyDestIp;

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
	
	private int errCode = 0;
	private String tabId = "";
}
