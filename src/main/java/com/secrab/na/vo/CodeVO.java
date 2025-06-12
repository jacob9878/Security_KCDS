package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("CodeVO")
public class CodeVO {

	String grp;
	String grp_name;
	int use_yn;
	String key_code;
	String msg_code;
	int sort;
	String note;
	String kor;
	String eng;
	String ins_date;
	String upd_date;
}
