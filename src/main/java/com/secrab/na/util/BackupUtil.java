package com.secrab.na.util;

import com.secrab.na.mapper.na.DbBackupMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.vo.DbBackupManagementVO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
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

    public BackupUtil(DbBackupMapper dbBackupMapper, ServerInfoMapper serverInfoMapper) {
        this.dbBackupMapper   = dbBackupMapper;
        this.serverInfoMapper = serverInfoMapper;
    }

    // ==================== 백업 ====================

    /**
     * 단일 타겟(CDS 또는 NA) 백업.
     * tables가 비어 있으면 기본 정책 테이블 사용.
     * DB 비밀번호는 CONFIG_MARIA 설정파일에서 읽어 사용.
     * 백업 파일은 ARIA-256-GCM 으로 암호화 후 .enc 확장자로 저장되며,
     * 암호화 키는 web.conf 의 secretkey 에서 파생한다.
     * 원본 .sql 파일은 암호화 완료 후 삭제된다.
     */
    public BackupResult backupPolicy(BackupTarget target, List<String> tables) {
        if (!target.isExecutable()) {
            throw new IllegalArgumentException("backupPolicy requires executable target (CDS or NA), not ALL");
        }
        // db 정보를 불러온다
        DbConnInfo dbInfo   = loadDbConnInfo();
        String timestamp    = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String basePath     = ConstUtil.CONFIG_DB_BAK_PATH;

        // 경로가 없으면 생성, 있으면 그대로 둠.
        ensureBackupDir(basePath);

        String host = null;
        try {
        	// db host를 불러온다.
            host = resolveDbHost(target, dbInfo);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 백업할 테이블을 셋팅(선택한 테이블을 불러올 수 있으면 tables, 없어서 null이면 기본 정책 테이블만 설정)
        List<String> effectiveTables = (tables != null && !tables.isEmpty())
                ? tables : getPolicyRelatedTables(target);
        String fileKey  = target.filePrefix() + "_" + timestamp;
        String sqlFile  = basePath + fileKey + ".sql";
        String encFile  = basePath + fileKey + ".enc";

        // mysql dump 명령어를 실행한다.
        runMysqlDump(dbInfo, host, target.dbName, sqlFile, effectiveTables);

        // ── ARIA-256-GCM 암호화 (key: web.conf secretkey) ──
        try {
            encryptSqlFile(sqlFile, encFile, timestamp);
        } catch (Exception e) {
            logger.error("SQL 파일 암호화 실패. sqlFile={}", sqlFile, e);
            return new BackupResult("fail", fileKey, basePath, target);
        }

        try {
        	// mysqldump 명령 이력을 db_bak테이블에 남긴다. (암호화 키는 web.conf에서 관리하므로 DB 미저장)
            insertDbBackupHistory(target, basePath, fileKey, "", effectiveTables);
        } catch (Exception ex) {
            logger.error("insertDbBackupHistory failed. backupKey={}", fileKey, ex);
            return new BackupResult("fail", fileKey, basePath, target);
        }

        return new BackupResult("success", fileKey, basePath, target);
    }

    // ==================== 복구 ====================

    /**
     * 복구 실행.
     * DB 비밀번호는 CONFIG_MARIA 설정파일에서 읽어 사용.
     */
    public RestoreResult restoreByIdx(int idx) {
        DbBackupManagementVO bak = null;
		try {
			// 사용자가 선택한 db_bak 이력을 불러온다.(선택한 idx값)
			bak = dbBackupMapper.selectDbBackupByIdx(idx);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        if (bak == null) return RestoreResult.fail("Backup record not found. idx=" + idx);

        // backup_key를 통해 복구할 타겟을 구한다.
        RestoreTarget target = resolveTargetFromBackupKey(bak.getBackup_key());

        // db정보를 불러온다
        DbConnInfo dbInfo    = loadDbConnInfo();

        List<String> failed  = new ArrayList<>();

        try {
            if (target == RestoreTarget.ALL) {
            	// cds, na 둘다 복구
                restoreAll(bak, dbInfo, failed);
            } else {
            	// cds or na 둘중 하나만 복구
                restoreOneTarget(target, bak.getBackup_key(), bak.getPath(), dbInfo, failed);
            }
        } catch (IllegalArgumentException e) {
            logger.error("Invalid backup_key format. idx={}", idx, e);
            return RestoreResult.fail(e.getMessage());
        }

        return failed.isEmpty()
            ? RestoreResult.success("success")
            : RestoreResult.partialFail("Restore failed: " + String.join(", ", failed));
    }

    /** ALL 복구: backup_key에서 cds_, na_ 분리하여 각각 복구 */
    private void restoreAll(DbBackupManagementVO bak, DbConnInfo dbInfo, List<String> failed) {
        String backupKey = bak.getBackup_key();

        String cdsKey = findKeyByPrefix(backupKey, "cds_");
        String naKey  = findKeyByPrefix(backupKey, "na_");

        if (cdsKey == null || naKey == null) {
            throw new IllegalArgumentException("Invalid ALL backup_key format: " + backupKey);
        }

        restoreOneTarget(RestoreTarget.CDS, cdsKey, bak.getPath(), dbInfo, failed);
        restoreOneTarget(RestoreTarget.NA,  naKey,  bak.getPath(), dbInfo, failed);
    }

    /** 단일 타겟 복구 (CDS 또는 NA) */
    private void restoreOneTarget(RestoreTarget target, String keyForFileName, String backupPath,
                                  DbConnInfo dbInfo, List<String> failed) {
        String encFilePath = joinPath(backupPath, keyForFileName + ".enc");

        try {
            assertLocalFileExists(encFilePath);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            logger.error("File check failed. path={}", encFilePath, ex);
            failed.add(target.name() + "@FILE_NOT_FOUND");
            return;
        }

        // ARIA 복호화 (key: web.conf secretkey) → 임시 SQL 파일 → mysql restore
        Path tmpSqlPath = Paths.get(backupPath, keyForFileName + "_restore_tmp.sql");
        try {
            decryptEncFile(encFilePath, tmpSqlPath.toString());
        } catch (Exception e) {
            logger.error("복호화 실패. encFile={}", encFilePath, e);
            failed.add(target.name() + "@DECRYPT_FAILED");
            return;
        }

        String host   = null;
        String dbName = resolveDbName(target);

        try {
        	try {
				host = resolveRestoreHost(target, dbInfo);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
            runMysqlRestore(host, dbInfo, dbName, tmpSqlPath.toString());
        } catch (RuntimeException ex) {
            if (isPasswordAuthError(ex.getMessage())) {
                logger.warn("Password authentication failed. target={}, host={}", target, host);
                failed.add(MsgUtil.getCodeMsg("AL015"));
            }
            logger.error("Restore failed. target={}, host={}", target, host, ex);
            failed.add(target.name() + "@" + host);
        } finally {
            // 복호화된 임시 SQL 파일 삭제
            try {
                Files.deleteIfExists(tmpSqlPath);
            } catch (IOException e) {
                logger.warn("임시 SQL 파일 삭제 실패. path={}", tmpSqlPath, e);
            }
        }
    }

    // ==================== 암호화 / 복호화 헬퍼 ====================

    /**
     * SQL 파일을 ARIA-256-GCM 으로 암호화하여 .enc 파일로 저장.
     * 암호화 키: SHA-256(secretkey + 파일생성일시)
     * 파일생성일시는 sqlFile 파일명에서 자동 추출한다.
     * 암호화 성공 후 원본 .sql 파일을 삭제한다.
     */
    private void encryptSqlFile(String sqlFile, String encFile, String timestamp) throws Exception {
        // 파일명에서 파일생성일시 추출 후 secretkey와 조합하여 ARIA-256 키 파생
        SecretKey ariaKey = BackupCryptoUtil.deriveAriaKey(loadSecretKey(), timestamp);

        // SQL 파일 ARIA-256-GCM 암호화 → .enc 파일
        BackupCryptoUtil.encryptFile(Paths.get(sqlFile), Paths.get(encFile), ariaKey);

        // 원본 SQL 파일 삭제
        Files.deleteIfExists(Paths.get(sqlFile));
        logger.info("SQL 파일 암호화 완료. encFile={}, timestamp={}", encFile, timestamp);
    }

    /**
     * .enc 파일을 ARIA-256-GCM 복호화하여 임시 SQL 파일로 저장.
     * 복호화 키: SHA-256(secretkey + 파일생성일시)
     * 파일생성일시는 encFilePath 파일명에서 자동 추출한다.
     *
     * @param encFilePath  암호화된 .enc 파일 경로
     * @param tmpSqlPath   복호화 결과를 저장할 임시 .sql 경로
     */
    private void decryptEncFile(String encFilePath, String tmpSqlPath) throws Exception {
        // 파일명에서 파일생성일시 추출 후 secretkey와 조합하여 ARIA-256 키 파생
        String timestamp = extractTimestampFromPath(encFilePath);
        SecretKey ariaKey = BackupCryptoUtil.deriveAriaKey(loadSecretKey(), timestamp);

        // .enc 파일 복호화 → 임시 SQL 파일
        BackupCryptoUtil.decryptFile(Paths.get(encFilePath), Paths.get(tmpSqlPath), ariaKey);
        logger.info("복호화 완료. tmpSql={}, timestamp={}", tmpSqlPath, timestamp);
    }

    /**
     * web.conf 섹션에서 secretkey 읽기.
     */
    private String loadSecretKey() {
        String secretKey = ConfigUtil.getConfigData("web", "account").get("secretkey");
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("web.conf에 secretkey 가 설정되지 않았습니다.");
        }
        return secretKey.trim();
    }

    /**
     * 백업 파일 경로에서 파일생성일시(yyyyMMddHHmmss)를 추출한다.
     * 파일명 형식: {prefix}_{yyyyMMddHHmmss}.{ext}
     * 예) na_20241201120000.sql   → "20241201120000"
     *     cds_20241201120000.enc  → "20241201120000"
     */
    private String extractTimestampFromPath(String filePath) {
        String filename = Paths.get(filePath).getFileName().toString();
        // 확장자 제거
        int dotIdx = filename.lastIndexOf('.');
        String base = (dotIdx > 0) ? filename.substring(0, dotIdx) : filename;
        // 마지막 '_' 이후가 타임스탬프
        int underscoreIdx = base.lastIndexOf('_');
        if (underscoreIdx < 0 || underscoreIdx == base.length() - 1) {
            throw new IllegalArgumentException(
                "파일명에서 파일생성일시를 추출할 수 없습니다. filename=" + filename);
        }
        return base.substring(underscoreIdx + 1);
    }

    // ==================== MySQL 프로세스 실행 ====================

    public void runMysqlDump(DbConnInfo dbInfo, String dbhost,
                             String dbName, String outFile, List<String> tables) {
        List<String> cmd = new ArrayList<>();
        cmd.add("mysqldump");

        if (dbhost != null && !dbhost.isBlank()) {
            cmd.add("-h"); cmd.add(dbhost.trim());
        }
        cmd.add("-P"); cmd.add(String.valueOf(dbInfo.port));
        cmd.add("-u"); cmd.add(dbInfo.user);
        cmd.add("--single-transaction");
        cmd.add("--routines");
        cmd.add("--triggers");
        addSslOptions(cmd, dbInfo);
        cmd.add(dbName);
        cmd.addAll(tables);

        logger.info("runMysqlDump cmd: {}", cmd);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.environment().put("MYSQL_PWD", dbInfo.getPassword());
        pb.redirectOutput(new File(outFile));
        pb.redirectError(new File(outFile + ".err"));

        Process process;
        try {
            process = pb.start();
        } catch (IOException e) {
            throw new RuntimeException("Failed to start mysqldump process", e);
        }

        int exitCode;
        try {
            exitCode = process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("mysqldump interrupted", e);
        }

        String errMsg = readErrFile(outFile + ".err");
        // .err 파일 내용이 없으면 삭제
        if (errMsg == null || errMsg.isBlank()) {
            try { Files.deleteIfExists(Paths.get(outFile + ".err")); } catch (IOException ignore) {}
        }
        if (exitCode != 0) {
            if (isPasswordAuthError(errMsg)) {
                throw new IllegalArgumentException(MsgUtil.getCodeMsg("AL015"));
            }
            throw new RuntimeException(
                "mysqldump failed. exitCode=" + exitCode + "\nCMD=" + cmd + "\nERR=" + errMsg);
        }
    }

    public void runMysqlRestore(String host, DbConnInfo dbInfo,
                                String dbName, String sqlFilePath) {
        // 파일 권한 체크
        assertLocalFileExists(sqlFilePath);

        List<String> cmd = new ArrayList<>();
        cmd.add("mysql");

        if (host != null && !host.isBlank()) {
            cmd.add("-h"); cmd.add(host);
        }
        cmd.add("-P"); cmd.add(String.valueOf(dbInfo.port));
        cmd.add("-u"); cmd.add(dbInfo.user);
        cmd.add(dbName);
        addSslOptions(cmd, dbInfo);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.environment().put("MYSQL_PWD", dbInfo.getPassword());
        pb.redirectErrorStream(true);

        Process process;
        try {
            process = pb.start();
        } catch (IOException e) {
            throw new RuntimeException("Failed to start mysql restore process", e);
        }

        // SQL 파일 → mysql stdin
        try (OutputStream procIn = process.getOutputStream();
             InputStream fileIn  = new BufferedInputStream(new FileInputStream(sqlFilePath))) {
            fileIn.transferTo(procIn);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write SQL file to mysql stdin. path=" + sqlFilePath, e);
        }

        String output;
        try (InputStream is = process.getInputStream()) {
            output = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read mysql restore output", e);
        }

        int exitCode;
        try {
            exitCode = process.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("mysql restore interrupted", e);
        }

        if (exitCode != 0) {
            throw new RuntimeException(
                "mysql restore failed. exitCode=" + exitCode + ", cmd=" + cmd + ", output=\n" + output);
        }
    }

    // ==================== 헬퍼 메서드 ====================

    /** SSL 옵션 공통 추가 (dump/restore 공용) */
    private void addSslOptions(List<String> cmd, DbConnInfo dbInfo) {
        if (dbInfo.sslCertPath != null && !dbInfo.sslCertPath.isBlank())
            cmd.add("--ssl-cert=" + dbInfo.sslCertPath.trim());
        if (dbInfo.sslKeyPath != null && !dbInfo.sslKeyPath.isBlank())
            cmd.add("--ssl-key=" + dbInfo.sslKeyPath.trim());
        if (dbInfo.sslCaPath != null && !dbInfo.sslCaPath.isBlank())
            cmd.add("--ssl-ca=" + dbInfo.sslCaPath.trim());
    }

    /** .err 파일 내용 읽기 (없거나 읽기 실패 시 빈 문자열) */
    private String readErrFile(String errFilePath) {
        File err = new File(errFilePath);
        if (!err.exists()) return "";
        try {
            return Files.readString(err.toPath());
        } catch (IOException ignore) {
            return "";
        }
    }

    /** 정책 관련 기본 테이블 목록 (백업/복구 공용) */
    private List<String> getPolicyRelatedTables(BackupTarget target) {
        List<String> tables = new ArrayList<>(Arrays.asList("policy", "snat_ip", "config_proxy"));
        if (target == BackupTarget.CDS) {
            tables.add("ipmac");
        } else if (target == BackupTarget.NA) {
            tables.addAll(Arrays.asList("policy_ip", "protocol_version", "policy_duplicate", "filter_src"));
        }
        return tables;
    }

    /** 백업 디렉토리 생성 (없으면 생성, 있으면 그대로) */
    public void ensureBackupDir(String backupDir) {
        try {
            Files.createDirectories(Path.of(backupDir));
        } catch (IOException e) {
            throw new RuntimeException("Failed to create backup directory: " + backupDir, e);
        }
    }

    /** BackupTarget에 따른 DB 호스트 결정
     * @throws Exception */
    public String resolveDbHost(BackupTarget target, DbConnInfo dbInfo) throws Exception {
        return (target == BackupTarget.CDS)
            ? CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost")
            : dbInfo.host;
    }

    /** RestoreTarget에 따른 DB 호스트 결정
     * @throws Exception */
    private String resolveRestoreHost(RestoreTarget target, DbConnInfo dbInfo) throws Exception {
        return (target == RestoreTarget.CDS)
            ? CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost")
            : dbInfo.host;
    }

    /** RestoreTarget에 따른 DB 이름 결정 */
    public String resolveDbName(RestoreTarget target) {
        return (target == RestoreTarget.CDS) ? ConstUtil.CONFIG_DBNAME_CDS : ConstUtil.CONFIG_DBNAME_NA;
    }

    /** 백업 이력 DB 저장 */
    public void insertDbBackupHistory(BackupTarget group, String path, String backupKey, String encryptKey, List<String> tables) {
        DbBackupManagementVO vo = new DbBackupManagementVO();
        vo.setServer_type(Integer.parseInt(group.serverType));
        vo.setPath(path);
        vo.setBackup_key(backupKey);
        vo.setEnd_date(LocalDateTime.now().plusDays(30).toString());
        vo.setEncrypt_key(encryptKey);
        vo.setBackup_tables((tables != null && !tables.isEmpty()) ? String.join(",", tables) : "");
        try {
			dbBackupMapper.insertDbBackup(vo);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }

    /** DB 접속 정보 로드 */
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

        return DbConnInfo.builder()
            .user(user).host(host).password(password).port(port)
            .sslCertPath(sslCert).sslKeyPath(sslKey).sslCaPath(sslCa)
            .build();
    }

    /** 경로 + 파일명 결합 ("/" 기준) */
    public String joinPath(String dir, String file) {
        if (dir  == null || dir.isEmpty())  return file;
        if (file == null || file.isEmpty()) return dir;
        return dir.replaceAll("/+$", "") + "/" + file.replaceAll("^/+", "");
    }

    /** 파일 존재/권한 체크 */
    public void assertLocalFileExists(String filePath) {

    	// 파일 경로 존재 여부 체크
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("filePath is null or empty");
        }

        // 파일 경로에서 파일 존재 여부, 읽기 권한이 존재하는가?
        Path path = Paths.get(filePath);
        if (!Files.exists(path))        throw new IllegalStateException("File does not exist. path="       + filePath);
        if (!Files.isRegularFile(path)) throw new IllegalStateException("Path is not a regular file. path=" + filePath);
        if (!Files.isReadable(path))    throw new IllegalStateException("File is not readable. path="       + filePath);
    }

    /** backup_key에서 RestoreTarget 결정 (콤마 포함 → ALL, 접두어로 NA/CDS 구분) */
    public RestoreTarget resolveTargetFromBackupKey(String backupKey) {
        if (backupKey == null) throw new IllegalArgumentException("Invalid backup_key: null");
        String s = backupKey.trim();

        if (s.contains(",")) return RestoreTarget.ALL;
        if (!s.contains("_")) throw new IllegalArgumentException("Invalid backup_key: " + backupKey);

        String prefix = s.substring(0, s.indexOf('_')).toUpperCase();
        return switch (prefix) {
            case "NA"  -> RestoreTarget.NA;
            case "CDS" -> RestoreTarget.CDS;
            default    -> throw new IllegalArgumentException(
                "Unknown backup_key prefix: " + prefix + " (backup_key=" + backupKey + ")");
        };
    }

    /** backup_key에서 특정 접두어로 시작하는 키 검색 */
    private String findKeyByPrefix(String backupKey, String prefixLower) {
        if (backupKey == null) return null;
        for (String k : backupKey.split(",")) {
            String trimmed = k.trim();
            if (trimmed.toLowerCase().startsWith(prefixLower)) return trimmed;
        }
        return null;
    }

    /** 비밀번호 인증 오류 여부 */
    private boolean isPasswordAuthError(String msg) {
        if (msg == null) return false;
        String lower = msg.toLowerCase();
        return lower.contains("access denied")
            || lower.contains("using password")
            || lower.contains("authentication failed")
            || lower.contains("auth fail")
            || lower.contains("userauth fail");
    }

    public String maskMysqlPwd(String cmd) {
        return cmd.replaceAll("MYSQL_PWD=('[^']*'|\"[^\"]*\"|\\S+)", "MYSQL_PWD='****'");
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

    // ==================== Enum ====================

    public interface HostResolvableTarget<T extends Enum<T>> {
        List<T> expand(); // ALL이면 [CDS, NA], 아니면 [this]
    }

    public enum BackupTarget implements HostResolvableTarget<BackupTarget> {
        NA ("2", MsgUtil.getCodeMsg("TX272"), ConstUtil.CONFIG_DBNAME_NA,  "NA",  "na"),
        CDS("1", MsgUtil.getCodeMsg("TX273"), ConstUtil.CONFIG_DBNAME_CDS, "CDS", "cds"),
        // ALL: 논리 그룹 — CDS 먼저로 정의하여 backup_key 순서 유지 (cds_ts, na_ts)
        ALL("0", "ALL", null, null, null, new BackupTarget[]{CDS, NA});

        public final String serverType;
        public final String codeMsg;
        public final String dbName;

        private final String dirName;
        private final String filePrefix;
        private final BackupTarget[] children;

        BackupTarget(String serverType, String codeMsg, String dbName,
                     String dirName, String filePrefix) {
            this(serverType, codeMsg, dbName, dirName, filePrefix, new BackupTarget[0]);
        }

        BackupTarget(String serverType, String codeMsg, String dbName,
                     String dirName, String filePrefix, BackupTarget[] children) {
            this.serverType = serverType;
            this.codeMsg    = codeMsg;
            this.dbName     = dbName;
            this.dirName    = dirName;
            this.filePrefix = filePrefix;
            this.children   = children;
        }

        /** 실행 단위 타겟 반환 (ALL → [CDS, NA], 단일 → [this]) */
        public List<BackupTarget> expand() {
            return (this == ALL) ? Arrays.asList(children) : List.of(this);
        }

        public boolean isExecutable() { return this != ALL; }

        public String dirName() {
            if (!isExecutable()) throw new IllegalStateException("ALL has no dirName");
            return dirName;
        }

        public String filePrefix() {
            if (!isExecutable()) throw new IllegalStateException("ALL has no filePrefix");
            return filePrefix;
        }

        public static BackupTarget from(String serverType) {
            return switch (serverType) {
                case "0" -> ALL;
                case "1" -> CDS;
                case "2" -> NA;
                default  -> throw new IllegalArgumentException("Unknown server_type: " + serverType);
            };
        }
    }

    public enum RestoreTarget implements HostResolvableTarget<RestoreTarget> {
        NA("2"), CDS("1"), ALL("0");

        public final String serverType;
        RestoreTarget(String serverType) { this.serverType = serverType; }

        @Override
        public List<RestoreTarget> expand() {
            return (this == ALL) ? List.of(NA, CDS) : List.of(this);
        }
    }

    // ==================== Inner Classes ====================

    public static class DbConnInfo {
        private final String user;
        private final String host;
        private final String password;
        private final int    port;
        private final boolean useSsl;
        private final String sslCertPath;
        private final String sslKeyPath;
        private final String sslCaPath;
        private final boolean verifyServerCert;

        private DbConnInfo(Builder b) {
            this.user             = b.user;
            this.host             = b.host;
            this.password         = b.password;
            this.port             = b.port;
            this.useSsl           = b.useSsl;
            this.sslCertPath      = b.sslCertPath;
            this.sslKeyPath       = b.sslKeyPath;
            this.sslCaPath        = b.sslCaPath;
            this.verifyServerCert = b.verifyServerCert;
        }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String  user, host, password;
            private int     port             = 3306;
            private boolean useSsl           = false;
            private String  sslCertPath, sslKeyPath, sslCaPath;
            private boolean verifyServerCert = false;

            public Builder user(String v)              { this.user             = v; return this; }
            public Builder host(String v)              { this.host             = v; return this; }
            public Builder password(String v)          { this.password         = v; return this; }
            public Builder port(int v)                 { this.port             = v; return this; }
            public Builder useSsl(boolean v)           { this.useSsl           = v; return this; }
            public Builder sslCertPath(String v)       { this.sslCertPath      = v; return this; }
            public Builder sslKeyPath(String v)        { this.sslKeyPath       = v; return this; }
            public Builder sslCaPath(String v)         { this.sslCaPath        = v; return this; }
            public Builder verifyServerCert(boolean v) { this.verifyServerCert = v; return this; }

            public DbConnInfo build() {
                if (user == null || host == null || password == null)
                    throw new IllegalStateException("DB user/host/password required");
                if (useSsl && (sslCertPath == null || sslKeyPath == null))
                    throw new IllegalStateException("SSL enabled but cert/key missing");
                return new DbConnInfo(this);
            }
        }

        public String  getUser()             { return user; }
        public String  getHost()             { return host; }
        public String  getPassword()         { return password; }
        public int     getPort()             { return port; }
        public boolean isUseSsl()            { return useSsl; }
        public String  getSslCertPath()      { return sslCertPath; }
        public String  getSslKeyPath()       { return sslKeyPath; }
        public String  getSslCaPath()        { return sslCaPath; }
        public boolean isVerifyServerCert()  { return verifyServerCert; }
    }

    public static class BackupResult {
        public final String       result;
        public final String       backupKey;
        public final String       backupDir;
        public final BackupTarget target;

        public BackupResult(String result, String backupKey, String backupDir, BackupTarget target) {
            this.result    = result;
            this.backupKey = backupKey;
            this.backupDir = backupDir;
            this.target    = target;
        }
    }

    public static class RestoreResult {
        public final String result;
        public final String msg;

        public RestoreResult(String result, String msg) { this.result = result; this.msg = msg; }

        public static RestoreResult success(String msg)     { return new RestoreResult("success",      msg); }
        public static RestoreResult fail(String msg)        { return new RestoreResult("fail",         msg); }
        public static RestoreResult partialFail(String msg) { return new RestoreResult("partial_fail", msg); }
    }
}
