package com.secrab.na.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
public class MessagesVO {

	String code;
	String msg;
	int use_yn;
	String kor;
	String eng;
	String jp;
	String cn;
	String note;
	String ins_date;
	String upd_date;
}
