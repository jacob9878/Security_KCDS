package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("IpPoolVO")
public class IpPoolVO {
	
	private int idx;
	private String ip_1;
	private String ip_2;
	private String ip_3;
	private String ip_4;
	private String dst_ip;
	private String active;
	private String note;
	private String change_date;
	private String ins_date;
	private String upd_date;
	private String msg;
	}
