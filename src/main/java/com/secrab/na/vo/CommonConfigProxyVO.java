package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("CommonConfigProxyVO")
public class CommonConfigProxyVO {
	
	private int idx;
	private int location;
	private String pkey;
	private String value;
	private String filter;
	private String note;
	private String upd_date;
	
}
