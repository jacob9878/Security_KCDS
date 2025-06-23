package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("DomainListVO")
public class DomainListVO {
	// 옵션 가져오기
	private List<CodeVO> divisionOptions;
	private List<CodeVO> verifieTypeOptions;
	
	private List<DomainVO> domainList;
	private int domainCount;
	private int urlUsed=0; //0:unused, 1: used
	private String selectDomain;
	private int version_idx = 0;
	private String protocol_version = "";
	private String protocol = "";
	
	//uri
	private int selectDomainIdx=0;
	private String selectUri;
	private List<UriVO> uriList;
	private int uriCount;
}
