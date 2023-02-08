package com.secrab.na.elastic;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.elasticsearch.index.query.QueryBuilders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.secrab.na.vo.SelfTestLogListVO;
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
import co.elastic.clients.elasticsearch.snapshot.GetSnapshotRequest;
import co.elastic.clients.elasticsearch.snapshot.GetSnapshotResponse;
import co.elastic.clients.json.JsonData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
@JsonIgnoreProperties(ignoreUnknown=true)
public class ElasticsearchRepository {
	private static Logger logger = LoggerFactory.getLogger(ElasticUtil.class);
	private final ElasticsearchClient client;
	
	public List<Hit<Object>> systemLogSearch(String index, int pageStart, int listCount, SystemLogListVO vo) throws IOException, ParseException {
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
			        								.must(m -> m
			        										.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
			        								))
			        								.must(m -> m
			        										.bool(bt -> bt
			        											.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
			        								))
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
					                				.must(m -> m
															.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
													))
													.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
																.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
													))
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
				                				.must(m -> m
				    									.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
				    							))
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
					                				.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
													))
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
					                				.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
																.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
													))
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
				                				.must(dateQuery)))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				 }
		} 
        else if (vo.getSelectSystemLogLocation() > -1 && (vo.getSelectSystemLogType().equals("0") == false && vo.getSelectSystemLogType() != "")) {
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
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
	        								))
	        								.must(m -> m
	        										.bool(bt -> bt
	        											.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
	        								))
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
			                				.must(m -> m
													.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
											))
											.must(m -> m
													.bool(bt -> bt
														.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
														.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
											))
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
	                				.must(m -> m
	    									.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
	    							))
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
		                				.must(m -> m
												.bool(bt -> bt
													.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
										))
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
		                				.must(m -> m
												.bool(bt -> bt
													.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
													.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
										))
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
        
        SearchResponse<Object> response = client.search(req, Object.class);
        
//        SearchResponse<Object> response = client.search(s -> s
//                        .size(listCount) 
//                        .from(pageStart) //시작점
//                        .index(index)
//                        //.docvalueFields(f -> f.field("timestamp").format("yyyy-MM-dd HH:mm:ss.SSS"))
//                        .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc))))
//                        , Object.class
//        );
        
        //"timestamp", "yyyy-MM-dd HH:mm:ss.SSS"
        
//        SearchRequest req = SearchRequest.of(sr -> sr
//        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
//        	    .size(10)
//        	    .from(1) // only this point is different with fail case
//        	    .index("secrab-integrity")
//        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
//        System.out.println(client.search(req, Object.class));
//
//        TotalHits total = response.hits().total();
//        assert total != null;
//        boolean isExactResult = total.relation() == TotalHitsRelation.Eq;
        
        
        //example
//        SearchResponse<Object> response2 = client.search(r -> r
//                .index("secrab-system")
//                .query(q -> q
//                		.bool(b -> b
//                				.must(m-> m.term(
//                						t -> t.field("location").value(FieldValue.of("1"))
//                				))
//                		)
//                )
//                //.id("query-script") 
//                //.params("field", JsonData.of("some-field")) 
//                //.params("value", JsonData.of("some-data")),
//                ,Object.class
//        );
        
        return response.hits().hits();
    }
	
	public int systemLogTotal(String index, int pageStart, int listCount, SystemLogListVO vo) throws IOException, ParseException {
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
			        								.must(m -> m
			        										.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
			        								))
			        								.must(m -> m
			        										.bool(bt -> bt
			        											.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
			        								))
					                		)
				                ));
						break;
					case 2:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
					                				.must(m -> m
															.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
													))
													.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
																.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
													))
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
				                				.must(m -> m
				    									.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
				    							))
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
					                				.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
													))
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
					                				.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
																.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
													))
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
				            				 .must(dateQuery)))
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
		        								.must(m -> m
		        										.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
		        								))
		        								.must(m -> m
		        										.bool(bt -> bt
		        											.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
		        								))
				                		)
			                ));
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(m -> m
														.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
												))
												.must(m -> m
														.bool(bt -> bt
															.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
															.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
												))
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
		                				.must(m -> m
		    									.term(t -> t.field("location").value(vo.getSelectSystemLogLocation())
		    							))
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
			                				.must(m -> m
													.bool(bt -> bt
														.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
											))
			                		)
			                )
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(m -> m
													.bool(bt -> bt
														.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
														.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
											))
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
        	CountResponse cntRes = client.count(cntReq);
        	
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
	
	public List<Hit<Object>> integrityLogSearch(String index, int pageStart, int listCount, IntegrityLogListVO vo) throws IOException, ParseException {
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
        								.must(m -> m
        										.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())
        								))
        								.must(m -> m
        										.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())
        								))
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
        								.must(m -> m
        										.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())
        								))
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
        								.must(m -> m
        										.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())
        								))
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
    								.must(m -> m
    										.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())
    								))
    								.must(m -> m
    										.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())
    								))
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
    								.must(m -> m
    										.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq())
    								))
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
    								.must(m -> m
    										.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus())
    								))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		}
        else {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		}
        
        SearchResponse<Object> response = client.search(req, Object.class);
        
        return response.hits().hits();
    }
	
	public int integrityLogTotal(String index, int pageStart, int listCount, IntegrityLogListVO vo) throws IOException, ParseException {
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
        								.must(m -> m
        										.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq()))
        								)
        								.must(m -> m
        										.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus()))
        								)
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogReq() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m
        										.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq()))
        								)
		                		)
		                )
	            );
			} else if (vo.getSelectIntegrityLogStatus() > -1) {
				cntReq = CountRequest.of(cr -> cr
						.index(index)
						.query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
		                				.must(m -> m
        										.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus()))
        								)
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
    								.must(m -> m
    										.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq()))
    								)
    								.must(m -> m
    										.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus()))
    								)
	                		)
	                )
            );
		} else if (vo.getSelectIntegrityLogReq() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
    								.must(m -> m
    										.term(t -> t.field("type").value(vo.getSelectIntegrityLogReq()))
    								)
	                		)
	                )
            );
		} else if (vo.getSelectIntegrityLogStatus() > -1) {
			cntReq = CountRequest.of(cr -> cr
					.index(index)
					.query(q -> q
	                		.bool(b -> b
	                				.must(m -> m
    										.term(t -> t.field("code").value(vo.getSelectIntegrityLogStatus()))
    								)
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
        	CountResponse cntRes = client.count(cntReq);
        	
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
	
	public List<Hit<Object>> securityLogSearch(String index, int pageStart, int listCount, SecurityLogListVO vo) throws IOException, ParseException {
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
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
		        								.must(m -> m
		        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
		        								)
		        								.must(m -> m
		        										.bool(bl -> bl
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[0]))
		        												)
		        										)
		        								)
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
		        								.must(m -> m
		        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
		        								)
		        								.must(m -> m
		        										.bool(bl -> bl
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[0]))
		        												)
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[1]))
		        												)
		        										)
		        								)
				                		)
				                )
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						break;
					case 3:
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
		        								.must(m -> m
		        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
		        								)
		        								.must(m -> m
		        										.bool(bl -> bl
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[0]))
		        												)
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[1]))
		        												)
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[2]))
		        												)
		        										)
		        								)
				                		)
				                )
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						break;
				}
			} else if (vo.getSelectSecurityLogLocation() > -1) {
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(dateQuery)
        								.must(m -> m
        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
        								)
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
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
		        								.must(m -> m
		        										.bool(bl -> bl
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[0]))
		        												)
		        										)
		        								)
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
		        								.must(m -> m
		        										.bool(bl -> bl
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[0]))
		        												)
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[1]))
		        												)
		        										)
		        								)
				                		)
				                )
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
						break;
					case 3:
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
		        								.must(m -> m
		        										.bool(bl -> bl
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[0]))
		        												)
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[1]))
		        												)
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[2]))
		        												)
		        										)
		        								)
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
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	        								)
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        										)
	        								)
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
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	        								)
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        										)
	        								)
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	        								)
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[2]))
	        												)
	        										)
	        								)
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
			}
		} else if (vo.getSelectSecurityLogLocation() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
    								.must(m -> m
    										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
    								)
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
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        										)
	        								)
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
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        										)
	        								)
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				case 3:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[2]))
	        												)
	        										)
	        								)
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
        
        SearchResponse<Object> response = client.search(req, Object.class);
        
        return response.hits().hits();
    }
	
	public int securityLogTotal(String index, int pageStart, int listCount, SecurityLogListVO vo) throws IOException, ParseException {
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
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	        								)
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        										)
	        								)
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
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	        								)
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        										)
	        								)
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
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	        								)
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[2]))
	        												)
	        										)
	        								)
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
        								.must(m -> m
        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
        								)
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
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        										)
	        								)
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
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        										)
	        								)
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
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[2]))
	        												)
	        										)
	        								)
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
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	        								)
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        										)
	        								)
			                		)
			                )
		            );
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	        								)
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        										)
	        								)
			                		)
			                )
		            );
					break;
				case 3:
					cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	        								)
	        								.must(m -> m
	        										.bool(bl -> bl
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[0]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[1]))
	        												)
	        												.should(s -> s
	        														.term(t -> t.field("type").value(typeArr[2]))
	        												)
	        										)
	        								)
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
	    								.must(m -> m
	    										.term(t -> t.field("location").value(vo.getSelectSecurityLogLocation()))
	    								)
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
		        								.must(m -> m
		        										.bool(bl -> bl
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[0]))
		        												)
		        										)
		        								)
				                		)
				                )
			            );
						break;
					case 2:
						cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
		        								.must(m -> m
		        										.bool(bl -> bl
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[0]))
		        												)
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[1]))
		        												)
		        										)
		        								)
				                		)
				                )
			            );
						break;
					case 3:
						cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
		        								.must(m -> m
		        										.bool(bl -> bl
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[0]))
		        														
		        												)
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[1]))
		        												)
		        												.should(s -> s
		        														.term(t -> t.field("type").value(typeArr[2]))
		        												)
		        										)
		        								)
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
        	CountResponse cntRes = client.count(cntReq);
        	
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
	
	public List<Hit<Object>> selfTestLogSearch(String index, int pageStart, int listCount, SelfTestLogListVO vo) throws IOException, ParseException {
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
			
				if (vo.getSelectSelfTestLogLocation() > -1 && (vo.getSelectSelfTestLogType().equals("0") == false && vo.getSelectSelfTestLogType() != "")) {
					String[] typeArr = vo.getSelectSelfTestLogType().split(",");
					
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
			        								.must(m -> m
			        										.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
			        								))
			        								.must(m -> m
			        										.bool(bt -> bt
			        											.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
			        								))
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
					                				.must(m -> m
															.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
													))
													.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
																.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
													))
					                		)
					                )
					        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
							break;
						}
					} else if (vo.getSelectSelfTestLogLocation()> -1) {
						req = SearchRequest.of(sr -> sr
				        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
				        	    .size(listCount) 
				                .from(pageStart) //시작점
				                .index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
				                				.must(m -> m
				    									.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
				    							))
				                		)
				                )
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					} else if (vo.getSelectSelfTestLogType().equals("0") == false && vo.getSelectSelfTestLogType() != "") {
						String[] typeArr = vo.getSelectSelfTestLogType().split(",");
						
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
					                				.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
													))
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
					                				.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
																.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
													))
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
				                				.must(dateQuery)))
				        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
				 }
		} 
        else if (vo.getSelectSelfTestLogLocation() > -1 && (vo.getSelectSelfTestLogType().equals("0") == false && vo.getSelectSelfTestLogType() != "")) {
			String[] typeArr = vo.getSelectSelfTestLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					req = SearchRequest.of(sr -> sr
			        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
			        	    .size(listCount) 
			                .from(pageStart) //시작점
			                .index(index)
			                .query(q -> q
			                		.bool(b -> b
	        								.must(m -> m
	        										.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
	        								))
	        								.must(m -> m
	        										.bool(bt -> bt
	        											.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
	        								))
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
			                				.must(m -> m
													.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
											))
											.must(m -> m
													.bool(bt -> bt
														.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
														.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
											))
			                		)
			                )
			        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
					break;
				}
		} else if (vo.getSelectSelfTestLogLocation() > -1) {
			req = SearchRequest.of(sr -> sr
	        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
	        	    .size(listCount) 
	                .from(pageStart) //시작점
	                .index(index)
	                .query(q -> q
	                		.bool(b -> b
	                				.must(m -> m
	    									.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
	    							))
	                		)
	                )
	        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
		} else if (vo.getSelectSelfTestLogType().equals("0") == false && vo.getSelectSelfTestLogType() != "") {
			String[] typeArr = vo.getSelectSelfTestLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				req = SearchRequest.of(sr -> sr
		        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
		        	    .size(listCount) 
		                .from(pageStart) //시작점
		                .index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m
												.bool(bt -> bt
													.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
										))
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
		                				.must(m -> m
												.bool(bt -> bt
													.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
													.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
										))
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
        
        SearchResponse<Object> response = client.search(req, Object.class);
        
        return response.hits().hits();
    }
	
	public int selfTestLogTotal(String index, int pageStart, int listCount, SelfTestLogListVO vo) throws IOException, ParseException {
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
			
			if (vo.getSelectSelfTestLogLocation() > -1 && (vo.getSelectSelfTestLogType().equals("0") == false && vo.getSelectSelfTestLogType() != "")) {
				String[] typeArr = vo.getSelectSelfTestLogType().split(",");
				
				switch (typeArr.length) {
					case 1:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
			        								.must(m -> m
			        										.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
			        								))
			        								.must(m -> m
			        										.bool(bt -> bt
			        											.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
			        								))
					                		)
				                ));
						break;
					case 2:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
					                				.must(m -> m
															.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
													))
													.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
																.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
													))
					                		)
					                )
								);
						break;
					}
				} else if (vo.getSelectSelfTestLogLocation() > -1) {
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(dateQuery)
				                				.must(m -> m
				    									.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
				    							))
				                		)
				                )
							);
				} else if (vo.getSelectSelfTestLogType().equals("0") == false && vo.getSelectSelfTestLogType() != "") {
					String[] typeArr = vo.getSelectSelfTestLogType().split(",");
					
					switch (typeArr.length) {
					case 1:
						cntReq = CountRequest.of(cr -> cr
									.index(index)
					                .query(q -> q
					                		.bool(b -> b
					                				.must(dateQuery)
					                				.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
													))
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
					                				.must(m -> m
															.bool(bt -> bt
																.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
																.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
													))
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
				            				 .must(dateQuery)))
							);
			 }
		} 
        else if (vo.getSelectSelfTestLogLocation() > -1 && (vo.getSelectSelfTestLogType().equals("0") == false && vo.getSelectSelfTestLogType() != "")) {
			String[] typeArr = vo.getSelectSelfTestLogType().split(",");
			
			switch (typeArr.length) {
				case 1:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
		        								.must(m -> m
		        										.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
		        								))
		        								.must(m -> m
		        										.bool(bt -> bt
		        											.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
		        								))
				                		)
			                ));
					break;
				case 2:
					cntReq = CountRequest.of(cr -> cr
								.index(index)
				                .query(q -> q
				                		.bool(b -> b
				                				.must(m -> m
														.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
												))
												.must(m -> m
														.bool(bt -> bt
															.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
															.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
												))	
				                		)
				                )
							);
					break;
				}
		} else if (vo.getSelectSelfTestLogLocation() > -1) {
			cntReq = CountRequest.of(cr -> cr
						.index(index)
		                .query(q -> q
		                		.bool(b -> b
		                				.must(m -> m
		    									.term(t -> t.field("location").value(vo.getSelectSelfTestLogLocation())
		    							))
		                		)
		                )
					);
		} else if (vo.getSelectSelfTestLogType().equals("0") == false && vo.getSelectSelfTestLogType() != "") {
			String[] typeArr = vo.getSelectSelfTestLogType().split(",");
			
			switch (typeArr.length) {
			case 1:
				cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(m -> m
													.bool(bt -> bt
														.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
											))
			                		)
			                )
						);
				break;
			case 2:
				cntReq = CountRequest.of(cr -> cr
							.index(index)
			                .query(q -> q
			                		.bool(b -> b
			                				.must(m -> m
													.bool(bt -> bt
														.should(s -> s.term( t -> t.field("type").value(typeArr[0])))
														.should(s -> s.term( t -> t.field("type").value(typeArr[1])))
											))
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
        	CountResponse cntRes = client.count(cntReq);
        	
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
	
	public List<Hit<Object>> searchIntegrityDashboard(String index) throws IOException, ParseException {
		SearchRequest req = null;
			
		req = SearchRequest.of(sr -> sr
        	    .trackTotalHits(h -> h.enabled(Boolean.TRUE))
        	    .size(1) 
                .index(index)
        	    .sort(st -> st.field( FieldSort.of(f -> f.field("timestamp").order(SortOrder.Desc)))));
        
        SearchResponse<Object> response = client.search(req, Object.class);
        
        return response.hits().hits();
    }
	
	public void snapshot() throws IOException {
        System.out.println("========================= snap");
        
        GetSnapshotRequest snapReq = null;
        
        GetSnapshotResponse res = client.snapshot().get(snapReq);
        
        System.out.println(res);
        
//        Request request = new Request("GET", "/_cat/allocation?v&format=json");
//  	  
//		try {
//			HttpEntity entity = res.getEntity();
//    	    String entries = EntityUtils.toString(entity, "UTF-8");
//    	    JSONParser parser = new JSONParser();
//    	    JSONObject jsonObj = (JSONObject) parser.parse( entries.substring(1,entries.length()-1) );
//            
//		} catch (IOException e) {
//			e.printStackTrace();
//		} catch (ParseException e) {
//			e.printStackTrace();
//		}
    }
}
