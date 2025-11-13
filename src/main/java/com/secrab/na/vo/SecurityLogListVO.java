package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("SecurityLogListVO")
public class SecurityLogListVO {
	private List<SecurityLogVO> securityLogList;
	private List<CodeVO> srcProtocolList;
	private List<CodeVO> dstProtocolList;
	private List<CodeVO> codeList;
	//private String filterLanguage;
	
	private int selectSecurityLogServer = 2;
	private int selectSecurityLogLocation = -1;
	private String selectSecurityLogType = "";
	private String selectSecurityLogSrcIp = "";
	private String selectSecurityLogSrcPort = "";
	private String selectSecurityLogDstIp = "";
	private String selectSecurityLogDstPort = "";
	private String selectSecurityLogDate;
	private String selectSecurityLogCodeType = "";
	private String selectSecurityLogCodeLte = "";
	private String selectSecurityLogCodeGte = "";
	private String securityLogLevel="1,8,16";
	private int selectDateFilter=0;
	
	//24.10.04
	private String selectSecurityLogSessionId;
	
	private String filterStartDate;
	private String filterEndDate;
	
	private String selectSecurityLogCode = "";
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
