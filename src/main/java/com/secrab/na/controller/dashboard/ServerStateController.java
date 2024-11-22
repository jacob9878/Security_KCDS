package com.secrab.na.controller.dashboard;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.UnknownHostException;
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
import org.springframework.web.servlet.ModelAndView;

import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.AdmPolicyMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MultiThreadUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;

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
	private static String outResult = "fail";
	private static String outCpu = "0/0.0";
	private static String outDisk = "0/0";
	private static String outMemory = "0/0";
	
	private static String inTcp = "0";
	private static String inUdp = "0";
	private static String outTcp = "0";
	private static String outUdp = "0";
	
	private static String cdsInResult = "fail";
	private static String cdsInCpu = "0/0.0";
	private static String cdsInDisk = "0/0";
	private static String cdsInMemory = "0/0";
	
	private static String naOutResult = "fail";
	private static String naOutCpu = "0/0.0";
	private static String naOutDisk = "0/0";
	private static String naOutMemory = "0/0";
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.AdmPolicyMapper")
	AdmPolicyMapper admPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@RequestMapping(value={"/getSessionCount"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> getSessionCount (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> data) throws Exception {
		Map<String, Object> map = new HashMap<>();
		//String naPairmode = (String) data.get("naPairmode");

		//cds ip
		String ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
		
		//임계 값, 포화 값
		int logPercent = admPolicyMapper.selectLogDiskPercent("log_disk_percent");
		int logMaxPercent = admPolicyMapper.selectLogDiskPercent("log_disk_max_percent");
		
		dataParsing(MultiThreadUtil.atomicCdsHData.toString(), MultiThreadUtil.atomicNaHData.get(), MultiThreadUtil.atomicCdsNData.toString(), MultiThreadUtil.atomicNaNData.toString());
		
		map.put("inTcp", inTcp);
		map.put("inUdp", inUdp);
		map.put("outTcp", outTcp);
		map.put("outUdp", outUdp);
		
		map.put("inCpu", inCpu);
		map.put("inDisk", inDisk);
		map.put("inMemory", inMemory);
		
		map.put("cdsInCpu", cdsInCpu);
		map.put("cdsInDisk", cdsInDisk);
		map.put("cdsInMemory", cdsInMemory);
		
		map.put("outCpu", outCpu);
		map.put("outDisk", outDisk);
		map.put("outMemory", outMemory);
		
		map.put("naOutCpu", naOutCpu);
		map.put("naOutDisk", naOutDisk);
		map.put("naOutMemory", naOutMemory);
		
		map.put("elastic", getElasticDisk("localhost"));
		map.put("cdsElastic", getElasticDisk(ip));
		
		map.put("logPercent", logPercent);
		map.put("logMaxPercent", logMaxPercent);
		
		return map;
	}
	
	@RequestMapping(value={"/getServerState"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> serverState (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> data) throws Exception {
		Map<String, Object> map = new HashMap<>();
			
		int code = elasticService.searchIntegrityDashboard("secrab-integrity", 1, 1);
		int naCode = elasticService.searchIntegrityDashboard("secrab-integrity", 1, 2);
		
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
		
		Map<String, Object> inMap = elasticService.sessionCountSearch(2, 1);
		map.put("connTotal", (int) inMap.get("connTotal"));
		map.put("connIp", (int) inMap.get("connIp"));
		map.put("connMac", (int) inMap.get("connMac"));
		map.put("connProtocol", (int) inMap.get("connProtocol"));
		map.put("connVirus", (int) inMap.get("connVirus"));
		map.put("connSocket", (int) inMap.get("connSocket"));
		map.put("connEtc", (int) inMap.get("connEtc"));
		
		Map<String, Object> outMap = elasticService.sessionCountSearch(2, 2);
		map.put("outConnTotal", (int) outMap.get("connTotal"));
		map.put("outConnIp", (int) outMap.get("connIp"));
		map.put("outConnMac", (int) outMap.get("connMac"));
		map.put("outConnProtocol", (int) outMap.get("connProtocol"));
		map.put("outConnVirus", (int) outMap.get("connVirus"));
		map.put("outConnSocket", (int) outMap.get("connSocket"));
		map.put("outConnEtc", (int) outMap.get("connEtc"));
		
		map.put("inResult", inResult);
		map.put("cdsInResult", cdsInResult);
		map.put("outResult", outResult);
		map.put("naOutResult", naOutResult);
		
		return map;
	}
	
	@RequestMapping(value={"/getProcessStatus"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> processStatus (HttpServletRequest req, HttpServletResponse res, HttpSession httpSession, @RequestBody Map<String, Object> param) throws Exception {
		Map<String, Object> map = new HashMap<>();
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		int server = (int) param.get("server");
		String msg = "프로세스 수동검사 요청";
		
		String inResult = "fail";
		String outResult = "fail";
		
		if(server < 2) { //cds
			String ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
			
			inResult = SocketUtil.handleRequest(1022, ip);
			outResult = SocketUtil.handleRequest(1023, ip);
			
			int inCode = (inResult.equals("success")) ? 1 : 2;
			int outCode = (outResult.equals("success")) ? 1 : 2;
					
			map.put("inResult", inResult);
			map.put("outResult", outResult);

			//CDS H LOG 기록
			elasticService.insertElsLogs(ConstUtil.ES_PROCESS, server, 
					ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H)
					.type(ConstUtil.ELS_TPYE_MENUAL).code(inCode)
					.message(msg).module("kcds_web").build());
			//CDS N LOG 기록
			elasticService.insertElsLogs(ConstUtil.ES_PROCESS, server, 
					ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_N)
					.type(ConstUtil.ELS_TPYE_MENUAL).code(outCode)
					.message(msg).module("kcds_web").build());
		} else {
			String ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
			
			String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
			//pair_mode 적용
			String naPairmode = (String) param.get("naPairmode");
			
			inResult = SocketUtil.nahandleRequest(1022, na_ip);
			int inCode = (inResult.equals("success")) ? 1 : 2;
			map.put("inResult", inResult);
			
			//NA H LOG 기록
			elasticService.insertElsLogs(ConstUtil.ES_PROCESS, server, 
					ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_H)
					.type(ConstUtil.ELS_TPYE_MENUAL).code(inCode)
					.message(msg).module("kcds_web").build());
			
			if (naPairmode.equals("1")) {
				outResult = SocketUtil.nahandleRequest(1033, ip);
				int outCode = (outResult.equals("success")) ? 1 : 2;
				map.put("outResult", outResult);
				
				//NA N LOG 기록
				elasticService.insertElsLogs(ConstUtil.ES_PROCESS, server, 
						ElasticLogVO.builder().level(ConstUtil.INFO).node(1).location(ConstUtil.LOC_N)
						.type(ConstUtil.ELS_TPYE_MENUAL).code(outCode)
						.message(msg).module("kcds_web").build());
			}
		}
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
		
		logger.info("processStatus end");
		
		return map;
	}
	
	public static StringBuilder getElasticDisk(String ip) throws UnknownHostException {
		String used = "0";
		StringBuilder result = new StringBuilder();

		String HOST = "127.0.0.1";
		int PORT = 1026;
		String ID = "elastic"; 
		String PW = "Korea212$"; 
		
		try {
			if (os.contains("win")) { 
				result.append(used);
			} else {
				HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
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
						
						used = (String) jsonObj.get("disk.percent");
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				
				result.append(used);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		//logger.info("Elastic >> " +result);
		
		return result;
	}
	
	//H CDS 서비스 상태
	public static Map<String, Object> getInSocketData(String ip) throws UnknownHostException {
		String inInfo = "";
		Map<String, Object> map = new HashMap<>();
		
		logger.info("getInSocketData Start");
		
		if (os.contains("win")) { 
			inInfo = "{ \"result\": \"fail\", \"cpu\":{ \"model\":\"unknown\", \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		} else {
			inInfo = SocketUtil.syncRequest(1022, "si hwstat\n", ip);
		}
			
		if(inInfo == "error") {
			inInfo = "{ \"result\": \"fail\", \"cpu\":{ \"model\":\"unknown\", \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		}
		
		try {
			JSONParser jsonParser = new JSONParser();
			JSONObject inJsonObject = (JSONObject) jsonParser.parse(inInfo);
			JSONObject cpuObject = (JSONObject) jsonParser.parse(inJsonObject.get("cpu").toString());
			JSONObject memObject = (JSONObject) jsonParser.parse(inJsonObject.get("memory").toString());
			JSONObject diskObject = (JSONObject) jsonParser.parse(inJsonObject.get("storage").toString());
			JSONObject sudObject = (JSONObject) jsonParser.parse(inJsonObject.get("sud").toString());
			
			double diskTotal = Double.parseDouble(diskObject.get("total").toString());
			double diskUsage = Double.parseDouble(diskObject.get("usage").toString());
			
			inResult = inJsonObject.get("result").toString();
			inCpu = cpuObject.get("usage").toString()+"/"+cpuObject.get("temperature").toString();
			inDisk = diskTotal/1024+"/"+String.format("%.1f", diskUsage/1024);
			inMemory = memObject.get("total")+"/"+memObject.get("usage");
			
			map.put("model", cpuObject.get("model").toString());
			map.put("temperature", cpuObject.get("temperature").toString());
			map.put("memory", memObject.get("total"));
			map.put("disk", String.format("%.1f", diskTotal/1024));
			map.put("sud", sudObject.get("mounted").toString());
			
			
		} catch (ParseException e) {
			e.printStackTrace();
		} finally {
			//logger.info("inInfo >> " +inInfo);
		}
		
		logger.info("getInSocketData End");
		
		return map;
	}
	
	//H Na 서비스 상태
	public static Map<String, Object> getNaInSocketData(String ip) throws UnknownHostException {
		logger.info("ip : {}", ip);		String inInfo = "";
		Map<String, Object> map = new HashMap<>();
		
		logger.info("getInSocketData Start");
		
		if (os.contains("win")) { 
			inInfo = "{ \"result\": \"fail\", \"cpu\":{ \"model\":\"unknown\", \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		} else {
			inInfo = SocketUtil.nasyncRequest(1022, ConstUtil.RPC_SWSTATUS, ip, ConstUtil.CONNECT_FAIL_CNT0);
		}
			
		if(inInfo == "error") {
			inInfo = "{ \"result\": \"fail\", \"cpu\":{ \"model\":\"unknown\", \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		}
		
		try {
			JSONParser jsonParser = new JSONParser();
			JSONObject inJsonObject = (JSONObject) jsonParser.parse(inInfo);
			JSONObject cpuObject = (JSONObject) jsonParser.parse(inJsonObject.get("cpu").toString());
			JSONObject memObject = (JSONObject) jsonParser.parse(inJsonObject.get("memory").toString());
			JSONObject diskObject = (JSONObject) jsonParser.parse(inJsonObject.get("storage").toString());
			JSONObject sudObject = (JSONObject) jsonParser.parse(inJsonObject.get("sud").toString());
			
			double diskTotal = Double.parseDouble(diskObject.get("total").toString());
			double diskUsage = Double.parseDouble(diskObject.get("usage").toString());
			
			inResult = inJsonObject.get("result").toString();
			inCpu = cpuObject.get("usage").toString()+"/"+cpuObject.get("temperature").toString();
			inDisk = diskTotal/1024+"/"+String.format("%.1f", diskUsage/1024);
			inMemory = memObject.get("total")+"/"+memObject.get("usage");
			
			map.put("model", cpuObject.get("model").toString());
			map.put("temperature", cpuObject.get("temperature").toString());
			map.put("memory", memObject.get("total"));
			map.put("disk", String.format("%.1f", diskTotal/1024));
			map.put("sud", sudObject.get("mounted").toString());
			
			
		} catch (ParseException e) {
			e.printStackTrace();
		} finally {
			//logger.info("inInfo >> " +inInfo);
		}
		
		logger.info("getInSocketData End");
		
		return map;
	}
	
	//N CDS 서비스 상태
	public static Map<String, Object> getOutSocketData(String ip) throws UnknownHostException {
		String outInfo = "";
		Map<String, Object> map = new HashMap<>();
		
		logger.info("getOutSocketData Start");
		
		if (os.contains("win")) { 
			outInfo = "{ \"result\": \"fail\", \"cpu\":{ \"model\":\"unknown\", \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		} else {
			outInfo = SocketUtil.syncRequest(1023, "si hwstat\n", ip);				
		}
			
		if(outInfo == "error") {
			outInfo = "{ \"result\": \"fail\", \"cpu\":{ \"model\":\"unknown\", \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
		}
		
		try {
			JSONParser jsonParser = new JSONParser();
			JSONObject outJsonObject = (JSONObject) jsonParser.parse(outInfo);
			JSONObject cpuObject = (JSONObject) jsonParser.parse(outJsonObject.get("cpu").toString());
			JSONObject memObject = (JSONObject) jsonParser.parse(outJsonObject.get("memory").toString());
			JSONObject diskObject = (JSONObject) jsonParser.parse(outJsonObject.get("storage").toString());
			JSONObject sudObject = (JSONObject) jsonParser.parse(outJsonObject.get("sud").toString());
			
			double diskTotal = Double.parseDouble(diskObject.get("total").toString());
			double diskUsage = Double.parseDouble(diskObject.get("usage").toString());
			
			outResult = outJsonObject.get("result").toString();
			outCpu = cpuObject.get("usage").toString()+"/"+cpuObject.get("temperature").toString();
			outDisk = diskTotal/1024+"/"+String.format("%.1f", diskUsage/1024);
			outMemory = memObject.get("total")+"/"+memObject.get("usage");
			
			map.put("model", cpuObject.get("model").toString());
			map.put("temperature", cpuObject.get("temperature").toString());
			map.put("memory", memObject.get("total"));
			map.put("disk", String.format("%.1f", diskTotal/1024));
			map.put("sud", sudObject.get("mounted").toString());
		} catch (ParseException e) {
			e.printStackTrace();
		} finally {
			logger.info("outInfo >> " +outInfo);
		} 
		
		logger.info("getOutSocketData End");
		
		return map;
	}
	
	//N Na 서비스 상태
		public static Map<String, Object> getOutNaSocketData(String ip) throws UnknownHostException {
			String outInfo = "";
			Map<String, Object> map = new HashMap<>();
			
			logger.info("getOutSocketData Start");
			
			if (os.contains("win")) { 
				outInfo = "{ \"result\": \"fail\", \"cpu\":{ \"model\":\"unknown\", \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
			} else {
				outInfo = SocketUtil.nasyncRequest(1033, ConstUtil.RPC_SWSTATUS, ip, ConstUtil.CONNECT_FAIL_CNT0);				
			}
				
			if(outInfo == "error") {
				outInfo = "{ \"result\": \"fail\", \"cpu\":{ \"model\":\"unknown\", \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" }, \"sud\":{ \"mounted\":\"false\" } }";
			}
			
			try {
				JSONParser jsonParser = new JSONParser();
				JSONObject outJsonObject = (JSONObject) jsonParser.parse(outInfo);
				JSONObject cpuObject = (JSONObject) jsonParser.parse(outJsonObject.get("cpu").toString());
				JSONObject memObject = (JSONObject) jsonParser.parse(outJsonObject.get("memory").toString());
				JSONObject diskObject = (JSONObject) jsonParser.parse(outJsonObject.get("storage").toString());
				JSONObject sudObject = (JSONObject) jsonParser.parse(outJsonObject.get("sud").toString());
				
				double diskTotal = Double.parseDouble(diskObject.get("total").toString());
				double diskUsage = Double.parseDouble(diskObject.get("usage").toString());
				
				outResult = outJsonObject.get("result").toString();
				outCpu = cpuObject.get("usage").toString()+"/"+cpuObject.get("temperature").toString();
				outDisk = diskTotal/1024+"/"+String.format("%.1f", diskUsage/1024);
				outMemory = memObject.get("total")+"/"+memObject.get("usage");
				
				map.put("model", cpuObject.get("model").toString());
				map.put("temperature", cpuObject.get("temperature").toString());
				map.put("memory", memObject.get("total"));
				map.put("disk", String.format("%.1f", diskTotal/1024));
				map.put("sud", sudObject.get("mounted").toString());
			} catch (ParseException e) {
				e.printStackTrace();
			} finally {
				//logger.info("outInfo >> " +outInfo);
			} 
			
			logger.info("getOutSocketData End");
			
			return map;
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
	
	public static StringBuilder getNaElasticDisk() {
		return ElasticUtil.getElasticDisk("");
	}
	
	//내부 세션 접속 현황
	public static void getInSessionData(String ip, String na_ip) throws UnknownHostException {
		String inInfo = "", cdsInInfo = "";
		
		inInfo = SocketUtil.nasyncRequestTest(1022, na_ip);
		cdsInInfo = SocketUtil.syncRequest(1022, "si hwstat\n", ip);
		
		if(inInfo == "error") {
			inInfo = "[{ \"result\": \"fail\", \"origin_tcp\":\"0\", \"origin_udp\":\"0\", \"opposite_tcp\":\"0\", \"opposite_udp\":\"0\" },{ \"result\": \"fail\", \"cpu\":{ \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" } }]";
		}
		if(cdsInInfo == "error") {
			cdsInInfo = "{ \"result\": \"fail\", \"cpu\":{ \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" } }";
		}
		
		try {
			JSONParser jsonParser = new JSONParser();
			JSONArray array = (JSONArray) jsonParser.parse(inInfo);
			
			JSONObject jsonObj = (JSONObject) array.get(0); 
			JSONObject jsonObj2 = (JSONObject) array.get(1); 
			
			//_int > 내부 정책, _svc > 고객사 정책
			inResult = (String) jsonObj2.get("result");
			inTcp = (String) jsonObj.get("origin_tcp_svc");
			inUdp = (String) jsonObj.get("origin_udp_svc");
			outTcp = (String) jsonObj.get("opposite_tcp_svc");
			outUdp = (String) jsonObj.get("opposite_udp_svc");
			
			JSONObject cpuObject = (JSONObject) jsonObj2.get("cpu");
			JSONObject memObject = (JSONObject) jsonObj2.get("memory");
			JSONObject diskObject = (JSONObject) jsonObj2.get("storage");
			
			double diskTotal = Double.parseDouble(diskObject.get("total").toString());
			double diskUsage = Double.parseDouble(diskObject.get("usage").toString());
			
			inCpu = cpuObject.get("usage").toString()+"/"+cpuObject.get("temperature").toString();
			inDisk = diskTotal/1024+"/"+String.format("%.1f", diskUsage/1024);
			inMemory = memObject.get("total")+"/"+memObject.get("usage");
			
			//cds
			JSONObject cdsJsonObject = (JSONObject) jsonParser.parse(cdsInInfo);
			JSONObject cdsCpuObject = (JSONObject) jsonParser.parse(cdsJsonObject.get("cpu").toString());
			JSONObject cdsMemObject = (JSONObject) jsonParser.parse(cdsJsonObject.get("memory").toString());
			JSONObject cdsDiskObject = (JSONObject) jsonParser.parse(cdsJsonObject.get("storage").toString());
			
			double cdsDiskTotal = Double.parseDouble(cdsDiskObject.get("total").toString());
			double cdsDiskUsage = Double.parseDouble(cdsDiskObject.get("usage").toString());
			
			cdsInResult = (String) cdsJsonObject.get("result");
			cdsInCpu = cdsCpuObject.get("usage").toString()+"/"+cdsCpuObject.get("temperature").toString();
			cdsInDisk = cdsDiskTotal/1024+"/"+String.format("%.1f", cdsDiskUsage/1024);
			cdsInMemory = cdsMemObject.get("total")+"/"+cdsMemObject.get("usage");
			
		} catch (ParseException e) {
			e.printStackTrace();
		} finally {
			//logger.info("inInfo >> " +inInfo);
		}
	}
	
	//외부 세션 접속 현황
	public static void getOutSessionData(String ip, String naPairmode) throws UnknownHostException {
		String outInfo = "", naOutInfo = "";
		
		outInfo = SocketUtil.syncRequest(1023, "si hwstat\n", ip);
		
		if (naPairmode.equals("1")) {
			naOutInfo = SocketUtil.nasyncRequest(1033, ConstUtil.RPC_HW_STATUS, ip, ConstUtil.CONNECT_FAIL_CNT0);
		}

		if(outInfo == "error") {
			outInfo = "{ \"result\": \"fail\", \"cpu\":{ \"usage\":\"0\", \"temperature\":\"0.0\" }, \"memory\":{ \"total\":\"0\", \"usage\":\"0\" }, \"storage\":{ \"total\":\"0\", \"usage\":\"0\" } }";
		}
		
		try {
			JSONParser jsonParser = new JSONParser();
			JSONObject outJsonObject = (JSONObject) jsonParser.parse(outInfo);
			JSONObject cpuObject = (JSONObject) jsonParser.parse(outJsonObject.get("cpu").toString());
			JSONObject memObject = (JSONObject) jsonParser.parse(outJsonObject.get("memory").toString());
			JSONObject diskObject = (JSONObject) jsonParser.parse(outJsonObject.get("storage").toString());
			
			double diskTotal = Double.parseDouble(diskObject.get("total").toString());
			double diskUsage = Double.parseDouble(diskObject.get("usage").toString());
			
			outResult = outJsonObject.get("result").toString();
			outCpu = cpuObject.get("usage").toString()+"/"+cpuObject.get("temperature").toString();
			outDisk = diskTotal/1024+"/"+String.format("%.1f", diskUsage/1024);
			outMemory = memObject.get("total")+"/"+memObject.get("usage");
			
			//na
			if (naPairmode.equals("1")) {
				JSONObject naJsonObject = (JSONObject) jsonParser.parse(naOutInfo);
				JSONObject naCpuObject = (JSONObject) jsonParser.parse(naJsonObject.get("cpu").toString());
				JSONObject naMemObject = (JSONObject) jsonParser.parse(naJsonObject.get("memory").toString());
				JSONObject naDiskObject = (JSONObject) jsonParser.parse(naJsonObject.get("storage").toString());
				
				double naDiskTotal = Double.parseDouble(naDiskObject.get("total").toString());
				double naDiskUsage = Double.parseDouble(naDiskObject.get("usage").toString());
				
				naOutResult = naJsonObject.get("result").toString();
				naOutCpu = naCpuObject.get("usage").toString()+"/"+naCpuObject.get("temperature").toString();
				naOutDisk = naDiskTotal/1024+"/"+String.format("%.1f", naDiskUsage/1024);
				naOutMemory = naMemObject.get("total")+"/"+naMemObject.get("usage");
			}
			
		} catch (ParseException e) {
			e.printStackTrace();
		} finally {
			//logger.info("inInfo >> " +inInfo);
		}
	}
	
	//서비스 재기동 버튼 클릭
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/serverRestart"}, method= {RequestMethod.POST})
	public ModelAndView serverRestartProgress (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> data, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		int server = (Integer)data.get("server"); // 1: cds_in / 2:na_in / 4: cds_out / 5: na_out\
		String msg = (String) data.get("msg");
		String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
		String ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
		String info = "";
		String result = "fail";
		String serverName = "";
		
		switch(server) {
			case 1:
				serverName = "범용보안통제서버 H";
				info = SocketUtil.syncRequest(1022, "restart\n", ip);
				break;
			case 2:
				serverName = "체계연동통제서버 H";
				info = SocketUtil.nasyncRequest(1022, ConstUtil.RPC_RESTART, na_ip, ConstUtil.CONNECT_FAIL_CNT4);
				break;
			case 3:
				serverName = "범용보안통제서버 H / 체계연동통제서버 H";
				info = SocketUtil.syncRequest(1022, "restart\n", ip);
				result = info;
				info = SocketUtil.nasyncRequest(1022, ConstUtil.RPC_RESTART, na_ip, ConstUtil.CONNECT_FAIL_CNT4);
				info = (result.contains("\"ok\"")&&info.contains("\"ok\"")) ? info : "fail";
				break;
			case 4:
				serverName = "범용보안통제서버 N";
				info = SocketUtil.syncRequest(1023, "restart\n", ip);
				break;
			case 5:
				serverName = "체계연동통제서버 N";
				info = SocketUtil.nasyncRequest(1033, ConstUtil.RPC_RESTART, ip, ConstUtil.CONNECT_FAIL_CNT4);
				break;
			case 6:
				serverName = "범용보안통제서버 N / 체계연동통제서버 N";
				info = SocketUtil.syncRequest(1023, "restart\n", ip);
				result = info;
				info = SocketUtil.nasyncRequest(1033, ConstUtil.RPC_RESTART, ip, ConstUtil.CONNECT_FAIL_CNT4);
				info = (result.equals(info)) ? info : "fail";
				break;
		}
		
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Demand", msg+serverName));
		
		if(info == "error") {
			info = "{ \"result\": \"error\" }";
        } 
		
		JSONParser jsonParser = new JSONParser();
		logger.info("info : " + info);
        JSONObject jsonObject = (JSONObject) jsonParser.parse(info);
        result = jsonObject.get("result").toString();
        
		JSONObject jsonObj = new JSONObject();
		jsonObj.put("result", result);
		
		PrintWriter out = res.getWriter(); 
		out.print(jsonObj.toJSONString());
		out.flush();
		out.close();
		
		return new ModelAndView("main/dashboard");
	}
	
	public static void dataParsing(String cdsHInfo, HashMap<String, Object> naHInfo, String cdsNInfo, String naNInfo) throws UnknownHostException {
		try {
			JSONParser jsonParser = new JSONParser();
			
			//cds H
			if(!cdsHInfo.equals("null")) {
				try {
				JSONObject cdsJsonObject = (JSONObject) jsonParser.parse(cdsHInfo);
				JSONObject cdsCpuObject = (JSONObject) jsonParser.parse(cdsJsonObject.get("cpu").toString());
				JSONObject cdsMemObject = (JSONObject) jsonParser.parse(cdsJsonObject.get("memory").toString());
				JSONObject cdsDiskObject = (JSONObject) jsonParser.parse(cdsJsonObject.get("storage").toString());
				
				double cdsDiskTotal = Double.parseDouble(cdsDiskObject.get("total").toString());
				double cdsDiskUsage = Double.parseDouble(cdsDiskObject.get("usage").toString());
				
				cdsInResult = "ok";
				cdsInCpu = cdsCpuObject.get("usage").toString()+"/"+cdsCpuObject.get("temperature").toString();
				cdsInDisk = cdsDiskTotal/1024+"/"+String.format("%.1f", cdsDiskUsage/1024);
				cdsInMemory = cdsMemObject.get("total")+"/"+cdsMemObject.get("usage");
				}catch(Exception e) {
					inResult = "fail";
					logger.debug("cdsHInfo Err : " + e.getMessage());
				}
			}
			
			//na H
			if(naHInfo!= null && !naHInfo.equals("null")) {
				try {
				
				JSONObject naSysObj = (JSONObject) naHInfo.get("sysinfo");
				JSONObject naConObj = (JSONObject) naHInfo.get("connection");
				
				//_int > 내부 정책, _svc > 고객사 정책
				inTcp = (String) naConObj.get("origin_tcp_svc");
				inUdp = (String) naConObj.get("origin_udp_svc");
				outTcp = (String) naConObj.get("opposite_tcp_svc");
				outUdp = (String) naConObj.get("opposite_udp_svc");
				
				JSONObject naCpuObject = (JSONObject)jsonParser.parse(naSysObj.get("cpu").toString());
				JSONObject naMemObject = (JSONObject) jsonParser.parse(naSysObj.get("memory").toString());
				JSONObject naDiskObject = (JSONObject) jsonParser.parse(naSysObj.get("storage").toString());
					
				double naDiskTotal = Double.parseDouble(naDiskObject.get("total").toString());
				double naDiskUsage = Double.parseDouble(naDiskObject.get("usage").toString());
		
				inResult = "ok";
				inCpu = naCpuObject.get("usage").toString()+"/"+naCpuObject.get("temperature").toString();
				inDisk = naDiskTotal/1024+"/"+String.format("%.1f", naDiskUsage/1024);
				inMemory = naMemObject.get("total")+"/"+naMemObject.get("usage");
				//}
				
				}catch(Exception e) {
					inResult = "fail";
					logger.error("naHInfo Err : " + e.getMessage());
				}
			}
			
			//cds N
			cdsNInfo = cdsNInfo.trim().replaceAll("(\r\n|\n)", "");
			if(!cdsNInfo.equals("null")) {
				try {
					JSONObject cdsNJsonObject = (JSONObject) jsonParser.parse(cdsNInfo);
					JSONObject cdsNCpuObject = (JSONObject) jsonParser.parse(cdsNJsonObject.get("cpu").toString());
					JSONObject cdsNMemObject = (JSONObject) jsonParser.parse(cdsNJsonObject.get("memory").toString());
					JSONObject cdsNDiskObject = (JSONObject) jsonParser.parse(cdsNJsonObject.get("storage").toString());
					
					double cdsNDiskTotal = Double.parseDouble(cdsNDiskObject.get("total").toString());
					double cdsNDiskUsage = Double.parseDouble(cdsNDiskObject.get("usage").toString());
					
					outResult = "ok";
					outCpu = cdsNCpuObject.get("usage").toString()+"/"+cdsNCpuObject.get("temperature").toString();
					outDisk = cdsNDiskTotal/1024+"/"+String.format("%.1f", cdsNDiskUsage/1024);
					outMemory = cdsNMemObject.get("total")+"/"+cdsNMemObject.get("usage");
				}catch (Exception e) {
					outResult = "fail";
					logger.debug("cdsNInfo Err : " +e.getMessage());
				}
			}
			
			//na N
			if(!naNInfo.equals("null")) { //pairmoad single mode 일 시 null
				JSONObject naNJsonObject = (JSONObject) jsonParser.parse(naNInfo);
				JSONObject naNCpuObject = (JSONObject) jsonParser.parse(naNJsonObject.get("cpu").toString());
				JSONObject naNMemObject = (JSONObject) jsonParser.parse(naNJsonObject.get("memory").toString());
				JSONObject naNDiskObject = (JSONObject) jsonParser.parse(naNJsonObject.get("storage").toString());
				
				double naNDiskTotal = Double.parseDouble(naNDiskObject.get("total").toString());
				double naNDiskUsage = Double.parseDouble(naNDiskObject.get("usage").toString());
				
				naOutResult = "ok";
				naOutCpu = naNCpuObject.get("usage").toString()+"/"+naNCpuObject.get("temperature").toString();
				naOutDisk = naNDiskTotal/1024+"/"+String.format("%.1f", naNDiskUsage/1024);
				naOutMemory = naNMemObject.get("total")+"/"+naNMemObject.get("usage");
			}
		} catch (ParseException e) {
			e.printStackTrace();
		} finally {
			//logger.info("inInfo >> " +inInfo);
		}
	}
}
