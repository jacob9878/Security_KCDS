package com.secrab.na.scheduler;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.Trigger;

import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.PeriodicTrigger;
import org.springframework.stereotype.Component;

import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.cds.CdsCodeMapper;
import com.secrab.na.mapper.na.DbBackupMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MessageMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmPolicyVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.DbBackupManagementVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MessagesVO;
import com.secrab.na.vo.SnapshotVO;

import jakarta.annotation.Resource;


@Component
public class Scheduler {
	
	static String MODULE = "DISK_SCHEDULER";
	static String MODULE1 = "CHECK_SCHEDULER";
	static String MODULE2 = "DB_SCHEDULER";
	
	private ThreadPoolTaskScheduler scheduler;
	
	@Autowired
	private ElasticService elasticService;
	
	private static Logger logger = LoggerFactory.getLogger(Scheduler.class);
	 
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	 
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	 
	@Resource(name="com.secrab.na.mapper.na.MessageMapper")
	MessageMapper msgMapper;
	 
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	 
	@Resource(name="com.secrab.na.mapper.cds.CdsCodeMapper")
	CdsCodeMapper cdsCodeMapper;
	 
	@Resource(name="com.secrab.na.mapper.na.DbBackupMapper")
	DbBackupMapper dbBackupMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	 
	//비밀번호 정책 가져오기
	Map<String, String> pswdPolicy = new HashMap<String, String>();

    public Scheduler() {}
	 
	public void stopScheduler() {
	    scheduler.shutdown();
	}
 
    public void startScheduler() {
        scheduler = new ThreadPoolTaskScheduler();
        scheduler.initialize();
        // 스케쥴러가 시작되는 부분 
        scheduler.schedule(getRunnable(), getTrigger());
    }
	 
	private Runnable getRunnable(){
	        return () -> {
	        	//로그 정책 & 메시지 DB에서 불러오기
	        	List<AdmPolicyVO> pswdPolicyList;
	        	List<MessagesVO> msgList;
	        	try {
	        		pswdPolicyList = userMapper.selAdmPolicy(new AdmPolicyVO());
	    			pswdPolicy = pswdPolicyList.stream().collect(Collectors.toMap(AdmPolicyVO::getPkey, AdmPolicyVO::getValue));
					msgList = msgMapper.getMessageAll();
					MsgUtil.setMsg(msgList.stream().collect(Collectors.toMap(MessagesVO::getCode, MessagesVO->MessagesVO)));
	    		} catch (NullPointerException e) {
	    			pswdPolicyList = new ArrayList<AdmPolicyVO>();
	    		} catch (Exception e) {
	    			e.printStackTrace();
	    		}
	        	
	        	//설정값 변수 저장.
	        	int logDiskPercent = CommonUtil.getStringtoIntDefault(pswdPolicy.get("log_disk_percent"), 80); //포화 게이지
	        	int logDiskMaxPercent = CommonUtil.getStringtoIntDefault(pswdPolicy.get("log_disk_max_percent"), 90); //포화 게이지
		    	int logDiskDownPercent = CommonUtil.getStringtoIntDefault(pswdPolicy.get("log_disk_down_percent"), 70); // 포화시 해당 부분만큼 다운되면 중지
		    	int logFullDays = CommonUtil.getStringtoIntDefault(pswdPolicy.get("log_full_days"), 180); //삭제시 최소 남기는 일수
		    	String logCycleUsed = CommonUtil.getStringDefault(pswdPolicy.get("log_cycle_useyn"), "N"); // 오래된 로그 주기적으로 삭제하는 기능 사용여부(Y,N)
		    	int logCycleDays = CommonUtil.getStringtoIntDefault(pswdPolicy.get("log_cycle_days"), 360); //오래된 로그 
		    	int logDiskCnt = CommonUtil.getStringtoIntDefault(pswdPolicy.get("log_disk_cnt"), 100); // 로그 삭제 갯수
		    	logger.info("========> log cycle used : "+logCycleUsed + " / Days : "+logCycleDays);
		    	
		    	
		    	//CDS IP set
		    	String ip = "";
				try {
					ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
				} catch (Exception e1) {
					logger.error(e1.getMessage());
				}
		    	
	        	//보관 주기에 따라 로그삭제
		    	if ( logCycleUsed.equals("Y")) {
		    		logCheck(logCycleDays, ip);
		    	}
				
				double persent = getElsPercents(ConstUtil.NA);
		    	logger.info("========> NA-Guard log Els Persent : "+persent+ "/ log Disk Percent : "+logDiskMaxPercent);
		    	
		    	//디스크 임계 도달시 로그 기록 na
		    	if ( persent >= logDiskPercent && persent < logDiskMaxPercent) {
		    		try {
						elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.WARNING).node(1).location(1).type(ConstUtil.GENERAL).code(0)
						         .message(MsgUtil.getCodeMsg("DK003")).module(MODULE).build(), "");
					} catch (IOException e) {
						logger.error(e.getMessage());
					}
		    	}
		    	else if ( persent >= logDiskMaxPercent ) { // 디스크 포화시 로그 삭제
		    		logDeleteByDisk(logDiskDownPercent, logFullDays, logDiskCnt, "");
		    	}
		    	
		    	double cdsPersent = getElsPercents(ConstUtil.CDS);
		    	logger.info("========> CDS-Guard log Els Persent : "+cdsPersent+ "/ log Disk Percent : "+logDiskMaxPercent);
		    	
		    	//디스크 임계 도달시 로그 기록 cds
		    	if ( cdsPersent >= logDiskPercent && cdsPersent < logDiskMaxPercent) {
		    		try {
		    			elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.WARNING).node(1).location(1).type(ConstUtil.GENERAL).code(0)
		    					.message(MsgUtil.getCodeMsg("DK003")).module(MODULE).build(), ip);
		    		} catch (IOException e) {
		    			logger.error(e.getMessage());
		    		}
		    	}
		    	else if ( cdsPersent >= logDiskMaxPercent ) { // 디스크 포화시 로그 삭제 및 
		    		try {
						logDeleteByDisk(logDiskDownPercent, logFullDays, logDiskCnt, ip);
					} catch (Exception e) {
						logger.error(e.getMessage());
					}
		    	}
		    	
		    	//DB 백업 주기
	            int dbBackupDays = CommonUtil.getStringtoIntDefault(pswdPolicy.get("db_backup_days"), 30);
	            dbCheck(dbBackupDays, ip);
	            logger.debug("========> db backup days : "+dbBackupDays);   	         
	            
		    	//프로세스 상태체크
		    	checkProcess();
		    	checkCdsProcess(ip);
		    	
		    	// 만료 백업 자동 삭제 (cleanupTimeValue 새벽 시간에 실행, sqlDelDays일 이상 된 파일 삭제)
		    	runBackupCleanupIfDue();

	        };
	}
	 
    /**
     * Scheduler 주기설정
     * @return
     */
    private Trigger getTrigger() {
    	
    	List<AdmPolicyVO> pswdPolicyList;
    	try {
    		pswdPolicyList = userMapper.selAdmPolicy(new AdmPolicyVO());
			pswdPolicy = pswdPolicyList.stream().collect(Collectors.toMap(AdmPolicyVO::getPkey, AdmPolicyVO::getValue));
		} catch (NullPointerException e) {
			pswdPolicyList = new ArrayList<AdmPolicyVO>();
		} catch (Exception e) {
			e.printStackTrace();
		}
        // 작업 주기 설정 
		String logCycleType = CommonUtil.getStringDefault(pswdPolicy.get("log_cycle_type"), "day");
		int logCycleNum = CommonUtil.getStringtoIntDefault(pswdPolicy.get("log_cycle_num"), 1);
		logger.info("logcheck cycle >>> "+logCycleNum+logCycleType);
		
		if(logCycleType.equals("hour")) {
			return new PeriodicTrigger(Duration.ofHours(logCycleNum));
		}
		else if (logCycleType.equals("minutes")) {
			return new PeriodicTrigger(Duration.ofMinutes(logCycleNum));
		}
		else {
			return new PeriodicTrigger(Duration.ofDays(logCycleNum));
		}
		
    }
    
    /**
     * 로그 삭제 주기에 맞춰 로그 삭제
     * @param logCycleDays
     */
	private void logCheck( int logCycleDays, String server ) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
    	cal.add(Calendar.DATE, -logCycleDays);
        SimpleDateFormat format = new SimpleDateFormat ( "yyyy-MM-dd HH:mm:ss");
        AdmUserVO admVO = new AdmUserVO();
        int cnt = 0,intergrityCnt=0, systemCnt=0, processCnt=0, connCnt=0, backupCnt=0;
        int cdsIntergrityCnt=0, cdsSystemCnt=0, cdsProcessCnt=0, cdsConnCnt=0, cdsBackupCnt=0;
        ArrayList<String> fileNames = new ArrayList<String>();
        
    	try {
    		
    		//파일 로그 삭제
            fileNames.addAll(delFiles(cal.getTime())); //na
            
    		//엘라스틱서치 로그 삭제
            //na-guard
    		intergrityCnt += elasticUtils.deleteLogs(ConstUtil.ES_INTEGRITY, logCycleDays, 0, ConstUtil.NA);
	    	systemCnt += elasticUtils.deleteLogs(ConstUtil.ES_SYSTEM, logCycleDays, 0, ConstUtil.NA);
	    	processCnt += elasticUtils.deleteLogs(ConstUtil.ES_PROCESS, logCycleDays, 0, ConstUtil.NA);
	    	connCnt += elasticUtils.deleteLogs(ConstUtil.ES_CONNECTION, logCycleDays, 0, ConstUtil.NA);
	    	backupCnt += elasticUtils.deleteLogs(ConstUtil.ES_DBBACKUP, logCycleDays, 0, ConstUtil.NA);
	    	//cds-guard
	    	cdsIntergrityCnt += elasticUtils.deleteLogs(ConstUtil.ES_INTEGRITY, logCycleDays, 0, ConstUtil.CDS);
	    	cdsSystemCnt += elasticUtils.deleteLogs(ConstUtil.ES_SYSTEM, logCycleDays, 0, ConstUtil.CDS);
	    	cdsProcessCnt += elasticUtils.deleteLogs(ConstUtil.ES_PROCESS, logCycleDays, 0, ConstUtil.CDS);
	    	cdsConnCnt += elasticUtils.deleteLogs(ConstUtil.ES_CONNECTION, logCycleDays, 0, ConstUtil.CDS);
	    	cdsBackupCnt += elasticUtils.deleteLogs(ConstUtil.ES_DBBACKUP, logCycleDays, 0, ConstUtil.CDS);
	    	
    		
	    	//관리자 이력 삭제
    		admVO.setIns_date(format.format(cal.getTime()));
        	admVO.setDel_cnt(0);
    		cnt = logMapper.selAdmActionLogDaysCnt(admVO);
        	if ( cnt == 0 ) {
        		logger.info("==================>Adm Log is None");
        	}
			else {
				logMapper.delAdmActionLog(admVO);
			}
    		
			//관리자 비밀번호 변경이력 로그 삭제
			logMapper.delpswdHistoryLog(logCycleDays);
			logger.info("==================> log cycle date : "+format.format(cal.getTime()));
			elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.WARNING).node(1).location(1).type(ConstUtil.GENERAL).code(0)
			         .message(MsgUtil.getCodeMsg("DK001", 0, fileNames, systemCnt, connCnt, processCnt, intergrityCnt, backupCnt)).module(MODULE).build(), "");
			elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.WARNING).node(1).location(1).type(ConstUtil.GENERAL).code(0)
			         .message(MsgUtil.getCodeMsg("DK001", 0, cdsSystemCnt, cdsConnCnt, cdsProcessCnt, cdsIntergrityCnt, cdsBackupCnt)).module(MODULE).build(), server);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	    
    /**
     * 포화시 로그 삭제.
     * @param min_percents 목표 게이지
     * @param logFullDays 최소 보관일수
     * @param delCnt 삭제 갯수
     * @throws Exception 
     */
    private void logDeleteByDisk( int min_percents, int logFullDays, int delCnt, String server ) {
    	// 디스크 포화 시 만료된 백업 파일 먼저 삭제
    	try {
    	    deleteExpiredBackups();
    	} catch (Exception e) {
    	    logger.error("logDeleteByDisk: deleteExpiredBackups failed", e);
    	}

    	SimpleDateFormat format = new SimpleDateFormat ( "yyyy-MM-dd HH:mm:ss");
        ArrayList<String> fileNames = new ArrayList<String>();
        int cnt = 0, admCnt = 0, intergrityCnt=0, systemCnt=0, processCnt=0, connCnt=0, backupCnt=0;
        double elsPercent=0;
        AdmUserVO admVO = new AdmUserVO();
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
		cal.add(Calendar.DATE, -logFullDays);
		int type = (server == "") ? ConstUtil.NA : ConstUtil.CDS;
		
		// 디스크 포화게이지가 설정된 포화기준과 동일하거나 큰경우
		while(true) {
			elsPercent = getElsPercents(type);
			logger.info("========> Els disk Used :"+elsPercent+"% /log disk down percent : "+min_percents+"%");
			SnapshotVO snapVO;
			if ( elsPercent >= min_percents ) { //안전 게이지까지 떨어지는 지 확인.
        		try {
        			logger.info("=================================Disk Check Then Delete========================================");
        			int snapCnt = 0;
                	
        			snapVO = elasticService.snapshot(server);
    				snapCnt = snapVO.getTotal();
    				
    				if(snapCnt > 2) {
    					//스냅샷 삭제
    					elasticService.snapshotDel(snapVO.getSnapshot(), server);
    				} else {
    					//엘라스틱서치 로그 삭제.
    	    	    	intergrityCnt += elasticUtils.deleteLogs(ConstUtil.ES_INTEGRITY, logFullDays,  delCnt, type);
    	    	    	systemCnt += elasticUtils.deleteLogs(ConstUtil.ES_SYSTEM, logFullDays, delCnt, type);
    	    	    	processCnt += elasticUtils.deleteLogs(ConstUtil.ES_PROCESS, logFullDays, delCnt, type);
    	    	    	connCnt += elasticUtils.deleteLogs(ConstUtil.ES_CONNECTION, logFullDays, delCnt, type);
    	    	    	backupCnt += elasticUtils.deleteLogs(ConstUtil.ES_DBBACKUP, logFullDays, delCnt, type);
    	    	    	
    	            	admVO.setIns_date(format.format(cal.getTime()));
    	            	admVO.setDel_cnt(delCnt);
    					//관리자 접속이력 로그 삭제
    	            	cnt = logMapper.selAdmActionLogDaysCnt(admVO);
    	            	if ( cnt == 0 ) {
    	            		logger.info("==================>Log is None");
    	            	}
    	            	else if ( cnt != 0 ) {
    	            		logger.info("==================>Delete Log Cnt:"+cnt+" / Date : "+admVO.getIns_date());
    						logMapper.delAdmActionLog(admVO);
    						admCnt++;
    					}
    	            	
    	            	//관리자 비밀번호 변경 이력 로그 삭제
    	            	logMapper.delpswdHistoryLog(logFullDays);
    					logger.info("=================================Disk Check Then Delete========================================");
    					Thread.sleep(100);
    				}
        		} catch (Exception e) {
    				e.printStackTrace();
    			}
        	}
        	else {
        		break;
        	}
        }
		try {
			elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.WARNING).node(1).location(1).type(ConstUtil.GENERAL).code(0)
			         .message(MsgUtil.getCodeMsg("DK002", 0, fileNames, systemCnt, connCnt, processCnt, intergrityCnt, backupCnt, admCnt)).module(MODULE).build(), server);
		} catch (IOException e) {
			logger.error(e.getMessage());
		}
	  }
    
	/**
     * 디스크 총량 및 사용량 체크
     * @return
     */
    public static double getElsPercents(int server) {
    	ElasticUtil elsUtil = new ElasticUtil();
    	String[] strElsDisk = elsUtil.getElasticDisk(server).toString().split("/"); 
		double elsPercents = 0;
		double elsUsed = CommonUtil.stringDiskToDouble(strElsDisk[0]);
		double elsTotal = CommonUtil.stringDiskToDouble(strElsDisk[2]);
		if( elsUsed!= 0 && elsTotal != 0) { 
			elsPercents =(elsUsed/elsTotal)*100; 
		}
		return Math.floor(elsPercents);
	}
    
    
    /**
     * 날짜보다 이전에 생성된 파일 삭제
     * @param delDate
     */
    private ArrayList<String> delFiles( Date delDate ) {	 
    	
    	File conf = new File("/etc/elasticsearch/elasticsearch.yml");
    	String dirPath = "/var/log/elasticsearch";
    	SimpleDateFormat format = new SimpleDateFormat ( "yyyy-MM-dd HH:mm:ss" );
    	ArrayList<String> fileNames = new ArrayList<String>();
		
    	try {
	    	 // 로그 디렉토리를 /etc/elasticsearch/elasticsearch.yml에서 읽어온다.
	    	BufferedReader bufReader = new BufferedReader(new FileReader(conf));
	    	String line = "";
            while((line = bufReader.readLine()) != null){
            	if(line.indexOf("path.logs") > -1) {
            		line = line.replace("path.logs:","").trim();
            		dirPath = line;
            	}
            }
            bufReader.close();
		}catch(Exception e) {
			logger.debug(e.getMessage());
		}
    	
    	logger.debug("log Path :: "+dirPath + "/ delDate :: "+format.format(delDate));
        
    	try{    
			File dir = new File(dirPath);
			if(dir.exists()) {
				if (dir.isDirectory()) {
					File[] files = dir.listFiles();
					
					if(files == null) {
						logger.debug("Is Not Directory.");
					}
					else {
			            //04. 로그 디렉토리에서 보관일자보다 이전에 생긴파일에 대해서 삭제한다.
						for (File file : files) {
							if(file.exists() && file.isFile()) {
							    Date fileDate = new Date( file.lastModified());
								if (fileDate.before(delDate)) {
									if(file.delete()) {
										fileNames.add(file.getName());
									}
								}
							}
						}
					}
				}
			}
		}catch(Exception e) {
			logger.debug(e.getMessage());
		}
    	return fileNames;
	}
	    
	    
    /**
     * DB 백업 주기에 맞춰 DB 데이터 엘라스틱서치에 백업
     * @param logCycleDays
     */
    private void dbCheck( int dbBackupDays, String server ) {
    	Calendar getToday = Calendar.getInstance();
        String result = "fail";
        String cdsResult = "fail";
       
    	try {
    		String lastBackDate = elasticUtils.searchDBBackupDate(ConstUtil.ES_DBBACKUP);
    		//백업할 DB Table 정보 불러오기
    		List<String> dbLists = logMapper.selTables();
    		List<String> cdsDbLists = cdsCodeMapper.selTables();
    		
			//02. 엘라스틱서치에 백업된 데이터가 없을 시 백업
			if(lastBackDate.equals("-2")) {
				logger.info("================================= First DB data Backup Start ========================================");
				result = elasticUtils.insertDBData(dbLists, server); //na
				if(result.equals("success")){
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_DBBACKUP).level(ConstUtil.INFO).node(1).location(1).type(ConstUtil.GENERAL).code(0).message(MsgUtil.getCodeMsg("DK004")).module(MODULE).build(), "");
				}
				
				cdsResult = elasticUtils.insertDBData(cdsDbLists, server); //cds
				if(cdsResult.equals("success")){
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_DBBACKUP).level(ConstUtil.INFO).node(1).location(1).type(ConstUtil.GENERAL).code(0).message(MsgUtil.getCodeMsg("DK004")).module(MODULE).build(), server);
				}
				
				logger.info("================================= First DB data Backup End ========================================");
			} else if (lastBackDate.equals("-1")) {
				logger.info("ElasticSearch Conn Fail");
			} else {
				getToday.setTime(new Date()); //금일 날짜
				Date date = new SimpleDateFormat("yyyy-MM-dd").parse(lastBackDate);
				Calendar cmpDate = Calendar.getInstance();
				cmpDate.setTime(date);
				
				long diffSec = (getToday.getTimeInMillis() - cmpDate.getTimeInMillis()) / 1000;
				long diffDays = diffSec / (24*60*60); //일자수 차이
				
				//03. 가장 최신에 등록된 로그의 timestamp 값 확인 후 날짜 계산 (dbBackupDays)
				if(diffDays >= dbBackupDays) {
					logger.info("================================= DB data Backup Start ========================================");
					
					result = elasticUtils.insertDBData(dbLists, server); //na
					if(result.equals("success")){
						elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_DBBACKUP).level(ConstUtil.INFO).node(1).location(1).type(ConstUtil.GENERAL).code(0).message(MsgUtil.getCodeMsg("DK004")).module(MODULE).build(), "");
					}
					
					cdsResult = elasticUtils.insertDBData(cdsDbLists, server); //cds
					if(cdsResult.equals("success")){
						elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_DBBACKUP).level(ConstUtil.INFO).node(1).location(1).type(ConstUtil.GENERAL).code(0).message(MsgUtil.getCodeMsg("DK004")).module(MODULE).build(), server);
					}

					logger.info("================================= DB data Backup End ========================================");
				}
				
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
    
    /**
     * check Process status
     * @throws Exception 
     */
    private void checkProcess() {
    	logger.info("NA-Guard Process Status Check Start ");
    	String inInfo ="", outInfo = "";
        int inResult = 2, outResult = 2;
        
        try {
			//NA Pairmode default : 0, N 존재 시 : 1
			int pairMode = userMapper.selNaPairMode();
			String cds_ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
			String na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",")[0];
			
			inInfo = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_H_PORT, ConstUtil.RPC_HW_STATUS, na_ip, ConstUtil.CONNECT_FAIL_CNT0);
			if(inInfo != "error") {
				inResult = 1;
			}
			
			if(pairMode > 0) {
				outInfo = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_N_PORT, ConstUtil.RPC_HW_STATUS, cds_ip, ConstUtil.CONNECT_FAIL_CNT0);
				if(outInfo != "error") {
					outResult = 1;
				}
				
				if (inResult == 1 && outResult == 1 ) {
					logger.info("Process Status Check Result OK:  "+inResult+"/"+outResult);
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H).type(ConstUtil.GENERAL).code(1).module(MODULE1).build(), "");
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_N).type(ConstUtil.GENERAL).code(1).module(MODULE1).build(), "");
				} else {
					logger.warn("Process Status Check Result Error:  "+inResult+"/"+outResult);
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.WARNING).node(1).location(ConstUtil.LOC_H).type(ConstUtil.GENERAL).code(inResult).module(MODULE1).build(), "");
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.WARNING).node(1).location(ConstUtil.LOC_N).type(ConstUtil.GENERAL).code(outResult).module(MODULE1).build(), "");
				}
			} else {
				if (inResult == 1) {
					logger.info("Process Status Check Result OK:  "+inResult);
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H).type(ConstUtil.GENERAL).code(inResult).module(MODULE1).build(), "");
				} else {
					logger.warn("Process Status Check Result Error:  "+inResult);
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.WARNING).node(1).location(ConstUtil.LOC_H).type(ConstUtil.GENERAL).code(inResult).module(MODULE1).build(), "");
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		logger.info("NA-Guard Process Status Check End");
	}
	    
    private void checkCdsProcess(String ip) {
    	logger.info("CDS-Guard Process Status Check Start ");
    	String inInfo ="", outInfo = "";
    	int inResult = 2, outResult = 2;
    	try {

        	inInfo = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, ConstUtil.Commead.get("hw"), ip);
        	if(inInfo != "error") {
        		inResult = 1;
        	}
        	outInfo = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, ConstUtil.Commead.get("hw"), ip);
        	if(outInfo != "error") {
        		outResult = 1;
        	}
           
        	if (inResult == 1 && outResult == 1 ) {
        		logger.info("Process Status Check Result OK:  "+inResult+"/"+outResult);
        		elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H).type(ConstUtil.GENERAL).code(1).module(MODULE1).build(), ip);
        		elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_N).type(ConstUtil.GENERAL).code(1).module(MODULE1).build(), ip);
        	} else {
        		logger.warn("Process Status Check Result Error:  "+inResult+"/"+outResult);
        		elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.WARNING).node(1).location(ConstUtil.LOC_H).type(ConstUtil.GENERAL).code(inResult).module(MODULE1).build(), ip);
        		elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.WARNING).node(1).location(ConstUtil.LOC_N).type(ConstUtil.GENERAL).code(outResult).module(MODULE1).build(), ip);
        	}
    	} catch (IOException e) {
    		e.printStackTrace();
    	}
         
        logger.info("CDS-Guard Process Status Check End");
	}
   
    /**
     * db_sqlDel_days 주기, cleanupHour 시에 end_date 만료 백업 파일을 삭제.
     */
    private void runBackupCleanupIfDue() {
        try {
            int sqlDelDays  = CommonUtil.getStringtoIntDefault(pswdPolicy.get("db_sqlDel_days"), 30);
            int cleanupHour = Integer.parseInt(userMapper.selectCleanupTime().trim());

            // 설정한 시간대가 아니면 실행하지 않음
            if (LocalTime.now().getHour() != cleanupHour) return;

            String lastDeletedDate = dbBackupMapper.selectLastDeletedDate();

            // 마지막 삭제 이력이 없으면 최초 실행
            if (lastDeletedDate == null || lastDeletedDate.isBlank()) {
                logger.info("========> deleteExpiredBackups Start (최초 실행, sqlDelDays={})", sqlDelDays);
                deleteExpiredBackups();
                logger.info("========> deleteExpiredBackups End");
                return;
            }

            Calendar getToday = Calendar.getInstance();
            getToday.setTime(new Date()); // 금일 날짜

            Date date = new SimpleDateFormat("yyyy-MM-dd").parse(lastDeletedDate);
            Calendar cmpDate = Calendar.getInstance();
            cmpDate.setTime(date);

            long diffSec  = (getToday.getTimeInMillis() - cmpDate.getTimeInMillis()) / 1000;
            long diffDays = diffSec / (24 * 60 * 60); // 일자수 차이

            // 마지막 삭제일로부터 sqlDelDays 일 이상 경과 시 실행
            if (diffDays >= sqlDelDays) {
                logger.info("========> deleteExpiredBackups Start (sqlDelDays={}, diffDays={})", sqlDelDays, diffDays);
                deleteExpiredBackups();
                logger.info("========> deleteExpiredBackups End");
            }
        } catch (Exception e) {
            logger.error("runBackupCleanupIfDue failed", e);
        }
    }

    /**
     * end_date 가 경과한 백업 레코드의 물리 파일 삭제 및 delete_yn 플래그 업데이트.
     * 만료 파일 삭제 후, DB에 등록되지 않은 미추적 파일도 함께 삭제한다.
     */
    private void deleteExpiredBackups() {
        List<DbBackupManagementVO> expiredList;
        try {
            expiredList = dbBackupMapper.selectDbBackupEndDate();
        } catch (Exception e) {
            logger.error("Failed to query expired backups", e);
            return;
        }

        for (DbBackupManagementVO vo : expiredList) {
        	// 서버에 존재하는 물리적 파일 삭제
            deletePhysicalBackupFiles(vo);

            // DB 백업 이력에서 삭제 되었다고 UPDATE 시켜줌.
            markBackupDeleted(vo.getIdx());
        }

        // DB에 backup_key로 등록되지 않은 미추적 파일 삭제
        deleteUntrackedBackupFiles();
    }

    /**
     * 백업 디렉토리를 스캔하여 DB에 등록되지 않은 파일을 삭제.
     * DB의 모든 backup_key에서 기대되는 파일명(.enc, .sql, .sql.err)을 구성하고,
     * 그 외의 파일은 미추적 파일로 간주하여 삭제한다.
     */
    private void deleteUntrackedBackupFiles() {
        Path bakDir = Path.of(ConstUtil.CONFIG_DB_BAK_PATH);
        if (!Files.exists(bakDir)) return;

        // DB에 등록된 모든 backup_key에서 유효한 파일명 집합 구성
        Set<String> trackedFiles = new HashSet<>();
        try {
            List<String> allKeys = dbBackupMapper.selectAllBackupKeys();
            for (String key : allKeys) {
                for (String part : key.split(",")) {
                    String base = part.trim();
                    trackedFiles.add(base + ".enc");
                    trackedFiles.add(base + ".sql");
                    trackedFiles.add(base + ".sql.err");
                }
            }
        } catch (Exception e) {
            logger.error("미추적 파일 삭제를 위한 backup_key 조회 실패", e);
            return;
        }

        // 디렉토리 스캔 - 추적되지 않은 파일 삭제
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(bakDir)) {
            for (Path file : stream) {
                if (Files.isRegularFile(file)
                        && !trackedFiles.contains(file.getFileName().toString())) {
                    logger.info("미추적 백업 파일 삭제: {}", file);
                    tryDeleteFile(file);
                }
            }
        } catch (IOException e) {
            logger.error("백업 디렉토리 스캔 실패. dir={}", bakDir, e);
        }
    }

    /** backup_key 의 각 파일(.enc, .sql, .sql.err) 물리 삭제. */
    private void deletePhysicalBackupFiles(DbBackupManagementVO vo) {
        String basePath = (vo.getPath() != null && !vo.getPath().isBlank())
                ? vo.getPath() : ConstUtil.CONFIG_DB_BAK_PATH;

        // backup_key로 서버 물리적 경로에 있는 파일명을 체크한다.
        for (String key : vo.getBackup_key().split(",")) {
            String fileKey = key.trim();
            tryDeleteFile(Path.of(basePath, fileKey + ".enc"));     // 암호화 파일
            tryDeleteFile(Path.of(basePath, fileKey + ".sql"));     // 혹시 남아있는 경우
            tryDeleteFile(Path.of(basePath, fileKey + ".sql.err")); // 에러 로그
        }
    }

    /** 파일 삭제 - 없으면 무시. */
    private void tryDeleteFile(Path path) {
        try {
            boolean deleted = Files.deleteIfExists(path);
            logger.info("Delete backup file: {} / result: {}", path, deleted);
        } catch (Exception e) {
            logger.error("Failed to delete backup file: {}", path, e);
        }
    }

    /** DB 에서 delete_yn = 1 업데이트. */
    private void markBackupDeleted(int idx) {
        try {
            dbBackupMapper.updateDbBackupDeleteYn(idx);
            logger.info("Marked backup as deleted. idx={}", idx);
        } catch (Exception e) {
            logger.error("Failed to mark backup as deleted. idx={}", idx, e);
        }
    }


}
