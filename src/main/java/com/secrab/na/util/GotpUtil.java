package com.secrab.na.util;

import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Random;

import org.apache.commons.codec.binary.Base32;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warrenstrange.googleauth.GoogleAuthenticator;

import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;

public class GotpUtil {

	private static Logger logger = LoggerFactory.getLogger(GotpUtil.class);
	
	public static HashMap<String, String> createQR( String userId ) {
		return createQR(userId, "KCDS OTP");
		
	}
	
	private static String getKey() {
		int bufferSize = 160/8;
		byte[] buffer = new byte[bufferSize]; //secretSize + numOfScratchCodes * scratchCodeSize
		new Random().nextBytes(buffer);
		
		Base32 base32 = new Base32();
		byte[] secretKey = Arrays.copyOf(buffer, bufferSize); //buffer, secretSize
		String encodedKey = new String(base32.encode(secretKey));
		
		System.out.println("secretKey: " + new String(secretKey));
		System.out.println("encodedKey: " + encodedKey);
		return encodedKey;
	}
	
	public static HashMap<String, String> createQR( String userId, String issuer ) {
		
		HashMap<String, String> retMap = new HashMap<>();

        try {
	        String key = getKey();
	        retMap.put("key", key);
	        
	        QrData data = new QrData.Builder().label(userId).secret(key).issuer(issuer).algorithm(HashingAlgorithm.SHA1).digits(6).period(30).build();
	        
	        QrGenerator qrGenerator = new  ZxingPngQrGenerator();
	        
	        byte[] imgData = null;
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
		getKey();
//		if (args.length < 2) {
//			help();
//		}
//		else {
//			switch (args[0]) {
//			case "1": {
//				System.out.println("[KCDS OTP 등록 QR 생성]");
//				HashMap<String, String> data = createQR(args[1]);
//				System.out.println(data.toString());
//				break;
//			}
//			case "2": {
//				System.out.println("[KCDS OTP 등록 QR 검증]");
//				CheckOtp(args[1], args[2], args[3]);
//				break;
//			}
//			default:
//				help();
//				throw new IllegalArgumentException("Unexpected value: " + args[0]);
//			}
//		}
		
	}
}
