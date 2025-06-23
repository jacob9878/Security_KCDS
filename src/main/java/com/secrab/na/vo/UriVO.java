package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("UriVO")
public class UriVO {
	private int idx;
	private int domain_idx;
	private int division;
	private String divisionText;
	private int verifie_type;
	private String verifieText;
	private String uri;
	private int blocked;
	private String ins_date;

}
