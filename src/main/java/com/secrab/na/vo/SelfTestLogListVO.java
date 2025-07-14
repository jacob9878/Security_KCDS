package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("SelfTestLogListVO")
public class SelfTestLogListVO {
	private List<SelfTestLogVO> selfTestLogList;
	//private String filterLanguage;
	
	
	private int selectSelfTestLogServer = 2;
	private int selectSelfTestLogLocation = -1;
	private int selectSelfTestLogReq = -1;
	private int selectSelfTestLogStatus = -1;
	private String selectSelfTestLogDate;
	private String filterStartDate;
	private String filterEndDate;
	
	private int selectHideBtn;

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
}
