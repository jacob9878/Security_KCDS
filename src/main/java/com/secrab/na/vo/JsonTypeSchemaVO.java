package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("JsonTypeSchemaVO")
public class JsonTypeSchemaVO {
	private String idx;
	private String schema_version_idx;
	private String json_path;
	private String match_value;
	private String schema;
	private int uri_key;
	private String uri;
	private String note;
	private String ins_date; 	
	private String upd_date;
	private int use_yn;
}
