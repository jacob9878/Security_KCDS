package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("ResCodeListVO")
public class ResCodeListVO {
	// 옵션 가져오기
	private List<CodeVO> divisionOptions;
	private List<CodeVO> verifieTypeOptions;
	private List<CodeVO> resCodeOptions;
	private List<ResCodeVO> resCodeList;
	private int version_idx = -1;
	
	/* 리스트 총 개수 */
	private int count = 0;
	
}
