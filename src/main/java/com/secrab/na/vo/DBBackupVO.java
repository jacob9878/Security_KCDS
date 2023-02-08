package com.secrab.na.vo;

import java.util.Map;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("DBBackupVO")
public class DBBackupVO {
	private String indexName;
	private String typeName;
	private String id;
	private Map<String, Object> jsonMap;
}
