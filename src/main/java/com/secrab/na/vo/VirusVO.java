package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("VirusVO")
public class VirusVO {
	private int idx;
	private String name;
	private int use_yn;
	private String ip;
	private int port;
	private String url;
	private String id;
	private String pswd;
	private String ins_date;
	private String upd_date;
}
