package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.IpPoolListVO;
import com.secrab.na.vo.IpPoolVO;

@Repository("com.secrab.na.mapper.na.IpPoolMapper")
public interface IpPoolMapper {
	public int selectIpPoolCnt(IpPoolListVO vo) throws Exception;
	public List<IpPoolVO> selectIpPool(IpPoolListVO vo) throws Exception;
	public List<IpPoolVO> selectIpPoolModifyView(Map<String, Object> vo) throws Exception;
	public void insIpPool(IpPoolVO vo);
	public void updIpPool(IpPoolVO vo);
	public void delIpPool(IpPoolVO vo);
}
