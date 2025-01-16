package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("PolicyVO")
public class PolicyVO {
	
	private int policy_no;
	private int direct;
	private int demand;
	private int status;
	private String name;
	private int use_yn;
	private String s_ip;
	private String b_ip;
	private String b_port;
	private String d_ip;
	private String d_port;
	private String proxy_ip;
	private String proxy_port;
	private int log_mode;
	private String ins_date;
	private String upd_date;
	private int flow_in;
	private int flow_out;
	private String process;
	private String protocol; //add
	
	private String flow_in_ver;
	private String flow_out_ver;
	private String flow_in_protocol;
	private String flow_out_protocol;
}
