package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("HttpListVO")
public class HttpListVO {
	private List<HttpMimeVO> httpMimeList;
	private List<HttpUriVO> httpUriList;
	private List<HttpConfigVO> httpConfigList;
	//private String filterLanguage;
	
	/* 리스트 총 개수 */
	private int mimeCount = 0;
	private int uriCount = 0;
	private int configCount = 0;
	
	private int version_idx = 0;
	private String protocol_version = "";
	private String protocol = "";
	
	/* 현재 페이지 */
	private int page = 1;
	/* 페이지 총 개수 */
	private int pages = 0;
	/* 현재 페이지 시작점 */
	private int pageIndex = 0;
}
