package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("AdmUserVO")
public class AdmUserVO {
	
	private int idx;
	private String id;
	private String id2;
	private String pswd;
	private String name;
	private int level;
	private String dept;
	private String hp;
	private String tel;
	private String mail;
	private int use_yn;
	private String last_login;
	private int fail_cnt;
	private String lock_date;
	private String ins_date;
	private String upd_date;
	private String ip;
	private String version;
	private int adm_history;
	private String version2; //na-guard 버전 (서버)
	
	private List<MenuListVO> userMenuList;
	private String pswd_before;
	private String ip2;
	private int pswd_len;
	private String browser;
	
	private int del_cnt; //삭제 개수
	
	private String na_proxy_h_ver;
	private String na_proxy_n_ver;
	private String proxy_h_ver;
	private String proxy_n_ver;
	
	private String scm_h_ver;
	private String scm_n_ver;
	
	private String vaccine;
	private String vaccine_db;
	private String na_vaccine;
	private String na_vaccine_db;
	
	private int na_pairmode;
	private int language;
}
