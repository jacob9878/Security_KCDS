package com.secrab.na.controller.dashboard;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
//import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.AdmPolicyMapper;
import com.secrab.na.mapper.LogMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.sun.management.OperatingSystemMXBean;

import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class ServerStateController {
	private static Logger logger = LoggerFactory.getLogger(ServerStateController.class);
	private static String os = System.getProperty("os.name").toLowerCase();
	private final ElasticService elasticService;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.AdmPolicyMapper")
	AdmPolicyMapper admPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.LogMapper")
	LogMapper logMapper;
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/getServerState"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> serverState (HttpServletRequest req, HttpServletResponse res) throws Exception {
		Map<String, Object> map = new HashMap<>();

		logger.info("ServerState Start");
		
		int code = elasticService.searchIntegrityDashboard("secrab-integrity");
		
		if(code < 0) { //no such index
			map.put("integrity", 3);	
		} else {
			map.put("integrity", code);
		}
		
		int logPercent = admPolicyMapper.selectLogDiskPercent("log_disk_percent");
		int logMaxPercent = admPolicyMapper.selectLogDiskPercent("log_disk_max_percent");
		
		map.put("status", getStatus());
		map.put("cpu", getCpu());
		map.put("memory", getMemory());
		map.put("disk", getDisk());
		map.put("elastic", getElasticDisk());
		map.put("logPercent", logPercent);
		map.put("logMaxPercent", logMaxPercent);
		
		logger.info("ServerState end");
		
		return map;
	}
	
	@RequestMapping(value={"/getProcessStatus"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> processStatus (HttpServletRequest req, HttpServletResponse res, HttpSession httpSession) throws Exception {
		Map<String, Object> map = new HashMap<>();
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);

		logger.info("processStatus Start");
		
		int result = getStatus();
		
		map.put("status", result);
		
		int code = (result > 0) ? 1 : 2;
		
		String logResult = (result > 0) ? "정상" : "오류";
		
		//logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", "프로세스 수동검사 요청 / 결과 : "+map.get("status")));
		elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_PROCESS).level(ConstUtil.INFO).node(1).location(1).type(ConstUtil.START).code(code)
				.message("프로세스 수동검사 요청").module("CHECK_WEB").build());
		
		logger.info("processStatus end");
		
		return map;
	}
	
	public static int getStatus() {
		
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
	
	public static String getCpu() {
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
	
	public static StringBuilder getElasticDisk() {
		return ElasticUtil.getElasticDisk();
	}
	
}
