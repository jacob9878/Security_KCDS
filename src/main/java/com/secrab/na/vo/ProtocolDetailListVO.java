package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("ProtocolDetailListVO")
public class ProtocolDetailListVO {
	private List<CodeVO> l4ProtocolCodeList;
	private List<CodeVO> l7ProtocolCodeList;
	private List<ProtocolVersionVO> protocolVerList;
	private List<CodeVO> commonOptionList;
	private List<CodeVO> detailOptionList;
	private String selectProtocol;
	private int selectProtocolVer;
	private String selectL4Protocol;
	private String selectL7Protocol;
	private int selectTabIdx = 0;
	private Boolean syncTag;
}
