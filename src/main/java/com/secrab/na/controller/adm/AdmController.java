package com.secrab.na.controller.adm;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.AdmIpMapper;
import com.secrab.na.mapper.na.AdmMapper;
import com.secrab.na.mapper.na.AdmPolicyMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.FileView;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmIpVO;
import com.secrab.na.vo.AdmListVO;
import com.secrab.na.vo.AdmPolicyVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class AdmController {
	private static Logger logger = LoggerFactory.getLogger(AdmController.class);
	private final ElasticService elasticService;
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.AdmMapper")
	AdmMapper admMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.AdmPolicyMapper")
	AdmPolicyMapper admPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.AdmIpMapper")
	AdmIpMapper admIpMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/adm"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView admListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("admListInfo") AdmListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("admList Session ID Check Start");
			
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
				logger.info("admList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/adm");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("admList Start");
						
						mav.setViewName("adm/adm_list");
						
//						String admDate = vo.getSelectAdmDate();
//						
//						if(admDate != null && admDate != "") {
//							String admLogDateArr[] = admDate.split("-");
//							
//							vo.setFilterStartDate(admLogDateArr[0].trim());
//							vo.setFilterEndDate(admLogDateArr[1].trim());
//						}
						
						int nTotalCount = admMapper.selectAdmCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<AdmUserVO> admList =  admMapper.selectAdm(vo);
						vo.setAdmList(admList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						mav.addObject("admListInfo", vo);
						
						logger.info("admList End");
						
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
	
	@RequestMapping(value={"/adm"}, method= {RequestMethod.POST})
	public String admListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("admListInfo") AdmListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("admList Redirect Start");
		
		if(null != params) {
			vo = (AdmListVO) params.get("admListInfo");
		}
		
		redirectAttributes.addFlashAttribute("admListInfo", vo);
		
		String encdeSessionID = "";
		try {
			encdeSessionID = Pbkdf2PasswordEncoderUtil.encode(httpSession.getId());
			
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
		
		logger.info("admList Redirect End");
		
		return "redirect:/adm?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/admIdChk"}, method=RequestMethod.POST)
	public @ResponseBody int admIdChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm) throws Exception {
		int chkValue = 0;
		
		try {
			logger.info("admIdChk Start");
			
			chkValue = admMapper.chkAdmId(adm);
			
		} catch (Exception e) {
			logger.error("admIdChk Err " + e);
		} 
		
		logger.info("admIdChk End");
		
		return chkValue;
	}
	
	@RequestMapping(value={"/admLvNumChk"}, method=RequestMethod.POST)
	public @ResponseBody int admLvNumChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm) throws Exception {
		int chkValue = 0;
		
		try {
			logger.info("admLvNumChk Start");
			
			chkValue = admMapper.chkAdmLvNum(adm);
			
		} catch (Exception e) {
			logger.error("admLvNumChk Err " + e);
		} 
		
		logger.info("admLvNumChk End");
		
		return chkValue;
	}
	
	@RequestMapping(value={"/admIpList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> admIpListAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admIp) throws Exception {
		List<AdmIpVO> ipList = new ArrayList<AdmIpVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("admIpList Start");
			
			ipList = admIpMapper.selectAdmIpList(admIp);
			
			map.put("ipList", ipList);
			
		} catch (Exception e) {
			logger.error("admIpList Err " + e);
		}
		
		logger.info("admIpList End");
		
		return map;
	}
	
	@RequestMapping(value={"/admIpIdChk"}, method=RequestMethod.POST)
	public @ResponseBody int admIpIdChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm) throws Exception {
		int chkValue = 0;
		List<AdmIpVO> idList = new ArrayList<AdmIpVO>();

		try {
			logger.info("admIdChk Start");
			
			idList= admIpMapper.selectAdmIdChk(adm);
			
			for(int i=0; i<idList.size(); i++) {
				if(idList.get(i).getAdm_id().equals("") == false) {
					chkValue++;
				}
			}
		} catch (Exception e) {
			logger.error("admIdChk Err " + e);
		} 
		
		logger.info("admIdChk End");
		
		return chkValue;
	}
	
	@RequestMapping(value={"/admIpIdModifyChk"}, method=RequestMethod.POST)
	public @ResponseBody int admIpIdModifyChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm) throws Exception {
		int chkValue = 0;
		List<AdmIpVO> idList = new ArrayList<AdmIpVO>();

		try {
			logger.info("admIdChk Start");
			
			idList = admIpMapper.selectAdmIdIpModifyChk(adm);
			
			for(int i=0; i<idList.size(); i++) {
				if(idList.get(i).getAdm_id().equals("") == false) {
					chkValue++;
				}
			}
			
		} catch (Exception e) {
			logger.error("admIdChk Err " + e);
		} 
		
		logger.info("admIdChk End");
		
		return chkValue;
	}
	
	@RequestMapping(value={"/admRegist"}, method=RequestMethod.POST)
	public ModelAndView admRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg = (String) adm.get("msg");
		
		AdmUserVO vo = new AdmUserVO();
		AdmUserVO userLogVO = new AdmUserVO();
		String id = (String) adm.get("id");
		String pswd = (String) adm.get("pswd");
		
		String encdePswd = "";
		try {
			encdePswd = Pbkdf2PasswordEncoderUtil.encode(pswd);
			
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
		
		try {
			logger.info("Adm Insert Start");
			
			vo.setId(id);
			vo.setPswd(encdePswd);
			vo.setName((String) adm.get("name"));
			vo.setLevel((int) adm.get("level"));
			vo.setUse_yn((int) adm.get("use_yn"));
			vo.setIp((String) adm.get("ip"));
			vo.setDept((String) adm.get("dept"));
			vo.setHp((String) adm.get("hp"));
			vo.setTel((String) adm.get("tel"));
			vo.setMail((String) adm.get("mail"));
			
			userLogVO.setId2(id);
			userLogVO.setPswd(encdePswd);
			
			admMapper.insAdm(vo);
			//admMapper.uptAdmIp(vo);
			
			admMapper.uptAdmIp(vo);
			
			logMapper.insAdmPswdHistory(userLogVO);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Adm Insert Err " + e);
		}
		
		logger.info("Adm Insert End");
		
		return new ModelAndView("adm/adm_list");
	}

	@RequestMapping(value={"/admModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<AdmUserVO> admModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm) throws Exception {
		List<AdmUserVO> protocolVerList = new ArrayList<AdmUserVO>();
		
		try {
			logger.info("admModifyView Start");
			
			protocolVerList = admMapper.selectAdmModifyView(adm);
			
		} catch (Exception e) {
			logger.error("admModifyView Err " + e);
		} 
		
		logger.info("admModifyView End");
		
		return protocolVerList;
	}
	
	@RequestMapping(value={"/admModify"}, method=RequestMethod.POST)
	public ModelAndView admModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String strMsg = "";
		String msg = (String) adm.get("msg");
		
		AdmUserVO vo = new AdmUserVO();
		AdmUserVO userLogVO = new AdmUserVO();
		String id = (String) adm.get("id");
		String pswd = (String) adm.get("pswd");
		
		String encdePswd = "";
		try {
			encdePswd = Pbkdf2PasswordEncoderUtil.encode(pswd);
			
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
		
		JSONObject jsonObj = new JSONObject();
		
		try {
			logger.info("Adm Modify Start");
			
			vo.setId(id);
			vo.setPswd(encdePswd);
			vo.setName((String) adm.get("name"));
			vo.setLevel((int) adm.get("level"));
			vo.setUse_yn((int) adm.get("use_yn"));
			vo.setIp((String) adm.get("ip"));
			vo.setIp2((String) adm.get("ip2"));
			vo.setDept((String) adm.get("dept"));
			vo.setHp((String) adm.get("hp"));
			vo.setTel((String) adm.get("tel"));
			vo.setMail((String) adm.get("mail"));
			
			userLogVO.setId2(id);
			userLogVO.setPswd(encdePswd);
			
			AdmIpVO ipVO = new AdmIpVO();
			ipVO.setAdm_id((String)adm.get("id"));

			strResult = "success";
			
			//비밀번호 정책 가져오기
			List<AdmPolicyVO> admPolicyList = userMapper.selAdmPolicy(new AdmPolicyVO());
			Map<String, String> admPolicy = admPolicyList.stream().collect(Collectors.toMap(AdmPolicyVO::getPkey, AdmPolicyVO::getValue));
			vo.setAdm_history(Integer.parseInt(admPolicy.get("pswd_history")));
			boolean isValidPassword = false;
			
			//비밀번호 정책 설정이 0이 아닌경우에 체크한다.
			if (vo.getAdm_history() > 0) {
				//비밀번호 변경 이력 확인
				List<String> pswdHistoryList = logMapper.selAdminPswdHistoryChk(vo);
				for (String pswdHash : pswdHistoryList) {
					try {
						isValidPassword = Pbkdf2PasswordEncoderUtil.matches(pswd, pswdHash);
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
					if (isValidPassword) {
						 strResult = "-2";
						 break;
					}
				}
			}
			
			if ( strResult.equals("success")) {
				admMapper.uptAdm(vo);
				//admMapper.uptAdmIp(vo);
				
				//아이피당 아이디 하나로 규정이 변경되어 로직 삭제
				//int idCnt = admIpMapper.selectAdmIdCnt(ipVO);
				
				admMapper.uptAdmLvIp(vo);
				admMapper.uptAdmIp2(vo);
				
				logMapper.insAdmPswdHistory(userLogVO);
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			}
			
			jsonObj.put("result", strResult);
			jsonObj.put("msg", strMsg);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Adm Modify Err " + e);
		}
		
		logger.info("Adm Modify End");
		
		return new ModelAndView("adm/adm_list");
	}
	
	@RequestMapping(value={"/admModify2"}, method=RequestMethod.POST)
	public ModelAndView admModify2Process (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg = (String) adm.get("msg");
		
		AdmUserVO admVO = new AdmUserVO();
		admVO.setIp((String)adm.get("ip"));
		admVO.setIp2((String)adm.get("ip2"));
		admVO.setId((String)adm.get("id"));
		
		AdmIpVO ipVO = new AdmIpVO();
		ipVO.setAdm_id((String)adm.get("id"));
		
		try {
			logger.info("Adm Modify2 Start");
			admMapper.uptAdm2(adm);
			//admMapper.uptAdmIp(admVO);
			
			//아이피당 아이디 하나로 규정이 변경되어 로직 삭제
			//int idCnt = admIpMapper.selectAdmIdCnt(ipVO);
				
			admMapper.uptAdmLvIp(admVO);
			admMapper.uptAdmIp2(admVO);
			
			//admMapper.uptAdmIp2(admVO);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Adm Modify2 Err " + e);
		}
		
		logger.info("Adm Modify2 End");
		
		return new ModelAndView("adm/adm_list");
	}
	
	@RequestMapping(value={"/admDelete"}, method=RequestMethod.POST)
	public ModelAndView admDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg = (String) adm.get("msg");
		AdmUserVO admVO = new AdmUserVO();
		admVO.setId((String)adm.get("id"));
		
		try {
			logger.info("Adm Delete Start");
			
			admMapper.delAdm(adm);
			
			AdmIpVO ipVO = new AdmIpVO();
			ipVO.setIp((String)adm.get("ip"));
			
			int ipCnt = admIpMapper.selectAdmIpCnt2(ipVO);
			
			if(ipCnt > 1) {
				admMapper.delAdmIp(admVO);
			} else {
				admMapper.delAdmIp2(admVO);
			}
			
			//admMapper.delAdmIp(admVO);
			admMapper.delAdmIp2(admVO);
			logMapper.delAdmPswdHistory(admVO);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Adm Delete Err " + e);
		}
		
		logger.info("Adm Delete End");
		
		return new ModelAndView("adm/adm_list");
	}
	
	@RequestMapping(value={"/admInit"}, method=RequestMethod.POST)
	public ModelAndView admInitProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg = (String) adm.get("msg");
		AdmUserVO userLogVO = new AdmUserVO();
		
		try {
			logger.info("Adm Init Start");
			
			admMapper.initAdm(adm);
			
			userLogVO.setId((String) adm.get("id"));
			
			//패스워드 히스토리 기록
			logMapper.insInitAdmPswdHistory(userLogVO);
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Init", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Adm Init Err " + e);
		}
		
		logger.info("Adm Init End");
		
		return new ModelAndView("adm/adm_list");
	}
	
	@RequestMapping(value={"/admPswdChk"}, method=RequestMethod.POST)
	public ModelAndView admPswdChkProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> adm, HttpSession httpSession) throws Exception {
		AdmUserVO reqUser = new AdmUserVO();
		boolean isValidPassword = false;
		String id = (String) adm.get("id");
		String pswd = (String) adm.get("pswd");
		String strResult = "fail";
		
		try {
			logger.info("Adm Password Check Start");
			
			reqUser.setId(id);
			
			String mpswd = userMapper.selAdmin2(reqUser);
			
			//매칭되는 password 없을 시 예외처리
			if(mpswd != null) {
				try {
					isValidPassword = Pbkdf2PasswordEncoderUtil.matches(pswd, mpswd);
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
			} 
			
			if(isValidPassword != false) {
				strResult = "success";
			}
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Adm Password Check Err " + e);
		}
		
		logger.info("Adm Password Check End");
		
		return new ModelAndView("adm/adm_list");
	}
	
	@RequestMapping(value = "/admExcel", method = RequestMethod.POST)
	public ModelAndView admLogExcelProcess(HttpServletRequest request, HttpServletResponse response, AdmListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("adm/adm_list");

//		String admDate = vo.getSelectAdmDate();
//		
//		if(admDate != null && admDate != "") {
//			String admDateArr[] = admDate.split("-");
//			
//			vo.setFilterStartDate(admDateArr[0].trim());
//			vo.setFilterEndDate(admDateArr[1].trim());
//		}

		List<AdmUserVO> admList = admMapper.selectAdmExcel(vo);
		
		try {
			String realName = "adm.xls";
			SaveExcel(admList, realName);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "adm.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setAdmList(admList);
		mav.addObject("admListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<AdmUserVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("관리자");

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
			sheet.setColumnWidth(0, 5000); //id
			sheet.setColumnWidth(1, 5000); //성명
			sheet.setColumnWidth(2, 5000); //hp
			sheet.setColumnWidth(3, 3500); //권한
			sheet.setColumnWidth(4, 7000); //부서
			sheet.setColumnWidth(5, 10000); //이메일
			sheet.setColumnWidth(6, 3500); //사용여부
			sheet.setColumnWidth(7, 7000); //ip
			sheet.setColumnWidth(8, 4000); //로그인실패횟수
			sheet.setColumnWidth(9, 7000); //등록일시
			sheet.setColumnWidth(10, 7000); //수정일시
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "ID", "성명", "HP", "권한", "부서", "이메일", "사용여부", "IP", "로그인 실패 횟수", "등록일시", "수정일시"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (AdmUserVO vo : listVO) {
				row = sheet.createRow(i+1);

				Cell cell = row.createCell(0);
				cell.setCellValue(vo.getId());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(1);
				cell.setCellValue(vo.getName());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(2);
				cell.setCellValue(vo.getHp());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(3);
				if (vo.getLevel() == 1 ) {
		        	cell.setCellValue("Lv1");
		        } else if (vo.getLevel() == 2 ) {
		        	cell.setCellValue("Lv2");
		        } else if (vo.getLevel() == 9 ) {
		        	cell.setCellValue("엔지니어");
		        } else {
		        	cell.setCellValue(vo.getLevel());
		        }
				cell.setCellStyle(cellStyle);

				cell = row.createCell(4);
				cell.setCellValue(vo.getDept());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(5);
				cell.setCellValue(vo.getMail());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(6);
				if (vo.getUse_yn() == 1 ) {
		        	cell.setCellValue("사용");
		        } else {
		        	cell.setCellValue("미사용");
		        }
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(7);
				cell.setCellValue(vo.getIp());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(8);
				cell.setCellValue(vo.getFail_cnt());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(9);
				cell.setCellValue(vo.getIns_date());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(10);
				cell.setCellValue(vo.getUpd_date());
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
}
