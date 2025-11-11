package com.secrab.na.elastic;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.PreserializedJson;
import com.secrab.na.vo.DpiLogListVO;
import com.secrab.na.vo.IntegrityLogListVO;
import com.secrab.na.vo.RestfulLogListVO;
import com.secrab.na.vo.SecurityLogListVO;
import com.secrab.na.vo.SelfTestLogListVO;
import com.secrab.na.vo.SnapshotVO;
import com.secrab.na.vo.SystemLogListVO;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery.Builder;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQueryField;
import co.elastic.clients.elasticsearch._types.query_dsl.WildcardQuery;
import co.elastic.clients.elasticsearch.core.CountRequest;
import co.elastic.clients.elasticsearch.core.CountResponse;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.snapshot.DeleteSnapshotRequest;
import co.elastic.clients.elasticsearch.snapshot.DeleteSnapshotResponse;
import co.elastic.clients.elasticsearch.snapshot.GetSnapshotRequest;
import co.elastic.clients.elasticsearch.snapshot.GetSnapshotResponse;
import co.elastic.clients.json.JsonData;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class ElasticsearchRepository {
	private static Logger logger = LoggerFactory.getLogger(ElasticsearchRepository.class);
	
	
	@Autowired
	@Qualifier("naESConn")
	private ElasticsearchClient client;
	
	@Autowired
	@Qualifier("cdsESConn")
	private final ElasticsearchClient cdsClient;
	
	/* server > 1:cds, 2:na */
	public Object systemLogSearch(String index, int pageStart, int listCount, SystemLogListVO vo, int server) throws IOException, ParseException{	// 코드 리팩토링 시작 : 2024-01-29 
		SearchRequest req;
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		Builder totalQuery = new BoolQuery.Builder();
		
		// 등록일시 검색 조건 검색 여부 체크
        if(vo.getSelectSystemLogDate() != "") {	
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			// 등륙일시 검색 조건 관련 쿼리를 생성시켜준다.(범위를 나타내는 쿼리를 사용)
			totalQuery.must(RangeQuery.of(r -> r	
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery());
		}
        
        // 도메인(H,N) 검색조건 2024-03-06 추가  
        if(vo.getSelectSystemLogLocation() != -1) {
        	totalQuery.must(MatchQuery.of(m -> m
        					.field("location")
        					.query(vo.getSelectSystemLogLocation())
        					)._toQuery());
        }
        
        // 로그 타입 검색조건 검색 여부 체크
        if(vo.getSelectSystemLogType() != "") {	
        		//terms 쿼리 안에 getSelectSystemLogType로 검색 조건을 넣어줘야함.
        		String[] typeArr = vo.getSelectSystemLogType().split(",");
        		
        		// FieldValue를 List에 넣어서 쿼리로 조회해야함.
        		List<FieldValue> typeList = new ArrayList<FieldValue>();
        		for (String type : typeArr) {
            		typeList.add(FieldValue.of(type));
				}
        		
        		TermsQueryField termsQueryField = new TermsQueryField.Builder()
							.value(typeList)
							.build();
                totalQuery.must(TermsQuery.of(t -> t
						.terms(termsQueryField)
						.field("type")
					)._toQuery());
        	
		}
        
        // log level 검색조건 2024-03-06 추가 
        if(vo.getSelectSystemLogLevel() != "" ) {
        	String[] levelArr = vo.getSelectSystemLogLevel().split(",");
        	// FieldValue를 List에 넣어서 쿼리로 조회해야함.
    		List<FieldValue> levelList = new ArrayList<FieldValue>();
    		for(String level : levelArr) {
    			levelList.add(FieldValue.of(level));
    		}
    		
    		// level의 경우 체크박스를 사용하여 여러개의 체크박스를 선택하기 때문에  terms쿼리로 사용
    		TermsQueryField termsQueryField = new TermsQueryField.Builder()
					.value(levelList)
					.build();
    		
    		totalQuery.must(TermsQuery.of(t -> t
					.terms(termsQueryField)
					.field("level")
					)._toQuery());
    		
        }
        
        
        // module검색조건 검색 여부 체크
        if (!vo.getSelectSystemLogModule().equals("")) {			
        	 totalQuery.must(WildcardQuery.of(w -> w
					.field("module")
					.wildcard(vo.getSelectSystemLogModule()+"*"))
					._toQuery());
		}      
        
        SearchResponse<Object> response = null;
		
       
		BoolQuery totals = totalQuery.build();
		
		// 검색 조건이 없는 경우 모든 elasticsearch데이터를 출력
        if(totals.must().size() == 0) {
        	req = SearchRequest.of(sr -> sr 
		 			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) // 이 값이 false면 hits내에 존재하는 값들을 로그로 보여줄 수 없음.
		  			.size(listCount) 
		  			.from(pageStart) 
		  			.index(index)
		  			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
        }else {
        	req = SearchRequest.of(sr -> sr 
        			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) 
        			.size(listCount) 
        			.from(pageStart) 
        			.index(index)
        			.query(totals._toQuery())
        			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
        
        }
        // 검색 요청 후 응답해주는 response 
		response = (server < 2) ? cdsClient.search(req, Object.class) : client.search(req, Object.class);
	
        return response;
    }
	
	public Object integrityLogSearch(String index, int pageStart, int listCount, IntegrityLogListVO vo, int server) throws IOException, ParseException {
		
		// client(사용자)에서 요청한 검색 객체를 생성한다. 
		SearchRequest req;
		// 날짜 포멧 생성
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		
		// 검색 조건을 전부 합칠 BoolQuery Builder 생성
		Builder totalQuery = new BoolQuery.Builder();
		
		// 등록일시 검색 조건 검색 여부 체크
		if(vo.getSelectIntegrityLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			// 등륙일시 검색 조건 관련 쿼리를 생성시켜준다.(범위를 나타내는 쿼리를 사용)
			totalQuery.must(RangeQuery.of(r -> r	
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
					)._toQuery());
		}
		
		// 요청자 검색 조건 여부 체크(-1은 전체 검색)
		if(vo.getSelectIntegrityLogReq()!= -1) {			
			// 사용자가 선택한 요청자 검색 값과 매칭 시킨다.
			totalQuery.must(MatchQuery.of(m -> m
					.field("type")
					.query(vo.getSelectIntegrityLogReq())
					)._toQuery());
		}
		
		// 상태 코드 검색 조건 여부 체크(-1은 전체 검색)
		if(vo.getSelectIntegrityLogStatus() != -1) {
			// 사용자가 선택한 상태코드 값과 매칭 시킨다.
			totalQuery.must(MatchQuery.of(m -> m
					.field("code")
					.query(vo.getSelectIntegrityLogStatus())
					)._toQuery());
		}
		
		// 도메인 검색 조건 여부 체크 
		if(vo.getSelectIntegrityLogLocation() != -1) {
			// 사용자가 선택한 도메인 H,N값을 체크한다.
			totalQuery.must(MatchQuery.of(m -> m
					.field("location")
					.query(vo.getSelectIntegrityLogLocation())
					)._toQuery());
		}
		// 검색 결과를 가져온다.
		SearchResponse<Object> response = null;
		
		// 사용자가 선택한 검색 조건의 total query를 총 취합하여 빌드한다.
		BoolQuery totals = totalQuery.build();
		
		// 검색 조건이 없는 경우 모든 elasticsearch데이터를 출력
        if(totals.must().size() == 0) {
        	req = SearchRequest.of(sr -> sr 
		 			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) // 이 값이 false면 hits내에 존재하는 값들을 로그로 보여줄 수 없음.
		  			.size(listCount) 
		  			.from(pageStart) 
		  			.index(index)
		  			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
        }else {
        	logger.info("listCount not bigger pageStart : {}, listCount : {}", pageStart, listCount);
        	req = SearchRequest.of(sr -> sr 
        		.trackTotalHits(h ->h.enabled(Boolean.TRUE)) 
        		.size(listCount) 
        		.from(pageStart) 
        		.index(index)
        		.query(totals._toQuery())
        		.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));        
        }
        
        // 검색 요청 후 응답해주는 response 
		response = (server < 2) ? cdsClient.search(req, Object.class) : client.search(req, Object.class);
		
		return response;
	}
	
	public Object selfTestLogSearch(String index, int pageStart, int listCount, SelfTestLogListVO vo, int server) throws IOException, ParseException {
		// client(사용자)에서 요청한 검색 객체를 생성한다. 
		SearchRequest req;
				
		// 날짜 포멧 생성
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
				
		// 검색 조건을 전부 합칠 BoolQuery Builder 생성
		Builder totalQuery = new BoolQuery.Builder();
				
		// 등록일시 검색 조건 검색 여부 체크
		if(vo.getSelectSelfTestLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
					
			// 등륙일시 검색 조건 관련 쿼리를 생성시켜준다.(범위를 나타내는 쿼리를 사용)
			totalQuery.must(RangeQuery.of(r -> r	
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
					)._toQuery());
		}
				
		// 요청자 검색 조건 여부 체크(-1은 전체 검색)
		if(vo.getSelectSelfTestLogReq()!= -1) {			
			// 사용자가 선택한 요청자 검색 값과 매칭 시킨다.
			totalQuery.must(MatchQuery.of(m -> m
					.field("type")
					.query(vo.getSelectSelfTestLogReq())
					)._toQuery());
		}
				
		// 상태 코드 검색 조건 여부 체크(-1은 전체 검색)
		if(vo.getSelectSelfTestLogStatus() != -1) {
			// 사용자가 선택한 상태코드 값과 매칭 시킨다.
			totalQuery.must(MatchQuery.of(m -> m
					.field("code")
					.query(vo.getSelectSelfTestLogStatus())
					)._toQuery());
		}
				
		// 도메인 검색 조건 여부 체크 
		if(vo.getSelectSelfTestLogLocation() != -1) {
			// 사용자가 선택한 도메인 H,N값을 체크한다.
			totalQuery.must(MatchQuery.of(m -> m
					.field("location")
					.query(vo.getSelectSelfTestLogLocation())
					)._toQuery());
		}
		// 검색 결과를 가져온다.
		SearchResponse<Object> response = null;
				
		// 사용자가 선택한 검색 조건의 total query를 총 취합하여 빌드한다.
		BoolQuery totals = totalQuery.build();
				
		// 검색 조건이 없는 경우 모든 elasticsearch데이터를 출력
		if(totals.must().size() == 0) {
		       req = SearchRequest.of(sr -> sr 
				 	.trackTotalHits(h ->h.enabled(Boolean.TRUE)) // 이 값이 false면 hits내에 존재하는 값들을 로그로 보여줄 수 없음.
				  	.size(listCount) 
				  	.from(pageStart) 
				  	.index(index)
				  	.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		}else {
		       req = SearchRequest.of(sr -> sr 
		        	.trackTotalHits(h ->h.enabled(Boolean.TRUE)) 
		        	.size(listCount) 
		        	.from(pageStart) 
		        	.index(index)
		        	.query(totals._toQuery())
		        	.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));		        
	  }
	  
	  // 검색 요청 후 응답해주는 response 
	  response = (server < 2) ? cdsClient.search(req, Object.class) : client.search(req, Object.class);
	  return response;
	}
	
	/**
	 * restful api log
	 * @param index
	 * @param pageStart
	 * @param listCount
	 * @param vo
	 * @param server
	 * @return
	 * @throws IOException
	 * @throws ParseException
	 */
	public Object restfulLogSearch(String index, int pageStart, int listCount, RestfulLogListVO vo, int server) throws IOException, ParseException {
		// client(사용자)에서 요청한 검색 객체를 생성한다. 
		SearchRequest req;
				
		// 날짜 포멧 생성
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
				
		// 검색 조건을 전부 합칠 BoolQuery Builder 생성
		Builder totalQuery = new BoolQuery.Builder();
				
		// 등록일시 검색 조건 검색 여부 체크
		if(vo.getSelectRestfulLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
					
			// 등륙일시 검색 조건 관련 쿼리를 생성시켜준다.(범위를 나타내는 쿼리를 사용)
			totalQuery.must(RangeQuery.of(r -> r	
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
					)._toQuery());
		}
				
		// 상태 코드 검색 조건 여부 체크(-1은 전체 검색)
		if(vo.getSelectRestfulLogCode() != -1) {
			// 사용자가 선택한 상태코드 값과 매칭 시킨다.
			totalQuery.must(MatchQuery.of(m -> m
					.field("code")
					.query(vo.getSelectRestfulLogCode())
					)._toQuery());
		}
		
		// 요청자 검색조건
     	if(vo.getSelectRestfulLogReqUrl() != null && !vo.getSelectRestfulLogReqUser().equals("")) {
     		totalQuery.must(WildcardQuery.of(m -> m 
     				.field("req_user")
     				.wildcard(vo.getSelectRestfulLogReqUser()+"*")		
     				)._toQuery());
		}   
     	
     	// 도메인 검색조건
     	if(vo.getSelectRestfulLogReqUrl() != null &&!vo.getSelectRestfulLogReqUrl().equals("")) {
     		totalQuery.must(MatchQuery.of(m -> m 
     				.field("req_url")
     				.query(vo.getSelectRestfulLogReqUrl())		
     				)._toQuery());
		}
     	
     	logger.info(vo.toString());
		// 검색 결과를 가져온다.
		SearchResponse<Object> response = null;
				
		// 사용자가 선택한 검색 조건의 total query를 총 취합하여 빌드한다.
		BoolQuery totals = totalQuery.build();
				
		// 검색 조건이 없는 경우 모든 elasticsearch데이터를 출력
		if(totals.must().size() == 0) {
		       req = SearchRequest.of(sr -> sr 
				 	.trackTotalHits(h ->h.enabled(Boolean.TRUE)) // 이 값이 false면 hits내에 존재하는 값들을 로그로 보여줄 수 없음.
				  	.size(listCount) 
				  	.from(pageStart) 
				  	.index(index)
				  	.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		}else {
		       req = SearchRequest.of(sr -> sr 
		        	.trackTotalHits(h ->h.enabled(Boolean.TRUE)) 
		        	.size(listCount) 
		        	.from(pageStart) 
		        	.index(index)
		        	.query(totals._toQuery())
		        	.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));		        
	  }
	  
	  // 검색 요청 후 응답해주는 response 
	  response = (server < 2) ? cdsClient.search(req, Object.class) : client.search(req, Object.class);
	  return response;
	}
	
	public int sessionCount(String index, SecurityLogListVO vo, int server) throws IOException, ParseException {
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		CountRequest cntReq = null;
		int total = 0;

		Date to = transFormat.parse(vo.getFilterStartDate());
		Date from = transFormat.parse(vo.getFilterEndDate());
		
		Query dateQuery = RangeQuery.of(r -> r
				.field("timestamp")
				.gte(JsonData.of(to))
				.lte(JsonData.of(from))
		)._toQuery();
		
		if(vo.getSelectSecurityLogCode().equals("0")){
			cntReq = CountRequest.of(cr -> cr
				.index(index)
				.query(q -> q
	            	.bool(b -> b
	            		.must(dateQuery)
	            		.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
						.must(m -> m.bool(bb -> bb.should(s -> s.term(t -> t.field("type").value("2"))).should(s -> s.term(t -> t.field("type").value("3")))))
	            	)
				)
	        );
		} else if (vo.getSelectSecurityLogCode().equals("768")) {
			Query socketQuery = RangeQuery.of(r -> r
					.field("code")
					.gte(JsonData.of("768"))
					.lte(JsonData.of("1023"))
				)._toQuery();
			
			cntReq = CountRequest.of(cr -> cr
				.index(index)
				.query(q -> q
	            	.bool(b -> b
	            		.must(dateQuery)
	            		.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	            		.must(m -> m.term(t -> t.field("type").value(vo.getSelectSecurityLogType())))
	            		.must(socketQuery)
	            	)
				)
	        );
		} else if (vo.getSelectSecurityLogCode().equals("998")) {
			cntReq = CountRequest.of(cr -> cr
				.index(index)
				.query(q -> q
	            	.bool(b -> b
	            		.must(dateQuery)
	            		.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
						.must(m -> m.term(t -> t.field("type").value(vo.getSelectSecurityLogType())))
						.must(m -> m.term(t -> t.field("code").value(0)))
	            	)
				)
	        );
		} else if (vo.getSelectSecurityLogCode().equals("999")) {
			Query etcQuery = RangeQuery.of(r -> r
					.field("code")
					.gte(JsonData.of("1"))
					.lte(JsonData.of("4095"))
				)._toQuery();
			
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
		            	.bool(b -> b
		            		.must(dateQuery)
		            		.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
							.must(m -> m.term(t -> t.field("type").value(vo.getSelectSecurityLogType())))
							.must(etcQuery)
		            	)
					)
		        );
		} else {
			cntReq = CountRequest.of(cr -> cr
				.index(index)
				.query(q -> q
	            	.bool(b -> b
	            		.must(dateQuery)
	            		.must(m -> m.match(mm -> mm.field("location").query(vo.getSelectSecurityLogLocation())))
	            		.must(m -> m.bool(bb -> bb.should(s -> s.term(t -> t.field("type").value(vo.getSelectSecurityLogType())))))
	            		.must(m -> m.bool(bb -> bb.should(s -> s.term(t -> t.field("code").value(vo.getSelectSecurityLogCode())))))
	            	)
				)
	        );
		}
		
        try {
        	CountResponse cntRes;
        	
        	if(server < 2) {
        		cntRes = cdsClient.count(cntReq);
        	} else {
        		cntRes = client.count(cntReq);
        	}
        	
        	total = (int) cntRes.count();
		} catch (Exception e) {
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				total = 0;
			} else { //연결 실패
				total = 0;
			}
			
			logger.error(e.getMessage());
		}

		return total;
	}
	
	public Object securityLogSearch(String index, int pageStart, int listCount, SecurityLogListVO vo, int server) throws IOException, ParseException {
		SearchRequest req = null;
		Builder totalQuery = new BoolQuery.Builder();
		
		// 등록일시 검색 조건 검색 여부 체크
        if(vo.getSelectSecurityLogDate() != "") {
        	SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
        	Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			// 등륙일시 검색 조건 관련 쿼리를 생성시켜준다.(범위를 나타내는 쿼리를 사용)
			totalQuery.must(RangeQuery.of(r -> r	
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
					)._toQuery());
        }
        if(vo.getSelectSecurityLogDate() == null || vo.getSelectSecurityLogDate().equals("")) {
        	SimpleDateFormat initualizeCal = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.ENGLISH);
            Calendar cal = Calendar.getInstance();
    		cal.add(Calendar.DATE, -7);
    		cal.set(Calendar.HOUR, 0);
    		cal.set(Calendar.MINUTE, 0);
    		cal.set(Calendar.SECOND, 0);
    			
    		logger.debug("cal.getTime().toString() : {}", cal.getTime().toString());
    		Date to = initualizeCal.parse(cal.getTime().toString());
    		// 등륙일시 검색 조건 관련 쿼리를 생성시켜준다.(범위를 나타내는 쿼리를 사용)
    		totalQuery.must(RangeQuery.of(r -> r	
    				.field("timestamp")
    				.gte(JsonData.of(to))	
    				)._toQuery());
        }
        // 접속방향 검색조건
     	if(vo.getSelectSecurityLogLocation() > -1 ) {
     		totalQuery.must(MatchQuery.of(m -> m 
     				.field("location")
     				.query(vo.getSelectSecurityLogLocation())
     				)._toQuery());
     	}
     	
     	// 보안 통제 로그 type 검색조건
     	vo.setSelectSecurityLogType(vo.getSelectSecurityLogType().indexOf(',') == 0 ? "" : vo.getSelectSecurityLogType());
     	if(!vo.getSelectSecurityLogType().equals("")) {
     		//terms 쿼리 안에 getSelectSystemLogType로 검색 조건을 넣어줘야함.
    		String[] typeArr = vo.getSelectSecurityLogType().split(",");
    		
    		// FieldValue를 List에 넣어서 쿼리로 조회해야함.
    		List<FieldValue> typeList = new ArrayList<FieldValue>();
    		for (String type : typeArr) {
    			if ( !type.equals("") ) {
    				typeList.add(FieldValue.of(type));
    			}
			}
    		
    		TermsQueryField termsQueryField = new TermsQueryField.Builder()
						.value(typeList)
						.build();
            totalQuery.must(TermsQuery.of(t -> t
					.terms(termsQueryField)
					.field("type")
				)._toQuery());
     	}
     	
     	// 보안 통제 로그 출발지 IP 검색조건
     	if(!vo.getSelectSecurityLogSrcIp().equals("")) {
     		totalQuery.must(MatchQuery.of(m -> m 
     				.field("src_ip")
     				.query(vo.getSelectSecurityLogSrcIp())		
     				)._toQuery());
		}    
     	
     	// 보안 통제 로그 도착지 IP 검색조건
     	if(!vo.getSelectSecurityLogDstIp().equals("")) {
     		totalQuery.must(WildcardQuery.of(w -> w
					.field("dst_ip")
					.wildcard(vo.getSelectSecurityLogDstIp()+"*"))
					._toQuery());
     	}
     	
     	// 출발지 port 검색조건
     	if (!vo.getSelectSecurityLogSrcPort().equals("")) {
     		Integer srcPort = Integer.parseInt(vo.getSelectSecurityLogSrcPort());
     		totalQuery.must(MatchQuery.of(w -> w
					.field("proxy_port")
					.query(srcPort))
					._toQuery()); 
     		
     	}
     	
     	// 세션 ID 검색조건
     	if (vo.getSelectSecurityLogSessionId()!= null && !vo.getSelectSecurityLogSessionId().equals("")) {
     		Integer sessionID = Integer.parseInt(vo.getSelectSecurityLogSessionId());
     		totalQuery.must(MatchQuery.of(w -> w
					.field("session_id")
					.query(sessionID))
					._toQuery()); 
     	}
     	
     	// 목적지 port 검색조건
     	if (!vo.getSelectSecurityLogDstPort().equals("")) {
     		Integer dstPort = Integer.parseInt(vo.getSelectSecurityLogDstPort());
     		totalQuery.must(MatchQuery.of(w -> w
					.field("dst_port")
					.query(dstPort))
					._toQuery());
     	}
     	
     	//코드 관리
     	if (!vo.getSelectSecurityLogCodeGte().equals("")|| !vo.getSelectSecurityLogCodeLte().equals("")) {
     		int lte = (vo.getSelectSecurityLogCodeLte().equals("") ? 4095 : Integer.parseInt(vo.getSelectSecurityLogCodeLte()));
     		int gte = (vo.getSelectSecurityLogCodeGte().equals("") ? 0 : Integer.parseInt(vo.getSelectSecurityLogCodeGte()));
     		totalQuery.must(RangeQuery.of(r -> r	
					.field("code")
					.lte(JsonData.of(lte))
					.gte(JsonData.of(gte))
					)._toQuery());
     	}
     	
     	// 보안 통제 로그 level 검색조건
     	if(!vo.getSecurityLogLevel().equals("0,") && vo.getSecurityLogLevel() != "") {
     		//terms 쿼리 안에 getSelectSystemLogType로 검색 조건을 넣어줘야함.
    		String[] levelArr = vo.getSecurityLogLevel().split(",");
    		
    		// FieldValue를 List에 넣어서 쿼리로 조회해야함.
    		List<FieldValue> levelList = new ArrayList<FieldValue>();
    		for (String level : levelArr) {
    			levelList.add(FieldValue.of(level));
			}
    		
    		TermsQueryField termsQueryField = new TermsQueryField.Builder()
						.value(levelList)
						.build();
            totalQuery.must(TermsQuery.of(t -> t
					.terms(termsQueryField)
					.field("level")
				)._toQuery());
     	}
     	
        // 검색 결과를 가져온다.
     	SearchResponse<Object> response = null;
     	BoolQuery totals = totalQuery.build();
     	
     	// 검색 조건이 없는 경우 모든 elasticsearch데이터를 출력
        if(totals.must().size() == 0) {
        	req = SearchRequest.of(sr -> sr 
		 			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) // 이 값이 false면 hits내에 존재하는 값들을 로그로 보여줄 수 없음.
		  			.size(listCount) 
		  			.from(pageStart) 
		  			.index(index)
		  			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc))))
        			.sort(st -> st.field( FieldSort.of(f -> f.field("session_id").order(SortOrder.Desc)))));
        }
        else if (vo.getSelectSecurityLogSessionId()!= null && !vo.getSelectSecurityLogSessionId().equals("")) {
        	if ( vo.getSelectDateFilter() == 1 ) {
	        	req = SearchRequest.of(sr -> sr 
	        			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) 
	        			.size(listCount) 
	        			.from(pageStart) 
	        			.index(index)
	        			.query(totals._toQuery())
	        			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc))))
	        			.sort(st -> st.field( FieldSort.of(f -> f.field("type").order(SortOrder.Desc))))
	        			);
        	}
        	else if ( vo.getSelectDateFilter() == 2) {
        		req = SearchRequest.of(sr -> sr 
	        			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) 
	        			.size(listCount) 
	        			.from(pageStart) 
	        			.index(index)
	        			.query(totals._toQuery())
	        			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Asc))))
	        			.sort(st -> st.field( FieldSort.of(f -> f.field("type").order(SortOrder.Desc))))
	        			);
        	}
        	else {
        		req = SearchRequest.of(sr -> sr 
	        			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) 
	        			.size(listCount) 
	        			.from(pageStart) 
	        			.index(index)
	        			.query(totals._toQuery())
	        			.sort(st -> st.field( FieldSort.of(f -> f.field("type").order(SortOrder.Desc))))
	        			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc))))
	        			);
        	}
     	}
        else {
        	req = SearchRequest.of(sr -> sr 
        			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) 
        			.size(listCount) 
        			.from(pageStart) 
        			.index(index)
        			.query(totals._toQuery())
        			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc))))
        			.sort(st -> st.field( FieldSort.of(f -> f.field("session_id").order(SortOrder.Desc)))));
        }
        // 검색 요청 후 응답해주는 response 
     	response = (server < 2) ? cdsClient.search(req, Object.class) : client.search(req, Object.class);
     		
     	return response;
    }
	
	/**
	 * DPI Log search
	 * @param pageStart
	 * @param listCount
	 * @param vo
	 * @return
	 * @throws IOException
	 * @throws ParseException
	 */
	public Object dpiLogSearch( int pageStart, int listCount, DpiLogListVO vo ) throws IOException, ParseException {
		String index = ConstUtil.ES_DPI;
		SearchRequest req = null;
		Builder totalQuery = new BoolQuery.Builder();
		
		// 등록일시 검색 조건 검색 여부 체크
        if(!vo.getSelectDate().equals("")) {
        	SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
        	Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			// 등륙일시 검색 조건 관련 쿼리를 생성시켜준다.(범위를 나타내는 쿼리를 사용)
			totalQuery.must(RangeQuery.of(r -> r	
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
					)._toQuery());
        }
        
        if(vo.getSelectDate() == null || vo.getSelectDate().equals("")) {
        	SimpleDateFormat initualizeCal = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.ENGLISH);
            Calendar cal = Calendar.getInstance();
    		cal.add(Calendar.DATE, -7);
    		cal.set(Calendar.HOUR, 0);
    		cal.set(Calendar.MINUTE, 0);
    		cal.set(Calendar.SECOND, 0);
    			
    		Date to = initualizeCal.parse(cal.getTime().toString());
    		// 등륙일시 검색 조건 관련 쿼리를 생성시켜준다.(범위를 나타내는 쿼리를 사용)
    		totalQuery.must(RangeQuery.of(r -> r	
    				.field("timestamp")
    				.gte(JsonData.of(to))
    				)._toQuery());
        }
        
        // 접속방향 검색조건
     	if(vo.getSelectLocation() > -1 ) {
     		totalQuery.must(MatchQuery.of(m -> m 
     				.field("location")
     				.query(vo.getSelectLocation())
     				)._toQuery());
     	}
     	
     	// 보안 통제 로그 type 검색조건
     	vo.setSelectType(vo.getSelectType().indexOf(',') == 0 ? "" : vo.getSelectType());
     	if(!vo.getSelectType().equals("")) {
     		//terms 쿼리 안에 getSelectSystemLogType로 검색 조건을 넣어줘야함.
    		String[] typeArr = vo.getSelectType().split(",");
    		
    		// FieldValue를 List에 넣어서 쿼리로 조회해야함.
    		List<FieldValue> typeList = new ArrayList<FieldValue>();
    		for (String type : typeArr) {
    			if ( !type.equals("") ) {
    				typeList.add(FieldValue.of(type));
    			}
			}
    		
    		TermsQueryField termsQueryField = new TermsQueryField.Builder()
						.value(typeList)
						.build();
            totalQuery.must(TermsQuery.of(t -> t
					.terms(termsQueryField)
					.field("type")
				)._toQuery());
     	}
     	
     	// 보안 통제 로그 Code 검색조건
     	vo.setSelectCode(vo.getSelectCode().indexOf(',') == 0 ? "" : vo.getSelectCode());
     	if(!vo.getSelectCode().equals("")) {
     		//terms 쿼리 안에 getSelectSystemLogType로 검색 조건을 넣어줘야함.
    		String[] codeArr = vo.getSelectCode().split(",");
    		
    		// FieldValue를 List에 넣어서 쿼리로 조회해야함.
    		List<FieldValue> codeList = new ArrayList<FieldValue>();
    		boolean isBool = false;
    		for (String code : codeArr) {
    			if ( !code.equals("") ) {
    				if ( code.equals("100") ) {
    					isBool = true;
    				}
    				else {
    					codeList.add(FieldValue.of(code));
    				}
    			}
			}
    		if ( codeList.size() > 0 ) {
	    		TermsQueryField termsQueryField = new TermsQueryField.Builder()
							.value(codeList)
							.build();
	    		if ( isBool ) {
	    			totalQuery.should(TermsQuery.of(t -> t
										.terms(termsQueryField)
										.field("code")
									)._toQuery(), 
	            					RangeQuery.of(r -> r	
										.field("code")
										.gte(JsonData.of("100"))
									)._toQuery()).minimumShouldMatch("1");
	    		}
	    		else {
	    			totalQuery.must(TermsQuery.of(t -> t
							.terms(termsQueryField)
							.field("code")
						)._toQuery());
	    		}
    		}
    		else {
    			totalQuery.must(RangeQuery.of(r -> r	
						.field("code")
						.gte(JsonData.of("100"))
					)._toQuery());
    		}
     	}
     	
     	// 세션 ID 검색조건
     	if (vo.getSelectSessionId()!= null && !vo.getSelectSessionId().equals("")) {
     		Integer sessionID = Integer.parseInt(vo.getSelectSessionId());
     		totalQuery.must(MatchQuery.of(w -> w
					.field("session_id")
					.query(sessionID))
					._toQuery()); 
     	}
     	
     	// 보안 통제 로그 level 검색조건
     	if(!vo.getSelectLevel().equals("0,") && vo.getSelectLevel() != "") {
     		//terms 쿼리 안에 getSelectSystemLogType로 검색 조건을 넣어줘야함.
    		String[] levelArr = vo.getSelectLevel().split(",");
    		// FieldValue를 List에 넣어서 쿼리로 조회해야함.
    		List<FieldValue> levelList = new ArrayList<FieldValue>();
    		for (String level : levelArr) {
    			levelList.add(FieldValue.of(level));
			}
    		
    		TermsQueryField termsQueryField = new TermsQueryField.Builder()
						.value(levelList)
						.build();
            totalQuery.must(TermsQuery.of(t -> t
					.terms(termsQueryField)
					.field("level")
				)._toQuery());
     	}
     	
	     // 프로토콜 검색조건
	 	if (vo.getSelectProtocol()!= null && !vo.getSelectProtocol().equals("")) {
	 		Integer protocol = Integer.parseInt(vo.getSelectProtocol());
	 		totalQuery.must(MatchQuery.of(w -> w
					.field("protocol")
					.query(protocol))
					._toQuery()); 
	 	}
	     	
	    // 파일명 검색조건
	 	if (vo.getSelectFilename()!= null && !vo.getSelectFilename().equals("")) {
	 		
	 		// 검색어를 소문자로 변환
	 	    String searchFilename = vo.getSelectFilename().toLowerCase();

	 		totalQuery.must(MatchQuery.of(m -> m
					.field("filename")
					.query(searchFilename)
					)._toQuery());
	 	}
	 	
 		// 메시지(detail) 검색조건
 	 	if (vo.getSelectDetail()!= null && !vo.getSelectDetail().equals("")) {
 		   totalQuery.must(MatchQuery.of(m -> m
					.field("detail")
					.query(vo.getSelectDetail())
					)._toQuery());
 	 	}
     	
        // 검색 결과를 가져온다.
     	SearchResponse<Object> response = null;
     	BoolQuery totals = totalQuery.build();
     	
     	// 검색 조건이 없는 경우 모든 elasticsearch데이터를 출력
        if(totals.must().size() == 0) {
        	req = SearchRequest.of(sr -> sr 
		 			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) // 이 값이 false면 hits내에 존재하는 값들을 로그로 보여줄 수 없음.
		  			.size(listCount) 
		  			.from(pageStart)
		  			.index(index)
		  			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc))))
        			.sort(st -> st.field( FieldSort.of(f -> f.field("session_id").order(SortOrder.Desc)))));
        }else {
        	req = SearchRequest.of(sr -> sr 
        			.trackTotalHits(h ->h.enabled(Boolean.TRUE)) 
        			.size(listCount) 
        			.from(pageStart) 
        			.index(index)
        			.query(totals._toQuery())
        			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc))))
        			.sort(st -> st.field( FieldSort.of(f -> f.field("session_id").order(SortOrder.Desc)))));
        }
        // 검색 요청 후 응답해주는 response 
     	response = (vo.getSelectServer() < ConstUtil.NA) ? cdsClient.search(req, Object.class) : client.search(req, Object.class);
     		
     	return response;
    }
	
	public int integrityChk (String index, int server) throws IOException {
		int result = 0;
		
		try {
			CountRequest cntReq = CountRequest.of(cr -> cr
					.index(index)
			);
			
			CountResponse cntRes;
			
			if(server < 2) {
				cntRes = cdsClient.count(cntReq);
        	} else {
        		cntRes = client.count(cntReq);
        	}
			
        	result = (int) cntRes.count();
		} catch (Exception e) {
			if(e.getMessage().contains("index_not_found_exception")) { //인덱스 없음
				result = -2;
			} else { //연결 실패
				result = -1;
			}
			
			logger.error(e.getMessage());
		}
		
		return result;
	}
	
	public List<Hit<Object>> searchIntegrityDashboard(String index, int location, int server) throws IOException, ParseException {
		SearchRequest req = null;
		SearchResponse<Object> response = null;
		
		
		if (location > 0) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(1) 
	                .index(index)
	                .query(q -> q.bool(b -> b.must(m -> m.term(t -> t.field("location").value(location)))))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(1) 
	                .index(index)
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		}
        
		try {
			if(server < 2) {
				response = cdsClient.search(req, Object.class);
        	} else {
        		response = client.search(req, Object.class);
        	}
		} catch (Exception e) {
			e.printStackTrace();
		}
        
        return response.hits().hits();
    }
	
	/**
	 * Elasticsearch 데이터 등록
	 * @param index
	 * @param map
	 * @param server
	 * @return
	 */
	public String insertElsLogs( String index, HashMap<String, String> map, int server ) {
		String result = "fail";
		if( map != null ) {
			ObjectMapper mapper = new ObjectMapper(); 
			IndexRequest<?> request = null;
			
			try {
				String jsonString = mapper.writeValueAsString(map);
				request = IndexRequest.of(i -> i
					    .index(index)
					    .document(new PreserializedJson(jsonString))
				);
			} catch (JsonProcessingException e1) {
				e1.printStackTrace();
			}
			
			try {

				IndexResponse response;
				if(server < 2) {
					response = cdsClient.index(request);
	        	} else {
	        		response = client.index(request);
	        	}
				result = response.result().toString();
			} catch (ElasticsearchException | IOException e) {
				logger.error("insSystemLog ElasticsearchException / IOException : "+e.getMessage());
			}
		}
		return result;
	}
	
	public SnapshotVO snapshot(String server) throws IOException {
        GetSnapshotRequest snapReq = GetSnapshotRequest.of(gn -> gn
        		.repository("secrab_backup")
        		.snapshot("*")
        		);
        
        GetSnapshotResponse res;

        if(server.equals("")) {
        	res= client.snapshot().get(snapReq);
        } else {
        	res = cdsClient.snapshot().get(snapReq);
        }
        
        SnapshotVO snapVO = new SnapshotVO();
        snapVO.setTotal(res.total());
        snapVO.setSnapshot(res.snapshots().get(0).snapshot());
        snapVO.setEndTime(res.snapshots().get(0).endTime().toString());
        
        return snapVO;
    }
	
	public void snapshotDel(String snapName, String server) throws IOException {
		DeleteSnapshotRequest snapReq = DeleteSnapshotRequest.of(dn -> dn
				.repository("secrab_backup")
				.snapshot(snapName)
				);
		
		@SuppressWarnings("unused")
		DeleteSnapshotResponse snapRes;
		if(server.equals("")) {
			snapRes = client.snapshot().delete(snapReq);
        } else {
        	snapRes = cdsClient.snapshot().delete(snapReq);
        }
	}
}
