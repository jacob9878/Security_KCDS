package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("DbBackupManagementVO")
public class DbBackupManagementVO {
	public DbBackupManagementVO() {
		// TODO Auto-generated constructor stub
	}
	private int idx;
	private int delete_yn;
	private String path;
	private String backup_key;
	private int server_type;
	private String bak_date;
	private String end_date;
}
