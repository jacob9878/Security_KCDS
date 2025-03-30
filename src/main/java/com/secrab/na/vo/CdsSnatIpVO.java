package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("CdsSnatIpVO")
public class CdsSnatIpVO {
	private int idx;
	private int enabled;
	private int location;
	private String label;
	private String org_ip;
	private String nat_ip;
	
}
