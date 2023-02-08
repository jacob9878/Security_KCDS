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
	private int use_yn;
	private String note;
	private String ins_date;
	private String upd_date;
}
