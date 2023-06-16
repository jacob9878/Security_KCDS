package com.secrab.na.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.UnknownHostException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;


public class MultiThreadUtil {
	
	public static AtomicReference<String> atomicCdsHData = new AtomicReference<>();
	public static AtomicReference<String> atomicNaHData = new AtomicReference<>();
	public static AtomicReference<String> atomicCdsNData = new AtomicReference<>();
	public static AtomicReference<String> atomicNaNData = new AtomicReference<>();
	public static Thread cdsHThread;
	public static Thread naHThread;
	public static Thread cdsNThread;
	public static Thread naNThread;
	
	public static void start(String cdsIp, String naIp, int pairMode) {
		cdsHThread = new Thread(() -> {
			createThread(1022, "si hwstat\n", cdsIp, 1);
		});
		cdsHThread.start();
		
		naHThread = new Thread(() -> {
			String[] msgArr = {"conn count\n", "si hwstat\n"};
			
			createThreadMultiCommand(1022, msgArr, naIp);
		});
		naHThread.start();
		
		cdsNThread = new Thread(() -> {
			createThread(1023, "si hwstat\n", cdsIp, 3);
		});
		cdsNThread.start();
		
		//na pair mode 0 : single, 1: pair
		if(pairMode > 0) {
			naNThread = new Thread(() -> {
				createThread(1023, "si hwstat\n", naIp, 4);
			});
			naNThread.start();
		}
	}
	
	public static void createThread(int port, String msg, String addr, int mode) {
		int connTimeout = 2000;
		StringBuilder sb = new StringBuilder();
		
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
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void createThreadMultiCommand(int port, String[] msgArr, String addr) {
		int connTimeout = 2000;
		StringBuilder sb = new StringBuilder();
		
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
				BufferedReader br = new BufferedReader(new InputStreamReader(sslSocket.getInputStream()));
				int line;
				
				sb.append("[");
				for(int i = 0; i < msgArr.length; i++) {
					os.write(msgArr[i].getBytes());
					while ((line = br.read()) > 0) {
						sb.append((char)line);
					}
				}
				sb.append("]");
				
				atomicNaHData.getAndSet(sb.toString().trim()); //data update
				
				sb.setLength(0); //sb init
				sleep(1, sslSocket);
			}
		} catch (IOException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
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
