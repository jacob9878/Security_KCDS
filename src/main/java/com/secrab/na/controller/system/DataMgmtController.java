package com.secrab.na.controller.system;

import java.io.IOException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.RSAPublicKeySpec;
import java.sql.Connection;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;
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

import com.secrab.na.CdsDBConfig;
import com.secrab.na.NaDBConfig;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.DataMgmtMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.util.RpcUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.DataMgmtListVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class DataMgmtController {
	private static Logger logger = LoggerFactory.getLogger(DataMgmtController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
    @Resource(name = "datasource")
    private DataSource naDatasource;
	
	@Autowired
	@Resource(name = "cdsDatasource")
	private DataSource cdsDatasource;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@Resource(name="com.secrab.na.mapper.na.DataMgmtMapper")
	DataMgmtMapper dataMgmtMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@RequestMapping(value={"/dataMgmt"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView datMgmtListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("dataMgmtListInfo") DataMgmtListVO vo, HttpSession httpSession) throws Exception {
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
			logger.info("dataMgmtList Session ID Check Start");
			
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
				logger.info("dataMgmtList Session ID Check End");
		
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/dataMgmt");
					menuLevel = menuMapper.chkUserAuth(menuVO);
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("dataMgmtList Start");
						
						mav.setViewName("system/data_mgmt_list");
						
						switch (vo.getSelectDataMgmtMsg()) {
						case 1: vo.setSelectDataMgmtMsg2("DB Password 변경");
							break;
						case 2: vo.setSelectDataMgmtMsg2("ElasticSearch Password 변경");
							break;
						case 3: vo.setSelectDataMgmtMsg2("ElasticSearch Data 복구");
							break;
						default: vo.setSelectDataMgmtMsg2(" ");
							break;
						}
						
						int nTotalCount = dataMgmtMapper.selectDataMgmtCnt(vo);
						int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
						
						if ( nTotalPages < vo.getPage() ) {
							vo.setPage(1);
						}
						
						// 현재 페이지 시작점
						vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
						
						List<AdmActionLogVO> dataMgmtList = dataMgmtMapper.selectDataMgmt(vo);
						vo.setDataMgmtList(dataMgmtList);
						vo.setCount(nTotalCount);
						vo.setPages(nTotalPages);
						
						//RSA
						SecureRandom secureRandom = new SecureRandom();
						KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
						generator.initialize(2048, secureRandom);
						KeyPair keyPair = generator.genKeyPair();
						KeyFactory keyFactory = KeyFactory.getInstance("RSA");
						PublicKey publicKey = keyPair.getPublic();
						PrivateKey privateKey = keyPair.getPrivate();
							
						httpSession.setAttribute("_RSA_WEB_Key_", privateKey);   //세션에 RSA 개인키를 세션에 저장한다.
						RSAPublicKeySpec publicSpec = (RSAPublicKeySpec) keyFactory.getKeySpec(publicKey, RSAPublicKeySpec.class);
						String publicKeyModulus = publicSpec.getModulus().toString(16);
						String publicKeyExponent = publicSpec.getPublicExponent().toString(16);
					 
						req.setAttribute("RSAModulus", publicKeyModulus); 
						req.setAttribute("RSAExponent", publicKeyExponent);
						
						mav.addObject("dataMgmtListInfo", vo);
						
						logger.info("dataMgmtList End");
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
	
	@RequestMapping(value={"/dataMgmt"}, method= {RequestMethod.POST})
	public String datMgmtListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("dataMgmtListInfo") DataMgmtListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes, HttpSession httpSession) throws Exception {
		logger.info("datMgmtList Redirect Start");
		
		if(null != params) {
			vo = (DataMgmtListVO) params.get("dataMgmtListInfo");
		}
		
		redirectAttributes.addFlashAttribute("dataMgmtListInfo", vo);
		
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
		
		logger.info("dataMgmtList Redirect End");
		
		return "redirect:/dataMgmt?"+encdeSessionID;
	}
	
	@RequestMapping(value={"/dataMgmtProcess"}, method=RequestMethod.POST)
	public @ResponseBody HashMap<String, String> datMgmtProcess (HttpServletRequest req, HttpServletResponse res, 
																 @RequestBody Map<String, Object> dataMgmt, 
																 HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String command = (String) dataMgmt.get("command");
		String user = (String) dataMgmt.get("user");
		String pswd = (String) dataMgmt.get("pswd");
		String msg = (String) dataMgmt.get("msg");
		String fileName = ConstUtil.CONFIG_MARIA;
		HashMap<String, String> retMap = new HashMap<String, String>();
		RpcUtil rpcUtil = new RpcUtil();
    	HashMap<String, String> rpcResult = new HashMap<>();
		HashMap<String, String> mariaMap = ConfigUtil.getConfigData((user.equals("root") ? "maria_root" : "maria"));
		String beforePswd = mariaMap.get("password");
        String naIp = CommonUtil.getStringDefault(mariaMap.get("host"), "localhost").split(",")[0];
		String cdsIp = "localhost";
		int[] updCnt = null;
		try {
			cdsIp = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
		} catch (Exception e) {
			logger.error("error:"+e.getMessage());
		}
		retMap.put("result","fail");
		
		try {
			logger.info("dataMgmtProcess Start");
			
			PrivateKey privateKey = (PrivateKey) httpSession.getAttribute("_RSA_WEB_Key_"); //세션에 저장된 개인키를 가져온다.
			pswd = CommonUtil.decryptRsa(privateKey, pswd);
			
			//입력 값 적용
			if (command.equals("db")) {
				String sql = "ALTER USER '"+user+"'@'%' IDENTIFIED VIA ed25519 USING PASSWORD('"+pswd+"');";
				String rollbackSql = "ALTER USER '"+user+"'@'%' IDENTIFIED VIA ed25519 USING PASSWORD('"+beforePswd+"');";

				//비밀번호가 이전 비밀번호랑 동일한 경우 오류
				if(beforePswd.equals(pswd)) {
					retMap.replace("result","error");
					return retMap;
				}
				Statement statement = null;
				if ( user.equals("root") ) {
					sql = "ALTER USER '"+user+"'@'localhost' IDENTIFIED VIA ed25519 USING PASSWORD('"+pswd+"');";
					rollbackSql = "ALTER USER '"+user+"'@'localhost' IDENTIFIED VIA ed25519 USING PASSWORD('"+beforePswd+"');";
					fileName = ConstUtil.CONFIG_MARIA_ROOT;
					Connection connection = null;
					try {
						connection = cdsDatasource.getConnection();
						statement = connection.createStatement();
			            statement.addBatch(sql);
			            updCnt = statement.executeBatch();
			            if(updCnt!= null && updCnt.length > 0) {
			            	logger.info("CDS Mysql conf change Start ");
			            	String result = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+pswd+"\n", cdsIp);
	                        if(result == "error") {
	                            logger.error("CDS Mysql conf change N fail ");
	                            statement.addBatch(rollbackSql);
	                            statement.executeBatch();
	                        }else {
	                        	result = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify "+fileName+" client password "+pswd+"\n", cdsIp);
                            	if(result == "error") {
                                	logger.error("CDS Mysql conf change H fail ");
                                	SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
                                    statement.addBatch(rollbackSql);
                                    statement.executeBatch();
                                }
                            	else {
                            		logger.info("CDS Mysql conf change  End ");
                                	logger.info("NA Mysql conf change Start ");
                                	Statement naStatement = null;
                                	Connection naConnection = null;
                                	try {
                                		naConnection = naDatasource.getConnection();
                                		naStatement = naConnection.createStatement();
                						naStatement.addBatch(sql);
                						int naUpdCnt = naStatement.executeBatch().length;
                			            if(naUpdCnt > 0) {
                			            	rpcResult.put("result", "ok");
                			            	if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE) {
                                        		rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, cdsIp, ConstUtil.CONN_IN_N_PORT, fileName, "client", "password", pswd);
                                        	}
                			            	if ( rpcResult.get("result").toString().equals("ok") ) {
                                				rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, naIp, ConstUtil.CONN_IN_H_PORT, fileName, "client", "password", pswd);
                                				if ( rpcResult.get("result").toString().equals("ok") ) {
                                					logger.info("NA Config Modify Success!");
    	                        					retMap.replace("result","success");
                                				}
                                				else {
                                					logger.error("NA H Config Modify Failed!");
    	                			            	naStatement.addBatch(rollbackSql);
    	                    			            naStatement.executeBatch();
    	                    			            if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE) {
    	                                        		rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, cdsIp, ConstUtil.CONN_IN_N_PORT, fileName, "client", "password", beforePswd);
    	                                        	}
    	                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
    	                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
    	                                            statement.addBatch(rollbackSql);
    	                                            statement.executeBatch();
                                				}
                                			}
                			            	else {
                                				logger.error("NA N Config Modify Failed!");
                                				naStatement.addBatch(rollbackSql);
	                    			            naStatement.executeBatch();
	                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
	                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
	                                            statement.addBatch(rollbackSql);
	                                            statement.executeBatch();
                                			}
                			            }
                			            else {
                			            	SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
                                            statement.addBatch(rollbackSql);
                                            statement.executeBatch();
                			            }
                                	}catch (Exception e) {
                                		logger.error("NA DB connection Error cause :"+e.getMessage());
                                		retMap.put("msg", e.getMessage());
									}
                                	finally {
										if ( naStatement != null) {
											naStatement.close();
										}
										if ( naConnection != null ) {
											naConnection.close();
										}
									}
                            	}
	                        }
			            }
					} catch (Exception e) {
			        	logger.error("CDS DB connection Error cause :"+e.getMessage());
						retMap.put("msg", e.getMessage());
					}
					finally {
						if ( statement != null) {
							statement.close();
						}
						if ( connection != null ) connection.close();
					}
				}
				else { // secrab 계정인 경우
					Connection connection = null;
					try {
						connection = cdsDatasource.getConnection();
						statement = connection.createStatement();
			            statement.addBatch(sql);
			            updCnt = statement.executeBatch();
                        statement.close();
					} catch (Exception e) {
			        	logger.error(e.getMessage());
						retMap.put("msg", e.getMessage());
					}
					finally {
						if ( connection != null ) connection.close();
					}
					 if(updCnt!= null && updCnt.length > 0) {
		            	logger.info("Reconnect CDS Start");
						try {
							connection = new CdsDBConfig().cdsDatasource("maria_root", pswd).getConnection();
							statement = connection.createStatement();
							logger.info("Reconnect CDS End");
	                        logger.info("CDS Mysql conf change Start ");
	                        String result = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+pswd+"\n", cdsIp);
	                        if(result == "error") {
	                        	result = "{ \"result\": \"error\", \"cause\":\"Unknown request\" } }";
	                            logger.error("CDS Mysql conf change N fail ");
	                            statement.addBatch(rollbackSql);
	                            statement.executeBatch();
	                        }else {
                            	result = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify "+fileName+" client password "+pswd+"\n", cdsIp);
                            	if(result == "error") {
                                	result = "{ \"result\": \"error\", \"cause\":\"Unknown request\" } }";
                                	logger.error("CDS Mysql conf change H fail ");
                                	SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
                                    statement.addBatch(rollbackSql);
                                    statement.executeBatch();
                                }
                            	else {
                            		logger.info("CDS Mysql conf change  End ");
                                	logger.info("NA Mysql conf change Start ");
                                	Statement naStatement = null;
                                	int naUpdCnt = 0;
                                	try (Connection naConnection = naDatasource.getConnection()){
                                		naStatement = naConnection.createStatement();
                						naStatement.addBatch(sql);
                			            naUpdCnt = naStatement.executeBatch().length;
                                	}catch (Exception e) {
                                		logger.error("NA DB connection fail cause :"+e.getMessage());
                                		retMap.put("msg", e.getMessage());
									}
            			            if(naUpdCnt > 0) {
            			            	Connection naConnection = null;
            			            	try {
            			            		naConnection= new NaDBConfig().naDatasource("maria", pswd).getConnection();
                                    		naStatement = naConnection.createStatement();
                    						naStatement.addBatch(sql);
                    			            naUpdCnt = naStatement.executeBatch().length;
                    			            rpcResult.put("result", "ok");
                			            	if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE) {
                                        		rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, cdsIp, ConstUtil.CONN_IN_N_PORT, fileName, "client", "password", pswd);
                                        	}
                			            	if ( rpcResult.get("result").toString().equals("ok") ) {
                                				rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, naIp, ConstUtil.CONN_IN_H_PORT, fileName, "client", "password", pswd);
                                				if ( rpcResult.get("result").toString().equals("ok") ) {
                                					logger.info("NA Config Modify Success!");
    	                        					retMap.replace("result","success");
                                				}
                                				else {
                                					logger.error("NA H Config Modify Failed!");
    	                			            	naStatement.addBatch(rollbackSql);
    	                    			            naStatement.executeBatch();
    	                    			            if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE) {
    	                                        		rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, cdsIp, ConstUtil.CONN_IN_N_PORT, fileName, "client", "password", beforePswd);
    	                                        	}
    	                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
    	                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
    	                                            statement.addBatch(rollbackSql);
    	                                            statement.executeBatch();
                                				}
                                			}
                			            	else {
                                				logger.error("NA N Config Modify Failed!");
                                				naStatement.addBatch(rollbackSql);
	                    			            naStatement.executeBatch();
	                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
	                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
	                                            statement.addBatch(rollbackSql);
	                                            statement.executeBatch();
                                			}
	                			            naStatement.close();
                                    	}catch (Exception e) {
	                						logger.error("dataMgmtProcess connection na failed msg : "+e.getMessage());
	                						retMap.put("msg", e.getMessage());
                                    		if ( naStatement != null) {
                                    			naStatement.close();
                                    			SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
	                    			            SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
	                                            statement.addBatch(rollbackSql);
	                                            statement.executeBatch();
                                    		}
            			            		if ( naConnection != null) {
            			            			naConnection.close();
            			            		}
    									}
            			            	finally {
            			            		if ( naStatement != null) {
                                    			naStatement.close();
                                    		}
            			            		if ( naConnection != null) {
            			            			naConnection.close();
            			            		}
    	                					logger.info("MariaDB conf change NA End ");
										}
            			            }
            			            else {
            			            	SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
                			            SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify "+fileName+" client password "+beforePswd+"\n", cdsIp);
                                        statement.addBatch(rollbackSql);
                                        statement.executeBatch();
            			            }
                            	}
	                        }
						}catch (Exception e) {
    						logger.error("dataMgmtProcess cds connection failed msg : "+e.getMessage());
    						retMap.put("msg", e.getMessage());
						}
						finally {
							if ( statement != null ) {
								statement.close();
							}
							if ( connection != null ) connection.close();
						}
		            }
				}
                logger.info("MariaDB conf change End ");
			} else if (command.equals("es")) {
				HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
				String HOST = map.get("host");
				int PORT = Integer.parseInt(map.get("port"));
				String beforePw = map.get("password");
				
				if(beforePw.equals(pswd)) {
					//이전 패스워드 검사
					retMap.replace("result","error");
				} else {
					logger.info("Elastic changeElsPswd :>> " +HOST+":"+PORT+"/"+cdsIp+":"+PORT);
					if(elasticUtils.changeUserPassword(pswd, ConstUtil.CDS)) {
						try {
							logger.info("Elastic conf change Start ");
							String result = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify elastic.conf client password "+pswd+"\n", cdsIp);
                            if(result == "error") {
                            	result = "{ \"result\": \"error\", \"cause\":\"Unknown request\" } }";
                            }
                            else {
                            	result = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify elastic.conf client password "+pswd+"\n", cdsIp);
                                if(result == "error") {
                                	//H 싫패시 N 복원
                                	SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify elastic.conf client password "+beforePw+"\n", cdsIp);
                                }else {
        							if(result.contains("ok")) {
        								logger.info("Elastic conf change NA Start ");
        								if(elasticUtils.changeUserPassword(pswd, ConstUtil.NA)) {
                                        	rpcResult.put("result", "ok");
                                        	if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE) {
                                        		rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, cdsIp, ConstUtil.CONN_IN_N_PORT, ConstUtil.CONFIG_ELASTIC, "client", "password", pswd);
                                        		if ( !rpcResult.get("result").toString().equals("ok")) {
                                        			String ret = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify elastic.conf client password "+beforePw+"\n", cdsIp);
                    	                            if(ret == "error") {
                    	                            	retMap.put("msg", "/ cause :  Unknown request");
                    	                            }
                    	                            else {
                    	                            	ret = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify elastic.conf client password "+beforePw+"\n", cdsIp);
                    	                            }
                    								if ( ret.equals("error")) {
                    									elasticUtils.changeUserPassword(beforePw, ConstUtil.CDS);
                    									elasticUtils.changeUserPassword(beforePw, ConstUtil.NA);
                    									retMap.put("msg", "/ cause :  na password change fail then rollback cds");
                    								}
                                        		}
                                        	}
                                			if ( rpcResult.get("result").toString().equals("ok") ) {
                                				rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, naIp, ConstUtil.CONN_IN_H_PORT, ConstUtil.CONFIG_ELASTIC, "client", "password", pswd);
                                				if ( rpcResult.get("result").toString().equals("ok") ) {
                                					logger.info("NA Config Modify Success!");
                    								retMap.replace("result","success");
                                				}
                                				else {
                                					logger.error("NA H Config Modify Failed!");
                    								retMap.replace("result","fail");
                    								String ret = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify elastic.conf client password "+beforePw+"\n", cdsIp);
                    	                            if(ret == "error") {
                    	                            	retMap.put("msg", "/ cause :  Unknown request");
                    	                            }
                    	                            else {
                    	                            	ret = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify elastic.conf client password "+beforePw+"\n", cdsIp);
                    	                            }
                    								if ( ret.equals("error")) {
                    									elasticUtils.changeUserPassword(beforePw, ConstUtil.CDS);
                    									elasticUtils.changeUserPassword(beforePw, ConstUtil.NA);
                    									retMap.put("msg", "/ cause :  na password change fail then rollback cds");
                    								}
                                				}
                                			}
                                			else {
                                				logger.error("NA N Config Modify Failed!");
                								retMap.replace("result","fail");
                                			}
        								}
        								else {
        									logger.error("Elastic change NA failed ");
            								retMap.replace("result","fail");
            								String ret = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify elastic.conf client password "+beforePw+"\n", cdsIp);
            	                            if(ret == "error") {
            	                            	retMap.put("msg", "/ cause :  Unknown request");
            	                            }
            	                            else {
            	                            	ret = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify elastic.conf client password "+beforePw+"\n", cdsIp);
            	                            }
            								if ( ret.equals("error")) {
            									elasticUtils.changeUserPassword(beforePw, ConstUtil.CDS);
            									retMap.put("msg", "/ cause :  na password change fail then rollback cds");
            								}
        								}
        								logger.info("Elastic conf change NA End ");
        								
        							} else {
        								String ret = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "config modify elastic.conf client password "+beforePw+"\n", cdsIp);
        	                            if(ret == "error") {
        	                            	retMap.put("msg", "/ cause :  Unknown request");
        	                            }
        	                            else {
        	                            	ret = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "config modify elastic.conf client password "+beforePw+"\n", cdsIp);
        	                            }
        								if ( ret.equals("error")) {
        									elasticUtils.changeUserPassword(beforePw, ConstUtil.CDS);
        									retMap.put("msg", "/ cause :  cds password change fail then rollback cds");
        								}
        							}
                                }
                            }
							logger.info("Elastic conf change H End ");
							
						} catch (Exception e) {
							retMap.put("msg", "/ cause : "+e.getMessage());
						}
					}
					else {
						retMap.put("msg", "/ cause : CDS Change Password fail");
						logger.info("restore result (2) : "+elasticUtils.changeUserPassword(beforePw, ConstUtil.CDS));
					}
				}
			}
			msg += " : "+retMap;
		} catch (Exception e) {
			retMap.put("msg", "/ cause : cds password change fail / "+e.getMessage());
			logger.error("dataMgmtProcess Err " + e);
		}
		
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Data", msg));
		} catch (Exception e) {
			e.printStackTrace();
		}
		logger.info("dataMgmtProcess End");
		return retMap;
	}
	
	@RequestMapping(value={"/dataRestore"}, method=RequestMethod.POST)
	public @ResponseBody HashMap<String, String> dataRestoreProcess (HttpServletRequest req, HttpServletResponse res, 
													  @RequestBody Map<String, Object> dataMgmt, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> strResult = new HashMap<>();
		String msg = (String) dataMgmt.get("msg");
		int server = (int) dataMgmt.get("server"); // cds :1 , na :2, all :3
		AdmUserVO userLogVO = new AdmUserVO();
		
		try {
			logger.info("ElasticSearch Data Restore Start");
			if(server == 3 ) { //all
				strResult = elasticUtils.elasticDataRestore(ConstUtil.NA);
				strResult = elasticUtils.elasticDataRestore(ConstUtil.CDS);
			}
			else {
				strResult = elasticUtils.elasticDataRestore(server);
			}
			userLogVO.setId((String) dataMgmt.get("id"));
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Data", msg+strResult));
		} catch (Exception e) {
			logger.error("ElasticSearch Data Restore Err " + e);
		}
		
		logger.info("ElasticSearch Data Restore End");
		
		return strResult;
	}
}
