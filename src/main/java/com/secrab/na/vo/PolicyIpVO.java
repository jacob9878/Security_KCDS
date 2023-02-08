package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("PolicyIpVO")
public class PolicyIpVO {
	private int idx;
	private String ip;
	private int direct;
	private int use_yn;
	private String ins_date;
	private String upd_date;
}
