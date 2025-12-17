package com.secrab.na.util;

import java.io.IOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.PrivateKey;
import java.util.ArrayList;

import javax.crypto.Cipher;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CommonUtil {

	private static Logger logger = LoggerFactory.getLogger(CommonUtil.class);
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	private static ElasticUtil elasticUtils = new ElasticUtil();
	
	/**
	 * 
	 * @param request
	 * @return
	 */
	public static String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        String urlPath = request.getServletPath();
        
        if(!urlPath.equals("/getSessionCount")) {
        	 if(!urlPath.equals("/getServerState")) {
	        	logger.info(">>>> X-FORWARDED-FOR : " + ip);
	        	 
	            if (ip == null) {
	                ip = request.getHeader("Proxy-Client-IP");
	                logger.info(">>>> Proxy-Client-IP : " + ip);
	            }
	            if (ip == null) {
	                ip = request.getHeader("WL-Proxy-Client-IP"); // 웹로직
	                logger.info(">>>> WL-Proxy-Client-IP : " + ip);
	            }
	            if (ip == null) {
	                ip = request.getHeader("HTTP_CLIENT_IP");
	                logger.info(">>>> HTTP_CLIENT_IP : " + ip);
	            }
	            if (ip == null) {
	                ip = request.getHeader("HTTP_X_FORWARDED_FOR");
	                logger.info(">>>> HTTP_X_FORWARDED_FOR : " + ip);
	            }
	            if (ip == null) {
	                ip = request.getRemoteAddr();
	            }
	            
	            //dashboard Thread close
	            Thread cdsHThread = MultiThreadUtil.getCdsHThread();
	            Thread naHThread = MultiThreadUtil.getNaHThread();
	            Thread cdsNThread = MultiThreadUtil.getCdsNThread();
	            Thread naNThread = MultiThreadUtil.getNaNThread();
	            
	            if(cdsHThread != null) {
	            	MultiThreadUtil.interrupt(cdsHThread);
	            	MultiThreadUtil.interrupt(naHThread);
	            	MultiThreadUtil.interrupt(cdsNThread);
	            }
	            
	            if (naNThread != null) { //pairmode로 인해 따로 처리
	            	MultiThreadUtil.interrupt(naNThread);
	            }
	            
	            logger.info(">>>> Result : IP Address : "+ip);
        	 } else {
        		 if (ip == null) {
                     ip = request.getHeader("Proxy-Client-IP");
                 }
                 if (ip == null) {
                     ip = request.getHeader("WL-Proxy-Client-IP"); // 웹로직
                 }
                 if (ip == null) {
                     ip = request.getHeader("HTTP_CLIENT_IP");
                 }
                 if (ip == null) {
                     ip = request.getHeader("HTTP_X_FORWARDED_FOR");
                 }
                 if (ip == null) {
                     ip = request.getRemoteAddr();
                 }
        	 }
        } else {
        	if (ip == null) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            if (ip == null) {
                ip = request.getHeader("WL-Proxy-Client-IP"); // 웹로직
            }
            if (ip == null) {
                ip = request.getHeader("HTTP_CLIENT_IP");
            }
            if (ip == null) {
                ip = request.getHeader("HTTP_X_FORWARDED_FOR");
            }
            if (ip == null) {
                ip = request.getRemoteAddr();
            }
        }
 
        return ip;
    }
	
	/**
	 * String 데이터를 Integer형으로 변환하여 전달, 빈값 혹은 NULL인 경우 default값으로 변경하여 전달.
	 * @param value 데이터
	 * @param defaults
	 * @return
	 */
	public static int getStringtoIntDefault(String value, int defaults) {
		return isNotNULL(value) ? Integer.parseInt(value) : defaults;
	}
	
	/**
	 * Int 데이터가 빈값 혹은 NULL인 경우 default값으로 변경하여 전달.
	 * @param value 데이터
	 * @param defaults
	 * @return
	 */
	public static int getIntToIntDefault(int value, int defaults) {
		return isNotNULL(value) ? value : defaults;
	}
	
	/**
	 * 데이터가 빈값 혹은 NULL인 경우 default값으로 변경하여 전달.
	 * @param value 데이터
	 * @param defaults
	 * @return
	 */
	public static String getStringDefault(String value, String defaults) {
		return isNotNULL(value) ? value : defaults;
	}
	
	/**
	 * 데이터가 빈값 혹은 NULL인 경우 default값으로 변경하여 전달.
	 * @param value 데이터
	 * @param defaults
	 * @return
	 */
	public static String getStringDefault(Object value, String defaults) {
		return isNotNULL(value) ? value.toString() : defaults;
	}
	
	/**
	 * NULL여부 체크 ( NULL인 경우 True )
	 * @param value
	 * @return
	 */
	public static Boolean isNULL(Object value) {
		return value == null;
	}
	
	/**
	 * NULL여부 체크 ( NULL이 아닌경우 True )
	 * @param value
	 * @return
	 */
	public static Boolean isNotNULL(Object value) {
		return value != null;
	}
	
	public static ArrayList<String> arraySplit( String[] array) {
		ArrayList<String> retArr = new ArrayList<String>();
		for (String str : array) {
			if (!str.trim().equals("")) {
				retArr.add(str);
			}
		}
		return retArr;
	}
	
	/**
	 * 서버 IP형식 체크
	 * @param value
	 * @return
	 * @throws UnknownHostException 
	 */
	public static String getHostAddr(String host) throws UnknownHostException {
		String addr = null;
		
		InetAddress[] Adress = InetAddress.getAllByName(host);
        for (InetAddress inetAddress : Adress) {
        	if(inetAddress instanceof Inet6Address) {
        		addr = inetAddress.getHostAddress();
        		break;
        	}
        	else if(addr == null)
        		addr = inetAddress.getHostAddress();
        }
 
        return addr;
    }
	
	public static String decryptRsa(PrivateKey privateKey, String securedValue) {
		String decryptedValue = "";
	
		try {
			Cipher cipher = Cipher.getInstance("RSA");
			/**
			* 암호화 된 값은 byte 배열이다.
			* 이를 문자열 폼으로 전송하기 위해 16진 문자열(hex)로 변경한다. 
			* 서버측에서도 값을 받을 때 hex 문자열을 받아서 이를 다시 byte 배열로 바꾼 뒤에 복호화 과정을 수행한다.
			*/
			byte[] encryptedBytes = hexToByteArray(securedValue);
			cipher.init(Cipher.DECRYPT_MODE, privateKey);
			byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
			decryptedValue = new String(decryptedBytes, "utf-8"); // 문자 인코딩 주의.
		} catch(Exception e){
			System.out.println("decryptRsa Exception Error : "+e.getMessage());
		}
		
		return decryptedValue;
	} 
	
	/** 
	 * 16진 문자열을 byte 배열로 변환한다. 
	 */
	public static byte[] hexToByteArray(String hex) {
		if (hex == null || hex.length() % 2 != 0) {
			return new byte[]{};
		}
	 
		byte[] bytes = new byte[hex.length() / 2];
		for (int i = 0; i < hex.length(); i += 2) {
			byte value = (byte)Integer.parseInt(hex.substring(i, i + 2), 16);
			bytes[(int) Math.floor(i / 2)] = value;
		}
		
		return bytes;
	}
	
	/**
	 * DISK 단위 계산
	 */
	public static double stringDiskToDouble(String diskVal) {
		if ( diskVal == null ) {
			return 0;
		}
		String Type = diskVal.substring(diskVal.length()-2);
		double value = Double.parseDouble(diskVal.substring(0, diskVal.length()-2));
		
		switch (Type) {
		case "tb":case"TB":
			value = value * 1000;
			break;
		default:
			break;
		}
		return value;
	}
	
	public static boolean isRequestSuccessful(String response) {
        try {
        	JSONParser jsonParser = new JSONParser();
            JSONObject inJsonObject = (JSONObject) jsonParser.parse(response);
            String result = inJsonObject.get("result").toString();
            return "ok".equalsIgnoreCase(result);
        } catch (ParseException e) {
            logger.debug("Error : "+ e.getMessage());
            return false;
        }
    }

	public static String getResult(String response) {
        try {
        	JSONParser jsonParser = new JSONParser();
            JSONObject inJsonObject = (JSONObject) jsonParser.parse(response);
            return inJsonObject.get("result").toString();
        } catch (ParseException e) {
            e.printStackTrace();
            return "error";
        }
	}
    
	
	/**
	 * 비트 연산 결과 출력
	 * @param options
	 * @param grpName
	 * @return 포함인 경우 true, 미 포함인 경우 false
	 */
	public static boolean checkBitData( int options, int option) {
		if ((options & option) == option) {
			return true;
		}
		return false;
	}
	
	/**
	 * 
	 * @param errorCode
	 * @return
	 */
	public static String errorPage( int errorCode) {
		String retStr="";
		switch (errorCode) {
		case 404:case 405:case 400: {
			retStr="error/"+errorCode;
			break;
		}
		case 409:
			retStr="login/duplicate";
			break;
		case 403:
			retStr="/login";
			break;
		default:
			retStr="";
		}
		return retStr;
	}
	
	
	/**
	 * 
	 * @param req
	 * @param res
	 * @param httpSession
	 * @return 200 ok, 405 error, 409 duplicate, 403 login
	 * @throws Exception
	 */
	public static int checkSecurity(HttpServletRequest req, HttpServletResponse res, AdmUserVO userVO, String sessionId, int menuLevel) throws Exception {
		//referer Check
		String refererURL = req.getHeader("referer");
		String urlStr[] = refererURL.split("\\?");
		
		if(req.getHeader("referer") != "") {
			boolean isValidSessionID = false;
			try {
				isValidSessionID = Pbkdf2PasswordEncoderUtil.matches(sessionId, urlStr[1]);
			} catch (Exception e) {
				try {
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
					         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
				} catch (IOException ioe) {
					logger.error(ioe.getMessage());
				}
			}
			
			if(isValidSessionID == false) {
				return 405;
			} else {
				logger.info("protocolDetailList Session ID Check End");
				if ( menuLevel > 0) {
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						return 200;
					}
					else {
						return 405;
					}
				}
				else {
					return 200;
				}
			}
		} else {
			return 405;
		}
	}
}
