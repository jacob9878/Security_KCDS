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

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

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
import com.secrab.na.mapper.cds.ProxyMapper;
import com.secrab.na.vo.ConfigProxyVO;
import com.secrab.na.vo.ProxyListVO;
import com.secrab.na.vo.RetuenVO;
import com.zaxxer.hikari.HikariDataSource;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.LogMapper;
import com.secrab.na.mapper.MenuMapper;
import com.secrab.na.mapper.ProxyConfigMapper;
import com.secrab.na.mapper.UserMapper;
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
import com.secrab.na.vo.MenuVO;


@Controller
public class ProxyController {
	private static Logger logger = LoggerFactory.getLogger(ProxyController.class);
	private static String os = System.getProperty("os.name").toLowerCase();
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
	@Resource(name = "cdsDatasource")
	private HikariDataSource cdsDatasource;
	
	@Resource(name="com.secrab.na.mapper.cds.ProxyMapper")
	ProxyMapper proxyMapper;
	
	@Resource(name="com.secrab.na.mapper.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.cds.CdsCodeMapper")
	CdsCodeMapper cdsCodeMapper;
	
	@Resource(name="com.secrab.na.mapper.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/proxy"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView proxyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("proxyListInfo") ProxyListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("proxyList Session ID Check Start");
			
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
				logger.info("proxyList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/proxy");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("proxyList Start");
						
						mav.setViewName("policy/proxy_list");
						
						//DB Conn Test
						try (Connection connection = cdsDatasource.getConnection()) {
							int nTotalCount = proxyMapper.selectProxyCnt(vo);
							int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
							
							if ( nTotalPages < vo.getPage() ) {
								vo.setPage(1);
							}
							
							// 현재 페이지 시작점
							vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
							
							List<ConfigProxyVO> proxyList = proxyMapper.selectProxy(vo);
							vo.setProxyList(proxyList);
							vo.setCount(nTotalCount);
							vo.setPages(nTotalPages);
						} catch (Exception e) {
							vo.setErrCode(500);
						}
						
						mav.addObject("proxyListInfo", vo);
						logger.info("proxyList End");
					} else {
						mav.setViewName("error/405");
					}
				} else {
					if(sessionChk.equals("duplicate")) {
						//사용자 세션 삭제
				    	userMapper.delAdmSession(userVO2.getId());
				    	
				    	RetuenVO retVO = new RetuenVO();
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
	
	@RequestMapping(value={"/proxy"}, method= {RequestMethod.POST})
	public String proxyIpListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("proxyListInfo") ProxyListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("proxyList Redirect Start");
		
		if(null != params) {
			vo = (ProxyListVO) params.get("proxyListInfo");
		}
		
		redirectAttributes.addFlashAttribute("proxyListInfo", vo);
		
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
		
		logger.info("proxyList Redirect End");
		
		return "redirect:/proxy?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/proxyCodeList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res) throws Exception {
		List<CodeVO> logMaskList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("proxyCodeList Start");
			
			logMaskList = cdsCodeMapper.selectProxyCodeList("LOG_MASK");
			
			map.put("logMaskList", logMaskList);
			
		} catch (Exception e) {
			logger.error("proxyCodeList Err " + e);
		}
		
		logger.info("proxyCodeList End");
		
		return map;
	}
	
	@RequestMapping(value={"/proxyRegist"}, method=RequestMethod.POST)
	public ModelAndView proxyRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> proxy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) proxy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Proxy Insert Start");
			
			proxyMapper.insProxy(proxy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Proxy Insert Err " + e);
		}
		
		logger.info("Proxy Insert End");
		
		return new ModelAndView("policy/ipmac_list");
	}
	
	@RequestMapping(value={"/proxyModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<ConfigProxyVO> proxyModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> proxy) throws Exception {
		List<ConfigProxyVO> proxyList = new ArrayList<ConfigProxyVO>();
		
		try {
			logger.info("proxyModifyView Start");
			
			proxyList = proxyMapper.selectProxyModifyView(proxy);
			
		} catch (Exception e) {
			logger.error("proxyModifyView Err " + e);
		} 
		
		logger.info("proxyModifyView End");
		
		return proxyList;
	}
	
	@RequestMapping(value={"/proxyModify"}, method=RequestMethod.POST)
	public ModelAndView proxyModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> proxy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) proxy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Proxy Modify Start");
			
			proxyMapper.uptProxy(proxy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Proxy Modify Err " + e);
		}
		
		logger.info("Proxy Modify End");
		
		return new ModelAndView("policy/proxy_list");
	}
	
	@RequestMapping(value={"/proxyDelete"}, method=RequestMethod.POST)
	public ModelAndView proxyDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> proxy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) proxy.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Proxy Delete Start");
			
			proxyMapper.delProxy(proxy);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Proxy Delete Err " + e);
		}
		
		logger.info("Proxy Delete End");
		
		return new ModelAndView("policy/proxy_list");
	}
	
	@RequestMapping(value={"/proxySync"}, method=RequestMethod.POST)
	public ModelAndView proxySyncProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> proxy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) proxy.get("msg");
		String strResult = "fail";
		String outResult = "fail";
		
		try {
			logger.info("Proxy Sync Start");
			
			if (os.contains("win")) { 
				strResult = "conn_fail";
				outResult = "conn_fail";
			} else {
				String ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
				
				String in = SocketUtil.syncRequest(1022, "db refresh config_proxy\n", ip);
				String out = SocketUtil.syncRequest(1023, "db refresh config_proxy\n", ip);
				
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
			logger.error("Proxy Sync Err " + e);
		}
		
		logger.info("Proxy Sync End");
		
		return new ModelAndView("policy/proxy_list");
	}
	
	@RequestMapping(value = "/proxyExcel", method = RequestMethod.POST)
	public ModelAndView proxyExcelProcess(HttpServletRequest request, HttpServletResponse response, ProxyListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("policy/proxy_list");

		List<ConfigProxyVO> proxyList = proxyMapper.selectProxyExcel(vo);
		
		try {
			String realName = "proxy.xls";
			SaveExcel(proxyList, realName);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "proxy.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setProxyList(proxyList);
		mav.addObject("proxyListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<ConfigProxyVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("Proxy 설정");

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
			sheet.setColumnWidth(0, 3500); //방향
			sheet.setColumnWidth(1, 7000); //IP
			sheet.setColumnWidth(2, 3500); //사용여부
			sheet.setColumnWidth(3, 7000); //등록일시
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "방향", "IP", "사용여부", "등록일시"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (ConfigProxyVO vo : listVO) {
				row = sheet.createRow(i+1);

//				Cell cell = row.createCell(0);
//				if (vo.getDirect() == 1 ) {
//					cell.setCellValue("체계->연동");
//		        } else if (vo.getDirect() == 2 ) {
//		        	cell.setCellValue("연동->체계");
//		        } else {
//		        	cell.setCellValue(vo.getDirect());
//		        }
//				cell.setCellStyle(cellStyle);
//
//				cell = row.createCell(1);
//				cell.setCellValue(vo.getIp());
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(2);
//				if (vo.getUse_yn() == 1 ) {
//		        	cell.setCellValue("사용");
//		        } else {
//		        	cell.setCellValue("미사용");
//		        }
//				cell.setCellStyle(cellStyle);
//				
//				cell = row.createCell(3);
//				cell.setCellValue(vo.getIns_date());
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
