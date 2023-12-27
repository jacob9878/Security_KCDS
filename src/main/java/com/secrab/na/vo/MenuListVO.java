package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("MenuListVO")
public class MenuListVO {
	private List<MenuVO> menuList;
	//private String filterLanguage;
	
	private int selectMenuDiv;
	private String selectMenuCode;
	private String selectMenuName;
	private int selectMenuUse;
	private int selectMenuLevel;
	private String selectMenuTop;
	private String selectMessageCode;
	
	private List<MenuVO> mainMenu;
	private List<MenuVO> subMenu;

	/* 현재 페이지 */
	private int page = 1;
	/* 한페이지에 보여줄 목록수 */
	private int listCount = 10;
	/* 리스트 총 개수 */
	private int count = 0;
	/* 페이지 총 개수 */
	private int pages = 0;
	/* 현재 페이지 시작점 */
	private int pageIndex = 0;
}
