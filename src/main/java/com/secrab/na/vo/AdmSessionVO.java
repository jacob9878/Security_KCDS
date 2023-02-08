package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("AdmSessionVO")
public class AdmSessionVO {
	private String adm_id;
	private String adm_ip;
	private String adm_session_id;
	private String upd_date;
	
	private String adm_browser;
}
