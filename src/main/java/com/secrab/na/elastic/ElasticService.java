package com.secrab.na.elastic;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import jakarta.annotation.Resource;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.vo.IntegrityLogListVO;
import com.secrab.na.vo.IntegrityLogVO;
import com.secrab.na.vo.SecurityLogListVO;
import com.secrab.na.vo.SecurityLogVO;
import com.secrab.na.vo.SelfTestLogListVO;
import com.secrab.na.vo.SelfTestLogVO;
import com.secrab.na.vo.SnapshotVO;
import com.secrab.na.vo.SystemLogListVO;
import com.secrab.na.vo.SystemLogVO;

import co.elastic.clients.elasticsearch.core.search.Hit;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ElasticService {
	private static Logger logger = LoggerFactory.getLogger(ElasticService.class);
	private final ElasticsearchRepository repository;

	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	public Map<String, Object> systemLogSearch(String index, int pageStart, int listCount, SystemLogListVO vo, int server) throws IOException, ParseException {
		Map<String, Object> map = new HashMap<>();
		List<SystemLogVO> logList = new ArrayList<>();
		List<SystemLogVO> productList = new ArrayList<>(); 
		
		int total = repository.systemLogTotal(index, pageStart, listCount, vo, server);
		if (total < listCount) {
			pageStart = 0;
		} 
		
		if (total > -1) {
			List<Hit<Object>> hits = repository.systemLogSearch(index, pageStart, listCount, vo, server);
			
	        for (Hit<Object> hit: hits) {
	        	Object product = hit.source();
	            
	            ObjectMapper objectMapper = new ObjectMapper();
	            Map<String, Object> result = objectMapper.convertValue(product, Map.class);
	            
	            String timestampOriData = result.get("timestamp").toString();
	            String timestampNewData2;
	            
	            switch (timestampOriData.length()) {
					case 30:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-7)+"Z";
						break;
					case 29:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-6)+"Z";
						break;
					case 28:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-5)+"Z";
						break;
					case 27:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-4)+"Z";
						break;
					case 26:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-3)+"Z";
						break;
					case 25:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-2)+"Z";
						break;
					case 24:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-1)+"Z";
						break;
					default:
						timestampNewData2 = timestampOriData;
						break;
				
				}
				
				SimpleDateFormat original_format2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
				
				original_format2.setTimeZone(TimeZone.getTimeZone("UTC"));
				SimpleDateFormat new_format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
				String timestampNewData = null;
		        
		        try {
		            // 날짜 형식을 원하는 타입으로 변경한다. 
		        	Date original_date = original_format2.parse(timestampNewData2);
	                timestampNewData = new_format.format(original_date);
		        } catch (Exception e) {
		              e.printStackTrace();
		        }
	            
	            productList.add(SystemLogVO.builder()
	            		.server(server)
						.level(result.containsKey("level") ? Integer.valueOf(result.get("level").toString()) : -1)
						.node(result.containsKey("node") ? Integer.valueOf(result.get("node").toString()) : -1)
						.location(result.containsKey("location") ? Integer.valueOf(result.get("location").toString()) : -1)
						.type(result.containsKey("type") ? Integer.valueOf(result.get("type").toString()) : -1)
						.code(result.containsKey("code") ? Integer.valueOf(result.get("code").toString()) : -1)
						.message(result.containsKey("message") ? String.valueOf(result.get("message")) : "")
						.module(result.containsKey("module") ? String.valueOf(result.get("module")) : "")
						.timestamp(timestampNewData).build());
	        }
	        
	        logList.addAll(productList);
		}
        
        map.put("total", total);
        map.put("logList", logList);
        
        return map;
    }
	
	public Map<String, Object> integrityLogSearch(String index, int pageStart, int listCount, IntegrityLogListVO vo, int server) throws IOException, ParseException {
		Map<String, Object> map = new HashMap<>();
		List<IntegrityLogVO> logList = new ArrayList<>();
		List<IntegrityLogVO> productList = new ArrayList<>();
		
		int total = repository.integrityLogTotal(index, pageStart, listCount, vo, server);
		if (total < listCount) {
			pageStart = 0;
		} 
		
		if (total > -1) {
			List<Hit<Object>> hits = repository.integrityLogSearch(index, pageStart, listCount, vo, server);
			
	        for (Hit<Object> hit: hits) {
	        	Object product = hit.source();
	            
	            ObjectMapper objectMapper = new ObjectMapper();
	            Map<String, Object> result = objectMapper.convertValue(product, Map.class);
	            
	            String timestampOriData = result.get("timestamp").toString();
	            String timestampNewData2;
	            
	            switch (timestampOriData.length()) {
					case 30:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-7)+"Z";
						break;
					case 29:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-6)+"Z";
						break;
					case 28:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-5)+"Z";
						break;
					case 27:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-4)+"Z";
						break;
					case 26:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-3)+"Z";
						break;
					case 25:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-2)+"Z";
						break;
					case 24:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-1)+"Z";
						break;
					default:
						timestampNewData2 = timestampOriData;
						break;
				
				}
				
				SimpleDateFormat original_format2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
				
				original_format2.setTimeZone(TimeZone.getTimeZone("UTC"));
				SimpleDateFormat new_format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
				String timestampNewData = null;
		        
		        try {
		            // 날짜 형식을 원하는 타입으로 변경한다. 
		        	Date original_date = original_format2.parse(timestampNewData2);
	                timestampNewData = new_format.format(original_date);
		        } catch (Exception e) {
		              e.printStackTrace();
		        }
	            
	            productList.add(IntegrityLogVO.builder()
	            		.server(server)
	            		.level(result.containsKey("level") ? Integer.valueOf(result.get("level").toString()) : -1)
						.node(result.containsKey("node") ? Integer.valueOf(result.get("node").toString()) : -1)
						.location(result.containsKey("location") ? Integer.valueOf(result.get("location").toString()) : -1)
						.type(result.containsKey("type") ? Integer.valueOf(result.get("type").toString()) : -1)
						.code(result.containsKey("code") ? Integer.valueOf(result.get("code").toString()) : -1)
						.filename(result.containsKey("filename") ? String.valueOf(result.get("filename")) : "")
						.message(result.containsKey("message") ? String.valueOf(result.get("message")) : "")
						.timestamp(timestampNewData).build());
	        }
	        
	        logList.addAll(productList);
		}
        
        map.put("total", total);
        map.put("logList", logList);
        
        return map;
    }
	
	public Map<String, Object> securityLogSearch(String index, int pageStart, int listCount, SecurityLogListVO vo, int server) throws IOException, ParseException {
		Map<String, Object> map = new HashMap<>();
		List<SecurityLogVO> logList = new ArrayList<>();
		List<SecurityLogVO> productList = new ArrayList<>();
		
		//int total = repository.securityLogTotal(index, pageStart, listCount, vo, server);
		int total = elasticUtils.securityLogTotal(index, pageStart, listCount, vo, server);
		if (total < pageStart) {
			pageStart = 0;
		} 
		
		if (total > -1) {
			//List<Hit<Object>> hits = repository.securityLogSearch(index, pageStart, listCount, vo, server);
			JSONArray hitsArr = elasticUtils.securityLogSearch(index, pageStart, listCount, vo, server);
			for (Object hitObj : hitsArr) {
				JSONObject obj = (JSONObject) hitObj;
				Object product = obj.get("_source");
//			}
//			
//			
//			for (Hit<Object> hit: hits) {
//	        	Object product = hit.source();
	            
	            ObjectMapper objectMapper = new ObjectMapper();
	            Map<String, Object> result = objectMapper.convertValue(product, Map.class);
	            
	            String timestampOriData = result.get("timestamp").toString();
	            String timestampNewData2;
	            
	            switch (timestampOriData.length()) {
					case 30:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-7)+"Z";
						break;
					case 29:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-6)+"Z";
						break;
					case 28:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-5)+"Z";
						break;
					case 27:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-4)+"Z";
						break;
					case 26:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-3)+"Z";
						break;
					case 25:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-2)+"Z";
						break;
					case 24:
						timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-1)+"Z";
						break;
					default:
						timestampNewData2 = timestampOriData;
						break;
				
				}
				
				SimpleDateFormat original_format2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
				
				original_format2.setTimeZone(TimeZone.getTimeZone("UTC"));
				SimpleDateFormat new_format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
				String timestampNewData = null;
		        
		        try {
		            // 날짜 형식을 원하는 타입으로 변경한다. 
		        	Date original_date = original_format2.parse(timestampNewData2);
	                timestampNewData = new_format.format(original_date);
		        } catch (Exception e) {
		              e.printStackTrace();
		        }
	            
	            productList.add(SecurityLogVO.builder()
	            		.server(server)
	            		.level(result.containsKey("level") ? Integer.valueOf(result.get("level").toString()) : -1)
						.node(result.containsKey("node") ? Integer.valueOf(result.get("node").toString()) : -1)
						.location(result.containsKey("location") ? Integer.valueOf(result.get("location").toString()) : -1)
						.type(result.containsKey("type") ? Integer.valueOf(result.get("type").toString()) : -1)
						.code(result.containsKey("code") ? Integer.valueOf(result.get("code").toString()) : -1)
						.message(result.containsKey("message") ? String.valueOf(result.get("message")) : "")
						.permission(result.containsKey("permission") ? Integer.valueOf(result.get("permission").toString()) : -1)
						.src_protocol(result.containsKey("src_protocol") ? Integer.valueOf(result.get("src_protocol").toString()) : -1)
						.src_ip(result.containsKey("src_ip") ? String.valueOf(result.get("src_ip")) : "")
						.proxy_port(result.containsKey("proxy_port") ? Integer.valueOf(result.get("proxy_port").toString()) : -1)
						.dst_protocol(result.containsKey("dst_protocol") ? Integer.valueOf(result.get("dst_protocol").toString()) : -1)
						.dst_ip(result.containsKey("dst_ip") ? String.valueOf(result.get("dst_ip")) : "")
						.dst_port(result.containsKey("dst_port") ? Integer.valueOf(result.get("dst_port").toString()) : -1)
						.tx_bytes(result.containsKey("tx_bytes") ? Integer.valueOf(result.get("tx_bytes").toString()) : -1)
						.rx_bytes(result.containsKey("rx_bytes") ? Integer.valueOf(result.get("rx_bytes").toString()) : -1)
						.timestamp(timestampNewData).build());
	        }
	        
	        logList.addAll(productList);
		}
        
        map.put("total", total);
        map.put("logList", logList);
        
        return map;
    }
	
	public Map<String, Object> selfTestLogSearch(String index, int pageStart, int listCount, SelfTestLogListVO vo, int server) throws IOException, ParseException {
		Map<String, Object> map = new HashMap<>();
		List<SelfTestLogVO> logList = new ArrayList<>();
		List<SelfTestLogVO> productList = new ArrayList<>(); 
		
		int total = repository.selfTestLogTotal(index, pageStart, listCount, vo, server);
		if (total < listCount) {
			pageStart = 0;
		} 
		
		if (total > -1) {
			List<Hit<Object>> hits = repository.selfTestLogSearch(index, pageStart, listCount, vo, server);
			
	        for (Hit<Object> hit: hits) {
	        	Object product = hit.source();
	            
	            ObjectMapper objectMapper = new ObjectMapper();
	            Map<String, Object> result = objectMapper.convertValue(product, Map.class);
	            
	            String timestampOriData = result.get("timestamp").toString();
	            String timestampNewData2;
	            
	            switch (timestampOriData.length()) {
				case 30:
					timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-7)+"Z";
					break;
				case 29:
					timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-6)+"Z";
					break;
				case 28:
					timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-5)+"Z";
					break;
				case 27:
					timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-4)+"Z";
					break;
				case 26:
					timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-3)+"Z";
					break;
				case 25:
					timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-2)+"Z";
					break;
				case 24:
					timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-1)+"Z";
					break;
				default:
					timestampNewData2 = timestampOriData;
					break;
				
				}

	            SimpleDateFormat original_format2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
				
				original_format2.setTimeZone(TimeZone.getTimeZone("UTC"));
				SimpleDateFormat new_format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
				String timestampNewData = null;
		        
		        try {
		            // 날짜 형식을 원하는 타입으로 변경한다. 
		        	Date original_date = original_format2.parse(timestampNewData2);
	                timestampNewData = new_format.format(original_date);
		        } catch (Exception e) {
		              e.printStackTrace();
		        }
	            
	            productList.add(SelfTestLogVO.builder()
	            		.server(server)
						.level(result.containsKey("level") ? Integer.valueOf(result.get("level").toString()) : -1)
						.node(result.containsKey("node") ? Integer.valueOf(result.get("node").toString()) : -1)
						.location(result.containsKey("location") ? Integer.valueOf(result.get("location").toString()) : -1)
						.type(result.containsKey("type") ? Integer.valueOf(result.get("type").toString()) : -1)
						.code(result.containsKey("code") ? Integer.valueOf(result.get("code").toString()) : -1)
						.message(result.containsKey("message") ? String.valueOf(result.get("message")) : "")
						.module(result.containsKey("module") ? String.valueOf(result.get("module")) : "")
						.timestamp(timestampNewData).build());
	        }
	        
	        logList.addAll(productList);
		}
        
        map.put("total", total);
        map.put("logList", logList);
        
        return map;
    }
	
	public int searchIntegrityDashboard(String index, int location, int server) throws IOException, ParseException {
		List<IntegrityLogVO> productList = new ArrayList<>();
		int code = -1;
		
		try {
			int elaChk = repository.integrityChk(index, server);
			
			if(elaChk > 0) {
				List<Hit<Object>> hits = repository.searchIntegrityDashboard(index, location, server);
				
		        for (Hit<Object> hit: hits) {
		        	Object product = hit.source();
		            
		            ObjectMapper objectMapper = new ObjectMapper();
		            
		            Map<String, Object> result = objectMapper.convertValue(product, Map.class);

		            productList.add(IntegrityLogVO.builder().code(Integer.valueOf(result.get("code").toString())).build());
		            
		            IntegrityLogVO tempVO = productList.get(0);
		            
		            code = tempVO.getCode();
		        }
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
		}
		
        return code;
    }
	
	public Map<String, Object> sessionCountSearch(int server, int location) throws IOException, ParseException {
		Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "date +'%Y-%m-%dT%H:%M:%S.%Z'"});
		BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
		String svrDate = input.readLine();
		//String svrDate = "2023-04-27T09:51:05.KST";
		
		int zIndex = svrDate.indexOf(".");
		String zStr = svrDate.substring(zIndex, svrDate.length());
		svrDate = svrDate.replaceAll(zStr, ""); 
		String zStrTemp = zStr.substring(1, zStr.length());
		
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
		Date date = transFormat.parse(svrDate);
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.add(Calendar.DATE, (1*-1)); //날짜 빼기
		String startDate = transFormat.format(cal.getTime());
		
		SecurityLogListVO vo = new SecurityLogListVO();
		Map<String, Object> map = new HashMap<>();
		
		vo.setFilterStartDate(startDate+".000"+zStrTemp);
		vo.setFilterEndDate(svrDate+".000"+zStrTemp);
		vo.setSelectSecurityLogLocation(location);
		
		vo.setSelectSecurityLogCode("0");
		int connTotal = repository.sessionCount("secrab-connection", vo, server);
        map.put("connTotal", connTotal);
        
        vo.setSelectSecurityLogType("2");
        vo.setSelectSecurityLogCode("1");
        int connIp = repository.sessionCount("secrab-connection", vo, server);
        map.put("connIp", connIp);
        
        vo.setSelectSecurityLogType("2");
        vo.setSelectSecurityLogCode("2");
        int connMac = repository.sessionCount("secrab-connection", vo, server);
        map.put("connMac", connMac);

        vo.setSelectSecurityLogType("6");
        vo.setSelectSecurityLogCode("3");
        int connProtocol = repository.sessionCount("secrab-connection", vo, server);
        map.put("connProtocol", connProtocol);
        
        vo.setSelectSecurityLogType("6");
        vo.setSelectSecurityLogCode("4");
        int connVirus = repository.sessionCount("secrab-connection", vo, server);
        map.put("connVirus", connVirus);
        
        vo.setSelectSecurityLogType("6");
        vo.setSelectSecurityLogCode("768");
        int connSocket = repository.sessionCount("secrab-connection", vo, server);
        map.put("connSocket", connSocket);

        vo.setSelectSecurityLogType("6");
        vo.setSelectSecurityLogCode("999"); //기타
        int connEtc = repository.sessionCount("secrab-connection", vo, server);
        
        //vo.setSelectSecurityLogCode("998"); //기타
        //int connTemp = repository.sessionCount("secrab-connection", vo, server);
        
        map.put("connEtc", connEtc-(connProtocol+connVirus+connSocket));
        
        return map;
    }
	
	public SnapshotVO snapshot(String server) throws IOException {
		SnapshotVO snapVO = repository.snapshot(server);
		return snapVO;
    }
	
	public void snapshotDel(String snapName, String server) throws IOException {
		repository.snapshotDel(snapName, server);
	}
}
