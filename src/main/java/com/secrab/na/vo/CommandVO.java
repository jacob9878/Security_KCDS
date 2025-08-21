package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("CommandVO")
public class CommandVO {
	int idx;
	String command; //명령어
	String options; //명령어 옵션
	int deletable; //명령어 삭제 가능여부(0:불가, 1:가능)
	
	int division; // 구분자
	int version_idx;
	int blocked; // 차단 여부
	String ins_date;
}
