package com.secrab.na.util;

import java.util.Base64;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;

import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;

public class GotpUtil {

	private static Logger logger = LoggerFactory.getLogger(GotpUtil.class);
	
	public static HashMap<String, String> createQR( String userId ) {
		return createQR(userId, "KCDS-OTP");
		
	}
	
	public static HashMap<String, String> createQR( String userId, String issuer ) {
		
		HashMap<String, String> retMap = new HashMap<>();
		GoogleAuthenticator googleAuthenticator = new GoogleAuthenticator();
        GoogleAuthenticatorKey googleAuthenticatorKey = googleAuthenticator.createCredentials();
        
        String key = googleAuthenticatorKey.getKey();
        retMap.put("key", key);
        
        QrData data = new QrData.Builder().label(userId).secret(key).issuer(issuer).algorithm(HashingAlgorithm.SHA1).digits(6).period(30).build();
        
        QrGenerator qrGenerator = new  ZxingPngQrGenerator();
        
        byte[] imgData = null;
        try {
			imgData = qrGenerator.generate(data);
			retMap.put("imgData", Base64.getEncoder().encodeToString(imgData));
			retMap.put("result", "success");
			
		} catch (QrGenerationException e) {
			logger.error("QrGenerationException : "+e.getMessage());
			retMap.put("result", "fail");
		}
		return retMap;
		
	}
	
	public static boolean CheckOtp( String userId, String key, String number) {
		GoogleAuthenticator googleAuthenticator = new GoogleAuthenticator();
		boolean verify = googleAuthenticator.authorize(key, Integer.parseInt(number));
		logger.info("Verify : {}", verify);
		return verify;
	}
	
	public static void help() {
		System.out.println("GotpUtil [발급 : 1, 확인 : 2] [1,2 : user id] [2: key] [2: otp]");
	}
	
	public static void main(String[] args) {
		
		if (args.length < 2) {
			help();
		}
		else {
			switch (args[0]) {
			case "1": {
				System.out.println("[KCDS OTP 등록 QR 생성]");
				createQR(args[1]);
				break;
			}
			case "2": {
				System.out.println("[KCDS OTP 등록 QR 검증]");
				CheckOtp(args[1], args[2], args[3]);
				break;
			}
			default:
				help();
				throw new IllegalArgumentException("Unexpected value: " + args[0]);
			}
		}
		
	}
}
