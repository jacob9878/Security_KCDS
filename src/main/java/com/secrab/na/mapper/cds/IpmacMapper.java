package com.secrab.na.mapper.cds;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.IpmacListVO;
import com.secrab.na.vo.IpmacVO;


@Repository("com.secrab.na.mapper.cds.IpmacMapper")
public interface IpmacMapper {
	public List<IpmacVO> selectIpmac(IpmacListVO vo) throws Exception;
	public int selectIpmacCnt(IpmacListVO vo) throws Exception;
	public void insIpmac(Map<String, Object> ipmac) throws Exception;
	public List<IpmacVO> selectIpmacModifyView(Map<String, Object> ipmac) throws Exception;
	public void uptIpmac(Map<String, Object> ipmac) throws Exception;
	public void delIpmac(Map<String, Object> ipmac) throws Exception;
	public List<IpmacVO> selectIpmacxcel(IpmacListVO vo) throws Exception;
	
	public void insUpdIpmac(Map<String, Object> ipMac) throws Exception;
	public int selectMaxIdx()throws Exception;
}
