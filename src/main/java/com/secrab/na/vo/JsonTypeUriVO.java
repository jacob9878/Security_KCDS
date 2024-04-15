package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("JsonTypeUriVO")			
public class JsonTypeUriVO {
	private int uri_key;
	private int version_idx;
	private String uri;
	private String note;
	private String ins_date; 	
	private String upd_date; 
}
