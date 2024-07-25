package com.secrab.na.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.thrift.transport.TSSLTransportFactory.TSSLTransportParameters;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.apache.thrift.transport.TTransport;
import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TMultiplexedProtocol;
import org.apache.thrift.protocol.TProtocol;
import org.apache.thrift.transport.TSSLTransportFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import na_proxy2.Proxy2Comm;



@Controller
public class SocketUtil {
	private static Logger logger = LoggerFactory.getLogger(SocketUtil.class);
	
	public static int connTimeout = 5000;
	
	public static String handleRequest (int port, String addr) throws UnknownHostException{
		addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		String sockResult = "fail";
		
		try {
			logger.debug("INFO :: Connect IP : "+addr+"/ Port : "+port);
			
			TrustManager[] tm = new TrustManager[] {new X509TrustManager() {
				@Override
				public X509Certificate[] getAcceptedIssuers() {
					return null;
				}
				
				@Override
				public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
				
				@Override
				public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
			}};
			
			SSLContext sc = SSLContext.getInstance("SSL");
			sc.init(null, tm, new java.security.SecureRandom());
			
			SSLSocketFactory sslSocketFactory = sc.getSocketFactory();
			
			SSLSocket sslSocket = (SSLSocket ) sslSocketFactory.createSocket(addr, port);
			sslSocket.startHandshake();
			
			sockResult = "success";
						
			//logger.info("Socket Result :: "+sockResult);
			sslSocket.close();
		} catch (IOException e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		} catch (Exception e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		}
		
		logger.info("socketTest End");
		
		return sockResult;
	}
	
	public static String nahandleRequest (int port, String addr) throws UnknownHostException{
		//addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		String rpcResult = "fail";
		
		TTransport transport = null;
		try {
			
			HashMap<String, String> jksconfig = ConfigUtil.getConfigData("web", "jksConfig");
			
			//SSLTransportParameters 설정
			TSSLTransportParameters params = new TSSLTransportParameters();
			
			params.setTrustStore(jksconfig.get("trustStore"),jksconfig.get("password"), null, "PKCS12");
			
			// Thrift Transport 설정
            transport = TSSLTransportFactory.getClientSocket(addr, port, 0, params);
            
            TProtocol protocol = new TBinaryProtocol(transport);
            
            protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");

            Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
            
			rpcResult = prox2Comm.HeartBeat();
			
			if(rpcResult.contains("ok")) {
				rpcResult = "success";
			}
			
			logger.info("rpcResult : {}", rpcResult);
            
		}  catch (TException x) {
			logger.error("TException Err : "+x);
			rpcResult = "error";
        } catch (NumberFormatException e) {
        	logger.error("NumberFormatException Err : "+e);
        	rpcResult = "error";
        } catch (Exception e) {
			logger.error("Exception Err : "+e);
			rpcResult = "error";
		}	
		  finally {
            if (transport != null) {
                transport.close();
            }
        }
		
		logger.info("socketTest End");
		
		return rpcResult;
	}
	
	
	/**
     * Socket 동기화
	 * @throws UnknownHostException 
     */
	public static String syncRequest(int port, String msg, String addr) throws UnknownHostException {
		return syncRequest(port, msg, 1, addr);
	}
	
	/**
     * Socket 동기화
	 * @throws UnknownHostException 
     */
	public static String nasyncRequest(int port, String msg, String addr) throws UnknownHostException {
		return nasyncRequest(port, msg, connTimeout, addr);
	}
	
	public static String policySyncRequest(int port, String[] msg, int connTimeout, String addr) throws UnknownHostException {
		addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		String sockResult = "fail";
		connTimeout = connTimeout*1000;
		
		try {
			logger.info("INFO :: Connect IP : "+addr+"/ Port : "+port);
			
			TrustManager[] tm = new TrustManager[] {new X509TrustManager() {
				@Override
				public X509Certificate[] getAcceptedIssuers() {
					return null;
				}
				
				@Override
				public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
				
				@Override
				public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
			}};
			
			 InetSocketAddress socketAddress;
	         try{
	            socketAddress = new InetSocketAddress(addr, port);
	            if(socketAddress.isUnresolved()) {
	                 throw new UnknownHostException("Unable to resolve host: " + addr);
	              }
	        }catch(UnknownHostException e) {
	             System.err.println("socketTest Err : Unknown host " + addr);
	              return "error";
	        }
			
			SSLContext sc = SSLContext.getInstance("SSL");
			sc.init(null, tm, new java.security.SecureRandom());
			
			SSLSocketFactory sslSocketFactory = sc.getSocketFactory();
			
			SSLSocket sslSocket = (SSLSocket) sslSocketFactory.createSocket();
			sslSocket.connect(socketAddress, connTimeout);
			sslSocket.setSoTimeout(connTimeout);
			sslSocket.startHandshake();
			
			OutputStream os = sslSocket.getOutputStream();
			
			for (String msgCommand : msg) {
				os.write(msgCommand.getBytes());
				StringBuilder sb = new StringBuilder();
				BufferedReader br = new BufferedReader(new InputStreamReader(sslSocket.getInputStream()));
				int line;
				
				while ((line = br.read()) > 0) {
					sb.append((char)line);
				}
				
				JSONParser jsonParser = new JSONParser();
	            JSONObject inJsonObject = (JSONObject) jsonParser.parse(sb.toString().trim());
	            sockResult = inJsonObject.get("result").toString();
				
	            if(!sockResult.equals("ok")) {
	            	sockResult = msg + ": fail";
	            }else {
	            	sockResult = "success";
	            }
	    		logger.info("final sockResult : " + sockResult);  
			
			}
			
			sslSocket.close();
		}catch (SocketTimeoutException e) {
            System.err.println("socketTest Err : Connect timed out after " + connTimeout + "ms");
            sockResult = "error";
        }catch (IOException e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		}catch (Exception e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		}

		return sockResult;
	}
	
	
	public static String syncRequest(int port, String msg, int connTimeout, String addr) throws UnknownHostException {
		addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		String sockResult = "fail";
		connTimeout = connTimeout*1000;
		
		try {
			logger.info("INFO :: Connect IP : "+addr+"/ Port : "+port);
			
			TrustManager[] tm = new TrustManager[] {new X509TrustManager() {
				@Override
				public X509Certificate[] getAcceptedIssuers() {
					return null;
				}
				
				@Override
				public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
				
				@Override
				public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
			}};
			
			 InetSocketAddress socketAddress;
	         try{
	            socketAddress = new InetSocketAddress(addr, port);
	            if(socketAddress.isUnresolved()) {
	                 throw new UnknownHostException("Unable to resolve host: " + addr);
	              }
	        }catch(UnknownHostException e) {
	             System.err.println("socketTest Err : Unknown host " + addr);
	              return "error";
	        }
			
			SSLContext sc = SSLContext.getInstance("SSL");
			sc.init(null, tm, new java.security.SecureRandom());
			
			SSLSocketFactory sslSocketFactory = sc.getSocketFactory();
			
			//SSLSocket sslSocket = (SSLSocket) sslSocketFactory.createSocket(addr, port);
			SSLSocket sslSocket = (SSLSocket) sslSocketFactory.createSocket();
			sslSocket.connect(socketAddress, connTimeout);
			sslSocket.setSoTimeout(connTimeout);
			sslSocket.startHandshake();
			
			OutputStream os = sslSocket.getOutputStream();
			os.write(msg.getBytes());

			StringBuilder sb = new StringBuilder();
			BufferedReader br = new BufferedReader(new InputStreamReader(sslSocket.getInputStream()));
			int line;
			
			while ((line = br.read()) > 0) {
				sb.append((char)line);
			}
			
			sockResult = sb.toString().trim();
			
			sslSocket.close();
		}catch (SocketTimeoutException e) {
            System.err.println("socketTest Err : Connect timed out after " + connTimeout + "ms");
            sockResult = "error";
        }catch (IOException e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		}catch (Exception e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		}
		
		//logger.info("socketTest End");
		
		return sockResult;
	}
	
	public static String naJsonFmtChk(int port, String msg, String addr, String json, String jsonSchema, String version_idx) {
		String rpcResult = "fail";
		
		TTransport transport = null;
		
		try {
			HashMap<String, String> jksconfig = ConfigUtil.getConfigData("web", "jksConfig");
	        
			//SSLTransportParameters 설정
			TSSLTransportParameters params = new TSSLTransportParameters();
			
			params.setTrustStore(jksconfig.get("trustStore"),jksconfig.get("password"), null, "PKCS#12");

			// Thrift Transport 설정
            transport = TSSLTransportFactory.getClientSocket(addr, port, 1000, params);
            
            TProtocol protocol = new TBinaryProtocol(transport);
            
            protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");

            Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
            
            switch(msg) {
            	case "JsonFmtSchemaCheck\n" : rpcResult = prox2Comm.JsonFmtSchemaCheck(json, jsonSchema);
            	break;
            	case "JsonFmtProtocolVersionCheck\n" : rpcResult = prox2Comm.JsonFmtProtocolVersionCheck(json, version_idx);
            	break;
            }
            
		}catch (TException x) {
			logger.error("TException Err : "+x);
			rpcResult = "error";
        } catch (NumberFormatException e) {
        	logger.error("NumberFormatException Err : "+e);
        	rpcResult = "error";
        } catch (Exception e) {
			logger.error("Exception Err : "+e);
			rpcResult = "error";
		}	
		  finally {
            if (transport != null) {
                transport.close();
            }
        }
		
		return rpcResult;
	}
	
	public static String nasyncRequest(int port, String msg, int connTimeout, String addr){
		String rpcResult = "fail";
		
		TTransport transport = null;
		try {

			HashMap<String, String> jksconfig = ConfigUtil.getConfigData("web", "jksConfig");
			//SSLTransportParameters 설정
			TSSLTransportParameters params = new TSSLTransportParameters();
			params.setTrustStore(jksconfig.get("trustStore"),jksconfig.get("password"), null, "PKCS12");
			
			// Thrift Transport 설정
            transport = TSSLTransportFactory.getClientSocket(addr, port, connTimeout, params);
            
            TProtocol protocol = new TBinaryProtocol(transport);
            
            protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");

            Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
            
            switch (msg) {
            	case "ver\n" : rpcResult = prox2Comm.Version();
            	break;
            	case "restart\n" : rpcResult = prox2Comm.ReStart();
            	break;
            	case "integrity check\n" : rpcResult = prox2Comm.Integrity("0");
            	break;
            	case "si netneigh\n" : rpcResult = prox2Comm.SysinfoNetNeigh();
            	break;
            	case "si hwstat\n" : rpcResult = prox2Comm.SysinfoHwstat();
            	break;
            	case "ReloadPolicy_config\n" : rpcResult = prox2Comm.ReloadPolicy();
            	break;
            }
         
            logger.info("rpcResult :" + rpcResult);
            
		} catch (TException x) {
			logger.error("TException Err : " + x + "cause : "+ x.getCause() + "getMessage : " + x.getMessage());
			rpcResult = "error : " +  x.getCause();
        } catch (NumberFormatException e) {
        	logger.error("NumberFormatException Err : "+e);
        	rpcResult = "error : " + e.getCause();
        } catch (Exception e) {
			logger.error("Exception Err : "+e);
			rpcResult = "error : " + e.getCause();
		}	
		  finally {
            if (transport != null) {
                transport.close();
            }
        }
		
		return rpcResult;
	}
	
	public static String syncRequestTest(int port, String addr) throws UnknownHostException {
		addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		String sockResult = "fail";
		String msg1 = "conn count\n";
		String msg2 = "si hwstat\n";
		
		try {
			logger.debug("INFO :: Connect IP : "+addr+"/ Port : "+port);
			
			TrustManager[] tm = new TrustManager[] {new X509TrustManager() {
				@Override
				public X509Certificate[] getAcceptedIssuers() {
					return null;
				}
				
				@Override
				public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
				
				@Override
				public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
			}};
			
			SSLContext sc = SSLContext.getInstance("SSL");
			sc.init(null, tm, new java.security.SecureRandom());
			
			SSLSocketFactory sslSocketFactory = sc.getSocketFactory();
			
			SSLSocket sslSocket = (SSLSocket ) sslSocketFactory.createSocket(addr, port);
			sslSocket.setSoTimeout(1000);
			sslSocket.startHandshake();
			
			OutputStream os = sslSocket.getOutputStream();
			os.write(msg1.getBytes());
			
			StringBuilder sb = new StringBuilder();
			BufferedReader br = new BufferedReader(new InputStreamReader(sslSocket.getInputStream()));
			int line;
			
			sb.append("[");
			while ((line = br.read()) > 0) {
				sb.append((char)line);
			}
			sb.append(",");
			os.write(msg2.getBytes());
			while ((line = br.read()) > 0) {
				sb.append((char)line);
			}
			sb.append("]");
			
			sockResult = sb.toString().trim();
			
			sslSocket.close();
		} catch (IOException e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		} catch (Exception e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		}
		
		return sockResult;
	}
	
	public static String nasyncRequestTest(int port, String addr) throws UnknownHostException {
		//HashMap<String, String> config = ConfigUtil.getConfigData("web", "rpcServer");
		String rpcResult = "fail";
		TTransport transport = null;
		try {
		
		HashMap<String, String> jksconfig = ConfigUtil.getConfigData("web", "jksConfig");
        
		//SSLTransportParameters 설정
		TSSLTransportParameters params = new TSSLTransportParameters();
		
		params.setTrustStore(jksconfig.get("trustStore"),jksconfig.get("password"), null, "PKCS12");
		
		// Thrift Transport 설정
        transport = TSSLTransportFactory.getClientSocket(addr, port, 1000, params);
        
        TProtocol protocol = new TBinaryProtocol(transport);
        
        protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");

        Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
        
        String connCount = prox2Comm.Connection();
        String sysStat = prox2Comm.SysinfoHwstat();
        
        logger.info("conncount : {}, sysStat : {}", connCount, sysStat);
       
        if(connCount.contains("error") || sysStat.contains("error")) {
        	rpcResult = "fail";
        }
        
        logger.info("rpcResult : " + rpcResult);
        
        rpcResult = sysStat;
		} catch (TException x) {
			logger.error("TException Err : "+x);
			rpcResult = "error";
        } catch (NumberFormatException e) {
        	logger.error("NumberFormatException Err : "+e);
        	rpcResult = "error";
        } catch (Exception e) {
			logger.error("Exception Err : "+e);
			rpcResult = "error";
		}	
		  finally {
            if (transport != null) {
                transport.close();
            }
        }
		return rpcResult;
	}

}
