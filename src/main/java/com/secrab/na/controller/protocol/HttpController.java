package com.secrab.na.controller.protocol;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.simple.JSONObject;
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

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.HttpMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.PolicyMapper;
import com.secrab.na.mapper.na.ProtocolValidGrpMapper;
import com.secrab.na.mapper.na.ProtocolVerMapper;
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
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CodeListVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.HttpConfigVO;
import com.secrab.na.vo.HttpListVO;
import com.secrab.na.vo.HttpMimeVO;
import com.secrab.na.vo.HttpUriVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ProtocolListVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class HttpController {
	private static Logger logger = LoggerFactory.getLogger(HttpController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.HttpMapper")
	HttpMapper httpMapper;
	
	@Resource(name="com.secrab.na.mapper.na.PolicyMapper")
	PolicyMapper policyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolVerMapper")
	ProtocolVerMapper protocolVerMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolValidGrpMapper")
	ProtocolValidGrpMapper protocolValidGrpMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/http"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView httpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("httpListInfo") HttpListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("httpList Session ID Check Start");
			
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
				logger.info("httpList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/http");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("httpList Start");
						
						mav.setViewName("protocol/http_list");

						int version_idx = vo.getVersion_idx();
						ProtocolListVO protocol_vo = new ProtocolListVO();
						protocol_vo.setVersion_idx(version_idx);
						vo.setProtocol_version(protocolVerMapper.selectPolicyProtocolVerName(protocol_vo));
						vo.setProtocol(vo.getProtocol());
						
						//Mime List get
						vo.setMimeCount(httpMapper.selectHttpMimeCnt(vo));
						vo.setHttpMimeList(httpMapper.selectHttpMime(vo));
						
						//Url List get
						vo.setUriCount(httpMapper.selectHttpUriCnt(vo));
						vo.setHttpUriList(httpMapper.selectHttpUri(vo));
						
						//Config List get
						vo.setConfigCount(httpMapper.selectHttpConfigCnt(vo));
						vo.setHttpConfigList(httpMapper.selectHttpConfig(vo));
						
					
						mav.addObject("httpListInfo", vo);
						
						logger.info("httpList End");
						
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
	
	@RequestMapping(value={"/http"}, method= {RequestMethod.POST})
	public String httpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("httpListInfo") HttpListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("httpList Redirect Start");
		
		if(null != params) {
			vo = (HttpListVO) params.get("httpListInfo");
		}
		
		redirectAttributes.addFlashAttribute("httpListInfo", vo);
		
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
		
		return "redirect:/http?"+encdeSessionID;
	}
	
	//HTTP 프로토콜 버전 선택 Select Box
	@RequestMapping(value={"/httpProtocolVerSelectList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> http) throws Exception {
		List<ProtocolVersionVO> protocolVerSelectList = new ArrayList<ProtocolVersionVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("httpProtocolVerSelectList Start");
			
			protocolVerSelectList = protocolVerMapper.selectCvipProtocolVer(http);
			
			map.put("protocolVerSelectList", protocolVerSelectList);

		} catch (Exception e) {
			logger.error("httpProtocolVerSelectList Err " + e);
		}
		
		logger.info("httpProtocolVerSelectList End");
		
		return map;
	}
	
	//HTTP 프로토콜 버전 선택 Select Box
	@RequestMapping(value={"/httpConfigKeySelectList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectHttpConfKeyList (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> http) throws Exception {
		List<CodeVO> confKeySelectList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("httpConfigKeySelectList Start");
			CodeListVO codeVO = new CodeListVO();
			codeVO.setSelectCodeGrp(http.get("grp").toString());
			codeVO.setSelectCodeGrpName(http.get("grp_name").toString());
			codeVO.setSelectCodeUse(1);
			confKeySelectList = codeMapper.selectCode(codeVO);
			
			map.put("confKeySelectList", confKeySelectList);

		} catch (Exception e) {
			logger.error("httpConfigKeySelectList Err " + e);
		}
		
		logger.info("httpConfigKeySelectList End");
		
		return map;
	}
	
	// HTTP Config 등록
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/httpConfigRegist"}, method=RequestMethod.POST)
	public ModelAndView httpConfRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) http.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("HTTP Config Insert Start");
			
			httpMapper.insHttpConfig(http);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("HTTP Config Insert Err " + e);
		}
		
		logger.info("HTTP Config Insert End");
		
		return new ModelAndView("protocol/http");
	}
	
	//HTTP Config 수정시 데이터 불러오기
	@RequestMapping(value={"/httpConfigModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<HttpConfigVO> httpConfigModifyView (HttpServletRequest req, HttpServletResponse res, 
																@RequestBody Map<String, Object> http) throws Exception {
		List<HttpConfigVO> httpConfigList = new ArrayList<HttpConfigVO>();
		
		try {
			logger.info("httpConfigModifyView Start");
			httpConfigList = httpMapper.selectHttpConfigModifyViewer(http);
			
		} catch (Exception e) {
			logger.error("httpConfigModifyView Err " + e);
		} 
		
		logger.info("httpConfigModifyView End");
		
		return httpConfigList;
	}
	
	//HTTP Config 수정
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/httpConfigModify"}, method=RequestMethod.POST)
	public ModelAndView httpConfigModifyProcess (HttpServletRequest req, HttpServletResponse res,
												@RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) http.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Http Config Modify Start");
			
			httpMapper.uptHttpConfig(http);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Http Config Modify Err " + e);
		}
		
		logger.info("Http Config Modify End");
		
		return new ModelAndView("protocol/http_list");
	}
	
	//HTTP Config 삭제
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/httpConfigDelete"}, method=RequestMethod.POST)
	public ModelAndView httpConfigDeleteProcess (HttpServletRequest req, HttpServletResponse res, 
											@RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) http.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Http Config Delete Start");
			
			httpMapper.delHttpConfig(http);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Http Config Delete Err " + e);
		}
		
		logger.info("Http Config Delete End");
		
		return new ModelAndView("protocol/http_list");
	}
	
	//HTTP Mime 선택 List
	@RequestMapping(value={"/httpMimeList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectHttpMimeList (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> http) throws Exception {
		List<HttpMimeVO> httpMimeList = new ArrayList<HttpMimeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("httpMimeList Start");
			httpMimeList = httpMapper.selectMimeType(http);
			
			map.put("httpMimeList", httpMimeList);

		} catch (Exception e) {
			logger.error("httpMimeList Err " + e);
		}
		
		logger.info("httpMimeList End");
		
		return map;
	}
	
	// HTTP Mime 등록
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/httpMimeRegist"}, method=RequestMethod.POST)
	public ModelAndView httpMimeRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) http.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("HTTP Mime Insert Start");
			
			ArrayList<HashMap<String, Object>> mimeArr = (ArrayList<HashMap<String, Object>>) http.get("mimeList");
			
			//신규 생성
			for (HashMap<String, Object> mimeObj : mimeArr) {
				httpMapper.insHttpMime(mimeObj);
			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("HTTP Mime Insert Err " + e);
		}
		
		logger.info("HTTP Mime Insert End");
		
		return new ModelAndView("protocol/http_list");
	}
	
	//HTTP Mime 삭제
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/httpMimeDelete"}, method=RequestMethod.POST)
	public ModelAndView httpMimeDeleteeProcess (HttpServletRequest req, HttpServletResponse res, 
											@RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) http.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Http Mime Delete Start");
			
			httpMapper.delHttpMime(http);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Http Mime Delete Err " + e);
		}
		
		logger.info("Http Mime Delete End");
		
		return new ModelAndView("protocol/http_list");
	}
	
	// HTTP URI 등록
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/httpUriRegist"}, method=RequestMethod.POST)
	public ModelAndView httpUriRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) http.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("HTTP URI Insert Start");
			
			httpMapper.insHttpUri(http);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("HTTP URI Insert Err " + e);
		}
		
		logger.info("HTTP URI Insert End");
		
		return new ModelAndView("protocol/http");
	}
	
	//HTTP URI 수정시 데이터 불러오기
	@RequestMapping(value={"/httpUriModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<HttpUriVO> httpUriModifyView (HttpServletRequest req, HttpServletResponse res, 
																@RequestBody Map<String, Object> http) throws Exception {
		List<HttpUriVO> httpUriList = new ArrayList<HttpUriVO>();
		
		try {
			logger.info("httpUriModifyView Start");
			httpUriList = httpMapper.selectHttpUriModifyViewer(http);
			
		} catch (Exception e) {
			logger.error("httpConfigModifyView Err " + e);
		} 
		
		logger.info("httpConfigModifyView End");
		
		return httpUriList;
	}
	
	//HTTP URI 수정
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/httpUriModify"}, method=RequestMethod.POST)
	public ModelAndView httpUriModifyProcess (HttpServletRequest req, HttpServletResponse res,
												@RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) http.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Http URI Modify Start");
			
			httpMapper.uptHttpUri(http);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Http URI Modify Err " + e);
		}
		
		logger.info("Http URI Modify End");
		
		return new ModelAndView("protocol/http_list");
	}
	
	//HTTP URI 삭제
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/httpUriDelete"}, method=RequestMethod.POST)
	public ModelAndView httpUriDeleteProcess (HttpServletRequest req, HttpServletResponse res, 
											@RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) http.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Http URI Delete Start");
			
			httpMapper.delHttpUri(http);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Http URI Delete Err " + e);
		}
		
		logger.info("Http Config URI End");
		
		return new ModelAndView("protocol/http_list");
	}
		
	
	// http 동기화
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/httpSync"}, method=RequestMethod.POST)
	public ModelAndView httpSyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) http.get("msg");
		String strResult = "fail";
		String na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("mysql", "host"), "localhost").split(",")[0];
		String cds_ip = serverInfoMapper.selectCdsIp();
		//na pair mode 확인 0 : single, 1: pair
        int pairMode = userMapper.selNaPairMode();
		RpcUtil rpcUtil = new RpcUtil();
		HashMap<String, String> retRpc = rpcUtil.getRpcResult(ConstUtil.RPC_POLICY, na_ip);
		
		
		if(pairMode == ConstUtil.PAIR_MODE) { //pair
		
			if(retRpc == null) {
			 strResult = "ReloadPolicy config : fail";
			}
			else if ( retRpc.get("result").equals("ok") ){
				String naNreloadPolicy = SocketUtil.nasyncRequest(ConstUtil.CONN_IN_N_PORT,ConstUtil.RPC_POLICY, cds_ip, ConstUtil.CONNECT_FAIL_CNT0);
	               
	               if(!CommonUtil.isRequestSuccessful(naNreloadPolicy)) {
	            	   strResult = "ReloadPolicy config : fail";
	               }else {
	            	   strResult = "success";
	               }	
			}
			else {
			 strResult = "ReloadPolicy config : fail";
			}
		
		}else {
			if(retRpc == null) {
				 strResult = "ReloadPolicy config : fail";
				}
				else if ( retRpc.get("result").equals("ok") ){
				strResult = "success";
				}
				else {
				 strResult = "ReloadPolicy config : fail";
				}
		}
		msg +="/ "+strResult;
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
		JSONObject jsonObj = new JSONObject();
		jsonObj.put("result", strResult);
			
		PrintWriter out = res.getWriter(); 
		out.print(jsonObj.toJSONString());
		out.flush();
		out.close();	
		logger.info("Http Sync End");
		
		return new ModelAndView("protocol/http_list");
	}
	
	// excel export
	@RequestMapping(value={"/httpExcelExport"}, method=RequestMethod.POST)
	public ModelAndView httpExcelExport (HttpServletRequest req, HttpServletResponse res, 
										 @RequestBody Map<String, Object> http, HttpSession httpSession) throws Exception {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("Http 관리");

			for (int i=0;i<100;i++) { // 너비를 자동으로 맞춰줌 
				sheet.autoSizeColumn(i);
				sheet.setColumnWidth(i, (sheet.getColumnWidth(i))+1500 );
		    }

		    //기본 설정
			CellStyle cellStyle = workbook.createCellStyle();
			cellStyle.setAlignment(HorizontalAlignment.CENTER);
			cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
			cellStyle.setBorderTop(BorderStyle.THIN);
			cellStyle.setBorderBottom(BorderStyle.THIN);
			cellStyle.setBorderLeft(BorderStyle.THIN);
			cellStyle.setBorderRight(BorderStyle.THIN);
		    cellStyle.setWrapText(true);
		    
		    //타이틀 설정
		    XSSFCellStyle titleCellStyle = (XSSFCellStyle) workbook.createCellStyle();
		    titleCellStyle.setAlignment(HorizontalAlignment.CENTER);
		    titleCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		    titleCellStyle.setBorderTop(BorderStyle.THIN);
		    titleCellStyle.setBorderBottom(BorderStyle.THIN);
		    titleCellStyle.setBorderLeft(BorderStyle.THIN);
		    titleCellStyle.setBorderRight(BorderStyle.THIN);
		    titleCellStyle.setWrapText(true);
		    
		    //font 설정
		    XSSFFont font = (XSSFFont) workbook.createFont();
		    font.setFontName("맑은 고딕");
		    titleCellStyle.setFont(font);
		    titleCellStyle.setFillForegroundColor(new XSSFColor(new byte[] {(byte) 234,(byte) 234,(byte) 234}, null));
		    titleCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		    
		    sheet.setDisplayGridlines(false);

			// Column 너비 지정
			sheet.setColumnWidth(0, 5000); //Header 길이
			sheet.setColumnWidth(1, 3500); //Body 길이 위치
			
			//Row 생성
			Row row = sheet.createRow(0);

			Cell cell = row.createCell(0);
			cell.setCellValue("Header 길이");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(1);
			cell.setCellValue("Body");
			cell.setCellStyle(titleCellStyle);
			cell = row.createCell(2);
			cell.setCellStyle(titleCellStyle);
			cell = row.createCell(3);
			cell.setCellStyle(titleCellStyle);
			
			row = sheet.createRow(1);
			
			cell = row.createCell(0);
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(1);
			cell.setCellValue("길이 위치");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(2);
			cell.setCellValue("Type 위치");
			cell.setCellStyle(titleCellStyle);
			
			cell = row.createCell(3);
			cell.setCellValue("Type");
			cell.setCellStyle(titleCellStyle);
			
			sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 0));
			sheet.addMergedRegion(new CellRangeAddress(0, 0, 1, 3));

			int i = 1;
//			for (CvipFrameVO vo : listVO) {
				row = sheet.createRow(i+1);

//				Cell cell2 = row.createCell(0);
//				cell2.setCellValue(vo.getHeader_size());
//				cell2.setCellStyle(cellStyle);
//
//				cell2 = row.createCell(1);
//				cell2.setCellValue(vo.getLen_col_no());
//				cell2.setCellStyle(cellStyle);
//				
//				cell2 = row.createCell(2);
//				cell2.setCellValue(vo.getType_col_no());
//				cell2.setCellStyle(cellStyle);
//				
//				cell2 = row.createCell(3);
//				cell2.setCellValue(vo.getType_value());
//				cell2.setCellStyle(cellStyle);
				
//				i++;
//			}
			
//			File file = new File(filePath);
//			FileOutputStream fileOutput = new FileOutputStream(file);
//			workbook.write(fileOutput);
//			fileOutput.close();

			workbook.close();
		} catch(Exception ex) {
			ex.printStackTrace();
		}
		return new ModelAndView("protocol/http_list");
	}
}
