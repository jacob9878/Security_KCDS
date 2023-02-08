package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("RawsTypeVO")
public class RawsTypeVO {
	private int type_idx;
	private int version_idx;
	private int len_col_no;
	private int type_col_no;
	private String type_value;
	private int header_size;
	private int body_size;
	private String ins_date;
	private String upd_date;
}
