package com.secrab.na.controller.system;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.cds.CdsDbBackupMapper;
import com.secrab.na.mapper.na.DbBackupMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.BackupUtil;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.DbBackupManagementListVO;
import com.secrab.na.vo.DbBackupManagementVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class BackupController {
	private static Logger logger = LoggerFactory.getLogger(BackupController.class);
	
	@Autowired
	private BackupUtil backupUtil;

	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.DbBackupMapper")
	DbBackupMapper dbBackupMapper;
	
	@Resource(name="com.secrab.na.mapper.cds.CdsDbBackupMapper")
	CdsDbBackupMapper cdsDbBackupMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@RequestMapping(value={"/dbbackup"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView backupListView (HttpServletRequest req, HttpServletResponse res, 
													@ModelAttribute("dbBackupManagementListInfo") DbBackupManagementListVO vo, 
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
			logger.info("dbBackupManagementList Session ID Check Start");
			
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
				logger.info("dbBackupManagementList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/dbbackup");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("backupList Start");
						
						mav.setViewName("system/dbbackup_list");
						
						String bakDate = vo.getSelectBackupDate();
						if ( bakDate == null ) {
							LocalDate today = LocalDate.now();
							DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
							bakDate = today.minusDays(7).format(formatter)+" 00:00:00"+" - "+today.format(formatter)+" 23:59:59";
						}
						if(bakDate != null && bakDate != "") {
							String bakDateArr[] = bakDate.split("-");
							String startDate = bakDateArr[0].trim();
							String endDate = bakDateArr[1].trim();
							
							String startfullDate = startDate.substring(0, 4)+"-"+startDate.substring(4, 6)+"-"+startDate.substring(6, 8)+" "+startDate.substring(9,17)+".000";
							String endfullDate = endDate.substring(0, 4)+"-"+endDate.substring(4, 6)+"-"+endDate.substring(6, 8)+" "+endDate.substring(9,17)+".999";
							
							vo.setSearchStartDate(startfullDate);
							vo.setSearchEndDate(endfullDate);
						}
						
						vo.setSelectBackupDate(bakDate);
						
						
						//dbbackup_list start
						int dTotalCount = dbBackupMapper.selectDbBackupCnt(vo);
						
						int dTotalPages = (dTotalCount%vo.getListCount()) > 0 ?(dTotalCount/vo.getListCount()) + 1 : (dTotalCount/vo.getListCount());
						
						if(dTotalPages < vo.getPage()) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<DbBackupManagementVO> dbBackupList = dbBackupMapper.selectDbBackupList(vo);
						vo.setDbBackupManagementList(dbBackupList);
						vo.setCount(dTotalCount);
						vo.setPages(dTotalPages);
						
						logger.info(dbBackupList.toString());
						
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
	
	@RequestMapping(value={"/dbbackup"}, method= {RequestMethod.POST})
	public String backupListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("dbBackupManagementListInfo") DbBackupManagementListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("dbBackupManagementList Redirect Start");
		
		if(null != params) {
			vo = (DbBackupManagementListVO) params.get("dbBackupManagementListInfo");
		}
		
		redirectAttributes.addFlashAttribute("dbBackupManagementListInfo", vo);
		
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
		
		logger.info("dbBackupManagementList Redirect End");
		
		return "redirect:/dbbackup?"+encdeSessionID;
	}
	
	@RequestMapping(value = {"showTable"}, method = RequestMethod.POST)
	public @ResponseBody Map<String, Object> dbBackupShowTables( @RequestBody Map<String, Object> serverTypeInfo){
		Map<String, Object> retMap = new HashMap<>();
	    String serverType = String.valueOf(serverTypeInfo.get("serverType"));
	    String result = "fail";
	    try {
	    	// 백업을 할 서버 타겟
	    	if ( serverType.equals( Integer.toString(ConstUtil.CDS))) {
	    		retMap.put("tables", cdsDbBackupMapper.showCdsTables());
	    		result = "success";	    	}
	    	else {
	    		retMap.put("tables", dbBackupMapper.showNaTables());
	    		result = "success";
	    	}
	    }
	    catch (Exception e) {
	    	e.printStackTrace();
	    	logger.error(e.getMessage());
	    	retMap.put("msg", e.getMessage());
		}
	    retMap.put("result", result);
        return retMap;
	}
	
	@RequestMapping(value = {"/dbBackupProcess"}, method = RequestMethod.POST)
	public @ResponseBody Map<String, String> dbBackupProcess(
	        HttpServletRequest req,
	        HttpServletResponse res,
	        @RequestBody Map<String, Object> db_backup,
	        HttpSession httpSession
	) throws Exception {

	    String sourceIP = CommonUtil.getIp(req);
	    AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);

	    // "1"=CDS, "2"=NA "0"=ALL
	    String serverType = String.valueOf(db_backup.get("server_type"));
	    String msg = String.valueOf(db_backup.getOrDefault("msg", ""));
	    String dbPassword = String.valueOf(db_backup.get("pswd"));

	    Object naTablesObj = db_backup.get("naTables");
	    Object cdsTablesObj = db_backup.get("cdsTables");
	    @SuppressWarnings("unchecked")
	    List<String> naTables = (naTablesObj instanceof List) ? (List<String>) naTablesObj : List.of();
	    @SuppressWarnings("unchecked")
	    List<String> cdsTables = (cdsTablesObj instanceof List) ? (List<String>) cdsTablesObj : List.of();

	    Map<String, String> retMap = new HashMap<>();
	    String strResult = "fail";

	    
	    // 백업을 할 서버 타겟(해당 서버의 ip, 서버 종류(NA인지 CDS인지 ALL인지), 여기선 선택한 서버의 타겟을 codeMsg로 불러와 실패, 성공 여부를 관리자 이력 로그에 남기기위함.)
	    BackupUtil.BackupTarget target = BackupUtil.BackupTarget.from(serverType);

	    try {
			BackupUtil.BackupResult r = backupUtil.backupPolicy(serverType, dbPassword, naTables, cdsTables);
		    strResult = r.result;

	        retMap.put("result", strResult);

	    } catch (Exception e) { 
	    	logger.error("dbBackupProcess Err", e);
	    	retMap.put("result", strResult);
	    	retMap.put("msg", MsgUtil.getCodeMsg("AL017"));
	    	return retMap;
	    
	    }

	    logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "DbBackup_" + target.codeMsg, msg));
	    retMap.put("result", strResult);

	    logger.info("dbBackupProcess End");
	    return retMap;
	}

	
	@RequestMapping(value = {"/dbRestoreProcess"}, method = RequestMethod.POST)
	public @ResponseBody Map<String, String> restoreProcess(
	        HttpServletRequest req,
	        HttpServletResponse res,
	        @RequestBody Map<String, Object> payload,
	        HttpSession httpSession
	) throws Exception {

	    String sourceIP = CommonUtil.getIp(req);
	    AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);

	    String msg = String.valueOf(payload.getOrDefault("msg", ""));
	    String dbPassword = String.valueOf(payload.get("pswd"));
	    int idx = Integer.parseInt(String.valueOf(payload.get("idx")));
	    String strResult = "fail";

	    Map<String, String> retMap = new HashMap<>();

	    try {
	        BackupUtil.RestoreResult rr = backupUtil.restoreByIdx(idx, dbPassword);
	        strResult = rr.result;
	        
	        retMap.put("result", strResult);
	        if (!"success".equals(rr.result)) {
	            retMap.put("msg", rr.msg);
	        }

	        logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "DbRestore_" + rr.result, msg));

	    } catch (Exception e) {
	        logger.error("dbRestoreProcess Err", e);

	        retMap.put("result", strResult);
	        retMap.put("msg", "Restore failed.");
	    }

	    logger.info("dbRestoreProcess End");
	    return retMap;
	}
	
}
