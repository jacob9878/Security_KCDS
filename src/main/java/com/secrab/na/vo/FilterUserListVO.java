package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("FilterUserListVO")
public class FilterUserListVO {
	private List<FilterUserVO> filterUserList;
	private int version_idx = -1;
	
	/* 리스트 총 개수 */
	private int count = 0;
	
}
