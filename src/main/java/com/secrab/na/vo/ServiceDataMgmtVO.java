package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("ServiceDataMgmtVO")
public class ServiceDataMgmtVO {
	private String service_server;
	private String service_name;
	private String service_info;
	private String service_domain;
}
