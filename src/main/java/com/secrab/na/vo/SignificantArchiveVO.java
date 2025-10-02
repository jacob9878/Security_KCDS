package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("SignificantArchiveVO")
public class SignificantArchiveVO {
	int idx;
	String significant;
	int enabled; 
	int editable;
	String ins_date;
}
