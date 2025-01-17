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
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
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
import com.secrab.na.mapper.na.KmtfMapper;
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
import com.secrab.na.vo.KmtfListVO;
import com.secrab.na.vo.KmtfVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.PolicyListVO;
import com.secrab.na.vo.ProtocolListVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class KmtfController {
	private static Logger logger = LoggerFactory.getLogger(KmtfController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
	private CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.PolicyMapper")
	PolicyMapper policyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.KmtfMapper")
	KmtfMapper kmtfMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolVerMapper")
	ProtocolVerMapper protocolVerMapper;

	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/kmtf"}, method = {RequestMethod.GET})
	public @ResponseBody ModelAndView kmtfListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("kmtfListInfo")KmtfListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("kmtfList Session Id Check Start");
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
				logger.info("kmtfList Session Id Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/kmtf");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("kmtfList Start");
						
						mav.setViewName("protocol/kmtf_list");
						
//						int version_idx = vo.getVersion_idx();
//						ProtocolListVO protocol_vo = new ProtocolListVO();
//						protocol_vo.setVersion_idx(version_idx);
//						vo.setProtocol_version(protocolVerMapper.selectPolicyProtocolVerName(protocol_vo));
						
						// kmtf list 갯수
						int nTotalCount = kmtfMapper.selectKmtfCnt(vo); 
						
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<KmtfVO> kmtfList = kmtfMapper.selectKmtfList(vo);
						
						vo.setKmtfList(kmtfList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						mav.addObject("kmtfListInfo", vo);
						logger.info("kmtfList END !!");
					}
				}
			}
			
		}else {
			mav.setViewName("error/405");
		}
		
		return mav;
	}
	
	@RequestMapping(value={"/kmtf"}, method= {RequestMethod.POST})
	public String kmtfListView(HttpServletRequest req, HttpServletResponse res, @ModelAttribute("kmtfListInfo") KmtfListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession)throws Exception {
		logger.info("kmtfList Redirect Start");
		
		if(null != params) {
			vo = (KmtfListVO) params.get("kmtfListInfo");			
		}
		redirectAttributes.addFlashAttribute("kmtfListInfo", vo);
		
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
		
		logger.info("kmtfList Redirect End");
		
		return "redirect:/kmtf?"+encdeSessionID;
	}
	
	//KMTF 프로토콜 버전 선택 Select Box
	@RequestMapping(value= {"kmtfProtocolVerSelectList"}, method = {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectProtocolAjaxView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> kmtf) throws Exception {
		List<ProtocolVersionVO> protocolVerSelectList = new ArrayList<ProtocolVersionVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("kmtfProtocolVerSelectList Start");
			
			protocolVerSelectList = protocolVerMapper.selectCvipProtocolVer(kmtf);
			
			map.put("protocolVerSelectList", protocolVerSelectList);

		} catch (Exception e) {
			logger.error("kmtfProtocolVerSelectList Err " + e);
		}
		
		logger.info("kmtfProtocolVerSelectList End");
		
		return map;
	}
	
	@RequestMapping(value={"/kmtfCodeList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res) throws Exception{
		List<CodeVO> curdList = new ArrayList<CodeVO>();
		List<CodeVO> versionList = new ArrayList<CodeVO>();
		List<CodeVO> modeList = new ArrayList<CodeVO>();
		List<CodeVO> sendTimeList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("KMTF codeList Start");
			curdList = codeMapper.selectKmtfCurdList("KMTF_CURD");
			versionList = codeMapper.selectKmtfVersionList("KMTF_VERSION");
			modeList = codeMapper.selectKmtfModeList("KMTF_MODE");
			sendTimeList = codeMapper.selectKmtfSendTimeList("KMTF_SENDTIME");
			
			map.put("curdList", curdList);
			map.put("versionList", versionList);
			map.put("sendTimeList", sendTimeList);
			map.put("modeList", modeList);
		} catch(Exception e) {
			logger.error("KMTF codeList Err : " + e);
		}
		
		logger.info("KMTF CodeList End");
		return map;
	}
	
	@RequestMapping(value= {"/kmtfRegist"}, method= {RequestMethod.POST})
	public ModelAndView kmtfRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> kmtf, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) kmtf.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("KMTF Insert Start");
			
			kmtfMapper.insKmtf(kmtf);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "KmtfIns", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		}catch (Exception e) {
			logger.error("KMTF Insert Err " + e);
		}
		
		logger.info("KMTF Insert End");
		return new ModelAndView("protocol/kmtf_list");
	}
	
	@RequestMapping(value= {"/kmtfModifyView"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> kmtfModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> kmtfIdx) throws Exception {
		List<KmtfVO> kmtfInfo = new ArrayList<KmtfVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("kmtfModifyView Start");
			
			kmtfInfo = kmtfMapper.selectKmtfModifyView(kmtfIdx);
			
			map.put("kmtfData", kmtfInfo);
			
		}catch (Exception e) {
			logger.error("kmtfModifyView Err " + e);
		} 
		
		logger.info("kmtfModifyView End");
		
		return map;
	}
	
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/kmtfModify"}, method=RequestMethod.POST)
	public ModelAndView kmtpModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> kmtf, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) kmtf.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("KMTF Modify Start");

			kmtfMapper.uptKmtf(kmtf);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("KMTF Modify Err " + e);
		}
		
		logger.info("KMTF Modify End");
		
		return new ModelAndView("protocol/kmtf_list");
	}
	
	// KMTF 삭제
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/kmtfDelete"}, method=RequestMethod.POST)
	public ModelAndView kmtfDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> kmtf, HttpSession httpSession) throws Exception{
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) kmtf.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Kmtf Delete Start");
			
			logger.info("kmtf : " + kmtf.toString());
			
			kmtfMapper.delKmtf(kmtf);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Kmtf Delete Err " + e);
		}
		
		logger.info("Kmtf Delete End");
		
		return new ModelAndView("protocol/kmtf_list");	
	}	
	
	@RequestMapping(value={"/kmtfSync"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> kmtfSyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> kmtf, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) kmtf.get("msg");
		String strResult = "fail";
		
		Map<String, Object> parameter = new HashMap<>();
		try {
			logger.info("kmtf Sync Start");
			
			//na pair mode 확인 0 : single, 1: pair
            int pairMode = userMapper.selNaPairMode();
			
			String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
			
			String cds_ip = serverInfoMapper.selectCdsIp();
					
			if(pairMode == ConstUtil.PAIR_MODE) { //pair
				String naHreloadPolicy = SocketUtil.nasyncRequest(1022,ConstUtil.RPC_POLICY, na_ip, ConstUtil.CONNECT_FAIL_CNT0);
				if(!CommonUtil.isRequestSuccessful(naHreloadPolicy)) {
					 strResult = "ReloadPolicy config : fail";
				}else {
		           
		               String naNreloadPolicy = SocketUtil.nasyncRequest(1033,ConstUtil.RPC_POLICY, cds_ip, ConstUtil.CONNECT_FAIL_CNT0);
		               
		               if(!CommonUtil.isRequestSuccessful(naNreloadPolicy)) {
		            	   strResult = "ReloadPolicy config : fail";
		               }else {
		            	   strResult = "success";
		               }
		        }
			}else { //single
				String reloadPolicy = SocketUtil.nasyncRequest(1022,ConstUtil.RPC_POLICY, na_ip, ConstUtil.CONNECT_FAIL_CNT0);
				
				if(!CommonUtil.isRequestSuccessful(reloadPolicy)) {
					 strResult = "ReloadPolicy config : fail";
				}else {
		               strResult = "success";
		        }
			}
			
			
			//parameter.put("event", "na_proxy2");
			
			//policyMapper.insTableSync(parameter);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
			
		}catch (Exception e) {
			logger.error("kmtf Sync Err " + e);
			parameter.put("result", strResult);
			logger.info("kmtf Sync End");
		
		}
		parameter.put("result", strResult);
		
		return parameter;
	}
}
