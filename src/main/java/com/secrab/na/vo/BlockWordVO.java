package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("BlockWordVO")
public class BlockWordVO {
	int idx;
	int version_idx; 
	int division;
	String divisionText; 
	int verifie_type;
	String verifieText;
	String word ; 
	String ins_date;
}
