package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("ConfigProxyVO")
public class ConfigProxyVO {
	
	private int idx;
	private int location;
	private String name;
	private String value;
	private String filter;
	private String description;
	private String upd_date;
	
	/* na에서 따로 사용 */
	private String pkey;
	private String note;
}
