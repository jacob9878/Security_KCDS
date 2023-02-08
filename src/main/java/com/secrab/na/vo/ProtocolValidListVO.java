package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("ProtocolValidListVO")
public class ProtocolValidListVO {
	private List<RegxFilterGrpVO> protocolValidGrpList;
	private List<RegxFilterVO> protocolValidList;
	//private String filterLanguage;
	
	private String selectProtocolGrpName;
	private int selectProtocolValidGrpUse;
	private int selectProtocolValidGrpStatus;
	private int selectProtocolValidUse;
	private int selectProtocolValidStatus;

	/* 리스트 총 개수 */
	private int count = 0;
	private int count2 = 0;
	
	private int grp_key = 0;
}
