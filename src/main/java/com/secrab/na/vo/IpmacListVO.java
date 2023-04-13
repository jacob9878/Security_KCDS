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
	//private String filterLanguage;
	
	private int selectIpmacAllow = 0;
	private String selectIpmacIp;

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
	
	private String ipmacTab = "";
}
