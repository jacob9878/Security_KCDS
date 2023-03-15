package com.secrab.na.elastic;

import java.net.UnknownHostException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;

import javax.net.ssl.SSLContext;

import jakarta.annotation.Resource;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.ssl.SSLContexts;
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
import com.zaxxer.hikari.HikariDataSource;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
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
    private HikariDataSource datasource;

	@Bean(name = "naESConn")
	@Primary
    ElasticsearchClient getJavaApiClient() {
    	HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
		try {
			HOST = CommonUtil.getHostAddr(map.get("host"));
		} catch (UnknownHostException e) {
			e.printStackTrace();
		}
		PORT = Integer.parseInt(map.get("port"));
		ID = map.get("user");
		PW = map.get("password");
		
		final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
		credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
		
		try {
			sslContext = SSLContexts.custom().useProtocol("SSL").loadTrustMaterial(null, new TrustStrategy() {
				@Override
				public boolean isTrusted(X509Certificate[] chain, String authType) throws CertificateException {
					return true;
				}
			}).build();
		} catch (KeyManagementException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (KeyStoreException e) {
			// TODO Auto-generated catch block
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
    
	
	@Qualifier("cdsESConn")
	@Bean
    ElasticsearchClient getCDSJavaApiClient() {
    	HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
    	
    	String sql = "SELECT value FROM proxy_config WHERE pkey = 'cds_ip'";
        ResultSet rs = null;
        String cdsIp = "";
        try (Connection connection = datasource.getConnection()){
        	Statement statement = connection.createStatement();
        	rs = statement.executeQuery(sql);
        	
        	while (rs.next()) {
        		cdsIp = rs.getString("value");
			}
        	statement.close();
        	
        	HOST = CommonUtil.getHostAddr(cdsIp);
		} catch (UnknownHostException e) {
    		e.printStackTrace();
    	} catch (Exception e) {
			e.printStackTrace();
		}

        PORT = Integer.parseInt(map.get("port"));
    	ID = map.get("user");
    	PW = map.get("password");
    	
    	final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
    	credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
    	
    	try {
    		sslContext = SSLContexts.custom().useProtocol("SSL").loadTrustMaterial(null, new TrustStrategy() {
    			@Override
    			public boolean isTrusted(X509Certificate[] chain, String authType) throws CertificateException {
    				return true;
    			}
    		}).build();
    	} catch (KeyManagementException e) {
    		// TODO Auto-generated catch block
    		e.printStackTrace();
    	} catch (NoSuchAlgorithmException e) {
    		// TODO Auto-generated catch block
    		e.printStackTrace();
    	} catch (KeyStoreException e) {
    		// TODO Auto-generated catch block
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
