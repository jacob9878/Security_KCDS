package com.secrab.na.vo;

import java.sql.Date;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("FilterUserVO")
public class FilterUserVO {
	int idx;
	int version_idx; 
	int division; 
	String user; 
	Date start_date;
	Date end_date;
	int blocked;
	String ins_date;
}
