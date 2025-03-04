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

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.vo.SystemLogVO;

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
				ElasticUtil esUtil = new ElasticUtil();
				esUtil.insertSystemLogs(SystemLogVO.builder().code(0).level(ConstUtil.ERROR).node(1).location(ConstUtil.LOC_H).type(1).message(e.getMessage()).build());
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
	
	public static void main(String[] args) {
	    String rawPassword = "test";

	    String encString = encode(rawPassword);
	    String encString2 = encode(rawPassword);

	    System.out.println(encString);
	    System.out.println(encString2);
	    System.out.println(matches(rawPassword, encString));
	    System.out.println(matches(rawPassword, encString2));
	}
}