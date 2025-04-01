package com.secrab.na.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.protocol.TMultiplexedProtocol;
import org.apache.thrift.protocol.TProtocol;
import org.apache.thrift.transport.TTransport;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import na_proxy2.Proxy2Comm;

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
			String [] msgs = {"si hwstat\n"};
			String[] command = {
	                "openssl", 
	                "s_client", 
	                "-sctp", "-dtls", 
	                "-noservername", "-quiet",
	                "-verify_quiet", addr+":"+Integer.toString(port)
	            }; // 예제 명령어
			//SSLSocket sslSocket = null;
			ProcessBuilder processBuilder = new ProcessBuilder(command);
			processBuilder.redirectErrorStream(true); // 오류 스트림을 표준 출력과 합침
			Process process = null;
			// 프로세스의 출력 읽기 (명령어 실행 결과 확인)
            BufferedReader reader = null;
            // 프로세스의 입력 스트림 (명령어 실행 후 입력값 전달)
            BufferedWriter writer = null;
            
			while(true) {
				try {
					process = processBuilder.start();
					reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
					writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
					
					if( !process.isAlive()) {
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
//						SSLSocketFactory sslSocketFactory = CustomSSLSocketFactory.getContext().getSocketFactory();
//						sslSocket = (SSLSocket) sslSocketFactory.createSocket(addr, port);
//						sslSocket.setSoTimeout(connTimeout);
//						sslSocket.startHandshake();
					}else {
						failCnt = 1;
//						while (process.isAlive()) {
						writer.write(msgs[0].toString());
			            writer.flush(); // 반드시 flush() 호출하여 입력이 전달되도록 함
			            
			            String line;
			            String fullText="";
			            while ((line = reader.readLine()) != null) {
			            	fullText+=line;
			            	if ( line.trim().equals("}")) {
			            		break;
			            	}
			            }
//							for (String msg : msgs) {
//								OutputStream os = sslSocket.getOutputStream();
//								os.write(msg.getBytes());
//								
//								BufferedReader br = new BufferedReader(new InputStreamReader(sslSocket.getInputStream()));
//								int line;
//								
//								while ((line = br.read()) > 0) {
//									sb.append((char)line);
//								}
						switch (mode) {
						case 1: //cds H 
							atomicCdsHData.getAndSet(fullText.trim()); //data update
							break;
						case 3: //cds N 
							atomicCdsNData.getAndSet(fullText.trim()); //data update
							break;
						}
						writer.write("quit\n");
			            writer.flush(); // 반드시 flush() 호출하여 입력이 전달되도록 함
			            Thread.sleep(1000);
//								sb.setLength(0); //sb init
//								sleep(1, sslSocket);
//							}
//						} 
			            int exitCode = process.waitFor();
			            logger.debug("OpenSSL 실행 종료, 종료 코드: " + exitCode);
					}
				} catch (IOException e) {
//					if ( sslSocket!= null) {
//						try {
//							sslSocket.close();
//						} catch (IOException e1) {
//							e1.printStackTrace();
//						}
//					}
					logger.error("Error IOException.(mode : "+mode+")"+e.getMessage());
		            try {
						Thread.sleep(10000);
					} catch (InterruptedException e1) {
						e1.printStackTrace();
					}
				}
				catch (Exception e) {
//					if ( sslSocket!= null) {
//						try {
//							sslSocket.close();
//						} catch (IOException e1) {
//							e1.printStackTrace();
//						}
//					}
					logger.error("Error Socket is disconnected. (mode : "+mode+")"+e.getMessage());
				}
			}
		}).start();
	}
	
	public static void napaircreateThread(int port,String addr, int mode) {
		
		 TTransport transport = null;
		 try {
             transport = TSSLTransportFactory.getClientSocket(addr, port, 1000);
             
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
                
              while(true) {
                 try {
                      logger.debug("transport process start!!");
                      if(transport == null || !transport.isOpen()) {
                         if ( failCnt > 0 ) {
                            failCnt = ( failCnt > 10 ? 10 : failCnt);
                            Thread.sleep(1000 * failCnt);
                         } 
                         transport = TSSLTransportFactory.getClientSocket(addr, port, connTimeout);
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
				SSLSocketFactory sslSocketFactory = CustomSSLSocketFactory.getContext().getSocketFactory();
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
