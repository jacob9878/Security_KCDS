package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("ProtocolVersionVO")
public class ProtocolVersionVO {
	private int version_idx;
	private String protocol;
	private String version;
	private int common_options;
	private String common_options_text;
	private int detail_options ;
	private String detail_options_text ;
	private int policyUsed ;
	private String ins_date;
	private String upd_date;
}
