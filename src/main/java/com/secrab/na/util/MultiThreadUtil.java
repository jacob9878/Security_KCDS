package com.secrab.na.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TMultiplexedProtocol;
import org.apache.thrift.protocol.TProtocol;
import org.apache.thrift.transport.TSSLTransportFactory;
import org.apache.thrift.transport.TSSLTransportFactory.TSSLTransportParameters;
import org.apache.thrift.transport.TTransport;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import na_proxy2.Proxy2Comm;

//import ch.qos.logback.classic.Logger;


public class MultiThreadUtil {
	
	public static AtomicReference<Object> atomicCdsHData = new AtomicReference<>();
	public static AtomicReference<HashMap<String, Object>> atomicNaHData = new AtomicReference<>();
	public static AtomicReference<Object> atomicCdsNData = new AtomicReference<>();
	public static AtomicReference<Object> atomicNaNData = new AtomicReference<>();
	public static Thread cdsHThread;
	public static Thread naHThread;
	public static Thread cdsNThread;
	public static Thread naNThread;
	public static int connTimeout = 1000;
	
	private static Logger logger = LoggerFactory.getLogger(MultiThreadUtil.class);
	
	public static void start(String cdsIp, String naIp, int pairMode) {
		cdsHThread = new Thread(() -> {
			createThread(1022, cdsIp, 1);
		});
		cdsHThread.start();
		
		
		naHThread = new Thread(() -> { 
			//String[] msgArr = {"conn count\n","si hwstat\n"};
			createThreadMultiCommand(1022, naIp, ConstUtil.CONNECT_FAIL_CNT4); 
		}); 
		naHThread.start();
		
		cdsNThread = new Thread(() -> {
			createThread(1023, cdsIp, 3);
		});
		cdsNThread.start();
		
		//na pair mode 0 : single, 1: pair
		if(pairMode > 0) {
			naNThread = new Thread(() -> {
				//napaircreateThread(1033, cdsIp, 4);
				createThreadMultiCommand(1033, cdsIp, ConstUtil.CONNECT_FAIL_CNT4);
			});
			naNThread.start();
		}
	}
	
	public static void createThread(int port,String addr, int mode) {
		new Thread(() -> {
			//int connTimeout = 2000;
			int failCnt=0; // 재접속 요청 시간 통제 최대 10초 대기
			StringBuilder sb = new StringBuilder();
			String [] msgs = {"si hwstat\n"};
			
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
					SSLSocket sslSocket = null;
					while(true) {
						try {
							if(sslSocket == null || sslSocket.isClosed()) {
								failCnt++;
								if ( failCnt > 1 ) {
									logger.info("Server Connect Fail then Start (mode : "+mode+") >>>>>>>>>>>>>"+(failCnt-1));
		                            failCnt = ( failCnt > 10 ? 10 : failCnt);
		                            try {
										Thread.sleep(1000 * failCnt);
									} catch (InterruptedException e) {
										e.printStackTrace();
									}
		                         }
								SSLContext sc = SSLContext.getInstance("SSL");
								sc.init(null, tm, new java.security.SecureRandom());
								SSLSocketFactory sslSocketFactory = sc.getSocketFactory();
								sslSocket = (SSLSocket) sslSocketFactory.createSocket(addr, port);
								sslSocket.setSoTimeout(connTimeout);
								sslSocket.startHandshake();
							}else {
								failCnt = 1;
								while (sslSocket.isConnected()) {
									for (String msg : msgs) {
										OutputStream os = sslSocket.getOutputStream();
										os.write(msg.getBytes());
										
										BufferedReader br = new BufferedReader(new InputStreamReader(sslSocket.getInputStream()));
										int line;
										
										while ((line = br.read()) > 0) {
											sb.append((char)line);
										}
										switch (mode) {
										case 1: //cds H 
											atomicCdsHData.getAndSet(sb.toString().trim()); //data update
											break;
										case 3: //cds N 
											atomicCdsNData.getAndSet(sb.toString().trim()); //data update
											break;
										case 4: //na N 
											atomicNaNData.getAndSet(sb.toString().trim()); //data update
											break;
										}
										sb.setLength(0); //sb init
										sleep(1, sslSocket);
									}
								} 
							}
						} catch (NoSuchAlgorithmException e) {
							logger.debug("Error NoSuchAlgorithmException.");
						} catch (KeyManagementException e) {
							logger.debug("Error KeyManagementException.");
						} catch (IOException e) {
							if ( sslSocket!= null) {
								try {
									sslSocket.close();
								} catch (IOException e1) {
									e1.printStackTrace();
								}
							}
							logger.debug("Error IOException.(mode : "+mode+")"+e.getMessage());
						}
						catch (Exception e) {
							if ( sslSocket!= null) {
								try {
									sslSocket.close();
								} catch (IOException e1) {
									e1.printStackTrace();
								}
							}
							logger.debug("Error Socket is disconnected. (mode : "+mode+")"+e.getMessage());
						}
					}
		}).start();
	}
	
	public static void napaircreateThread(int port,String addr, int mode) {
		
		 TTransport transport = null;
		 try {
         	
             HashMap<String, String> jksconfig = ConfigUtil.getConfigData("web", "jksConfig");
             
             String trustStore = jksconfig.get("trustStore");
             
             String storePasswd = jksconfig.get("password");
             
             TSSLTransportParameters params = new TSSLTransportParameters();
             
             params.setTrustStore(trustStore, storePasswd, null, "PKCS12");

             transport = TSSLTransportFactory.getClientSocket(addr, port, 1000, params);
             
             TProtocol protocol = new TBinaryProtocol(transport);
             
             protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");
             
             Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
             
             String result = "";
             
             while(transport.isOpen()) {
                 JSONParser jsonParser = new JSONParser();
                 HashMap<String, Object> hashMap = new HashMap<String, Object>();
                 
                 result = prox2Comm.SysinfoHwstat();
                 hashMap.put("sysinfo", jsonParser.parse(result.trim()));
                 atomicNaNData.getAndSet(hashMap);
                // logger.info("RPC : "+hashMap.toString());
             }
             
		 }catch (TException x) {
             x.printStackTrace();
         } catch (NumberFormatException e) {
             e.printStackTrace();
         } catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
             if (transport != null) {
                 transport.close();
             }
         }
	}
	public static void createThreadMultiCommand(int port, String addr, int failCnts) {
        new Thread(() -> {
        		
              int failCnt=0; // 재접속 요청 시간 통제 최대 10초 대기
            
              TTransport transport = null;
               
              HashMap<String, String> jksconfig = ConfigUtil.getConfigData("web", "jksConfig");
                
              String trustStore = jksconfig.get("trustStore");
                
              String storePasswd = jksconfig.get("password");
                
              TSSLTransportParameters params = new TSSLTransportParameters();
              params.setTrustStore(trustStore, storePasswd, null, "PKCS12");
                
              while(true) {
                 try {
                      logger.debug("transport process start!!");
                      if(transport == null || !transport.isOpen()) {
                         if ( failCnt > 0 ) {
                            failCnt = ( failCnt > 10 ? 10 : failCnt);
                            Thread.sleep(1000 * failCnt);
                         } 
                         transport = TSSLTransportFactory.getClientSocket(addr, port, connTimeout, params);
                      }else {
                         TProtocol protocol = new TBinaryProtocol(transport);
                         
                         protocol = new TMultiplexedProtocol(protocol, "Proxy2Comm");
                         
                         Proxy2Comm.Client prox2Comm = new Proxy2Comm.Client(protocol);
                         
                         String result = "";
                      
                         result = prox2Comm.Connection();
      
                         JSONParser jsonParser = new JSONParser();
                         HashMap<String, Object> hashMap = new HashMap<String, Object>();
                         hashMap.put("connection", jsonParser.parse(result.trim()));

                         atomicNaHData.getAndSet(hashMap);
                         
                         result = prox2Comm.SysinfoHwstat();
                         hashMap.put("sysinfo", jsonParser.parse(result.trim()));
                         
                         atomicNaHData.getAndSet(hashMap);

                         Thread.sleep(1000);
                      }
                   } catch (TException x) {
                	   logger.error("TException : " + x.getMessage()+", cause : " + x.getCause());
                	   transport.close();
                	   failCnt++;
                   } catch (NumberFormatException e) {
                	   logger.error("NumberFormatException : "+ e.getMessage()+", cause : " + e.getCause());
                	   transport.close();
                	   failCnt++;
                   } catch (ParseException e) {
                	   logger.error("ParseException : " + e.getMessage()+", cause : " + e.getCause());
                	   transport.close();
                	   failCnt++;
                   } catch (InterruptedException e) {
                 logger.error("InterruptedException : " + e.getMessage() +", cause : " + e.getCause());
                 transport.close();
                //failCnt++;
              }catch (Exception e) {
                      logger.error("InterruptedException : " + e.getMessage() +", cause : " + e.getCause());
                 transport.close();
                 //failCnt++;
              }
                }
        }).start();
}
	
	public static Thread getCdsHThread() {
		return cdsHThread;
	}
	
	public static Thread getNaHThread() {
		return naHThread;
	}
	
	public static Thread getCdsNThread() {
		return cdsNThread;
	}
	
	public static Thread getNaNThread() {
		return naNThread;
	}
	
	public static void interrupt(Thread thread) {
		thread.interrupt();
	}
	
	public static void sleep(long millis, SSLSocket sslSocket) throws IOException {
	    try {
	        TimeUnit.SECONDS.sleep(millis);
	    } catch (InterruptedException e) {
	    	sslSocket.close();
	    } 
	}
	
	public static void main(String args[]) throws UnknownHostException, InterruptedException{
		String addr = "192.168.0.117";
		String msg = "si hwstat\n";
		int port = 1022;
		int connTimeout = 2000;
		
		StringBuilder sb = new StringBuilder();
		
		Thread thread = new Thread(() -> {
	    	try {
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
				
				SSLSocket sslSocket = (SSLSocket) sslSocketFactory.createSocket(addr, port);
				sslSocket.setSoTimeout(connTimeout);
				sslSocket.startHandshake();
				
				while(!sslSocket.isClosed()) {
					OutputStream os = sslSocket.getOutputStream();
					os.write(msg.getBytes());
					
					BufferedReader br = new BufferedReader(new InputStreamReader(sslSocket.getInputStream()));
					int line;
					
					while ((line = br.read()) > 0) {
						sb.append((char)line);
					}
					
					atomicCdsHData.getAndSet(sb.toString().trim()); //data update
					sb.setLength(0); //sb init
					sleep(1, sslSocket);
				}
			} catch (IOException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
		
		thread.start();
		
        Thread.sleep(5000);
        //thread.interrupt();
        Thread t = thread;
		interrupt(t);
        
        System.out.println("=======================");
        System.out.println(atomicCdsHData.get());
	}
}
