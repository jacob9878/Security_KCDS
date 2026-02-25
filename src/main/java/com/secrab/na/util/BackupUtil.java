package com.secrab.na.util;

import com.secrab.na.mapper.na.DbBackupMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.vo.DbBackupManagementVO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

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
    public BackupResult backupPolicy(String serverType, String dbPassword) throws Exception {
        BackupTarget group = BackupTarget.from(serverType);
        DbConnInfo dbInfo = loadDbConnInfo();

        // ALL이면 [NA host, CDS host] 혹은 반대 순서 가능
        List<String> hosts = resolveDbHosts(group, dbInfo);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String basePath = ConstUtil.CONFIG_DB_BAK_PATH;

        ensureBackupDir(basePath);

        // ALL일 때 저장/표시용 키(한 컬럼)
        String cdsKey = null;
        String naKey  = null;
        String displayKey = null;

        if (group == BackupTarget.ALL) {
            cdsKey = "cds_" + timestamp;
            naKey  = "na_"  + timestamp;
            displayKey = cdsKey + ", " + naKey;  // 화면 요구사항 그대로
        }

        // 단일(NA/CDS)일 때 사용할 key, 그리고 대표 outFile
        String singleFileKey = null;
        String representativeOutFile = null;

        // (선택) ALL일 때 실제 파일 경로를 담고 싶으면 리스트로 보관
        // List<String> allOutFiles = new ArrayList<>();

        for (String dbhost : hosts) {

            boolean isNaHost = dbhost.equals(dbInfo.host);

            // 실행 타겟 결정: ALL이면 host에 따라 NA/CDS로 결정, 단일이면 group 자체
            BackupTarget execTarget;
            if (group == BackupTarget.ALL) {
                execTarget = isNaHost ? BackupTarget.NA : BackupTarget.CDS;
            } else {
                execTarget = group; // NA or CDS
            }

            // 파일명 키 결정
            String fileKey;
            if (group == BackupTarget.ALL) {
                fileKey = (execTarget == BackupTarget.NA) ? naKey : cdsKey; // host별 분리
            } else {
                fileKey = execTarget.codeMsg + "_" + timestamp; // 단일일 때 기존 규칙 유지
                singleFileKey = fileKey;                        // 루프 밖 insert를 위한 보관
            }

            String outFile = basePath + fileKey + ".sql";

            // dump 실행 (dbName은 execTarget 기준)
            runMysqlDump(dbInfo, dbPassword, dbhost, execTarget.dbName, outFile, getPolicyRelatedTables(execTarget.serverType));

            // 결과용 대표 outFile 세팅
            if (representativeOutFile == null) {
                representativeOutFile = outFile;
            }

            // (선택) ALL일 때 파일들 보관
            // allOutFiles.add(outFile);
        }

        // insert는 루프 밖에서 딱 1번만 (항상 NA DB에 저장되는 구현이어야 함)
        String keyToSave = (group == BackupTarget.ALL) ? displayKey : singleFileKey;

        try {
            insertDbBackupHistory(serverType, basePath, keyToSave);
        } catch (Exception ex) {
            logger.error("insertDbBackupHistory failed. backupKey={}", keyToSave, ex);
            return new BackupResult("fail", keyToSave, basePath, representativeOutFile, group);
        }

        return new BackupResult("success", keyToSave, basePath, representativeOutFile, group);
    }


    /** 선택된 테이블로 백업 (UI에서 호출) */
    public BackupResult backupPolicy(String serverType, String dbPassword, List<String> naTables, List<String> cdsTables) throws Exception {
        BackupTarget group = BackupTarget.from(serverType);
        DbConnInfo dbInfo = loadDbConnInfo();
        List<String> hosts = resolveDbHosts(group, dbInfo);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String basePath = ConstUtil.CONFIG_DB_BAK_PATH;
        ensureBackupDir(basePath);

        String cdsKey = null;
        String naKey  = null;
        String displayKey = null;

        if (group == BackupTarget.ALL) {
            cdsKey = "cds_" + timestamp;
            naKey  = "na_"  + timestamp;
            displayKey = cdsKey + ", " + naKey;
        }

        String singleFileKey = null;
        String representativeOutFile = null;

        for (String dbhost : hosts) {
            boolean isNaHost = dbhost.equals(dbInfo.host);
            BackupTarget execTarget;
            if (group == BackupTarget.ALL) {
                execTarget = isNaHost ? BackupTarget.NA : BackupTarget.CDS;
            } else {
                execTarget = group;
            }

            String fileKey;
            if (group == BackupTarget.ALL) {
                fileKey = (execTarget == BackupTarget.NA) ? naKey : cdsKey;
            } else {
                fileKey = execTarget.codeMsg + "_" + timestamp;
                singleFileKey = fileKey;
            }

            String outFile = basePath + fileKey + ".sql";

            // 선택된 테이블 결정 (비어있으면 기본 테이블 사용)
            List<String> tablesToBackup = (execTarget == BackupTarget.NA)
                    ? (naTables != null && !naTables.isEmpty() ? naTables : getPolicyRelatedTables(execTarget.serverType))
                    : (cdsTables != null && !cdsTables.isEmpty() ? cdsTables : getPolicyRelatedTables(execTarget.serverType));

            runMysqlDump(dbInfo, dbPassword, dbhost, execTarget.dbName, outFile, tablesToBackup);

            if (representativeOutFile == null) {
                representativeOutFile = outFile;
            }
        }

        String keyToSave = (group == BackupTarget.ALL) ? displayKey : singleFileKey;

        try {
            insertDbBackupHistory(serverType, basePath, keyToSave);
        } catch (Exception ex) {
            logger.error("insertDbBackupHistory failed. backupKey={}", keyToSave, ex);
            return new BackupResult("fail", keyToSave, basePath, representativeOutFile, group);
        }

        return new BackupResult("success", keyToSave, basePath, representativeOutFile, group);
    }

    //전체 복구 진행
    private void restoreAll(DbBackupManagementVO bak,DbConnInfo dbInfo,String dbpassword, List<String> failed) {
		
		String backupKey = bak.getBackup_key();
		
		String cdsKey = findKeyByPrefix(backupKey, "cds_");
		String naKey  = findKeyByPrefix(backupKey, "na_");
		
		if (cdsKey == null || naKey == null) {
		throw new IllegalArgumentException("Invalid ALL backup_key format: " + backupKey);
		}
		restoreOneTarget(RestoreTarget.CDS, cdsKey, bak, dbInfo, dbpassword, failed);
		restoreOneTarget(RestoreTarget.NA,  naKey,  bak, dbInfo, dbpassword, failed);
    }
    
    private void restoreSingle(RestoreTarget target,DbBackupManagementVO bak,DbConnInfo dbInfo,String dbpassword, List<String> failed) {
    	String backupKey = bak.getBackup_key();
		restoreOneTarget(target, backupKey, bak, dbInfo, dbpassword, failed);
    }
    
    private void restoreOneTarget(
            RestoreTarget target,
            String keyForFileName,
            DbBackupManagementVO bak,
            DbConnInfo dbInfo,
            String dbpassword,
            List<String> failed) {

        List<String> hosts;

        try {
            hosts = resolveDbHosts(target, dbInfo);
            String dbName = resolveDbName(target);
            String sqlFilePath = joinPath(bak.getPath(), keyForFileName + ".sql");

            // 파일 존재 체크
            try {
                assertLocalFileExists(sqlFilePath);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
                failed.add(target.name() + "@FILE_NOT_FOUND");
                return;
            }

            for (int i = 0; i < hosts.size(); i++) {
                String host = hosts.get(i);
                try {
                    runMysqlRestore(host, dbInfo, dbpassword, dbName, sqlFilePath);
                } catch (Exception ex) {
                    // 비밀번호 오류면 즉시 사용자에게 알려야 함
                    if (isPasswordAuthError(ex.getMessage())) {
                        logger.warn("Password authentication failed. target={}, host={}", target, host);
                        failed.add(MsgUtil.getCodeMsg("AL015"));
                    }

                    logger.error(ex.getMessage(), ex);
                    failed.add(target.name() + "@" + host);
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            failed.add(target.name() + "@UNKNOWN_ERROR");
        }
    }
    
    /** 복구 실행 */
    public RestoreResult restoreByIdx(int idx, String dbpassword) throws Exception {
        DbBackupManagementVO bak = dbBackupMapper.selectDbBackupByIdx(idx);
        if (bak == null) return RestoreResult.fail("Backup record not found. idx=" + idx);

        String backupKey = bak.getBackup_key();
        RestoreTarget target = resolveTargetFromBackupKey(backupKey);
        DbConnInfo dbInfo = loadDbConnInfo();

        List<String> failed = new ArrayList<>();

        try {
            if (target == RestoreTarget.ALL) restoreAll(bak, dbInfo, dbpassword, failed);
            else restoreSingle(target, bak, dbInfo, dbpassword, failed);
        } catch (IllegalArgumentException e) {
            // 비밀번호 오류 메시지 그대로 사용자에게
            if (MsgUtil.getCodeMsg("AL015").equals(e.getMessage())) {
                return RestoreResult.fail(e.getMessage());
            }
            throw e;
        }

        if (!failed.isEmpty()) {
            return RestoreResult.partialFail("Restore failed: " + String.join(", ", failed));
        }
        return RestoreResult.success("success");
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
    public void ensureBackupDir(String backupDir) throws Exception {
    	Files.createDirectories(Path.of(backupDir));
    }


    public String resolveDbHost(BackupTarget target, DbConnInfo dbInfo) throws Exception {
        if (target == BackupTarget.CDS) {
            return CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
        } 
        return dbInfo.host;
    }

    public void runMysqlDump(DbConnInfo dbInfo, String dbpassword, String dbhost, String dbName, String outFile, List<String> tables) throws Exception {

        // mysqldump 커맨드 (shell 없이 안전하게)
        List<String> cmd = new ArrayList<>();
        cmd.add("mysqldump");

        // 원격 DB면 host 꼭 포함 (네가 성공한 케이스)
        if (dbhost != null && !dbhost.isBlank()) {
            cmd.add("-h"); cmd.add(dbhost.trim());
        }

        cmd.add("-P"); cmd.add(String.valueOf(dbInfo.port));
        cmd.add("-u"); cmd.add(dbInfo.user);

        cmd.add("--single-transaction");
        cmd.add("--routines");
        cmd.add("--triggers");

        // SSL 옵션 (네가 성공한 옵션 그대로)
        // (ca도 필요하면 여기에 추가)
        if (dbInfo.sslCertPath != null && !dbInfo.sslCertPath.isBlank()) {
            cmd.add("--ssl-cert=" + dbInfo.sslCertPath.trim());
        }
        if (dbInfo.sslKeyPath != null && !dbInfo.sslKeyPath.isBlank()) {
            cmd.add("--ssl-key=" + dbInfo.sslKeyPath.trim());
        }
        if (dbInfo.sslCaPath != null && !dbInfo.sslCaPath.isBlank()) {
            cmd.add("--ssl-ca=" + dbInfo.sslCaPath.trim());
        }
        cmd.add(dbName);

        // 테이블 args는 "한 덩어리 문자열"로 넣으면 mysqldump가 1개 인자로 받아버림
        // 그래서 테이블을 각각 인자로 넣어야 가장 안전함
        for (String t : tables) {
            cmd.add(t); // 백틱/이스케이프 없이 "이름"만 넣는 게 보통 안전
        }

        logger.info("cmd : " + cmd.toString());
        
        ProcessBuilder pb = new ProcessBuilder(cmd);

        // 비번은 커맨드에 넣지 말고 env로
        pb.environment().put("MYSQL_PWD", dbpassword);

        pb.redirectOutput(new File(outFile));                 // dump 내용
        pb.redirectError(new File(outFile + ".err"));         // 에러 로그

        Process process = pb.start();
        int exitCode = process.waitFor();

        File err = new File(outFile + ".err");
        String errMsg = "";
        try {
            if (err.exists()) {
                errMsg = java.nio.file.Files.readString(err.toPath());
            }
        } catch (Exception ignore) {}

        if (exitCode != 0) {

            // 비밀번호 오류면 명확한 예외로
            if (isPasswordAuthError(errMsg)) {
                throw new IllegalArgumentException(MsgUtil.getCodeMsg("AL015"));
            }

            // 그 외 mysqldump 실패
            throw new RuntimeException(
                "mysqldump failed. exitCode=" + exitCode +
                "\nCMD=" + cmd +
                "\nERR=" + errMsg
            );
        }
    }



    // 백업, 복구 둘다 사용됨.(공통 테이블은 같이 넣고 다른 테이블만 나눔.)
    private List<String> getPolicyRelatedTables(String serverType) {
        List<String> tables = new ArrayList<>(Arrays.asList(
            "policy",
            "snat_ip",
            "config_proxy"
        ));

        if ("1".equalsIgnoreCase(serverType)) {
            tables.add("ipmac");      // CDS
        }
        if ("2".equalsIgnoreCase(serverType)) {
            tables.add("policy_ip");  // NA
            tables.add("protocol_version");
            tables.add("policy_duplicate");
            tables.add("filter_src");
        }
        return tables;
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

        String user = CommonUtil.getStringDefault(
                ConfigUtil.getConfigDataValue("maria", "user"), "root"
        ).split(",")[0].trim();

        String host = CommonUtil.getStringDefault(
                ConfigUtil.getConfigDataValue("maria", "host"), "localhost"
        ).split(",")[0].trim();

        String password = CommonUtil.getStringDefault(
                ConfigUtil.getConfigDataValue("maria", "password"), ""
        ).split(",")[0];

        int port = Integer.parseInt(CommonUtil.getStringDefault(
                ConfigUtil.getConfigDataValue("maria", "port"), "3306"
        ).split(",")[0].trim());

        String sslCert = CommonUtil.getStringDefault(
                ConfigUtil.getConfigDataValue("maria", "ssl-cert"), ""
        ).split(",")[0].trim();

        String sslKey = CommonUtil.getStringDefault(
                ConfigUtil.getConfigDataValue("maria", "ssl-key"), ""
        ).split(",")[0].trim();

        String sslCa = CommonUtil.getStringDefault(
                ConfigUtil.getConfigDataValue("maria", "ssl-ca"), ""
        ).split(",")[0].trim();

        DbConnInfo.Builder b = DbConnInfo.builder()
                .user(user)
                .host(host)
                .password(password)
                .port(port)
                .sslCertPath(sslCert)
                .sslKeyPath(sslKey)
                .sslCaPath(sslCa);

        return b.build();
    }


    // 파일 경로를 "/" 기준으로 불러온다.
    public String joinPath(String dir, String file) {
        if (dir == null || dir.isEmpty()) return file;
        if (file == null || file.isEmpty()) return dir;
        dir = dir.replaceAll("/+$", "");
        file = file.replaceAll("^/+", "");
        return dir + "/" + file;
    }

    
    // 서버에 접속했을때 파일의 존재를 체크한다.
    public void assertLocalFileExists(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("filePath is null or empty");
        }

        Path path = Paths.get(filePath);

        // 존재 여부
        if (!Files.exists(path)) {
            throw new IllegalStateException("File does not exist. path=" + filePath);
        }

        // 일반 파일인지 (디렉토리 X)
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException("Path is not a regular file. path=" + filePath);
        }

        // 읽기 권한
        if (!Files.isReadable(path)) {
            throw new IllegalStateException("File is not readable. path=" + filePath);
        }
    }

    public void runMysqlRestore(String host, DbConnInfo dbInfo, String dbPassword, String dbName, String sqlFilePath) throws Exception {
    	// 1) 입력 파일 체크
        Path p = Path.of(sqlFilePath);
        if (!Files.exists(p)) {
            throw new IllegalStateException("SQL file does not exist. path=" + sqlFilePath);
        }
        if (!Files.isRegularFile(p)) {
            throw new IllegalStateException("Not a regular file. path=" + sqlFilePath);
        }
        if (!Files.isReadable(p)) {
            throw new IllegalStateException("SQL file not readable. path=" + sqlFilePath);
        }

        // 2) mysql 커맨드 구성 (shell 없이 안전하게)
        List<String> cmd = new ArrayList<>();
        cmd.add("mysql");
        
        // 원격 DB 접속 (네가 성공한 케이스)
        if (host != null && !host.isBlank()) {
            cmd.add("-h"); cmd.add(host);
        }

        cmd.add("-P"); cmd.add(String.valueOf(dbInfo.port));
        cmd.add("-u"); cmd.add(dbInfo.user);

        // (중요) DB 지정: "mysql ... dbname"
        cmd.add(dbName);

        // SSL 옵션 (dump와 동일한 패턴)
        if (dbInfo.sslCertPath != null && !dbInfo.sslCertPath.isBlank()) {
            cmd.add("--ssl-cert=" + dbInfo.sslCertPath.trim());
        }
        if (dbInfo.sslKeyPath != null && !dbInfo.sslKeyPath.isBlank()) {
            cmd.add("--ssl-key=" + dbInfo.sslKeyPath.trim());
        }
        if (dbInfo.sslCaPath != null && !dbInfo.sslCaPath.isBlank()) {
            cmd.add("--ssl-ca=" + dbInfo.sslCaPath.trim());
        }

        ProcessBuilder pb = new ProcessBuilder(cmd);

        // 3) 비번은 env로 (커맨드에 -pxxx 넣지 않음)
        pb.environment().put("MYSQL_PWD", dbPassword);

        // stderr 처리: 한 군데로 합치기
        pb.redirectErrorStream(true);

        // 4) 프로세스 시작
        Process process = pb.start();

        // 5) .sql 파일 내용을 mysql stdin으로 밀어넣기 (= "< sqlFilePath" 대체)
        try (OutputStream procIn = process.getOutputStream();
             InputStream fileIn = new BufferedInputStream(new FileInputStream(sqlFilePath))) {

            fileIn.transferTo(procIn);
            // procIn 닫혀야 mysql이 EOF를 받고 종료함
        }

        // 6) 에러/로그 읽기 (실패 시 메시지에 포함)
        String output;
        try (InputStream is = process.getInputStream()) {
            output = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException(
                    "mysql restore failed. exitCode=" + exitCode +
                    ", cmd=" + cmd +
                    ", output=\n" + output
            );
        }
    }

    // 앞에 붙은게 ALL, CDS, NA인지 체크하는 로직
    public RestoreTarget resolveTargetFromBackupKey(String backupKey) {
        if (backupKey == null) {
            throw new IllegalArgumentException("Invalid backup_key: null");
        }
        String s = backupKey.trim();

        // "cds_..., na_..."면 ALL
        if (s.indexOf(',') >= 0) {
            return RestoreTarget.ALL;
        }

        if (!s.contains("_")) {
            throw new IllegalArgumentException("Invalid backup_key: " + backupKey);
        }

        String prefix = s.substring(0, s.indexOf('_')).toUpperCase();

        if ("NA".equals(prefix))  return RestoreTarget.NA;
        if ("CDS".equals(prefix)) return RestoreTarget.CDS;
        if ("ALL".equals(prefix)) return RestoreTarget.ALL;

        throw new IllegalArgumentException("Unknown backup_key prefix: " + prefix + " (backup_key=" + backupKey + ")");
    }


    
    private String[] splitKeys(String backupKey) {
        if (backupKey == null) return new String[0];
        return backupKey.split(",");
    }

    private String findKeyByPrefix(String backupKey, String prefixLower) {
        String[] parts = splitKeys(backupKey);
        for (int i = 0; i < parts.length; i++) {
            String k = parts[i].trim();
            if (k.toLowerCase().startsWith(prefixLower)) {
                return k;
            }
        }
        return null;
    }


    
    // 여기서 Enum은 서버 타겟을 의미함.
    public <T extends Enum<T> & HostResolvableTarget<T>> List<String> resolveDbHosts(
            T target,
            DbConnInfo dbInfo
    ) throws Exception {

        List<String> hosts = new ArrayList<>();

        // expand 함수를 통해 all이 타겟인 경우 cds와 na의 두개의 호스트를 List에 담는다. 
        for (T t : target.expand()) {
            String host = null;
            // enum 타입별로 CDS host를 구하는 방법이 다르면 여기서 분기
            // (BackupTarget/RestoreTarget이 구조가 같으면 아래처럼 instanceof로 OK) => 클래스 여부 체크
            if ((t instanceof BackupTarget bt && bt != BackupTarget.CDS) ||
                (t instanceof RestoreTarget rt && rt != RestoreTarget.CDS)) {
                host = dbInfo.host; // NA
            } 
            if((t instanceof BackupTarget bt && bt != BackupTarget.NA) ||
                    (t instanceof RestoreTarget rt && rt != RestoreTarget.NA)){
            	  host = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost"); //CDS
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
        NA("2", MsgUtil.getCodeMsg("TX272"), ConstUtil.CONFIG_DBNAME_NA, "NA", "na"),
        CDS("1", MsgUtil.getCodeMsg("TX273"), ConstUtil.CONFIG_DBNAME_CDS, "CDS", "cds"),

        // ALL: 논리 그룹 (실행 불가), children만 가짐
        ALL("0", "ALL", null, null, null, new BackupTarget[]{NA, CDS});

        public final String serverType;
        public final String codeMsg;
        public final String dbName;

        // 저장/표시용 메타 (실행 타겟에만 의미 있음)
        private final String dirName;     // 예: "NA", "CDS"
        private final String filePrefix;  // 예: "na", "cds"

        private final BackupTarget[] children;

        BackupTarget(String serverType, String codeMsg, String dbName,
                     String dirName, String filePrefix) {
            this(serverType, codeMsg, dbName, dirName, filePrefix, new BackupTarget[0]);
        }

        BackupTarget(String serverType, String codeMsg, String dbName,
                     String dirName, String filePrefix, BackupTarget[] children) {
            this.serverType = serverType;
            this.codeMsg = codeMsg;
            this.dbName = dbName;
            this.dirName = dirName;
            this.filePrefix = filePrefix;
            this.children = children;
        }

        /** 실행 단위 타겟들 반환 (ALL이면 NA+CDS, 그 외는 자기 자신) */
        public List<BackupTarget> expand() {
            return (this == ALL) ? Arrays.asList(children) : List.of(this);
        }

        /** 실제 실행 가능한 타겟인가? (ALL은 false) */
        public boolean isExecutable() {
            return this != ALL;
        }

        /** 서버별 저장 폴더명 (ALL 호출하면 예외로 실수 방지) */
        public String dirName() {
            if (!isExecutable()) throw new IllegalStateException("ALL has no dirName");
            return dirName;
        }

        /** 파일 prefix (ALL 호출하면 예외로 실수 방지) */
        public String filePrefix() {
            if (!isExecutable()) throw new IllegalStateException("ALL has no filePrefix");
            return filePrefix;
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

    
    private boolean isPasswordAuthError(String ex) {
        if (ex == null) {
        	return false;
        }
        return ex.contains("access denied")
	            || ex.contains("using password")
	            || ex.contains("authentication failed")
	            || ex.contains("auth fail")
	            || ex.contains("userauth fail");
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
        private final String user;
        private final String host;
        private final String password;
        private final int port;

        // 선택 (SSL/TLS)
        private final boolean useSsl;
        private final String sslCertPath;
        private final String sslKeyPath;
        private final String sslCaPath;
        private final boolean verifyServerCert; // MariaDB용

        private DbConnInfo(Builder b) {
            this.user = b.user;
            this.host = b.host;
            this.password = b.password;
            this.port = b.port;
            this.useSsl = b.useSsl;
            this.sslCertPath = b.sslCertPath;
            this.sslKeyPath = b.sslKeyPath;
            this.sslCaPath = b.sslCaPath;
            this.verifyServerCert = b.verifyServerCert;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private String user;
            private String host;
            private String password;
            private int port = 3306;

            private boolean useSsl = false;
            private String sslCertPath;
            private String sslKeyPath;
            private String sslCaPath;
            private boolean verifyServerCert = false;

            public Builder user(String user) {
                this.user = user; return this;
            }

            public Builder host(String host) {
                this.host = host; return this;
            }

            public Builder password(String password) {
                this.password = password; return this;
            }

            public Builder port(int port) {
                this.port = port; return this;
            }

            public Builder useSsl(boolean useSsl) {
                this.useSsl = useSsl; return this;
            }

            public Builder sslCertPath(String path) {
                this.sslCertPath = path; return this;
            }

            public Builder sslKeyPath(String path) {
                this.sslKeyPath = path; return this;
            }

            public Builder sslCaPath(String path) {
                this.sslCaPath = path; return this;
            }

            public Builder verifyServerCert(boolean verify) {
                this.verifyServerCert = verify; return this;
            }

            public DbConnInfo build() {
                if (user == null || host == null || password == null) {
                    throw new IllegalStateException("DB user/host/password required");
                }
                if (useSsl) {
                    if (sslCertPath == null || sslKeyPath == null) {
                        throw new IllegalStateException("SSL enabled but cert/key missing");
                    }
                }
                return new DbConnInfo(this);
            }
        }

        // getter만 제공 (immutable 유지)
        public String getUser() { return user; }
        public String getHost() { return host; }
        public String getPassword() { return password; }
        public int getPort() { return port; }
        public boolean isUseSsl() { return useSsl; }
        public String getSslCertPath() { return sslCertPath; }
        public String getSslKeyPath() { return sslKeyPath; }
        public String getSslCaPath() { return sslCaPath; }
        public boolean isVerifyServerCert() { return verifyServerCert; }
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
