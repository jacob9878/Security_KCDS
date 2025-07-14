package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("PolicyListVO")
public class PolicyListVO {
	private List<PolicyVO> policyList;
	private List<PolicyVO> naPolicyList;
	private List<PolicyVO> cdsPolicyList;
	private List<CodeVO> srcOptions;
	private List<CodeVO> dstOptions;
	private List<CodeVO> l4ProtocolList;
	private List<CodeVO> l7ProtocolList;
	private List<CodeVO> srcProtocolList;
	private List<CodeVO> dstProtocolList;
	private List<CodeVO> logList;
	//private String filterLanguage;
	
	private String selectPolicyName;
	private int selectPolicyDirect;
	//private int selectPolicyStatus = -1;
	private int selectPolicyUse = -1;
	private String selectPolicySrcIp;
	private String selectPolicySrcPort;
	private String selectPolicyDstIp;
	private String selectPolicyDstPort;
	private String selectL4Protocol;
	private String selectL7Protocol;
	private String selectSrcProtocol;
	private String selectDstProtocol;
	
	private String tabId;
	private Boolean syncTag;
	private Boolean exportTag=false;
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
	
	/* 현재 페이지 */
	private int naPage = 1;
	/* 한페이지에 보여줄 목록수 */
	private int naListCount = 10;
	/* 리스트 총 개수 */
	private int naCount = 0;
	/* 페이지 총 개수 */
	private int naPages = 0;
	/* 현재 페이지 시작점 */
	private int naPageIndex = 0;
	
	/* 현재 페이지 */
	private int cdsPage = 1;
	/* 한페이지에 보여줄 목록수 */
	private int cdsListCount = 10;
	/* 리스트 총 개수 */
	private int cdsCount = 0;
	/* 페이지 총 개수 */
	private int cdsPages = 0;
	/* 현재 페이지 시작점 */
	private int cdsPageIndex = 0;
}
