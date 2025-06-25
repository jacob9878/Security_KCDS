package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("MimeTypeVO")
public class MimeTypeVO {
	int idx;
	String grp_name; //메뉴 코드
	String mime; //메시지 코드
	int editable; //권한
	int division;
	int mime_idx;
	int blocked;
	String ins_date;
}
