package com.secrab.na.controller.login;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLNonTransientConnectionException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.cds.CdsServerInfoMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MessageMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.common.CommonService;
import com.secrab.na.common.MailService;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmIpVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.MessagesVO;
import com.secrab.na.vo.AdmPolicyVO;
import com.secrab.na.vo.ReturnVO;

@Controller
public class LoginChkController {
	private static Logger logger = LoggerFactory.getLogger(LoginChkController.class);
	
	@Autowired
	@Resource(name = "cdsDatasource")
	private DataSource cdsDatasource;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MessageMapper")
	MessageMapper msgMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Autowired
	private MailService mailService;
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
	private ServerInfoMapper serverInfoMapper;
	
	@Autowired
	private CdsServerInfoMapper cdsServerInfoMapper;
	
	@RequestMapping(value= {"/loginChk"}, method = RequestMethod.GET) 
	public String loginChkError() { return "error/405"; }
	
	//리턴 메시지
	ReturnVO retVO = new ReturnVO();
	//비밀번호 정책
	Map<String, String> pswdPolicy = new HashMap<String, String>();
	
	@RequestMapping(value= {"/loginChk"}, method = RequestMethod.POST)
	public ModelAndView loginChk( AdmUserVO  reqUser, HttpServletRequest req, 
								  RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		ModelAndView mav = new ModelAndView( "redirect:/main" );
		boolean isValidPassword = false;
		int loginProcessChk = ConstUtil.SUCCESS;
		Date nowLogin = new Date();
		Calendar calendar = Calendar.getInstance();
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
		nowLogin = dateFormat.parse(dateFormat.format(nowLogin));
		
		try {
			//메시지 가져오기
			List<MessagesVO> msgList = msgMapper.getMessageAll();
			MsgUtil.setMsg(msgList.stream().collect(Collectors.toMap(MessagesVO::getCode, MessagesVO->MessagesVO)));
			
			List<String> result;
			//Id,Password null 체크
			if ( reqUser.getId() == null || reqUser.getId().equals("")) {
				loginProcessChk = ConstUtil.FAIL;
				retVO.setError(MsgUtil.getCodeMsg("LO007", 1, "TX001"));
				mav.setViewName("redirect:/login");
				redirectAttributes.addFlashAttribute("ret", retVO);
				return mav; 
			}
			
			if ( reqUser.getPswd() == null || reqUser.getPswd().equals("")) {
				loginProcessChk = ConstUtil.FAIL;
				retVO.setError(MsgUtil.getCodeMsg("LO008", 1, "TX002"));
				mav.setViewName("redirect:/login");
				redirectAttributes.addFlashAttribute("ret", retVO);
				return mav;
			}
			
			String mpswd = userMapper.selAdmin2(reqUser);
					
			//매칭되는 password 없을 시 예외처리
			if(mpswd != null) {
				try {
					isValidPassword = Pbkdf2PasswordEncoderUtil.matches(reqUser.getPswd(), mpswd);
				} catch (Exception e) {
					try {
						elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
						         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
					} catch (IOException ioe) {
						logger.error(ioe.getMessage());
					}
				}
			}
			
			AdmUserVO admUserVO = userMapper.selAdmin(reqUser);
			
			//비밀번호 정책 가져오기
			List<AdmPolicyVO> pswdPolicyList = userMapper.selAdmPolicy(new AdmPolicyVO());
			pswdPolicy = pswdPolicyList.stream().collect(Collectors.toMap(AdmPolicyVO::getPkey, AdmPolicyVO::getValue));
			pswdPolicy.remove("default_pswd");
			req.getSession().setAttribute("adm_policy", new ObjectMapper().writeValueAsString(pswdPolicy));
			int lockTime = CommonUtil.getStringtoIntDefault(pswdPolicy.get("lock_time"), ConstUtil.UNUSE);
			
			// 로그인 실패 횟수 처리
			if ( admUserVO == null || isValidPassword == false) {
				loginProcessChk = ConstUtil.FAIL;
				result = chkFailCnt( reqUser, sourceIP, 0);
				reqUser.setFail_cnt(Integer.parseInt(result.get(2)));
				retVO.setError(result.get(1));
				mav.setViewName("redirect:/login");
			}
			//관리자 일정시간이 지나면 PASS 기능 구현
			else if (admUserVO.getUse_yn() == ConstUtil.N && admUserVO.getLevel() != ConstUtil.LV2 && lockTime != ConstUtil.UNUSE) {
				if(admUserVO.getLock_date() != null) {
					Date lockDate = dateFormat.parse(admUserVO.getLock_date());
					calendar.setTime(lockDate);
					calendar.add(Calendar.MINUTE, +lockTime);
					Date unlockDate = calendar.getTime();
					
					//관리자 잠금기간 비교 ( 현재 일자가 잠금해지 일자보다 이후거나 동일한경우 잠금 해지
					if (nowLogin.after(unlockDate)|| nowLogin.equals(unlockDate)) {
						loginProcessChk = ConstUtil.SUCCESS;
						admUserVO.setFail_cnt(0);
						admUserVO.setUse_yn(ConstUtil.Y);
						userMapper.updAdmUseYN(admUserVO);
					}
					else {
						loginProcessChk = ConstUtil.FAIL;
						result = chkFailCnt( reqUser, sourceIP, 0);
						reqUser.setFail_cnt(Integer.parseInt(result.get(2)));
						retVO.setError(result.get(1));
						mav.setViewName("redirect:/login");//미사용 계정 확인
					}
				}
			} 
			//사용안함으로 등록된 사용자 로그인 되지 않도록 수정
			else if(admUserVO.getUse_yn()==ConstUtil.N ) {
				loginProcessChk = ConstUtil.FAIL;
				result = chkFailCnt( reqUser, sourceIP, 0);
				reqUser.setFail_cnt(Integer.parseInt(result.get(2)));
				retVO.setError(result.get(1));
				retVO.setCode(result.get(0));
				mav.setViewName("redirect:/login");//미사용 계정 확인
	    	}
			
			if (loginProcessChk == ConstUtil.SUCCESS){
				//사용자를 찾지 못한 경우 해당 리스트를 불러옴으로써 로그인 실패 처리가 되지 않아 자리 변경.
				admUserVO.setIp(sourceIP);
				
				//버전 가져오기
	            String version2 = CommonService.getKCDSVersion();
	            admUserVO.setVersion2(version2);
	            
	            //na pair mode 확인 1 : single, 2: pair
	            int pairMode = CommonUtil.getIntToIntDefault(userMapper.selNaPairMode(), ConstUtil.SINGLE_MODE);
	            admUserVO.setNa_pairmode(pairMode);
	            
	            //na 프록시 버전
	            //String na_ip = proxyConfigMapper.selectProxyConfigValue("na_ip");
	            String na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",")[0];
	            AdmUserVO naInVerVO = CommonService.getInProxyVersion(na_ip, ConstUtil.NA);
	            
	            String naProxyVerH = ( naInVerVO.getProxy_h_ver() == null ? "" : naInVerVO.getProxy_h_ver());
	            naProxyVerH = (naProxyVerH.equals("unknown")) ? naProxyVerH : "v"+naProxyVerH;
	            
	            //cds 프록시 버전
	            String cds_ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
	            AdmUserVO inVerVO = CommonService.getInProxyVersion(cds_ip, ConstUtil.CDS);
	            AdmUserVO outVerVO = CommonService.getOutProxyVersion(cds_ip, ConstUtil.CDS);
				ElasticUtil.setCDS_HOST(cds_ip);
	            
	            // pairMode인 경우 cds_Hip 1033번으로 통신함
	            if(pairMode > 0) {
	            	AdmUserVO naOutVerVO = CommonService.getOutProxyVersion(cds_ip,ConstUtil.NA);
	            	
	            	String naProxyVerN = naOutVerVO.getProxy_n_ver();
	            	naProxyVerN = (naProxyVerN.equals("unknown")) ? naProxyVerN : "v"+naProxyVerN;
	            	admUserVO.setNa_proxy_n_ver(naProxyVerN);
	            }
	            
	            String proxyVerH = inVerVO.getProxy_h_ver();
	            String proxyVerN = outVerVO.getProxy_n_ver();
	            
	            
	            // cds ip를 localhost로 넘길 때 nullpointerException이 발생하여 SocketUtil에서도 nullpointerException을 처리했으나 계속 CommonService의 sync와 proxyVerH에서 nullpointer가 계속 발생하고 있음.
	            if(proxyVerH == null || proxyVerH.equals("")) {
	            	proxyVerH = "unknown";
	            	proxyVerH = (proxyVerH.equals("unknown")) ? proxyVerH : "v"+proxyVerH;
	            }else {
	            	proxyVerH = (proxyVerH.equals("unknown")) ? proxyVerH : "v"+proxyVerH;
	            }
	            if(proxyVerN == null || proxyVerN.equals("")) {
	            	proxyVerN = "unknown";
	            	proxyVerN = (proxyVerH.equals("unknown")) ? proxyVerN : "v"+proxyVerH;
	            }else {
	            	proxyVerN = (proxyVerH.equals("unknown")) ? proxyVerN : "v"+proxyVerH;
	            }
	            
	            admUserVO.setProxy_h_ver(proxyVerH);
	            admUserVO.setProxy_n_ver(proxyVerN);
	            admUserVO.setNa_proxy_h_ver(naProxyVerH);
	            
	            //패스워드 최대길이
	            admUserVO.setPswd_len(commonService.admPolicyPswdLen());
				
				admUserVO.setUserMenuList(commonService.getUserList(admUserVO));
				
				//로그인 브라우저
				admUserVO.setBrowser(commonService.getBrowser(req));

				result = chkFailCnt( admUserVO, sourceIP, 1);
				reqUser.setFail_cnt(Integer.parseInt(result.get(2)));
				
				if (result.get(0).equals("LO001")) {
					retVO.setCode(result.get(0));
					retVO.setError(result.get(1));
				}
				else {
					loginProcessChk = ConstUtil.FAIL;
					retVO.setError(result.get(1));
					mav.setViewName("redirect:/login");
				}
			}
			
			// 실패횟수 통과시 처리
			if(retVO.getCode() !=null && retVO.getCode().equals("LO001") && admUserVO != null && isValidPassword == true) {
				//02. 허용 IP 처리
				result = chkAllowIP(reqUser, sourceIP);
				if (!result.get(0).equals("LO001")) {
					loginProcessChk = ConstUtil.FAIL;
					retVO.setError(result.get(1));
					mav.setViewName("redirect:/login");
				} else {
					/*
					  01. 미사용 계정 로그인 실패 처리
					  02. 최초로그인
					  03. 장기 미접속자 차단
					  04. 패스워드 만료체크
					  05. 세션 확인
					 */
					//미사용 사용자 로그인 실패 처리
					if(admUserVO.getUse_yn()==ConstUtil.N) {
						loginProcessChk = ConstUtil.FAIL;
						result = chkFailCnt( reqUser, sourceIP, 0);
						reqUser.setFail_cnt(Integer.parseInt(result.get(2)));
						retVO.setError(result.get(1));
						mav.setViewName("redirect:/login");//미사용 계정 확인
			    	}
					
					//03. 최초 로그인 체크
					if ( admUserVO.getLast_login() == null ) {
						retVO = new ReturnVO();
						retVO.setId(reqUser.getId());
						//mav.setViewName("redirect:/firstLogin");
						
						httpSession.setAttribute(SessionConfig.USER_INFO_KEY,  admUserVO);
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
						mav.setViewName("redirect:/firstLogin?"+encdeSessionID);
						
						redirectAttributes.addFlashAttribute("ret", retVO);
						return mav;
					}
					
					String lastDate = logMapper.selAdminPswdHistory(reqUser);
					Date lastChange = dateFormat.parse(CommonUtil.getStringDefault(lastDate, dateFormat.format(nowLogin)));//null처리 추가
					Date lastLogin = dateFormat.parse(admUserVO.getLast_login());
					long diffChangeDays = Math.abs((lastChange.getTime() - nowLogin.getTime()) / (24*60*60*1000));
					long diffLockDays = Math.abs((lastLogin.getTime() - nowLogin.getTime()) / (24*60*60*1000));
					int lastLoginLock = CommonUtil.getStringtoIntDefault(pswdPolicy.get("last_login_lock"),ConstUtil.UNUSE);
					int lastLoginLockAdm = CommonUtil.getStringtoIntDefault(pswdPolicy.get("last_login_lock_adm"),ConstUtil.LV1);
					int changeCycle = CommonUtil.getStringtoIntDefault(pswdPolicy.get("change_cycle"),0);
					// 장기 미접속시 차단 ( 엔지니어는 미체크 )
					if (admUserVO.getLevel() != ConstUtil.LV999 && admUserVO.getLevel() != lastLoginLockAdm 
						&& (lastLoginLock!=ConstUtil.UNUSE && diffLockDays >= lastLoginLock)) 
					{
						loginProcessChk = ConstUtil.FAIL;
						retVO.setError(MsgUtil.getCodeMsg("LO011", 0, Long.toString(diffLockDays)));
						admUserVO.setUse_yn(ConstUtil.N);
						userMapper.updAdmUseYN(admUserVO);
						mav.setViewName("redirect:/login");
					}
					// 비밀번호 변경일 확인
					else if ( admUserVO.getLevel() != ConstUtil.LV999 && diffChangeDays >= changeCycle) {
						loginProcessChk = ConstUtil.FAIL;
						retVO = new ReturnVO();
						retVO.setId(reqUser.getId());
						redirectAttributes.addFlashAttribute("adm_policy", new ObjectMapper().writeValueAsString(pswdPolicy));
						httpSession.setAttribute(SessionConfig.USER_INFO_KEY,  admUserVO);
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
						mav.setViewName("redirect:/pswdChange?"+encdeSessionID);
					}
					else {
						//DB 세션 확인
	                    if (userMapper.selAdmSessionIp(sourceIP) != null) {
	                        List<AdmSessionVO> chkSession = userMapper.selAdmSessionIp(sourceIP);
	                        String dbSessionId = chkSession.isEmpty()?"":chkSession.get(0).getAdm_session_id();
	                        String dbBrowser = chkSession.isEmpty()?"":chkSession.get(0).getAdm_browser();
	                        if(!httpSession.getId().equals(dbSessionId) && !chkSession.isEmpty()) {
	                        	//브라우저 정보 비교
	                        	if(!admUserVO.getBrowser().equals(dbBrowser) && !chkSession.isEmpty()) {
	                        		//타 브라우저 로그아웃 기록
	                        		logMapper.insAdmActionLog(new AdmActionLogVO(reqUser.getId(), sourceIP, "Logout", MsgUtil.getCodeMsg("LO018")));
	                        	}
	                        	
	                            SessionConfig.removeSession(dbSessionId);
	                            //사용자 세션 삭제
	                            userMapper.delAdmSession(dbSessionId);
	                        }
	                    }
						
						//세션 생성 및 중복 체크
						SessionConfig.getSessionIdCheck( httpSession, reqUser.getId());
						httpSession.setAttribute(SessionConfig.USER_ID_KEY, reqUser.getId());
						admUserVO.setPswd("");//정보에 비밀번호 정보는 삭제하여 전달
						httpSession.setAttribute(SessionConfig.USER_INFO_KEY,  admUserVO);
						httpSession.setAttribute(SessionConfig.IS_LOGIN_KEY, "ok");
						SessionConfig.setSessionid(httpSession.getId(), httpSession);
						
						//로그인 성공.( 실패 횟수 초기화 )
						reqUser.setFail_cnt(0);
						
						//로그인 성공 시 last login update
						reqUser.setLast_login("1");
						
						//Lv1 관리자 로그인 시 접속 중인 Lv1 관리자 있는지 확인
						if ( admUserVO.getLevel() == ConstUtil.LV1 ) {
							//String loginLv1UseId = (userMapper.selAdmSessionLv1User(reqUser.getId()) != null) ? userMapper.selAdmSessionLv1User(reqUser.getId()) : "";
							
							List<String> loginLv1UseId = userMapper.selAdmSessionLv1User(reqUser.getId());
							int loginLv1UserCnt = loginLv1UseId.size();
							
							if(loginLv1UserCnt > 0) {
								for(int i = 0; i < loginLv1UserCnt; i++) {
									userMapper.updAdmSessionDuplicateLv1(loginLv1UseId.get(i));
								}
								
								//adm_session Lv1 관리자 2명 초과일 시
								if(loginLv1UserCnt > 1) { 
									logMapper.insAdmActionLog(new AdmActionLogVO(reqUser.getId(), sourceIP, "Login", MsgUtil.getCodeMsg("LO022")));
								}
							}
						}
						//로그인 세션 ID 암호화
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
						
						// kcds_ip(서버 구성 정보)가 없는 경우 서버 구성 관리 페이지로 바로 이동한다.
						// na db, cds db 둘다 체크한다.
						// DB Conn Test 동기화 전 cds db에 na정보를 저장한다.
						Connection connection = null;
						try {
							connection= cdsDatasource.getConnection();
							// cds db에 있는 kcds_ip count를 체크한다.
							int cdsDbKcdsIpCount = cdsServerInfoMapper.selServerKcdsIpCnt();
							
							if(cdsDbKcdsIpCount == 0 && admUserVO.getLevel() != ConstUtil.LV2 ) {
								mav.setViewName("redirect:/serverInfo?"+encdeSessionID);
							}
						}catch(SQLNonTransientConnectionException e) {
							logger.error("connect timeout : " + e.getMessage());
							mav.setViewName("redirect:/main?"+encdeSessionID);
						} catch(Exception e) {
							e.printStackTrace();
							mav.setViewName("redirect:/main?"+encdeSessionID);
						}
						finally {
							if ( connection != null ) {
								connection.close();
							}
						}
						// na db에 있는 kcds_ip count를 체크한다.
						int naDbKcdsIpCount = serverInfoMapper.selectKcdsIpCnt();
						if(naDbKcdsIpCount == 0 && admUserVO.getLevel() != ConstUtil.LV2) {
							mav.setViewName("redirect:/serverInfo?"+encdeSessionID);
						}else {
						
							mav.setViewName("redirect:/main?"+encdeSessionID);
						}
					 } 
				}
			}
			
			userMapper.updAdmFailCnt(reqUser);
			retVO.setId(reqUser.getId());
			redirectAttributes.addFlashAttribute("ret", retVO);
			
			//줄바꿈 제거
			if ( retVO.getError() != null ) {
				retVO.setMsg(retVO.getError().replace("<br>", ""));
			}
			
			//로그인 세션 기록
			if(loginProcessChk == ConstUtil.SUCCESS) {
				List<AdmSessionVO> selSessionVO = userMapper.selAdmSession(reqUser.getId());
				
				if(selSessionVO.isEmpty()) {
					//로그인 세션 정보 저장
					AdmSessionVO sessionVO = new AdmSessionVO();
					sessionVO.setAdm_id(reqUser.getId());
					sessionVO.setAdm_ip(sourceIP);
					sessionVO.setAdm_session_id(httpSession.getId());
					sessionVO.setAdm_browser(admUserVO.getBrowser());
					userMapper.insAdmSession(sessionVO);
				} else {
					AdmSessionVO sessionVO = new AdmSessionVO();
					sessionVO.setAdm_id(reqUser.getId());
					sessionVO.setAdm_ip(sourceIP);
					sessionVO.setAdm_session_id(httpSession.getId());
					sessionVO.setAdm_browser(admUserVO.getBrowser());
					userMapper.updAdmSession(sessionVO);
				}
			}
			
			//로그인 이력 기록
			if (retVO.getMsg()!= null) {
				logMapper.insAdmActionLog(new AdmActionLogVO(reqUser.getId(), sourceIP, "Login", retVO.getMsg()));
			}
		}
		catch (Exception e) {
			e.printStackTrace();
			retVO.setError(e.getCause().getMessage());
			redirectAttributes.addFlashAttribute("ret", retVO);
			//mav.setViewName("/error/error");
			mav.setViewName("redirect:/error/error");
		}
		
		return mav;
	}
	
	/**
	 * 허용 IP 체크
	 * @param admUserVO
	 * @throws Exception
	 */
	public List<String> chkAllowIP( AdmUserVO admUserVO, String ip ) throws Exception {
		
		List<String> ret = new ArrayList<String>();
		String msg = "";
		String code="";
		
		AdmIpVO ipVO = new AdmIpVO();
		ipVO.setAdm_id(admUserVO.getId());
		ipVO.setIp(ip);
		ipVO = userMapper.selAdminIp(ipVO);
		if ( ipVO == null ) {
			code = "LO004";
			msg = MsgUtil.getCodeMsg(code);
		}
		else{
			code = "LO001";
			msg = MsgUtil.getCodeMsg(code);
		}
		ret.add(0, code);
		ret.add(1, msg);

		return ret;
	}
	
	/**
	 * 실패 횟수 체크
	 * @param admUserVO
	 * @param ip
	 * @param flag 0:관리자ID,PW불일치, 1: 일치
	 * @return 
	 * @throws Exception 
	 */
	public List<String> chkFailCnt( AdmUserVO admUserVO, String ip, int flag ) throws Exception {
		
		List<String> msgList = new ArrayList<String>();
		List<String> ret = new ArrayList<String>();
		int failCnt = 0;
		String msg = "";
		String code="";
		String mail = "";
		
		//flag 값에 따라 failCount 가져오는 방식이 달라진다.
		if ( flag == 0 ) {
			admUserVO.setPswd(null); //ID정보로만 조회.
			AdmUserVO retUserVO = userMapper.selAdmin(admUserVO);
			
			if ( retUserVO == null ) { //등록되지 않은 사용자
				AdmActionLogVO logVO = new AdmActionLogVO();
				logVO.setAdm_id(admUserVO.getId());
				failCnt = logMapper.selAdminFailCnt(logVO);
			}
			else { //등록되었으나 ID/PW가 맞지 않는 사용자
				failCnt = retUserVO.getFail_cnt();
				mail = retUserVO.getMail();
			}
		}
		else { //ID/PW가 맞는 사용자
			failCnt = admUserVO.getFail_cnt();
		}
		
		//잠금 횟수
		int lockCnt = CommonUtil.getStringtoIntDefault(pswdPolicy.get("lock_cnt"), 3);
		
		//로그인 실패 횟수 가져오기
		if ( failCnt >= lockCnt ) {
			failCnt++;
			
			//사용자 잠금
			admUserVO.setFail_cnt(failCnt);
			admUserVO.setUse_yn(ConstUtil.N);
			userMapper.updAdmUseYN(admUserVO);
			
			code = "LO003";
			
			if(mail != null){
				if(!mail.equals("")) {
					//사용자 잠금 메일 발송 (보안기능확인서 기능 추가)
					mailService.sendMail(mail);
				}
			}
		}
		else if (failCnt < lockCnt && flag == 0){
			failCnt++;
			code = "LO002";
		}
		else {
			code = "LO001";
		}
		
		msgList.add(0, Integer.toString(failCnt));
		msgList.add(1, Integer.toString(lockCnt));
		msg = MsgUtil.getCodeMsg(code, 0, msgList);
		ret.add(0, code);
		ret.add(1, msg);
		ret.add(Integer.toString(failCnt++));
		return ret;
	}
}
