package com.secrab.na.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.UnknownHostException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;



@Controller
public class SocketUtil {
	private static Logger logger = LoggerFactory.getLogger(SocketUtil.class);
	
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
	
	/**
     * Socket 동기화
	 * @throws UnknownHostException 
     */
	public static String syncRequest(int port, String msg, String addr) throws UnknownHostException {
		return syncRequest(port, msg, 1, addr);
	}
	
	public static String syncRequest(int port, String msg, int connTimeout, String addr) throws UnknownHostException {
		addr = (addr.equals("")) ? CommonUtil.getHostAddr("localhost") : addr;
		String sockResult = "fail";
		connTimeout = connTimeout*1000;
		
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
		} catch (IOException e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		} catch (Exception e) {
			logger.error("socketTest Err : "+e);
			sockResult = "error";
		}
		
		//logger.info("socketTest End");
		
		return sockResult;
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
		
		//logger.info("socketTest End");
		
		return sockResult;
	}
}
