package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("BlockWordListVO")
public class BlockWordListVO {
	// 옵션 가져오기
	private List<CodeVO> divisionOptions;
	private List<CodeVO> verifieTypeOptions;
	private List<BlockWordVO> blockWordList;	
	private int version_idx = -1;
	private String selectBlockWord;
	
	/* 리스트 총 개수 */
	private int count = 0;
	
}
