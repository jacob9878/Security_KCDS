package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("ResContentVO")
public class ResContentVO {
	private int idx;
	private int division;
	private String content;
	private String ins_date;
}
