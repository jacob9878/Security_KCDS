package com.secrab.na.controller.protocol;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
import com.secrab.na.mapper.na.JsonMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.RpcUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.JsonListVO;
import com.secrab.na.vo.JsonVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class JsonController {
	private static Logger logger = LoggerFactory.getLogger(JsonController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.JsonMapper")
	JsonMapper jsonMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/protocol/json"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView jsonSchemaUriListView (HttpServletRequest req, HttpServletResponse res, 
															@ModelAttribute("jsonListInfo") JsonListVO jsonListVO, 
															HttpSession httpSession){
		ModelAndView mav = new ModelAndView();
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		try {
			logger.info("jsonListInfo Start");
			String sessionId = userMapper.selAdmSessionIp(userVO.getIp()).get(0).getAdm_session_id();
			int errCode = CommonUtil.checkSecurity(req, res, userVO, sessionId, 0);
			if (  errCode > 200 ) {
				mav.setViewName(CommonUtil.errorPage(errCode));
			}else {
				if(sessionChk.equals("OK")) {
					mav.setViewName("protocol/json_list");
					// json_uri 목록 쿼리
					List<JsonVO> uriList = jsonMapper.selectJsonTypeUriList(jsonListVO);
					jsonListVO.setUriList(uriList);
					jsonListVO.setUriCount(uriList.size());
					
					//uri 선택시 schema 조회
					if ( jsonListVO.getSelectUriIdx() > 0 ) {
						List<JsonVO> schemaList = jsonMapper.selectJsonSchemaList(jsonListVO);
						jsonListVO.setSchemaList(schemaList);
						jsonListVO.setSchemaCount(schemaList.size());
					}
					mav.addObject("jsonListInfo", jsonListVO);
					logger.info("jsonListInfo End");
				}else {
					if(sessionChk.equals("duplicate")) {
						//사용자 세션 삭제
				    	userMapper.delAdmSession(userVO.getId());
				    	ReturnVO retVO = new ReturnVO();
						SessionConfig.removeSession(req.getSession().getId());
		    			retVO.setError(MsgUtil.getCodeMsg("LO021"));
		    			req.getSession().setAttribute("ret", retVO);
		    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), userVO.getIp(), ConstUtil.ADM_LOGOUT, MsgUtil.getCodeMsg("LO021")));
						req.getSession().removeAttribute("user");
						mav.setViewName("login/duplicate");
					} else {
						mav.setViewName(sessionChk);
					}
				}
			}
		}catch(Exception e) {
			e.printStackTrace();
			logger.error("jsonListInfo select Error : " + e.getMessage());
		}
		return mav;
	}
	
	@RequestMapping(value={"/protocol/json"}, method= {RequestMethod.POST})
	public String jsonSchemaUriListView(HttpServletRequest req, HttpServletResponse res, 
										@ModelAttribute("jsonListInfo") JsonListVO jsonListVO,
										RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("jsonList Redirect Start");
		redirectAttributes.addFlashAttribute("jsonListInfo", jsonListVO);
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
		logger.info("jsonList Redirect End");
		return "redirect:/protocol/json?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/jsonUriSetting"}, method= {RequestMethod.POST})
	public String jsonListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("jsonListInfo") JsonListVO jsonTypeUriListVO, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("jsonList Redirect Start");
		
		if(null != params) {
			jsonTypeUriListVO = (JsonListVO) params.get("jsonTypeUriListInfo");
		}
		
		redirectAttributes.addFlashAttribute("jsonTypeUriListInfo", jsonTypeUriListVO);
		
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
		
		logger.info("httpList Redirect End");
		
		return "redirect:/json?"+encdeSessionID;
	}

	// 1. URI 관리 : JSON URI 등록 
	@RequestMapping(value={"/jsonUriRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> jsonUriRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> json, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) json.get("msg");
		String strResult = "fail";
		int uriAllCnt = 0;
				
		try {
			logger.info("Json URI Insert Start");
			if(json.get("uri").equals("ALL")) {
				JsonListVO jsonVO = new JsonListVO(); 
				jsonVO.setVersion_idx(Integer.parseInt(json.get("version_idx").toString()));	// 프로토콜 버전
				jsonVO.setUri( json.get("uri").toString());										// URI 
				
				uriAllCnt = jsonMapper.selectJsonTypeUriCnt(jsonVO);
			}
			if( uriAllCnt == 0 ) {
				jsonMapper.insJsonUri(json);
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
				
				strResult = "success";
			}	
			else {	
				strResult = "all";
			}
		} catch (Exception e) {
			msg = e.getMessage();
			logger.error("Json URI Insert Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Json URI Insert End");
		return retMap;
	}
		
	// 1. URI 관리 : JSON URI 수정 내용 적용
	@RequestMapping(value={"/jsonUriModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> jsonUriModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> json, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) json.get("msg");
		String strResult = "fail";
		int uriAllCnt = 0;
				
		try {
			logger.info("Json URI Modify Start");
			if(json.get("uri").equals("ALL")) {   
				JsonListVO jsonVO = new JsonListVO(); 
				jsonVO.setVersion_idx(Integer.parseInt(json.get("version_idx").toString()));	// 프로토콜 버전
				jsonVO.setUri_key(Integer.parseInt(json.get("uri_key").toString()));            // URI_KEY
				jsonVO.setUri( json.get("uri").toString());										// URI 
				
				uriAllCnt = jsonMapper.selectJsonTypeUriCnt(jsonVO);
			}   
			if( uriAllCnt == 0) {  
				jsonMapper.uptJsonUri(json);	
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "upd", msg));
				
				strResult = "success";
			}else {
				strResult = "all";					
			}
		} catch (Exception e) {
			msg = e.getMessage();
			logger.error("Json URI Modify Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Json URI Modify End");
		return retMap;
	}
	
	//JSON URI 삭제 
	@RequestMapping(value={"/jsonUriDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> jsonUriDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> json, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) json.get("msg");
		String strResult = "fail";
			
		try {
			logger.info("Json URI Delete Start");
			jsonMapper.delJsonSchema(json);
			jsonMapper.delJsonUri(json);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			strResult = "success";
		} catch (Exception e) {
			msg = e.getMessage();
			logger.error("Json URI Delete Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Json URI Delete End");
		return retMap;
	}
		
	// json_type_schema 테이블에 데이터를 insert한다.
	@RequestMapping(value={"/jsonSchemaRegist"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> jsonSchemaRegist(HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> schema, HttpSession httpSession){
		Map<String, Object> retMap = new HashMap<>();
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String result = "fail", msg = schema.get("msg").toString();
		try {
			JsonSchemaFactory factory = JsonSchemaFactory.byDefault(); 
			JsonNode data = JsonLoader.fromString(schema.get("schema").toString());
			JsonSchema jsonSchema = factory.getJsonSchema(data);
			ProcessingReport report = jsonSchema.validate(data);
			
			if(report.isSuccess()) {
				result = "success";	
				jsonMapper.insJsonSchema(schema);
			}else { 
				msg = report.toString();
			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, ConstUtil.ADM_INS, msg));
		}catch(JsonProcessingException e) {
			logger.error("JSON Processing Error : {}", e.getMessage());
		    result = "error";
		    msg = "JSON 처리 오류:" + e.getMessage();
		}catch(Exception e) {
			logger.error("insert JsonSchema error content : {}", e);
		    logger.error("insert JsonSchema error : {}", e.getMessage());
		    result = "error";
		    msg = "서버 오류: " + e.getMessage();
		}
		retMap.put("result", result);
		retMap.put("message", msg);
		return retMap;
	}
	
	@RequestMapping(value={"/jsonSchemaModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> jsonSchemaModify (HttpServletRequest req, HttpServletResponse res, 
																@RequestBody Map<String, Object> schema, HttpSession httpSession) {
		Map<String, String> map = new HashMap<>();
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String result = "fail";
		String msg = (String) schema.get("msg");
		try {
			
			JsonSchemaFactory factory = JsonSchemaFactory.byDefault(); 
			JsonNode data = JsonLoader.fromString(schema.get("schema").toString());
			JsonSchema schemaTest = factory.getJsonSchema(data);
			ProcessingReport report = schemaTest.validate(data);
			if(report.isSuccess()) {
				jsonMapper.updJsonSchema(schema);
				result = "success";
			}else { 
				result = "fail";
				msg = report.toString();
			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, ConstUtil.ADM_UPD, msg));
		}catch(JsonProcessingException e) {
			logger.error("JSON Processing Error : {}", e.getMessage());
			msg = "JSON 처리 오류: " + e.getMessage();
		}catch (Exception e) {
			logger.error("jsonSchemaData Delete Err " + e);
			msg = "서버 오류: " + e.getMessage();
		}
	    map.put("result", result);
	    map.put("message", msg);
		map.put("report", msg);
		return map;
	}
	
	//JSON schema 삭제 
	@RequestMapping(value={"/jsonSchemaDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> jsonSchemaDelete (HttpServletRequest req, HttpServletResponse res, 
																@RequestBody Map<String, Object> schema, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) schema.get("msg");
		String strResult = "fail";
			
		try {
			logger.info("Json Schema Delete Start");
			jsonMapper.delJsonSchema(schema);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			strResult = "success";
		} catch (Exception e) {
			msg = e.getMessage();
			logger.error("Json Schema Delete Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Json Schema Delete End");
		return retMap;
	}
	
	//스키마 생성
	@RequestMapping(value={"/createJsonSchema"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> createJsonSchema(@RequestBody Map<String, Object> foward_json_data){
		Map<String, Object> map = new HashMap<>();
		ObjectMapper mapper = new ObjectMapper();
		String result = "fail";
		
		try {
			JsonNode convert_json_data = mapper.readTree(foward_json_data.get("json_data").toString());
			JsonSchemaInferrer jsonSchemaBuilder = JsonSchemaInferrer.newBuilder().setSpecVersion(SpecVersion.DRAFT_2020_12).build();
			JsonNode createResultData = jsonSchemaBuilder.inferForSample(convert_json_data);
			result = "success";
			// 사용자가 볼 화면으로 스키마 데이터를 뿌려준다.
			map.put("schema_data", createResultData.toPrettyString());
		}catch(JsonProcessingException e) {
			// JSON 파싱에 실패한 경우 예외 처리
			map.put("status", "error");
			map.put("message", e.getMessage());
		}catch(Exception e){
			// 기타 예외 처리
	        map.put("status", "error");
	        map.put("message", "An error occurred");
		}

		map.put("result", result);
        map.put("message", "An error occurred");
		return map;
	}
	
	//스키마 테스트
	@RequestMapping(value = {"/jsonSchemaTest"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> jsonSchemaTest(@RequestBody Map<String, Object> jsonSchemaData){
		Map<String, Object> map = new HashMap<>();
		String result = "fail";
		String msg = "";
		RpcUtil rpcUtil = new RpcUtil();
		try {
			String na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",")[0];
			HashMap<String, String> rpcResult =  rpcUtil.getRpcResult(ConstUtil.RPC_JSON_TEST, na_ip, ConstUtil.CONN_IN_H_PORT, 
																	  "1", jsonSchemaData.get("json").toString(), jsonSchemaData.get("version_idx").toString());
			if(rpcResult.get("result").contains("ok")) {
				result= "success";
			}
		}catch(NumberFormatException e){
	    	e.printStackTrace();
	    	msg = e.getMessage();
	    } catch (Exception e) {
	    	logger.info("error : " + e.getMessage());
			e.printStackTrace();
			msg = e.getMessage();
		}
		map.put("result", result);
		map.put("failReson", msg);
		return map;
	}
}
