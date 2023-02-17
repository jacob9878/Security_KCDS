package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Getter @Setter
@ToString
@Builder
@Alias("IntegrityLogVO")
public class IntegrityLogVO {
	private int level;
	private int node;
	private int location;
	private int type;
	private int code;
	private String message;
	private String filename;
	private String timestamp;
	
	private int server;
}
