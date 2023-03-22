<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/log/install_log.js"></script>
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
				<form id="installLogForm" commandName="installLogInfo" action="installLog" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${installLogListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 감사 로그관리</span></a></li>
						    <li><a href="#"><span>/ 설치 및 업데이트 로그</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">설치 및 업데이트 로그</h3>
							<div class="excelDiv">
								<!-- <span id="installLogExportBtn" class="iconBtn exportBtn" onclick="doExcel()" data-toggle="tooltip" data-placement="bottom" title="엑셀 다운로드"></span> -->
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>Level</th>
											    <td>
													<select id="selectInstallLogLevel" name="selectInstallLogLevel" class="form-control">
														<option value="All">전체</option>
														<option value="I" <c:if test="${installLogListInfo.selectInstallLogLevel eq 'I'}">selected</c:if>>Info</option>
														<option value="E" <c:if test="${installLogListInfo.selectInstallLogLevel eq 'E'}">selected</c:if>>Error</option>
													</select>
											    </td>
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
										  	<div class="total_box installLog_total">Total <c:out value="${installLogListInfo.count}" /></div>
										  	
										  	<%-- <select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${installLogListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${installLogListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${installLogListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${installLogListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${installLogListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>									
											</select> --%>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="4%" />
													<col width="20%" />
													<col/>
													<col width="20%" />
												</colgroup>
												<thead>
											          <tr class="title">
											            <th width="4%">No</th>
											            <th width="20%">Level</th>
											            <th>메세지</th>
											            <th width="20%">등록일시</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${installLogListInfo.count eq 0 }">
														<tr>
															<td colspan="4" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((installLogListInfo.page - 1) * installLogListInfo.listCount)}"/>
														<c:forEach var="installLog" items="${installLogListInfo.installLogList}" varStatus="log" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<c:choose>
																	<c:when test="${installLog.level eq 1}">
																		<td>INFO</td>
																	</c:when>
																	<c:when test="${installLog.level eq 2}">
																		<td>DEBUG</td>
																	</c:when>
																	<c:when test="${installLog.level eq 4}">
																		<td>WARNING</td>
																	</c:when>
																	<c:when test="${installLog.level eq 8}">
																		<td>ERROR</td>
																	</c:when>
																	<c:when test="${installLog.level eq 16}">
																		<td>PACKET</td>
																	</c:when>
																	<c:when test="${installLog.level eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${installLog.level}" /></td>
																	</c:otherwise>
																</c:choose>
																<td><c:out value="${installLog.msg}" /></td>
																<td><c:out value="${installLog.ins_date}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
										<%-- 
										<div class="pagingWrap">
											<c:if test="${installLogListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${installLogListInfo.count}" pg="${installLogListInfo.page}"
														groupSize="${installLogListInfo.listCount}" pagingSize="10"
														jsFuncNm="goPage"
														prevImg="img src='/img/icon_arrow_before_on.png' title='이전목록' alt='이전목록'"
														nextImg="img src='/img/icon_arrow_back_on.png' title='다음목록' alt='다음목록'"
														styleNo="1" />
												</div>
											</c:if>
										</div> --%>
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