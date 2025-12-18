package com.secrab.na.controller.system;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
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

import com.secrab.na.CdsDBConfig;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.cds.CdsServerInfoMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.PolicyMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.scheduler.SchedulerRunner;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.RpcUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.KcdsIpListVO;
import com.secrab.na.vo.KcdsIpVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class ServerInfoController {

	private static Logger logger = LoggerFactory.getLogger(ServerInfoController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Autowired
	@Resource(name = "cdsDatasource")
	private DataSource cdsDatasource;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.PolicyMapper")
	PolicyMapper policyMapper;
	
	@Resource(name="com.secrab.na.mapper.cds.CdsServerInfoMapper")
	CdsServerInfoMapper cdsServerInfoMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	

	@Autowired
	SchedulerRunner runner;
	
	/**
	 * Search Data
	 * @param req
	 * @param res
	 * @param naHVo
	 * @param cdsHVo
	 * @param cdsNVo
	 * @param naNVo
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value = "/serverInfo", method= {RequestMethod.GET})
	public @ResponseBody ModelAndView serverInfo(HttpServletRequest req, HttpServletResponse res,
												@ModelAttribute("naHInfoList") KcdsIpListVO naHVo,
												@ModelAttribute("cdsHInfoList")KcdsIpListVO cdsHVo,
												@ModelAttribute("cdsNInfoList")KcdsIpListVO cdsNVo,
												@ModelAttribute("naNInfoList") KcdsIpListVO naNVo, 
												HttpSession httpSession) throws Exception {
	    String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
	    int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		
		logger.info("KcdsIp Session ID Check Start");
		if (sessionChk.equals("OK")) {
		    	mav.setViewName(sessionChk);
		    	menuVO.setUrl("/serverInfo");
				menuLevel = menuMapper.chkUserAuth(menuVO);
				
				if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
				    mav.setViewName("system/server_info");
				    // 데이터 조회 Start
				    int mode = CommonUtil.getIntToIntDefault(userMapper.selNaPairMode(), ConstUtil.SINGLE_MODE) ;
				    // CDS H 정보
				    List<KcdsIpVO> cdsHList =  serverInfoMapper.selectKcdsIpDirect(ConstUtil.LOC_H);
				    cdsHVo.setKcdsIpList(cdsHList);
				    cdsHVo.setCount(cdsHList.size());
					// CDS N 정보
				    List<KcdsIpVO> cdsNList =  serverInfoMapper.selectKcdsIpDirect(ConstUtil.LOC_N);
				    cdsNVo.setKcdsIpList(cdsNList);
				    cdsNVo.setCount(cdsNList.size());
				    
				    //CDS DB에 접속하여 NA 정보 불러오기
				    Connection connection = null;
					try {
						connection = cdsDatasource.getConnection();
					    // NA H 정보
					    List<KcdsIpVO> naHList =  cdsServerInfoMapper.selectKcdsIpDirect(ConstUtil.LOC_H);
					    naHVo.setKcdsIpList(naHList);
					    naHVo.setCount(naHList.size());
					    
					    if ( mode == ConstUtil.PAIR_MODE ) {
					    	// NA N 정보
						    List<KcdsIpVO> naNList =  cdsServerInfoMapper.selectKcdsIpDirect(ConstUtil.LOC_N);
						    naNVo.setKcdsIpList(naNList);
						    naNVo.setCount(naNList.size());
					    }
				    }catch (Exception e) {
				    	naHVo.setCount(0);
				    	naNVo.setCount(0);
				    	logger.error("cds connection fail."+e.getMessage());
					}
					finally {
						if ( connection != null ) connection.close();
					}
				    
				    req.getSession().setAttribute("mode",mode);
				    mav.addObject("naHInfoList", naHVo);
				    mav.addObject("cdsHInfoList", cdsHVo);
				    mav.addObject("cdsNInfoList", cdsNVo);
				    mav.addObject("naNInfoList", naNVo);
				    userVO.setNa_pairmode(mode);
					httpSession.setAttribute(SessionConfig.USER_INFO_KEY,  userVO);
				    SessionConfig.setSessionid(httpSession.getId(), httpSession);
				    logger.info("kcdsList End");
			}
		}
		else {
			if(sessionChk.equals("duplicate")) {
				//사용자 세션 삭제
		    	userMapper.delAdmSession(userVO.getId());
		    	
		    	ReturnVO retVO = new ReturnVO();
				SessionConfig.removeSession(req.getSession().getId());
    			retVO.setError(MsgUtil.getCodeMsg("LO021"));
    			req.getSession().setAttribute("ret", retVO);
    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), userVO.getIp(), "Logout", MsgUtil.getCodeMsg("LO021")));
				req.getSession().removeAttribute("user");
				mav.setViewName("login/duplicate");
			} else {
				mav.setViewName(sessionChk);
			}
		}
	    return mav;
	}
	
	/**
	 * Insert Data
	 * @param req
	 * @param res
	 * @param kcdsIps
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@SuppressWarnings("unchecked")
	@RequestMapping(value={"/insertKcdsIp"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> insertKcdsIp (HttpServletRequest req, HttpServletResponse res, 
														   @RequestBody Map<String, Object> kcdsIps, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		String msg=CommonUtil.getStringDefault(kcdsIps.get("msg").toString(), "");
		Map<String, Object> retMap= new HashMap<>();
		int mode = Integer.parseInt(kcdsIps.get("mode").toString()); 

		try {
			logger.info("Kcds ip Insert Start");
			
			String cdsIps = "localhost";
			//CDS -H 저장
			logger.info("Kcds ip Insert CDS-H");
			Map<String, Object> dataMap = new HashMap<>();
			if (kcdsIps.get("cdsHData") instanceof Map) {
				dataMap =(Map<String, Object>) kcdsIps.get("cdsHData");
				cdsIps = dataMap.get("ip").toString();
			    serverInfoMapper.delServerInfo(dataMap);
			    serverInfoMapper.insServerInfo(dataMap);
			}
			else {
				msg = "error : map change fail";
				retMap.put("msg", msg);
			}
		    
		    logger.info("Kcds ip Insert CDS-N");
		    dataMap.clear();
			if (kcdsIps.get("cdsNData") instanceof Map) {
				dataMap =(Map<String, Object>) kcdsIps.get("cdsNData");
			    serverInfoMapper.delServerInfo(dataMap);
			    serverInfoMapper.insServerInfo(dataMap);
			}
			else {
				msg = "error : map change fail";
				retMap.put("msg", msg);
			}
			
			Connection connection = null;
			try {
				connection =  new CdsDBConfig().cdsDatasource(cdsIps).getConnection();
		    	logger.info("Kcds ip Insert NA-H");
		    	dataMap.clear();
				if (kcdsIps.get("naHData") instanceof Map) {
					dataMap =(Map<String, Object>) kcdsIps.get("naHData");
					Statement statement = connection.createStatement();
		            statement.addBatch("DELETE FROM kcds_ip WHERE mode = "+dataMap.get("mode").toString()+" AND direct ="+dataMap.get("direct").toString());
		            statement.addBatch("INSERT INTO kcds_ip"
				            		+ "		(mode, direct, `ip`, name, ins_date, upd_date)"
				            		+ "		VALUES "
				            		+ "		("+dataMap.get("mode").toString()+", "+dataMap.get("direct").toString()+", '"
				            		+ dataMap.get("ip").toString()+"', '"+dataMap.get("name").toString()+"', now(), now())");
		            //Single 모드 일때 Ntp 서버 정보 업데이트
	            	statement.addBatch("UPDATE config_proxy "
				            			+ "SET value = concat('server ', (SELECT  IFNULL(SUBSTRING_INDEX(ip, ',', 1), \"\") as na_ip FROM kcds_ip WHERE direct = 1)) "
				            			+ "WHERE location = 1 AND name='ntp_server' AND value != ''");
		            statement.executeBatch();
		            statement.clearBatch();
		            statement.close();
				}
				else {
					msg = "error : map change fail";
					retMap.put("msg", msg);
				}
			    
				//NA-N
			    dataMap.clear();
				if (kcdsIps.get("naNData") instanceof Map) {
					dataMap =(Map<String, Object>) kcdsIps.get("naNData");
					if ( Integer.parseInt(dataMap.get("mode").toString()) == ConstUtil.PAIR_MODE ) {
						logger.info("Kcds ip Insert NA-N");
						Statement statement = connection.createStatement();
			            statement.addBatch("DELETE FROM kcds_ip WHERE mode = "+dataMap.get("mode").toString()+" AND direct ="+dataMap.get("direct").toString());
			            statement.addBatch("INSERT INTO kcds_ip"
					            		+ "		(mode, direct, `ip`, name, ins_date, upd_date)"
					            		+ "		VALUES "
					            		+ "		("+dataMap.get("mode").toString()+", "+dataMap.get("direct").toString()+", '"
					            		+ dataMap.get("ip").toString()+"', '"+dataMap.get("name").toString()+"', now(), now())");
			            if ( mode == ConstUtil.PAIR_MODE ) {
			            	statement.addBatch("UPDATE config_proxy "
						            			+ "SET value = concat('server ', (SELECT  IFNULL(SUBSTRING_INDEX(ip, ',', 1), \"\") as na_ip FROM kcds_ip WHERE direct = 2)) "
						            			+ "WHERE location = 2 AND name='ntp_server' AND value != '' ");
			            }
			            statement.executeBatch();
			            statement.clearBatch();
			            statement.close();
					}
				}
				else {
					msg = "error : map change fail";
					retMap.put("msg", msg);
				}
				strResult = "success";
				ElasticUtil.setCDS_HOST(cdsIps);
		    }catch (Exception e) {
		    	msg = "Fail to save Na";
				logger.error("Kcds Ip NA DB insert cds ip Err " + e);
		    	retMap.put("msg", msg);
			}
			finally {
				if ( connection != null ) connection.close();
			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			retMap.put("result", strResult);
		} catch (Exception e) {
	    	msg = "Fail to save CDS";
			logger.error("Kcds Ip NA DB insert cds ip Err " + e);
			retMap.put("msg", msg);
		}
		logger.info("Kcds ip Insert End");
		
		return retMap;
	}
	
	/**
	 * change mode delete data
	 * @param req
	 * @param res
	 * @param modeVal
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/modeChangeDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> modeChangeDeleteProcess (HttpServletRequest req, HttpServletResponse res, 
												 					  @RequestBody Map<String, Object> modeVal, 
												 					  HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) modeVal.get("msg");
		String strResult = "fail";
		Map<String, Object> retMap= new HashMap<>();
		
		try {
			logger.info("Mode Chanage Delete Start");
			serverInfoMapper.delModeChangeServerInfo(modeVal);
			policyMapper.uptUsedPolicy();
			
			int node = CommonUtil.getStringtoIntDefault(proxyConfigMapper.selectProxyConfigValue("node"), 1) ;
			Connection connection = null;
			 //DB Conn Test 동기화 전 cds db에 존재하는 정보를 삭제한다.
			try {
				cdsServerInfoMapper.delModeChangeServerInfo(modeVal);
				connection =  new CdsDBConfig().cdsDatasource(modeVal.get("cds_ip").toString()).getConnection();
		    	logger.info("Kcds ip Insert NA-H");
		    	Statement statement = connection.createStatement();
	            statement.addBatch("UPDATE policy SET enabled = 0 WHERE idx BETWEEN "+(node-1)*10000+" AND "+node*10000);
	            statement.addBatch("DELETE FROM kcds_ip WHERE mode = "+modeVal.get("mode").toString());
	            statement.executeBatch();
	            statement.clearBatch();
	            statement.close();
		    }catch (Exception e) {
		    	msg = "Fail to change CDS";
				logger.error("Kcds Ip NA DB insert cds ip Err " + e);
		    	retMap.put("msg", msg);
			}
			finally {
				if ( connection != null ) connection.close();
			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Mode Chanage Delete Err2 " + e);
		}
		retMap.put("result", strResult);
		logger.info("Mode Chanage Delete End");
		return retMap;
	}
	
	/**
	 * change mode delete data
	 * @param req
	 * @param res
	 * @param modeVal
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/syncKcdsIp"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> syncKcdsIp (HttpServletRequest req, HttpServletResponse res, 
												 					  @RequestBody Map<String, Object> kcdsIp, 
												 					  HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) kcdsIp.get("msg");
		String strResult = "fail";
		Map<String, Object> retMap= new HashMap<>();
		String na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",")[0];
		String cds_ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
		String cdsIps = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIpNAll(), "localhost") ;
		int mode = ConstUtil.SINGLE_MODE;
		
		try {
			logger.info("Sync Kcds Ip Start");
			int naCnt=0, cdsCnt=0;
			cdsCnt = serverInfoMapper.selectKcdsIpCnt();
			Connection connection = null;
			try {
				connection = new CdsDBConfig().cdsDatasource(cds_ip).getConnection();
				Statement statement = connection.createStatement();
				ResultSet rs = statement.executeQuery("select count(*) as cnt from kcds_ip");
				while (rs.next()) {
					naCnt = rs.getInt("cnt");
				}
	            statement.close();
			}catch(Exception e) {
				logger.error("Sync Kcds ip cnt Err " + e);
				msg = "Fail to Sync. Cause : Can't get Counts!";
			}
			finally {
				if ( connection != null ) {
					connection.close();
				}
			}
			
			//저장된 값이 없는 경우 fail
			if(naCnt == 0 || cdsCnt == 0) {
				msg = "Fail to Sync. Cause :  Please click the save button and synchronize.\n저장버튼 클릭 후 동기화 해주시기 바랍니다.";
			}
			else {
				mode = CommonUtil.getStringtoIntDefault(kcdsIp.get("mode").toString(), ConstUtil.SINGLE_MODE);
				logger.info("Kcds ip Sync Start Mode("+mode+")");

				//Na H
				logger.info("NA H Sync Req");
				RpcUtil rpcUtil = new RpcUtil();
				HashMap<String, String> rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_POLICY, na_ip, ConstUtil.CONN_IN_H_PORT);
				if(!rpcResult.get("result").equals("ok")) {
					msg = "Kcds Ip Sync Fail Result : NA (H)";
				}else {
					//CDS H
					logger.info("CDS H Sync Req");
					String result = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "db refresh kcds_ip\n", cds_ip);
					result = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, "db refresh config_proxy\n", cds_ip);
					if ( result.contains("ok")) {
						//CDS N
						logger.info("CDS N Sync Req");
						result = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "db refresh kcds_ip\n", cds_ip);
						result = SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, "db refresh config_proxy\n", cds_ip);
						if ( result.contains("ok")) {
							if ( mode == ConstUtil.PAIR_MODE ) {
								logger.info("NA N Sync Req");
								try {
									rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, cds_ip, ConstUtil.CONN_IN_N_PORT, ConstUtil.CONFIG_MARIA, "client", "host", cdsIps);
									rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_MOD_CONFIG, cds_ip, ConstUtil.CONN_IN_N_PORT, ConstUtil.CONFIG_ELASTIC, "client", "host", cdsIps);
									if ( rpcResult.get("result").toString().equals("ok")) {
										logger.info("NA Config Modify Success!");
										strResult = "success";
									}
									else {
										logger.error("NA N Config Modify Failed!");
										strResult = "fail";
									}
									rpcResult = rpcUtil.getRpcResult(ConstUtil.RPC_POLICY, cds_ip, ConstUtil.CONN_IN_N_PORT);
									if(!rpcResult.get("result").equals("ok")) {
										strResult = "ReloadPolicy config : fail (N)";
									}else {
										logger.error("NA N Policy Sync Failed!");
										strResult = "success";
									}
								}catch(Exception e) {
									logger.error("Sync Kcds Ip NaSync Err " + e);
									msg = e.getMessage();
								}
							}else { //single mode 성공시
								strResult = "success";
							}
						}
						else {
							msg = "Kcds Ip Sync Fail Result : CDS(N)";
						}
					}
					else {
						msg = "Kcds Ip Sync Fail Result : CDS(H)";
					}
		        }
			}
		} catch (Exception e) {
			logger.error("Sync Kcds Ip Err " + e);
			msg = e.getMessage();
		}
		if ( strResult == "success") {
			runner.restartScheduler();
		}
		logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Sync Kcds Ip End");
		return retMap;
	}
	
	public boolean isRequestSuccessful(String response) {
        try {
        	JSONParser jsonParser = new JSONParser();
            org.json.simple.JSONObject inJsonObject = (org.json.simple.JSONObject) jsonParser.parse(response);
            String result = inJsonObject.get("result").toString();
            return "ok".equalsIgnoreCase(result);
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }
}
