package com.secrab.na.controller.system;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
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

import org.json.simple.JSONArray;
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
	private static String os = System.getProperty("os.name").toLowerCase();
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
    @Resource(name = "naRootDatasource")
    private DataSource naRootDatasource;
	
	@Autowired
	@Resource(name = "cdsRootDatasource")
	private DataSource cdsRootDatasource;
	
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
	public ModelAndView datMgmtProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> dataMgmt, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String command = (String) dataMgmt.get("command");
		String pswd = (String) dataMgmt.get("pswd");
		String msg = (String) dataMgmt.get("msg");
		String strResult = "fail";
		String inResult = "fail";
		
		try {
			logger.info("dataMgmtProcess Start");
			
			PrivateKey privateKey = (PrivateKey) httpSession.getAttribute("_RSA_WEB_Key_"); //세션에 저장된 개인키를 가져온다.
			pswd = CommonUtil.decryptRsa(privateKey, pswd);
			
			//입력 값 적용
			if (command.equals("db")) {
				HashMap<String, String> map = ConfigUtil.getConfigData("mysql");
				String beforePswd = map.get("password");
				String sql = "SET PASSWORD FOR 'secrab'@'%' = PASSWORD('"+pswd+"')";
				String rollbackSql = "SET PASSWORD FOR 'secrab'@'%' = PASSWORD('"+beforePswd+"')";
				
				if(beforePswd.equals(pswd)) {
					strResult = "error";
				} else {
					//cds db
					try (Connection connection = cdsRootDatasource.getConnection()) {
			            Statement statement = connection.createStatement();
			            
			            statement.addBatch(sql);
			            int[] updCnt = statement.executeBatch();
			            
			            statement.close();
			         
			            if(updCnt.length > 0) {
			            	strResult = ConfigUtil.setConfigData(pswd, command);
			            	
                            try {
                                logger.info("Mysql conf change H Start ");
                                
                                String ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
                                String inInfo = SocketUtil.syncRequest(1022, "config modify mysql.conf client password "+pswd+"\n", ip);
                                
                                if(inInfo == "error") {
                                    inInfo = "{ \"result\": \"error\", \"cause\":\"Unknown request\" } }";
                                } 
                                
                                JSONParser inJsonParser = new JSONParser();
                                JSONObject inJsonObject = (JSONObject) inJsonParser.parse(inInfo);
                                inResult = inJsonObject.get("result").toString();
                                
                                if(inResult.equals("ok")) {
                                	//na db
                                	logger.info("Mysql conf change NA Start ");
                                	
                					try (Connection naConnection = naRootDatasource.getConnection()){
                						Statement naStatement = naConnection.createStatement();
                			            
                						naStatement.addBatch(sql);
                			            int[] naUpdCnt = naStatement.executeBatch();
                			            naStatement.close();
                			            
                			            if(naUpdCnt.length > 0) {
                			            	strResult = ConfigUtil.setConfigData(pswd, command);
                			            }
                			            else {
                			            	naStatement.addBatch(rollbackSql);
                    			            naStatement.executeBatch();
                			            }
                			            naStatement.close();
                			            
                					} catch (Exception e) {
                						e.printStackTrace();
                					}
                					
                					logger.info("Mysql conf change NA End ");
                                } else {
                                    //패스워드 롤백
                                    statement = connection.createStatement();
                                    statement.addBatch(rollbackSql);
                                    statement.executeBatch();
                                    statement.close();
                                }
                                
                                logger.info("Mysql conf change H End ");
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
			            }
			            else {
			            	statement.addBatch(rollbackSql);
				            updCnt = statement.executeBatch();
				            statement.close();
			            }
			        }
				}
			} else if (command.equals("es")) {
				HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
				String HOST = map.get("host");
				int PORT = Integer.parseInt(map.get("port"));
				String ID = map.get("user");
				String PW = map.get("password");
				String CDSIP = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
				
				if(PW.equals(pswd)) {
					//이전 패스워드 검사
					strResult = "error";
				} else {
					logger.info("Elastic getElasticDisk :>> " +HOST+":"+PORT+"/"+CDSIP+":"+PORT);
					
					Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl  -X POST --insecure -u "+ID+":"+PW+" 'https://"+CDSIP+":"+PORT+"/_security/user/_password' -H 'Content-Type: application/json' -d'{ \"password\" : \""+pswd+"\"}'"});
					BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
					String jsonData = input.readLine();
					
					if(jsonData.trim().equals("{}")) {
						try {
							logger.info("Elastic conf change H Start ");
							
							String inInfo = SocketUtil.syncRequest(1022, "config modify elastic.conf * password "+pswd+"\n", CDSIP);
							
							if(inInfo == "error") {
								inInfo = "{ \"result\": \"error\", \"cause\":\"Unknown request\" } }";
							}
							
							JSONParser inJsonParser = new JSONParser();
							JSONObject inJsonObject = (JSONObject) inJsonParser.parse(inInfo);
							inResult = inJsonObject.get("result").toString();
							
							if(inResult.equals("ok")) {
								logger.info("Elastic conf change NA Start ");
								
								Process naP = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl  -X POST --insecure -u "+ID+":"+PW+" 'https://"+HOST+":"+PORT+"/_security/user/_password' -H 'Content-Type: application/json' -d'{ \"password\" : \""+pswd+"\"}'"});
								BufferedReader naInput = new BufferedReader(new InputStreamReader(naP.getInputStream()));
								String naJsonData = naInput.readLine();
								if(naJsonData.trim().equals("{}")) {
									//na es
									strResult = ConfigUtil.setConfigData(pswd, command);
								}
								logger.info("Elastic conf change NA End ");
								
							} else {
								String ret = SocketUtil.syncRequest(1022, "config modify elastic.conf * password "+PW+"\n", CDSIP);
								
								JSONObject retObj = (JSONObject) inJsonParser.parse(ret);
								ret = retObj.get("result").toString();
								
								if ( ret.equals("ok")) {
									Process p2 = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl  -X POST --insecure -u "+ID+":"+pswd+" 'https://"+CDSIP+":"+PORT+"/_security/user/_password' -H 'Content-Type: application/json' -d'{ \"password\" : \""+PW+"\"}'"});
									BufferedReader input2 = new BufferedReader(new InputStreamReader(p2.getInputStream()));
									String jsonData2 = input2.readLine();
									logger.info("restore result (1) : "+jsonData2);
								}
							}
							
							logger.info("Elastic conf change H End ");
							
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
					else {
						Process p3 = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl  -X POST --insecure -u "+ID+":"+pswd+" 'https://"+CDSIP+":"+PORT+"/_security/user/_password' -H 'Content-Type: application/json' -d'{ \"password\" : \""+PW+"\"}'"});
						BufferedReader input3 = new BufferedReader(new InputStreamReader(p3.getInputStream()));
						String jsonData3 = input3.readLine();
						logger.info("restore result (2) : "+jsonData3);
					}
				}
			}
			
			msg += " : "+strResult;
		} catch (Exception e) {
			msg += " : "+strResult;
			logger.error("dataMgmtProcess Err " + e);
		}
		
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Data", msg));
		logger.info("dataMgmtProcess result >> "+strResult);
		
		JSONObject jsonObj = new JSONObject();
		jsonObj.put("result", strResult);
		
		PrintWriter out = res.getWriter(); 
		out.print(jsonObj.toJSONString());
		out.flush();
		out.close();
		
		logger.info("dataMgmtProcess End");
		
		return new ModelAndView("system/data_mgmt_list");
	}
	
	@RequestMapping(value={"/dataRestore"}, method=RequestMethod.POST)
	public ModelAndView dataRestoreProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> dataMgmt, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg = (String) dataMgmt.get("msg");
		int server = (int) dataMgmt.get("server"); // cds :1 , na :2, all :3
		AdmUserVO userLogVO = new AdmUserVO();
		
		try {
			logger.info("ElasticSearch Data Restore Start");
			
			//로그 복구
			if (os.contains("win")) { 
				strResult = "fail";
			} else {
				HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
				String HOST = map.get("host");
				int PORT = Integer.parseInt(map.get("port"));
				String ID = map.get("user");
				String PW = map.get("password");
				
				String ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost");
				
				HOST = (server < 2) ? ip : HOST; 
				
				strResult = elasticDataRestore(HOST, PORT, ID, PW);
				
				if(server > 2 && strResult.equals("success")) { //all
					strResult = elasticDataRestore(ip, PORT, ID, PW);
				}
			}
			
			userLogVO.setId((String) dataMgmt.get("id"));
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Data", msg+strResult));
			
			JSONObject retObj = new JSONObject();
			retObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(retObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("ElasticSearch Data Restore Err " + e);
		}
		
		logger.info("ElasticSearch Data Restore End");
		
		return new ModelAndView("system/data_mgmt_list");
	}
	
	public String elasticDataRestore(String HOST, int PORT, String ID, String PW) throws IOException {
		String strResult = "fail";
		
		logger.info("Elastic getElasticDisk :>> " +HOST+":"+PORT);
		
		Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl --insecure -u "+ID+":"+PW+" 'https://"+HOST+":"+PORT+"/_snapshot/secrab_backup/*'", "| grep snapshot"});
		BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
		
		String jsonData = input.readLine();
		
		if(!(jsonData == null || jsonData.trim().isEmpty())) {
			try {
				JSONParser jsonParse = new JSONParser();
				
				JSONObject jsonObj = (JSONObject) jsonParse.parse(jsonData); 
				JSONArray array = (JSONArray) jsonObj.get("snapshots");
				
				JSONObject jsonObj2 = (JSONObject) array.get(0);
				String snapshotName = (String) jsonObj2.get("snapshot");
				
				Process p2 = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl --insecure -u "+ID+":"+PW+" -X DELETE 'https://"+HOST+":"+PORT+"/_data_stream/*?expand_wildcards=all'"});
				input = new BufferedReader(new InputStreamReader(p2.getInputStream()));
				String jsonData2 = input.readLine();
				System.out.println("datastream del>>>>> "+jsonData2.toString());
				
				Process p3 = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl --insecure -u "+ID+":"+PW+" -X DELETE 'https://"+HOST+":"+PORT+"/*?expand_wildcards=all'"});
				input = new BufferedReader(new InputStreamReader(p3.getInputStream()));
				
				String jsonData3 = input.readLine();
				System.out.println("index del>>>>> "+jsonData3.toString());
				
				elasticUtils.snapshotRestore("secrab_backup", snapshotName);
				
				strResult = "success";
				
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		return strResult;
	}
}
