package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("CommandListVO")
public class CommandListVO {
	private List<CommandVO> commandList;
	private List<CommandVO> filterCommandList;
	
	private int version_idx;
	
	private String selectCommand;
	private String selectFilterCommand;
	private String selectDeletable;
	private int selectCommandIdx;
	private int selectFilterCommandIdx;
	
	/* 현재 페이지 */
	private int page = 1;
	/* 한페이지에 보여줄 목록수 */
	private int listCount = 20;
	/* command 리스트 총 개수 */
	private int commandCount = 0;
	/* filter_command 리스트 총 개수 */
	private int filterCommandCount = 0;
	/* 페이지 총 개수 */
	private int pages = 0;
	/* 현재 페이지 시작점 */
	private int pageIndex = 0;
}
