package com.secrab.na.sync;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.RpcUtil;
import com.secrab.na.util.SocketUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class SyncController {
	private static Logger logger = LoggerFactory.getLogger(SyncController.class);
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	/**
	 * 동기화 요청
	 * @param req
	 * @param res
	 * @param policy
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policySyncCmd"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policySyncTab (HttpServletRequest req, HttpServletResponse res, 
																@RequestBody Map<String, Object> policy, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String cmd = (String) policy.get("cmd");
		String tabId = (String) policy.get("tabId");
		String naCmd = cmd;
		if ( cmd.equals("snat_ip") || cmd.equals("ipmac")) {
			naCmd = "policy";
		}
		String strResult = "fail";
		RpcUtil rpcUtil = new RpcUtil();
		HashMap<String, String> retMap = new HashMap<>();

		logger.info("Policy Sync Start [cmd : "+cmd+", tabId : "+tabId+"]");
		try {
			String na_ip = CommonUtil.getStringDefault(ConfigUtil.getConfigDataValue("maria", "host"), "localhost").split(",") [0];
			String cds_ip = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
			String command = ConstUtil.getCommand("db", cmd);
			String socketRet = "fail";

			//CDS 동기화
			if ( tabId.toLowerCase().indexOf("#na") == -1) {
				socketRet =SocketUtil.syncRequest(ConstUtil.CONN_IN_N_PORT, command, cds_ip);
				if ( socketRet.contains("ok") ) {
					socketRet = SocketUtil.syncRequest(ConstUtil.CONN_IN_H_PORT, command, cds_ip);
					if ( !socketRet.contains("ok") ){
						strResult = "ReloadPolicy config : Fail CDS (H)";
						retMap.put("result", strResult);
						logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
						return retMap;
					}else {
						 strResult = "success";
					}
				}else {
					 strResult = "ReloadPolicy config : Fail CDS (N)";
					 retMap.put("result", strResult);
					 logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
					 return retMap;
				}
			}
			//NA 동기화
			if (tabId.toLowerCase().indexOf("#cds") == -1) {
				logger.info("Policy Sync Start Mode("+userVO.getNa_pairmode()+")");
				if ( socketRet.contains("ok") || tabId.toLowerCase().indexOf("na") > -1) {
					retMap = rpcUtil.getRpcResult(ConstUtil.RPC_POLICY, na_ip, ConstUtil.CONN_IN_H_PORT, naCmd);
					if(!retMap.get("result").equals("ok")) {
						 strResult = "ReloadPolicy config : Fail NA (H)";
					}else {
			               if ( userVO.getNa_pairmode() == ConstUtil.PAIR_MODE ) {
			            	   retMap = rpcUtil.getRpcResult(ConstUtil.RPC_POLICY, cds_ip, ConstUtil.CONN_IN_N_PORT, naCmd);
			            	   if(!retMap.get("result").equals("ok")) {
			            		   strResult = "ReloadPolicy config : fail (N)";
			            	   }
			            	   else {
				            	   strResult = "success";
			            	   }
			               }
			               else {
			            	   strResult = "success";
			               }
			        }
				}
			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Sync", msg));
		} catch (Exception e) {
			logger.error("Policy Sync Err " + e);
			retMap.put("msg", e.getMessage());
		}
	
		logger.info("Policy Sync End");
		retMap.put("result", strResult);
		return retMap;
	}
}
