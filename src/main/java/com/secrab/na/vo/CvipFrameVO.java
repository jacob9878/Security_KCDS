package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("CvipFrameVO")
public class CvipFrameVO {
	private int frame_idx;
	private int version_idx;
	private int len_col_no;
	private int type_col_no;
	private int cnt_col_no;
	private int frame_head_size;
	private int frame_memb_check;
	private int typeh_memb_check;
	private int typeb_memb_check;
	private int minus_len;
	private String ins_date;
	private String upd_date;
}
