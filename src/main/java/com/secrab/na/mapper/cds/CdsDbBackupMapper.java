package com.secrab.na.mapper.cds;

import java.util.List;

import org.springframework.stereotype.Repository;


import com.secrab.na.vo.DbBackupManagementListVO;
import com.secrab.na.vo.DbBackupManagementVO;


@Repository("com.secrab.na.mapper.cds.CdsDbBackupMapper")
public interface CdsDbBackupMapper {
	List<String> showCdsTables()throws Exception;
}
