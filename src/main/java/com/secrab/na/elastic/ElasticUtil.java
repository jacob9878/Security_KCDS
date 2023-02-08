package com.secrab.na.elastic;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.servlet.http.HttpServletRequest;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.HttpClient;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLContextBuilder;
import org.apache.http.conn.ssl.SSLContexts;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.reindex.BulkByScrollResponse;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Repository;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.SystemLogVO;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConfigUtil;
import com.secrab.na.util.PreserializedJson;
import com.secrab.na.vo.DBBackupListVO;
import com.secrab.na.vo.DBBackupVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.IntegrityLogListVO;
import com.secrab.na.vo.IntegrityLogVO;
import com.secrab.na.vo.SecurityLogListVO;
import com.secrab.na.vo.SecurityLogVO;
import com.secrab.na.vo.SystemLogListVO;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.DeleteByQueryResponse;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkResponseItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.snapshot.RestoreRequest;
import co.elastic.clients.elasticsearch.snapshot.RestoreResponse;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import jakarta.json.stream.JsonParsingException;



@Repository("com.secrab.na.elastic.ElasticUtil")
public class ElasticUtil {
	private static Logger logger = LoggerFactory.getLogger(ElasticUtil.class);
	private static String HOST = "127.0.0.1";
	private static int PORT = 1026;
	private static String ID = "elastic"; 
	private static String PW = "korea212$"; 
	private SSLContext sslContext;
	ElasticsearchClient client;
	
	@Value("${na.database.name}")
	private String database;
	
	public ElasticUtil() {
		HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
		try {
			HOST = CommonUtil.getHostAddr(map.get("host"));
		} catch (UnknownHostException e) {
			e.printStackTrace();
		}
		PORT = Integer.parseInt(map.get("port"));
		ID = map.get("user");
		PW = map.get("password");
	}
	
	/**
	 * 가장 오래된 로그 일시 확인
	 * @param index
	 * @return
	 * @throws IOException 
	 */
	public Date getLastLogDate( String index ) throws IOException {
		Date retDate = new Date();
		SimpleDateFormat dateformat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.S");
		dateformat.setTimeZone(TimeZone.getTimeZone("GMT"));
		
		logger.info("Elastic getElasticDisk :>> " +HOST+":"+PORT);

		try {
			// 계정 설정 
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
	            
	            Map<String, Object> result = objectMapper.convertValue(product, Map.class);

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
		
		return retDate;
	}
	
	/**
	 * 로그 삭제.
	 * @param index
	 * @throws IOException 
	 */
	public int deleteLogs(String index, int days, int cnt) throws IOException {
		int ret = 0;
		
		Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl --insecure -u "+ID+":"+PW+" -X POST 'https://"+HOST+":"+PORT+"/"+index+"/_delete_by_query' -H 'Content-Type: application/json' -d' { \"sort\" : [ { \"timestamp\" : \"asc\" } ], \"query\": { \"range\": { \"timestamp\": { \"lte\": \"now-"+days+"d\" } } }, \"max_docs\" : "+cnt+"}'"});
		
		BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
		
		String jsonData = input.readLine();
		
		if(!(jsonData == null || jsonData.trim().isEmpty())) {
			try {
				JSONParser jsonParse = new JSONParser();
				
				JSONObject jsonObj = (JSONObject) jsonParse.parse(jsonData); 
				
				String test = jsonObj.get("deleted").toString();
				
				ret = Integer.parseInt(test);
				
				logger.info("log delete >>>>>>>>>>>>"+ret);
				
			} catch (ParseException e) {
				e.printStackTrace();
			}
		}
		
		
		
//		ElasticsearchTransport transport = null;
//		RestClient restClient = null;
//		
//		try {
//			// 계정 설정 
//			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
//			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
//			
//			try {
//				sslContext = SSLContexts.custom().useProtocol("SSL").loadTrustMaterial(null, new TrustStrategy() {
//					@Override
//					public boolean isTrusted(X509Certificate[] chain, String authType) throws CertificateException {
//						return true;
//					}
//				}).build();
//			} catch (KeyManagementException e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//			} catch (NoSuchAlgorithmException e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//			} catch (KeyStoreException e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//			}
//			
//			// client 설정 
//			restClient = RestClient.builder( 
//					new HttpHost(HOST, PORT, "https"))
//					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE).setConnectionReuseStrategy((response, context) -> true).setKeepAliveStrategy((response, context) -> 300)).build(); 
//			
//	        ObjectMapper mapper = new ObjectMapper()
//	                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
//	                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
//	                .registerModule(new JavaTimeModule());
//
//	        transport = new RestClientTransport(restClient, new JacksonJsonpMapper(mapper));
//	        
//	        client = new ElasticsearchClient(transport);
//	        
//	        Query delQuery = RangeQuery.of(r -> r
//					.field("timestamp")
//					.lte(JsonData.of("now-"+days+"d"))
//			)._toQuery();
//	        
////	        BulkByScrollResponse bulkResponse = restHighLevelClient2.deleteByQuery(request, RequestOptions.DEFAULT);
////			ret = Long.valueOf(bulkResponse.getStatus().getDeleted()).intValue();
////			logger.info("log delete >>>>>>>>>>>>"+ret);
//	        
//	        
//	        DeleteByQueryResponse bulkResponse = client.deleteByQuery(d -> d
//					.index(index)
//					.maxDocs((long) cnt)
//					.query(q -> q
//							.bool(b -> b
//									.must(delQuery)
//							)
//					)
//					//.sort("timestamp")
//			);
//	        
//	        ret = Long.valueOf( bulkResponse.deleted()).intValue();
//			logger.info("log delete >>>>>>>>>>>>"+ret);
//		} catch (Exception e) {
//			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
//				logger.info("Not Error>> data is none");
//			} else { //연결 실패+
//				logger.error(e.getMessage());
//			}
//		} finally {
//			transport.close();
//			restClient.close();
//		}
		
		return ret;
	}
	
	/**
	 * 로그 등록
	 * @param index
	 * @throws IOException 
	 */
	public void insertAdmLogs(AdmActionLogVO vo) throws IOException {
		String index = "secrab-history";
		
		try {
			logger.info("Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
			
			// 계정 설정 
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
	        
	        client = new ElasticsearchClient(transport);
	        
			String test = "{\"type\": \"1\", \"account\": \""+vo.getAdm_id()+"\", \"src_ip\": \""+vo.getAdm_ip()+"\", \"code\": \""+vo.getCode()+"\", \"message\": \""+vo.getMsg()+"\"}";
	        
			IndexRequest request = IndexRequest.of(i -> i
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
	}
	
	/**
	 * 로그 등록
	 * @param index
	 * @throws IOException 
	 */
	public void insertSystemLogs(SystemLogVO systemLogVO) throws IOException {
		String index = "secrab-system";
		
		try {
			logger.info("Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
			
			// 계정 설정 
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
	        
	        client = new ElasticsearchClient(transport);
	        
			String test = "{\"level\": \""+systemLogVO.getLevel()+"\", \"node\": \""+systemLogVO.getNode()+"\", \"location\": \""+systemLogVO.getLocation()+"\", \"type\": \""+systemLogVO.getType()+"\", \"code\": \""+systemLogVO.getCode()+"\", \"message\": \""+systemLogVO.getMessage()+"\", \"module\": \""+systemLogVO.getModule()+"\"}";
	        
			IndexRequest request = IndexRequest.of(i -> i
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
	}
	
	/**
	 * 로그 등록
	 * @param index
	 * @throws IOException 
	 */
	public void insertElsLogs(ElasticLogVO elasticLogVO) throws IOException {
		try {
			logger.info("Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
			
			// 계정 설정 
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
	        
	        client = new ElasticsearchClient(transport);
	        
	        String test = "{\"level\": \""+elasticLogVO.getLevel()+"\", \"node\": \""+elasticLogVO.getNode()+"\", \"location\": \""+elasticLogVO.getLocation()+"\", \"type\": \""+elasticLogVO.getType()+"\", \"code\": \""+elasticLogVO.getCode()+"\", \"message\": \""+elasticLogVO.getMessage()+"\", \"module\": \""+elasticLogVO.getModule()+"\"}";
	        
			IndexRequest request = IndexRequest.of(i -> i
			    .index(elasticLogVO.getIndexs())
			    .document(new PreserializedJson(test))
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
	}
	
	/**
	 * 로그 등록
	 * @param index
	 * @throws IOException 
	 */
	public String insertDBData(List<String> dbList) throws IOException {
		String index = "secrab-dbbackup";
		String result = "fail";
		
		try {
			logger.info("Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
			
			// 계정 설정 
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
		
		return result;
	}
	
	public String searchDBBackupDate(String index) throws IOException {
		String PRODUCT_INDEX = index;
		
		try {
			logger.info("Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
			
			// 계정 설정 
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
		
		return date; 
	}
	
	/**
	 * 로그 복구 
	 * @param index
	 * @throws IOException 
	 */
	public String snapshotRestore(String repo, String snapshot) throws IOException {
	    String ret = "success";
	      
		logger.info("Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
	
		// 계정 설정 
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
        
        client = new ElasticsearchClient(transport);
      
//		try {
//			Request request = null;
//			Response res = null;
//			if ( snapshot == null || snapshot.isEmpty() ) {
////				request = new Request("GET", "/_snapshot/secrab_backup/*?pretty&format=json");
////				res = client.performRequest(request);
//				Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl --insecure -u "+ID+":"+PW+" 'https://"+HOST+":"+PORT+"/_snapshot/secrab_backup/*?pretty&format=json'"});
//				BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
//				
//				String jsonData = input.readLine();
//				
//				logger.info("snapshot >>"+res.getStatusLine().toString());
//				
//				org.apache.http.HttpEntity entity = res.getEntity();
//	    	    String entries = EntityUtils.toString(entity, "UTF-8");
//	    	    JSONParser parser = new JSONParser();
//	    	    JSONObject jsonObj = (JSONObject) parser.parse( entries );
//	    	    JSONArray jsonArr = (JSONArray) parser.parse(jsonObj.get("snapshots").toString());
//	    	    JSONObject lastObj = (JSONObject) parser.parse( jsonArr.get(jsonArr.size()-1).toString() );
//	    	    //snapshot = lastObj.get("snapshot").toString();
//	    	    logger.info("last snapshot >>"+lastObj.get("snapshot"));
//			}
//			//request = new Request("DELETE", "/_data_stream/*?expand_wildcards=all");
//			//res = client.performRequest(request);
//			Process p = Runtime.getRuntime().exec(new String[] {"sh", "-X DELETE", "curl --insecure -u "+ID+":"+PW+" 'https://"+HOST+":"+PORT+"/_data_stream/*?expand_wildcards=all'"});
//			logger.info("_data_stream >>"+res.getStatusLine().toString());
////			request = new Request("DELETE", "/*?expand_wildcards=all");
////			res = client.performRequest(request);
//			p = Runtime.getRuntime().exec(new String[] {"sh", "-X DELETE", "curl --insecure -u "+ID+":"+PW+" 'https://"+HOST+":"+PORT+"/*?expand_wildcards=all'"});
//			logger.info("all >>"+res.getStatusLine().toString());
//		} catch (IOException e) {
//			ret = "fail ( "+e.getMessage()+")";
//		} catch (ParseException e) {
//			ret = "fail ( "+e.getMessage()+")";
//		}
		
        RestoreRequest restoreRequest = RestoreRequest.of(r -> r
				.snapshot(snapshot)
				.repository(repo)
				.indices("*")
				.includeGlobalState(true)); 
        
	      try {
	    	  RestoreResponse restoreResponse = client.snapshot().restore(restoreRequest);
	          logger.info(restoreResponse.toString());
	      } catch (Exception e) {
	          if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
	             ret = "-2";
	          } else { //연결 실패
	             ret = "-1";
	          }
	      }

	    return ret; 
	}
	
	public static StringBuilder getElasticDisk() {
		String used = "0GB";
		String avail = "0GB";
		String total = "0GB";
		StringBuilder result = new StringBuilder();
		
		HashMap<String, String> map = ConfigUtil.getConfigData("elastic");
		HOST = map.get("host"); //ipv6 대응
		
		logger.info("Elastic getElasticDisk :>> " +HOST+":"+PORT);
		
		try {
//			String url = "https://["+HOST+"]:"+PORT+"/_cat/allocation?v&format=json";
//			
//			TrustManager[] trustAllCerts = new TrustManager[] { 
//					new X509TrustManager() {		
//						public X509Certificate[] getAcceptedIssuers() {			
//							return null;		
//						}		
//						public void checkClientTrusted(X509Certificate[] certs, String authType) {
//						}		
//						public void checkServerTrusted(X509Certificate[] certs, String authType) {
//						}	
//					} 
//			};	
//			
//			SSLContext sc = SSLContext.getInstance("SSL");	
//			sc.init(null, trustAllCerts, new SecureRandom());	
//			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
//			
//			HttpsURLConnection con = (HttpsURLConnection) new URL(url).openConnection();
//
//			URL urlObject = null;
//	        StringBuffer response = new StringBuffer();
//
//	        try {
//	            urlObject = new URL(url);
//	            //con = (HttpURLConnection) urlObject.openConnection();
//	            con.setRequestMethod("GET");
//
//	            int responseCode = con.getResponseCode();
//	            System.out.println("Response Code : " + responseCode);
//
//	            BufferedReader iny = new BufferedReader(
//	                    new InputStreamReader(con.getInputStream()));
//	            String output;
//
//	            while ((output = iny.readLine()) != null) {
//	                response.append(output);
//	            }
//	            iny.close();
//	        } catch (Exception e) {
//	            e.printStackTrace();
//	        }
	          
			Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "curl --insecure -u "+ID+":"+PW+" 'https://"+HOST+":"+PORT+"/_cat/allocation?v&format=json'"});
			BufferedReader input = new BufferedReader(new InputStreamReader(p.getInputStream()));
			
			String jsonData = input.readLine();
			
			if(!(jsonData == null || jsonData.trim().isEmpty())) {
				try {
					JSONParser jsonParse = new JSONParser();
					
					JSONArray array = (JSONArray) jsonParse.parse(jsonData);
					
					JSONObject jsonObj = (JSONObject) array.get(0); 
					
					used = (String) jsonObj.get("disk.used");
					used = used.toUpperCase();
					
					avail = (String) jsonObj.get("disk.avail");
					avail = avail.toUpperCase();
					
					total = (String) jsonObj.get("disk.total");
					total = total.toUpperCase();
				} catch (ParseException e) {
					e.printStackTrace();
				}
			}
			
			result.append(used+"/"+avail+"/"+total);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		logger.info("Elastic >> " +result);
		
		return result;
	}
	
//	public Map<String, Object> searchSystemLogAfter(String index, int pageStart, int listCount, HttpServletRequest req, SystemLogListVO vo) throws IOException {
//		RestHighLevelClient restHighLevelClient2 = null;
//		Map<String, Object> map = new HashMap<>();
//		
//		try { 
//			logger.info("Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
//			
//			// 계정 설정 
//			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
//			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
//			
//			SSLContext sslContext = SSLContexts.custom().setProtocol("SSL").loadTrustMaterial(null, new TrustStrategy() {
//				@Override
//				public boolean isTrusted(X509Certificate[] chain, String authType) throws CertificateException {
//					return true;
//				}
//			}).build();
//			
//			// client 설정 
//			RestClientBuilder builder = RestClient.builder(
//					new HttpHost(HOST, PORT, "https"))
//					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)); 
//			
//			restHighLevelClient2 = new RestHighLevelClient(builder);
//			
//		} catch (Exception e) { 
//			logger.error(e.getMessage()); 
//		} 
//
//		SearchRequest searchRequest = new SearchRequest(index);
//		int total = 0;
//		List<ElasticLogVO> logList = new ArrayList<>();
//		
//		try {
//			if(restHighLevelClient2.search(searchRequest, RequestOptions.DEFAULT) == null) {
//				total = -1;
//				logList = null;
//			} else {
//				SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
//				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder(); 
//				
//				QueryBuilder termsQuery = null;
//				QueryBuilder rangeQuery = null;
//				QueryBuilder qb = null;
//				int termsCheck = 0;
//				int rangeCheck = 0;
//				
//				if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
////					termsQuery = QueryBuilders.boolQuery()
////							.must(QueryBuilders.matchPhraseQuery("location", vo.getSelectSystemLogLocation()))
////							.must(QueryBuilders.matchPhraseQuery("type", vo.getSelectSystemLogType()));
//					
//					String[] typeArr = vo.getSelectSystemLogType().split(",");
//					
//					switch (typeArr.length) {
//					case 1:
//						termsQuery = QueryBuilders.boolQuery()
//								.must(QueryBuilders.matchPhraseQuery("location", vo.getSelectSystemLogLocation()))
//								.must(QueryBuilders.boolQuery().should(QueryBuilders.termQuery("type", typeArr[0])));
//						break;
//					case 2:
//						termsQuery = QueryBuilders.boolQuery()
//								.must(QueryBuilders.matchPhraseQuery("location", vo.getSelectSystemLogLocation()))
//								.must(QueryBuilders.boolQuery()
//										.should(QueryBuilders.termQuery("type", typeArr[0]))
//										.should(QueryBuilders.termQuery("type", typeArr[1])));
//						break;
//					}
//				} else if (vo.getSelectSystemLogLocation() > -1) {
//					termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.matchPhraseQuery("location", vo.getSelectSystemLogLocation()));
//				} else if (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") {
//					//termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.matchPhraseQuery("type", vo.getSelectSystemLogType()));
//					String[] typeArr = vo.getSelectSystemLogType().split(",");
//					
//					switch (typeArr.length) {
//					case 1:
//						termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.boolQuery().should(QueryBuilders.termQuery("type", typeArr[0])));
//						break;
//					case 2:
//						termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.boolQuery()
//								.should(QueryBuilders.termQuery("type", typeArr[0]))
//								.should(QueryBuilders.termQuery("type", typeArr[1])));
//						break;
//					}
//				} else {
//					termsCheck = 1;
//				}
//				
//				if(vo.getSelectystemLogDate() != "") {
//					Date to = transFormat.parse(vo.getFilterStartDate());
//					Date from = transFormat.parse(vo.getFilterEndDate());
//					
//					rangeQuery = QueryBuilders.rangeQuery("timestamp").gte(to).lte(from);
//					
//					if(termsCheck < 1){
//						 qb = QueryBuilders.boolQuery().must(rangeQuery).must(termsQuery);
//					 } else {
//						 qb = QueryBuilders.boolQuery().must(rangeQuery);
//					 }
//				} else if(termsCheck < 1) {
//					qb = QueryBuilders.boolQuery().should(termsQuery);
//				} else {
//					rangeCheck = 1;
//				}
//				
//				if(termsCheck < 1 || rangeCheck < 1) {
//					sourceBuilder.query(qb);
//				}
//				
//				sourceBuilder.docValueField("timestamp", "yyyy-MM-dd HH:mm:ss.SSS");
//				sourceBuilder.sort(new FieldSortBuilder("timestamp").order(SortOrder.DESC)); // 정렬 조건 
//				sourceBuilder.from(pageStart); // paging from
//				sourceBuilder.size(listCount); // paging to
//				searchRequest.source(sourceBuilder); 
//
//				try { 
//					SearchResponse response = restHighLevelClient2.search(searchRequest, RequestOptions.DEFAULT); // 조회 
//					
//					SearchHits hits = response.getHits(); // 데이터만 추출 
//					
//					total = (int) hits.getTotalHits().value;
//					
//					List<ElasticLogVO> productList = new ArrayList<>(); 
//					
//					hits.forEach(hit -> { Map<String, Object> result = hit.getSourceAsMap();
//					
//					String timestampOriData = hit.field("timestamp").getValue().toString();
//                    
//					SimpleDateFormat original_format2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
//                    original_format2.setTimeZone(TimeZone.getTimeZone("UTC"));
//
//                    SimpleDateFormat new_format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
//                    String timestampNewData = null;
//                    
//                    try {
//                         // 날짜 형식을 원하는 타입으로 변경한다. 
//                    	Date original_date = original_format2.parse(timestampOriData);
//                        timestampNewData = new_format.format(original_date);
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//					
//					productList.add(ElasticLogVO.builder()
//							.level(result.containsKey("level") ? Integer.valueOf(result.get("level").toString()) : -1)
//							.node(result.containsKey("node") ? Integer.valueOf(result.get("node").toString()) : -1)
//							.location(result.containsKey("location") ? Integer.valueOf(result.get("location").toString()) : -1)
//							.type(result.containsKey("type") ? Integer.valueOf(result.get("type").toString()) : -1)
//							.code(result.containsKey("code") ? Integer.valueOf(result.get("code").toString()) : -1)
//							.message(result.containsKey("message") ? String.valueOf(result.get("message")) : "")
//							.module(result.containsKey("module") ? String.valueOf(result.get("module")) : "")
//							//.timestamp(hit.field("timestamp").getValue().toString()).build());
//                            .timestamp(timestampNewData).build());
//					}); 
//					
//					logList.addAll(productList);
//				} catch (IOException e) { 
//					e.printStackTrace(); 
//				}
//			}
//		} catch (Exception e) {
//			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
//				total = -2;
//			} else { //연결 실패
//				total = -1;
//			}
//			
//			logger.error(e.getMessage());
//		}
//		
//		map.put("total", total);
//		map.put("logList", logList);
//		
//		restHighLevelClient2.close();
//		
//		return map; 	
//	}
//	
//	public Map<String, Object> searchSecurityLogAfter(String index, int pageStart, int listCount, HttpServletRequest req, SecurityLogListVO vo) throws IOException {
//		RestHighLevelClient restHighLevelClient2 = null;
//		Map<String, Object> map = new HashMap<>();
//		
//		try { 
//			logger.info("Search List Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
//			
//			// 계정 설정 
//			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
//			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
//			
//			SSLContext sslContext = SSLContexts.custom().setProtocol("SSL").loadTrustMaterial(null, new TrustStrategy() {
//				@Override
//				public boolean isTrusted(X509Certificate[] chain, String authType) throws CertificateException {
//					return true;
//				}
//			}).build();
//			
//			// client 설정 
//			RestClientBuilder builder = RestClient.builder( 
//					new HttpHost(HOST, PORT, "https"))
//					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)); 
//			
//			restHighLevelClient2 = new RestHighLevelClient(builder);
//			
//		} catch (Exception e) { 
//			logger.error(e.getMessage()); 
//		}
//		
//		SearchRequest searchRequest = new SearchRequest(index);
//		int total = 0;
//		List<SecurityLogVO> logList = new ArrayList<>();
//		
//		try {
//			if(restHighLevelClient2.search(searchRequest, RequestOptions.DEFAULT) == null) {
//				total = -1;
//				logList = null;
//			} else {
//				SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
//				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder(); 
//				
//				QueryBuilder termsQuery = null;
//				QueryBuilder rangeQuery = null;
//				QueryBuilder qb = null;
//				int termsCheck = 0;
//				int rangeCheck = 0;
//				
//				if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
////					termsQuery = QueryBuilders.boolQuery()
////							.must(QueryBuilders.matchPhraseQuery("location", vo.getSelectSecurityLogLocation()))
////							.must(QueryBuilders.matchPhraseQuery("type", vo.getSelectSecurityLogType()));
//					
//					String[] typeArr = vo.getSelectSecurityLogType().split(",");
//					
//					switch (typeArr.length) {
//					case 1:
//						termsQuery = QueryBuilders.boolQuery()
//								.must(QueryBuilders.matchPhraseQuery("location", vo.getSelectSecurityLogLocation()))
//								.must(QueryBuilders.boolQuery().should(QueryBuilders.termQuery("type", typeArr[0])));
//						break;
//					case 2:
//						termsQuery = QueryBuilders.boolQuery()
//								.must(QueryBuilders.matchPhraseQuery("location", vo.getSelectSecurityLogLocation()))
//								.must(QueryBuilders.boolQuery()
//										.should(QueryBuilders.termQuery("type", typeArr[0]))
//										.should(QueryBuilders.termQuery("type", typeArr[1])));
//						break;
//					case 3:
//						termsQuery = QueryBuilders.boolQuery()
//								.must(QueryBuilders.matchPhraseQuery("location", vo.getSelectSecurityLogLocation()))
//								.must(QueryBuilders.boolQuery()
//										.should(QueryBuilders.termQuery("type", typeArr[0]))
//										.should(QueryBuilders.termQuery("type", typeArr[1]))
//										.should(QueryBuilders.termQuery("type", typeArr[2])));
//						break;
//					}
//				} else if (vo.getSelectSecurityLogLocation() > -1) {
//					termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.matchPhraseQuery("location", vo.getSelectSecurityLogLocation()));
//				} else if (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") {
//					//termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.matchPhraseQuery("type", vo.getSelectSecurityLogType()));
//					String[] typeArr = vo.getSelectSecurityLogType().split(",");
//					
//					switch (typeArr.length) {
//					case 1:
//						termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.boolQuery().should(QueryBuilders.termQuery("type", typeArr[0])));
//						break;
//					case 2:
//						termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.boolQuery()
//								.should(QueryBuilders.termQuery("type", typeArr[0]))
//								.should(QueryBuilders.termQuery("type", typeArr[1])));
//						break;
//					case 3:
//						termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.boolQuery()
//								.should(QueryBuilders.termQuery("type", typeArr[0]))
//								.should(QueryBuilders.termQuery("type", typeArr[1]))
//								.should(QueryBuilders.termQuery("type", typeArr[2])));
//						break;
//					}
//				} else {
//					termsCheck = 1;
//				}
//
//				if(vo.getSelectSecurityLogDate() != "") {
//					Date to = transFormat.parse(vo.getFilterStartDate());
//					Date from = transFormat.parse(vo.getFilterEndDate());
//					
//					rangeQuery = QueryBuilders.rangeQuery("timestamp").gte(to).lte(from);
//					
//					if(termsCheck < 1){
//						 qb = QueryBuilders.boolQuery().must(rangeQuery).must(termsQuery);
//					 } else {
//						 qb = QueryBuilders.boolQuery().must(rangeQuery);
//					 }
//				} else if(termsCheck < 1) {
//					qb = QueryBuilders.boolQuery().should(termsQuery);
//				} else {
//					rangeCheck = 1;
//				}
//				
//				if(termsCheck < 1 || rangeCheck < 1) {
//					sourceBuilder.query(qb);
//				}
//				
//				sourceBuilder.docValueField("timestamp", "yyyy-MM-dd HH:mm:ss.SSS");
//				sourceBuilder.sort(new FieldSortBuilder("timestamp").order(SortOrder.DESC)); // 정렬 조건 
//				sourceBuilder.from(pageStart); // paging from
//				sourceBuilder.size(listCount); // paging to
//				searchRequest.source(sourceBuilder); 
//
//				try { 
//					SearchResponse response = restHighLevelClient2.search(searchRequest, RequestOptions.DEFAULT); // 조회 
//					
//					SearchHits hits = response.getHits(); // 데이터만 추출
//
//					total = (int) hits.getTotalHits().value;
//					
//					List<SecurityLogVO> productList = new ArrayList<>(); 
//					
//					hits.forEach(hit -> { Map<String, Object> result = hit.getSourceAsMap();
//					
//					String timestampOriData = hit.field("timestamp").getValue().toString();
//                    
//					SimpleDateFormat original_format2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
//                    original_format2.setTimeZone(TimeZone.getTimeZone("UTC"));
//
//                    SimpleDateFormat new_format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
//                    String timestampNewData = null;
//                    
//                    try {
//                         // 날짜 형식을 원하는 타입으로 변경한다. 
//                    	Date original_date = original_format2.parse(timestampOriData);
//                        timestampNewData = new_format.format(original_date);
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//					
//					productList.add(SecurityLogVO.builder()
//							.level(result.containsKey("level") ? Integer.valueOf(result.get("level").toString()) : -1)
//							.node(result.containsKey("node") ? Integer.valueOf(result.get("node").toString()) : -1)
//							.location(result.containsKey("location") ? Integer.valueOf(result.get("location").toString()) : -1)
//							.type(result.containsKey("type") ? Integer.valueOf(result.get("type").toString()) : -1)
//							.code(result.containsKey("code") ? Integer.valueOf(result.get("code").toString()) : -1)
//							.message(result.containsKey("message") ? String.valueOf(result.get("message")) : "")
//							.permission(result.containsKey("permission") ? Integer.valueOf(result.get("permission").toString()) : -1)
//							.src_protocol(result.containsKey("src_protocol") ? Integer.valueOf(result.get("src_protocol").toString()) : -1)
//							.src_ip(result.containsKey("src_ip") ? String.valueOf(result.get("src_ip")) : "")
//							.proxy_port(result.containsKey("proxy_port") ? Integer.valueOf(result.get("proxy_port").toString()) : -1)
//							.dst_protocol(result.containsKey("dst_protocol") ? Integer.valueOf(result.get("dst_protocol").toString()) : -1)
//							.dst_ip(result.containsKey("dst_ip") ? String.valueOf(result.get("dst_ip")) : "")
//							.dst_port(result.containsKey("dst_port") ? Integer.valueOf(result.get("dst_port").toString()) : -1)
//							.tx_bytes(result.containsKey("tx_bytes") ? Integer.valueOf(result.get("tx_bytes").toString()) : -1)
//							.rx_bytes(result.containsKey("rx_bytes") ? Integer.valueOf(result.get("rx_bytes").toString()) : -1)
//							.timestamp(timestampNewData).build());
//					});
//					
//					logList.addAll(productList);
//				} catch (IOException e) { 
//					e.printStackTrace(); 
//				}
//			}
//		} catch (Exception e) {
//			logger.error(e.getMessage()); 
//		}
//		
//		map.put("total", total);
//		map.put("logList", logList);
//		
//		restHighLevelClient2.close();
//		
//		return map; 
//	}
//	
//	public Map<String, Object> searchIntegrityLogAfter(String index, int pageStart, int listCount, HttpServletRequest req, IntegrityLogListVO vo) throws IOException {
//		RestHighLevelClient restHighLevelClient2 = null;
//		Map<String, Object> map = new HashMap<>();
//		
//		try { 
//			logger.info("Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
//			
//			// 계정 설정 
//			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
//			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
//			
//			SSLContext sslContext = SSLContexts.custom().setProtocol("SSL").loadTrustMaterial(null, new TrustStrategy() {
//				@Override
//				public boolean isTrusted(X509Certificate[] chain, String authType) throws CertificateException {
//					return true;
//				}
//			}).build();
//			
//			// client 설정 
//			RestClientBuilder builder = RestClient.builder( 
//					new HttpHost(HOST, PORT, "https"))
//					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)); 
//			
//			restHighLevelClient2 = new RestHighLevelClient(builder);
//			
//		} catch (Exception e) { 
//			logger.error(e.getMessage()); 
//		} 
//
//		SearchRequest searchRequest = new SearchRequest(index);
//		int total = 0;
//		List<IntegrityLogVO> logList = new ArrayList<>();
//		
//		try {
//			if(restHighLevelClient2.search(searchRequest, RequestOptions.DEFAULT) == null) {
//				total = -1;
//				logList = null;
//			} else {
//				SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
//				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder(); 
//				
//				QueryBuilder termsQuery = null;
//				QueryBuilder rangeQuery = null;
//				QueryBuilder qb = null;
//				int termsCheck = 0;
//				int rangeCheck = 0;
//				
//				if (vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
//					termsQuery = QueryBuilders.boolQuery()
//							.must(QueryBuilders.matchPhraseQuery("type", vo.getSelectIntegrityLogReq()))
//							.must(QueryBuilders.matchPhraseQuery("code", vo.getSelectIntegrityLogStatus()));
//				} else if (vo.getSelectIntegrityLogReq() > -1) {
//					termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.matchPhraseQuery("type", vo.getSelectIntegrityLogReq()));
//				} else if (vo.getSelectIntegrityLogStatus() > -1) {
//					termsQuery = QueryBuilders.boolQuery().must(QueryBuilders.matchPhraseQuery("code", vo.getSelectIntegrityLogStatus()));
//				} else {
//					termsCheck = 1;
//				}
//				
//				if(vo.getSelectIntegrityLogDate() != "") {
//					Date to = transFormat.parse(vo.getFilterStartDate());
//					Date from = transFormat.parse(vo.getFilterEndDate());
//					
//					rangeQuery = QueryBuilders.rangeQuery("timestamp").gte(to).lt(from);
//					
//					 if(termsCheck < 1){
//						 qb = QueryBuilders.boolQuery().must(rangeQuery).must(termsQuery);
//					 } else {
//						 qb = QueryBuilders.boolQuery().must(rangeQuery);
//					 }
//				} else if(termsCheck < 1){
//					qb = QueryBuilders.boolQuery().should(termsQuery);
//				} else {
//					rangeCheck = 1;
//				}
//				
//				if(termsCheck < 1 || rangeCheck < 1) {
//					sourceBuilder.query(qb);
//				}
//				
//				sourceBuilder.docValueField("timestamp", "yyyy-MM-dd HH:mm:ss.SSS");
//				sourceBuilder.sort(new FieldSortBuilder("timestamp").order(SortOrder.DESC)); // 정렬 조건 
//				sourceBuilder.from(pageStart); // paging from
//				sourceBuilder.size(listCount); // paging to
//				searchRequest.source(sourceBuilder); 
//
//				try { 
//					SearchResponse response = restHighLevelClient2.search(searchRequest, RequestOptions.DEFAULT); // 조회 
//					
//					SearchHits hits = response.getHits(); // 데이터만 추출 
//					
//					total = (int) hits.getTotalHits().value;
//					
//					List<IntegrityLogVO> productList = new ArrayList<>(); 
//					
//					hits.forEach(hit -> { Map<String, Object> result = hit.getSourceAsMap(); 
//					
//					String timestampOriData = hit.field("timestamp").getValue().toString();
//                    
//					SimpleDateFormat original_format2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
//                    original_format2.setTimeZone(TimeZone.getTimeZone("UTC"));
//
//                    SimpleDateFormat new_format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
//                    String timestampNewData = null;
//                    
//                    try {
//                         // 날짜 형식을 원하는 타입으로 변경한다. 
//                    	Date original_date = original_format2.parse(timestampOriData);
//                        timestampNewData = new_format.format(original_date);
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//					
//					productList.add(IntegrityLogVO.builder()
//							.level(result.containsKey("level") ? Integer.valueOf(result.get("level").toString()) : -1)
//							.node(result.containsKey("node") ? Integer.valueOf(result.get("node").toString()) : -1)
//							.location(result.containsKey("location") ? Integer.valueOf(result.get("location").toString()) : -1)
//							.type(result.containsKey("type") ? Integer.valueOf(result.get("type").toString()) : -1)
//							.code(result.containsKey("code") ? Integer.valueOf(result.get("code").toString()) : -1)
//							.filename(result.containsKey("filename") ? String.valueOf(result.get("filename")) : "")
//							.message(result.containsKey("message") ? String.valueOf(result.get("message")) : "")
//							.timestamp(timestampNewData).build());
//					});
//					
//					logList.addAll(productList);
//				} catch (IOException e) { 
//					e.printStackTrace(); 
//				}
//				
//			}
//		} catch (Exception e) {
//			logger.error(e.getMessage()); 
//		}
//		
//		map.put("total", total);
//		map.put("logList", logList);
//		
//		restHighLevelClient2.close();
//		
//		return map; 
//	}
//	
//	public int searchIntegrityDashboard(String index, HttpServletRequest req) throws IOException {
//
//		RestHighLevelClient restHighLevelClient2 = null;
//		
//		try {
//			logger.info("Elasticsearch INFO :: Connect Host : "+HOST+"/ Port : "+PORT);
//			
//			// 계정 설정 
//			final CredentialsProvider credentialsProvider = new BasicCredentialsProvider(); 
//			credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(ID, PW));
//			
//			SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(null, new TrustStrategy() {
//				@Override
//				public boolean isTrusted(X509Certificate[] chain, String authType) throws CertificateException {
//					return true;
//				}
//			}).build();
//			
//			// client 설정 
//			RestClientBuilder builder = RestClient.builder( 
//					new HttpHost(HOST, PORT, "https"))
//					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider).setSSLContext(sslContext).setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)); 
//			
//			restHighLevelClient2 = new RestHighLevelClient(builder);
//			
//		} catch (Exception e) { 
//			logger.error(e.getMessage()); 
//		} 
//		
//		SearchRequest searchRequest = new SearchRequest(index);
//		int code = 0;
//		try {
//			if(restHighLevelClient2.search(searchRequest, RequestOptions.DEFAULT) == null) {
//				code = -1;
//			} else {
//				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder(); 
//				sourceBuilder.sort(new FieldSortBuilder("timestamp").order(SortOrder.DESC)); // 정렬 조건 
//				sourceBuilder.size(1); 
//				searchRequest.source(sourceBuilder); 
//
//				try { 
//					SearchResponse response = restHighLevelClient2.search(searchRequest, RequestOptions.DEFAULT); // 조회 
//					SearchHits hits = response.getHits(); // 데이터만 추출 
//					
//					List<IntegrityLogVO> productList = new ArrayList<>(); 
//					hits.forEach(hit -> { Map<String, Object> result = hit.getSourceAsMap(); 
//					
//					productList.add(IntegrityLogVO.builder().code(Integer.valueOf(result.get("code").toString())).build());});
//					
//					IntegrityLogVO tempVO = productList.get(0);			
//					
//					code = tempVO.getCode();
//				} catch (IOException e) { 
//					e.printStackTrace(); 
//				}
//			}
//		} catch (Exception e) {
//			code = -1;
//			
//			logger.error(e.getMessage());
//		}
//		
//		restHighLevelClient2.close();
//		
//		return code; 
//	}
}
