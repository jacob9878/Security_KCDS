package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Builder
@Alias("DBBackupListVO")
public class DBBackupListVO {
	private int level;
	private int node;
	private int location;
	private int type;
	private int code;
	private String message;
	private String table;
	private String timestamp;
}
