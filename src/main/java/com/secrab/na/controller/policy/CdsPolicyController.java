package com.secrab.na.controller.policy;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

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

import com.secrab.na.mapper.cds.CdsCodeMapper;
import com.secrab.na.mapper.cds.CdsPolicyMapper;
import com.secrab.na.mapper.cds.IpmacMapper;
import com.secrab.na.mapper.cds.ProxyMapper;
import com.secrab.na.mapper.na.FilterIpMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.vo.CdsPolicyListVO;
import com.secrab.na.vo.CdsPolicyVO;
import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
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
import com.secrab.na.vo.ConfigProxyVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.IpmacListVO;
import com.secrab.na.vo.IpmacVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ProxyListVO;
import com.secrab.na.vo.ReturnVO;


@Controller
@RequiredArgsConstructor
public class CdsPolicyController {
	private static Logger logger = LoggerFactory.getLogger(CdsPolicyController.class);
	private static String os = System.getProperty("os.name").toLowerCase();
	private final ElasticService elasticService;
	
	@Autowired                              
	UserSessionChk userSessionChk;
	
	@Autowired
	@Resource(name = "cdsDatasource")
	private DataSource cdsDatasource;
	
	@Autowired
	private CdsPolicyMapper cdsPolicyMapper;
	
	@Autowired
	private ProxyMapper proxyMapper;
	
	@Autowired
	private IpmacMapper ipmacMapper;
	
	@Autowired
	private CdsCodeMapper cdsCodeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.FilterIpMapper")
	FilterIpMapper filterIpMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/cdsPolicy"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView policyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("cdsPolicyListInfo") CdsPolicyListVO vo, @ModelAttribute("proxyListInfo") ProxyListVO proxyVO, @ModelAttribute("ipmacListInfo") IpmacListVO ipmacVO, HttpSession httpSession) throws Exception {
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
			logger.info("CDS policyList Session ID Check Start");
			
			List<AdmSessionVO> sessionList = userMapper.selAdmSessionIp(sessonIp);
			String sessionId = sessionList.get(0).getAdm_session_id();
			
			boolean isValidSessionID = false;
			try {
				isValidSessionID = Pbkdf2PasswordEncoderUtil.matches(sessionId, urlStr[1]);
			} catch (Exception e) {
				try {
					elasticService.insertElsLogs(ConstUtil.ES_SYSTEM, ConstUtil.NA, 
							ElasticLogVO.builder().level(ConstUtil.ERROR).node(1).location(ConstUtil.LOC_H)
							.type(ConstUtil.GENERAL).message("Pbkdf2PasswordEncoder Could not create hash")
							.module("kcds_web").build());
				} catch (IOException ioe) {
					logger.error(ioe.getMessage());
				}
			}
			
			if(isValidSessionID == false) {
				mav.setViewName("error/405");
			} else {
				logger.info("CDS policyList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/cdsPolicy");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("CDS policyList Start");
						
						mav.setViewName("policy/cds_policy_list");
						
						//DB Conn Test
						try (Connection connection = cdsDatasource.getConnection()) {
							int nTotalCount = cdsPolicyMapper.selectPolicyCnt(vo);
							
							int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
							
							if ( nTotalPages < vo.getPage() ) {
								vo.setPage(1);
							}
							
							//정책 페이지 시작점
							vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
							
							List<CdsPolicyVO> cdsPolicyList =  cdsPolicyMapper.selectPolicy(vo);
							List<CodeVO> srcProtocolList = cdsCodeMapper.selectSrcProtocolList("SRC_PROTOCOL");
							List<CodeVO> srcOptionsList = cdsCodeMapper.selectPolicyCodeList("SRC_OPTIONS");
							List<CodeVO> dstProtocolList = cdsCodeMapper.selectSrcProtocolList("DST_PROTOCOL");
							List<CodeVO> dstOptionsList = cdsCodeMapper.selectPolicyCodeList("DST_OPTIONS");
							List<CodeVO> logMaskList = cdsCodeMapper.selectPolicyCodeList("LOG_MASK");
							
							vo.setCdsPolicyList(cdsPolicyList);
							vo.setSrcProtocolList(srcProtocolList);
							vo.setSrcOptionsList(srcOptionsList);
							vo.setDstProtocolList(dstProtocolList);
							vo.setDstOptionsList(dstOptionsList);
							vo.setLogMaskList(logMaskList);
							vo.setCount(nTotalCount);
							vo.setPages(nTotalPages);
							
							logger.info("proxyList Start");
							
							int proxyTotalCount = proxyMapper.selectProxyCnt(proxyVO);
							int proxyTotalPages = (proxyTotalCount%vo.getListCount()) > 0 ? (proxyTotalCount/vo.getListCount()) + 1 : (proxyTotalCount/vo.getListCount());
							
							if ( proxyTotalPages < proxyVO.getProxyPage() ) {
								proxyVO.setProxyPage(1);
							}
							
							//Proxy 페이지 시작점
							proxyVO.setProxyPageIndex((proxyVO.getProxyPage() - 1) * proxyVO.getProxyListCount());
							
							List<ConfigProxyVO> proxyList = proxyMapper.selectProxy(proxyVO);
							proxyVO.setProxyList(proxyList);
							proxyVO.setProxyCount(proxyTotalCount);
							proxyVO.setProxyPages(proxyTotalPages);
							
							logger.info("ipmacList Start");
							
							int ipmacTotalCount = ipmacMapper.selectIpmacCnt(ipmacVO);
							int ipmacTotalPages = (ipmacTotalCount%vo.getListCount()) > 0 ? (ipmacTotalCount/vo.getListCount()) + 1 : (ipmacTotalCount/vo.getListCount());
							
							if ( ipmacTotalPages < ipmacVO.getIpmacPages() ) {
								ipmacVO.setIpmacPage(1);
							}
							
							//ipmac 페이지 시작점
							ipmacVO.setIpmacPageIndex((ipmacVO.getIpmacPage() - 1) * ipmacVO.getIpmacListCount());
							
							List<IpmacVO> ipmacList =  ipmacMapper.selectIpmac(ipmacVO);
							ipmacVO.setIpmacList(ipmacList);
							ipmacVO.setIpmacCount(ipmacTotalCount);
							ipmacVO.setIpmacPages(ipmacTotalPages);
							
							connection.close();
						}  catch (Exception e) {
							vo.setErrCode(500);
						}
						
						mav.addObject("ipmacListInfo", ipmacVO);
						logger.info("ipmacList End");
						
						mav.addObject("proxyListInfo", proxyVO);
						logger.info("proxyList End");
						
						mav.addObject("cdsPolicyListInfo", vo);
						logger.info("CDS policyList End");
						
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
	
	@RequestMapping(value={"/cdsPolicy"}, method= {RequestMethod.POST})
	public String policyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("cdsPolicyListInfo") CdsPolicyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("CDS policyList Redirect Start");
		
		if(null != params) {
			vo = (CdsPolicyListVO) params.get("cdsPolicyListInfo");
		}
		
		redirectAttributes.addFlashAttribute("cdsPolicyListInfo", vo);
		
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
		
		logger.info("CDS policyList Redirect End");
		
		return "redirect:/cdsPolicy?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/cdsPolicyCodeList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res) throws Exception {
		List<CodeVO> srcProtocolList = new ArrayList<CodeVO>();
		List<CodeVO> srcOptionsList = new ArrayList<CodeVO>();
		List<CodeVO> dstProtocolList = new ArrayList<CodeVO>();
		List<CodeVO> dstOptionsList = new ArrayList<CodeVO>();
		List<CodeVO> logMaskList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("CDS policyCodeList Start");
			
			srcProtocolList = cdsCodeMapper.selectSrcProtocolList("SRC_PROTOCOL");
			srcOptionsList = cdsCodeMapper.selectPolicyCodeList("SRC_OPTIONS");
			dstProtocolList = cdsCodeMapper.selectSrcProtocolList("DST_PROTOCOL");
			dstOptionsList = cdsCodeMapper.selectPolicyCodeList("DST_OPTIONS");
			logMaskList = cdsCodeMapper.selectPolicyCodeList("LOG_MASK");
			
			map.put("srcProtocolList", srcProtocolList);
			map.put("srcOptionsList", srcOptionsList);
			map.put("dstProtocolList", dstProtocolList);
			map.put("dstOptionsList", dstOptionsList);
			map.put("logMaskList", logMaskList);
			
		} catch (Exception e) {
			logger.error("CDS policyCodeList Err " + e);
		}
		
		logger.info("CDS policyCodeList End");
		
		return map;
	}
	
	@RequestMapping(value={"/cdsPolicyRegist"}, method=RequestMethod.POST)
	public ModelAndView policyRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("CDS Policy Insert Start");
			
			cdsPolicyMapper.insPolicy(policy);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("CDS Policy Insert Err " + e);
		}
		
		logger.info("CDS Policy Insert End");
		
		return new ModelAndView("policy/cds_policy_list");
	}
	
	@RequestMapping(value={"/cdsPolicyModifyView"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> cdsPolicyModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policyNo) throws Exception {
		List<CdsPolicyVO> cdsPolicyList = new ArrayList<CdsPolicyVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("cdsPolicyModifyView Start");
			
			cdsPolicyList = cdsPolicyMapper.selectPolicyModifyView(policyNo);
			
			map.put("cdsPolicyList", cdsPolicyList);
			
		} catch (Exception e) {
			logger.error("cdsPolicyModifyView Err " + e);
		} 
		
		logger.info("cdsPolicyModifyView End");
		
		return map;
	}
	
	@RequestMapping(value={"/cdsPolicyModify"}, method=RequestMethod.POST)
	public ModelAndView cdsPolicyModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("CDS Policy Modify Start");

			cdsPolicyMapper.uptPolicy(policy);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("CDS Policy Modify Err " + e);
		}
		
		logger.info("Policy Modify End");
		
		return new ModelAndView("policy/cds_policy_list");
	}
	
	@RequestMapping(value={"/cdsPolicyDelete"}, method=RequestMethod.POST)
	public ModelAndView policyDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("CDS Policy Delete Start");
			
			cdsPolicyMapper.delPolicy(policy);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("CDS Policy Delete Err " + e);
		}
		
		logger.info("CDS Policy Delete End");
		
		return new ModelAndView("policy/cds_policy_list");
	}
	
	@RequestMapping(value={"/cdsPolicySync"}, method=RequestMethod.POST)
	public ModelAndView policySyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> proxy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) proxy.get("msg");
		String strResult = "fail";
		String outResult = "fail";
		
		try {
			logger.info("CDS Policy Sync Start");
			
			if (os.contains("win")) { 
				strResult = "conn_fail";
				outResult = "conn_fail";
			} else {
				String ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;;
				
				String in = SocketUtil.syncRequest(1022, "db refresh policy\n", ip);
				String out = SocketUtil.syncRequest(1023, "db refresh policy\n", ip);
				
				JSONParser jsonParser = new JSONParser();
				JSONObject inJsonObject = (JSONObject) jsonParser.parse(in);
				JSONObject outJsonObject = (JSONObject) jsonParser.parse(out);
				
				strResult = inJsonObject.get("result").toString();
				outResult = outJsonObject.get("result").toString();
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			jsonObj.put("outResult", outResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("CDS Policy Sync Err " + e);
		}
		
		logger.info("CDS Policy Sync End");
		
		return new ModelAndView("policy/cds_policy_list");
	}
	
	@RequestMapping(value = "/cdsPolicyExcel", method = RequestMethod.POST)
	public ModelAndView admLogExcelProcess(HttpServletRequest request, HttpServletResponse response, CdsPolicyListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("policy/cds_policy_list");

		List<CdsPolicyVO> policyList = cdsPolicyMapper.selectPolicyExcel(vo);
		
		try {
			String realName = "cdsPolicy.xls";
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

		vo.setCdsPolicyList(policyList);
		mav.addObject("cdsPolicyListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<CdsPolicyVO> listVO, String filePath) {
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
			sheet.setColumnWidth(8, 7000); //Bind IP
			sheet.setColumnWidth(9, 4000); //Bind PORT
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "서비스 번호", "방향", "요청 상태", "기동 상태", "사용 여부", "정책명", "반입", "반출", "Bind IP", "Bind PORT"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (CdsPolicyVO vo : listVO) {
				row = sheet.createRow(i+1);

//				Cell cell = row.createCell(0);
//				cell.setCellValue(vo.getPolicy_no());
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(1);
//				if (vo.getDirect() == 1 ) {
//					cell.setCellValue("체계->연동");
//		        } else {
//		        	cell.setCellValue("연동->체계");
//		        }
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(2);
//				if (vo.getDemand() == 1 ) {
//		        	cell.setCellValue("기동요청");
//		        } else {
//		        	cell.setCellValue("정지요청");
//		        }
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(3);
//				if (vo.getStatus() == 1 ) {
//		        	cell.setCellValue("기동");
//		        } else {
//		        	cell.setCellValue("정지");
//		        }
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(4);
//				if (vo.getUse_yn() == 1 ) {
//		        	cell.setCellValue("사용");
//		        } else {
//		        	cell.setCellValue("미사용");
//		        }
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(5);
//				cell.setCellValue(vo.getName());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(6);
//				if (vo.getFlow_in() == 1 ) {
//		        	cell.setCellValue("ByPass");
//		        } else if (vo.getFlow_in() == 2 ) {
//		        	cell.setCellValue("Block");
//		        } else {
//		        	cell.setCellValue(vo.getFlow_in_ver());
//		        }
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(7);
//				if (vo.getFlow_out() == 1 ) {
//		        	cell.setCellValue("ByPass");
//		        } else if (vo.getFlow_out() == 2 ) {
//		        	cell.setCellValue("Block");
//		        } else {
//		        	cell.setCellValue(vo.getFlow_out_ver());
//		        }
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(8);
//				cell.setCellValue(vo.getB_ip());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(9);
//				cell.setCellValue(vo.getB_port());
//				cell.setCellStyle(cellStyle);
				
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
}
