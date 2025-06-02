package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("SnatIpListVO")
public class SnatIpListVO {
	private List<SnatIpVO> snatIpList;
	private int selectSnatIpLocation;
	private int selectSnatIpEnable;
	private String inputSourceIp;
	private String inputNATIp;
	private String inputName;
	private Boolean syncTag;
	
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
	
	private List<SnatIpVO> naSnatIpList;
	private int selectNaSnatIpLocation;
	private int selectNaSnatIpEnable;
	private String inputNaSourceIp;
	private String inputNaNATIp;
	private String inputNaName;
	
	
	/* NA 현재 페이지 */
	private int naPage = 1;
	/* NA 한페이지에 보여줄 목록수 */
	private int naListCount = 10;
	/* NA 리스트 총 개수 */
	private int naCount = 0;
	/* NA 페이지 총 개수 */
	private int naPages = 0;
	/* NA 현재 페이지 시작점 */
	private int naPageIndex = 0;
	
	private String naSnatIpTab = "";
	
	private List<SnatIpVO> cdsSnatIpList;
	//private String filterLanguage;
	
	private int selectCdsSnatIpLocation;
	private int selectCdsSnatIpEnable;
	private String inputCdsSourceIp;
	private String inputCdsNATIp;
	private String inputCdsName;
	
	/* CDS 현재 페이지 */
	private int cdsPage = 1;
	/* CDS 한페이지에 보여줄 목록수 */
	private int cdsListCount = 10;
	/* CDS 리스트 총 개수 */
	private int cdsCount = 0;
	/* CDS 페이지 총 개수 */
	private int cdsPages = 0;
	/* CDS 현재 페이지 시작점 */
	private int cdsPageIndex = 0;
	
	private String cdsSnatIpTab = "";

}
