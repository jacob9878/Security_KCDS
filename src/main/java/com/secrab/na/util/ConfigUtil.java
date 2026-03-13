package com.secrab.na.util;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.secrab.na.crypt.Base64;
import com.secrab.na.crypt.KISA_SEED_CBC;

/**
 * Linux에서 실행시 package는 주석처리, FILE_NAME은 주석확인 후 처리.
 * @author user
 *
 */
public class ConfigUtil {
	private static Logger logger = LoggerFactory.getLogger(ConfigUtil.class);
	
	private static String MARIA_FILE_NAME = ConstUtil.CONFIG_DIR+ConstUtil.CONFIG_MARIA;
	private static String MARIA_ROOT_FILE_NAME = ConstUtil.CONFIG_DIR+ConstUtil.CONFIG_MARIA_ROOT;
	private static String ELASTIC_FILE_NAME = ConstUtil.CONFIG_DIR+ConstUtil.CONFIG_ELASTIC;
	private static String NAPROXY_FILE_NAME = ConstUtil.CONFIG_DIR+ConstUtil.CONFIG_PROXY;
	private static String NASUD_FILE_NAME = ConstUtil.CONFIG_DIR+ConstUtil.CONFIG_SUD;
	private static String WEB_FILE_NAME = ConstUtil.CONFIG_DIR+ConstUtil.CONFIG_WEB;
	private static String BAK_FILE_NAME = ConstUtil.CONFIG_DIR+ConstUtil.CONFIG_BAK;
	
	private static String CHARSET ="utf-8";
	private static byte[] KEY ="secrab$korea212$".getBytes(Charset.forName(CHARSET));
	private static byte[] IV ="secrab$korea212$".getBytes(Charset.forName(CHARSET));
	
	/**
	 * 파일 읽어서 Hash map으로 전달
	 * @return
	 */
	public static HashMap<String, String> getConfigData(String type) {
		return getConfigData(type, null);
	}
	
	public static String getConfigDataValue(String type, String keyword) {
		HashMap<String, String> data =getConfigData(type);
		return data.get(keyword);
	}
	
	public static HashMap<String, String> getConfigData(String type, String keyword) {
		return readFile(getPath(type), keyword);
	}
	
	public static HashMap<String, String> readFile(String fileName, String keyword) {
		
		HashMap<String, String> retMap = new HashMap<String, String>();
		List<String> lines ;
		try {
			lines = Files.readAllLines(Paths.get(fileName), StandardCharsets.UTF_8);
			StringBuffer sb = new StringBuffer();
			int chk = 0;
			for (String line : lines) {
				String org = line;
				if ( keyword == null ) {
					if ( !org.trim().isEmpty()) {
						if(!org.trim().contains("[")) {
							sb.append(org);
							String[] split = org.split("=");
							retMap.put(split[0], (split.length > 1) ? split[1] : "");
						}
					}
				}
				else {
					if(org.trim().contains("["+keyword+"]")) {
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
					}//if else
				}//if else
			}//for
		} catch (IOException e) {
			e.printStackTrace();
		}
		return retMap;
	}
	
	/**
	 * type에 따른 파일 경로 찾기
	 * @param type
	 * @return
	 */
	public static String getPath(String type) {
		String fileName = type.toUpperCase()+"_FILE_NAME";
		try {
			Field field = new ConfigUtil().getClass().getDeclaredField(fileName);
			return field.get(field).toString();
		} catch (SecurityException e) {
			e.printStackTrace();
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		} catch (NoSuchFieldException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public static String setConfigData(String data, String type) {
		String fileName = "";
		
		if (type.equals("db")) {
			fileName = MARIA_FILE_NAME;
		} else if (type.equals("es")) {
			fileName = ELASTIC_FILE_NAME;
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
			br.readLine();
			dummy += ("password="+data+"\n" );
			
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
	
	public static String setConfigData(String fileName, String group, String key, String value) {
		File file = new File(ConstUtil.CONFIG_DIR+fileName);
		String dummy = "";
		boolean groupFlag = false;
		String result = "fail";
		try {
			BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
            String line;
            do {
                line = br.readLine(); //읽으며 이동
                System.out.println(line+"/"+line.contains("["+group+"]")+" / "+groupFlag);
                if(!line.contains("["+group+"]") && !groupFlag) {
                    dummy += (line + "\n" );
                }
                else {
                	if (line.contains("["+group+"]")) {
                    	groupFlag = true;
                        dummy += (line + "\n" );
                	}
                	else if ( groupFlag && line.contains(key+"=")) {
                		br.readLine();
            			dummy += (key+"="+value+"\n" );
            			break;
                	}
                	else if ( line.contains("[") ) {
                		groupFlag = false;
                		dummy += (line + "\n" );
                	}
                	else {
                		dummy += (line + "\n" );
                	}
                }
            } while(true);
			
			//3. 삭제하고자 하는 position 이후부터 dummy에 저장
			while((line = br.readLine())!=null) {
				dummy += (line + "\n" ); 
			}
			//4. FileWriter를 이용해서 덮어쓰기
			FileWriter fw = new FileWriter(ConstUtil.CONFIG_DIR+fileName);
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
			br.readLine();
            dummy += ("group_id="+index+"\n" ); 
            
            br.readLine();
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
	 * 서버 ssh 접속 excute
	 */
	public static String sshExec(String ip, String user, String pswd, String cmd) {
	    Session session = null;
	    ChannelExec channel = null;

	    try {
	        JSch jsch = new JSch();
	        session = jsch.getSession(user, ip, 22);
	        session.setPassword(pswd);
	        session.setConfig("StrictHostKeyChecking", "no");
	        session.connect(10_000);

	        channel = (ChannelExec) session.openChannel("exec");
	        channel.setCommand("sh -lc " + quoteForSh(cmd));

	        // stdout / stderr 받기
	        InputStream in = channel.getInputStream();
	        InputStream err = channel.getErrStream();

	        channel.connect(10_000);

	        String stdout = readAll(in);
	        String stderr = readAll(err);

	        // 명령 종료 대기 (exitStatus -1 방지)
	        while (!channel.isClosed()) {
	            Thread.sleep(50);
	        }
	        int exit = channel.getExitStatus();

	        // exit != 0 이어도 stdout은 리턴해주는 게 디버깅/판단에 유리함
	        // 필요하면 stderr도 포함
	        if (exit != 0 && (stdout == null || stdout.isBlank())) {
	            return (stderr == null || stderr.isBlank()) ? "fail" : stderr;
	        }
	        return stdout == null ? "" : stdout;

	    } catch (JSchException e) {
	        String m = String.valueOf(e.getMessage()).toLowerCase();
	        if (m.contains("auth fail") || m.contains("authentication failed")) {
	            throw new RuntimeException("SSH_AUTH_FAIL", e);
	        }
	        // 연결 실패를 구분하고 싶으면 여기서 SSH_CONNECT_FAIL 같은 걸로 던져도 됨
	        return "fail";
	    } catch (Exception e) {
	        return "fail";
	    } finally {
	        if (channel != null) channel.disconnect();
	        if (session != null) session.disconnect();
	    }
	}

	// util
	private static String readAll(InputStream is) throws IOException {
	    if (is == null) return "";
	    ByteArrayOutputStream baos = new ByteArrayOutputStream();
	    byte[] buf = new byte[4096];
	    int n;
	    while ((n = is.read(buf)) != -1) {
	        baos.write(buf, 0, n);
	    }
	    return baos.toString(StandardCharsets.UTF_8);
	}




	// 쉘 안전 quoting (단일따옴표 처리 포함)
	public static String shQuote(String s) {
	    if (s == null) return "''";
	    return "'" + s.replace("'", "'\"'\"'") + "'";
	}
	
	/**
	 * sh -lc 인자용 안전 quoting
	 */
	private static String quoteForSh(String s) {
	    // ' 를 '\'' 로 치환하고 전체를 '...'로 감싸기
	    return "'" + s.replace("'", "'\"'\"'") + "'";
	}
	
	/**
	 * 스트림을 끝까지 읽되, 전체 timeout을 넘기면 중단
	 */
	private static String readAllWithTimeout(InputStream in, long timeoutMs, long start, Channel channel) throws IOException {
	    ByteArrayOutputStream baos = new ByteArrayOutputStream();
	    byte[] buf = new byte[4096];

	    while (true) {
	        while (in.available() > 0) {
	            int n = in.read(buf);
	            if (n < 0) return baos.toString(StandardCharsets.UTF_8);
	            baos.write(buf, 0, n);
	        }

	        // 채널이 닫혔고 더 읽을 게 없으면 종료
	        if (channel.isClosed()) {
	            // 남은 데이터 한 번 더
	            while (in.available() > 0) {
	                int n = in.read(buf);
	                if (n < 0) break;
	                baos.write(buf, 0, n);
	            }
	            break;
	        }

	        if (System.currentTimeMillis() - start > timeoutMs) {
	            throw new IOException("Stream read timeout");
	        }

	        try { Thread.sleep(30); } catch (InterruptedException ignored) {}
	    }

	    return baos.toString(StandardCharsets.UTF_8);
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
		//System.out.println(stringToHex0x(enc));
	    return Base64.encode(enc);
	}
	
	public static void main(String[] args) {
		try {
			ConfigUtil.setConfigData(ConstUtil.CONFIG_PROXY, "global", "pair_mode", "2");
		} catch (Exception e) {
			e.printStackTrace();
		} 
	}
}
