package com.secrab.na.util;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.Security;

/**
 * 백업 파일 암호화/복호화 유틸
 *
 * 암호화 구조:
 *   ARIA-256-GCM 으로 SQL 파일 암호화 (KISA ARIA 알고리즘, BouncyCastle 제공)
 *   암호화 키: SHA-256(secretkey + 파일생성일시) → 256비트 ARIA 키
 *   - secretkey : web.conf [jksConfig] 의 secretkey 값
 *   - 파일생성일시: 백업 파일명에서 추출한 yyyyMMddHHmmss 타임스탬프
 *   파일마다 고유한 키가 생성되므로 키 재사용 위험이 없다.
 *
 * 암호화 파일 포맷 (.enc):
 *   [12 bytes GCM nonce][암호문 + 16 bytes GCM tag]
 */
public class BackupCryptoUtil {

    static {
        // BouncyCastle Provider 등록 (ARIA 알고리즘 지원)
        if (Security.getProvider("BC") == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    private static final String ARIA_ALGORITHM = "ARIA/GCM/NoPadding";
    private static final String BC_PROVIDER    = "BC";
    private static final int    GCM_IV_LEN     = 12;  // 96-bit nonce (GCM 권장)
    private static final int    GCM_TAG_BITS   = 128; // 128-bit 인증 태그

    private BackupCryptoUtil() {}

    // ==================== ARIA 키 파생 ====================

    /**
     * secretkey + 파일생성일시를 조합하여 ARIA-256 키를 파생한다.
     * SHA-256(secretkey + timestamp) → 32 bytes → SecretKeySpec("ARIA")
     * 파일마다 타임스탬프가 다르므로 백업 파일별로 고유한 키가 생성된다.
     *
     * @param secretKey web.conf [jksConfig] 의 secretkey 값
     * @param timestamp 백업 파일명에서 추출한 파일생성일시 (yyyyMMddHHmmss)
     * @return ARIA-256 SecretKey
     */
    public static SecretKey deriveAriaKey(String secretKey, String timestamp) throws Exception {
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalArgumentException("secretKey 가 비어 있습니다. web.conf의 secretkey 를 확인하세요.");
        }
        if (timestamp == null || timestamp.isBlank()) {
            throw new IllegalArgumentException("timestamp 가 비어 있습니다. 백업 파일명 형식을 확인하세요.");
        }
        byte[] keyBytes = MessageDigest.getInstance("SHA-256")
                .digest((secretKey + timestamp).getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(keyBytes, "ARIA");
    }

    // ==================== 파일 암복호화 (ARIA-256-GCM) ====================

    /**
     * ARIA-256-GCM 파일 암호화.
     * 출력 포맷: [12 bytes nonce][암호문 + GCM tag]
     * 암호화 완료 후 원본 src 파일은 호출자가 삭제해야 한다.
     */
    public static void encryptFile(Path src, Path dst, SecretKey key) throws Exception {
        byte[] iv = new byte[GCM_IV_LEN];
        new SecureRandom().nextBytes(iv);

        // ARIA 암호화 알고리즘을 사용함.
        Cipher cipher = Cipher.getInstance(ARIA_ALGORITHM, BC_PROVIDER);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));

        // 암호화 파일 작성
        try (InputStream  in  = new BufferedInputStream(Files.newInputStream(src));
             OutputStream out = new BufferedOutputStream(Files.newOutputStream(dst))) {
            out.write(iv);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                byte[] enc = cipher.update(buf, 0, n);
                if (enc != null) out.write(enc);
            }
            out.write(cipher.doFinal());
        }
    }

    /**
     * ARIA-256-GCM 파일 복호화.
     * 입력 포맷: [12 bytes nonce][암호문 + GCM tag]
     * GCM 인증 실패 시 javax.crypto.AEADBadTagException 발생.
     */
    public static void decryptFile(Path src, Path dst, SecretKey key) throws Exception {
        try (InputStream  in  = new BufferedInputStream(Files.newInputStream(src));
            OutputStream out = new BufferedOutputStream(Files.newOutputStream(dst))) {
            byte[] iv = in.readNBytes(GCM_IV_LEN);
            if (iv.length != GCM_IV_LEN) {
                throw new IllegalStateException("Invalid encrypted file: nonce too short");
            }
            
            // ARIA 복호화 알고리즘을 사용함.
            Cipher cipher = Cipher.getInstance(ARIA_ALGORITHM, BC_PROVIDER);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));

            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                byte[] dec = cipher.update(buf, 0, n);
                if (dec != null) out.write(dec);
            }
            out.write(cipher.doFinal());
        }
    }
}
