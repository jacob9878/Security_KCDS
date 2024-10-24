<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/log/restful_log.js"></script>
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
				<form id="restfulLogForm" commandName="selfTestLogInfo" action="restfulLog" method="POST">
				<form:checkbox path="/restfulLog"/>
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${restfulLogListInfo.page}"/>
					<input type="hidden" id="errCode" name="errCode" value="${restfulLogListInfo.errCode}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN005}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN041}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN041}</h3>
							<div class="excelDiv">
	                			<span id="SelfTestLogExportBtn" class="iconBtn exportBtn" onclick="doExcel()" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX012}"></span>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>${msgs.TX020}</th>
											    <td><input class="form-control form-control3" type="text" id="reservation" name="selectRestfulLogDate" value="${restfulLogListInfo.selectRestfulLogDate}"></td>
											    <th>${msgs.TX037}</th>
											    <td>
													<input class="form-control" type="text" id="selectRestfulLogReqUser" name="selectRestfulLogReqUser" value="${restfulLogListInfo.selectRestfulLogReqUser}" >
											    </td>
											    <th>${msgs.TX038}</th>
											    <td>
													<input class="form-control" type="text" id="selectRestfulLogReqUrl" name="selectRestfulLogReqUrl" value="${restfulLogListInfo.selectRestfulLogReqUrl}" >
											    </td>
											    <th>${msgs.TX035}</th>
											    <td>
													<select id="selectRestfulLogCode" name="selectRestfulLogCode" class="form-control">
													  <option value="-1">${msgs.TX036}</option>
													  <option value="1" <c:if test="${restfulLogListInfo.selectRestfulLogCode eq 1}">selected</c:if>>${msgs.TX004}</option>
													  <option value="2" <c:if test="${restfulLogListInfo.selectRestfulLogCode eq 2}">selected</c:if>>${msgs.TX005}</option>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${restfulLogListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
										  		<option value="10" <c:out value="${restfulLogListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
										  		<option value="50" <c:out value="${restfulLogListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>
												<option value="100" <c:out value="${restfulLogListInfo.listCount eq '100'?'selected':''}"/>>100${msgs.TX032}</option>
												<option value="150" <c:out value="${restfulLogListInfo.listCount eq '150'?'selected':''}"/>>150${msgs.TX032}</option>
												<option value="200" <c:out value="${restfulLogListInfo.listCount eq '200'?'selected':''}"/>>200${msgs.TX032}</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="4%" />
													<col width="8%" />
													<col width="8%" />
													<col width="8%" />
													<col width="8%" />
													<col width="8%" />
													<col width="10%" />
												</colgroup>
												<thead>
											          <tr class="title">
											            <th width="4%">No</th>
											            <th width="8%">Level</th>
											            <th width="8%">${msgs.TX037}</th>
											            <th width="8%">${msgs.TX038}</th>
											            <th width="8%">${msgs.TX035}</th>
											            <th width="8%">${msgs.TX039}</th>
											            <th width="10%">${msgs.TX020}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${restfulLogListInfo.count eq 0 }">
														<tr>
															<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((restfulLogListInfo.page - 1) * restfulLogListInfo.listCount)}"/>
														<c:forEach var="restfulLogList" items="${restfulLogListInfo.restfulLogList}" varStatus="log" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<td><c:out value="${restfulLogList.level}" /></td>
																<td><c:out value="${restfulLogList.req_user}" /></td>
																<td><c:out value="${restfulLogList.req_url}" /></td>
																<c:choose>
																	<c:when test="${restfulLogList.code eq 1}">
																		<td>${msgs.TX004}</td>
																	</c:when>
																	<c:when test="${restfulLogList.code eq 2}">
																		<td>${msgs.TX005}</td>
																	</c:when>
																	<c:when test="${restfulLogList.code eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${restfulLogList.code}" /></td>
																	</c:otherwise>
																</c:choose>
																<td><c:out value="${restfulLogList.message}" /></td>
																<td><c:out value="${restfulLogList.timestamp}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
										
										<div class="pagingWrap">
											<c:if test="${restfulLogListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${restfulLogListInfo.count}" pg="${restfulLogListInfo.page}"
														groupSize="${restfulLogListInfo.listCount}" pagingSize="10"
														jsFuncNm="goPage"
														prevImg="img src='/img/icon_arrow_before_on.png' title='${msgs.TX028}' alt='${msgs.TX028}'"
														nextImg="img src='/img/icon_arrow_back_on.png' title='${msgs.TX029}' alt='${msgs.TX029}'"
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
			<div class="modal fade" id="restfulLogWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">Elasticsearch의 상태를 확인하세요.</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* Elasticsearch와 연결이 실패하였습니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			<%@ include file="/WEB-INF/includes/footer.jsp" %>
		</div>
	</body>
</html>