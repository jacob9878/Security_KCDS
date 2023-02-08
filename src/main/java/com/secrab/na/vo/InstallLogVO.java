package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("InstallLogVO")
public class InstallLogVO {
	private String level;
	private String type;
	private String msg;
	private String ins_date;
}
