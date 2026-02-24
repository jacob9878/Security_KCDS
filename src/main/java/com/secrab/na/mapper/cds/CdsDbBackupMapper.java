package com.secrab.na.mapper.cds;

import java.util.List;

import org.springframework.stereotype.Repository;


@Repository("com.secrab.na.mapper.cds.CdsDbBackupMapper")
public interface CdsDbBackupMapper {
	List<String> showCdsTables()throws Exception;
}
