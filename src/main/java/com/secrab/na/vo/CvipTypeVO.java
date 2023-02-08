package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("CvipTypeVO")
public class CvipTypeVO {
	private int type_idx;
	private int frame_idx;
	private int len_col_no;
	private int type_col_no;
	private String type_value;
	private int head_size;
	private int head_repeat;
	private int body_size;
	private int body_repeat;
	private int minus_len;
	private String ins_date;
	private String upd_date;
}
