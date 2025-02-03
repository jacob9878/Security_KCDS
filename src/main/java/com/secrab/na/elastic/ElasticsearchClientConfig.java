package com.secrab.na.elastic;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.sql.DataSource;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ElasticsearchClientConfig {
	private static String HOST = "127.0.0.1";
	private static int PORT = 1026;
	private static String ID = "elastic"; 
	private static String PW = "korea212$";
	private SSLContext sslContext;
	
	@Autowired
    @Resource(name = "datasource")
    private DataSource datasource;

	@Bean(name = "naESConn")
	@Primary
    ElasticsearchClient getJavaApiClient() {
    	HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
    	HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
		try {
			HOST = CommonUtil.getHostAddr(map.get("host"));
		} catch (UnknownHostException e) {
			e.printStackTrace();
		}
		
		PORT = CommonUtil.getStringtoIntDefault(map.get("port"), PORT);
		ID = CommonUtil.getStringDefault(map.get("user"), ID);
		PW = CommonUtil.getStringDefault(map.get("password"), PW);
		
		final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
		credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
		try {
			KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
           InputStream clientCertStream = new FileInputStream(new File(keyMap.get("ssl-p12")));
           keystore.load(clientCertStream, keyMap.get("ssl-password").toCharArray());
           KeyManagerFactory kmf =KeyManagerFactory.getInstance("SunX509");
           kmf.init(keystore, keyMap.get("ssl-password").toCharArray());
           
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
		
		// client 설정 
		RestClient restClient = RestClient.builder( 
				new HttpHost(HOST, PORT, "https"))
				.setHttpClientConfigCallback(httpClientBuilder -> 
					httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider)
						.setSSLContext(sslContext)
						.setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE))
				.build(); 
		
        ObjectMapper mapper = new ObjectMapper()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .registerModule(new JavaTimeModule());

        ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
        
        return new ElasticsearchClient(transport);
    }
    
	
	@Qualifier("cdsESConn")
	@Bean
    ElasticsearchClient getCDSJavaApiClient() {
    	HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
    	HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
    	
    	String sql = "SELECT"
        		+ "			SUBSTRING_INDEX(ip, ',', 1) as cds_ip"
        		+ "		FROM kcds_ip"
        		+ "		WHERE direct = 1";
        ResultSet rs = null;
        String cdsIp = "";
        try (Connection connection = datasource.getConnection()){
        	Statement statement = connection.createStatement();
        	rs = statement.executeQuery(sql);
        	
        	while (rs.next()) {
        		cdsIp = rs.getString("cds_ip");
			}
        	statement.close();
        	
        	HOST = CommonUtil.getHostAddr(cdsIp);
		} catch (UnknownHostException e) {
    		e.printStackTrace();
    	} catch (Exception e) {
			e.printStackTrace();
		}
		PORT = CommonUtil.getStringtoIntDefault(map.get("port"), PORT);
		ID = CommonUtil.getStringDefault(map.get("user"), ID);
		PW = CommonUtil.getStringDefault(map.get("password"), PW);
    	
    	final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
    	credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
    	
    	try {
    		KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
            InputStream clientCertStream = new FileInputStream(new File(keyMap.get("ssl-p12")));
            keystore.load(clientCertStream, keyMap.get("ssl-password").toCharArray());
            KeyManagerFactory kmf =KeyManagerFactory.getInstance("SunX509");
            kmf.init(keystore, keyMap.get("ssl-password").toCharArray());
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
    	}catch (Exception e) {
    		e.printStackTrace();
		}
    	
    	// client 설정 
    	RestClient restClient = RestClient.builder( 
    			new HttpHost(HOST, PORT, "https"))
    			.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)).build(); 
    	
    	ObjectMapper mapper = new ObjectMapper()
    			.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
    			.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
    			.registerModule(new JavaTimeModule());
    	
    	ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
    	
    	return new ElasticsearchClient(transport);
    }
}
