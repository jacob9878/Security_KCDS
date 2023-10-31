<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/log/table_event_sync.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="log"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper">
				<form id="tableEventSyncForm" commandName="tableEventSyncInfo" action="table_event_sync" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${tableEventSyncListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 감사 로그관리</span></a></li>
						    <li><a href="#"><span>/ 동기화로그</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">동기화 로그</h3>
							<div class="excelDiv">
								<span id="tableEventSyncExportBtn" class="iconBtn exportBtn" onclick="doExcel()" data-toggle="tooltip" data-placement="bottom" title="엑셀 다운로드"></span>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>테이블명</th>
											    <td><input class="form-control" type="text" id="selectTableEvent" name="selectTableEvent" value="${tableEventSyncListInfo.selectTableEvent}" /></td>
												<th>등록일시</th>
											    <td><input type="text" class="form-control form-control3" id="reservation" name="selectTableEventSyncDate" value="${tableEventSyncListInfo.selectTableEventSyncDate}" /></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button id="search_btn" class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${tableEventSyncListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${tableEventSyncListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${tableEventSyncListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${tableEventSyncListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${tableEventSyncListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${tableEventSyncListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="4%" />
													<col width="20%" />
													<col width="10%" />
													<col width="20%" />
													<col width="20%" />
												</colgroup>
												<thead>
											          <tr class="title">
											            <th width="4%">No</th>
											            <th width="20%">테이블명</th>
											            <th width="10%">상태</th>
											            <th width="20%">등록일시</th>
											            <th width="20%">수정일시</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${tableEventSyncListInfo.count eq 0 }">
														<tr>
															<td colspan="5" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((tableEventSyncListInfo.page - 1) * tableEventSyncListInfo.listCount)}"/>
														<c:forEach var="tableEventSyncList" items="${tableEventSyncListInfo.tableEventSyncList}" varStatus="log" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<td><c:out value="${tableEventSyncList.event}" /></td>
																<c:if test="${tableEventSyncList.status eq '0'}">
																	<td>완료</td>
																</c:if>
																<c:if test="${tableEventSyncList.status eq '1'}">
																	<td>요청</td>
																</c:if>
																<td><c:out value="${tableEventSyncList.ins_date2}" /></td>
																<td><c:out value="${tableEventSyncList.upd_date2}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
										
										<div class="pagingWrap">
											<c:if test="${tableEventSyncListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${tableEventSyncListInfo.count}" pg="${tableEventSyncListInfo.page}"
														groupSize="${tableEventSyncListInfo.listCount}" pagingSize="10"
														jsFuncNm="goPage"
														prevImg="img src='/img/icon_arrow_before_on.png' title='이전목록' alt='이전목록'"
														nextImg="img src='/img/icon_arrow_back_on.png' title='다음목록' alt='다음목록'"
														styleNo="1" />
												</div>
											</c:if>
										</div>
	                          		</div>
	                          	</div>
			                </div>
			          	</div>
					</section>
				</form>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="tableEventWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">* 테이블명을 입력해주세요.</p>
			      	<ul class="modalWarnSubMsgDiv"> 
			      		<li class="modalWarnSubMsg">* 동기화 로그 검색 시 테이블명이 입력되어야 합니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			
			<%@ include file="/WEB-INF/includes/footer.jsp" %>
		</div>
	</body>
</html>