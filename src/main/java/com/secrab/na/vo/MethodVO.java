package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("MethodVO")
public class MethodVO {
	int idx;
	int version_idx; 
	int division;
	String divisionText; 
	String code;
	String ins_date;
	String key_code;
	String msg_code; 
	int blocked;
}
