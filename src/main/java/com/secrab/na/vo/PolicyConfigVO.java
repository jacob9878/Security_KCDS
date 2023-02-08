package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("PolicyConfigVO")
public class PolicyConfigVO {
	int policy_no;
	String conf_key;
	String conf_value;
	String conf_name;
	int use_yn;
	String note;
	String ins_date;
	String upd_date;
	
	int idx;
	
	String policy_name;
}
