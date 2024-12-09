package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("KmtfVO")
public class KmtfVO {
	
	// kmtf 목록 index 번호
	private int idx;
	
	// mode
	private String mode;
	
	// 프로토콜 버전 idx
	private int version_idx;
	
	// 송수신 앞두자리가 합쳐진 4자리 값 + 4자리 일련번호
	private String mid;
	
	// kmtf 버전(프로토콜 버전 x)
	private int version;
	
	// 사용자가 선택한 Create, update, modify, delete
	private String curd;
	
	// 송신 id
	private String send_id;
	
	// 수신 id
	private String recv_id;
	
	// 전송시간 REGX 정보
	private String send_time;
	
	// KMTF 추가 날짜
	private String ins_date;
	
	// KMTF 수정 날짜
	private String upd_date;
	
}
