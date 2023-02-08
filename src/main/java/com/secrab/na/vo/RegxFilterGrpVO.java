package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("RegxFilterGrpVO")
public class RegxFilterGrpVO {
	private int grp_key;
	private String grp_name;
	private String regx_all;
	private int use_yn;
	private String ins_date;
	private String upd_date;
}
