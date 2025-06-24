package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("MethodListVO")
public class MethodListVO {
	// 옵션 가져오기
	private List<CodeVO> divisionOptions;
	private List<MethodVO> methodList;
	private int version_idx = -1;
	
	/* 리스트 총 개수 */
	private int count = 0;
	
}
