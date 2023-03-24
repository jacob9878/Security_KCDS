package com.secrab.na.controller.dashboard;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
//import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.AdmPolicyMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.sun.management.OperatingSystemMXBean;

import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class ServerStateController {
	private static Logger logger = LoggerFactory.getLogger(ServerStateController.class);
	private final ElasticService elasticService;
	
	private static String os = System.getProperty("os.name").toLowerCase();
	private static String inResult = "fail";
	private static String inCpu = "0/0.0";
	private static String inDisk = "0/0";
	private static String inMemory = "0/0";
	private static String inSud = "false";
	private static String outResult = "fail";
	private static String outCpu = "0/0.0";
	private static String outDisk = "0/0";
	private static String outMemory = "0/0";
	private static String outSud = "false";
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.AdmPolicyMapper")
	AdmPolicyMapper admPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/getServerState"}, method= {RequestMethod.POST})
	public @ResponseBody Map serverState (HttpServletRequest req, HttpServletResponse res) throws Exception {
		Map<String, Object> map = new HashMap<>();

		logger.info("ServerState Start");
		
		int logPercent = admPolicyMapper.selectLogDiskPercent("log_disk_percent");
		int logMaxPercent = admPolicyMapper.selectLogDiskPercent("log_disk_max_percent");
		
		String ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
		
		getInSocketData(ip);
		getOutSocketData(ip);
		
		int code = elasticService.searchIntegrityDashboard("secrab-integrity", 1, 1);
		int naCode = elasticService.searchIntegrityDashboard("secrab-integrity", 0, 2);
		
		if(code < 0) { //no such index
			map.put("integrity", 3);
		} else {
			map.put("integrity", code);
		}
		
		if(naCode < 0) { //no such index
			map.put("naIntegrity", 3);
		} else {
			map.put("naIntegrity", naCode);
		}
		
		int outCode = elasticService.searchIntegrityDashboard("secrab-integrity", 2, 1);
		
		if(outCode < 0) { //no such index
			map.put("outIntegrity", 3);	
		} else {
			map.put("outIntegrity", outCode);
		}
		
		map.put("elastic", getElasticDisk(ip));
		map.put("logPercent", logPercent);
		map.put("logMaxPercent", logMaxPercent);
		map.put("inResult", inResult);
		if(inResult.equals("fail")) {
			map.put("inCpu", getCpu());
			map.put("inMemory", getMemory());
			map.put("inDisk", getDisk());
		} else {
			map.put("inCpu", inCpu);
			map.put("inDisk", inDisk);
			map.put("inMemory", inMemory);
			map.put("inSud", inSud);
		}
		map.put("outResult", outResult);
		map.put("outCpu", outCpu);
		map.put("outDisk", outDisk);
		map.put("outMemory", outMemory);
		map.put("outSud", outSud);
		
		//na
		map.put("naStatus", getNaStatus());
		map.put("naCpu", getNaCpu());
		map.put("naMemory", getNaMemory());
		map.put("naDisk", getNaDisk());
		map.put("naElastic", getNaElasticDisk());
		
		logger.info("ServerState end");
		
		return map;
	}
	
	@RequestMapping(value={"/getProcessStatus"}, method= {RequestMethod.POST})
	public @ResponseBody Map processStatus (HttpServletRequest req, HttpServletResponse res, HttpSession httpSession, @RequestBody Map<String, Object> param) throws Exception {
		Map<String, Object> map = new HashMap<>();
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		int server = (int) param.get("server");
		String msg = "자체시험 수동 검사";
		
		String inResult = "fail";
		String outResult = "fail";
		
		logger.info("processStatus Start  server : "+server);
		
		if(server < 2) { //cds
			String ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
			
			inResult = SocketUtil.handleRequest(1022, ip);
			outResult = SocketUtil.handleRequest(1023, ip);
			
			int inCode = (inResult.equals("success")) ? 1 : 2;
			int outCode = (outResult.equals("success")) ? 1 : 2;
					
			map.put("inResult", inResult);
			map.put("outResult", outResult);
			elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.INFO).node(1).location(1).type(ConstUtil.START).code(inCode)
					.message("프로세스 수동검사 요청").module("CHECK_WEB").build(), ip);
			elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.INFO).node(1).location(2).type(ConstUtil.START).code(outCode)
					.message("프로세스 수동검사 요청").module("CHECK_WEB").build(), ip);
		} else {
			int result = getNaStatus();
			
			map.put("status", result);
			
			int code = (result > 0) ? 1 : 2;
			
			elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.INFO).node(1).location(1).type(ConstUtil.START).code(code)
					.message("프로세스 수동검사 요청").module("CHECK_WEB").build(), "");
		}
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
		
		logger.info("processStatus end");
		
		return map;
	}
	
	public static String getCpu() {
		String cpu="";
		OperatingSystemMXBean osbean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
		try {
			//CPU값을 가져올때 1초를 쉬지 않으면 -100을 리턴한다.
			Thread.sleep(1000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		cpu = String.format("%.1f", osbean.getSystemCpuLoad()*100)+"/0.0";
		
		logger.info("Cpu >> " +cpu);
		
		return cpu;
	}
	
	
	public static StringBuilder getMemory() {

		StringBuilder sb = new StringBuilder();
		StringBuilder result = new StringBuilder();
		try {
			if (os.contains("win")) { 
				Runtime runtime = Runtime.getRuntime();
				
				long allocatedMemory = runtime.totalMemory();
				long useMemory = runtime.totalMemory() - runtime.freeMemory();
				sb.append("total memory: " + allocatedMemory/1024/1024+" Mbyte");
				sb.append("/ use memory: " + useMemory/1024/1024+" Mbyte");
				
				result.append(allocatedMemory/1024/1024+"/"+useMemory/1024/1024);
				
				logger.info("Memory >> " +sb);
			}
			else {
				Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "free | grep Mem"});
				BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
				String memory = input.readLine().toString();
				if ( memory != null) {
					memory = memory.substring(11, memory.length());
					memory = memory.replace(" ", "/");
					String[] memorys = memory.split("/");
					ArrayList<String> test = new ArrayList<String>();
					for (int i = 0; i < memorys.length; i++) {
						if ( memorys[i].length() != 0 ) {
							test.add(memorys[i]);
						}
					}
					
					long allocatedMemory = Long.parseLong(test.get(0));
					long useMemory = Long.parseLong(test.get(1));
					sb.append("total memory: " + allocatedMemory/1024+" Mbyte");
					sb.append("/ use memory: " + useMemory/1024+" Mbyte");
					result.append(allocatedMemory/1024+"/"+useMemory/1024);
				}
				else{
					Runtime runtime = Runtime.getRuntime();
					long allocatedMemory = runtime.totalMemory();
					long useMemory = runtime.totalMemory() - runtime.freeMemory();
					sb.append("total memory: " + allocatedMemory/1024/1024+" Mbyte");
					sb.append("/ use memory: " + useMemory/1024/1024+" Mbyte");
					result.append(allocatedMemory/1024/1024+"/"+useMemory/1024/1024);
					logger.info("Memory >> " +sb);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		logger.info("Status >> " +sb.toString());
		return result;
	}
	
	public static StringBuilder getDisk() {
		File[] roots = File.listRoots();
        StringBuilder sb = new StringBuilder();
        StringBuilder result = new StringBuilder();
        
        double total = 0;
        double useable = 0;
        for (File root : roots) {
        	total += root.getTotalSpace() / Math.pow(1024, 3);
        	useable += root.getUsableSpace() / Math.pow(1024, 3);
        }
        
        sb.append("Total space (Gbytes): ");
        sb.append(total);
        sb.append("/ Used space (Gbytes): ");
        sb.append(String.format("%.1f", (total-useable)));
        
        result.append(total+"/"+String.format("%.1f", (total-useable)));
        
        logger.info("Disk >> " +sb);
        
        return result;
	}
	
	public static StringBuilder getElasticDisk(String ip) throws UnknownHostException {
		String used = "0GB";
		String avail = "0GB";
		String total = "0GB";
		StringBuilder result = new StringBuilder();

		String HOST = "127.0.0.1";
		int PORT = 1026;
		String ID = "elastic"; 
		String PW = "korea212$"; 
		
		try {
			if (os.contains("win")) { 
				result.append(used+"/"+avail+"/"+total);
			} else {
				HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
				//HOST = map.get("host");
				HOST = ip;
				PORT = Integer.parseInt(map.get("port"));
				ID = map.get("user");
				PW = map.get("password");
				
				//logger.info("Elastic getElasticDisk :>> " +HOST+":"+PORT);
				
				Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl --insecure -u "+ID+":"+PW+" 'https://"+HOST+":"+PORT+"/_cat/allocation?v&format=json'"});
				BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
				
				String jsonData = input.readLine();
				
				if(!(jsonData == null || jsonData.trim().isEmpty())) {
					try {
						JSONParser jsonParse = new JSONParser();
						
						JSONArray array = (JSONArray) jsonParse.parse(jsonData);
						
						JSONObject jsonObj = (JSONObject) array.get(0); 
						
						used = (String) jsonObj.get("disk.used");
						used = used.toUpperCase();
						
						avail = (String) jsonObj.get("disk.avail");
						avail = avail.toUpperCase();
						
						total = (String) jsonObj.get("disk.total");
						total = total.toUpperCase();
						
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				
				result.append(used+"/"+avail+"/"+total);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		logger.info("Elastic >> " +result);
		
		return result;
	}
	
	public static void getInSocketData(String ip) throws UnknownHostException {
		String inInfo = "";
		
		logger.info("getInSocketData Start");
		
		if (os.contains("win")) { 
			inInfo = "{ \"result\": \"fail\", \"cpu\":{ \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		} else {
			inInfo = SocketUtil.syncRequest(1022, "si hwstat\n", ip);
		}
			
		if(inInfo == "error") {
			inInfo = "{ \"result\": \"fail\", \"cpu\":{ \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		}
		
		try {
			JSONParser jsonParser = new JSONParser();
			JSONObject inJsonObject = (JSONObject) jsonParser.parse(inInfo);
			JSONObject cpuObject = (JSONObject) jsonParser.parse(inJsonObject.get("cpu").toString());
			JSONObject memObject = (JSONObject) jsonParser.parse(inJsonObject.get("memory").toString());
			JSONObject diskObject = (JSONObject) jsonParser.parse(inJsonObject.get("storage").toString());
			JSONObject inSudObject = (JSONObject) jsonParser.parse(inJsonObject.get("sud").toString());
			
			double diskTotal = Double.parseDouble(diskObject.get("total").toString());
			double diskUsage = Double.parseDouble(diskObject.get("usage").toString());
			
			inResult = inJsonObject.get("result").toString();
			inCpu = cpuObject.get("usage").toString()+"/"+cpuObject.get("temperature").toString();
			inDisk = diskTotal/1024+"/"+String.format("%.1f", diskUsage/1024);
			inMemory = memObject.get("total")+"/"+memObject.get("usage");
			inSud = inSudObject.get("mounted").toString();
		} catch (ParseException e) {
			e.printStackTrace();
		} finally {
			//logger.info("inInfo >> " +inInfo);
		}
		
		logger.info("getInSocketData End");
	}
	
	public static void getOutSocketData(String ip) throws UnknownHostException {
		String outInfo = "";
		
		logger.info("getOutSocketData Start");
		
		if (os.contains("win")) { 
			outInfo = "{ \"result\": \"fail\", \"cpu\":{ \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		} else {
			outInfo = SocketUtil.syncRequest(1023, "si hwstat\n", ip);				
		}
			
		if(outInfo == "error") {
			outInfo = "{ \"result\": \"fail\", \"cpu\":{ \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		}
		
		try {
			JSONParser jsonParser = new JSONParser();
			JSONObject outJsonObject = (JSONObject) jsonParser.parse(outInfo);
			JSONObject cpuObject = (JSONObject) jsonParser.parse(outJsonObject.get("cpu").toString());
			JSONObject memObject = (JSONObject) jsonParser.parse(outJsonObject.get("memory").toString());
			JSONObject diskObject = (JSONObject) jsonParser.parse(outJsonObject.get("storage").toString());
			JSONObject outSudObject = (JSONObject) jsonParser.parse(outJsonObject.get("sud").toString());
			
			double diskTotal = Double.parseDouble(diskObject.get("total").toString());
			double diskUsage = Double.parseDouble(diskObject.get("usage").toString());
			
			outResult = outJsonObject.get("result").toString();
			outCpu = cpuObject.get("usage").toString()+"/"+cpuObject.get("temperature").toString();
			outDisk = diskTotal/1024+"/"+String.format("%.1f", diskUsage/1024);
			outMemory = memObject.get("total")+"/"+memObject.get("usage");
			outSud = outSudObject.get("mounted").toString();
		} catch (ParseException e) {
			e.printStackTrace();
		} finally {
			//logger.info("outInfo >> " +outInfo);
		} 
		
		logger.info("getOutSocketData End");
	}
	
	public static int getNaStatus() {
		
		int result = 0;
		try {
			if (os.contains("win")) { 
				result = 1;
			}
			else {
				Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "ps -ef | grep na_mng | grep -v grep"});
				BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
				if ( input.readLine() != null) {
					result = 1;
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		logger.info("Status >> " +result);
		
		return result;
	}
	
	public static String getNaCpu() {
		String cpu="";
		OperatingSystemMXBean osbean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
		try {
			//CPU값을 가져올때 1초를 쉬지 않으면 -100을 리턴한다.
			Thread.sleep(1000);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		cpu = String.format("%.1f", osbean.getSystemCpuLoad()*100);
		
		logger.info("Cpu >> " +cpu);
		
		return cpu;
	}
	
	
	public static StringBuilder getNaMemory() {

		StringBuilder sb = new StringBuilder();
		StringBuilder result = new StringBuilder();
		try {
			if (os.contains("win")) { 
				Runtime runtime = Runtime.getRuntime();
				
				long allocatedMemory = runtime.totalMemory();
				long useMemory = runtime.totalMemory() - runtime.freeMemory();
				sb.append("total memory: " + allocatedMemory/1024/1024+" Mbyte");
				sb.append("/ use memory: " + useMemory/1024/1024+" Mbyte");
				
				result.append(allocatedMemory/1024/1024+"/"+useMemory/1024/1024);
				
				logger.info("Memory >> " +sb);
			}
			else {
				Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "free | grep Mem"});
				BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
				String memory = input.readLine().toString();
				if ( memory != null) {
					memory = memory.substring(11, memory.length());
					memory = memory.replace(" ", "/");
					String[] memorys = memory.split("/");
					ArrayList<String> test = new ArrayList<String>();
					for (int i = 0; i < memorys.length; i++) {
						if ( memorys[i].length() != 0 ) {
							test.add(memorys[i]);
						}
					}
					
					long allocatedMemory = Long.parseLong(test.get(0));
					long useMemory = Long.parseLong(test.get(1));
					sb.append("total memory: " + allocatedMemory/1024+" Mbyte");
					sb.append("/ use memory: " + useMemory/1024+" Mbyte");
					result.append(allocatedMemory/1024+"/"+useMemory/1024);
				}
				else{
					Runtime runtime = Runtime.getRuntime();
					long allocatedMemory = runtime.totalMemory();
					long useMemory = runtime.totalMemory() - runtime.freeMemory();
					sb.append("total memory: " + allocatedMemory/1024/1024+" Mbyte");
					sb.append("/ use memory: " + useMemory/1024/1024+" Mbyte");
					result.append(allocatedMemory/1024/1024+"/"+useMemory/1024/1024);
					logger.info("Memory >> " +sb);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		logger.info("Status >> " +sb.toString());
		return result;
	}
	
	public static StringBuilder getNaDisk() {
		File[] roots = File.listRoots();
        StringBuilder sb = new StringBuilder();
        StringBuilder result = new StringBuilder();
        
        double total = 0;
        double useable = 0;
        for (File root : roots) {
        	total += root.getTotalSpace() / Math.pow(1024, 3);
        	useable += root.getUsableSpace() / Math.pow(1024, 3);
        }
        
        sb.append("Total space (Gbytes): ");
        sb.append(total);
        sb.append("/ Used space (Gbytes): ");
        sb.append(String.format("%.1f", (total-useable)));
        
        result.append(total+"/"+String.format("%.1f", (total-useable)));
        
        logger.info("Disk >> " +sb);
        
        return result;
	}
	
	public static StringBuilder getNaElasticDisk() {
		return ElasticUtil.getElasticDisk("");
	}
	
}
