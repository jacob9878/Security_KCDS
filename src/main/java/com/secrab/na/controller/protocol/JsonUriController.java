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
import org.json.simple.parser.JSONParser;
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
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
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
public class JsonUriController {
	private static Logger logger = LoggerFactory.getLogger(JsonUriController.class);
	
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
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/json"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView jsonSchemaUriListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("jsonTypeSchemaListInfo") JsonTypeSchemaListVO jsonTypeSchemaListVO, @ModelAttribute("jsonTypeUriListInfo") JsonTypeUriListVO jsonTypeUriListVO, HttpSession httpSession) throws Exception {
		int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		//referer Check
		String refererURL = req.getHeader("referer");
		String urlStr[] = refererURL.split("\\?");
		
		AdmUserVO userVO2 = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String sessonIp = (userVO2.getIp());
		
		if(req.getHeader("referer") != "") {
			logger.info("jsonSchemaList Session ID Check Start");
			
			List<AdmSessionVO> sessionList = userMapper.selAdmSessionIp(sessonIp);
			String sessionId = sessionList.get(0).getAdm_session_id();
			
			boolean isValidSessionID = false;
			try {
				isValidSessionID = Pbkdf2PasswordEncoderUtil.matches(sessionId, urlStr[1]);
			} catch (Exception e) {
				try {
					elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
					         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
				} catch (IOException ioe) {
					logger.error(ioe.getMessage());
				}
			}
			
			if(isValidSessionID == false) {
				mav.setViewName("error/405");
			} else {
				logger.info("jsonSchemaList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/json");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						mav.setViewName("protocol/json_list");	
						
						// json_uri 탭 목록 로직 start 
						int nUrlTotalCount = jsonTypeUriMapper.selectJsonTypeUriCnt(jsonTypeUriListVO);
						int nUrlTotalPages = (nUrlTotalCount%jsonTypeUriListVO.getListCount()) > 0 ? (nUrlTotalCount/jsonTypeUriListVO.getListCount()) + 1 : (nUrlTotalCount/jsonTypeUriListVO.getListCount());
						
						if (jsonTypeUriListVO.getUriFlag() == 0) {
							logger.info("getUriFlag : {}", jsonTypeUriListVO.getUriFlag());
							jsonTypeUriListVO.setPageIndex((jsonTypeUriListVO.getPage() - 1) * jsonTypeUriListVO.getListCount());
						}
						else {
							logger.info("getUriFlag : {}", jsonTypeUriListVO.getUriFlag());
							jsonTypeUriListVO.setPageIndex(0);
						}
						
						// json_uri 목록 쿼리
						List<JsonTypeUriVO> jsonUriList = jsonTypeUriMapper.selectJsonTypeUriList(jsonTypeUriListVO);
					
						jsonTypeUriListVO.setJsonTypeUriList(jsonUriList);
						jsonTypeUriListVO.setCount(nUrlTotalCount);
						jsonTypeUriListVO.setPages(nUrlTotalPages);
						
						
						logger.info("jsonTypeUriList End");
						
						logger.info("jsonTypeSchemaList Start");
						
						// json_schema 탭 목록 로직 start
						int nTotalCount = jsonTypeSchemaMapper.selectJsonSchemaCnt(jsonTypeSchemaListVO.getSchema_version_idx());
						int nTotalPages = (nTotalCount%jsonTypeSchemaListVO.getListCount()) > 0 ? (nTotalCount/jsonTypeSchemaListVO.getListCount()) + 1 : (nTotalCount/jsonTypeSchemaListVO.getListCount());
						
				
						// 현재 페이지 시작점 => (현재 페이지 -1) * 한페이지당 보여줄 목록 개수
						if (jsonTypeSchemaListVO.getFlag() == 0) {
							logger.info("flag : {}", jsonTypeSchemaListVO.getFlag());
							jsonTypeSchemaListVO.setSchemaPageIndex((jsonTypeSchemaListVO.getSchemaPage() - 1) * jsonTypeSchemaListVO.getListCount());
						}
						else {
							logger.info("flag : {}", jsonTypeSchemaListVO.getFlag());
							jsonTypeSchemaListVO.setSchemaPageIndex(0);
						}
						
						
						if ( nTotalPages < jsonTypeSchemaListVO.getSchemaPage() ) {
							jsonTypeSchemaListVO.setSchemaPage(1);
						}
						
						List<JsonTypeSchemaVO> schemaList = jsonTypeSchemaMapper.selectJsonSchemaParameterVersionIdx(jsonTypeSchemaListVO);
						jsonTypeSchemaListVO.setJsonTypeSchemaList(schemaList);
						jsonTypeSchemaListVO.setCount(nTotalCount);
						jsonTypeSchemaListVO.setSchemaPages(nTotalPages);
						
						mav.addObject("jsonTypeSchemaListInfo", jsonTypeSchemaListVO);
						logger.info("jsonTypeSchemaList End");
						
						mav.addObject("jsonTypeUriListInfo", jsonTypeUriListVO);
						logger.info("jsonTypeUriListInfo End");
						
					} else {
						mav.setViewName("error/405");
					}
				} else {
					if(sessionChk.equals("duplicate")) {
						//사용자 세션 삭제
				    	userMapper.delAdmSession(userVO2.getId());
				    	
				    	ReturnVO retVO = new ReturnVO();
						SessionConfig.removeSession(req.getSession().getId());
		    			retVO.setError(MsgUtil.getCodeMsg("LO021")); 
		    			req.getSession().setAttribute("ret", retVO);
		    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO2.getId(), userVO2.getIp(), "Logout", MsgUtil.getCodeMsg("LO021")));
						req.getSession().removeAttribute("user");
						mav.setViewName("login/duplicate");
					} else {
						mav.setViewName(sessionChk);
					} 
				}
			}
		} else {
			mav.setViewName("error/405");
		}
		
		return mav;
	}
	
	// 1. URI 관리 : 프로토콜 버전 변경 시 해당 프로토콜 버전 내용을 보내주는 메서드 
		@RequestMapping(value={"/jsonUriSetting"}, method= {RequestMethod.POST})
		public String jsonListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("jsonTypeUriListInfo") JsonTypeUriListVO jsonTypeUriListVO, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
			logger.info("jsonList Redirect Start");
			
			if(null != params) {
				jsonTypeUriListVO = (JsonTypeUriListVO) params.get("jsonTypeUriListInfo");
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
		
		// 1. URI 관리 : Json 프로토콜 버전 선택 Select Box
		@RequestMapping(value={"/jsonProtocolVerSelectList"}, method= {RequestMethod.POST})
		public @ResponseBody Map<String, Object> selectJsonProtocolVerAjaxView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> json) throws Exception {
			List<ProtocolVersionVO> protocolVerSelectList = new ArrayList<ProtocolVersionVO>();
			Map<String, Object> map = new HashMap<>();
				
			try { 
				logger.info("jsonProtocolVerSelectList Start");
					
				protocolVerSelectList = protocolVerMapper.selectCvipProtocolVer(json);
					
				map.put("protocolVerSelectList", protocolVerSelectList);

			} catch (Exception e) {
					logger.error("jsonProtocolVerSelectList Err " + e);
			}
			
			logger.info("jsonProtocolVerSelectList End");
				
			return map;
		}
		
		// 1. URI 관리 : JSON URI 등록 
		@SuppressWarnings("unchecked")
		@RequestMapping(value={"/jsonUriRegist"}, method=RequestMethod.POST)
		public ModelAndView jsonUriRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> json, HttpSession httpSession) throws Exception {
			String sourceIP = CommonUtil.getIp(req);
			AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
				
			String msg = (String) json.get("msg");
			String strResult = "fail";
			int uriAllCnt = 0;
					
			try {
				logger.info("Json URI Insert Start");
					
				if(json.get("uri").equals("ALL")) {
					JsonTypeUriListVO jsonVO = new JsonTypeUriListVO(); 
					jsonVO.setVersion_idx(Integer.parseInt(json.get("version_idx").toString()));	// 프로토콜 버전
					jsonVO.setUri( json.get("uri").toString());										// URI 
					
					uriAllCnt = jsonTypeUriMapper.selectJsonTypeUriCnt(jsonVO);
				}
					
				if( uriAllCnt == 0 ) {
					jsonTypeUriMapper.insJsonUri(json);
					logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
					
					strResult = "success";
				}	
				else {	
					strResult = "all";
				}
				JSONObject jsonObj = new JSONObject();
				jsonObj.put("result", strResult);
						
				PrintWriter out = res.getWriter(); 
				out.print(jsonObj.toJSONString());
				out.flush();
				out.close();
						
			} catch (Exception e) {
				logger.error("Json URI Insert Err " + e);
			}
				logger.info("Json URI Insert End");
					
				return new ModelAndView("protocol/json_list");
			}
		
		// 1. URI 관리 : JSON URI 수정 시 기존 데이터 불러오기
		@RequestMapping(value={"/jsonUriModifyView"}, method=RequestMethod.POST)
		public @ResponseBody List<JsonTypeUriVO> jsonUriModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> json) throws Exception {
			List<JsonTypeUriVO> jsonTypeUriList = new ArrayList<JsonTypeUriVO>();
				
			try {
				logger.info("jsonUriModifyView Start");
				jsonTypeUriList = jsonTypeUriMapper.selectJsonUriModifyViewer(json);
					
			} catch (Exception e) {
				logger.error("jsonUriModifyView Err " + e);
			} 
				
			logger.info("jsonUriModifyView End");
				
			return jsonTypeUriList;
		}
		
		// 1. URI 관리 : JSON URI 수정 내용 적용
		@SuppressWarnings("unchecked")
		@RequestMapping(value={"/jsonUriModify"}, method=RequestMethod.POST)
		public ModelAndView jsonUriModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> json, HttpSession httpSession) throws Exception {
			String sourceIP = CommonUtil.getIp(req);
			AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
				
			String msg = (String) json.get("msg");
			String strResult = "fail";
			int uriAllCnt = 0;
					
			try {
				logger.info("Json URI Modify Start");
				
				if(json.get("uri").equals("ALL")) {   
					JsonTypeUriListVO jsonVO = new JsonTypeUriListVO(); 
					jsonVO.setVersion_idx(Integer.parseInt(json.get("version_idx").toString()));	// 프로토콜 버전
					jsonVO.setUri_key(Integer.parseInt(json.get("uri_key").toString()));            // URI_KEY
					jsonVO.setUri( json.get("uri").toString());										// URI 
					
					uriAllCnt = jsonTypeUriMapper.selectJsonTypeUriCnt(jsonVO);
				}   
				
				if( uriAllCnt == 0) {  
					jsonTypeUriMapper.uptJsonUri(json);	
					logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "upd", msg));
					
					strResult = "success";
				}else {
					strResult = "all";					
				}
					
				JSONObject jsonObj = new JSONObject();
				jsonObj.put("result", strResult);
						
				PrintWriter out = res.getWriter(); 
				out.print(jsonObj.toJSONString());
				out.flush();
				out.close();
						
			} catch (Exception e) {
				logger.error("Json URI Modify Err " + e);
			}
				logger.info("Json URI Modify End");
					
				return new ModelAndView("protocol/json_list");
			}
		
		
		//JSON URI 삭제 
		@SuppressWarnings("unchecked")
		@RequestMapping(value={"/jsonUriDelete"}, method=RequestMethod.POST)
		public ModelAndView jsonUriDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> json, HttpSession httpSession) throws Exception {
			String sourceIP = CommonUtil.getIp(req);
			AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
			String msg = (String) json.get("msg");
			String strResult = "fail";
				
			try {
				logger.info("Json URI Delete Start");
					
				jsonTypeUriMapper.delJsonUri(json);
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
					
				strResult = "success";
					
				JSONObject jsonObj = new JSONObject();
				jsonObj.put("result", strResult);
					
				PrintWriter out = res.getWriter(); 
				out.print(jsonObj.toJSONString());
				out.flush();
				out.close();
			} catch (Exception e) {
				logger.error("Json URI Delete Err " + e);
			}
				
			logger.info("Json URI Delete End");
				
			return new ModelAndView("protocol/json_list");
			

		}
		@RequestMapping(value={"/jsonPolicySync"}, method=RequestMethod.POST)
		public ModelAndView jsonPolicySyncProcess(HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
			AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
			String msg = "ReloadPolicy_config\n";
			String strResult = "fail";
			String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
			String cds_ip = serverInfoMapper.selectCdsIp();
			//na pair mode 확인 0 : single, 1: pair
            int pairMode = userMapper.selNaPairMode();
            
			try {
				String reloadPolicy = SocketUtil.nasyncRequest(1022, ConstUtil.RPC_POLICY, na_ip, ConstUtil.CONNECT_FAIL_CNT0);
				JSONParser jsonParser = new JSONParser();
				JSONObject inJsonObject;
				logger.info("json Sync Start");
			
				if(pairMode == ConstUtil.PAIR_MODE) { //pair
					inJsonObject = (JSONObject) jsonParser.parse(reloadPolicy);
					
					reloadPolicy = inJsonObject.get("result").toString();
					
					if(!reloadPolicy.equals("ok")) {
						strResult = "json : "+reloadPolicy;
					}else {
						String naNreloadPolicy = SocketUtil.nasyncRequest(1033,ConstUtil.RPC_POLICY, cds_ip, ConstUtil.CONNECT_FAIL_CNT0);
						
						if(!CommonUtil.isRequestSuccessful(naNreloadPolicy)) {
							strResult = "json : "+reloadPolicy;
						}else {
							strResult = "success";
						}
					}
					
				}else { //single
					inJsonObject = (JSONObject) jsonParser.parse(reloadPolicy);
					
					reloadPolicy = inJsonObject.get("result").toString();
					
					if(!reloadPolicy.equals("ok")) {
						strResult = "json : "+reloadPolicy;
					}else {
						
						strResult = "success";
					}
				}
				
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), na_ip, "Sync", msg));
				JSONObject jsonObj = new JSONObject();
				jsonObj.put("result", strResult);
				
				PrintWriter out = res.getWriter(); 
				out.print(jsonObj.toJSONString());
				out.flush();
				out.close();
				
			}catch (Exception e) {
				logger.error("json Sync Err " + e);
			}
			return new ModelAndView("protocol/json_list");
		}		
}
