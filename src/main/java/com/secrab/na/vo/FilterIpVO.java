package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("FilterIpVO")
public class FilterIpVO {
	
	private int idx;
	private int policy_no;
	private String s_ip;
	private String s_prefix;
	private String s_port_min;
	private String s_port_max;
	private String s_nat_ip;
	private String s_nat_prefix;
	private String s_nat_port;
	private String d_ip;
	private String d_prefix;
	private String d_port;
	private String d_nat_ip;
	private String d_nat_prefix;
	private String d_nat_port;
	private int use_yn;
	private String ins_date;
	private String upd_date;
}
