package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import com.secrab.na.vo.CodeVO;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("ProxyListVO")
public class ProxyListVO {
	private List<ConfigProxyVO> proxyList;
	private List<CodeVO> logMaskList;
	//private String filterLanguage;
	
	private int selectProxyLocation = 0;
	private String selectProxyName;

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
}
