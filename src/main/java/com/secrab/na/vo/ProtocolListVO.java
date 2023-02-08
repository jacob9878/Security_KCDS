package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("ProtocolListVO")
public class ProtocolListVO {
	private List<RawsTypeVO> protocolList;
	private List<RawsMemberVO> protocolHeaderList;
	private List<RawsMemberVO> protocolBodyList;
	//private String filterLanguage;
	
	/* 리스트 총 개수 */
	private int count = 0;
	private int count2 = 0;
	private int count3 = 0;
	
	private int version_idx = 0;
	private int type_idx = 0;
	private String type = "";
	private String protocol_version = "";
}
