package com.secrab.na.mapper.cds;

import java.util.List;

import org.springframework.stereotype.Repository;


import com.secrab.na.vo.DbBackupManagementListVO;
import com.secrab.na.vo.DbBackupManagementVO;


@Repository("com.secrab.na.mapper.na.CdsDbBackupMapper")
public interface CdsDbBackupMapper {
	public List<DbBackupManagementVO> selectCdsDbBackupList(DbBackupManagementListVO vo) throws Exception;
	public int selectCdsDbBackupCnt(DbBackupManagementListVO vo) throws Exception;
	public void insertCdsDbBackup(DbBackupManagementVO vo) throws Exception;
	public DbBackupManagementVO selectCdsDbBackupByIdx(int idx) throws Exception;
}
