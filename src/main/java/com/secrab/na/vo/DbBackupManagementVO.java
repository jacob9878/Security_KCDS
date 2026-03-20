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
	/** RSA 공개키로 암호화된 AES 대칭키 (Base64). 복구 시 RSA 개인키로 복호화하여 사용. */
	private String encrypt_key;
	/** 백업된 테이블 목록 (콤마로 구분). */
	private String backup_tables;
}
