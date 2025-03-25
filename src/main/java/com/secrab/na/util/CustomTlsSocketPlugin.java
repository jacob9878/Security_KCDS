package com.secrab.na.util;

import java.io.File;
import java.io.FileInputStream;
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
import java.sql.SQLException;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.bouncycastle.util.encoders.Base64;
import org.mariadb.jdbc.Configuration;
import org.mariadb.jdbc.export.ExceptionFactory;
import org.mariadb.jdbc.plugin.TlsSocketPlugin;
import org.springframework.stereotype.Service;

@Service
public class CustomTlsSocketPlugin implements TlsSocketPlugin {

	public CustomTlsSocketPlugin() {
    }
	@Override
	public String type() {
		return "Custom";
	}

	@Override
	public SSLSocketFactory getSocketFactory(Configuration conf, ExceptionFactory exceptionFactory)
			throws SQLException {
		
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
		return sslContext.getSocketFactory();
	}

	@Override
	public void verify(String host, SSLSession sslSession, long serverThreadId) throws SSLException {
	}
}
