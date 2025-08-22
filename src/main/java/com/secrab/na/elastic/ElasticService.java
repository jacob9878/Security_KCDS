package com.secrab.na.elastic;

import java.io.IOException;
import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.vo.DpiLogListVO;
import com.secrab.na.vo.DpiLogVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.IntegrityLogListVO;
import com.secrab.na.vo.IntegrityLogVO;
import com.secrab.na.vo.RestfulLogListVO;
import com.secrab.na.vo.RestfulLogVO;
import com.secrab.na.vo.SecurityLogListVO;
import com.secrab.na.vo.SecurityLogVO;
import com.secrab.na.vo.SelfTestLogListVO;
import com.secrab.na.vo.SelfTestLogVO;
import com.secrab.na.vo.SnapshotVO;
import com.secrab.na.vo.SystemLogListVO;
import com.secrab.na.vo.SystemLogVO;

import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ElasticService {
   private static Logger logger = LoggerFactory.getLogger(ElasticService.class);
   private final ElasticsearchRepository repository;
   
   @SuppressWarnings("unchecked")
   public Map<String, Object> systemLogSearch(String index, int pageStart, int listCount, SystemLogListVO vo, int server) throws IOException, ParseException {
      Map<String, Object> map = new HashMap<>();
      List<SystemLogVO> logList = new ArrayList<>();
      List<SystemLogVO> productList = new ArrayList<>(); 
      int total = 0;
      
      try {
          // 시스템 로그 검색 시 totalCount(검색한 총 목록수)와 목록을 둘다 가져오기 위해 Object 타입을 사용함.
          Object hitsObject = repository.systemLogSearch(index, pageStart, listCount, vo, server);
    	  if(hitsObject instanceof SearchResponse) {
			SearchResponse<Object> searchLogList = (SearchResponse<Object>) hitsObject;
	         List<Hit<Object>>hits = searchLogList.hits().hits();
	         
	         // 시스템 로그 목록에대한 총 목록수를 구한다.
	         total = (int)searchLogList.hits().total().value();
	         if (total > -1) {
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
	          map.put("logList", logList);
	      }
		} catch (Exception e) {
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				total = -2;
			} else { //연결 실패
				total = -1;
				logger.info("exception Content : {}", e);
			}
		}
      	map.put("total", total);
      	return map;
   }
   
   @SuppressWarnings("unchecked")
   public Map<String, Object> integrityLogSearch(String index, int pageStart, int listCount, IntegrityLogListVO vo, int server) throws IOException, ParseException {
      Map<String, Object> map = new HashMap<>();
      List<IntegrityLogVO> logList = new ArrayList<>();
      List<IntegrityLogVO> productList = new ArrayList<>();
      int total = 0;
      
      try {
    	  // 무결성 검증 로그 검색 시 목록수와 목록을 전부 가져온다. 검색 응답을 return 시킨다면 둘다 가져올 수 있음.
    	  Object hitsObject = repository.integrityLogSearch(index, pageStart, listCount, vo, server);
     
    	  if(hitsObject instanceof SearchResponse) {
    		  SearchResponse<Object> integrityLogList = (SearchResponse<Object>) hitsObject;
    	  
    		  // 목록 총수
    		  total = (int)integrityLogList.hits().total().value();
    		  
    		  logger.info("total :{}, vo.getCount() : {}", total, vo.getCount());
    		  
    		  List<Hit<Object>>hits = integrityLogList.hits().hits();
    		  
    		  if (total > -1) {         
         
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
    		  map.put("logList", logList);
    	  }
      }catch(Exception e) {
    	  if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				total = -2;
			} else { //연결 실패
				total = -1;
			}
      }
        map.put("total", total);
        
        return map;
    }
   
   public Map<String, Object> securityLogSearch(String index, int pageStart, int listCount, SecurityLogListVO vo, int server) throws IOException, ParseException {
	      Map<String, Object> map = new HashMap<>();
	      List<SecurityLogVO> logList = new ArrayList<>();
	      List<SecurityLogVO> productList = new ArrayList<>();
	      int total = 0;
	      
	      try {
	    	  // 무결성 검증 로그 검색 시 목록수와 목록을 전부 가져온다. 검색 응답을 return 시킨다면 둘다 가져올 수 있음.
	    	  Object hitsObject = repository.securityLogSearch(index, pageStart, listCount, vo, server);
	    	  if(hitsObject instanceof SearchResponse) {
	    		  SearchResponse<Object> securityLogList = (SearchResponse<Object>) hitsObject;
	    	  
	    		  // 목록 총수
	    		  total = (int)securityLogList.hits().total().value();
	    		  
	    		  List<Hit<Object>>hits = securityLogList.hits().hits();
	    		  
	      
	    		  if (total > -1) {
  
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
	                  	   .tx_bytes(result.containsKey("tx_bytes") ? Long.valueOf(result.get("tx_bytes").toString()) : -1)
	                  	   .rx_bytes(result.containsKey("rx_bytes") ? Long.valueOf(result.get("rx_bytes").toString()) : -1)
	                  	   .session_id(result.containsKey("session_id") ? Integer.valueOf(result.get("session_id").toString()) : -1)
	                  	   .timestamp(timestampNewData).build());
	    			  	}
	           
	    			  	logList.addAll(productList);
	    		  	}
	    		  	map.put("logList", logList);
	    	  	}
	      	}catch(Exception e) {
	      		if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
	    			total = -2;
	      		}else { //연결 실패
	      			e.getStackTrace();
	      			logger.info("security log search error : {}", e.getMessage());
	    			total = -1;
	      		}
	      	}
	      	map.put("total", total);
	        
	        return map;
	    }
   
   
   public Map<String, Object> selfTestLogSearch(String index, int pageStart, int listCount, SelfTestLogListVO vo, int server) throws IOException, ParseException {
      Map<String, Object> map = new HashMap<>();
      List<SelfTestLogVO> logList = new ArrayList<>();
      List<SelfTestLogVO> productList = new ArrayList<>(); 
      int total = 0;
      
      try {
    	  // 무결성 검증 로그 검색 시 목록수와 목록을 전부 가져온다. 검색 응답을 return 시킨다면 둘다 가져올 수 있음.
    	  Object hitsObject = repository.selfTestLogSearch(index, pageStart, listCount, vo, server);
     
    	  if(hitsObject instanceof SearchResponse) {
    		  SearchResponse<Object> selfLogList = (SearchResponse<Object>) hitsObject;
    		  List<Hit<Object>>hits = selfLogList.hits().hits();
    	  
    		  // 목록 총수
    		  total = (int)selfLogList.hits().total().value();
    		  
    		  if (total < listCount) {
     	         pageStart = 0;
     	      }
         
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
    	  map.put("logList", logList);
      	}catch(Exception e) {
      		if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				total = -2;
			}else { //연결 실패
				total = -1;
			}
      	}
        map.put("total", total);
        
        return map;
    }
   
   /**
    * resful api logs
    * @param index
    * @param pageStart
    * @param listCount
    * @param vo
    * @return
    * @throws IOException
    * @throws ParseException
    */
   public Map<String, Object> restfulLogSearch(String index, int pageStart, int listCount, RestfulLogListVO vo) throws IOException, ParseException {
      Map<String, Object> map = new HashMap<>();
      List<RestfulLogVO> logList = new ArrayList<>();
      List<RestfulLogVO> productList = new ArrayList<>(); 
      int total = 0;
      
      try {
    	  // 무결성 검증 로그 검색 시 목록수와 목록을 전부 가져온다. 검색 응답을 return 시킨다면 둘다 가져올 수 있음.
    	  Object hitsObject = repository.restfulLogSearch(index, pageStart, listCount, vo, ConstUtil.NA);
     
    	  if(hitsObject instanceof SearchResponse) {
    		  SearchResponse<Object> selfLogList = (SearchResponse<Object>) hitsObject;
    		  List<Hit<Object>>hits = selfLogList.hits().hits();
    	  
    		  // 목록 총수
    		  total = (int)selfLogList.hits().total().value();
    		  
    		  if (total < listCount) {
     	         pageStart = 0;
     	      }
         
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
    			  productList.add(RestfulLogVO.builder()
    					  .server(ConstUtil.NA)
    					  .level(result.containsKey("level") ? Integer.valueOf(result.get("level").toString()) : -1)
    					  .node(result.containsKey("node") ? Integer.valueOf(result.get("node").toString()) : -1)
    					  .location(result.containsKey("location") ? Integer.valueOf(result.get("location").toString()) : -1)
    					  .type(result.containsKey("type") ? Integer.valueOf(result.get("type").toString()) : -1)
    					  .code(result.containsKey("code") ? Integer.valueOf(result.get("code").toString()) : -1)
    					  .message(result.containsKey("message") ? String.valueOf(result.get("message")) : "")
    					  .req_user(result.containsKey("req_user") ? String.valueOf(result.get("req_user")) : "")
    					  .req_url(result.containsKey("req_url") ? String.valueOf(result.get("req_url")) : "")
    					  .timestamp(timestampNewData).build());
    		  }          
    		  logList.addAll(productList);
    	  }
    	  map.put("logList", logList);
      	}catch(Exception e) {
      		if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				total = -2;
			}else { //연결 실패
				total = -1;
			}
      	}
        map.put("total", total);
        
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
      
      SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.z");
      Date date = new Date(System.currentTimeMillis());
      //Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "date +'%Y-%m-%dT%H:%M:%S.%Z'"});
      //BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
      String svrDate = dateFormat.format(date);
      
      int zIndex = svrDate.indexOf(".");
      String zStr = svrDate.substring(zIndex, svrDate.length());
      String zStrTemp = zStr.substring(1, zStr.length());
      
      int zIndex2 = svrDate.indexOf("T");
      String zStr2 = svrDate.substring(zIndex2, svrDate.length());
      svrDate = svrDate.replaceAll(zStr2, "");
      
      SecurityLogListVO vo = new SecurityLogListVO();
      Map<String, Object> map = new HashMap<>();
      
      //vo.setFilterStartDate(startDate+".000"+zStrTemp);
      vo.setFilterStartDate(svrDate+"T00:00:00.000"+zStrTemp);
      vo.setFilterEndDate(svrDate+"T23:59:59.999"+zStrTemp);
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
   
   /**
    * elasticsearch 로그 기록
    * @param index
    * @param map
    * @param server
    * @return
    * @throws IOException
    * @throws ParseException
    */
   public Boolean insertElsLogs(String index, int server, HashMap<String, String> map) throws IOException, ParseException {
	   Boolean ret = false;
      
      try {
         String elaChk = repository.insertElsLogs(index, map, server);
         if(elaChk != null) {
        	 ret = true;
         }
      } catch (Exception e) {
         logger.error(e.getMessage());
      }
      
        return ret;
    }
   
   /**
    * elasticsearch 로그 기록
    * @param index
    * @param map
    * @param server
    * @return
    * @throws IOException
    * @throws ParseException
    */
   public Boolean insertElsLogs(String index, int server, ElasticLogVO data) throws IOException, ParseException {

	   Object obj = data;
	   HashMap<String, String> map = new HashMap<>();

	   try {
		   for ( Field field : obj.getClass().getDeclaredFields()) {
			   field.setAccessible(true);
				Object value = field.get(obj);
				if ( value != null && !field.getName().equals("indexs")) {
					map.put(field.getName(), value.toString());
				}
	   		}
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		}
        return insertElsLogs(index, server, map);
    }
   
   public SnapshotVO snapshot(String server) throws IOException {
      SnapshotVO snapVO = repository.snapshot(server);
      return snapVO;
    }
   
   public void snapshotDel(String snapName, String server) throws IOException {
      repository.snapshotDel(snapName, server);
   }

   public Map<String, Object> dpiLogSearch( int pageIndex, int listCount, DpiLogListVO vo) {
	   Map<String, Object> map = new HashMap<>();
	   List<DpiLogVO> logList = new ArrayList<>();
	   List<DpiLogVO> productList = new ArrayList<>();
	   int total = 0;
	   
	   try {
		   //무결성 검증 로그 검색 시 목록수와 목록을 전부 가져온다. 검색 응답을 return 시킨다면 둘다 가져올 수 있음.
		   Object hitsObject = repository.dpiLogSearch(pageIndex, listCount, vo);
		   if(hitsObject instanceof SearchResponse) {
			   SearchResponse<Object> dpiLogList = (SearchResponse<Object>) hitsObject;
  
			   //목록 총수
			   total = (int)dpiLogList.hits().total().value();
			   List<Hit<Object>>hits = dpiLogList.hits().hits();
			   
			   if (total > -1) {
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
						
						productList.add(DpiLogVO.builder()
						.server(vo.getSelectServer())
						.level(result.containsKey("level") ? Integer.valueOf(result.get("level").toString()) : -1)
						.node(result.containsKey("node") ? Integer.valueOf(result.get("node").toString()) : -1)
						.location(result.containsKey("location") ? Integer.valueOf(result.get("location").toString()) : -1)
						.type(result.containsKey("type") ? Integer.valueOf(result.get("type").toString()) : -1)
						.code(result.containsKey("code") ? Integer.valueOf(result.get("code").toString()) : -1)
						.protocol(result.containsKey("protocol") ? Integer.valueOf(result.get("protocol").toString()) : -1)
						.version(result.containsKey("version") ? String.valueOf(result.get("version")) : "")
						.detail(result.containsKey("detail") ? String.valueOf(result.get("detail")) : "")
						.filename(result.containsKey("filename") ? String.valueOf(result.get("filename")) : "")
						.message(result.containsKey("message") ? String.valueOf(result.get("message")) : "")
						.session_id(result.containsKey("session_id") ? Integer.valueOf(result.get("session_id").toString()) : -1)
						.timestamp(timestampNewData).build());
  			  	}
         
  			  	logList.addAll(productList);
  		  	}
  		  	map.put("logList", logList);
  	  	}
    	}catch(Exception e) {
    		if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
  			total = -2;
    		}else { //연결 실패
    			e.getStackTrace();
    			logger.info("security log search error : {}", e.getMessage());
  			total = -1;
    		}
    	}
    	map.put("total", total);
      
      return map;
	}
}
