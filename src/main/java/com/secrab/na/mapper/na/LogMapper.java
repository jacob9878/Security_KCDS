package com.secrab.na.mapper.na;


import java.util.List;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;

@Repository("com.secrab.na.mapper.na.LogMapper")
public interface LogMapper {
	public void insAdmActionLog(AdmActionLogVO logVo) throws Exception;
	public int selAdminFailCnt(AdmActionLogVO logVO) throws Exception;
	public List<String> selAdminPswdHistoryChk(AdmUserVO admVo) throws Exception;
	public int selAdmActionLogDaysCnt(AdmUserVO admVo) throws Exception;
	public String selAdminPswdHistory(AdmUserVO admVo) throws Exception;
	public void updAdmPswdHistory(AdmUserVO admVo) throws Exception;
	public void insAdmPswdHistory(AdmUserVO admVo) throws Exception;
	public void delAdmPswdHistory(AdmUserVO admVo) throws Exception;
	public void delAdmActionLog(AdmUserVO admVo) throws Exception;
	public void delpswdHistoryLog(int date) throws Exception;
	public void insInitAdmPswdHistory(AdmUserVO admVo) throws Exception;
	public List<String> selTables() throws Exception;
}
