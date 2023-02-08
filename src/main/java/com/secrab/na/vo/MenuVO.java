package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("MenuVO")
public class MenuVO {
	int menu_idx;
	int sort; //정렬
	int menu_div; //메뉴 구분
	String menu_code; //메뉴 코드
	String msg_code; //메시지 코드
	int use_yn;
	String url; 
	int level; //권한
	String note; //비고
	String ins_date;
	String upd_date;
	String menu_top;
	
	String menu_name; //메뉴 명
}
