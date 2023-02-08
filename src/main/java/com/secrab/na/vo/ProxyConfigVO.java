package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("ProxyConfigVO")
public class ProxyConfigVO {
	
	private String pkey;
	private String pkey_note;
	private String value;
	private String filter;
	private int use_yn;
	private String note;
	private String ins_date;
	private String upd_date;
	
	private int pswd_len;
	private String mail_user;
}
