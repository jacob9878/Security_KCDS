package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("DomainVO")
public class DomainVO {
	private int idx;
	private int version_idx;
	private int division;
	private String divisionText;
	private int verifie_type;
	private String verifieText;
	private String domain;
	private int blocked;
	private String ins_date;

}
