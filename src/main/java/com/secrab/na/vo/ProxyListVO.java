package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("ProxyListVO")
public class ProxyListVO {
	
	private List<ConfigProxyVO> proxyConfigList;
	private List<ConfigProxyVO> naProxyConfigList;
	private List<ConfigProxyVO> cdsProxyConfigList;
	private List<CodeVO> logMaskList;
	//private String filterLanguage;
	
	
	// na 검색창
	private String naInputProxyConfigKey;
	private int selectNaProxyLocation = 0;
	private String selectNaProxyName;
	
	// cds 검색창
	private String cdsInputProxyConfigKey;
	private int selectCdsProxyLocation = 0;
	private String selectCdsProxyName;
	
	// common 검색창
	private String inputProxyConfigKey;
	private int selectProxyLocation = 0;
	private String selectProxyName;
	private Boolean syncTag;
	
	/* 현재 common tab 페이지 */
	private int page = 1;
	/* 한페이지에 보여줄 common tab 목록수 */
	private int listCount = 10;
	/* common tab 리스트 총 개수 */
	private int count = 0;
	/* common tab 페이지 총 개수 */
	private int pages = 0;
	/* 현재 common tab 페이지 시작점 */
	private int pageIndex = 0;

	/* 현재 na tab 페이지 */
	private int naPage = 1;
	/* 한페이지에 보여줄 na tab 목록수 */
	private int naListCount = 10;
	/* na tab 리스트 총 개수 */
	private int naCount = 0;
	/* na tab 페이지 총 개수 */
	private int naPages = 0;
	/* 현재 na tab 페이지 시작점 */
	private int naPageIndex = 0;
	/* na tab */
	private String naProxyConfigTab = "";
	
	private int errCode = 0;
	
	/* 현재 na tab 페이지 */
	private int proxyPage = 1;
	/* 한페이지에 보여줄 cds tab 목록수 */
	private int proxyListCount = 10;
	/* cds tab 리스트 총 개수 */
	private int proxyCount = 0;
	/* cds tab 페이지 총 개수 */
	private int proxyPages = 0;
	/* 현재 cds tab 페이지 시작점 */
	private int proxyPageIndex = 0;
	/* cds tab */
	private String proxyTab = "";
}
