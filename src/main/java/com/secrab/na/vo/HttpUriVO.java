package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("HttpUriVO")
public class HttpUriVO {
	private int idx;
	private int version_idx;
	private String filter_type;
	private String filter_value;
	private String note;
	private String ins_date;
	private String upd_date;
}
