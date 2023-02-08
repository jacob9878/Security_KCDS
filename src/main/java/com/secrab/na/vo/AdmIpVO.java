package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("AdmIpVO")
public class AdmIpVO {
	private String adm_id;
	private String ip;
	private String ins_date;
	private String upd_date;
	
	private int level;
	private String note;
	private String ip2;
	private int idx;
}
