package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("IpmacListVO")
public class IpmacListVO {
	private List<IpmacVO> ipmacList;
	private List<IpmacVO> naIpmacList;
	private List<IpmacVO> cdsIpmacList;
	//private String filterLanguage;
	
	private int selectIpmacAllow = 0;
	private int selectIpmacUse = 0;
	private String selectIpmacIp;
	private String selectIpmacMAC;
	
	
	//common
	private int selectIpMacDomain=0;
	private int selectIpMacEnabled=-1;
	//na
	private int selectNaIpMacDomain=0;
	private int selectNaIpMacEnabled=-1;
	private String selectNaIpMacIp;
	private String selectNaIpMacMAC;
	
	//cds
	private int selectCdsIpMacDomain=0;
	private int selectCdsIpMacEnabled=-1;
	private String selectCdsIpMacIp;
	private String selectCdsIpMacMAC;
	
	private int idx;
	private String ipmacTab = "";
	private String ipMacTabId = "";
	private Boolean syncTag;

	/* 현재 페이지 */
	private int ipmacPage = 1;
	/* 한페이지에 보여줄 목록수 */
	private int ipmacListCount = 10;
	/* 리스트 총 개수 */
	private int ipmacCount = 0;
	/* 페이지 총 개수 */
	private int ipmacPages = 0;
	/* 현재 페이지 시작점 */
	private int ipmacPageIndex = 0;
	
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
}
