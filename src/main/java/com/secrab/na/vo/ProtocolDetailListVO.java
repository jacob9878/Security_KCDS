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
	private List<CodeVO> protocolList;
	private List<ProtocolVersionVO> protocolVerList;
	private List<CodeVO> commonOptionList;
	private List<CodeVO> detailOptionList;
	private String selectProtocol;
	private int selectProtocolVer;
	private int selectTabIdx = 0;
}
