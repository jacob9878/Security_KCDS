package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("AdmActionLogVO")
public class AdmActionLogVO {
	int idx;
	String adm_id;
	String adm_ip;
	String code;
	String msg;
	String ins_date;
	String ins_date2;
	
	public AdmActionLogVO() {
	}
	
	/**
	 * 
	 * @param adm_id
	 * @param adm_ip
	 * @param code
	 * @param msg
	 */
	public AdmActionLogVO( String adm_id, String adm_ip, String code, String msg) {
		this.adm_id = adm_id;
		this.adm_ip = adm_ip;
		this.code = code;
		this.msg = msg;
	}
}
