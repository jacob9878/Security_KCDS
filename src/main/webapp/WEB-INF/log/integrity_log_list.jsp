<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/log/integrity_log.js"></script>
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
				<form id="integrityLogForm" commandName="integrityLogInfo" action="integrityLog" method="POST" onsubmit="return false">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${integrityLogListInfo.page}"/>
					<input type="hidden" id="errCode" name="errCode" value="${integrityLogListInfo.errCode}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 감사 로그관리</span></a></li>
						    <li><a href="#"><span>/ 무결성 검증 로그</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">무결성 검증 로그</h3>
							<div class="excelDiv">
	                			<span id="integrityLogExportBtn" class="iconBtn exportBtn" onclick="doExcel()" data-toggle="tooltip" data-placement="bottom" title="엑셀 다운로드"></span>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>구분</th>
											    <td>
													<select id="selectIntegrityLogServer" name="selectIntegrityLogServer" class="form-control">
													  <option value="1" <c:if test="${integrityLogListInfo.selectIntegrityLogServer eq 1}">selected</c:if>>범용보안통제서버</option>
													  <option value="2" <c:if test="${integrityLogListInfo.selectIntegrityLogServer eq 2}">selected</c:if>>체계연동통제서버</option>
													</select>
											    </td>
												<th>등록일시</th>
											    <td><input class="form-control form-control3" type="text" id="reservation" name="selectIntegrityLogDate" value="${integrityLogListInfo.selectIntegrityLogDate}" /></td>
											    <th>요청자</th>
											    <td>
													<select id="selectIntegrityLogReq" name="selectIntegrityLogReq" class="form-control">
													  <option value="-1">전체</option>
													  <option value="1" <c:if test="${integrityLogListInfo.selectIntegrityLogReq eq 1}">selected</c:if>>자동</option>
													  <option value="2" <c:if test="${integrityLogListInfo.selectIntegrityLogReq eq 2}">selected</c:if>>수동</option>
													</select>
											    </td>
											    <th>상태코드</th>
											    <td>
													<select id="selectIntegrityLogStatus" name="selectIntegrityLogStatus" class="form-control">
													  <option value="-1">전체</option>
													  <option value="1" <c:if test="${integrityLogListInfo.selectIntegrityLogStatus eq 1}">selected</c:if>>성공</option>
													  <option value="2" <c:if test="${integrityLogListInfo.selectIntegrityLogStatus eq 2}">selected</c:if>>실패</option>
													</select>
											    </td>
											</tr>
											<tr>
												<th>도메인</th>
											    <td>
													<select id="selectIntegrityLogLocation" name="selectIntegrityLogLocation" class="form-control">
													  <option value="-1">전체</option>
													  <option value="1" <c:if test="${integrityLogListInfo.selectIntegrityLogLocation eq 1}">selected</c:if>>H</option>
													  <option value="2" <c:if test="${integrityLogListInfo.selectIntegrityLogLocation eq 2}">selected</c:if>>N</option>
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
	                            	<div class="btnDiv">
	                            		<span id="integrityLogChkBtn" class="iconBtn startBtn sendStartBtn" data-toggle="tooltip" data-placement="right" title="무결성 수동검사"></span>
	                            		<div class="integrityLodingDiv" style="display: none;"><div class="loader"></div><p>무결성 수동검사가 진행중입니다. 잠시만 기다려주세요.</p></div>
	                            	</div>
	                            
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${integrityLogListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${integrityLogListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="50" <c:out value="${integrityLogListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>
												<option value="100" <c:out value="${integrityLogListInfo.listCount eq '100'?'selected':''}"/>>100개씩</option>
												<option value="150" <c:out value="${integrityLogListInfo.listCount eq '150'?'selected':''}"/>>150개씩</option>
												<option value="200" <c:out value="${integrityLogListInfo.listCount eq '200'?'selected':''}"/>>200개씩</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="4%" />
													<col width="6%" />
													<col width="4%" />
													<col width="4%" />
													<col width="4%" />
													<col width="20%" />
													<col width="15%" />
													<col width="10%" />
												</colgroup>
												<thead>
											          <tr class="title">
											            <th width="4%">No</th>
											            <th width="6%">Node</th>
											            <th width="4%">도메인</th>
											            <th width="4%">요청자</th>
											            <th width="4%">상태코드</th>
											            <th width="20%">메시지</th>
											            <th width="15%">파일명</th>
											            <th width="10%">등록일시</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${integrityLogListInfo.count eq 0 }">
														<tr>
															<td colspan="8" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((integrityLogListInfo.page - 1) * integrityLogListInfo.listCount)}"/>
														<c:forEach var="integrityLogList" items="${integrityLogListInfo.integrityLogList}" varStatus="log" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<c:choose>
																	<c:when test="${integrityLogList.node eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${integrityLogList.node}" /></td>
																	</c:otherwise>
																</c:choose>
																<c:choose>
																	<c:when test="${integrityLogList.location eq 1}">
																		<td class="colorTdH">H</td>
																	</c:when>
																	<c:when test="${integrityLogList.location eq 2}">
																		<td class="colorTdN">N</td>
																	</c:when>
																	<c:when test="${integrityLogList.location eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${integrityLogList.location}" /></td>
																	</c:otherwise>
																</c:choose>
																<c:choose>
																	<c:when test="${integrityLogList.type eq 1}">
																		<td>자동</td>
																	</c:when>
																	<c:when test="${integrityLogList.type eq 2}">
																		<td>수동</td>
																	</c:when>
																	<c:when test="${integrityLogList.type eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${integrityLogList.type}" /></td>
																	</c:otherwise>
																</c:choose>
																<c:choose>
																	<c:when test="${integrityLogList.code eq 1}">
																		<td>성공</td>
																	</c:when>
																	<c:when test="${integrityLogList.code eq 2}">
																		<td>실패</td>
																	</c:when>
																	<c:when test="${integrityLogList.code eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${integrityLogList.code}" /></td>
																	</c:otherwise>
																</c:choose>
																<td><c:out value="${integrityLogList.message}" /></td>
																<td><c:out value="${integrityLogList.filename}" /></td>
																<td><c:out value="${integrityLogList.timestamp}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${integrityLogListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${integrityLogListInfo.count}" pg="${integrityLogListInfo.page}"
														groupSize="${integrityLogListInfo.listCount}" pagingSize="10"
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
			<div class="modal fade" id="integrityLogWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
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
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 수동검사 Modal -->
			<div class="modal fade" id="dashboardProcessChkModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalInitMsg">무결성 수동 검사를 진행하시겠습니까?</p>
			      	<ul class="modalInitSubMsgDiv">
			      		<li class="modalDelSubMsg">* 무결성 수동 검사를 진행합니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalProcessChkBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@ include file="/WEB-INF/includes/footer.jsp" %>
		</div>
	</body>
</html>