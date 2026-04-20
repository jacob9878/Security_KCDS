package com.secrab.na.util;

import java.util.HashMap;
import java.util.Map;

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
	public static final String ES_DPI =  "secrab-dpi";
	
	public static final int ES_MAX_COUNT =  10000;
	
	// 페어모드 구분
	public static final int SINGLE_MODE = 0;
	public static final int PAIR_MODE = 1;
	
	//서버 구분자
	public static final int CDS = 1;	
	public static final int NA = 2;
	
	//망 구분자
	public static final int LOC_H = 1;	
	public static final int LOC_N = 2;
	
	//접속방향
	public static final int CONN_HN = 1;	
	public static final int CONN_NH = 2;
	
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
	public static final int RPC_MOD_CONFIG=9;
	public static final int RPC_JSON_TEST=10;
	public static final int RPC_NTP=11;
	
	// 소켓 커넥트 실패 횟수
	public static final int CONNECT_FAIL_CNT0 = 0;
	public static final int CONNECT_FAIL_CNT4 = 4;
	
	public static final String CERT_DIR = "/opt/secrab/ssfs/cert/";
//	public static final String CERT_DIR = "D:/workspace/cert/";
	public static final String CONFIG_DIR = "/opt/secrab/ssfs/config/";
//	public static final String CONFIG_DIR = "D:/workspace/conf/";
	public static final String CLIENT_CERT = "secrab-client.cert";
	public static final String CLIENT_KEY = "secrab-client.key";
	public static final String SERVER_CERT = "secrab-server.cert";
	public static final String SERVER_KEY = "secrab-server.key";
	public static final String CA_CERT = "secrab-ca.cert";
	public static final String CONFIG_MARIA = "mysql.conf";
	public static final String CONFIG_MARIA_ROOT = "mysql-root.conf";
	public static final String CONFIG_ELASTIC = "elastic.conf";
	public static final String CONFIG_PROXY = "na-proxy.conf";
	public static final String CONFIG_SUD = "na-sud.conf";
	public static final String CONFIG_WEB = "web.conf";
	public static final String CONFIG_BAK = "backup.conf";
	public static final String CONFIG_DB_BAK_PATH = "/opt/secrab/data/backup/";
//	public static final String CONFIG_DB_BAK_PATH = "D:/workspace/backup/";
	public static final String CONFIG_DBNAME_NA = "na";
	public static final String CONFIG_DBNAME_CDS = "cds";
	public static final String CONFIG_DBNAME_ALL = "all";

	
	//socket connect port
	public static final int CONN_IN_H_PORT=1022;
	public static final int CONN_IN_N_PORT=1023;
	
	public static final Map<String, String> Commead = new HashMap<String, String>() {
		private static final long serialVersionUID = 1L;

	{
		put("db", "db refresh [0]\n");
		put("db_all", "db refresh all\n"); 
		put("db_policy", "db refresh policy\n");
         put("ver", "ver\n");
         put("key", "sk [0]");
         put("hw", "si hwstat\n");
         put("restart", "restart\n");
         put("integrity", "integrity check 0\n");
         put("netneigh", "si netneigh\n");
         put("config", "config modify [0] [1] [2] [3]\n");
         put("time", "si time\n");
     }};
	
	
	//src_options
	public static final int SRC_OPTION_VACCIN=1;
	public static final int SRC_OPTION_KCDS=4;
	public static final int SRC_OPTION_LABEL=8;
	public static final int SRC_OPTION_TLS=16;
	public static final int SRC_OPTION_IN_TLS=32;
	public static final int SRC_OPTION_MAC=256;
	public static final int SRC_OPTION_L7=512;
	
	//dst_options
	public static final int DST_OPTION_VACCIN=1;
	public static final int DST_OPTION_KCDS=4;
	public static final int DST_OPTION_LABEL=8;
	public static final int DST_OPTION_TLS=16;
	public static final int DST_OPTION_IN_TLS=32;
	public static final int DST_OPTION_SNAT=256;
	public static final int DST_OPTION_KEEP_SIP=512;
	public static final int DST_OPTION_SNI=1024;
	
	
	//CDS PROTOCOL
	public static final int CDS_PROTOCOL_TCP=1;
	public static final int CDS_PROTOCOL_UDP=2;
	public static final int CDS_PROTOCOL_SCTP=3;
	public static final int CDS_PROTOCOL_KCDS=151;
	public static final int CDS_PROTOCOL_SIGNAL=241;
	
	
	// adm log type
	public static final String ADM_INS="Ins";
	public static final String ADM_UPD="Upd";
	public static final String ADM_DEL="Del";
	public static final String ADM_SYNC="Sync";
	public static final String ADM_LOGIN="Login";
	public static final String ADM_LOGOUT="Logout";
	public static final String ADM_INIT="Init";
	public static final String ADM_DEMAND="Demand";
	public static final String ADM_KEY="Key";
	public static final String ADM_DATA="Data";
	
	//language
	public static final int KOR=0;
	public static final int ENG=1;
	public static final int JP=2;
	public static final int CN=3;
	
	public static String getCommand(String key) {
		return getCommand(key, "");
	}
	public static String getCommand(String key, String ...strings) {
		String ret = Commead.get(key);
		for (int i = 0; i < strings.length; i++) {
			ret = ret.replace("["+i+"]", strings[i]);
		}
		return ret;
	}
}
