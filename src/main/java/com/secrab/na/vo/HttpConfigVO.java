package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("HttpConfigVO")
public class HttpConfigVO {
	private int idx;
	private int version_idx;
	private String conf_key;
	private String conf_value;
	private int use_yn;
	private String note;
	private String ins_date;
	private String upd_date;
}
