package com.secrab.na.mapper;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AntivirusListVO;
import com.secrab.na.vo.VirusVO;


@Repository("com.secrab.na.mapper.AntivirusMapper")
public interface AntivirusMapper {
	public List<VirusVO> selectAntivirus(AntivirusListVO vo) throws Exception;
	public int selectAntivirusCnt(AntivirusListVO vo) throws Exception;
	public void insAntivirus(Map<String, Object> antivirus) throws Exception;
	public List<VirusVO> selectAntivirusModifyView(Map<String, Object> antivirus) throws Exception;
	public void uptAntivirus(Map<String, Object> antivirus) throws Exception;
	public void delAntivirus(Map<String, Object> antivirus) throws Exception;
}
