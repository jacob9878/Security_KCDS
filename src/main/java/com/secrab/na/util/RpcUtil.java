package com.secrab.na.util;

import java.util.HashMap;

import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TMultiplexedProtocol;
import org.apache.thrift.protocol.TProtocol;
import org.apache.thrift.transport.TTransport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import na_proxy2.Proxy2Comm;

@Component
public class RpcUtil {

	private static Logger logger = LoggerFactory.getLogger(RpcUtil.class);
	
	public HashMap<String, String> getRpcResult(int type, String addr) {
		return getRpcResult( type, addr, ConstUtil.CONN_IN_H_PORT);
	}
	
	@SuppressWarnings({ "resource", "unchecked" })
	public HashMap<String, String> getRpcResult(int type, String addr, int port, String... data) {
		
		int failCnt=0; 
		HashMap<String, String> result = new HashMap<String, String>();
    	result.put("result", "fail");
		ObjectMapper mapper = new ObjectMapper();
        
		if ( addr == null ) {
			addr = "localhost";
		}
		
		TTransport transport = null;
        int connTimeout = 5000; //ms
        String ret = "";
        
        try {
            logger.info("transport process start!!");
            
            while ( failCnt < 5 ) {
	            if(transport == null || !transport.isOpen()) {
	               transport =TSSLTransportFactory.getClientSocket(addr, port, connTimeout);
	            }else {
	               TProtocol protocol = new TBinaryProtocol(transport);
	               protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");
	               
	               Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
	               
	               switch (type) {
					case ConstUtil.RPC_HW_STATUS: {
						ret = prox2Comm.HeartBeat().trim();
						break;
					}
					case ConstUtil.RPC_CONNECTION: {
						ret = prox2Comm.Connection().trim();
						break;		
					}
					case ConstUtil.RPC_INTEGRITY: {
						ret = prox2Comm.Integrity(data[0]).trim();
						break;
					}
					case ConstUtil.RPC_POLICY: {
						String cmd = (data.length > 0 ? (data[0].equals("") ?  "all" : data[0])  : "all");
						ret = prox2Comm.ReloadPolicy(cmd).trim();
						break;
					}
					case ConstUtil.RPC_STOP: {
						ret = prox2Comm.Stop().trim();
						break;
					}
					case ConstUtil.RPC_RESTART: {
						ret = prox2Comm.ReStart().trim();
						break;
					}
					case ConstUtil.RPC_VERSION: {
						ret = prox2Comm.Version().trim();
						break;
					}
					case ConstUtil.RPC_NETNEIGH: {
						ret = prox2Comm.SysinfoNetNeigh().trim();
						break;
					}
					case ConstUtil.RPC_MOD_CONFIG: {
						ret = prox2Comm.ModifyConfig(data[0], data[1], data[2], data[3]);
						break;
					}
					case ConstUtil.RPC_JSON_TEST:{
						if ( data[0].equals("1") ) {
							ret = prox2Comm.JsonFmtProtocolVersionCheck(data[1], data[2]);
						}
						else {
							ret = prox2Comm.JsonFmtSchemaCheck(data[1], data[2]);
						}
						break;
					}
					case ConstUtil.RPC_NTP:{
						ret = prox2Comm.NtpCommand();
						break;
					}
					default:
						logger.error("Unexpected value: " + type);
						throw new IllegalArgumentException("Unexpected value: " + type);
					}
	               break;
	            }
            	Thread.sleep(1000);
            }

            if ( ret != "" ) {
					result = mapper.readValue(ret, HashMap.class);
            }
        } catch (TException e) {
        	result.put("cause", e.getMessage());
        	logger.error("TException : " + e.getMessage()+", cause : " + e.getCause());
        } catch (NumberFormatException e) {
        	result.put("cause", e.getMessage());
        	logger.error("NumberFormatException : " + e.getMessage()+", cause : " + e.getCause());
        } catch (Exception e) {
        	result.put("cause", e.getMessage());
        	logger.error("InterruptedException : " + e.getMessage()+", cause : " + e.getCause());
         }
        finally {
        	if ( transport != null ) {
        		transport.close();
        	}
		}
        logger.info("Rpc result : "+result.get("result"));
        logger.info("transport process end!!");
        return result;
	}
	
	public String getRpcResultStr(int type, String addr) {
		return getRpcResultStr(type, addr, ConstUtil.CONN_IN_H_PORT);
	}
	
	@SuppressWarnings({ "resource" })
	public String getRpcResultStr(int type, String addr, int port) {
		
		int failCnt=0; 
		if ( addr == null ) {
			addr = "localhost";
		}
		
		TTransport transport = null;
        int connTimeout = 5000; //ms
        String ret = "fail";
        
        try {
            logger.info("transport process start!!");
            
            while ( failCnt < 5 ) {
	            if(transport == null || !transport.isOpen()) {
	               transport =TSSLTransportFactory.getClientSocket(addr, port, connTimeout);
	            }else {
	               TProtocol protocol = new TBinaryProtocol(transport);
	               protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");
	               
	               Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
	               
	               switch (type) {
					case ConstUtil.RPC_HW_STATUS: {
						ret = prox2Comm.HeartBeat().trim();
						break;
					}
					case ConstUtil.RPC_CONNECTION: {
						ret = prox2Comm.Connection().trim();
						break;		
					}
					case ConstUtil.RPC_INTEGRITY: {
						ret = prox2Comm.Integrity("0").trim();
						break;
					}
					case ConstUtil.RPC_POLICY: {
						ret = prox2Comm.ReloadPolicy("all").trim();
						break;
					}
					case ConstUtil.RPC_STOP: {
						ret = prox2Comm.Stop().trim();
						break;
					}
					case ConstUtil.RPC_RESTART: {
						ret = prox2Comm.ReStart().trim();
						break;
					}
					case ConstUtil.RPC_VERSION: {
						ret = prox2Comm.Version().trim();
						break;
					}
					case ConstUtil.RPC_NETNEIGH: {
						ret = prox2Comm.SysinfoNetNeigh().trim();
						break;
					}
					default:
						logger.error("Unexpected value: " + type);
						throw new IllegalArgumentException("Unexpected value: " + type);
					}
	               break;
	            }
            	Thread.sleep(1000);
            }
        } catch (TException e) {
        	logger.error("TException : " + e.getMessage()+", cause : " + e.getCause());
        } catch (NumberFormatException e) {
        	logger.error("NumberFormatException : " + e.getMessage()+", cause : " + e.getCause());
        } catch (Exception e) {
        	logger.error("InterruptedException : " + e.getMessage()+", cause : " + e.getCause());
         }
        finally {
        	if ( transport != null ) {
        		transport.close();
        	}
		}
        logger.debug("Rpc result : "+ret.replace("\n", "").replace("\r", ""));
        logger.info("transport process end!!");
        return ret;
	}
}
