package com.secrab.na.controller.policy;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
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
import com.secrab.na.mapper.na.FilterSrcMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.PolicyMapper;
import com.secrab.na.mapper.na.ProtocolVerMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.SvrPolicyMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.FileView;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.FilterSrcVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.NaIpMacListVO;
import com.secrab.na.vo.PolicyConfigVO;
import com.secrab.na.vo.PolicyListVO;
import com.secrab.na.vo.PolicyVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.ReturnVO;
import com.secrab.na.vo.SvrPolicyListVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class PolicyController {
	private static Logger logger = LoggerFactory.getLogger(PolicyController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.PolicyMapper")
	PolicyMapper policyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolVerMapper")
	ProtocolVerMapper protocolVerMapper;
	
	@Resource(name="com.secrab.na.mapper.na.FilterSrcMapper")
	FilterSrcMapper filterSrcMapper;
	
	@Resource(name="com.secrab.na.mapper.na.SvrPolicyMapper")
	SvrPolicyMapper svrPolicyMapper;
	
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
	
	@RequestMapping(value={"/policy"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView policyListView (HttpServletRequest req, HttpServletResponse res, 
													  @ModelAttribute("policyListInfo") PolicyListVO vo, 
													  @ModelAttribute("svrPolicyListInfo") SvrPolicyListVO svrPolicyVO,
													  @ModelAttribute("NaIpMacListInfo") NaIpMacListVO naIpMacVO, 
													  HttpSession httpSession) throws Exception {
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
			logger.info("policyList Session ID Check Start");
			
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
				logger.info("policyList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/policy");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("policyList Start");
						
						mav.setViewName("policy/policy_list");
						
						int nTotalCount = policyMapper.selectPolicyCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<PolicyVO> policyList =  policyMapper.selectPolicy(vo);
						List<CodeVO> protocolCodeList = codeMapper.selectPolicyCode();
						
						vo.setPolicyList(policyList);
						vo.setProtocolCodeList(protocolCodeList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						logger.info("svrPolicyList Start");
						
						int svrPolicyTotalCount = svrPolicyMapper.selectSvrPolicyCnt(svrPolicyVO);
						int svrPolicyTotalPages = (svrPolicyTotalCount % svrPolicyVO.getSvrListCount()) > 0 ? (svrPolicyTotalCount / svrPolicyVO.getSvrListCount()) + 1 : (svrPolicyTotalCount / svrPolicyVO.getSvrListCount());
						
						if ( svrPolicyTotalPages < svrPolicyVO.getSvrPages() ) {
							svrPolicyVO.setSvrPage(1);
						}
						
						// 현재 페이지 시작점
						svrPolicyVO.setSvrPageIndex((svrPolicyVO.getSvrPage() - 1) * svrPolicyVO.getSvrListCount());
						
						List<PolicyConfigVO> svrPolicyList =  svrPolicyMapper.selectSvrPolicy(svrPolicyVO);
						svrPolicyVO.setSvrPolicyList(svrPolicyList);
						svrPolicyVO.setSvrCount(svrPolicyTotalCount);
						svrPolicyVO.setSvrPages(svrPolicyTotalPages);
						
						logger.info("naIpMacList Start");
						int naIpMacTotalCount = filterSrcMapper.selectFilterSrcCnt(naIpMacVO);
						int naIpMacTotalPages = (svrPolicyTotalCount % naIpMacVO.getNaIpMacListCount()) > 0 ? (naIpMacTotalCount / naIpMacVO.getNaIpMacListCount()) + 1 : (naIpMacTotalCount / naIpMacVO.getNaIpMacListCount());
						
						if ( naIpMacTotalPages < naIpMacVO.getPages() ) {
							naIpMacVO.setNaIpMacPage(1);
						}
						else {
							naIpMacVO.setNaIpMacPage(naIpMacTotalPages);
						}
						
						// 현재 페이지 시작점
						naIpMacVO.setPageIndex((naIpMacVO.getNaIpMacPage() - 1) * naIpMacVO.getNaIpMacListCount());
						List<FilterSrcVO> naIpMacList =  filterSrcMapper.selectFilterSrc(naIpMacVO);
						naIpMacVO.setNaIpMacList(naIpMacList);
						naIpMacVO.setCount(naIpMacTotalCount);
						
						logger.info("NaIpMacList End");
						mav.addObject("naIpMacListInfo", naIpMacVO);
						
						mav.addObject("svrPolicyListInfo", svrPolicyVO);
						logger.info("svrPolicyList End");
						
						mav.addObject("policyListInfo", vo);
						logger.info("policyList End");
						
						req.getSession().setAttribute("tabId","napolicy");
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
	
	@RequestMapping(value={"/policy"}, method= {RequestMethod.POST})
	public String policyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("policyListInfo") PolicyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("policyList Redirect Start");
		
		if(null != params) {
			vo = (PolicyListVO) params.get("policyListInfo");
		}
		
		redirectAttributes.addFlashAttribute("policyListInfo", vo);
		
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
		
		logger.info("policyList Redirect End");
		
		return "redirect:/policy?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/policyProtocolList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> policyProtocolList (HttpServletRequest req, HttpServletResponse res) throws Exception {
		List<CodeVO> policyProtocolList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("policyProtocolList Start");
			
			policyProtocolList = codeMapper.selectPolicyCode();
			
			map.put("policyProtocolList", policyProtocolList);

		} catch (Exception e) {
			logger.error("policyProtocolList Err " + e);
			map.put("msg", e.getMessage());
		}
		logger.info("policyProtocolList End");
		
		return map;
	}
	
	@RequestMapping(value={"/policyProtocolVerList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy) throws Exception {
		List<ProtocolVersionVO> protocolVerList = new ArrayList<ProtocolVersionVO>();
		List<CodeVO> policyProtocolList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("policyProtocolVerList Start");
			
			protocolVerList = protocolVerMapper.selectCvipProtocolVer(policy);
			policyProtocolList = codeMapper.selectPolicyCode();
			
			map.put("protocolVerList", protocolVerList);
			map.put("policyProtocolList", policyProtocolList);
			
		} catch (Exception e) {
			logger.error("policyProtocolVerList Err " + e);
		}
		
		logger.info("policyProtocolVerList End");
		
		return map;
	}
	
	@RequestMapping(value={"/policyRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyRegistProcess (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("Policy Insert Start");
			policyMapper.insPolicy(policy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Policy Insert Err " + e);
			retMap.put("msg", e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("Policy Insert End");
		
		return retMap;
	}
	
	@RequestMapping(value={"/policyModifyView"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> policyModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policyNo) throws Exception {
		List<PolicyVO> policyList = new ArrayList<PolicyVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("policyModifyView Start");
			
			policyList = policyMapper.selectPolicyModifyView(policyNo);
			map.put("policyList", policyList);
			
		} catch (Exception e) {
			logger.error("policyModifyView Err " + e);
		} 
		
		logger.info("policyModifyView End");
		
		return map;
	}
	
	@RequestMapping(value={"/policyModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyModifyProcess (HttpServletRequest req, HttpServletResponse res, 
											 @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("Policy Modify Start");
			policyMapper.uptPolicy(policy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Policy Modify Err " + e);
			retMap.put("msg", e.getMessage());
		}
		
		logger.info("Policy Modify End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	@RequestMapping(value={"/policyDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		int policyNo = (int) policy.get("policy_no");
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("Policy Delete Start");
			//상세 정책 삭제
			svrPolicyMapper.delSvrPolicy2(policyNo);
			policyMapper.delPolicy(policy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Policy Delete Err " + e);
			retMap.put("msg", e.getMessage());
		}
		
		logger.info("Policy Delete End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	@RequestMapping(value={"/policyDemand"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyDemandProcess (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("Policy Demand Start");

			policyMapper.demandPolicy(policy);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Demand", msg));
			
			strResult = "success";
		} catch (Exception e) {
			logger.error("Policy Demand Err " + e);
			retMap.put("msg", e.getMessage());
		}
		
		logger.info("Policy Demand End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	@RequestMapping(value={"/policySync"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policySyncProcess (HttpServletRequest req, HttpServletResponse res, 
																@RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
			String cds_ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
			
			logger.info("Policy Sync Start Mode("+userVO.getNa_pairmode()+")");
			String reloadPolicy = SocketUtil.nasyncRequest(1022,ConstUtil.RPC_POLICY, na_ip, ConstUtil.CONNECT_FAIL_CNT0);
			if(!CommonUtil.isRequestSuccessful(reloadPolicy)) {
				 strResult = "ReloadPolicy config : fail (H)";
			}else {
	               if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE ) {
	            	   reloadPolicy = SocketUtil.nasyncRequest(1033,ConstUtil.RPC_POLICY, cds_ip, ConstUtil.CONNECT_FAIL_CNT0);
	            	   if(!CommonUtil.isRequestSuccessful(reloadPolicy)) {
	            		   strResult = "ReloadPolicy config : fail (N)";
	            	   }
	            	   else {
		            	   strResult = "success";
	            	   }
	               }
	               else {
	            	   strResult = "success";
	               }
	        }
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
		} catch (Exception e) {
			logger.error("Policy Sync Err " + e);
			retMap.put("msg", e.getMessage());
		}
		
		logger.info("Policy Sync End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	@RequestMapping(value={"/policyDetailsRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyDetailsRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();

		try {
			logger.info("Policy Details Insert Start");
			policyMapper.insPolicy(policy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Policy Details Insert Err " + e);
			retMap.put("msg", e.getMessage());
		}
		
		logger.info("Policy Details Insert End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	@RequestMapping(value = "/policyExcel", method = RequestMethod.POST)
	public ModelAndView policyExcelProcess(HttpServletRequest request, HttpServletResponse response, PolicyListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("policy/policy_list");

		List<PolicyVO> policyList = policyMapper.selectPolicyExcel(vo);
		
		try {
			String realName = "policy.xls";
			SaveExcel(policyList, realName);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "policy.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setPolicyList(policyList);
		mav.addObject("policyListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<PolicyVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("정책 관리");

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
			sheet.setColumnWidth(0, 3500); //서비스 번호
			sheet.setColumnWidth(1, 3500); //방향
			sheet.setColumnWidth(2, 3500); //요청 상태
			sheet.setColumnWidth(3, 3500); //기동 상태
			sheet.setColumnWidth(4, 3500); //사용 여부
			sheet.setColumnWidth(5, 7000); //정책명
			sheet.setColumnWidth(6, 4000); //반입
			sheet.setColumnWidth(7, 4000); //반출
			sheet.setColumnWidth(8, 9000); //Source IP
			sheet.setColumnWidth(9, 7000); //Bind IP
			sheet.setColumnWidth(10, 4000); //Bind PORT
			sheet.setColumnWidth(11, 9000); //Destination IP
			sheet.setColumnWidth(12, 4000); //Destination PORT
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "서비스 번호", "방향", "요청 상태", "기동 상태", "사용 여부", "정책명", "반입", "반출", "출발지 IP", "Bind IP", "Bind PORT", "목적지 IP", "목적지 PORT"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (PolicyVO vo : listVO) {
				row = sheet.createRow(i+1);

				Cell cell = row.createCell(0);
				cell.setCellValue(vo.getPolicy_no());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(1);
				if (vo.getDirect() == 1 ) {
					cell.setCellValue("H>N");
		        } else {
		        	cell.setCellValue("N>H");
		        }
				cell.setCellStyle(cellStyle);

				cell = row.createCell(2);
				if (vo.getDemand() == 1 ) {
		        	cell.setCellValue("기동요청");
		        } else {
		        	cell.setCellValue("정지요청");
		        }
				cell.setCellStyle(cellStyle);

				cell = row.createCell(3);
				if (vo.getStatus() == 1 ) {
		        	cell.setCellValue("기동");
		        } else {
		        	cell.setCellValue("정지");
		        }
				cell.setCellStyle(cellStyle);

				cell = row.createCell(4);
				if (vo.getUse_yn() == 1 ) {
		        	cell.setCellValue("사용");
		        } else {
		        	cell.setCellValue("미사용");
		        }
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(5);
				cell.setCellValue(vo.getName());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(6);
				if (vo.getFlow_in() == 1 ) {
		        	cell.setCellValue("Accpet");
		        } else if (vo.getFlow_in() == 2 ) {
		        	cell.setCellValue("Block");
		        } else {
		        	cell.setCellValue(vo.getFlow_in_ver());
		        }
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(7);
				if (vo.getFlow_out() == 1 ) {
		        	cell.setCellValue("Accpet");
		        } else if (vo.getFlow_out() == 2 ) {
		        	cell.setCellValue("Block");
		        } else {
		        	cell.setCellValue(vo.getFlow_out_ver());
		        }
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(8);
				cell.setCellValue(vo.getS_ip());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(9);
				cell.setCellValue(vo.getB_ip());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(10);
				cell.setCellValue(vo.getB_port());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(11);
				cell.setCellValue(vo.getD_ip());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(12);
				cell.setCellValue(vo.getD_port());
				cell.setCellStyle(cellStyle);
				
				i++;
			}

			File file = new File(filePath);
			FileOutputStream fileOutput = new FileOutputStream(file);
			workbook.write(fileOutput);
			fileOutput.close();

			workbook.close();
		} catch(Exception ex) {
			ex.printStackTrace();
		}
	}
	
	public String getResult(String response) {
        try {
        	JSONParser jsonParser = new JSONParser();
            JSONObject inJsonObject = (JSONObject) jsonParser.parse(response);
            return inJsonObject.get("result").toString();
        } catch (ParseException e) {
            e.printStackTrace();
            return "error";
        }
    }
}
