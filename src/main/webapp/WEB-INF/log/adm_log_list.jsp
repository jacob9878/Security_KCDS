<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/log/adm_log.js"></script>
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
				<form id="admLogForm" commandName="admLogInfo" action="admLog" method="POST" onsubmit="return false">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${admLogListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 감사 로그관리</span></a></li>
						    <li><a href="#"><span>/ 관리자 접속 이력 로그</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">관리자 접속 이력 로그</h3>
							<div class="excelDiv">
								<span id="admLogExportBtn" class="iconBtn exportBtn" onclick="doExcel()" data-toggle="tooltip" data-placement="bottom" title="엑셀 다운로드"></span>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>등록일시</th>
											    <td><input type="text" class="form-control form-control3" id="reservation" name="selectAdmLogDate" value="${admLogListInfo.selectAdmLogDate}" /></td>
												<th>ID</th>
											    <td><input class="form-control" type="text" id="selectAdmLogId" name="selectAdmLogId" value="${admLogListInfo.selectAdmLogId}" /></td>
												<th>접속 IP</th>
											    <td><input class="form-control" type="text" id="selectAdmLogIp" name="selectAdmLogIp" value="${admLogListInfo.selectAdmLogIp}" /></td>
											    <th>Type</th>
											    <td>
													<select id="selectAdmLogDist" name="selectAdmLogDist" class="form-control form-control4"></select>
											    </td>
											    
											    <input type="hidden" id="selectAdmLogDistValue" value="${admLogListInfo.selectAdmLogDist}" />
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${admLogListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${admLogListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${admLogListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${admLogListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${admLogListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${admLogListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="4%" />
													<col width="10%" />
													<col width="10%" />
													<col width="10%" />
													<col width="20%" />
													<col width="10%" />
												</colgroup>
												<thead>
											          <tr class="title">
											            <th width="4%">No</th>
											            <th width="10%">ID</th>
											            <th width="10%">접속 IP</th>
											            <th width="10%">Type</th>
											            <th width="20%">메세지</th>
											            <th width="10%">등록일시</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${admLogListInfo.count eq 0 }">
														<tr>
															<td colspan="6" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((admLogListInfo.page - 1) * admLogListInfo.listCount)}"/>
														<c:forEach var="admLogList" items="${admLogListInfo.admLogList}" varStatus="log" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<td><c:out value="${admLogList.adm_id}" /></td>
																<td><c:out value="${admLogList.adm_ip}" /></td>
																<td><c:out value="${admLogList.code}" /></td>
																<td><c:out value="${admLogList.msg}" /></td>
																<td><c:out value="${admLogList.ins_date2}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
										
										<div class="pagingWrap">
											<c:if test="${admLogListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${admLogListInfo.count}" pg="${admLogListInfo.page}"
														groupSize="${admLogListInfo.listCount}" pagingSize="10"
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
			
			<%@ include file="/WEB-INF/includes/footer.jsp" %>
		</div>
	</body>
</html>