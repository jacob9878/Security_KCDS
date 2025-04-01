package com.secrab.na.common;

import java.io.IOException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.mapper.na.AdmPolicyMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.RpcUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.MenuListVO;
import com.secrab.na.vo.MenuVO;

@Service
public class CommonService {
	private static Logger logger = LoggerFactory.getLogger(CommonService.class);
	private static String VER_FILE = "/opt/secrab/ssfs/version.txt";
	//private static String VER_FILE = "D:\\SOYEONBAEK\\version.txt";
	
	@Autowired
	private MenuMapper menuMapper;
	
	@Autowired
	private LogMapper logMapper;
	
	@Autowired
	private AdmPolicyMapper admPolicyMapper; 
	
	public List<MenuListVO> getUserList(AdmUserVO vo) throws Exception{
		MenuVO menuVO = new MenuVO();
		menuVO.setLevel(vo.getLevel());
		menuVO.setMenu_div(1);
		
		List<MenuVO> mainMenuList = menuMapper.selectUserMenu(menuVO);
		
    	List<MenuListVO> menuList = new ArrayList<MenuListVO>();
    	MenuListVO tempMenuList = new MenuListVO();
   		
    	tempMenuList.setMainMenu(mainMenuList);
    	
    	MenuVO subMenuVO = new MenuVO();
		subMenuVO.setLevel(vo.getLevel());
		subMenuVO.setMenu_div(2);
    	
		List<MenuVO> subMenuList = menuMapper.selectUserMenu(subMenuVO);
		
		tempMenuList.setSubMenu(subMenuList);
    	
		menuList.add(tempMenuList);
    	
		return menuList;
		
	}
	
	public void insertLog(String id, String ip, String code, String msg) throws Exception{    	
        logMapper.insAdmActionLog(new AdmActionLogVO(id, ip, code, msg));
    }
	
	public int admPolicyPswdLen() throws Exception {
		int chkValue = 0;
		
		logger.info("admPolicyPswdLen Start");
		
		try {
			chkValue = admPolicyMapper.selectPswdLength();
			
		} catch (Exception e) {
			logger.error("admPolicyPswdLen Err " + e);
		} 
		
		logger.info("admPolicyPswdLen End");
		
		return chkValue;
	}
	
	public static AdmUserVO getInProxyVersion(String ip, int type) throws UnknownHostException, JsonProcessingException {
		//type > 1 : cds, 2 : na
		String verInfo = "";
		String failStr = "{ \"result\": \"fail\", \"proxy\":{ \"version\":\"unknown\", \"date\":\"0\" }, \"scm\":{ \"version\":\"unknown\" }, \"vaccine\":{ \"product\":\"unknown\", \"version\":\"unknown\", \"database\":\"unknown\"} }";
		
		AdmUserVO vo = new AdmUserVO();
		
		logger.info("getInProxyVersion Start");
		try {
			if( ip != null) {
				if(type > ConstUtil.CDS) {
					verInfo = SocketUtil.nasyncRequest(1022, ConstUtil.RPC_VERSION, ip, ConstUtil.CONNECT_FAIL_CNT4);
				}else {
					verInfo = SocketUtil.syncRequest(1022, "ver\n", 5, ip);
				}
	
				if( verInfo == null || verInfo == "" || verInfo.contains("error")) { 
					verInfo = failStr;
				}
					JSONParser jsonParser = new JSONParser();
					JSONObject jsonObject = (JSONObject) jsonParser.parse(verInfo);
					if(jsonObject.get("result").toString().equals("error")) {
						jsonObject = (JSONObject) jsonParser.parse(failStr);
					}
					JSONObject proxyObject = (JSONObject) jsonParser.parse(jsonObject.get("proxy").toString());
					JSONObject vaccineObject = (JSONObject) jsonParser.parse(jsonObject.get("vaccine").toString());
					
					vo.setProxy_h_ver(proxyObject.get("version").toString());
					vo.setVaccine(vaccineObject.get("product").toString()+" "+vaccineObject.get("version").toString());
					vo.setVaccine_db(vaccineObject.get("database").toString());
					
					if(type < 2) {
						JSONObject scmObject = (JSONObject) jsonParser.parse(jsonObject.get("scm").toString());
						vo.setScm_h_ver(scmObject.get("version").toString());
					}		
			}else {
					verInfo = failStr;
			} 
		}catch (ParseException e) {
			e.printStackTrace();
		}
		
		logger.info("getInProxyVersion End");
		
		return vo;
	}
	
	public static AdmUserVO getOutProxyVersion(String ip, int type) throws Exception {
		//type > 1 : cds, 2 : na
		ip = (ip.equals("")) ? CommonUtil.getHostAddr("localhost") : ip;
		String verInfo = "";
		String failStr = "{ \"result\": \"fail\", \"proxy\":{ \"version\":\"unknown\", \"date\":\"0\" }, \"scm\":{ \"version\":\"unknown\" }, \"vaccine\":{ \"product\":\"unknown\", \"version\":\"unknown\", \"database\":\"unknown\"} }";
		AdmUserVO vo = new AdmUserVO();
		
		logger.info("getOutProxyVersion Start");
		try {
		
			// naN 서버인지 cds 서버 구분
			if(type > ConstUtil.CDS) {
				verInfo = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_N_PORT, ConstUtil.RPC_VERSION, ip, ConstUtil.CONNECT_FAIL_CNT4);
			}else {
				verInfo = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "ver\n", ip);
			}
				
			if(verInfo.equals("error")) {
				verInfo = failStr;
			}
			
			try {
				JSONParser jsonParser = new JSONParser();
				JSONObject jsonObject = (JSONObject) jsonParser.parse(verInfo);
				if(jsonObject.get("result").toString().equals("error")) {
					jsonObject = (JSONObject) jsonParser.parse(failStr);
				}
				
				JSONObject proxyObject = (JSONObject) jsonParser.parse(jsonObject.get("proxy").toString());
				JSONObject vaccineObject = (JSONObject) jsonParser.parse(jsonObject.get("vaccine").toString());
				
				vo.setProxy_n_ver(proxyObject.get("version").toString());
				vo.setVaccine(vaccineObject.get("product").toString()+" "+vaccineObject.get("version").toString());
				vo.setVaccine_db(vaccineObject.get("database").toString());
				
				if(type < 2) {
					JSONObject scmObject = (JSONObject) jsonParser.parse(jsonObject.get("scm").toString());
					vo.setScm_n_ver(scmObject.get("version").toString());
				}
			} catch (ParseException e) {
				e.printStackTrace();
			} 
		}catch (Exception e) {
			logger.error("Policy Sync Err " + e);
		}
		
		logger.info("getOutProxyVersion End");
		
		return vo;
	}
	
	
	public static AdmUserVO getNaOutProxyVersion(String ip, int type) throws Exception {
		String verInfo = "";
		String failStr = "{ \"result\": \"fail\", \"proxy\":{ \"version\":\"unknown\", \"date\":\"0\" }, \"scm\":{ \"version\":\"unknown\" }, \"vaccine\":{ \"product\":\"unknown\", \"version\":\"unknown\", \"database\":\"unknown\"} }";
		AdmUserVO vo = new AdmUserVO();
		
		logger.info("getOutProxyVersion Start");
		
		verInfo = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_N_PORT, ConstUtil.RPC_VERSION, ip, ConstUtil.CONNECT_FAIL_CNT4);
			
		if(verInfo.equals("error")) {
			verInfo = failStr;
		}
		
		try {
			JSONParser jsonParser = new JSONParser();
			JSONObject jsonObject = (JSONObject) jsonParser.parse(verInfo);
			if(jsonObject.get("result").toString().equals("error")) {
				jsonObject = (JSONObject) jsonParser.parse(failStr);
			}
			
			JSONObject proxyObject = (JSONObject) jsonParser.parse(jsonObject.get("proxy").toString());
			JSONObject vaccineObject = (JSONObject) jsonParser.parse(jsonObject.get("vaccine").toString());
			
			vo.setProxy_n_ver(proxyObject.get("version").toString());
			vo.setVaccine(vaccineObject.get("product").toString()+" "+vaccineObject.get("version").toString());
			vo.setVaccine_db(vaccineObject.get("database").toString());
			
			if(type < ConstUtil.LOC_N) {
				JSONObject scmObject = (JSONObject) jsonParser.parse(jsonObject.get("scm").toString());
				vo.setScm_n_ver(scmObject.get("version").toString());
			}
		} catch (ParseException e) {
			e.printStackTrace();
		} 
		
		logger.info("getOutProxyVersion End");
		
		return vo;
	}
	
	public static String getKCDSVersion() {
		String ver = "";
		List<String> lines;
		
		try {
			lines = Files.readAllLines(Paths.get(VER_FILE), StandardCharsets.UTF_8);
			
			StringBuffer sb = new StringBuffer();
			for (String line : lines) {
				String org = line;
				
				if ( org.trim() != "" ) {
					sb.append(org);
					ver = org;
				}
			}
		} catch (IOException e) {
			logger.error("File Not Found"+e.getMessage());
		}
		
		return ver;
	}
	
	public String getBrowser(HttpServletRequest req) {
		String userAgent = req.getHeader("user-agent");
		String browser = "";

		if(userAgent.indexOf("Trident") > -1 || userAgent.indexOf("MSIE") > -1) { //IE
			if(userAgent.indexOf("Trident/7") > -1) {
				browser = "IE 11";
			} else if(userAgent.indexOf("Trident/6") > -1) {
				browser = "IE 10";
			} else if(userAgent.indexOf("Trident/5") > -1) {
				browser = "IE 9";
			} else if(userAgent.indexOf("Trident/4") > -1) {
				browser = "IE 8";
			} else if(userAgent.indexOf("edge") > -1) {
				browser = "IE edge";
			}

		} else if(userAgent.indexOf("Whale") > -1){ //네이버 WHALE
			browser = "WHALE " + userAgent.split("Whale/")[1].toString().split(" ")[0].toString();
		} else if(userAgent.indexOf("Opera") > -1 || userAgent.indexOf("OPR") > -1){ //오페라
			if(userAgent.indexOf("Opera") > -1) {
				browser = "OPERA " + userAgent.split("Opera/")[1].toString().split(" ")[0].toString();
			}else if(userAgent.indexOf("OPR") > -1) {
				browser = "OPERA " + userAgent.split("OPR/")[1].toString().split(" ")[0].toString();
			}
		} else if(userAgent.indexOf("Firefox") > -1){ //파이어폭스
			browser = "FIREFOX " + userAgent.split("Firefox/")[1].toString().split(" ")[0].toString();
		} else if(userAgent.indexOf("Safari") > -1 && userAgent.indexOf("Chrome") == -1 ){ //사파리
			browser = "SAFARI " + userAgent.split("Safari/")[1].toString().split(" ")[0].toString();
		} else if(userAgent.indexOf("Chrome") > -1){ //크롬
			browser = "CHROME " + userAgent.split("Chrome/")[1].toString().split(" ")[0].toString();
		}

		logger.info("login userAgent ["+userAgent+"]");
		logger.info("login browser/version ["+browser+"]");

		return browser;
	}
}