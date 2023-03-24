package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.MenuListVO;
import com.secrab.na.vo.MenuVO;


@Repository("com.secrab.na.mapper.na.MenuMapper")
public interface MenuMapper {
	public List<MenuVO> selectMenu(MenuListVO vo) throws Exception;
	public int selectMenuCnt(MenuListVO vo) throws Exception;
	public void insMenu(Map<String, Object> menu) throws Exception;
	public List<MenuVO> selectMenuModifyView(Map<String, Object> menu) throws Exception;
	public void uptMenu(Map<String, Object> menu) throws Exception;
	public void delMenu(Map<String, Object> menu) throws Exception;
	public int chkMenuCode(Map<String, Object> menu) throws Exception;
	public int chkMsgCode(Map<String, Object> menu) throws Exception;
	
	public List<MenuVO> selectUserMenu(MenuVO subMenuVO) throws Exception;
	public int chkUserAuth(MenuVO subMenuVO) throws Exception;
}
