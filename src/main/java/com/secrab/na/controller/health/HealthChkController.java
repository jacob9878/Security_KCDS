package com.secrab.na.controller.health;

import java.util.Map;

import org.apache.commons.collections4.map.HashedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import com.secrab.na.controller.dashboard.ServerStateController;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.SocketUtil;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class HealthChkController {
	private static Logger logger = LoggerFactory.getLogger(ServerStateController.class);
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Value("${healthcheck.sip}")
	private String hckSIP;	
	
	@Value("${healthcheck.dip}")
	private String hckDIP;	
	
	@Value("${healthcheck.dport}")
	private int hckDPORT;	
	
	@GetMapping("/health_check")
	public Map<String, Object> healthCheck (HttpServletRequest req) throws Exception {
		logger.info("healthCheck Start");
		
		String sourceIP = CommonUtil.getIp(req); 
		
		Map<String, Object> test = new HashedMap<>();
		
		// 단말 ip가 허용된 ip(hckSIP)인지 체크 -> 단말 IP가 application.properties 내 설정값과 동일한지 체크
		if(!(sourceIP == null || sourceIP.equals(""))) { 
			
			if(!(sourceIP.equals(hckSIP))) {		// 동일하지 않은 경우 
				logger.info("sourceIP : "+sourceIP+" and hckSIP : "+hckSIP);
				test.put("result", "FAIL : This ip is not allowed ip ["+sourceIP+"]."); 
			} else if(sourceIP.equals(hckSIP)) {	// 동일한 경우 : 접속해야 할 목적지 IP, 목적지 PORT 읽어서 접속 요청 

				// 서버 측의 목적지 ip, port 읽어서 접속 요청 -> 제대로 안 되면 fail, 제대로 되면 heartbeat 메시지 전송해준다.
				String serverResult = SocketUtil.syncRequest(hckDPORT, "heartbeat", hckDIP).replace("\n", "");
				
				JSONParser jsonParser = new JSONParser(); // serverResult 결과가 'result={"result": "ok"}' 처럼 떠서 jsonObject 형식으로 바꾸기 위함. 
				JSONObject jsonObject = (JSONObject)jsonParser.parse(serverResult);
				
				test.put("result", jsonObject.get("result")); 
			}
		}
		else {
			test.put("result", "fail");
		}
			
		return test;
	}
	
}