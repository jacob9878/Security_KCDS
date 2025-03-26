package com.secrab.na.util;

public class ConstUtil {
	
	/** 성공 */
	public static final int SUCCESS = 0;
	/** 실패 */
	public static final int	FAIL = 1;
	/** 정책 사용여부 : 미사용*/
	public static final int UNUSE = -1;
	/** 사용여부 : 사용*/
	public static final int Y = 1;
	/** 사용여부 : 미사용*/
	public static final int N = 2;
	/** 관리자 권한 : 최고 관리자*/
	public static final int LV1 = 1;
	/** 관리자 권한 : 일반 사용자*/
	public static final int LV2 = 2;
	/** 관리자 권한 : 엔지니어*/
	public static final int LV999 = 999;
	
	/** Log Level */
	public static final int INFO = 0x01;
	public static final int DEBUG = 0x02;
	public static final int WARNING = 0x04;
	public static final int ERROR = 0x08;
	public static final int PACKET = 0x10;
	
	/** Log TYPE */
	public static final int GENERAL = 1;
	public static final int START = 2;
	public static final int STOP = 3;
	
	/** Elasticsearch Index */
	public static final String ES_SYSTEM =     "secrab-system";
	public static final String ES_PROCESS =    "secrab-process";
	public static final String ES_CONNECTION = "secrab-connection";
	public static final String ES_INTEGRITY =  "secrab-integrity";
	public static final String ES_DBBACKUP =  "secrab-dbbackup";
	public static final String ES_RESTFUL =  "secrab-restful";
	//자체시험로그 템플릿 추가
	
	// 페어모드 구분
	public static final int SINGLE_MODE = 0;
	public static final int PAIR_MODE = 1;
	
	//서버 구분자
	public static final int CDS = 1;	
	public static final int NA = 2;
	
	//망 구분자
	public static final int LOC_H = 1;	
	public static final int LOC_N = 2;
	
	// 엘라스틱 서치 PROCESS TYPE
	public static final int ELS_TPYE_SCHEDULE = 1;	
	public static final int ELS_TPYE_MENUAL = 2;
	
	public static final int ELS_CODE_SUCCESS = 1;	
	public static final int ELS_CODE_FAIL = 2;
	
	//RPC통신 커멘드
	public static final int RPC_HW_STATUS = 0;
	public static final int RPC_VERSION = 1;
	public static final int RPC_INTEGRITY = 2;
	public static final int RPC_CONNECTION = 3;
	public static final int RPC_POLICY = 4;
	public static final int RPC_STOP = 5;
	public static final int RPC_RESTART = 6;
	public static final int RPC_NETNEIGH=7;
	public static final int RPC_SWSTATUS=8;
	
	// 소켓 커넥트 실패 횟수
	public static final int CONNECT_FAIL_CNT0 = 0;
	public static final int CONNECT_FAIL_CNT4 = 4;
	
//	public static final String CERT_DIR = "/opt/secrab/ssfs/cert/";
	public static final String CERT_DIR = "D:/workspace/cert/";
	public static final String CLIENT_CERT = "secrab-client.cert";
	public static final String CLIENT_KEY = "secrab-client.key";
	public static final String SERVER_CERT = "secrab-server.cert";
	public static final String SERVER_KEY = "secrab-server.key";
	public static final String CA_CERT = "secrab-ca.cert";
	
	
	//socket connect port
	public static final int CONN_H_PORT=1022;
	public static final int CONN_N_PORT=1023;
}
