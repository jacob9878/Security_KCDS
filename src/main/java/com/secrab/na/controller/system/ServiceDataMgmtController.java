package com.secrab.na.controller.system;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.common.CommonService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmLogListVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.RetuenVO;
import com.secrab.na.vo.ServiceDataMgmtListVO;
import com.secrab.na.vo.ServiceDataMgmtVO;


@Controller
public class ServiceDataMgmtController {
	private static Logger logger = LoggerFactory.getLogger(ServiceDataMgmtController.class);
	//private static String LOG_FILE = "D:\\SOYEONBAEK\\log-setup.txt";
	private static String LOG_FILE = "/opt/secrab/log-setup.txt";
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@SuppressWarnings("null")
	@RequestMapping(value={"/serviceDataMgmt"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView serviceDataMgmtView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("serviceDataMgmtListInfo") ServiceDataMgmtListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("serviceDataMgmt Session ID Check Start");
			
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
				logger.info("serviceDataMgmt Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/serviceDataMgmt");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("serviceDataMgmt Start");
						
						mav.setViewName("system/service_data_mgmt_list");
						
						List<ServiceDataMgmtVO> serviceDataMgmtList = new ArrayList<ServiceDataMgmtVO>();
						
						ServiceDataMgmtVO dataVO = new ServiceDataMgmtVO();
						
						String ip = proxyConfigMapper.selectProxyConfigValue("cds_ip");
						AdmUserVO info = CommonService.getInProxyVersion(ip);
						AdmUserVO ninfo = CommonService.getOutProxyVersion(ip);
						
						dataVO.setService_name("백신 버전 정보");
						dataVO.setService_info(info.getVaccine()); 
						serviceDataMgmtList.add(dataVO);
						
						ServiceDataMgmtVO dataVO2 = new ServiceDataMgmtVO();
						dataVO2.setService_name("백신 업데이트 정보");
						dataVO2.setService_info(info.getVaccine_db()); 
						serviceDataMgmtList.add(dataVO2);
						
						ServiceDataMgmtVO dataVO3 = new ServiceDataMgmtVO();
						dataVO3.setService_name("SCM H 버전 정보");
						dataVO3.setService_info(info.getScm_h_ver()); 
						serviceDataMgmtList.add(dataVO3);
						
						ServiceDataMgmtVO dataVO4 = new ServiceDataMgmtVO();
						dataVO4.setService_name("SCM N 버전 정보");
						dataVO4.setService_info(ninfo.getScm_n_ver()); 
						serviceDataMgmtList.add(dataVO4);
						
						int nTotalCount = serviceDataMgmtList.size();
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						vo.setServiceDataMgmtList(serviceDataMgmtList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						mav.addObject("serviceDataMgmtListInfo", vo);
						
						logger.info("serviceDataMgmt End");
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
	
	@RequestMapping(value={"/serviceDataMgmt"}, method= {RequestMethod.POST})
	public String admLogListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("serviceDataMgmtListInfo") ServiceDataMgmtListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("serviceDataMgmt Redirect Start");
		
		if(null != params) {
			vo = (ServiceDataMgmtListVO) params.get("serviceDataMgmtListInfo");
		}
		
		redirectAttributes.addFlashAttribute("serviceDataMgmtListInfo", vo);
		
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
		
		logger.info("serviceDataMgmt Redirect End");
		
		return "redirect:/serviceDataMgmt?"+encdeSessionID;
	}
}
