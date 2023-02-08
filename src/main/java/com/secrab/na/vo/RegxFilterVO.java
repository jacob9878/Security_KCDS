package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("RegxFilterVO")
public class RegxFilterVO {
	private int idx;
	private int grp_key;
	private String regx;
	private int use_yn;
	private int allow;
	private String note;
	private String ins_date;
	private String upd_date;
}
