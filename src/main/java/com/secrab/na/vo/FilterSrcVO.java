package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("FilterSrcVO")
public class FilterSrcVO {
	
	private int idx;
	private int policy_no;
	private int direct;
	private String s_ip;
	private String s_mac;
	private String memo;
	private int use_yn;
	private String ins_date;
	private String upd_date;
}
