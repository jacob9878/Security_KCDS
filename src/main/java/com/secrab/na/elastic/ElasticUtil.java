package com.secrab.na.elastic;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Authenticator;
import java.net.ConnectException;
import java.net.PasswordAuthentication;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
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
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.secrab.na.mapper.na.ServerInfoMapper;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.PreserializedJson;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.DBBackupListVO;
import com.secrab.na.vo.DBBackupVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.SecurityLogListVO;
import com.secrab.na.vo.SystemLogVO;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Bytes;
import co.elastic.clients.elasticsearch._types.Conflicts;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.ExpandWildcard;
import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.Refresh;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch.cat.AllocationResponse;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.DeleteByQueryResponse;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.DeleteDataStreamResponse;
import co.elastic.clients.elasticsearch.indices.DeleteIndexResponse;
import co.elastic.clients.elasticsearch.snapshot.CreateSnapshotResponse;
import co.elastic.clients.elasticsearch.snapshot.GetSnapshotResponse;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import jakarta.annotation.Resource;
import jakarta.json.stream.JsonParsingException;

@Component
@Repository("com.secrab.na.elastic.ElasticUtil")
public class ElasticUtil {
	private static Logger logger = LoggerFactory.getLogger(ElasticUtil.class);
	private static String NA_HOST = "127.0.0.1";
	private static int PORT = 1026;
	private static String ID = "elastic"; 
	private static String PW = "Korea212$"; 
	private static String CDS_HOST = "127.0.0.1";
	private SSLContext sslContext;

	private static int LOC_CDS = 1;
	//private static int LOC_NA = 2;
	
	ElasticsearchClient client;
	
	@Autowired
    @Resource(name = "datasource")
    private DataSource datasource;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;
	
	public static void setCDS_HOST(String cDS_HOST) {
		CDS_HOST = cDS_HOST;
	}
	
	@Value("${na.database.name}")
	private String database;
	
	public ElasticUtil() {
		HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
		try {
			NA_HOST = CommonUtil.getHostAddr(map.get("host"));
		} catch (UnknownHostException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		PORT = CommonUtil.getStringtoIntDefault(map.get("port"), PORT);
		ID = CommonUtil.getStringDefault(map.get("user"), ID);
		PW = CommonUtil.getStringDefault(map.get("password"), PW);
	}
	
	/**
	 * 가장 오래된 로그 일시 확인
	 * @param index
	 * @return
	 * @throws IOException 
	 */
	@SuppressWarnings("unchecked")
	public Date getLastLogDate( String index ) throws IOException {
		Date retDate = new Date();
		SimpleDateFormat dateformat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.S");
		dateformat.setTimeZone(TimeZone.getTimeZone("GMT"));
		ElasticsearchTransport transport = null;
		logger.info("Elastic getElasticDisk :>> " +NA_HOST+":"+PORT);

		try {
			// 계정 설정 
			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
			HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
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
					new HttpHost(NA_HOST, PORT, "https"))
					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)).build(); 
			
	        ObjectMapper mapper = new ObjectMapper()
	                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
	                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
	                .registerModule(new JavaTimeModule());

	        transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
	        
	        client = new ElasticsearchClient(transport);
	        
	        SearchResponse<Object> response = client.search(s -> s
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(1) 
	                .index(index)
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Asc))))
					, Object.class
			); // 조회 
	        
	        List<Hit<Object>> hits = response.hits().hits();
	        HashMap<String, String> results = new HashMap<String, String>();
	        
	        for (Hit<Object> hit: hits) {
	        	Object product = hit.source();
	            
	            ObjectMapper objectMapper = new ObjectMapper();
	            
	            Map<String, String> result = new HashMap<>();
	            result = objectMapper.convertValue(product, Map.class);

	            results.put("time", result.get("timestamp").toString());
	        }
			
			String date = String.valueOf(results.get("time"));
			date = date.substring(0, date.length()-4);
			retDate = dateformat.parse(date);
			logger.debug(index+" retDate:::::::::: "+retDate.toString());
		
		} catch (Exception e) {
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				retDate = new Date();
				logger.info(index+" index_not_found retDate:::::::::: "+retDate.toString());
			} else { //연결 실패
				logger.error(e.getMessage());
			}
		}
		finally {
	    	 try {
	    		 if ( transport != null ) transport.close();
	    	 }
	    	 catch (Exception e) {
	    		 logger.info(e.getMessage());
			}
		}
		
		return retDate;
	}
	/**
	 * delete logs
	 * @param index
	 * @param days
	 * @param cnt
	 * @param server
	 * @return
	 * @throws IOException
	 */
	public int deleteLogs(String index, int days, int cnt, int server) throws IOException {
		int ret=0;
		long macCnt = Long.valueOf(cnt);
		
		try {
			// 계정 설정 
	        client = getClient(server);
	        List<String> sort = new ArrayList<>();
	        sort.add("{\"timestamp\":\"asc\"}");
	        List<String> indexs = new ArrayList<>();
	        indexs.add(index);
	        DeleteByQueryResponse delRes;
	        if ( cnt > 0 ) {
	        	delRes = client.deleteByQuery(dq -> dq.index(indexs).conflicts(Conflicts.Proceed).sort(sort)
	        								.query(q -> q.range(r-> r.field("timestamp").lte(JsonData.of("now-"+days+"d")))));
	        }
	        else {
	        	delRes = client.deleteByQuery(dq -> dq.index(indexs).conflicts(Conflicts.Proceed).maxDocs(macCnt).sort(sort)
						.query(q -> q.range(r-> r.field("timestamp").lte(JsonData.of("now-"+days+"d")))));
	        }
			ret = delRes.total().intValue();
		} catch (Exception e) {
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				logger.info(index+" index_not_found");
			} else { //연결 실패
				logger.error(e.getMessage());
			}
		}
		finally {
	    	  client._transport().close();
	      }
		return ret;
	}
	
	/**
	 * ElasticSaech Tls 접속 요청
	 * @param type
	 * @return
	 */
	public ElasticsearchClient getClient(int type) {
		final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
		credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
		ElasticsearchTransport transport = null;
		HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
		try {
			String host = (type==ConstUtil.CDS) ? CDS_HOST : NA_HOST;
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
			

			// client 설정 
			RestClient restClient = RestClient.builder( 
					new HttpHost(host, PORT, "https"))
					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider)
					.setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)).build(); 
			
	        ObjectMapper mapper = new ObjectMapper()
	                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
	                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
	                .registerModule(new JavaTimeModule());
	        transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
		} catch (KeyManagementException e) {
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (KeyStoreException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return new ElasticsearchClient(transport);
	}
	
	/**
	 * 로그 등록
	 * @param index
	 * @throws IOException 
	 */
	public void insertAdmLogs(AdmActionLogVO vo) throws IOException {
		String index = "secrab-history";
		ElasticsearchTransport transport = null;
		try {
			logger.info("Elasticsearch INFO :: Connect Host : "+NA_HOST+"/ Port : "+PORT);
			
			// 계정 설정 
			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
			HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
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
					new HttpHost(NA_HOST, PORT, "https"))
					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)).build(); 
			
	        ObjectMapper mapper = new ObjectMapper()
	                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
	                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
	                .registerModule(new JavaTimeModule());

	        transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
	        
	        client = new ElasticsearchClient(transport);
	        
			String test = "{\"type\": \"1\", \"account\": \""+vo.getAdm_id()+"\", \"src_ip\": \""+vo.getAdm_ip()+"\", \"code\": \""+vo.getCode()+"\", \"message\": \""+vo.getMsg()+"\"}";
	        
			IndexRequest<?> request = IndexRequest.of(i -> i
			    .index(index)
			    .document(new PreserializedJson(test))
			);

			IndexResponse response = client.index(request);
				
			logger.info("Elasticsearch :: "+response.result());
		}
		catch (Exception e) { 
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				logger.info("Not Error>> data is none");
			} else { //연결 실패
				
				logger.error(e.getMessage());
			}
		}
		finally {
	    	 try {
	    		 if ( transport != null ) transport.close();
	    	 }
	    	 catch (Exception e) {
	    		 logger.info(e.getMessage());
			}
		}
	}
	
	/**
	 * 시스템 로그 등록
	 * @param index
	 * @throws IOException 
	 */
	public void insertSystemLogs(SystemLogVO systemLogVO) throws IOException {
		String index = "secrab-system";
		
		ElasticsearchTransport transport = null;
		
		try {
			logger.info("Elasticsearch INFO :: Connect Host : "+NA_HOST+"/ Port : "+PORT);
			
			// 계정 설정 
			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
			HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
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
					new HttpHost(NA_HOST, PORT, "https"))
					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)).build(); 
			
	        ObjectMapper mapper = new ObjectMapper()
	                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
	                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
	                .registerModule(new JavaTimeModule());

	        transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
	        
	        client = new ElasticsearchClient(transport);
	        
			String test = "{\"level\": \""+systemLogVO.getLevel()+"\", \"node\": \""+systemLogVO.getNode()+"\", \"location\": \""+systemLogVO.getLocation()+"\", \"type\": \""+systemLogVO.getType()+"\", \"code\": \""+systemLogVO.getCode()+"\", \"message\": \""+systemLogVO.getMessage()+"\", \"module\": \""+systemLogVO.getModule()+"\"}";
	        
			IndexRequest<?> request = IndexRequest.of(i -> i
			    .index(index)
			    .document(new PreserializedJson(test))
			);

			IndexResponse response = client.index(request);
				
			logger.info("Elasticsearch :: "+response.result());
		}
		catch (Exception e) { 
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				logger.info("Not Error>> data is none");
			} else { //연결 실패
				
				logger.error(e.getMessage());
			}
		}
		finally {
			try {
	    		 if ( transport != null) transport.close();
	    	 }
	    	 catch (Exception e) {
	    		 logger.info(e.getMessage());
			}
		}
	}
	
	/**
	 * 로그 등록
	 * @param index
	 * @throws IOException 
	 */
	public void insertElsLogs(ElasticLogVO elasticLogVO, String server) throws IOException {
		
        ElasticsearchTransport transport = null;
		try {
			String host = NA_HOST;
			if (!server.equals("")) {
				host = server;
			}
			
			logger.info("Elasticsearch INFO :: Connect Host : "+NA_HOST+"/ Port : "+PORT);
			
			// 계정 설정 
			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
			
			HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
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
					new HttpHost(host, PORT, "https"))
					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)).build(); 
			
	        ObjectMapper mapper = new ObjectMapper()
	                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
	                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
	                .registerModule(new JavaTimeModule());
	        transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
	        
	        client = new ElasticsearchClient(transport);
	        
	        String jsonData = "{\"level\": \""+elasticLogVO.getLevel()+
	        				  "\", \"node\": \""+elasticLogVO.getNode()+
	        				  "\", \"location\": \""+elasticLogVO.getLocation()+
	        				  "\", \"type\": \""+elasticLogVO.getType()+
	        				  "\", \"code\": \""+elasticLogVO.getCode()+
	        				  "\", \"message\": \""+elasticLogVO.getMessage()+
	        				  "\", \"module\": \""+elasticLogVO.getModule()+"\"}";
	        
			IndexRequest<?> request = IndexRequest.of(i -> i
			    .index(elasticLogVO.getIndexs())
			    .document(new PreserializedJson(jsonData))
			);

			IndexResponse response = client.index(request);
				
			logger.info("Elasticsearch :: "+response.result());
		}
		catch (JsonParsingException e) {
			e.printStackTrace();
		}
		catch (Exception e) { 
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				logger.info("Not Error>> data is none");
			} else { //연결 실패
				logger.error(e.getMessage());
			}
		}
		finally {
			try {
	    		 if ( transport != null) transport.close();
	    	 }
	    	 catch (Exception e) {
	    		 logger.info(e.getMessage());
			}
		}
	}
	
	/**
	 * Mariadb Elasticsearch 저장
	 * @param index
	 * @throws IOException 
	 */
	public String insertDBData(List<String> dbList, String server) throws IOException {
		String index = "secrab-dbbackup";
		String result = "fail";
		String host = NA_HOST;
		
		ElasticsearchTransport transport = null;
		
		try {
			host = (server.equals("")) ? NA_HOST : server;
			
			logger.info("Elasticsearch INFO :: Connect Host : "+host+"/ Port : "+PORT);
			
			// 계정 설정 
			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
			
			HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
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
					new HttpHost(host, PORT, "https"))
					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)).build(); 
			
	        ObjectMapper mapper = new ObjectMapper()
	                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
	                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
	                .registerModule(new JavaTimeModule());

	        transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
	        
	        client = new ElasticsearchClient(transport);
	        
	        HashMap<String, String> config = ConfigUtil.getConfigData("mysql");
	        ArrayList<DBBackupVO> bulkList = new ArrayList<DBBackupVO>();
			
			//전체 Table 백업
	        for(String table: dbList) {
				DBBackupVO dataVO = new DBBackupVO();
				dataVO.setIndexName(index);
				dataVO.setTypeName("_doc");
				
				logger.info("Insert Tables 2 >>"+table);
				
				//dump 생성
				Runtime.getRuntime().exec(new String[] {"/bin/sh", "-c", "mysqldump -u"+config.get("user")+" -p"+config.get("password")+" "+database+" "+ table+" > /opt/secrab/"+ table+".sql"});

				String dump = "";
				List<String> lines;
				
				try {
					TimeUnit.SECONDS.sleep(5);
					File f = new File("/opt/secrab/"+table+".sql");
					
					if(f.exists()) {
						lines = Files.readAllLines(Paths.get("/opt/secrab/"+table+".sql"), StandardCharsets.UTF_8);
						
						StringBuffer sb = new StringBuffer();
						for (String line : lines) {
							String org = line;
							
							if ( org.trim() != "" ) {
								sb.append(org);
								dump += org;
							}
						}
						
						HashMap<String, Object> map = new HashMap<String, Object>();
						
						//put
						map.put("location", 1);
						map.put("type", 1);
						map.put("message", dump); //msg
						map.put("table", table);
						
						dataVO.setJsonMap(map);
						bulkList.add(dataVO);
						
						//dump 삭제
						File dumpFile = new File("/opt/secrab/"+ table+".sql");
						dumpFile.delete();
						
						BulkRequest.Builder br = new BulkRequest.Builder();

						for (DBBackupVO data : bulkList) {
						    br.operations(op -> op           
						        .index(idx -> idx            
						            .index(index)       
						            .id(data.getIndexName()).id(data.getId())
						            .document(data.getJsonMap())
						        )
						    );
						}

						BulkResponse bulkResult = client.bulk(br.build());

						// Log errors, if any
						if (bulkResult.errors()) {
						    logger.error("Bulk had errors");
						    for (BulkResponseItem item: bulkResult.items()) {
						        if (item.error() != null) {
						            logger.error(item.error().reason());
						        }
						    }
						}
						
						result = "success";
					}
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		} 
		catch (Exception e) { 
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				logger.info("Not Error>> data is none");
			} else { //연결 실패
				
				logger.error(e.getMessage());
			}
		}
		finally {
			try {
	    		 if ( transport != null) transport.close();
	    	 }
	    	 catch (Exception e) {
	    		 logger.info(e.getMessage());
			}
		}
		
		return result;
	}
	/**
	 * DB백업 일자 확인
	 * @param index
	 * @return
	 * @throws IOException
	 */
	public String searchDBBackupDate(String index) throws IOException {

		ElasticsearchTransport transport = null;
		
		try {
			logger.info("Elasticsearch INFO :: Connect Host : "+NA_HOST+"/ Port : "+PORT);
			
			// 계정 설정 
			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
			
			HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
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
					new HttpHost(NA_HOST, PORT, "https"))
					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)).build(); 
			
	        ObjectMapper mapper = new ObjectMapper()
	                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
	                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
	                .registerModule(new JavaTimeModule());

	        transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
	        
	        client = new ElasticsearchClient(transport);
			
		} catch (Exception e) { 
			logger.error(e.getMessage()); 
		}
		
		String date = "";
		List<DBBackupListVO> productList = new ArrayList<>();
		
		try {
			 SearchResponse<Object> response = client.search(s -> s
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(1) 
		                .index(index)
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc))))
						, Object.class
				); // 조회 
		        
		        List<Hit<Object>> hits = response.hits().hits();
		        
		        for (Hit<Object> hit: hits) {
		        	Object product = hit.source();
		            
		            ObjectMapper objectMapper = new ObjectMapper();
		            @SuppressWarnings("unchecked")
					Map<String, Object> result = objectMapper.convertValue(product, Map.class);
		            
		            String timestampOriData = result.get("timestamp").toString();
					String timestampNewData2 = timestampOriData.substring(0, timestampOriData.length()-7)+"Z";
					
					SimpleDateFormat original_format2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
					
					original_format2.setTimeZone(TimeZone.getTimeZone("UTC"));
					SimpleDateFormat new_format = new SimpleDateFormat("yyyy-MM-dd");
					String timestampNewData = null;
			        
			        try {
			            // 날짜 형식을 원하는 타입으로 변경한다. 
			        	Date original_date = original_format2.parse(timestampNewData2);
		                timestampNewData = new_format.format(original_date);
			        } catch (Exception e) {
			              e.printStackTrace();
			        }
		            
		            productList.add(DBBackupListVO.builder().timestamp(timestampNewData).build());
		            
		            DBBackupListVO tempVO = productList.get(0);			
					
					date = tempVO.getTimestamp();
		        }
			
		} catch (Exception e) {
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				date = "-2";
			} else { //연결 실패
				date = "-1";
			}
			
			logger.error(e.getMessage());
		}
		finally {
			try {
	    		 if ( transport != null) transport.close();
	    	 }
	    	 catch (Exception e) {
	    		 logger.info(e.getMessage());
			}
		}
		
		return date; 
	}
	
	/**
	 * 로그 복구 
	 * @param index
	 * @throws IOException 
	 */
	public String snapshotRestore(int server, String repo, String snapshot) throws IOException {
	    String ret = "success";
        client = getClient(server);
	    return ret; 
	}
	/**
	 * Elasticsearch 디스크 사용량 체크
	 * @param ip
	 * @return
	 */
	public StringBuilder getElasticDisk(int server) {
		String used = "0GB";
		String avail = "0GB";
		String total = "0GB";
		String percent = "0";
		StringBuilder result = new StringBuilder();
        client = getClient(server);
        
		try {
	        AllocationResponse res = client.cat().allocation(fn->fn.bytes(Bytes.MegaBytes));
	        used = res.valueBody().get(0).diskUsed();
			used = used.toUpperCase();
			
			avail = res.valueBody().get(0).diskAvail();
			avail = avail.toUpperCase();
			
			total = res.valueBody().get(0).diskTotal();
			total = total.toUpperCase();
			
			percent = res.valueBody().get(0).diskPercent();
			percent = percent.toUpperCase();
			
		} catch (ConnectException e) {
        	logger.error("getElasticDisk : "+e.getMessage());
		}
        catch (Exception e) {
			logger.error("getElasticDisk : "+e.getMessage());
		}
		finally {
			try {
				 if ( client._transport() != null ) {
					 client._transport().close();
				 }
			} catch (IOException e) {
				logger.error(e.getMessage());
			}
		}
		result.append(used+"/"+avail+"/"+total+"/"+percent);
		logger.info("Elastic >> " +result);
		return result;
	}
	/**
	 * 미사용
	 * @param index
	 * @param pageStart
	 * @param listCount
	 * @param vo
	 * @param server
	 * @return
	 */
	public JSONArray securityLogSearch( String index, int pageStart, int listCount, SecurityLogListVO vo, int server) {
		String connUrl="";
        JSONParser jsonParse = new JSONParser();
        JSONArray hitsData = new JSONArray();
        SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		
        HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
		try {
			NA_HOST = map.get("host");
			CDS_HOST = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
		} catch (Exception e1) {
			logger.error(e1.getMessage());
		}
		
		if ( server == LOC_CDS ) {
			connUrl = "https://"+CDS_HOST+":"+PORT+"/"+index+"/_search?pretty";	
		}
		else {
			connUrl = "https://"+NA_HOST+":"+PORT+"/"+index+"/_search?pretty";
		}

		//logger.info("connUrl>>>>>>>>>>>>>>"+connUrl);
		
		//sort
		HashMap<String, String> sortObj = new HashMap<>();
		ArrayList<Object> sortArr = new ArrayList<>();
		//JSONArray sortArr = new JSONArray();
		//JSONObject sortObj = new JSONObject();
		sortObj.put("timestamp", "desc");
		sortArr.add(sortObj);
		
		//logger.info("sort ok");
		
		//query
		HashMap<String, Object> searchData = new HashMap<>();
		HashMap<String, Object> qyeryObj = new HashMap<>();
		HashMap<String, Object> boolObj = new HashMap<>();
		ArrayList<Object> mustArr = new ArrayList<>();
		HashMap<String, Object> matchObj = new HashMap<>();
		ArrayList<Object> termsArr = new ArrayList<>();
		HashMap<String, Object> termsObj = new HashMap<>();
		HashMap<String, Object> rangeObj = new HashMap<>();
		HashMap<String, Object> rdataObj = new HashMap<>();
		HashMap<String, Object> dataObj = new HashMap<>();
		
		// 접속방향
		if ( vo.getSelectSecurityLogLocation() > -1 ) {
			dataObj.clear();
			matchObj.clear();
			dataObj.put("location", vo.getSelectSecurityLogLocation());
			matchObj.put("match", dataObj);
			mustArr.add(matchObj);
		}
		
		//logger.info("location ok"+mustArr.toJSONString());
		
		//TYPE 검색
		if (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") {
			dataObj.clear();
			termsArr = new ArrayList<>(Arrays.asList(vo.getSelectSecurityLogType().split(",")));
			dataObj.put("type", termsArr);
			termsObj.put("terms", dataObj);
			mustArr.add(termsObj);
		}
		
		//logger.info("type ok"+mustArr.toJSONString());
		
		//SRC IP 검색
		if (!vo.getSelectSecurityLogSrcIp().equals("")) {
			dataObj.clear();
			matchObj.clear();
			dataObj.put("src_ip", vo.getSelectSecurityLogSrcIp());
			matchObj.put("match", dataObj);
			mustArr.add(matchObj);
		}
		
		//logger.info("src ip ok"+mustArr.toJSONString());
		
		//bind PORT 검색
		if (!vo.getSelectSecurityLogSrcPort().equals("")) {
			dataObj.clear();
			matchObj.clear();
			dataObj.put("proxy_port", vo.getSelectSecurityLogSrcPort());
			matchObj.put("match", dataObj);
			mustArr.add(matchObj);
		}
		
		//logger.info("bind ip ok"+mustArr.toJSONString());
		
		//DST IP 검색
		if (!vo.getSelectSecurityLogDstIp().equals("")) {
			dataObj.clear();
			matchObj.clear();
			dataObj.put("dst_ip", "*"+vo.getSelectSecurityLogDstIp()+"*");
			matchObj.put("wildcard", dataObj);
			mustArr.add(matchObj);
		}
		
		//logger.info("dst ip ok"+mustArr.toJSONString());
		
		//DST PORT 검색
		if (!vo.getSelectSecurityLogDstPort().equals("")) {
			dataObj.clear();
			matchObj.clear();
			dataObj.put("dst_port", vo.getSelectSecurityLogDstPort());
			matchObj.put("match", dataObj);
			mustArr.add(matchObj);
		}
		
		//logger.info("dst port ok"+mustArr.toJSONString());
		
		//등록일시
		if(vo.getSelectSecurityLogDate() != "") {
			Date to = null, from = null;
			try {
				to = transFormat.parse(vo.getFilterStartDate());
				from = transFormat.parse(vo.getFilterEndDate());
			} catch (java.text.ParseException e) {
				e.printStackTrace();
			}
			dataObj.clear();
			dataObj.put("gte", transFormat.format(to));
			dataObj.put("lte", transFormat.format(from));
			rdataObj.put("timestamp", dataObj);
			rangeObj.put("range", rdataObj);
			mustArr.add(rangeObj);
		}

		//logger.info("date ok");
		
		if ( mustArr.size() != 0 ) {
			boolObj.put("must", mustArr);
			qyeryObj.put("bool", boolObj);
		}
		
		if ( qyeryObj.size() != 0 ) {
			searchData.put("query", qyeryObj);
		}
		searchData.put("sort", sortArr);
		searchData.put("size", listCount);
		searchData.put("from", pageStart);
		
		
	    try {
	    	TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {

	    		public X509Certificate[] getAcceptedIssuers() {
	    			return null;
	    		}

	    		public void checkClientTrusted(X509Certificate[] certs, String authType) {}

	    		public void checkServerTrusted(X509Certificate[] certs, String authType) {}

	    	} };

	    	SSLContext sc = SSLContext.getInstance("SSL");
	    	sc.init(null, trustAllCerts, new SecureRandom());
	    	HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
	    	HttpsURLConnection conn = (HttpsURLConnection) new URL(connUrl).openConnection();
	    	conn.setHostnameVerifier(new HostnameVerifier() {
				
				@Override
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			});
	    	conn.setRequestMethod("GET");
	    	conn.setDoOutput(true);
	    	conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
	    	conn.setAuthenticator(new Authenticator() {
		        protected PasswordAuthentication getPasswordAuthentication() {
		            return new PasswordAuthentication (ID, PW.toCharArray());
		        }
		    });
	    	
	    	// logger.info("Search Data ::::::::::: "+searchData.toString());
	    	BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(conn.getOutputStream()));
	    	bw.write(searchData.toString());
			bw.flush();
			bw.close();
	    	
	    	if ( conn.getResponseCode() == 200 ) {
	    		BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
	    		StringBuilder sb = new StringBuilder();
	    		String line = "";
	            while ((line = br.readLine()) != null) {
	                sb.append(line);
	            }
				JSONObject allObj = (JSONObject) jsonParse.parse(sb.toString());
				JSONObject hitsObj = (JSONObject) jsonParse.parse(allObj.get("hits").toString()); 
		    	hitsData =  (JSONArray) hitsObj.get("hits");
		    	
		    	//logger.info("hits >>>>>>>>>>>>"+hitsData.toString());

	    	}
	    	else {
		    	logger.info("Res Code ::::::::::: "+conn.getResponseCode());
		    	logger.info("Res Msg ::::::::::: "+conn.getResponseMessage());
	    	}
	    	conn.disconnect();
	    	
		} catch (Exception e) {
			e.printStackTrace();
		}
	    
	    return hitsData;
	}
	
	@SuppressWarnings("unchecked")
	public int securityLogTotal( String index, int pageStart, int listCount, SecurityLogListVO vo, int server) {
		String connUrl="";
        JSONParser jsonParse = new JSONParser();
        int total = 0;
        SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		
        HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
        HashMap<String, String> keyMap = ConfigUtil.getConfigData("mysql");
		try {
			NA_HOST = map.get("host");
			CDS_HOST = CommonUtil.getStringDefault(serverInfoMapper.selectCdsIp(), "localhost") ;
		} catch (Exception e1) {
			logger.error(e1.getMessage());
		}
		
		if ( server == LOC_CDS ) {
			connUrl = "https://"+CDS_HOST+":"+PORT+"/"+index+"/_search?pretty";	
		}
		else {
			connUrl = "https://"+NA_HOST+":"+PORT+"/"+index+"/_search?pretty";
		}
		//sort
		JSONArray sortArr = new JSONArray();
		JSONObject sortObj = new JSONObject();
		sortObj.put("timestamp", "desc");
		sortArr.add(sortObj);
		
//logger.info("sort ok");
		
		//query
		JSONObject searchData = new JSONObject();
		JSONObject qyeryObj = new JSONObject();
		JSONObject boolObj = new JSONObject();
		JSONArray mustArr = new JSONArray();
		JSONObject matchObj = new JSONObject();
		JSONArray termsArr = new JSONArray();
		JSONObject termsObj = new JSONObject();
		JSONObject rangeObj = new JSONObject();
		JSONObject rdataObj = new JSONObject();
		JSONObject dataObj = new JSONObject();
		
		//전체 총 갯수 불러옴
		searchData.put("track_total_hits", true);
		
		// 접속방향
		if ( vo.getSelectSecurityLogLocation() > -1 ) {
			dataObj = new JSONObject();
			matchObj = new JSONObject();
			dataObj.put("location", vo.getSelectSecurityLogLocation());
			matchObj.put("match", dataObj);
			mustArr.add(matchObj);
		}
		
//logger.info("location ok"+mustArr.toJSONString());
		
		//TYPE 검색
		if (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") {
			dataObj = new JSONObject();
			String[] test = vo.getSelectSecurityLogType().split(",");
			try {
				termsArr = (JSONArray) jsonParse.parse(Arrays.toString(test));
			} catch (ParseException e) {
				e.printStackTrace();
			}
			dataObj.put("type", termsArr);
			termsObj.put("terms", dataObj);
			mustArr.add(termsObj);
		}
		
//logger.info("type ok"+mustArr.toJSONString());
		
		//SRC IP 검색
		if (!vo.getSelectSecurityLogSrcIp().equals("")) {
			dataObj = new JSONObject();
			matchObj = new JSONObject();
			dataObj.put("src_ip", vo.getSelectSecurityLogSrcIp());
			matchObj.put("match", dataObj);
			mustArr.add(matchObj);
		}
		
//logger.info("src ip ok"+mustArr.toJSONString());
		
		//bind PORT 검색
		if (!vo.getSelectSecurityLogSrcPort().equals("")) {
			dataObj = new JSONObject();
			matchObj = new JSONObject();
			dataObj.put("proxy_port", vo.getSelectSecurityLogSrcPort());
			matchObj.put("match", dataObj);
			mustArr.add(matchObj);
		}
		
//logger.info("bind port ok"+mustArr.toJSONString());
		
		//DST IP 검색
		if (!vo.getSelectSecurityLogDstIp().equals("")) {
			dataObj = new JSONObject();
			matchObj = new JSONObject();
			dataObj.put("dst_ip", "*"+vo.getSelectSecurityLogDstIp()+"*");
			matchObj.put("wildcard", dataObj);
			mustArr.add(matchObj);
		}
		
//logger.info("dst ip ok"+mustArr.toJSONString());
		
		//DST PORT 검색
		if (!vo.getSelectSecurityLogDstPort().equals("")) {
			dataObj = new JSONObject();
			matchObj = new JSONObject();
			dataObj.put("dst_port", vo.getSelectSecurityLogDstPort());
			matchObj.put("match", dataObj);
			mustArr.add(matchObj);
		}
		
//logger.info("dst port ok"+mustArr.toJSONString());
		
		//등록일시
		Date to = null, from = null;
		dataObj = new JSONObject();
		try {
			if(vo.getSelectSecurityLogDate() != "") {
				to = transFormat.parse(vo.getFilterStartDate());
				from = transFormat.parse(vo.getFilterEndDate());
				dataObj.put("gte", transFormat.format(to));
				dataObj.put("lte", transFormat.format(from));
				rdataObj.put("timestamp", dataObj);
				rangeObj.put("range", rdataObj);
				mustArr.add(rangeObj);
			}
			else {
				Calendar cal = Calendar.getInstance();
				cal.add(Calendar.DATE, -7);
				cal.set(Calendar.HOUR, 0);
				cal.set(Calendar.MINUTE, 0);
				cal.set(Calendar.SECOND, 0);
				dataObj.put("gte", transFormat.format(cal.getTime()));
				rdataObj.put("timestamp", dataObj);
				rangeObj.put("range", rdataObj);
				mustArr.add(rangeObj);
			}
		} catch (java.text.ParseException e) {
			e.printStackTrace();
		}
		
		if ( mustArr.size() != 0 ) {
			boolObj.put("must", mustArr);
			qyeryObj.put("bool", boolObj);
		}
		
		if ( qyeryObj.size() != 0 ) {
			searchData.put("query", qyeryObj);
		}
		searchData.put("sort", sortArr);
		searchData.put("size", listCount);
		searchData.put("from", pageStart);
		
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
	    	HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
	    	HttpsURLConnection conn = (HttpsURLConnection) new URL(connUrl).openConnection();
	    	conn.setHostnameVerifier(new HostnameVerifier() {
				@Override
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			});
	    	conn.setRequestMethod("GET");
	    	conn.setDoOutput(true);
	    	conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
	    	conn.setAuthenticator(new Authenticator() {
		        protected PasswordAuthentication getPasswordAuthentication() {
		            return new PasswordAuthentication (ID, PW.toCharArray());
		        }
		    });
	    	
	    	BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(conn.getOutputStream()));
	    	bw.write(searchData.toString());
			bw.flush();
			bw.close();
	    	
	    	if ( conn.getResponseCode() == 200 ) {
	    		BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
	    		StringBuilder sb = new StringBuilder();
	    		String line = "";
	            while ((line = br.readLine()) != null) {
	                sb.append(line);
	            }
				JSONObject allObj = (JSONObject) jsonParse.parse(sb.toString());
				JSONObject hitsObj = (JSONObject) jsonParse.parse(allObj.get("hits").toString()); 
				JSONObject totalObj =  (JSONObject) jsonParse.parse(hitsObj.get("total").toString());
				
				total = Integer.parseInt(totalObj.get("value").toString());
				//logger.info("Total >>>>>>>>>> "+totalObj.get("value").toString());
	    	}
	    	else {
		    	logger.info("Res Code ::::::::::: "+conn.getResponseCode());
		    	logger.info("Res Msg ::::::::::: "+conn.getResponseMessage());
	    	}
	    	conn.disconnect();
		} catch (Exception e) {
			e.printStackTrace();
		}
	    
	    return total;
	}
	
	/**
	 * snapshot backup
	 * @param repo
	 * @param snapshot
	 * @return
	 * @throws IOException
	 */
	public boolean snapshotBackup(int server) throws IOException {
		boolean ret = false;
        client = getClient(server);
		try {
			CreateSnapshotResponse restoreResponse = client.snapshot().create(c->c.repository("secrab_backup").repository("*"));
			ret = restoreResponse.accepted();
			logger.info(restoreResponse.toString());
		} catch (Exception e) {
			logger.error(e.getMessage());
		}
		finally {
			client._transport().close();
		}
	    return ret; 
	}
	
	/**
	 * change elasticsearch password
	 * @param password
	 * @param server
	 * @return
	 */
	public boolean changeUserPassword(String password, int server) {
		boolean ret = false;
        client = getClient(server);
        try {
        	client.security().changePassword(req->req.username(ID).password(password).refresh(Refresh.True));
        	ret = true;
		}
        catch (ConnectException e) {
        	logger.error("changeUserPassword : "+e.getMessage());
		}
        catch (Exception e) {
			if ( e.getMessage().contains("failed") ) {
				logger.error("changeUserPassword : "+e.getMessage());
			}
			else {
				ret = true;
			}
		}
		finally {
			try {
				 if ( client._transport() != null ) {
					 client._transport().close();
				 }
			} catch (IOException e) {
				logger.error(e.getMessage());
			}
		}
       
       return ret;
	}
	
	/**
	 * ElasticSearch 백업데이터 복구
	 * @param server
	 * @return
	 * @throws IOException
	 */
	public HashMap<String, String> elasticDataRestore(int server) throws IOException {
		HashMap<String, String> ret = new HashMap<>();
		ret.put("result", "fail");
		String repository = "secrab_backup";
        client = getClient(server);
        try {
        	GetSnapshotResponse res = client.snapshot().get(sn->sn.repository(repository).snapshot("*").verbose(false));
        	if ( res.snapshots().size() > 0) {
        		String restoreSnapshot = res.snapshots().get(0).snapshot();
            	logger.info("restoreSnapshot :: "+restoreSnapshot);
            	
            	//index > DataStream deleted
            	DeleteDataStreamResponse delRes = client.indices().deleteDataStream(req -> req.name("*").expandWildcards(ExpandWildcard.All));
            	if (delRes.acknowledged()) {
            		// index deleted
            		DeleteIndexResponse delRes2 = client.indices().delete(req -> req.index("*").expandWildcards(ExpandWildcard.All));
            		if (delRes2.acknowledged()) {
            			// restore
            			client.snapshot().restore(r -> r
            					.snapshot(restoreSnapshot)
            					.repository(repository)
            					.indices("*")
            					.includeGlobalState(true));
            			
        				ret.replace("result", "success");
                		ret.put("msg", "Restore snapshot ok. restore snapshout = "+restoreSnapshot);
                	}
            		else {
            			ret.put("msg", "Init Elasticsearch Index fail / Reason : "+delRes2.toString());
            		}
            	}
            	else {
            		ret.put("msg", "Init Elasticsearch Index/* fail / Reason : "+delRes.toString());
            	}
        	}
        	else {
        		ret.replace("result", "Warnning");
        		ret.put("msg", "The data you backed up does not exist.");
        	}
		}
        catch (IOException e) {
			logger.error("elasticDataRestore : IOException cause : "+e.getCause());
			logger.error("elasticDataRestore : IOException : "+e.getMessage());
		}
        catch (ElasticsearchException e) {
			logger.error("elasticDataRestore : ElasticsearchException cause : "+e.getCause());
			logger.error("elasticDataRestore : ElasticsearchException : "+e.getMessage());
		}
        catch (Exception e) {
			logger.error("elasticDataRestore : Exception cause : "+e.getCause());
			logger.error("elasticDataRestore : Exception : "+e.getMessage());
			if ( e.getMessage().trim().contains("RestoreResponse.snapshot")) {
				ret.replace("result", "success");
        		ret.put("msg", "Restore snapshot ok.");
			}
			else {
				ret.put("msg", "Error : "+ e.getMessage());
			}
		}
		finally {
			try {
				 if ( client._transport() != null ) {
					 client._transport().close();
				 }
			} catch (IOException e) {
				logger.error(e.getMessage());
			}
		}
        return ret;
	}
}
