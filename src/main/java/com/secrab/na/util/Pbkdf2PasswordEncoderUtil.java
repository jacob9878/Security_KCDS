package com.secrab.na.util;

import java.io.IOException;
import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.security.crypto.codec.Utf8;


public class Pbkdf2PasswordEncoderUtil {
	private static final SecureRandom random = new SecureRandom();
	//private static final byte[] SECRET_KEY = Utf8.encode(config.get(""));
	private static final int ITERATION_COUNT = 65536;
	private static final int HASH_WIDTH = 256;
	private static final int SALT_LENGTH = 16;
	//private static final Set<String> algorithms = Security.getAlgorithms("SecureRandom");
	
	public static String key() throws IOException {
		HashMap<String, String> config = ConfigUtil.getConfigData("web", "account");
		String secretkey = config.get("secretkey");
		String pswd = config.get("password");
		String encString = "";
		
		if(secretkey.isEmpty() || secretkey.equals("")) {
			SecureRandom ran = null;
			try {
				ran = SecureRandom.getInstance("DRBG");
				secretkey = Double.toString(ran.nextDouble());
			} catch (NoSuchAlgorithmException e) {
				insertElaLog(e.getMessage());
			}
			
			//web.conf insert
			ConfigUtil.setWebConfigData("account", "secretkey", secretkey);
			
			//admin update
			String sha512 = getSHA512(pswd);
			encString = encode(sha512);
		}
		
		return encString;
	}
	
	public static String encode(CharSequence rawPassword) {
	    byte[] salt = createSalt();
	    byte[] encoded = encode(rawPassword, salt);
	    return Base64.getEncoder().encodeToString(encoded);
	    // return String.valueOf(Hex.encode(encoded)); // Hex 방식 인코딩
	}

	private static byte[] encode(CharSequence rawPassword, byte[] salt) {
	    try {
	    	HashMap<String, String> config = ConfigUtil.getConfigData("web", "account");
			String secretkey = config.get("secretkey");
	    	byte[] SECRET_KEY = Utf8.encode(secretkey);
	    	
	        PBEKeySpec spec = new PBEKeySpec(rawPassword.toString().toCharArray(),
	                concatenate(salt, SECRET_KEY), ITERATION_COUNT, HASH_WIDTH);
	        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
	        return concatenate(salt, skf.generateSecret(spec).getEncoded());
	    } catch (GeneralSecurityException ex) {
	        throw new IllegalStateException("Could not create hash", ex);
	    }
	}

	public static boolean matches(CharSequence rawPassword, String encodedPassword) {
	    byte[] digested = Base64.getDecoder().decode(encodedPassword);   
	    // byte[] digested = Hex.decode(encodedPassword);  // Hex 방식 디코딩
	    byte[] salt = new byte[SALT_LENGTH];
	    System.arraycopy(digested, 0, salt, 0, SALT_LENGTH);    // deep copy
	    return MessageDigest.isEqual(digested, encode(rawPassword, salt));
	}
	
	static byte[] createSalt() {
	    byte[] salt = new byte[SALT_LENGTH];
	    random.nextBytes(salt);
	    return salt;
	}

	public static byte[] concatenate(byte[]... arrays) {
	    int length = 0;
	    for (byte[] array : arrays) {
	        length += array.length;
	    }
	    byte[] newArray = new byte[length];
	    int destPos = 0;
	    for (byte[] array : arrays) {
	        System.arraycopy(array, 0, newArray, destPos, array.length);
	        destPos += array.length;
	    }
	    return newArray;
	}
	
	public static String getSHA512(String input){
		String toReturn = null;
		try {
		    MessageDigest digest = MessageDigest.getInstance("SHA-512");
		    digest.reset();
		    digest.update(input.getBytes("utf8"));
		    toReturn = String.format("%0128x", new BigInteger(1, digest.digest()));
		} catch (Exception e) {
		    e.printStackTrace();
		}
		
		return toReturn;
	}
	
	public static void insertElaLog(String msg) throws IOException {
		HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
		String HOST = map.get("host");
		int PORT = Integer.parseInt(map.get("port"));
		String ID = map.get("user");
		String PW = map.get("password");
		
		Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl --insecure -u "+ID+":"+PW+" 'https://"+HOST+":"+PORT+"/secrab-system/_doc?pretty\" -H 'Content-Type: application/json; charset=utf-8' -d '{ \"level\":1, \"node\":1, \"location\":1, \"type\":1,\"code\":0,\"message\": \""+msg+"\" }'"});
	}
	
	public static void main(String[] args) {
//		for (String algorithm : algorithms) {
//		  System.out.println(algorithm);
//		}
//
//		final String defaultAlgorithm = new SecureRandom().getAlgorithm();
//
//		System.out.println("default: " + defaultAlgorithm);
		
//		System.out.println(new SecureRandom().toString());
//		
//		SecureRandom ran;
//		try {
//			ran = SecureRandom.getInstanceStrong();
//			System.out.printf("%.5f  ", ran.nextDouble());
//		} catch (NoSuchAlgorithmException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
		
	    String rawPassword = "test";

	    String encString = encode(rawPassword);
	    String encString2 = encode(rawPassword);

	    System.out.println(encString);
	    System.out.println(encString2);
	    System.out.println(matches(rawPassword, encString));
	    System.out.println(matches(rawPassword, encString2));
	   // System.out.println(matches(rawPassword, "luc1DS73v64AOMGaXN1h9Z09z7ZRh1CDngDdv7wMgdS1gJs4RThn7x98cNH2kc/O"));
	}
}