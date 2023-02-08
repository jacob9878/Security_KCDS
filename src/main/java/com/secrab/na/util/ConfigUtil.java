package com.secrab.na.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;

import com.secrab.na.crypt.Base64;
import com.secrab.na.crypt.KISA_SEED_CBC;

/**
 * Linux에서 실행시 package는 주석처리, FILE_NAME은 주석확인 후 처리.
 * @author user
 *
 */
public class ConfigUtil {
	
	private static String DB_FILE_NAME = "/opt/secrab/ssfs/config/mysql.conf";
	private static String ELA_FILE_NAME = "/opt/secrab/ssfs/config/elastic.conf";
	private static String NAPROXY_FILE_NAME = "/opt/secrab/ssfs/config/na-proxy.conf";
	private static String NASUD_FILE_NAME = "/opt/secrab/ssfs/config/na-sud.conf";
	private static String WEB_FILE_NAME = "/opt/secrab/ssfs/config/web.conf";
//	private static String DB_FILE_NAME = "D:\\SOYEONBAEK\\mysql.conf";
//	private static String ELA_FILE_NAME = "D:\\SOYEONBAEK\\elastic.conf";
//	private static String NAPROXY_FILE_NAME = "D:\\SOYEONBAEK\\na-proxy.conf";
//	private static String NASUD_FILE_NAME = "D:\\SOYEONBAEK\\na-sud.conf";
//	private static String WEB_FILE_NAME = "D:\\SOYEONBAEK\\web.conf";
	
	private static String CHARSET ="utf-8";
	private static byte[] KEY ="secrab$korea212$".getBytes(Charset.forName(CHARSET));
	private static byte[] IV ="secrab$korea212$".getBytes(Charset.forName(CHARSET));
	
	/**
	 * 파일 읽어서 Hash map으로 전달
	 * @return
	 */
	public static HashMap<String, String> getDecData(String type) {
		
		HashMap<String, String> retMap = DOMUtil.getConfig(type, "all");
		try {
			for( String key : retMap.keySet() ){
				if (retMap.get(key) !=null) {
					String value = ConfigUtil.decryptSEEDCBC(retMap.get(key));
					retMap.replace(key, value);
				}
	        }
		} catch (Exception e) {
			e.printStackTrace();
		}
		return retMap;
	}
	
	/**
	 * 파일 읽어서 Hash map으로 전달
	 * @return
	 */
	public static HashMap<String, String> getConfigData(String host) {
		
		HashMap<String, String> retMap = new HashMap<String, String>();
		try {
			List<String> lines ;
			
			if(host.equals("mysql")) {
				lines = Files.readAllLines(Paths.get(DB_FILE_NAME), StandardCharsets.UTF_8);
				
				StringBuffer sb = new StringBuffer();
				for (String line : lines) {
					String org = line;
					
                    if ( !org.trim().isEmpty() && !org.trim().equals("[client]") ) {
						sb.append(org);
						String[] split = org.split("=");
						retMap.put(split[0], split[1]);
					}
				}
			} else if(host.equals("elastic")) {
				lines = Files.readAllLines(Paths.get(ELA_FILE_NAME), StandardCharsets.UTF_8);
				
				StringBuffer sb = new StringBuffer();
				for (String line : lines) {
					String org = line;
					
					if ( !org.trim().isEmpty() ) {
						sb.append(org);
						String[] split = org.split("=");
						retMap.put(split[0], split[1]);
					}
				}
			} else if(host.equals("na-proxy")) {
				lines = Files.readAllLines(Paths.get(NAPROXY_FILE_NAME), StandardCharsets.UTF_8);
				
				StringBuffer sb = new StringBuffer();
				for (String line : lines) {
					String org = line;
					
					if (org.trim().equals("[manager]")) {
						break;
					} else if ( !org.trim().isEmpty() && !org.trim().equals("[hash]") ) {
						sb.append(org);
						String[] split = org.split("=");
						retMap.put(split[0], split[1]);
					}
				}
			} 
			
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return retMap;
	}
	
	public static HashMap<String, String> getConfigData(String host, String keyword) {
		
		HashMap<String, String> retMap = new HashMap<String, String>();
		try {
			List<String> lines ;
			
			if(host.equals("web")) {
				lines = Files.readAllLines(Paths.get(WEB_FILE_NAME), StandardCharsets.UTF_8);
				
				StringBuffer sb = new StringBuffer();
				int chk = 0;
				for (String line : lines) {
					String org = line;
					if(org.trim().contains(keyword)) {
						chk++;
					} else {
						if ( !org.trim().isEmpty() && chk > 0) {
							if(org.trim().contains("[")) {
								break;
							}
							sb.append(org);
							String[] split = org.split("=");
							retMap.put(split[0], (split.length > 1) ? split[1] : "");
						}
					}
				}
			}
			
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return retMap;
	}
	
	public static String setConfigData(String pswd, String type) {
		String fileName = "";
		
		if (type.equals("db")) {
			fileName = DB_FILE_NAME;
		} else if (type.equals("es")) {
			fileName = ELA_FILE_NAME;
		}
		
		File file = new File(fileName);
		
		String dummy = "";
		String result = "fail";

		try {
			BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file)));

			//1. 삭제하고자 하는 position 이전까지는 이동하며 dummy에 저장
            String line;
            do {
                line = br.readLine(); //읽으며 이동
                
                if(!line.contains("password")) {
                    dummy += (line + "\n" );
                }
            } while(!line.contains("password"));

			//2. 삭제하고자 하는 데이터는 건너뛰기
			String delData = br.readLine();
			dummy += ("password="+pswd+"\n" );
			
			//3. 삭제하고자 하는 position 이후부터 dummy에 저장
			while((line = br.readLine())!=null) {
				dummy += (line + "\n" ); 
			}

			//4. FileWriter를 이용해서 덮어쓰기
			FileWriter fw = new FileWriter(fileName);
			fw.write(dummy);			

			fw.close();
			br.close();
			
			result = "success";
			
		} catch (Exception e) {
			e.printStackTrace();

		}
		
		return result;
	}
	
	public static String setSudConfigData(int index, String pswd) {
		File file = new File(NASUD_FILE_NAME);
		
		String dummy = "";
		String result = "fail";

		try {
			BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file)));

			//1. 삭제하고자 하는 position 이전까지는 이동하며 dummy에 저장
			String line;
			for(int i=0; i<1; i++) {
			    line = br.readLine(); //읽으며 이동
			    dummy += (line + "\n" ); 
			}

			//2. 삭제하고자 하는 데이터는 건너뛰기
			String delData = br.readLine();
            dummy += ("group_id="+index+"\n" ); 
            
            delData = br.readLine();
			dummy += ("password="+pswd+"\n" );
			
			//3. 삭제하고자 하는 position 이후부터 dummy에 저장
			while((line = br.readLine())!=null) {
				dummy += (line + "\n" ); 
			}

			//4. FileWriter를 이용해서 덮어쓰기
			FileWriter fw = new FileWriter(NASUD_FILE_NAME);
			fw.write(dummy);			

			fw.close();
			br.close();
			
			result = "success";
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return result;
	}
	
	public static String setWebConfigData(String theme, String key, String value) {
		File file = new File(WEB_FILE_NAME);
		
		String dummy = "";
		String result = "fail";
		
		try {
			BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
			String line;
			int chk = 0;
			
			while((line = br.readLine())!=null) {
				if(line.contains(theme)) {
					chk++;
				}
				
				if(line.contains(key) && chk > 0) { //2. 삭제하고자 하는 데이터는 건너뛰기
					dummy += (key+"="+value+"\n");
					chk = 0;
				} else {
					dummy += (line + "\n" );
				}
			}
			
			FileWriter fw = new FileWriter(WEB_FILE_NAME);
			fw.write(dummy);			
			
			fw.close();
			br.close();
			
			result = "success";
			
		} catch (Exception e) {
			e.printStackTrace();
			
		}
		
		return result;
	}
	
	/**
	 * 설정값 파일에 넣기
	 * @param data
	 * @return
	 */
	public static int setEncData(String type, HashMap<String, String> data) {
		for( String key : data.keySet() ){
			setEncData(type, key, data.get(key));
        }
		return 1;
	}
	
	
	/**
	 * 설정값 파일에 넣기
	 * @param data
	 * @return
	 */
	public static int setEncData(String type, String key, String data) {
		try {
			String value = ConfigUtil.encryptSEEDCBC(data);
			DOMUtil.setConfig(type, key, value);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return 1;
	}
	
	
	/**
	 * 복호화
	 * @param msg
	 * @return
	 * @throws Exception
	 */
	public static String decryptSEEDCBC(String cryto) throws Exception {
		byte[] enc = Base64.decode(cryto);
		byte[] dec = KISA_SEED_CBC.SEED_CBC_Decrypt(KEY, IV, enc, 0, enc.length);
	    return new String(dec);
	}
	
	public static String stringToHex0x(byte[] data) {
	    String result = "";

	    for (int i = 0; i < data.length; i++) {
	      result += String.format("%02X ", data[i]);
	    }

	    return result;
	}
	
	/**
	 * 암호화
	 * @param msg
	 * @return
	 * @throws Exception
	 */
	public static String encryptSEEDCBC(String str) throws Exception {
		byte[] enc = KISA_SEED_CBC.SEED_CBC_Encrypt(KEY, IV, str.getBytes(CHARSET), 0, str.getBytes(CHARSET).length); 
		System.out.println(stringToHex0x(enc));
	    return Base64.encode(enc);
	}
	
	public static void main(String[] args) {
		ConfigUtil.setEncData("na_maria", "ip", "192.168.0.23");
		//ConfigUtil.setEncData("na_maria", "ip", "localhost");
		ConfigUtil.setEncData("na_maria", "port", "3306");
		ConfigUtil.setEncData("na_maria", "id", "secrab");
		ConfigUtil.setEncData("na_maria", "password", "korea212");
		//ConfigUtil.setEncData("na_maria", "password", "korea212$");
		//ConfigUtil.setEncData("elastic", "ip", "192.168.0.207");
		ConfigUtil.setEncData("elastic", "ip", "localhost");
		ConfigUtil.setEncData("elastic", "port", "9443");
		//ConfigUtil.setEncData("elastic", "password", "korea212$");
		ConfigUtil.setEncData("elastic", "password", "korea212");
		HashMap<String, String> decMap = ConfigUtil.getDecData("na_maria");
		System.out.println(decMap.toString());
		decMap = ConfigUtil.getDecData("elastic");
		System.out.println(decMap.toString());
			
		
	}
}
