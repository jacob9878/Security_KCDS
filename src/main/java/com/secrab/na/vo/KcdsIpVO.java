package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("KcdsIpVO")
public class KcdsIpVO {
	int mode;
	int direct;
	String server_type;
	String ip;
	String name;
	String ins_date;
	String upd_date;
}
