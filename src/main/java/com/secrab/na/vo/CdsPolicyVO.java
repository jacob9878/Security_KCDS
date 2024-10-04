package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("CdsPolicyVO")
public class CdsPolicyVO {
	
	private int idx;
	private int enabled;
	private int connection_dir;
	private String label;
	private int permission;
	private int src_protocol;
	private String src_protocol_name;
	private String src_ip;
	private int src_options;
	private String proxy_ip;
	private String proxy_port;
	private int dst_protocol;
	private String dst_protocol_name;
	private String dst_ip;
	private int dst_port;
	private int dst_options;
	private int log_mask;
	
	private String multicast_ip;
}
