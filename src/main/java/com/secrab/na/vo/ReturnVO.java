package com.secrab.na.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ReturnVO {
	String url;
	String code;
	String msg;
	String error;
	String id;
}
