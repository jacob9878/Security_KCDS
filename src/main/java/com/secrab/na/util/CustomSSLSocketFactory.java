package com.secrab.na.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.security.KeyFactory;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;

import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.bouncycastle.util.encoders.Base64;

public class CustomSSLSocketFactory extends SSLSocketFactory {
    private static SSLSocketFactory sslSocketFactory;

    public CustomSSLSocketFactory() {
    	try {
			sslSocketFactory = CustomSSLSocketFactory.getContext().getSocketFactory();
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
    
    /**
     * keystore 설정
     * @param kmf
     * @return
     */
    public static SSLContext getContext(KeyManager[] kmf) {
		SSLContext sslContext = null;
		try {
           TrustManager[] trustManagerFactory = new TrustManager[] { new X509TrustManager() {

	    		public X509Certificate[] getAcceptedIssuers() {
	    			return null;
	    		}

	    		public void checkClientTrusted(X509Certificate[] certs, String authType) {
	    		}

	    		public void checkServerTrusted(X509Certificate[] certs, String authType) {}
	    	} };
            sslContext = SSLContext.getInstance("SSL");
			sslContext.init(kmf, trustManagerFactory, new SecureRandom());
		} catch (KeyManagementException e) {
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return sslContext;
	}
    
    /**
     * keystore, truststore 자동 설정
     * @return
     */
    public static SSLContext getContext() {
		SSLContext sslContext = null;
		try {
			FileInputStream certInputStream = new FileInputStream(ConstUtil.CERT_DIR+ConstUtil.CLIENT_CERT);
	        CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
	        X509Certificate clientCert = (X509Certificate) certFactory.generateCertificate(certInputStream);
	        String key = new String(Files.readAllBytes(new File(ConstUtil.CERT_DIR+ConstUtil.CLIENT_KEY).toPath()), Charset.defaultCharset());
		    String privateKeyPEM = key
		      .replace("-----BEGIN PRIVATE KEY-----", "")
		      .replaceAll(System.lineSeparator(), "")
		      .replace("-----END PRIVATE KEY-----", "");

		    byte[] encoded = Base64.decode(privateKeyPEM);

		    KeyFactory keyFactory = KeyFactory.getInstance("EC");
		    PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encoded);
	        PrivateKey privateKey = keyFactory.generatePrivate(keySpec);
			KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
	        keyStore.load(null, null);
	        keyStore.setKeyEntry("client", privateKey, null, new X509Certificate[]{clientCert});
           KeyManagerFactory kmf =KeyManagerFactory.getInstance("SunX509");
           kmf.init(keyStore, "".toCharArray());
           
           
           TrustManager[] trustManagerFactory = new TrustManager[] { new X509TrustManager() {

	    		public X509Certificate[] getAcceptedIssuers() {
	    			return null;
	    		}

	    		public void checkClientTrusted(X509Certificate[] certs, String authType) {
	    		}

	    		public void checkServerTrusted(X509Certificate[] certs, String authType) {}
	    	} };
            sslContext = SSLContext.getInstance("SSL");
			sslContext.init(kmf.getKeyManagers(), trustManagerFactory, new SecureRandom());
		} catch (KeyManagementException e) {
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (KeyStoreException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return sslContext;
	}
    
	@Override
	public String[] getDefaultCipherSuites() {
		return null;
	}

	@Override
	public String[] getSupportedCipherSuites() {
		return null;
	}

	@Override
	public Socket createSocket() throws IOException {
		return sslSocketFactory.createSocket();
	}
	
	@Override
	public Socket createSocket(Socket s, String host, int port, boolean autoClose) throws IOException {
		return sslSocketFactory.createSocket(host, port);
	}

	@Override
	public Socket createSocket(String host, int port) throws IOException, UnknownHostException {
		return sslSocketFactory.createSocket(host, port);
	}

	@Override
	public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
			throws IOException, UnknownHostException {
		return sslSocketFactory.createSocket(host, port);
	}

	@Override
	public Socket createSocket(InetAddress host, int port) throws IOException {
		return sslSocketFactory.createSocket(host, port);
	}

	@Override
	public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort)
			throws IOException {
		return sslSocketFactory.createSocket(address, port);
	}
}
