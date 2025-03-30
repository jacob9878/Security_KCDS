package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("CdsSnatIpListVO")
public class CdsSnatIpListVO {
	private List<CdsSnatIpVO> cdsSnatIpList;
	//private String filterLanguage;
	
	private int selectCdsSnatIpLocation;
	private int selectCdsSnatIpEnable;
	private String inputCdsSourceIp;
	private String inputCdsNATIp;
	private String inputCdsName;
	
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
	
	private String cdsSnatIpTab = "";
}
