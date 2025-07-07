package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Getter @Setter
@ToString
@Builder
@Alias("SecurityLogVO")
public class SecurityLogVO {
	private int level;
	private int node;
	private int location;
	private int type;
	private int code;
	private String message;
	private int permission;
	private int src_protocol;
	private String src_ip;
	private int proxy_port;
	private int dst_protocol;
	private String dst_ip;
	private int dst_port;
	private long tx_bytes;
	private long rx_bytes;
	private String timestamp;
	
	//24.10.04
	private int session_id;
	
	private int server;
}