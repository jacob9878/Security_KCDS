package com.secrab.na.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TMultiplexedProtocol;
import org.apache.thrift.protocol.TProtocol;
import org.apache.thrift.transport.TTransport;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import na_proxy2.Proxy2Comm;

@Controller
public class SocketUtil {
	private static Logger logger = LoggerFactory.getLogger(SocketUtil.class);
	
	public static int connTimeout = 5;
	
	public static String handleRequest (int port, String addr) throws UnknownHostException{
		addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		String sockResult = "fail";
//		connTimeout = connTimeout*1000;
		String[] command = {
                "openssl", 
                "s_client", 
                "-sctp", "-dtls", 
                "-noservername", "-quiet",
                "-verify_quiet", addr+":"+Integer.toString(port)
            }; // 예제 명령어

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true); // 오류 스트림을 표준 출력과 합침
		
		try {
			logger.debug("handleRequest INFO :: Connect IP : "+addr+"/ Port : "+port+" / Command : "+command);
			// 프로세스 실행
            Process process = processBuilder.start();
            // 프로세스의 입력 스트림 (명령어 실행 후 입력값 전달)
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
			writer.write("quit\n");
            writer.flush(); // 반드시 flush() 호출하여 입력이 전달되도록 함

            int exitCode = process.waitFor();
            logger.debug("OpenSSL 실행 종료, 종료 코드: " + exitCode);
			sockResult = "success";
			//logger.info("Socket Result :: "+sockResult);
//			sslSocket.close();
		} catch (IOException e) {
			logger.error("handleRequest socketTest Err : "+e);
			sockResult = "error";
		} catch (Exception e) {
			logger.error("handleRequest socketTest Err : "+e);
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
			// Thrift Transport 설정
            transport = TSSLTransportFactory.getClientSocket(addr, port, 0);
            TProtocol protocol = new TBinaryProtocol(transport);
            
            protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");

            Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
            
			rpcResult = prox2Comm.HeartBeat();
			
			if(rpcResult.contains("ok")) {
				rpcResult = "success";
			}
			
			logger.debug("rpcResult : {}", rpcResult);
            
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
	public static String nasyncRequest(int port, int type, String addr, int failCnt) throws UnknownHostException {
		return nasyncRequest(port, type, connTimeout, addr, failCnt);
	}
	
	public static String policySyncRequest(int port, String[] msg, int connTimeout, String addr) throws UnknownHostException {
		addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		StringBuilder sb = new StringBuilder();
		String sockResult = "fail";
//		connTimeout = connTimeout*1000;
		String[] command = {
                "openssl", 
                "s_client", 
                "-sctp", "-dtls", 
                "-noservername", "-quiet",
                "-verify_quiet", addr+":"+Integer.toString(port)
            }; // 예제 명령어

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true); // 오류 스트림을 표준 출력과 합침
		
		try {
			logger.debug("policySyncRequest INFO :: Connect IP : "+addr+"/ Port : "+port+" / Command : "+command);
			// 프로세스 실행
            Process process = processBuilder.start();

            // 프로세스의 출력 읽기 (명령어 실행 결과 확인)
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            // 프로세스의 입력 스트림 (명령어 실행 후 입력값 전달)
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
            
            for (String msgCommand : msg) {
	            writer.write(msgCommand);
	            writer.flush(); // 반드시 flush() 호출하여 입력이 전달되도록 함
	         // 출력 결과 읽기
	            String line, fullText="";
	            while ((line = reader.readLine()) != null) {
	            	fullText+=line;
	            	if ( line.equals("}")) {
	            		break;
	            	}
	            }
				sb.append(fullText);
				JSONParser jsonParser = new JSONParser();
	            JSONObject inJsonObject = (JSONObject) jsonParser.parse(sb.toString().trim());
	            sockResult = inJsonObject.get("result").toString();
				
	            if(!sockResult.equals("ok")) {
	            	sockResult = msg + ": fail";
	            }else {
	            	sockResult = "success";
	            }
	    		logger.debug("final sockResult : " + sockResult);  
            }
			writer.write("quit\n");
            writer.flush(); // 반드시 flush() 호출하여 입력이 전달되도록 함

            int exitCode = process.waitFor();
            logger.debug("OpenSSL 실행 종료, 종료 코드: " + exitCode);

//			SSLSocketFactory sslSocketFactory = CustomSSLSocketFactory.getContext().getSocketFactory();
//			SSLSocket sslSocket = (SSLSocket) sslSocketFactory.createSocket(addr, port);
//			sslSocket.setSoTimeout(connTimeout);
//			sslSocket.startHandshake();
//			
//			OutputStream os = sslSocket.getOutputStream();
//			
//			for (String msgCommand : msg) {
//				os.write(msgCommand.getBytes());
//				BufferedReader br = new BufferedReader(new InputStreamReader(sslSocket.getInputStream()));
//				int line;
//				
//				while ((line = br.read()) > 0) {
//					sb.append((char)line);
//				}
//				
//				JSONParser jsonParser = new JSONParser();
//	            JSONObject inJsonObject = (JSONObject) jsonParser.parse(sb.toString().trim());
//	            sockResult = inJsonObject.get("result").toString();
//				
//	            if(!sockResult.equals("ok")) {
//	            	sockResult = msg + ": fail";
//	            }else {
//	            	sockResult = "success";
//	            }
//	    		logger.debug("final sockResult : " + sockResult);  
//			
//			}
//			
//			sslSocket.close();
		}catch (SocketTimeoutException e) {
            System.err.println("policySyncRequest socketTest Err : Connect timed out after " + connTimeout + "ms");
            sockResult = "error";
        }catch (IOException e) {
			logger.error("policySyncRequest socketTest Err : "+e);
			sockResult = "error";
		}catch (Exception e) {
			logger.error("policySyncRequest socketTest Err : "+e);
			sockResult = "error";
		}

		return sockResult;
	}
	
	
	public static String syncRequest(int port, String msg, int connTimeout, String addr) throws UnknownHostException {
		addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		String sockResult = "fail";
		StringBuilder sb = new StringBuilder();
//		connTimeout = connTimeout*1000;
		String[] command = {
                "openssl", 
                "s_client", 
                "-sctp", "-dtls", 
                "-noservername", "-quiet",
                "-verify_quiet", addr+":"+Integer.toString(port)
            }; // 예제 명령어

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true); // 오류 스트림을 표준 출력과 합침
		
		try {
			// 프로세스 실행
            Process process = processBuilder.start();
    		logger.info("syncRequest INFO :: Connect IP : "+addr+"/ Port : "+port);
            // 프로세스의 출력 읽기 (명령어 실행 결과 확인)
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            // 프로세스의 입력 스트림 (명령어 실행 후 입력값 전달)
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
            
            writer.write(msg);
            writer.flush(); // 반드시 flush() 호출하여 입력이 전달되도록 함
         // 출력 결과 읽기
            String line, fullText="";;
            while ((line = reader.readLine()) != null) {
            	fullText+=line;
            	if ( line.equals("}")) {
            		break;
            	}
            }
			sb.append(fullText);
			writer.write("quit\n");
            writer.flush(); // 반드시 flush() 호출하여 입력이 전달되도록 함
            int exitCode = process.waitFor();
            logger.debug("OpenSSL 실행 종료, 종료 코드: " + exitCode);
            //process.destroy();
//			SSLSocketFactory sslSocketFactory = CustomSSLSocketFactory.getContext().getSocketFactory();
//			SSLSocket sslSocket = (SSLSocket) sslSocketFactory.createSocket(addr, port);
//			sslSocket.setSoTimeout(connTimeout);
//			sslSocket.startHandshake();
//			
//			OutputStream os = sslSocket.getOutputStream();
//			os.write(msg.getBytes());
//
//			BufferedReader br = new BufferedReader(new InputStreamReader(sslSocket.getInputStream()));
//			int line;
//			
//			while ((line = br.read()) > 0) {
//				sb.append((char)line);
//			}
			
			sockResult = sb.toString().trim();
			
//			sslSocket.close();
		}catch (SocketTimeoutException e) {
            System.err.println("syncRequest socketTest Err : Connect timed out after " + connTimeout + "ms");
            sockResult = "error";
        }catch (IOException e) {
			logger.error("syncRequest socketTest Err : "+e);
			sockResult = "error";
		}catch (Exception e) {
			logger.error("syncRequest socketTest Err : "+e);
			sockResult = "error";
		}
		
		//logger.info("socketTest End");
		
		return sockResult;
	}
	
	public static String naJsonFmtChk(int port, String msg, String addr, String json, String jsonSchema, String version_idx) {
		String rpcResult = "fail";
		
		TTransport transport = null;
        connTimeout = 1000; //ms
          
		try {
			// Thrift Transport 설정
            transport = TSSLTransportFactory.getClientSocket(addr, port, connTimeout);
            
            if ( transport != null && transport.isOpen()) {
	            TProtocol protocol = new TBinaryProtocol(transport);
	            
	            protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");
	
	            Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
	            
	            switch(msg) {
	            	case "JsonFmtSchemaCheck\n" : rpcResult = prox2Comm.JsonFmtSchemaCheck(json, jsonSchema);
	            	break;
	            	case "JsonFmtProtocolVersionCheck\n" : rpcResult = prox2Comm.JsonFmtProtocolVersionCheck(json, version_idx);
	            	break;
	            }
            }
            else {
            	logger.error("Can't open scoket!");
    			rpcResult = "error";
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
	
	@SuppressWarnings("resource")
	public static String nasyncRequest(int port, int type, int connTimeout, String addr, int failCnt){
		//int failCnt=0  ; 
		if ( addr == null ) {
			addr = "localhost";
		}
		addr = "192.168.0.102";
		TTransport transport = null;
        connTimeout = 1000; //ms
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
						ret = prox2Comm.Integrity("0").trim();
						break;
					}
					case ConstUtil.RPC_POLICY: {
						ret = prox2Comm.ReloadPolicy().trim();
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
					case ConstUtil.RPC_SWSTATUS: {
						ret = prox2Comm.SysinfoHwstat();
						break;
					}
					default:
						logger.error("Unexpected value: " + type);
						throw new IllegalArgumentException("Unexpected value: " + type);
					}
	               break;
	            }
            }
            Thread.sleep(1000);
            
		} catch (TException x) {
			logger.error("TException Err : " + x + "cause : "+ x.getCause() + ", getMessage : " + x.getMessage());
			ret = "error";
        } catch (NumberFormatException e) {
        	logger.error("NumberFormatException Err : "+e);
        	ret = "error";
        } catch (Exception e) {
			logger.error("Exception Err : "+e);
			ret = "error";
		}	
		  finally {
            if (transport != null) {
                transport.close();
            }
        }
		
		return ret;
	}
	
	public static String syncRequestTest(int port, String addr) throws UnknownHostException {
		addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		String sockResult = "fail";
		String[] msgs = {"conn count\n","si hwstat\n", "quit\n"};
		StringBuilder sb = new StringBuilder();
		
		String[] command = {
                "openssl", 
                "s_client", 
                "-sctp", "-dtls", 
                "-noservername", "-quiet",
                "-verify_quiet", addr+":"+Integer.toString(port)
            }; // 예제 명령어

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true); // 오류 스트림을 표준 출력과 합침
		
		try {
			logger.debug("syncRequestTest INFO :: Connect IP : "+addr+"/ Port : "+port);
			// 프로세스 실행
            Process process = processBuilder.start();

            // 프로세스의 출력 읽기 (명령어 실행 결과 확인)
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            
            // 프로세스의 입력 스트림 (명령어 실행 후 입력값 전달)
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
            
            for (String msg : msgs) {
            	writer.write(msg);
                writer.flush(); // 반드시 flush() 호출하여 입력이 전달되도록 함
             // 출력 결과 읽기
                String line, fullText="";
                while ((line = reader.readLine()) != null) {
                	fullText+=line;
                	if ( line.equals("}")) {
                		break;
                	}
                }
    			sb.append(fullText);
    			sb.append(",");
			}

            int exitCode = process.waitFor();
            logger.debug("OpenSSL 실행 종료, 종료 코드: " + exitCode);
//			SSLSocketFactory sslSocketFactory = CustomSSLSocketFactory.getContext().getSocketFactory();
//			SSLSocket sslSocket = (SSLSocket ) sslSocketFactory.createSocket(addr, port);
//			sslSocket.setSoTimeout(1000);
//			sslSocket.startHandshake();
//			
//			OutputStream os = sslSocket.getOutputStream();
//			os.write(msg1.getBytes());
//			os.write(msg2.getBytes());
//			while ((line = br.read()) > 0) {
//				sb.append((char)line);
//			}
//			sb.append("]");
            System.out.println("Socket Result :::::::::::::"+sockResult);
			sockResult = sb.toString().trim();
//			sslSocket.close();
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
		
		String rpcResult = "fail";
		TTransport transport = null;
		try {
		// Thrift Transport 설정
        transport = TSSLTransportFactory.getClientSocket(addr, port, 1000);
        
        TProtocol protocol = new TBinaryProtocol(transport);
        
        protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");

        Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
        
        String connCount = prox2Comm.Connection();
        String sysStat = prox2Comm.SysinfoHwstat();
        
        logger.info("conncount : {}, sysStat : {}", connCount, sysStat);
       
        if(connCount.contains("error") || sysStat.contains("error")) {
        	rpcResult = "fail";
        }
        
        logger.debug("rpcResult : " + rpcResult);
        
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
