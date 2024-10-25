package com.secrab.na.controller.adm;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.AdmMapper;
import com.secrab.na.mapper.na.AdmPolicyMapper;
import com.secrab.na.mapper.na.AdmZtCdsMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.GotpUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmPolicyVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.AdmZtCdsListVO;
import com.secrab.na.vo.AdmZtCdsVO;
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
public class AdmZtCdsController {
	private static Logger logger = LoggerFactory.getLogger(AdmZtCdsController.class);
	private final ElasticService elasticService;
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.AdmMapper")
	AdmMapper admMapper;
	
	@Resource(name="com.secrab.na.mapper.na.AdmZtCdsMapper")
	AdmZtCdsMapper admZtCdsMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.AdmPolicyMapper")
	AdmPolicyMapper admPolicyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	/**
	 * 단말 사용자 조회
	 * @param req
	 * @param res
	 * @param vo
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/admZtCds"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView admZtCdsListView (HttpServletRequest req, HttpServletResponse res, 
														@ModelAttribute("admZtCdsListInfo") AdmZtCdsListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("admZtCdsList Session ID Check Start");
			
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
				logger.info("admZtCdsList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/admZtCds");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("admZtCdsList Start");
						
						mav.setViewName("adm/adm_zt_cds_list");
						
						int nTotalCount = admZtCdsMapper.selectZtUserCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<AdmZtCdsVO> admZtCdsList =  admZtCdsMapper.selectZtUser(vo);
						vo.setAdmZtCdsList(admZtCdsList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						mav.addObject("admZtCdsListInfo", vo);
						
						logger.info("admZtCdsList End");
						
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
	
	/**
	 * 단말 사용자 관리 조회
	 * @param req
	 * @param res
	 * @param vo
	 * @param params
	 * @param redirectAttributes
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/admZtCds"}, method= {RequestMethod.POST})
	public String admZtCdsListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("admZtCdsListInfo") AdmZtCdsListVO vo, Map<String, Object> params, 
								RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("admZtCdsList Redirect Start");
		
		if(null != params) {
			vo = (AdmZtCdsListVO) params.get("admZtCdsListInfo");
		}
		
		redirectAttributes.addFlashAttribute("admZtCdsListInfo", vo);
		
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
		
		logger.info("admZtCdsListInfo Redirect End");
		
		return "redirect:/admZtCds?"+encdeSessionID;
	}
	
	/**
	 * ID 중복체크
	 * @param req
	 * @param res
	 * @param admZtCds
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/admZtCdsIdChk"}, method=RequestMethod.POST)
	public @ResponseBody int admZtCdsIdChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admZtCds) throws Exception {
		int chkValue = 0;
		
		try {
			logger.info("admZtCdsIdChk Start");
			
			chkValue = admZtCdsMapper.chkZtUserId(admZtCds);
			
		} catch (Exception e) {
			logger.error("admZtCdsIdChk Err " + e);
		} 
		
		logger.info("admZtCdsIdChk End");
		
		return chkValue;
	}
	
	/**
	 * QR코드 생성
	 * @param req
	 * @param res
	 * @param qrInfo
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/admZtCdsMakeQR"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> admZtCdsMakeQRAjax (HttpServletRequest req, HttpServletResponse res, 
																 @RequestBody Map<String, Object> qrInfo) throws Exception {
		logger.info("admZtCdsMakeQR Called");
		String issuer = admPolicyMapper.selectAdmPolicyValue("otp_name");
		return GotpUtil.createQR(qrInfo.get("user_id").toString(), issuer);
	}
	
	/**
	 * 단말 사용자 등록
	 * @param req
	 * @param res
	 * @param admZtCds
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/admZtCdsRegist"}, method=RequestMethod.POST)
	public ModelAndView admZtCdsRegist (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admZtCds, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		
		AdmZtCdsVO vo = new AdmZtCdsVO();
		AdmUserVO userLogVO = new AdmUserVO();
		ObjectMapper objectMapper = new ObjectMapper();
		vo = objectMapper.convertValue(admZtCds, AdmZtCdsVO.class);
		
		String encdePswd = "";
		try {
			encdePswd = Pbkdf2PasswordEncoderUtil.encode(vo.getPswd());
			vo.setPswd(encdePswd);
			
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
			logger.info("ZtUser Insert Start");
			admZtCdsMapper.insZtUser(vo);
			userLogVO.setId2("[zt_cds]_"+vo.getUser_id());
			userLogVO.setPswd(vo.getPswd());
			logMapper.insAdmPswdHistory(userLogVO);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", vo.getMsg()));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("ZtUser Insert Err " + e);
		}
		
		logger.info("ZtUser Insert End");
		
		return new ModelAndView("adm/adm_zt_cds_list");
	}
	
	/**
	 * 수정 정보 조회
	 * @param req
	 * @param res
	 * @param admZtCds
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/admZtCdsModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<AdmZtCdsVO> admZtCdsModifyView (HttpServletRequest req, HttpServletResponse res, 
														@RequestBody Map<String, Object> admZtCds) throws Exception {
		List<AdmZtCdsVO> userList = new ArrayList<AdmZtCdsVO>();
		
		try {
			logger.info("admZtCdsModifyView Start");
			userList = admZtCdsMapper.selectAdmZtCdsModifyView(admZtCds);
			
		} catch (Exception e) {
			logger.error("admZtCdsModifyView Err " + e);
		} 
		
		logger.info("admZtCdsModifyView End");
		
		return userList;
	}
	
	/**
	 * 수정
	 * @param req
	 * @param res
	 * @param admZtCds
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/admZtCdsModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> admZtCdsModify (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admZtCds, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		
		AdmZtCdsVO vo = new AdmZtCdsVO();
		AdmUserVO userLogVO = new AdmUserVO();
		ObjectMapper objectMapper = new ObjectMapper();
		vo = objectMapper.convertValue(admZtCds, AdmZtCdsVO.class);
		
		HashMap<String, String> retMap = new HashMap<>();
		
		String encdePswd = "";
		userLogVO.setId("[zt_cds]_"+vo.getUser_id());
		userLogVO.setId2("[zt_cds]_"+vo.getUser_id());
		
		try {
			logger.info("ZtUser Update Start");
			if ( !vo.getPswd().equals("") ) {
				try {
					encdePswd = Pbkdf2PasswordEncoderUtil.encode(vo.getPswd());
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
				//비밀번호 정책 가져오기
				List<AdmPolicyVO> admPolicyList = userMapper.selAdmPolicy(new AdmPolicyVO());
				Map<String, String> admPolicy = admPolicyList.stream().collect(Collectors.toMap(AdmPolicyVO::getPkey, AdmPolicyVO::getValue));
				boolean isValidPassword = false;
				userLogVO.setAdm_history(Integer.parseInt(admPolicy.get("pswd_history")));
				if ( userLogVO.getAdm_history() > 0) {
					//비밀번호 변경 이력 확인
					List<String> pswdHistoryList = logMapper.selAdminPswdHistoryChk(userLogVO);
					for (String pswdHash : pswdHistoryList) {
						try {
							isValidPassword = Pbkdf2PasswordEncoderUtil.matches(vo.getPswd(), pswdHash);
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
							//동일한 비밀번호는 사용불가
							 strResult = "-2";
							 break;
						}
					}
				}
			}
			if ( !strResult.equals("-2")) {
				vo.setPswd(encdePswd);
				userLogVO.setPswd(vo.getPswd());
				admZtCdsMapper.updZtUser(vo);
				strResult = "success";
				logMapper.insAdmPswdHistory(userLogVO);
				logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Udp", vo.getMsg()));
			}
			
			retMap.put("result", strResult);
		} catch (Exception e) {
			logger.error("ZtUser Update Err " + e);
		}
		finally {
			retMap.put("result", strResult);
		}
		logger.info("ZtUser Update End");
		
		return retMap;
	}
	
	@RequestMapping(value={"/admZtCdsDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> admZtCdsDelete (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> admZtCds, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		
		AdmZtCdsVO vo = new AdmZtCdsVO();
		ObjectMapper objectMapper = new ObjectMapper();
		vo = objectMapper.convertValue(admZtCds, AdmZtCdsVO.class);
		HashMap<String, String> retMap = new HashMap<>();
		
		try {
			logger.info("ZtUser Delete Start");
			admZtCdsMapper.delZtUser(vo);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", vo.getMsg()));
			strResult = "success";
		} catch (Exception e) {
			logger.error("ZtUser Delete Err " + e);
		}
		retMap.put("result", strResult);
		logger.info("ZtUser Delete End");
		return retMap;
	}
}
