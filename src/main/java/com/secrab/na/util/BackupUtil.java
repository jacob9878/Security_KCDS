package com.secrab.na.util;

import com.jcraft.jsch.JSchException;
import com.secrab.na.mapper.na.DbBackupMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.vo.DbBackupManagementVO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Stream;

@Component
public class BackupUtil {

    public static final Logger logger = LoggerFactory.getLogger(BackupUtil.class);

    public final DbBackupMapper dbBackupMapper;
    public final ServerInfoMapper serverInfoMapper;

    public BackupUtil(DbBackupMapper dbBackupMapper,
                      ServerInfoMapper serverInfoMapper) {
        this.dbBackupMapper = dbBackupMapper;
        this.serverInfoMapper = serverInfoMapper;
    }

    /** 백업 실행 (정책 관련 테이블) */
    public BackupResult backupPolicy(String serverType, String sshPassword) throws Exception {
        BackupTarget target = BackupTarget.from(serverType);

        
        // db 정보를 불러온다.
        DbConnInfo dbInfo = loadDbConnInfo();
        
        // servterType에 따른 호스트 정보를 불러온다(전체의 경우 List형태로 둘다 불러옴.)
        List<String> hosts = resolveSshHosts(target, dbInfo);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        String basePath = ConstUtil.CONFIG_DB_BAK_PATH;
        String backupDir = joinPath(basePath, "backup");

        BackupResult result = null;

        for (String sshHost : hosts) {
            // host별로 key를 다르게 (덮어쓰기 방지) => all 선택 케이스
            String hostTag = (sshHost.equals(dbInfo.host) ? "NA" : "CDS");
            
            String backupKey = hostTag+ "_" + timestamp;

            String outFile = joinPath(backupDir, backupKey + ".sql");

            // backup 디렉토리 존재 여부 후 존재하지 않으면 mkdir
            ensureRemoteBackupDir(sshHost, dbInfo.user, sshPassword, backupDir);

            // 여기서 "policy만" 덤프하려면 runMysqlDumpOverSsh 내부에서 --tables policy 넣거나,
            //    파라미터로 tableName을 받아서 구성해야 함.
            runMysqlDumpOverSsh(sshHost, dbInfo, target.dbName, outFile, sshPassword, serverType);

            // 2) 히스토리 insert는 별도 처리 (여기서 실패하면 SSH_AUTH로 오판됨.)
            try {
                insertDbBackupHistory(serverType, backupDir, backupKey);
            } catch (Exception ex) {
                logger.error("insertDbBackupHistory failed. backupKey={}", backupKey, ex);
            }

            result = new BackupResult("success", backupKey, backupDir, outFile, target);
        }

        return result; // 또는 결과를 리스트로 묶어 반환하는 게 더 정확함
    }


    /** 복구 실행 */
    public RestoreResult restoreByIdx(int idx, String sshPassword) throws Exception {
        DbBackupManagementVO bak = dbBackupMapper.selectDbBackupByIdx(idx);
        if (bak == null) {
            return RestoreResult.fail("Backup record not found. idx=" + idx);
        }

        // 파일명
        String backupKey = bak.getBackup_key();
        
        // 파일 경로
        String sqlFilePath = joinPath(bak.getPath(), backupKey + ".sql");

        RestoreTarget target = resolveTargetFromBackupKey(backupKey);

        DbConnInfo dbInfo = loadDbConnInfo();

        List<RestoreTarget> targets =
                (target == RestoreTarget.ALL)
                        ? Arrays.asList(RestoreTarget.NA, RestoreTarget.CDS)
                        : Collections.singletonList(target);

        List<String> failed = new ArrayList<>();

        for (RestoreTarget t : targets) {
        	
        	// all 선택의 케이스인 경우 host가 두개 필요하기 때문에 List로 host정보를 불러온다.
            List<String> hosts = resolveSshHosts(t, dbInfo);
            String dbName = resolveDbName(t);

            for (String host : hosts) {
                try {
                	logger.info("host : " + host+", sshPassword : " + sshPassword+", sqlFilePath : " + sqlFilePath);
                    assertRemoteFileExists(host, "root", sshPassword, sqlFilePath);
                    dropPolicyTable(host, dbInfo, dbName, sshPassword);
                    runMysqlRestore(host, dbInfo, dbName, sqlFilePath, sshPassword);
                } catch (Exception ex) {
                    if (isJschAuthFail(ex)) failed.add(t.name() + "@" + host + "(AUTH_FAIL)");
                    else if (isSshConnectFail(ex)) failed.add(t.name() + "@" + host + "(CONNECT_FAIL)");
                    else failed.add(t.name() + "@" + host + "(FAIL)");
                }
            }
        }
        if (!failed.isEmpty()) {
            return RestoreResult.partialFail("Restore failed: " + String.join(", ", failed));
        }

        return RestoreResult.success("success");
    }

    /* =========================
     * Error classifiers (컨트롤러/서비스 공통 사용)
     * ========================= */

    public static boolean isJschAuthFail(Throwable t) {
        return hasThrowableWithMessage(t, JSchException.class, "Auth fail");
    }

    public static boolean isSshConnectFail(Throwable t) {
        Throwable cur = t;
        while (cur != null) {
            if (cur instanceof java.net.ConnectException) return true;
            if (cur instanceof java.net.NoRouteToHostException) return true;
            if (cur instanceof java.net.SocketTimeoutException) return true;
            if (cur instanceof java.net.UnknownHostException) return true;

            String m = String.valueOf(cur.getMessage()).toLowerCase();
            if (m.contains("connection refused")) return true;
            if (m.contains("connect timed out")) return true;
            if (m.contains("no route to host")) return true;
            if (m.contains("socket is not established")) return true;
            if (m.contains("timeout")) return true;

            cur = cur.getCause();
        }
        return false;
    }

    public static boolean hasThrowableWithMessage(Throwable t, Class<? extends Throwable> type, String contains) {
        String needle = contains.toLowerCase();
        while (t != null) {
            if (type.isInstance(t)) {
                String msg = String.valueOf(t.getMessage()).toLowerCase();
                if (msg.contains(needle)) return true;
            }
            t = t.getCause();
        }
        return false;
    }

    public interface HostResolvableTarget<T extends Enum<T>> {
        List<T> expand(); // ALL이면 [NA, CDS], 아니면 [this]
    }
    /*
     * 백업할 경로에 해당 폴더가 있는지 없는지 체크 후 없으면 생성 있으면 그대로 둠.
     */
    public void ensureRemoteBackupDir(String sshHost, String sshUser, String sshPassword, String backupDir) throws Exception {
        String cmd = String.format("mkdir -p %s", ConfigUtil.shQuote(backupDir));
        logger.info("ensure backup dir cmd : {}", cmd);
        ConfigUtil.sshExec(sshHost, sshUser, sshPassword, cmd);
    }

    public String resolveSshHost(BackupTarget target, DbConnInfo dbInfo) throws Exception {
        if (target == BackupTarget.CDS) {
            return CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
        } 
        return dbInfo.host;
    }

    public void runMysqlDumpOverSsh(String sshHost, DbConnInfo dbInfo,String dbName,String outFile, String sshPassword,String serverType) throws Exception {

		// 공통 테이블
		List<String> tables = new ArrayList<>(Arrays.asList(
			"policy",
			"snat_ip",
			"filter_src",
			"config_proxy",
			"protocol_version",
			"policy_duplicate"
		));
		
		// 서버 타입별 테이블 분기
		if("1".equalsIgnoreCase(serverType)) {
			// cds는 ipmac 사용
			tables.add("ipmac");     
		} 
		if("2".equalsIgnoreCase(serverType)) {
			// na는 policy_ip 사용
			tables.add("policy_ip");  
		}
		
		String tableArgs = String.join(" ", tables);
		
		String cmd = String.format(
			"MYSQL_PWD=%s mysqldump -P %d -u %s " +
			"--single-transaction --routines --triggers %s %s > %s",
			ConfigUtil.shQuote(dbInfo.password),
			dbInfo.port,
			ConfigUtil.shQuote(dbInfo.user),
			ConfigUtil.shQuote(dbName),
			tableArgs,
			ConfigUtil.shQuote(outFile)
		);
		
		logger.info("cmd : {}", maskMysqlPwd(cmd));
		ConfigUtil.sshExec(sshHost, dbInfo.user, sshPassword, cmd);
    }


    public String maskMysqlPwd(String cmd) {
        return cmd.replaceAll("MYSQL_PWD=('[^']*'|\"[^\"]*\"|\\S+)", "MYSQL_PWD='****'");
    }

    public void insertDbBackupHistory(String serverType, String path, String backupKey) throws Exception {
        DbBackupManagementVO vo = new DbBackupManagementVO();
        vo.setServer_type(Integer.parseInt(serverType));
        vo.setPath(path);
        vo.setBackup_key(backupKey);
        vo.setEnd_date(LocalDateTime.now().plusDays(30).toString());
        dbBackupMapper.insertDbBackup(vo);
    }

    public DbConnInfo loadDbConnInfo() {
        String user = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria_root", "user"), "root").split(",")[0];
        String host = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria_root", "host"), "localhost").split(",")[0];
        String password = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria_root", "password"), "").split(",")[0];
        int port = Integer.parseInt(CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria_root", "port"), "3306").split(",")[0]);
        return new DbConnInfo(user, host, password, port);
    }

    // 파일 경로를 "/" 기준으로 불러온다.
    public String joinPath(String dir, String file) {
        if (dir == null || dir.isEmpty()) return file;
        if (file == null || file.isEmpty()) return dir;
        dir = dir.replaceAll("/+$", "");
        file = file.replaceAll("^/+", "");
        return dir + "/" + file;
    }

    
    // ssh를 통해 서버에 접속했을때 파일의 존재를 체크한다.
    public void assertRemoteFileExists(String host, String sshUser, String sshPassword, String filePath) throws Exception {
        String cmd = String.format("test -f %s && echo OK || echo NO", ConfigUtil.shQuote(filePath));
        String out = ConfigUtil.sshExec(host, sshUser, sshPassword, cmd);

        if (out == null) {
            throw new IllegalStateException("SSH exec returned null");
        }
        out = out.trim();

        if (!out.equals("OK")) {
            throw new IllegalStateException("SQL file not found or not accessible. host=" + host +
                    ", user=" + sshUser + ", path=" + filePath + ", out=[" + out + "]");
        }
    }
    
    private void dropPolicyTable(String host, DbConnInfo dbInfo, String dbName, String sshPassword) throws Exception {
        String dropCmd = String.format(
            "MYSQL_PWD=%s mysql -P %d -u %s %s -e %s",
            ConfigUtil.shQuote(dbInfo.password),
            dbInfo.port,
            ConfigUtil.shQuote(dbInfo.user),
            ConfigUtil.shQuote(dbName),
            ConfigUtil.shQuote("DROP TABLE IF EXISTS policy;")
        );
        ConfigUtil.sshExec(host, dbInfo.user, sshPassword, dropCmd);
    }


    public void runMysqlRestore(String host, DbConnInfo dbInfo, String dbName, String sqlFilePath, String sshPassword) throws Exception {
        String restoreCmd = String.format(
                "MYSQL_PWD=%s mysql -P %d -u %s %s < %s",
                ConfigUtil.shQuote(dbInfo.password),
                dbInfo.port,
                ConfigUtil.shQuote(dbInfo.user),
                ConfigUtil.shQuote(dbName),
                ConfigUtil.shQuote(sqlFilePath)
        );

        logger.info("restoreCmd : {}", maskMysqlPwd(restoreCmd));
        ConfigUtil.sshExec(host, dbInfo.user, sshPassword, restoreCmd);
    }

    public RestoreTarget resolveTargetFromBackupKey(String backupKey) {
        if (backupKey == null || !backupKey.contains("_")) {
            throw new IllegalArgumentException("Invalid backup_key: " + backupKey);
        }
        String prefix = backupKey.substring(0, backupKey.indexOf('_')).toUpperCase();

        switch (prefix) {
            case "NA":  return RestoreTarget.NA;
            case "CDS": return RestoreTarget.CDS;
            case "ALL": return RestoreTarget.ALL;
            default:
                throw new IllegalArgumentException("Unknown backup_key prefix: " + prefix + " (backup_key=" + backupKey + ")");
        }
    }

    
    // 여기서 Enum은 서버 타겟을 의미함.
    public <T extends Enum<T> & HostResolvableTarget<T>> List<String> resolveSshHosts(
            T target,
            DbConnInfo dbInfo
    ) throws Exception {

        List<String> hosts = new ArrayList<>();

        // expand 함수를 통해 all이 타겟인 경우 cds와 na의 두개의 호스트를 List에 담는다. 
        for (T t : target.expand()) {
            String host;
            // enum 타입별로 CDS host를 구하는 방법이 다르면 여기서 분기
            // (BackupTarget/RestoreTarget이 구조가 같으면 아래처럼 instanceof로 OK)
            if ((t instanceof BackupTarget bt && bt == BackupTarget.CDS) ||
                (t instanceof RestoreTarget rt && rt == RestoreTarget.CDS)) {
                host = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
            } else {
                host = dbInfo.host; // NA
            }

            if (host != null) {
                host = host.trim();
                
                // 리스트에 넣는 역할.
                if (!host.isEmpty()) hosts.add(host);
            }
        }

        // 중복 제거
        return hosts.stream().distinct().toList();
    }



    public String resolveDbName(RestoreTarget t) {
        if (t == RestoreTarget.CDS) return ConstUtil.CONFIG_DBNAME_CDS;
        return ConstUtil.CONFIG_DBNAME_NA;
    }

    /* =========================
     * server Types
     * ========================= */
 
    public enum BackupTarget implements HostResolvableTarget<BackupTarget> {
        NA("2", MsgUtil.getCodeMsg("TX272"), ConstUtil.CONFIG_DBNAME_NA),
        CDS("1", MsgUtil.getCodeMsg("TX273"), ConstUtil.CONFIG_DBNAME_CDS),

        // ALL은 실제 DB/호스트 대상이 아니라 "그룹"이라서 dbName 없음
        ALL("0", "ALL", null, new BackupTarget[]{NA, CDS});

        public final String serverType;
        public final String codeMsg;
        public final String dbName;
        private final BackupTarget[] children;

        BackupTarget(String serverType, String codeMsg, String dbName) {
            this(serverType, codeMsg, dbName, new BackupTarget[0]);
        }

        BackupTarget(String serverType, String codeMsg, String dbName, BackupTarget[] children) {
            this.serverType = serverType;
            this.codeMsg = codeMsg;
            this.dbName = dbName;
            this.children = children;
        }

        /** 실행 단위 타겟들 반환 (ALL이면 NA+CDS, 그 외는 자기 자신) */
        public List<BackupTarget> expand() {
            if (this == ALL) return Arrays.asList(children);
            return List.of(this);
        }

        public static BackupTarget from(String serverType) {
            return switch (serverType) {
                case "0" -> ALL;
                case "1" -> CDS;
                case "2" -> NA;
                default -> throw new IllegalArgumentException("Unknown server_type: " + serverType);
            };
        }
    }


    public enum RestoreTarget implements HostResolvableTarget<RestoreTarget> {
        NA("2"), CDS("1"), ALL("0");

        public final String serverType;
        RestoreTarget(String serverType){ this.serverType = serverType; }

        /* ALL의 경우 실제 서버가 아니라 NA와 CDS 둘다 사용하는 것을 의미함(그럴 경우 복구할 때 각각 서버에 접속해야하기 때문에 ALL의 경우 무조건 리스트 처리하기 위한 방법
         * 
         * 이 expand는 결국 복구나, 백업할 때 서버에 동시에 각각 접속하기 위한 수단
         */
        @Override 
        public List<RestoreTarget> expand() {
            return this == ALL ? List.of(NA, CDS) : List.of(this);
        }
    }

    public static class DbConnInfo {
        final String user;
        final String host;
        final String password;
        final int port;

        DbConnInfo(String user, String host, String password, int port) {
            this.user = user;
            this.host = host;
            this.password = password;
            this.port = port;
        }
    }

    public static class BackupResult {
        public final String result;
        public final String backupKey;
        public final String backupDir;
        public final String outFile;
        public final BackupTarget target;

        public BackupResult(String result, String backupKey, String backupDir, String outFile, BackupTarget target) {
            this.result = result;
            this.backupKey = backupKey;
            this.backupDir = backupDir;
            this.outFile = outFile;
            this.target = target;
        }
    }

    public static class RestoreResult {
        public final String result;
        public final String msg;

        public RestoreResult(String result, String msg) {
            this.result = result;
            this.msg = msg;
        }

        public static RestoreResult success(String msg) { return new RestoreResult("success", msg); }
        public static RestoreResult fail(String msg) { return new RestoreResult("fail", msg); }
        public static RestoreResult partialFail(String msg) { return new RestoreResult("partial_fail", msg); }
    }
    
}
