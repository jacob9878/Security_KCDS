package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("NaConfigProxyListVO")
public class NaConfigProxyListVO {
	private List<NaConfigProxyVO> proxyConfigList;
	//private String filterLanguage;
	
	private String inputProxyConfigKey;
	private int selectNaProxyLocation;
	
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
	
	private int errCode = 0;
	private String naProxyConfigTab = "";
}
