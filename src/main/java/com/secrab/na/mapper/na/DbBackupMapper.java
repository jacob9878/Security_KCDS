package com.secrab.na.mapper.na;

import java.util.List;

import org.springframework.stereotype.Repository;


import com.secrab.na.vo.DbBackupManagementListVO;
import com.secrab.na.vo.DbBackupManagementVO;


@Repository("com.secrab.na.mapper.na.DbBackupMapper")
public interface DbBackupMapper {
	public List<DbBackupManagementVO> selectDbBackupList(DbBackupManagementListVO vo) throws Exception;
	public int selectDbBackupCnt(DbBackupManagementListVO vo) throws Exception;
	public void insertDbBackup(DbBackupManagementVO vo) throws Exception;
	public DbBackupManagementVO selectDbBackupByIdx(int idx) throws Exception;
	public List<DbBackupManagementVO> selectDbBackupEndDate()throws Exception;
	public void updateDbBackupDeleteYn(int idx) throws Exception;
	public List<String>showNaTables()throws Exception;
	public List<String>selectAllBackupKeys()throws Exception;
	public String selectLastDeletedDate()throws Exception;
}
