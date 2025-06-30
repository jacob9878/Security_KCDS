package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("JsonVO")			
public class JsonVO {
	//common
	private int uri_key;
	private int version_idx;
	private String ins_date; 	
	private String upd_date; 
	//uri
	private String uri;
	private String note;
	//schema
	private int idx;
	private String json_path;
	private String match_value;
	private String schema;
	private int use_yn;
}
