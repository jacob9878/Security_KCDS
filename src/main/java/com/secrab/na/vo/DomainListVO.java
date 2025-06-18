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
	private List<DomainVO> domainList;
	private int domainCount;
	
	private String selectDomain;
	
	private int version_idx = 0;
	private String protocol_version = "";
	private String protocol = "";
}
