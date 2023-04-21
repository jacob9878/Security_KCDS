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
import lombok.extern.slf4j.Slf4j;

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
			
				if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
					String[] typeArr = vo.getSelectSystemLogType().split(",");
					
					switch (typeArr.length) {
						case 1:
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
			        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
			        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
					                		)
					                )
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							break;
						case 2:
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
					                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
													.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
					                		)
					                )
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							break;
					}
				} else if (vo.getSelectSystemLogLocation() > -1) {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
				                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
				                		)
				                )
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				} else if (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") {
						String[] typeArr = vo.getSelectSystemLogType().split(",");
						
						switch (typeArr.length) {
							case 1:
								req = SearchRequest.of(sr -> sr
						        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
						        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
				} else if (!(vo.getSelectSystemLogModule().equals(""))) {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
				} else if (vo.getSelectSystemLogLocation() > -1 && !(vo.getSelectSystemLogModule().equals("")) ) {
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
			                				.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				} else if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") && !(vo.getSelectSystemLogModule().equals(""))) {
					String[] typeArr = vo.getSelectSystemLogType().split(",");
					
					switch (typeArr.length) {
						case 1:
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
			        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
			        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
			        								.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
					                		)
					                )
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							break;
						case 2:
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
					                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
													.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
													.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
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
					        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
			        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
			        								.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
					                		)
					                )
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							break;
						case 2:
							req = SearchRequest.of(sr -> sr
					        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
					        	    .size(listCount) 
					                .from(pageStart) //시작점
					                .index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
													.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
													.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
					                		)
					                )
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							break;
					}
				} else {
					 req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
				                		)
				                )
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				 }
		} else if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
	        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
											.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
		} else if (vo.getSelectSystemLogLocation() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
		} else if (!(vo.getSelectSystemLogModule().equals(""))) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSystemLogLocation() > -1 && !(vo.getSelectSystemLogModule().equals("")) ) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
	                				.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") && !(vo.getSelectSystemLogModule().equals(""))) {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
	        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
	        								.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
											.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
											.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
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
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
			
			if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
				String[] typeArr = vo.getSelectSystemLogType().split(",");
				
				switch (typeArr.length) {
					case 1:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
			        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
			        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
					                		)
				                ));
						break;
					case 2:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
					                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
													.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
					                		)
					                )
								);
						break;
					}
			} else if (vo.getSelectSystemLogLocation() > -1) {
				cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
			                		)
			                )
						);
			} else if (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") {
				String[] typeArr = vo.getSelectSystemLogType().split(",");
					
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
				                				.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
				                		)
				                )
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
				                				.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
				                		)
				                )
							);
					break;
				}
			} else if (!(vo.getSelectSystemLogModule().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
		                		)
		                )
					);
			} else if (vo.getSelectSystemLogLocation() > -1 && !(vo.getSelectSystemLogModule().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
		                				.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
		                		)
		                )
					);
			} else if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") && !(vo.getSelectSystemLogModule().equals(""))) {
				String[] typeArr = vo.getSelectSystemLogType().split(",");
				
				switch (typeArr.length) {
					case 1:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
			        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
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
					                				.must(dateQuery)
					                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
													.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
													.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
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
					                				.must(dateQuery)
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
					                				.must(dateQuery)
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
				            		 )
				             )
				 );
			}
		} 
        else if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
		        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
		        								.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
				                		)
			                ));
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
												.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
				                		)
				                )
							);
					break;
				}
		} else if (vo.getSelectSystemLogLocation() > -1) {
			cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
		                		)
		                )
					);
		} else if (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
						);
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
		} else if (!(vo.getSelectSystemLogModule().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
	                		)
	                )
				);
		} else if (vo.getSelectSystemLogLocation() > -1 && !(vo.getSelectSystemLogModule().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
	                				.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
	                		)
	                )
				);
		} else if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "") && !(vo.getSelectSystemLogModule().equals(""))) {
			String[] typeArr = vo.getSelectSystemLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
		        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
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
				                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())))
												.must(m -> m.bool(bt -> bt.should(s -> s.term( t -> t.field("type").value(typeArr[0]))).should(s -> s.term( t -> t.field("type").value(typeArr[1])))))
												.must(m -> m.wildcard(w -> w.field("module").value("*"+vo.getSelectSystemLogModule()+"*")))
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
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogReq() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectIntegrityLogLocation() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			}
		} 
        else if (vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
	                		)
	                )
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
	                		)
	                )
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
	                		)
	                )
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogReq() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectIntegrityLogLocation() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
		                		)
		                )
	            );
			} else {
				 cntReq = CountRequest.of(cr -> cr
							 .index(index)
				             .query(q -> q
				            		 .bool(b -> b
				            				 .must(dateQuery)
				            		 )
				             )
						);
			}
        } 
        else if (vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
	                		)
	                )
            );
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
	                		)
	                )
            );
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
	                		)
	                )
            );
		} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
	                		)
	                )
            );
		} else if (vo.getSelectIntegrityLogReq() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
	                		)
	                )
            );
		} else if (vo.getSelectIntegrityLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
	                		)
	                )
            );
		} else if (vo.getSelectIntegrityLogLocation() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
	                		)
	                )
            );
		} 
        else {
				cntReq = CountRequest.of(cr -> cr
							.index(index)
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
		
        //기간 검색 조건
        if(vo.getSelectSecurityLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			Query dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
			
			if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 4:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2]))).should(s -> s.term(t -> t.field("type").value(typeArr[3])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 5:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2]))).should(s -> s.term(t -> t.field("type").value(typeArr[3]))).should(s -> s.term(t -> t.field("type").value(typeArr[4])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				//.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.match(mt -> mt.field("src_ip").query(vo.getSelectSecurityLogSrcIp())))
        								//.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                				.must(m -> m.match(mt -> mt.field("proxy_port").query(vo.getSelectSecurityLogSrcPort())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.bool(bl -> bl.should(s -> s.queryString(qs -> qs.query(vo.getSelectSecurityLogSrcPort())))))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                				//.must(m -> m.bool(bl -> bl.should(s -> s.prefix(p -> p.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.wildcard(w -> w.field("proxy_port").value("*"+vo.getSelectSecurityLogDstPort()+"*")))
        								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				//.must(m -> m.bool(bl -> bl.should(s -> s.prefix(p -> p.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (!(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
			                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount).from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
	    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
	    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	    								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount).
							from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				req = SearchRequest.of(sr -> sr
						.trackTotalHits(h -> h.enabled(Boolean.TRUE))
						.size(listCount)
						.from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
								)
						)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 2:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
							.trackTotalHits(h -> h.enabled(Boolean.TRUE))
							.size(listCount)
							.from(pageStart)
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
									)
							)
							.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
			} else {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			}
			
		} 
        else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				//.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	                				.must(m -> m.match(mt -> mt.field("src_ip").query(vo.getSelectSecurityLogSrcIp())))
    								//.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
    								.must(m -> m.match(mt -> mt.field("proxy_port").query(vo.getSelectSecurityLogSrcPort())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
							)
					)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) { 
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.bool(bl -> bl.should(s -> s.queryString(qs -> qs.query(vo.getSelectSecurityLogSrcPort())))))
	                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	                				//.must(m -> m.bool(bl -> bl.should(s -> s.prefix(p -> p.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.wildcard(w -> w.field("proxy_port").value("*"+vo.getSelectSecurityLogDstPort()+"*")))
    								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                				//.must(m -> m.bool(bl -> bl.should(s -> s.prefix(p -> p.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) { 
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (!(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) { 
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
    								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									)
							)
					.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
							)
					)
			.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));

		} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 2:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			case 3:
				req = SearchRequest.of(sr -> sr.trackTotalHits(h -> h.enabled(Boolean.TRUE)).size(listCount).from(pageStart)
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
								)
						)
				.sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				break;
			}
		}
        else {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
	
	public int securityLogTotal(String index, int pageStart, int listCount, SecurityLogListVO vo, int server) throws IOException, ParseException {
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		CountRequest cntReq = null;
		int total = 0;
		
		//기간 검색 조건
        if(vo.getSelectSecurityLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			Query dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
					.gte(JsonData.of(to))
					.lte(JsonData.of(from))
			)._toQuery();
			
			if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				case 4:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2]))).should(s -> s.term(t -> t.field("type").value(typeArr[3])))))
									)
							)
					);
					break;
				case 5:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2]))).should(s -> s.term(t -> t.field("type").value(typeArr[3]))).should(s -> s.term(t -> t.field("type").value(typeArr[4])))))
									)
							)
					);
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				case 4:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2]))).should(s -> s.term(t -> t.field("type").value(typeArr[3])))))
									)
							)
					);
					break;
				case 5:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2]))).should(s -> s.term(t -> t.field("type").value(typeArr[3]))).should(s -> s.term(t -> t.field("type").value(typeArr[4])))))
									)
							)
					);
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										)
								)
						);
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				//.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								//.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                				.must(m -> m.match(mt -> mt.field("src_ip").query(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.match(mt -> mt.field("proxy_port").query(vo.getSelectSecurityLogSrcPort())))
		                		)
		                )
	            );
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
	            );
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										)
								)
						);
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.bool(bl -> bl.should(s -> s.queryString(qs -> qs.query(vo.getSelectSecurityLogSrcPort())))))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                				//.must(m -> m.bool(bl -> bl.should(s -> s.prefix(p -> p.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.wildcard(w -> w.field("proxy_port").value("*"+vo.getSelectSecurityLogDstPort()+"*")))
        								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
		                		)
		                )
	            );
			} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
			                				//.must(m -> m.bool(bl -> bl.should(s -> s.prefix(p -> p.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
		                		)
		                )
	            );
			} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
		                		)
		                )
	            );
			} else if (!(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(dateQuery)
			                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
			                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
			                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
			                		)
			                )
		            );
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
	    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
	    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	    								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
		                		)
		                )
	            );
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										)
								)
						);
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										)
								)
						);
			} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
											)
									)
							);
					break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(dateQuery)
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
								)
						)
				);

			} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
				String[] typeArr = vo.getSelectSecurityLogType().split(",");
				
				switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
											)
									)
							);
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
											)
									)
							);
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
							.query(q -> q
									.bool(b -> b
											.must(dateQuery)
											.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
											.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
											.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
											.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
											.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
											.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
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
		                		)
		                )
	            );
			}
			
		}
        else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals(""))) { 
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									)
							)
					);
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				//.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
	                				.must(m -> m.match(mt -> mt.field("src_ip").query(vo.getSelectSecurityLogSrcIp())))
    								//.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	                				.must(m -> m.match(mt -> mt.field("proxy_port").query(vo.getSelectSecurityLogSrcPort())))
	                		)
	                )
            );
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            );
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									)
							)
					);
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcPort().equals(""))) { 
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.bool(bl -> bl.should(s -> s.queryString(qs -> qs.query(vo.getSelectSecurityLogSrcPort())))))
	                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	                				//.must(m -> m.bool(bl -> bl.should(s -> s.prefix(p -> p.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.wildcard(w -> w.field("proxy_port").value("*"+vo.getSelectSecurityLogDstPort()+"*")))
    								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	                		)
	                )
            );
		} else if (!(vo.getSelectSecurityLogSrcPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				//.must(m -> m.bool(bl -> bl.should(s -> s.prefix(p -> p.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstIp().equals(""))) { 
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
	                		)
	                )
            );
		} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
	                		)
	                )
            );
		} else if (!(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "")) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstPort().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (!(vo.getSelectSecurityLogDstIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
		                		)
		                )
	            );
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
		                		)
		                )
	            );
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
		                				.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
		                				.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
        								.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
		                		)
		                )
	            );
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
    								.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
    								.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
    								.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
    								.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
	                		)
	                )
            );
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									)
							)
					);
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									)
							)
					);
		} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (!(vo.getSelectSecurityLogSrcIp().equals("")) && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) ) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogDstPort().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstIp().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if ((vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
										)
								)
						);
				break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1 && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
							.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
									.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
									.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
									.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
									.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
							)
					)
			);

		} else if (vo.getSelectSecurityLogLocation() > -1 && (vo.getSelectSecurityLogType().equals("0") == false && vo.getSelectSecurityLogType() != "") && !(vo.getSelectSecurityLogSrcIp().equals("")) && !(vo.getSelectSecurityLogDstIp().equals("")) && !(vo.getSelectSecurityLogSrcPort().equals("")) && !(vo.getSelectSecurityLogDstPort().equals(""))) {
			String[] typeArr = vo.getSelectSecurityLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0])))))
										)
								)
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1])))))
										)
								)
						);
				break;
			case 3:
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
								.bool(b -> b
										.must(m -> m.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation())))
										.must(m -> m.term(t -> t.field("src_ip").value(vo.getSelectSecurityLogSrcIp())))
										.must(m -> m.term(t -> t.field("dst_ip").value(vo.getSelectSecurityLogDstIp())))
										.must(m -> m.term(t -> t.field("proxy_port").value(vo.getSelectSecurityLogSrcPort())))
										.must(m -> m.term(t -> t.field("dst_port").value(vo.getSelectSecurityLogDstPort())))
										.must(m -> m.bool(bl -> bl.should(s -> s.term(t -> t.field("type").value(typeArr[0]))).should(s -> s.term(t -> t.field("type").value(typeArr[1]))).should(s -> s.term(t -> t.field("type").value(typeArr[2])))))
								)
						)
				);
				break;
			}
		} 
        else {
        	cntReq = CountRequest.of(cr -> cr
					.index(index)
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
	
	public List<Hit<Object>> selfTestLogSearch(String index, int pageStart, int listCount, SelfTestLogListVO vo, int server) throws IOException, ParseException {
		SearchRequest req = null;
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");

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
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
		                		)
		                )
		                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogReq() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogStatus() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else if (vo.getSelectSelfTestLogLocation() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			} else {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                		)
		                )
		        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
			}
		} 
        else if (vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
	                		)
	                )
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
	                		)
	                )
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
	                		)
	                )
	                .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogReq() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogStatus() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogLocation() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
		                		)
		                )
	            );
			} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectSelfTestLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
		                		)
		                )
	            );
			} else if (vo.getSelectSelfTestLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectSelfTestLogLocation() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
		                		)
		                )
	            );
			} else {
				 cntReq = CountRequest.of(cr -> cr
							 .index(index)
				             .query(q -> q
				            		 .bool(b -> b
				            				 .must(dateQuery)
				            		 )
				             )
						);
			}
        } 
        else if (vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
	                		)
	                )
            );
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
	                		)
	                )
            );
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
	                		)
	                )
            );
		} else if (vo.getSelectSelfTestLogLocation() > -1 && vo.getSelectSelfTestLogReq() > -1 && vo.getSelectSelfTestLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
    								.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
	                		)
	                )
            );
		} else if (vo.getSelectSelfTestLogReq() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m.term(t -> t.field("type").value(vo.getSelectSelfTestLogReq())))
	                		)
	                )
            );
		} else if (vo.getSelectSelfTestLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("code").value(vo.getSelectSelfTestLogStatus())))
	                		)
	                )
            );
		} else if (vo.getSelectSelfTestLogLocation() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
	                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())))
	                		)
	                )
            );
		}
        else {
			cntReq = CountRequest.of(cr -> cr
						.index(index)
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
	
	public int sessionCount(String index, IntegrityLogListVO vo, int server) throws IOException, ParseException {
		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		CountRequest cntReq = null;
		int total = 0;

        //기간 검색 조건
        if(vo.getSelectIntegrityLogDate() != "") {
			Date to = transFormat.parse(vo.getFilterStartDate());
			Date from = transFormat.parse(vo.getFilterEndDate());
			
			Query dateQuery = RangeQuery.of(r -> r
					.field("timestamp")
			)._toQuery();
			
			if (vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1 && vo.getSelectIntegrityLogReq() > -1 && vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
        								.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())))
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogLocation() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m.term(t -> t.field("location").value(vo.getSelectIntegrityLogLocation())))
		                		)
		                )
	            );
			} else {
				 cntReq = CountRequest.of(cr -> cr
							 .index(index)
				             .query(q -> q
				            		 .bool(b -> b
				            				 .must(dateQuery)
				            		 )
				             )
						);
			}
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
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(1) 
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
									.must(m -> m.term(t -> t.field("location").value(location)))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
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
