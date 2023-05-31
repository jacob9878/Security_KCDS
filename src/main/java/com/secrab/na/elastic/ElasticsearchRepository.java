package com.secrab.na.elastic;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.secrab.na.vo.SelfTestLogListVO;
import com.secrab.na.vo.SnapshotVO;
import com.secrab.na.vo.IntegrityLogListVO;
import com.secrab.na.vo.SecurityLogListVO;
import com.secrab.na.vo.SystemLogListVO;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch.core.CountRequest;
import co.elastic.clients.elasticsearch.core.CountResponse;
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
	
	public List<Hit<Object>> systemLogSearch(String index, int pageStart, int listCount, SystemLogListVO vo, int server) throws IOException, ParseException {
		SearchRequest req = null;
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		
        //기간 검색 조건
        if(vo.getSelectSystemLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			Query dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
			
			if ((vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
				String[] typeArr = vo.getSelectSystemLogType().split(",");
					
				switch (typeArr.length) {
					case 1:
						req = SearchRequest.of(sr -> sr
								.trackTotalHits(h -> h.enabled(Boolean.FALSE))
								.size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                	.bool(b -> b
					                	.must(dateQuery)
			        						.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
					                	)
				                )
					        	.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						break;
					case 2:
						req = SearchRequest.of(sr -> sr
					      	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					       	    .size(listCount) 
					            .from(pageStart) //시작점
					            .index(index)
					            .query(q -> q
					            	.bool(b -> b
					                	.must(dateQuery)
											.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
					                	)
					            )
					        	.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						break;
				}
			} else if ((vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") && !(vo.getSelectSystemLogModule().equals(""))) {
				String[] typeArr = vo.getSelectSystemLogType().split(",");
				
				switch (typeArr.length) {
					case 1:
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                		.bool(b -> b
		        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
		        								.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
				                		)
				                )
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						break;
					case 2:
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                		.bool(b -> b
												.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
												.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
				                		)
				                )
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						break;
				}
			} else {
				 req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			 }
		} else if ((vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q.bool(b -> b.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))))
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
											.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
		} else if ((vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") && !(vo.getSelectSystemLogModule().equals(""))) {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
	        								.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
											.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
											.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
			}
		} else {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		}
        
        SearchResponse<Object> response;
    	
    	if(server < 2) {
    		response = cdsClient.search(req, Object.class);
    	} else {
    		response = client.search(req, Object.class);
    	}
        
        return response.hits().hits();
    }
	
	public int systemLogTotal(String index, int pageStart, int listCount, SystemLogListVO vo, int server) throws IOException, ParseException {
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		CountRequest cntReq = null;
		int total = 0;
		
        //기간 검색 조건
        if(vo.getSelectSystemLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			Query dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
			
			if ((vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
				String[] typeArr = vo.getSelectSystemLogType().split(",");
				
				switch (typeArr.length) {
					case 1:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q.bool(b -> b.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))))))
				                ));
						break;
					case 2:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
													.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
					                		)
					                )
								);
						break;
					}
			} else if ((vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") && !(vo.getSelectSystemLogModule().equals(""))) {
				String[] typeArr = vo.getSelectSystemLogType().split(",");
				
				switch (typeArr.length) {
					case 1:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
			        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
			        								.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
					                		)
				                ));
						break;
					case 2:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
													.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
													.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
					                		)
					                )
								);
						break;
					}
			} else {
				 cntReq = CountRequest.of(cr -> cr
							 .index(index)
				             .query(q -> q
				            		 .bool(b -> b
				            				 .must(dateQuery)
				            				 .must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
				            		 )
				             )
				 );
			}
		} 
        else if ((vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q.bool(b -> b.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))))))
			                ));
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
												.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
				                		)
				                )
							);
					break;
				}
		} else if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") && !(vo.getSelectSystemLogModule().equals(""))) {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
		        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
		        								.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
				                		)
			                ));
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
												.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
												.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
				                		)
				                )
							);
					break;
				}
		} else {
			cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))))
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
				total = -2;
			} else { //연결 실패
				total = -1;
			}
			
			logger.error(e.getMessage());
		}

		return total;
	}
	
	public List<Hit<Object>> integrityLogSearch(String index, int pageStart, int listCount, IntegrityLogListVO vo, int server) throws IOException, ParseException {
		SearchRequest req = null;
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		
		Query locationQuery = MatchQuery.of(m -> m 
		    .field("location")
		    .query(vo.getSelectIntegrityLogLocation())
		)._toQuery();
		
		Query typeQuery = MatchQuery.of(m -> m 
			.field("type")
			.query(vo.getSelectIntegrityLogReq())
		)._toQuery();
		
		Query codeQuery = MatchQuery.of(m -> m 
			.field("code")
			.query(vo.getSelectIntegrityLogStatus())
		)._toQuery();

        //기간 검색 조건
        if(vo.getSelectIntegrityLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			Query dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
			
			if (vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(typeQuery).must(codeQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(codeQuery)))
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(typeQuery)))
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(typeQuery).must(codeQuery)))
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogReq() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(typeQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(codeQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogLocation() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			}
		} 
        else if (vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(typeQuery).must(codeQuery)))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(locationQuery).must(codeQuery)))
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(locationQuery).must(typeQuery)))
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(locationQuery).must(typeQuery).must(codeQuery)))
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogReq() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(typeQuery)))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(codeQuery)))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogLocation() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(locationQuery)))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		}
        
        SearchResponse<Object> response;
    	
    	if(server < 2) {
    		response = cdsClient.search(req, Object.class);
    	} else {
    		response = client.search(req, Object.class);
    	}
        
        return response.hits().hits();
    }
	
	public int integrityLogTotal(String index, int pageStart, int listCount, IntegrityLogListVO vo, int server) throws IOException, ParseException {
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		CountRequest cntReq = null;
		int total = 0;
		
		Query locationQuery = MatchQuery.of(m -> m 
		    .field("location")
		    .query(vo.getSelectIntegrityLogLocation())
		)._toQuery();
		
		Query typeQuery = MatchQuery.of(m -> m 
			.field("type")
			.query(vo.getSelectIntegrityLogReq())
		)._toQuery();
		
		Query codeQuery = MatchQuery.of(m -> m 
			.field("code")
			.query(vo.getSelectIntegrityLogStatus())
		)._toQuery();

        //기간 검색 조건
        if(vo.getSelectIntegrityLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			Query dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
			
			if (vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(typeQuery).must(codeQuery)))
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(codeQuery)))
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(typeQuery)))
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(typeQuery).must(codeQuery)))
	            );
			} else if (vo.getSelectIntegrityLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(typeQuery)))
	            );
			} else if (vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(codeQuery)))
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery)))
	            );
			} else {
				 cntReq = CountRequest.of(cr -> cr
						 .index(index)
				         .query(q -> q.bool(b -> b.must(dateQuery)))
				 );
			}
        } 
        else if (vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(typeQuery).must(codeQuery)))
            );
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(locationQuery).must(codeQuery)))
            );
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(locationQuery).must(typeQuery)))
            );
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(locationQuery).must(typeQuery).must(codeQuery)))
            );
		} else if (vo.getSelectIntegrityLogReq() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(typeQuery)))
            );
		} else if (vo.getSelectIntegrityLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(codeQuery)))
            );
		} else if (vo.getSelectIntegrityLogLocation() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(locationQuery)))
            );
		} else {
			cntReq = CountRequest.of(cr -> cr.index(index));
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
				total = -2;
			} else { //연결 실패
				total = -1;
			}
			
			logger.error(e.getMessage());
		}

		return total;
	}
	
	public List<Hit<Object>> selfTestLogSearch(String index, int pageStart, int listCount, SelfTestLogListVO vo, int server) throws IOException, ParseException {
		SearchRequest req = null;
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		
		Query locationQuery = MatchQuery.of(m -> m 
			.field("location")
			.query(vo.getSelectSelfTestLogLocation())
		)._toQuery();
		
		Query typeQuery = MatchQuery.of(m -> m 
			.field("type")
			.query(vo.getSelectSelfTestLogReq())
		)._toQuery();
		
		Query codeQuery = MatchQuery.of(m -> m 
			.field("code")
			.query(vo.getSelectSelfTestLogStatus())
		)._toQuery();

        //기간 검색 조건
        if(vo.getSelectSelfTestLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			Query dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
			
			if (vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(typeQuery).must(codeQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(codeQuery)))
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(typeQuery)))
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(typeQuery).must(codeQuery)))
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogReq() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(typeQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(codeQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogLocation() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q.bool(b -> b.must(dateQuery)))
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			}
		} 
        else if (vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(typeQuery).must(codeQuery)))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(locationQuery).must(codeQuery)))
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(locationQuery).must(typeQuery)))
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(locationQuery).must(typeQuery).must(codeQuery)))
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogReq() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(typeQuery)))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(codeQuery)))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogLocation() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q.bool(b -> b.must(locationQuery)))
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		}
        
        SearchResponse<Object> response;
    	
    	if(server < 2) {
    		response = cdsClient.search(req, Object.class);
    	} else {
    		response = client.search(req, Object.class);
    	}
        
        return response.hits().hits();
    }
	
	public int selfTestLogTotal(String index, int pageStart, int listCount, SelfTestLogListVO vo, int server) throws IOException, ParseException {
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		CountRequest cntReq = null;
		int total = 0;
		
		Query locationQuery = MatchQuery.of(m -> m 
			.field("location")
			.query(vo.getSelectSelfTestLogLocation())
		)._toQuery();
		
		Query typeQuery = MatchQuery.of(m -> m 
			.field("type")
			.query(vo.getSelectSelfTestLogReq())
		)._toQuery();
		
		Query codeQuery = MatchQuery.of(m -> m 
			.field("code")
			.query(vo.getSelectSelfTestLogStatus())
		)._toQuery();

        //기간 검색 조건
        if(vo.getSelectSelfTestLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			Query dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
			
			if (vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(typeQuery).must(codeQuery)))
	            );
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(codeQuery)))
	            );
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(typeQuery)))
	            );
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery).must(typeQuery).must(codeQuery)))
	            );
			} else if (vo.getSelectSelfTestLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(typeQuery)))
	            );
			} else if (vo.getSelectSelfTestLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(codeQuery)))
	            );
			} else if (vo.getSelectSelfTestLogLocation() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q.bool(b -> b.must(dateQuery).must(locationQuery)))
	            );
			} else {
				 cntReq = CountRequest.of(cr -> cr
						  .index(index)
				          .query(q -> q.bool(b -> b.must(dateQuery)))
				 );
			}
        } 
        else if (vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(typeQuery).must(codeQuery)))
            );
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(locationQuery).must(codeQuery)))
            );
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(locationQuery).must(typeQuery)))
            );
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(locationQuery).must(typeQuery).must(codeQuery)))
            );
		} else if (vo.getSelectSelfTestLogReq() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(typeQuery)))
            );
		} else if (vo.getSelectSelfTestLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(codeQuery)))
            );
		} else if (vo.getSelectSelfTestLogLocation() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q.bool(b -> b.must(locationQuery)))
            );
		} else {
			cntReq = CountRequest.of(cr -> cr.index(index));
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
				total = -2;
			} else { //연결 실패
				total = -1;
			}
			
			logger.error(e.getMessage());
		}

		return total;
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
				total = -2;
			} else { //연결 실패
				total = -1;
			}
			
			logger.error(e.getMessage());
		}

		return total;
	}
	
	public List<Hit<Object>> securityLogSearch(String index, int pageStart, int listCount, SecurityLogListVO vo, int server) throws IOException, ParseException {
		SearchRequest req = null;
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		Query qb;
		
		Query locationQuery = MatchQuery.of(m -> m 
			.field("location")
			.query(vo.getSelectSecurityLogLocation())
		)._toQuery();
		
		Query srcIpQuery = MatchQuery.of(m -> m 
			.field("src_ip")
			.query(vo.getSelectSecurityLogSrcIp())		
		)._toQuery();
		
		Query proxyPortQuery = MatchQuery.of(m -> m 
			.field("proxy_port")
			.query(vo.getSelectSecurityLogSrcPort())
		)._toQuery();
		
		Query dstPortQuery = MatchQuery.of(m -> m 
			.field("dst_port")
			.query(vo.getSelectSecurityLogDstPort())
		)._toQuery();
		
		if(!vo.getSelectSecurityLogSrcIp().equals("")) {
			if(!vo.getSelectSecurityLogSrcPort().equals("")) {
				if(!vo.getSelectSecurityLogDstPort().equals("")) {
					if(vo.getSelectSecurityLogLocation() > -1) {
						qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
					} else {
						qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
					}
				} else if(vo.getSelectSecurityLogLocation() > -1) {
					qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				} else {
					qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				}
			} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
				if(vo.getSelectSecurityLogLocation() > -1) {
					qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				} else {
					qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				}
			} else if(vo.getSelectSecurityLogLocation() > -1) {
				qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			} else {
				qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			}
		} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
			if(!vo.getSelectSecurityLogDstPort().equals("")) {
				if(vo.getSelectSecurityLogLocation() > -1) {
					qb = Query.of(q -> q.bool(b -> b.must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				} else {
					qb = Query.of(q -> q.bool(b -> b.must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				}
			} else if (vo.getSelectSecurityLogLocation() > -1) {
				qb = Query.of(q -> q.bool(b -> b.must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			} else {
				qb = Query.of(q -> q.bool(b -> b.must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			}
		} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
			if (vo.getSelectSecurityLogLocation() > -1) {
				qb = Query.of(q -> q.bool(b -> b.must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			} else {
				qb = Query.of(q -> q.bool(b -> b.must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			}
		} else if(vo.getSelectSecurityLogLocation() > -1) {
			qb = Query.of(q -> q.bool(b -> b.must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
		} else {
			qb = Query.of(q -> q.bool(b -> b.must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
		}

		Query dateQuery;
		//기간 검색 조건
        if(vo.getSelectSecurityLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
		} 
        
        if (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
				case 1: 
					Query typeQuery1 = MatchQuery.of(m -> m.field("type").query(typeArr[0]))._toQuery();
					 
					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								} else {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (!vo.getSelectSecurityLogDstPort().equals("") && vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					} else {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					}

					break;
				case 2: 
					Query typeQuery2 = MatchQuery.of(m -> m.field("type").query(typeArr[0]).field("type").query(typeArr[1]))._toQuery();
					
					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								} else {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (!vo.getSelectSecurityLogDstPort().equals("") && vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					} else {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					}
					
					break;
				case 3: 
					Query typeQuery3 = MatchQuery.of(m -> m.field("type").query(typeArr[0]).field("type").query(typeArr[1]).field("type").query(typeArr[2]))._toQuery();
					
					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								} else {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (!vo.getSelectSecurityLogDstPort().equals("") && vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					} else {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					}
					
					break;
				case 4: 
					Query typeQuery4 = MatchQuery.of(m -> m.field("type").query(typeArr[0]).field("type").query(typeArr[1]).field("type").query(typeArr[2]).field("type").query(typeArr[3]))._toQuery();
					
					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								} else {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (!vo.getSelectSecurityLogDstPort().equals("") && vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					} else {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					}
					
					break;
				case 5: 
					Query typeQuery5 = MatchQuery.of(m -> m.field("type").query(typeArr[0]).field("type").query(typeArr[1]).field("type").query(typeArr[2]).field("type").query(typeArr[3]).field("type").query(typeArr[4]))._toQuery(); 

					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								} else {
									req = SearchRequest.of(sr -> sr
							        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
							        	    .size(listCount) 
							                .from(pageStart) //시작점
							                .index(index)
							                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
							        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							} else {
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
						        	    .size(listCount) 
						                .from(pageStart) //시작점
						                .index(index)
						                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (!vo.getSelectSecurityLogDstPort().equals("") && vo.getSelectSecurityLogLocation() > -1) {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						} else {
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					} else {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					}
					
					break;
			}
        } else {
        	req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.FALSE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(qb)
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
        } 
		
        SearchResponse<Object> response;
    	
    	if(server < 2) {
    		response = cdsClient.search(req, Object.class);
    	} else {
    		response = client.search(req, Object.class);
    	}
        
        return response.hits().hits();
    }
	
	public int securityLogTotal(String index, int pageStart, int listCount, SecurityLogListVO vo, int server) throws IOException, ParseException {
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		CountRequest cntReq = null;
		int total = 0;
		Query qb;
		
		Query locationQuery = MatchQuery.of(m -> m 
			.field("location")
			.query(vo.getSelectSecurityLogLocation())
		)._toQuery();
		
		Query srcIpQuery = MatchQuery.of(m -> m 
			.field("src_ip")
			.query(vo.getSelectSecurityLogSrcIp())		
		)._toQuery();
		
		Query proxyPortQuery = MatchQuery.of(m -> m 
			.field("proxy_port")
			.query(vo.getSelectSecurityLogSrcPort())
		)._toQuery();
		
		Query dstPortQuery = MatchQuery.of(m -> m 
			.field("dst_port")
			.query(vo.getSelectSecurityLogDstPort())
		)._toQuery();
		
		if(!vo.getSelectSecurityLogSrcIp().equals("")) {
			if(!vo.getSelectSecurityLogSrcPort().equals("")) {
				if(!vo.getSelectSecurityLogDstPort().equals("")) {
					if(vo.getSelectSecurityLogLocation() > -1) {
						qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
					} else {
						qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
					}
				} else if(vo.getSelectSecurityLogLocation() > -1) {
					qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				} else {
					qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				}
			} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
				if(vo.getSelectSecurityLogLocation() > -1) {
					qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				} else {
					qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				}
			} else if(vo.getSelectSecurityLogLocation() > -1) {
				qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			} else {
				qb = Query.of(q -> q.bool(b -> b.must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			}
		} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
			if(!vo.getSelectSecurityLogDstPort().equals("")) {
				if(vo.getSelectSecurityLogLocation() > -1) {
					qb = Query.of(q -> q.bool(b -> b.must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				} else {
					qb = Query.of(q -> q.bool(b -> b.must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
				}
			} else if (vo.getSelectSecurityLogLocation() > -1) {
				qb = Query.of(q -> q.bool(b -> b.must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			} else {
				qb = Query.of(q -> q.bool(b -> b.must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			}
		} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
			if (vo.getSelectSecurityLogLocation() > -1) {
				qb = Query.of(q -> q.bool(b -> b.must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			} else {
				qb = Query.of(q -> q.bool(b -> b.must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
			}
		} else if(vo.getSelectSecurityLogLocation() > -1) {
			qb = Query.of(q -> q.bool(b -> b.must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
		} else {
			qb = Query.of(q -> q.bool(b -> b.must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*")))));
		}
		
		Query dateQuery;
		//기간 검색 조건
        if(vo.getSelectSecurityLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
		}
        
        if (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
				case 1: 
					Query typeQuery1 = MatchQuery.of(m -> m.field("type").query(typeArr[0]))._toQuery();
					 
					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								} else {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					} else {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery1).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					}

					break;
				case 2: 
					Query typeQuery2 = MatchQuery.of(m -> m.field("type").query(typeArr[0]).field("type").query(typeArr[1]))._toQuery();
					
					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								} else {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					} else {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery2).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					}
					
					break;
				case 3: 
					Query typeQuery3 = MatchQuery.of(m -> m.field("type").query(typeArr[0]).field("type").query(typeArr[1]).field("type").query(typeArr[2]))._toQuery();

					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								} else {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					} else {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery3).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					}
					
					break;
				case 4: 
					Query typeQuery4 = MatchQuery.of(m -> m.field("type").query(typeArr[0]).field("type").query(typeArr[1]).field("type").query(typeArr[2]).field("type").query(typeArr[3]))._toQuery();

					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								} else {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					} else {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery4).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					}
					
					break;
				case 5: 
					Query typeQuery5 = MatchQuery.of(m -> m.field("type").query(typeArr[0]).field("type").query(typeArr[1]).field("type").query(typeArr[2]).field("type").query(typeArr[3]).field("type").query(typeArr[4]))._toQuery(); 

					if(!vo.getSelectSecurityLogSrcIp().equals("")) {
						if(!vo.getSelectSecurityLogSrcPort().equals("")) {
							if(!vo.getSelectSecurityLogDstPort().equals("")) {
								if(vo.getSelectSecurityLogLocation() > -1) {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								} else {
									cntReq = CountRequest.of(cr -> cr
						    				.index(index)
						    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
						            );
								}
							} else if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if(vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(srcIpQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogSrcPort().equals("")) {
						if(!vo.getSelectSecurityLogDstPort().equals("")) {
							if(vo.getSelectSecurityLogLocation() > -1) {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(proxyPortQuery).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							} else {
								cntReq = CountRequest.of(cr -> cr
					    				.index(index)
					    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(proxyPortQuery).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
					            );
							}
						} else if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(proxyPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(proxyPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if (!vo.getSelectSecurityLogDstPort().equals("")) {
						if (vo.getSelectSecurityLogLocation() > -1) {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(dstPortQuery).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						} else {
							cntReq = CountRequest.of(cr -> cr
				    				.index(index)
				    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(dstPortQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
				            );
						}
					} else if(vo.getSelectSecurityLogLocation() > -1) {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(locationQuery).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					} else {
						cntReq = CountRequest.of(cr -> cr
			    				.index(index)
			    				.query(Query.of(q -> q.bool(b -> b.must(typeQuery5).must(m -> m.wildcard(w -> w.field("dst_ip").value("*"+vo.getSelectSecurityLogDstIp()+"*"))))))
			            );
					}
					
					break;
			}
        } else {
        	cntReq = CountRequest.of(cr -> cr
    				.index(index)
    				.query(qb)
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
				total = -2;
			} else { //연결 실패
				total = -1;
			}
			
			logger.error(e.getMessage());
		}
        
		return total;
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
		
		DeleteSnapshotResponse snapRes;

		if(server.equals("")) {
			snapRes = client.snapshot().delete(snapReq);
        } else {
        	snapRes = cdsClient.snapshot().delete(snapReq);
        }
	}
}
