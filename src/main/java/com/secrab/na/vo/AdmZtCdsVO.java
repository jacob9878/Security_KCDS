package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("AdmZtCdsVO")
public class AdmZtCdsVO {
	
	private int idx;
	private String user_id;
	private String pswd;
	private String user_name;
	private String machin_id;
	private String otp_key;
	private String otp_qr;
	private int fail_cnt;
	private String ins_date;
	private String upd_date;
	
	private List<MenuListVO> userMenuList;
	private String pswd_before;
	private int pswd_len;
	private String browser;
	private String msg;
}
