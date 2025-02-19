package com.secrab.na.controller.protocol;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sound.sampled.Port;

import org.apache.catalina.mapper.Mapper;
import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TMultiplexedProtocol;
import org.apache.thrift.protocol.TProtocol;
import org.apache.thrift.transport.TSSLTransportFactory;
import org.apache.thrift.transport.TSSLTransportFactory.TSSLTransportParameters;
import org.apache.thrift.transport.TTransport;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchema;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.saasquatch.jsonschemainferrer.JsonSchemaInferrer;
import com.saasquatch.jsonschemainferrer.SpecVersion;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.JsonTypeSchemaMapper;
import com.secrab.na.mapper.na.JsonTypeUriMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProtocolVerMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.JsonTypeSchemaListVO;
import com.secrab.na.vo.JsonTypeSchemaVO;
import com.secrab.na.vo.JsonTypeUriListVO;
import com.secrab.na.vo.JsonTypeUriVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import na_proxy2.Calculator;
import na_proxy2.Proxy2Comm;

@Controller
public class JsonSchemaController {
	private static Logger logger = LoggerFactory.getLogger(JsonSchemaController.class);

	/*@Value("${naserver.address}")
	private String serverAddress;
	    
	@Value("${naserver.port}")
	private int serverPort;
	*/
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolVerMapper")
	ProtocolVerMapper protocolVerMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.JsonTypeSchemaMapper")
	JsonTypeSchemaMapper jsonTypeSchemaMapper;
	
	@Resource(name="com.secrab.na.mapper.na.JsonTypeUriMapper")
	JsonTypeUriMapper jsonTypeUriMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value= {"/getJsonSchema"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> getJsonSchema(HttpServletRequest req, HttpServletResponse res, HttpSession httpSession, @RequestBody Map<String, Object>dataObj ){
		Map<String, Object> map = new HashMap<>();
		String str = "fail";
		ObjectMapper mapper = new ObjectMapper();
		try {
			String jsonSchemaData = jsonTypeSchemaMapper.getJsonSchema(dataObj.get("idx").toString());
			
			// 사용자가 입력한 json 데이터를 json 객체로 변환시켜준다.(Json node의 역할) ObjectMapper는 보통 jsp에서 넘어온 String 데이터를 json이나 다를 객체로 읽어와 필요한 객체로 type을 반환시켜주는 역할을 한다.
			JsonNode convert_json_data = mapper.readTree(jsonSchemaData);
			
			str = "success";
			
			map.put("jsonSchemaData", convert_json_data.toPrettyString());
			map.put("result", str);
		}catch(Exception e) {
			logger.error("getJsonSchema err : {}", e);
		}
		return map;
	}
	
	@RequestMapping(value= {"/jsonSchemaSetting"}, method= {RequestMethod.POST})
	public String jsonSchemaList(HttpServletRequest req, HttpServletResponse res,@ModelAttribute("jsonTypeSchemaListInfo") JsonTypeSchemaListVO vo, Map<String, Object> params,RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("jsonSchemaSetting start");
		
		// 선택된 version_idx 값을 세션에 저장
		httpSession.setAttribute("selectedVersionIdx", vo.getSchema_version_idx());
		if(null != params) {
			vo = (JsonTypeSchemaListVO) params.get("jsonTypeSchemaListInfo");
		}
		redirectAttributes.addFlashAttribute("jsonTypeSchemaListInfo", vo);
		
		String encdeSessionID = "";
		try {
			encdeSessionID = Pbkdf2PasswordEncoderUtil.encode(httpSession.getId());
			
		} catch (Exception e) {
			try {
				elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
				         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
			} catch (IOException ioe) {
				logger.error(ioe.getMessage());
			}
		}
		
		logger.info("jsonTypeSchemaListInfo Redirect End");
		
		return "redirect:/json?"+encdeSessionID;
	}
	
	
	@RequestMapping(value={"/jsonTypeUriList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> modalUriListView (HttpServletRequest req, HttpServletResponse res, HttpSession httpSession,@RequestBody Map<String, Object> foward_data) throws Exception {
		List<JsonTypeUriVO> uriList = new ArrayList<JsonTypeUriVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("jsonUriList start");
			
			//uriList = jsonTypeUriMapper.selectJsonUri(foward_data);
			
			logger.info("version_idx : " + foward_data.get("version_idx").toString());
			
			uriList = jsonTypeSchemaMapper.selectVersionIdxJsonUri(foward_data.get("version_idx").toString()); 
			
			logger.info("urllist count : " + uriList.size());
			
			map.put("uriList", uriList);
			
			
		} catch (Exception e) {
			logger.error("jsonUriList Err " + e);
		}
		return map;
	}
	
	@RequestMapping(value= {"/jsonTypeSchemaList"}, method = {RequestMethod.POST})
	public @ResponseBody Map<String, Object> modalSchemaListView (HttpServletRequest req,@RequestBody Map<String, Object> foward_data) throws Exception {
		List<JsonTypeSchemaVO> schemaList = new ArrayList<JsonTypeSchemaVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("jsonSchemaList start");
			logger.info("foward_data :{}", foward_data.toString());
			schemaList = jsonTypeSchemaMapper.selectJsonSchemaListByVersionIdx(foward_data);
			logger.info(schemaList.toString());
			
			map.put("schemaList", schemaList);
			
		}catch(ClassCastException e) {
			logger.error("jsonSchemaList Err : " + e);
		}catch(Exception e) {
			logger.error("jsonSchemaList Err : " + e);
		}
		
		return map;
	}
	
	@RequestMapping(value= {"/jsonTypeSchemaList2"}, method = {RequestMethod.POST})
	public @ResponseBody Map<String, Object> modalSchemaListView2(HttpServletRequest req,@RequestBody Map<String, Object> foward_data) throws Exception {
		List<JsonTypeSchemaVO> schemaList = new ArrayList<JsonTypeSchemaVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("jsonSchemaList start");
			logger.info("foward_data :{}", foward_data.toString());
			schemaList = jsonTypeSchemaMapper.selectJsonSchemaListByVersionIdx2(foward_data.get("schema_version_idx").toString());
			logger.info(schemaList.toString());
			
			map.put("schemaList", schemaList);
			
		}catch(ClassCastException e) {
			logger.error("jsonSchemaList Err : " + e.toString());
		}catch(Exception e) {
			logger.error("jsonSchemaList Err : " + e.toString());
		}
		
		return map;
	}
	
	@RequestMapping(value={"/createJsonSchema"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> createJsonSchema(HttpServletRequest req, HttpServletResponse res,@RequestBody Map<String, Object> foward_json_data, HttpSession httpSession)throws Exception{
		Map<String, Object> map = new HashMap<>();
		
		ObjectMapper mapper = new ObjectMapper();
		
		try {
			// 사용자가 입력한 json 데이터를 json 객체로 변환시켜준다.(Json node의 역할) ObjectMapper는 보통 jsp에서 넘어온 String 데이터를 json이나 다를 객체로 읽어와 필요한 객체로 type을 반환시켜주는 역할을 한다.
			JsonNode convert_json_data = mapper.readTree(foward_json_data.get("json_data").toString());
			
			logger.info("user_inputData : {}",foward_json_data.get("json_data").toString());
			
			// Json 스키마를 생성시켜준다.(스키마 버전을 파라미터로 담는다, 지원 안되는 스키마 버전도 확인필요)
			JsonSchemaInferrer jsonSchemaBuilder = JsonSchemaInferrer.newBuilder().setSpecVersion(SpecVersion.DRAFT_2020_12).build();
			
			// 생성된 스키마를 직접 사용자가 볼 수 있는 데이터로 만들어준다.
			JsonNode createResultData = jsonSchemaBuilder.inferForSample(convert_json_data);
			
			// 생성 성공이면 return 시키는데 사용자가 입력한 데이터가 올바른 json 데이터가 아닐 때는 실패를 return 시켜줘야하고 어떤 오류인지도 메시지를 return 시켜줘야할지도 고민해야함.
			map.put("result", "success");
			
			logger.info("scehma String : {}",createResultData.toString());
			logger.info("scehma toPrettyString : {}",createResultData.toPrettyString());
			// 사용자가 볼 화면으로 스키마 데이터를 뿌려준다.
			map.put("schema_data", createResultData.toPrettyString());
			
		}catch(JsonProcessingException e) {
			map.put("result", "fail");
			// JSON 파싱에 실패한 경우 예외 처리
			map.put("status", "error");
			map.put("message", e.getMessage());
		}catch(Exception e){
			map.put("result", "fail");
			// 기타 예외 처리
	        map.put("status", "error");
	        map.put("message", "An error occurred");
		}

		return map;
	}
	
	//JSON 프로토콜 버전 선택 Select Box
	@RequestMapping(value={"/jsonScehmaProtocolVerSelectList"}, method= {RequestMethod.POST})
	 public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> json) throws Exception { 
		 List<ProtocolVersionVO> protocolVerSelectList = new ArrayList<ProtocolVersionVO>(); 
		 Map<String, Object> map = new HashMap<>();
	 
		 try { 
			 logger.info("jsonScehmaProtocolVerSelectList Start");
	 
			 protocolVerSelectList = protocolVerMapper.selectCvipProtocolVer(json);
	 
			 map.put("protocolVerSelectList", protocolVerSelectList);
	 
		 }catch (Exception e) { 
			 logger.error("jsonScehmaProtocolVerSelectList Err " +e); 
		 }
	 
	 logger.info("jsonScehmaProtocolVerSelectList End");
	 
	 return map; 
	 }
	
	// json_type_schema 테이블에 데이터를 insert한다.
	@RequestMapping(value={"/insertJsonTypeSchema"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> insertAjaxJsonTypeSchema(HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> jsonSchema_info) throws Exception{
		Map<String, Object> map = new HashMap<>();
		try {
			
			logger.info(jsonSchema_info.toString());
			
			// json schema를 불러오도록 도와주는 공장역할
			JsonSchemaFactory factory = JsonSchemaFactory.byDefault(); 
			
			// 사용자가 입력한 json schema 데이터를 String에서 json 객체로 변환해준다. => 사용자가 입력한 데이터가 틀렸거나 잘못 입력한 경우의 예외도 처리해줘야함.
			JsonNode data = JsonLoader.fromString(jsonSchema_info.get("schema").toString());
			
			// json schema 공장에서 json 스키마를 불러온다.
			JsonSchema schema = factory.getJsonSchema(data);
			
			// 불러온 json schema를 검증한다.(검증된 데이터인지 체크)
			ProcessingReport report = schema.validate(data);
			
			//검증을 통과하면 검증 성공을 return 시킨다.
			if(report.isSuccess()) {
				logger.info("jsonSchema_info.toString :{}", jsonSchema_info.toString());
				map.put("result", "success");	
				jsonTypeSchemaMapper.insertJsonTypeSchema(jsonSchema_info);
			}else { 
				map.put("result", "fail");
				map.put("report", report.toString());
			}
			
		}catch(JsonProcessingException e) {
			logger.error("JSON Processing Error : {}", e.getMessage());
		    map.put("result", "error");
		    map.put("message", "JSON 처리 오류: " + e.getMessage());
		}catch(Exception e) {
			logger.error("insert JsonSchema error content : {}", e);
		    logger.error("insert JsonSchema error : {}", e.getMessage());
		    map.put("result", "error");
		    map.put("message", "서버 오류: " + e.getMessage());
		}

		return map;
	};
	
	@RequestMapping(value={"/jsonTypeSchemaModifyView"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> updateAjaxJsonTypeSchema(HttpServletRequest req, HttpServletResponse res, 
			@RequestBody Map<String, Object> jsonData) throws Exception{
		Map<String, Object> map = new HashMap<>();
		//Map<String, Object> map = new HashMap<>();
		List<JsonTypeSchemaVO> schemaList = new ArrayList<>();
		ObjectMapper mapper = new ObjectMapper();
		try {
			logger.info("jsonTypeSchemaModifyView Start!!");
			logger.info(jsonData.toString());
			schemaList = jsonTypeSchemaMapper.selectJsonSchemaModifyViewer(jsonData);
			String uri = jsonTypeSchemaMapper.selectIdxJsonTypeUri_key(jsonData.get("idx").toString());
			
			logger.info("uri : " + uri);
							
			// 사용자가 입력한 json 데이터를 json 객체로 변환시켜준다.(Json node의 역할) ObjectMapper는 보통 jsp에서 넘어온 String 데이터를 json이나 다를 객체로 읽어와 필요한 객체로 type을 반환시켜주는 역할을 한다.
			JsonNode convert_json_data = mapper.readTree(schemaList.get(0).getSchema());
			map.put("schemaList", schemaList);
			map.put("uri", uri);
			
			map.put("schema", convert_json_data.toPrettyString());
		}catch(Exception e) {
			logger.error("jsonTypeSchemaModifyView error : {}", e);
		}
		return map;
	}
	
	//JSON Schema 수정
	@RequestMapping(value={"/jsonSchemaModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> jsonSchemaModifyProcess (HttpServletRequest req, HttpServletResponse res,
												@RequestBody Map<String, Object> jsonSchemaData, HttpSession httpSession){
		Map<String, Object> map = new HashMap<>();
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) jsonSchemaData.get("msg");
		try {
			
			// json schema를 불러오도록 도와주는 공장역할
			JsonSchemaFactory factory = JsonSchemaFactory.byDefault(); 
					
			// 사용자가 입력한 json schema 데이터를 String에서 json 객체로 변환해준다. => 사용자가 입력한 데이터가 틀렸거나 잘못 입력한 경우의 예외도 처리해줘야함.
			JsonNode data = JsonLoader.fromString(jsonSchemaData.get("schema").toString());
						
			// json schema 공장에서 json 스키마를 불러온다.
			JsonSchema schema = factory.getJsonSchema(data);
			// 불러온 json schema를 검증한다.(검증된 데이터인지 체크)
			ProcessingReport report = schema.validate(data);
							
			//검증을 통과하면 검증 성공을 return 시킨다.
			if(report.isSuccess()) {
				jsonTypeSchemaMapper.uptJsonSchemaData(jsonSchemaData);
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
				map.put("result", "success");
				
			}else { 
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
				map.put("result", "fail");
				map.put("report", report);
			}
			
		}catch(JsonProcessingException e) {
			logger.error("JSON Processing Error : {}", e.getMessage());
			map.put("result", "error");
			map.put("message", "JSON 처리 오류: " + e.getMessage());
		}catch (Exception e) {
			logger.error("jsonSchemaData Delete Err " + e);
			map.put("result", "error");
		    map.put("message", "서버 오류: " + e.getMessage());
		}
		return map;
	}

		@SuppressWarnings("unchecked")
		@RequestMapping(value={"/jsonSchemaDelete"}, method=RequestMethod.POST)
		public ModelAndView jsonSchemaDeleteProcess(HttpServletRequest req, HttpServletResponse res, 
				@RequestBody Map<String, Object> jsonSchemaData, HttpSession httpSession) throws Exception {
			String sourceIP = CommonUtil.getIp(req);
			AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
			String msg = (String) jsonSchemaData.get("msg");
			String strResult = "fail";
			try {
				logger.info("jsonSchemaToString : {}", jsonSchemaData.toString());
				jsonTypeSchemaMapper.delJsonSchema(jsonSchemaData);
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
				
				strResult = "success";
				
				JSONObject jsonObj = new JSONObject();
				jsonObj.put("result", strResult);
				
				PrintWriter out = res.getWriter(); 
				out.print(jsonObj.toJSONString());
				out.flush();
				out.close();
			}catch (Exception e) {
				logger.error("jsonSchemaData Delete Err " + e);
			}
			
			return new ModelAndView("protocol/json_schema_list");
		}
		
		@RequestMapping(value = {"/jsonFmtSchemaCheck"}, method=RequestMethod.POST)
		public @ResponseBody Map<String, Object> jsonDataValidate(@RequestBody Map<String, Object> jsonSchemaData){
			Map<String, Object> map = new HashMap<>();
			try {
				
				String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
				
				String msg = "";
				
				logger.info(jsonSchemaData.toString());
				String schema = (jsonSchemaData.get("json_schema_data") == null ? "" : jsonSchemaData.get("json_schema_data").toString());
				// 사용할 기능 객체의 메서드 호출(스키마 검증 결과 값)
				if( schema.equals("") || schema.trim().length() == 0){	
					msg = "JsonFmtProtocolVersionCheck\n";
					String validateResult =  CommonUtil.getStringDefault(SocketUtil.naJsonFmtChk(1022, msg, na_ip, jsonSchemaData.get("json_data").toString(),"", jsonSchemaData.get("schema_version_idx").toString()), "error: RPC Error!");
					logger.info("validateResult : {}", validateResult);
					if(validateResult.contains("ok")) {
						map.put("result", "success");
					}else {
						map.put("result", "fail");
						map.put("failReson", validateResult);
					}
		
				}else {
					msg = "JsonFmtSchemaCheck\n";
					String validateSchemaResult = SocketUtil.naJsonFmtChk(1022, msg, na_ip, jsonSchemaData.get("json_data").toString(), jsonSchemaData.get("json_schema_data").toString(), "");
					logger.info("validateSchemaResult : {}", validateSchemaResult);
					
					if(validateSchemaResult.contains("ok")) {
						map.put("result", "success");
					}else {
						map.put("result", "fail");
						map.put("failReson", validateSchemaResult);
					}
				}
			}catch(NumberFormatException e){
		    	e.printStackTrace();
				map.put("result", "fail");
				map.put("failReson", "NumberFormatException");
		    } catch (Exception e) {
		    	logger.info("error : " + e.getMessage());
				e.printStackTrace();
				map.put("result", "fail");
				map.put("failReson", e.getMessage());
			}
			return map;
		}
		
		@RequestMapping(value= {"/getJsonSchemaTest"}, method= {RequestMethod.POST})
		public @ResponseBody Map<String, Object> getJsonSchemaTest(HttpServletRequest req, HttpServletResponse res, HttpSession httpSession, @RequestBody Map<String, Object>dataObj ){
			Map<String, Object> map = new HashMap<>();
			String str = "fail";
			ObjectMapper mapper = new ObjectMapper();
			try {
				String jsonSchemaData = jsonTypeSchemaMapper.getJsonSchema(dataObj.get("idx").toString());
				
				// 사용자가 입력한 json 데이터를 json 객체로 변환시켜준다.(Json node의 역할) ObjectMapper는 보통 jsp에서 넘어온 String 데이터를 json이나 다를 객체로 읽어와 필요한 객체로 type을 반환시켜주는 역할을 한다.
				JsonNode convert_json_data = mapper.readTree(jsonSchemaData);
				
				str = "success";
				
				map.put("jsonSchemaData", convert_json_data.toPrettyString());
				map.put("result", str);
			}catch(Exception e) {
				logger.error("getJsonSchema err : {}", e);
			}
			return map;
		}
}
