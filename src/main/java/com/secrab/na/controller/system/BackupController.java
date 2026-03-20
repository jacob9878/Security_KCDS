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
	private static final Logger logger = LoggerFactory.getLogger(BackupController.class);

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

	@RequestMapping(value = {"/dbbackup"}, method = RequestMethod.GET)
	public @ResponseBody ModelAndView backupListView(HttpServletRequest req, HttpServletResponse res,
	                                                 @ModelAttribute("dbBackupManagementListInfo") DbBackupManagementListVO vo,
	                                                 HttpSession httpSession) {
		ModelAndView mav        = new ModelAndView();
		String       sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		String       refererURL = req.getHeader("referer");

		// referer 없으면 403
		if (refererURL == null || refererURL.isEmpty()) {
			mav.setViewName("error/405");
			return mav;
		}

		String[] urlStr = refererURL.split("\\?");
		// referer에 sessionId 파라미터(?) 가 없으면 403
		if (urlStr.length < 2) {
			mav.setViewName("error/405");
			return mav;
		}

		AdmUserVO userVO2  = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String    sessonIp = userVO2.getIp();

		logger.info("dbBackupManagementList Session ID Check Start");

		List<AdmSessionVO> sessionList = null;
		try {
			sessionList = userMapper.selAdmSessionIp(sessonIp);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (sessionList == null || sessionList.isEmpty()) {
			mav.setViewName("error/405");
			return mav;
		}

		boolean isValidSessionID = false;
		try {
			isValidSessionID = Pbkdf2PasswordEncoderUtil.matches(sessionList.get(0).getAdm_session_id(), urlStr[1]);
		} catch (Exception e) {
			logger.error("Pbkdf2PasswordEncoder Could not create hash", e);
			try {
				elasticUtils.insertElsLogs(ElasticLogVO.builder()
					.indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1)
					.type(ConstUtil.GENERAL).code(0)
					.message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
			} catch (IOException ioe) {
				logger.error("insertElsLogs failed", ioe);
			}
		}

		if (!isValidSessionID) {
			mav.setViewName("error/405");
			return mav;
		}

		logger.info("dbBackupManagementList Session ID Check End");

		if (!sessionChk.equals("OK")) {
			if (sessionChk.equals("duplicate")) {
				try {
					userMapper.delAdmSession(userVO2.getId());
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				ReturnVO retVO = new ReturnVO();
				SessionConfig.removeSession(req.getSession().getId());
				retVO.setError(MsgUtil.getCodeMsg("LO021"));
				req.getSession().setAttribute("ret", retVO);
				try {
					logMapper.insAdmActionLog(new AdmActionLogVO(
						userVO2.getId(), userVO2.getIp(), "Logout", MsgUtil.getCodeMsg("LO021")));
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				req.getSession().removeAttribute("user");
				mav.setViewName("login/duplicate");
			} else {
				mav.setViewName(sessionChk);
			}
			return mav;
		}

		// 세션 OK — 권한 체크
		AdmUserVO userVO  = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		MenuVO    menuVO  = new MenuVO();
		menuVO.setUrl("/dbbackup");
		int menuLevel = 0;
		try {
			menuLevel = menuMapper.chkUserAuth(menuVO);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		if (!((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999)) {
			mav.setViewName("error/405");
			return mav;
		}

		logger.info("backupList Start");
		mav.setViewName("system/dbbackup_list");

		// 날짜 기본값 (null 또는 빈 값이면 최근 7일)
		String bakDate = vo.getSelectBackupDate();
		if (bakDate == null || bakDate.isEmpty()) {
			LocalDate         today     = LocalDate.now();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
			bakDate = today.minusDays(7).format(formatter) + " 00:00:00"
			        + " - "
			        + today.format(formatter)              + " 23:59:59";
		}

		String[] bakDateArr  = bakDate.split("-");
		String   startDate   = bakDateArr[0].trim();
		String   endDate     = bakDateArr[1].trim();

		vo.setSearchStartDate(
			startDate.substring(0,4) + "-" + startDate.substring(4,6) + "-"
			+ startDate.substring(6,8) + " " + startDate.substring(9,17) + ".000");
		vo.setSearchEndDate(
			endDate.substring(0,4) + "-" + endDate.substring(4,6) + "-"
			+ endDate.substring(6,8) + " " + endDate.substring(9,17) + ".999");
		vo.setSelectBackupDate(bakDate);

		// 페이징
		int dTotalCount = 0;
		try {
			dTotalCount = dbBackupMapper.selectDbBackupCnt(vo);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		int dTotalPages = (dTotalCount % vo.getListCount()) > 0
		                ? (dTotalCount / vo.getListCount()) + 1
		                : (dTotalCount / vo.getListCount());

		if (dTotalPages < vo.getPage()) vo.setPage(1);
		vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());

		List<DbBackupManagementVO> dbBackupList = null;
		try {
			dbBackupList = dbBackupMapper.selectDbBackupList(vo);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		vo.setDbBackupManagementList(dbBackupList);
		vo.setCount(dTotalCount);
		vo.setPages(dTotalPages);

		logger.info("backupList result: {}", dbBackupList);
		return mav;
	}

	@RequestMapping(value = {"/dbbackup"}, method = RequestMethod.POST)
	public String backupListView(HttpServletRequest req, HttpServletResponse res,
	                             @ModelAttribute("dbBackupManagementListInfo") DbBackupManagementListVO vo,
	                             Map<String, Object> params, RedirectAttributes redirectAttributes,
	                             HttpSession httpSession) {
		logger.info("dbBackupManagementList Redirect Start");

		if (params != null) {
			vo = (DbBackupManagementListVO) params.get("dbBackupManagementListInfo");
		}
		redirectAttributes.addFlashAttribute("dbBackupManagementListInfo", vo);

		String encdeSessionID = "";
		try {
			encdeSessionID = Pbkdf2PasswordEncoderUtil.encode(httpSession.getId());
		} catch (Exception e) {
			logger.error("Pbkdf2PasswordEncoder Could not create hash", e);
			try {
				elasticUtils.insertElsLogs(ElasticLogVO.builder()
					.indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1)
					.type(ConstUtil.GENERAL).code(0)
					.message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
			} catch (IOException ioe) {
				logger.error("insertElsLogs failed", ioe);
			}
		}

		logger.info("dbBackupManagementList Redirect End");
		return "redirect:/dbbackup?" + encdeSessionID;
	}

	@RequestMapping(value = {"showTable"}, method = RequestMethod.POST)
	public @ResponseBody Map<String, Object> dbBackupShowTables(@RequestBody Map<String, Object> serverTypeInfo) {
		Map<String, Object> retMap     = new HashMap<>();
		String serverType = String.valueOf(serverTypeInfo.get("serverType"));
		String result = "fail";

		try {
			if (serverType.equals(Integer.toString(ConstUtil.CDS))) {
				retMap.put("tables", cdsDbBackupMapper.showCdsTables());
			} else {
				retMap.put("tables", dbBackupMapper.showNaTables());
			}
			result = "success";
		} catch (Exception e) {
			logger.error("dbBackupShowTables failed. serverType={}", serverType, e);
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
	        HttpSession httpSession) {

		Map<String, String> retMap    = new HashMap<>();
		String strResult = "fail";

		String sourceIP    = CommonUtil.getIp(req);
		AdmUserVO userVO   = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String serverType  = String.valueOf(db_backup.get("server_type"));
		String msg         = String.valueOf(db_backup.getOrDefault("msg", ""));

		Object naTablesObj  = db_backup.get("naTables");
		Object cdsTablesObj = db_backup.get("cdsTables");
		List<String> naTables  = (naTablesObj  instanceof List) ? (List<String>) naTablesObj  : List.of();
		List<String> cdsTables = (cdsTablesObj instanceof List) ? (List<String>) cdsTablesObj : List.of();

		// serverType 검증 — 컨트롤러에서 단 한 번만 수행
		BackupUtil.BackupTarget target;
		try {
			target = BackupUtil.BackupTarget.from(serverType);
		} catch (IllegalArgumentException e) {
			logger.error("Invalid server_type: {}", serverType, e);
			retMap.put("result", strResult);
			retMap.put("msg", MsgUtil.getCodeMsg("AL017"));
			return retMap;
		}

		try {
			if (target == BackupUtil.BackupTarget.ALL) {
				// ALL인 경우 CDS, NA를 반복문으로 각각 한 번씩 호출
				for (BackupUtil.BackupTarget t : target.expand()) {
					List<String> tables = (t == BackupUtil.BackupTarget.CDS) ? cdsTables : naTables;
					BackupUtil.BackupResult r = backupUtil.backupPolicy(t, tables);
					if (!"success".equals(r.result)) {
						retMap.put("result", "fail");
						retMap.put("msg", MsgUtil.getCodeMsg("AL017"));
						return retMap;
					}
				}
				strResult = "success";
			} else {
				List<String> tables = (target == BackupUtil.BackupTarget.CDS) ? cdsTables : naTables;
				BackupUtil.BackupResult r = backupUtil.backupPolicy(target, tables);
				strResult = r.result;
			}
		} catch (Exception e) {
			logger.error("dbBackupProcess failed", e);
			retMap.put("result", strResult);
			retMap.put("msg", MsgUtil.getCodeMsg("AL017"));
			return retMap;
		}

		try {
			logMapper.insAdmActionLog(
				new AdmActionLogVO(userVO.getId(), sourceIP, msg, MsgUtil.getCodeMsg("TX271") + " " + strResult));
		} catch (Exception e) {
			logger.error("insAdmActionLog failed", e);
		}

		logger.info("dbBackupProcess End");
		retMap.put("result", strResult);
		return retMap;
	}

	@RequestMapping(value = {"/dbRestoreProcess"}, method = RequestMethod.POST)
	public @ResponseBody Map<String, String> restoreProcess(
	        HttpServletRequest req,
	        HttpServletResponse res,
	        @RequestBody Map<String, Object> payload,
	        HttpSession httpSession) {

		Map<String, String> retMap    = new HashMap<>();
		String strResult = "fail";

		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = String.valueOf(payload.getOrDefault("msg", ""));

		// idx 파싱 — NumberFormatException 방어
		int idx;
		try {
			idx = Integer.parseInt(String.valueOf(payload.get("idx")));
		} catch (NumberFormatException e) {
			logger.error("Invalid idx value: {}", payload.get("idx"), e);
			retMap.put("result", strResult);
			retMap.put("msg", MsgUtil.getCodeMsg("AL017"));
			return retMap;
		}

		try {
			// 복구 프로세스 실행(파라미터 : 사용자가 선택한 idx)
			BackupUtil.RestoreResult rr = backupUtil.restoreByIdx(idx);
			strResult = rr.result;
			retMap.put("result", strResult);

			if (!"success".equals(rr.result)) {
				retMap.put("msg", rr.msg);
			}

			logMapper.insAdmActionLog(
				new AdmActionLogVO(userVO.getId(), sourceIP, msg, MsgUtil.getCodeMsg("TX274") + " "+ rr.result));

		} catch (Exception e) {
			logger.error("dbRestoreProcess failed", e);
			retMap.put("result", strResult);
			retMap.put("msg", MsgUtil.getCodeMsg("AL017"));
		}

		logger.info("dbRestoreProcess End");
		return retMap;
	}
}
