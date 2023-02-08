package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("CvipTypeMembVO")
public class CvipTypeMembVO {
	private int member_idx;
	private int type_idx;
	private int col_kind;
	private int col_no;
	private String col_name;
	private int col_type;
	private int col_len;
	private int valid_type;
	private String valid_value;
	private int regx_grp_key;
	private int allow;
	private int endian;
	private String note;
	private String ins_date;
	private String upd_date;
}
