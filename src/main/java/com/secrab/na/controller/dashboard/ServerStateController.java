package com.secrab.na.controller.dashboard;

import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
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
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MultiThreadUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class ServerStateController {
	private static Logger logger = LoggerFactory.getLogger(ServerStateController.class);
	private final ElasticService elasticService;
	
	private static String naHResult = "fail";
	private static String naHCpu = "0/0.0";
	private static String naHDisk = "0/0";
	private static String naHMemory = "0/0";
	private static String naNResult = "fail";
	private static String naNCpu = "0/0.0";
	private static String naNDisk = "0/0";
	private static String naNMemory = "0/0";

	private static String naHTime = "unknown";
	private static String naNTime = "unknown";
	
	private static String cdsHResult = "fail";
	private static String cdsHCpu = "0/0.0";
	private static String cdsHDisk = "0/0";
	private static String cdsHMemory = "0/0";
	private static String cdsNResult = "fail";
	private static String cdsNCpu = "0/0.0";
	private static String cdsNDisk = "0/0";
	private static String cdsNMemory = "0/0";
	private static String cdsHTime = "unknown";
	private static String cdsNTime = "unknown";
	
	private static String inTcp = "0";
	private static String inUdp = "0";
	private static String outTcp = "0";
	private static String outUdp = "0";
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.AdmPolicyMapper")
	AdmPolicyMapper admPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@RequestMapping(value={"/getSessionCount"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> getSessionCount (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> data) throws Exception {
		Map<String, Object> map = new HashMap<>();
		//임계 값, 포화 값
		int logPercent = admPolicyMapper.selectLogDiskPercent("log_disk_percent");
		int logMaxPercent = admPolicyMapper.selectLogDiskPercent("log_disk_max_percent");
		
		dataParsing(MultiThreadUtil.atomicCdsHData.get(), MultiThreadUtil.atomicNaHData.get(), MultiThreadUtil.atomicCdsNData.get(), MultiThreadUtil.atomicNaNData.get());
		
		map.put("inTcp", inTcp);
		map.put("inUdp", inUdp);
		map.put("outTcp", outTcp);
		map.put("outUdp", outUdp);
		
		map.put("inCpu", naHCpu);
		map.put("inDisk", naHDisk);
		map.put("inMemory", naHMemory);
		
		map.put("cdsInCpu", cdsHCpu);
		map.put("cdsInDisk", cdsHDisk);
		map.put("cdsInMemory", cdsHMemory);
		
		map.put("outCpu", cdsNCpu);
		map.put("outDisk", cdsNDisk);
		map.put("outMemory", cdsNMemory);
		
		map.put("naOutCpu", naNCpu);
		map.put("naOutDisk", naNDisk);
		map.put("naOutMemory", naNMemory);
		
		map.put("elastic", getElasticDisk(ConstUtil.NA));
		map.put("cdsElastic", getElasticDisk(ConstUtil.CDS));
		
		map.put("logPercent", logPercent);
		map.put("logMaxPercent", logMaxPercent);

		map.put("naHTime", naHTime);
		map.put("naNTime", naNTime);
		map.put("cdsHTime", cdsHTime);
		map.put("cdsNTime", cdsNTime);
		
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
		
		map.put("inResult", naHResult);
		map.put("cdsInResult", cdsHResult);
		map.put("outResult", cdsNResult);
		map.put("naOutResult", naNResult);
		map.put("naHTime", naHTime);
		map.put("naNTime", naNTime);
		map.put("cdsHTime", cdsHTime);
		map.put("cdsNTime", cdsNTime);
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
			String ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
			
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
			String ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
			
			String na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",")[0];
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
				outResult = SocketUtil.nahandleRequest(ConstUtil.CONN_IN_N_PORT, ip);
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
	
	/**
	 * Get elasticsearch disk use percent
	 * @param ip
	 * @return
	 * @throws UnknownHostException
	 */
	public static StringBuilder getElasticDisk(int server) throws UnknownHostException {
		String used = "0";
		StringBuilder result = new StringBuilder();
		ElasticUtil elsUtil = new ElasticUtil();
		String data = elsUtil.getElasticDisk(server).toString();
		if(!(data == null || data.trim().isEmpty())) {
			try {
				String[] disks = data.split("/");
				used = disks[3];
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		result.append(used);		
		return result;
	}
	
	//서비스 재기동 버튼 클릭
	@RequestMapping(value={"/serverRestart"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> serverRestartProgress (HttpServletRequest req, HttpServletResponse res, 
																	@RequestBody Map<String, Object> data, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		int server = (Integer)data.get("server"); // 1: cds_in / 2:na_in / 4: cds_out / 5: na_out
		String msg = (String) data.get("msg");
		String naIp = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",")[0];
		String cdsIp = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
		String info = "";
		String result = "fail";
		String serverName = "";
		Map<String, Object> retMap = new HashMap<>();
		
		switch(server) {
			case 1:
				serverName = "범용보안통제서버 H";
				result = SocketUtil.syncRequest(1022, "restart\n", cdsIp);
				break;
			case 2:
				serverName = "체계연동통제서버 H";
				result = SocketUtil.nasyncRequest(1022, ConstUtil.RPC_RESTART, naIp, ConstUtil.CONNECT_FAIL_CNT4);
				break;
			case 3:
				serverName = "범용보안통제서버 H / 체계연동통제서버 H";
				info = SocketUtil.syncRequest(1022, "restart\n", cdsIp);
				result = info;
				info = SocketUtil.nasyncRequest(1022, ConstUtil.RPC_RESTART, naIp, ConstUtil.CONNECT_FAIL_CNT4);
				result = (result.contains("\"ok\"")&&info.contains("\"ok\"")) ? "ok" : "fail";
				break;
			case 4:
				serverName = "범용보안통제서버 N";
				result = SocketUtil.syncRequest(1023, "restart\n", cdsIp);
				break;
			case 5:
				serverName = "체계연동통제서버 N";
				result = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_N_PORT, ConstUtil.RPC_RESTART, cdsIp, ConstUtil.CONNECT_FAIL_CNT4);
				break;
			case 6:
				serverName = "범용보안통제서버 N / 체계연동통제서버 N";
				info = SocketUtil.syncRequest(1023, "restart\n", cdsIp);
				result = info;
				info = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_N_PORT, ConstUtil.RPC_RESTART, cdsIp, ConstUtil.CONNECT_FAIL_CNT4);
				result = (result.equals(info)) ? "ok" : "fail";
				break;
		}
		
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Demand", msg+serverName));
		retMap.put("result", (result.contains("\"ok\"") ?  "ok" : result));
		return retMap;
	}
	
	/**
	 * Multi Thread에 있는 정보 가져와서 파싱하기
	 * @param cdsHInfo
	 * @param naHInfo
	 * @param cdsNInfo
	 * @param naNInfo
	 * @throws UnknownHostException
	 */
	public static void dataParsing(HashMap<String, Object> cdsHInfo, HashMap<String, Object> naHInfo, HashMap<String, Object> cdsNInfo, HashMap<String, Object> naNInfo) throws UnknownHostException {
			
		JSONParser jsonParser = new JSONParser();
		//cds H
		if(cdsHInfo != null) {
			try {
				JSONObject cdsHwObject = (JSONObject) jsonParser.parse(cdsHInfo.get("hwstat").toString());
				JSONObject cdsCpuObject = (JSONObject) jsonParser.parse(cdsHwObject.get("cpu").toString());
				JSONObject cdsMemObject = (JSONObject) jsonParser.parse(cdsHwObject.get("memory").toString());
				JSONObject cdsDiskObject = (JSONObject) jsonParser.parse(cdsHwObject.get("storage").toString());
				double cdsDiskTotal = Double.parseDouble(cdsDiskObject.get("total").toString());
				double cdsDiskUsage = Double.parseDouble(cdsDiskObject.get("usage").toString());
				
				JSONObject cdsTimeObject = (JSONObject) jsonParser.parse(cdsHInfo.get("time").toString());
				String time = cdsTimeObject.get("localtime").toString();
				cdsHTime = time.substring(0, time.length() - 4);
				cdsHResult = "ok";
				cdsHCpu = cdsCpuObject.get("usage").toString()+"/"+cdsCpuObject.get("temperature").toString();
				cdsHDisk = cdsDiskTotal/1024+"/"+String.format("%.1f", cdsDiskUsage/1024);
				cdsHMemory = cdsMemObject.get("total")+"/"+cdsMemObject.get("usage");
			}catch(Exception e) {
				cdsHResult = "fail";
				logger.debug("cdsHInfo Err : " + e.getMessage());
			}
		}
		
		//na H
		if(naHInfo!= null) {
			try {
				if ( naHInfo.isEmpty()) {
					naHResult = "fail";
				}
				if ( naHInfo.get("sysinfo") != null ) {
					JSONObject naSysObj = (JSONObject) naHInfo.get("sysinfo");
					JSONObject naCpuObject = (JSONObject)jsonParser.parse(naSysObj.get("cpu").toString());
					JSONObject naMemObject = (JSONObject) jsonParser.parse(naSysObj.get("memory").toString());
					JSONObject naDiskObject = (JSONObject) jsonParser.parse(naSysObj.get("storage").toString());
					double naDiskTotal = Double.parseDouble(naDiskObject.get("total").toString());
					double naDiskUsage = Double.parseDouble(naDiskObject.get("usage").toString());
					naHCpu = naCpuObject.get("usage").toString()+"/"+naCpuObject.get("temperature").toString();
					naHDisk = naDiskTotal/1024+"/"+String.format("%.1f", naDiskUsage/1024);
					naHMemory = naMemObject.get("total")+"/"+naMemObject.get("usage");
					naHResult = "ok";
				}
				if ( naHInfo.get("connection") != null) {
					JSONObject naConObj = (JSONObject) naHInfo.get("connection");
					//_int > 내부 정책, _svc > 고객사 정책
					inTcp = (String) naConObj.get("origin_tcp_svc");
					inUdp = (String) naConObj.get("origin_udp_svc");
					outTcp = (String) naConObj.get("opposite_tcp_svc");
					outUdp = (String) naConObj.get("opposite_udp_svc");
					naHResult = "ok";
				}
				
				if ( naHInfo.get("time") != null) {
					JSONObject timeObj = (JSONObject) naHInfo.get("time");
					String time = timeObj.get("localtime").toString();
					naHTime = time.substring(0, time.length() - 4);
				}
			}catch(Exception e) {
				naHResult = "fail";
				logger.error("naHInfo Err : " + e.getMessage()+"/"+naHInfo);
			}
		}
		
		//cds N
		if( cdsNInfo!= null ) {
			try {
				JSONObject cdsHwObject = (JSONObject) jsonParser.parse(cdsNInfo.get("hwstat").toString());
				JSONObject cdsNCpuObject = (JSONObject) jsonParser.parse(cdsHwObject.get("cpu").toString());
				JSONObject cdsNMemObject = (JSONObject) jsonParser.parse(cdsHwObject.get("memory").toString());
				JSONObject cdsNDiskObject = (JSONObject) jsonParser.parse(cdsHwObject.get("storage").toString());

				JSONObject cdsTimeObject = (JSONObject) jsonParser.parse(cdsNInfo.get("time").toString());
				String time = cdsTimeObject.get("localtime").toString();
				cdsNTime = time.substring(0, time.length() - 4);
				
				double cdsNDiskTotal = Double.parseDouble(cdsNDiskObject.get("total").toString());
				double cdsNDiskUsage = Double.parseDouble(cdsNDiskObject.get("usage").toString());
				cdsNResult = "ok";
				cdsNCpu = cdsNCpuObject.get("usage").toString()+"/"+cdsNCpuObject.get("temperature").toString();
				cdsNDisk = cdsNDiskTotal/1024+"/"+String.format("%.1f", cdsNDiskUsage/1024);
				cdsNMemory = cdsNMemObject.get("total")+"/"+cdsNMemObject.get("usage");
			}catch (Exception e) {
				cdsNResult = "fail";
				logger.debug("cdsNResult Err : " +e.getMessage());
			}
		}
		else {
			logger.error("cdsNInfo is NULL!!!!");
		}
		
		//na N
		if(naNInfo!= null) { //pairmoad single mode 일 시 null
			try {
				if ( naNInfo.isEmpty()) {
					naHResult = "fail";
				}
				if ( naNInfo.get("sysinfo") != null ) {
					JSONObject naSysObj = (JSONObject) naHInfo.get("sysinfo");
					JSONObject naCpuObject = (JSONObject)jsonParser.parse(naSysObj.get("cpu").toString());
					JSONObject naMemObject = (JSONObject) jsonParser.parse(naSysObj.get("memory").toString());
					JSONObject naDiskObject = (JSONObject) jsonParser.parse(naSysObj.get("storage").toString());
					double naDiskTotal = Double.parseDouble(naDiskObject.get("total").toString());
					double naDiskUsage = Double.parseDouble(naDiskObject.get("usage").toString());
					naNCpu = naCpuObject.get("usage").toString()+"/"+naCpuObject.get("temperature").toString();
					naNDisk = naDiskTotal/1024+"/"+String.format("%.1f", naDiskUsage/1024);
					naNMemory = naMemObject.get("total")+"/"+naMemObject.get("usage");
					naNResult = "ok";
				}
				if ( naNInfo.get("time") != null) {
					JSONObject timeObj = (JSONObject) naNInfo.get("time");
					String time = timeObj.get("localtime").toString();
					naNTime = time.substring(0, time.length() - 4);
				}
			}catch(Exception e) {
				naNResult = "fail";
				logger.error("naNResult Err : " + e.getMessage()+"/"+naHInfo);
			}
		}
		else{
			logger.debug("naNInfo is NULL!!!!");
		}
		logger.debug("test >> naHResult : "+naHResult+"/ naNResult : "+naNResult+"/ cdsHResult : "+cdsHResult+"/ cdsNResult : "+cdsNResult);
	}
	
	/**
	 * CDS 서비스 데이터 관리 데이터 전달
	 * @param loc
	 * @return
	 */
	public static Map<String, Object> getCdsHwData(int loc) {
		Map<String, Object> map = new HashMap<>();
		JSONParser jsonParser = new JSONParser();
		HashMap<String, Object> data = (loc == ConstUtil.LOC_H ?  MultiThreadUtil.atomicCdsHData.get():MultiThreadUtil.atomicCdsNData.get());
		if(data != null ) {
			try {
				logger.debug("data : " + data);
				JSONObject inJsonObject = (JSONObject) jsonParser.parse(data.get("hwstat").toString());
				JSONObject cpuObject = (JSONObject) jsonParser.parse(inJsonObject.get("cpu").toString());
				JSONObject memObject = (JSONObject) jsonParser.parse(inJsonObject.get("memory").toString());
				JSONObject diskObject = (JSONObject) jsonParser.parse(inJsonObject.get("storage").toString());
				JSONObject sudObject = (JSONObject) jsonParser.parse(inJsonObject.get("sud").toString());

				double diskTotal = Double.parseDouble(diskObject.get("total").toString());
				
				JSONObject cdsTimeObject = (JSONObject) jsonParser.parse(data.get("time").toString());
				String time = cdsTimeObject.get("localtime").toString();
				JSONObject inVerObject = (JSONObject) jsonParser.parse(data.get("ver").toString());
				JSONObject vaccineObject = (JSONObject) jsonParser.parse(inVerObject.get("vaccine").toString());
				JSONObject scmObject = (JSONObject) jsonParser.parse(inVerObject.get("scm").toString());
				JSONObject proxyObject = (JSONObject) jsonParser.parse(inVerObject.get("proxy").toString());
				
				map.put("model", cpuObject.get("model").toString());
				map.put("temperature", cpuObject.get("temperature").toString());
				map.put("memory", memObject.get("total"));
				map.put("disk", String.format("%.1f", diskTotal/1024));
				map.put("sud", sudObject.get("mounted").toString());
				map.put("time", time.substring(0, time.length() - 4));
				map.put("vaccine", vaccineObject.get("product").toString()+" "+vaccineObject.get("version").toString());
				map.put("vaccine_db", vaccineObject.get("database").toString());
				map.put("scm_ver", scmObject.get("version").toString());
				map.put("proxy_ver", proxyObject.get("version").toString());
			}catch(Exception e) {
				logger.debug("getCdsHwData["+loc+"] Err : " + e.getMessage());
			}
		}
		else {
			map.put("model", "unknown");
			map.put("temperature", "0.0");
			map.put("memory", "0");
			map.put("disk", "0");
			map.put("sud", "false");
			map.put("time", "unknown");
			map.put("vaccine", "unknown");
			map.put("vaccine_db", "unknown");
			map.put("scm_ver", "unknown");
			map.put("proxy_ver", "unknown");
		}
		return map;
	}
	
	/**
	 * NA 서비스 데이터 관리 데이터 전달
	 * @param loc
	 * @return
	 */
	public static Map<String, Object> getNaHwData(int loc) {
		Map<String, Object> map = new HashMap<>();
		JSONParser jsonParser = new JSONParser();
		HashMap<String, Object> data = (loc == ConstUtil.LOC_H ?  MultiThreadUtil.atomicNaHData.get():MultiThreadUtil.atomicNaNData.get());
		if( data!= null && data.get("sysinfo") != null ) {
			try {
				JSONObject naObj = (JSONObject) data.get("sysinfo");
				JSONObject cpuObject = (JSONObject) jsonParser.parse(naObj.get("cpu").toString());
				JSONObject memObject = (JSONObject) jsonParser.parse(naObj.get("memory").toString());
				JSONObject diskObject = (JSONObject) jsonParser.parse(naObj.get("storage").toString());
				JSONObject sudObject = (JSONObject) jsonParser.parse(naObj.get("sud").toString());
				
				naObj = (JSONObject) data.get("ver");
				JSONObject vaccineObj = (JSONObject) jsonParser.parse(naObj.get("vaccine").toString());
				JSONObject proxyObj = (JSONObject) jsonParser.parse(naObj.get("proxy").toString());
				
				double diskTotal = Double.parseDouble(diskObject.get("total").toString());
				map.put("model", cpuObject.get("model").toString());
				map.put("temperature", cpuObject.get("temperature").toString());
				map.put("memory", memObject.get("total"));
				map.put("disk", String.format("%.1f", diskTotal/1024));
				map.put("sud", sudObject.get("mounted").toString());
				map.put("vaccine", vaccineObj.get("product").toString()+vaccineObj.get("version").toString());
				map.put("vaccine_db", vaccineObj.get("database").toString());
				map.put("proxy_ver", proxyObj.get("version").toString());
			}catch(Exception e) {
				logger.debug("getNaHwData ["+loc+"] Err : " + e.getMessage());
			}
		}
		else {
			map.put("model", "unknown");
			map.put("temperature", "0.0");
			map.put("memory", "0");
			map.put("disk", "0");
			map.put("sud", "false");
			map.put("vaccine", "unknown");
			map.put("vaccine_db", "unknown");
			map.put("proxy_ver", "unknown");
		}
		return map;
	}
}
