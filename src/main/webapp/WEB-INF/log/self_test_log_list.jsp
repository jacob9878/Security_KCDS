<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/log/self_test_log.js"></script>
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
				<form id="selfTestLogForm" commandName="selfTestLogInfo" action="selfTestLog" method="POST" onsubmit="return false">
				<form:checkbox path="/SelfTestLog"/>
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${selfTestLogListInfo.page}"/>
					<input type="hidden" id="errCode" name="errCode" value="${selfTestLogListInfo.errCode}"/>
					<input type="hidden" id="selectHideBtn" name="selectHideBtn" value="${selfTestLogListInfo.selectHideBtn}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN005}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN033}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN033}</h3>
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
												<th>${msgs.DI009}</th>
											    <td>
													<select id="selectSelfTestLogServer" name="selectSelfTestLogServer" class="form-control">
													  <option value="1" <c:if test="${selfTestLogListInfo.selectSelfTestLogServer eq 1}">selected</c:if>>${msgs.MN034}</option>
													  <option value="2" <c:if test="${selfTestLogListInfo.selectSelfTestLogServer eq 2}">selected</c:if>>${msgs.MN035}</option>
													</select>
											    </td>
												<th>${msgs.TX020}</th>
											    <td><input class="form-control form-control3" type="text" id="reservation" name="selectSelfTestLogDate" value="${selfTestLogListInfo.selectSelfTestLogDate}"></td>
											    <th>${msgs.TX037}</th>
											    <td>
													<select id="selectSelfTestLogReq" name="selectSelfTestLogReq" class="form-control">
													  <option value="-1">${msgs.TX033}</option>
													  <option value="1" <c:if test="${selfTestLogListInfo.selectSelfTestLogReq eq 1}">selected</c:if>>${msgs.TX067}</option>
													  <option value="2" <c:if test="${selfTestLogListInfo.selectSelfTestLogReq eq 2}">selected</c:if>>${msgs.TX068}</option>
													</select>
											    </td>
											    <th>${msgs.TX035}</th>
											    <td>
													<select id="selectSelfTestLogStatus" name="selectSelfTestLogStatus" class="form-control">
													  <option value="-1">${msgs.TX033}</option>
													  <option value="1" <c:if test="${selfTestLogListInfo.selectSelfTestLogStatus eq 1}">selected</c:if>>${msgs.TX004}</option>
													  <option value="2" <c:if test="${selfTestLogListInfo.selectSelfTestLogStatus eq 2}">selected</c:if>>${msgs.TX005}</option>
													</select>
											    </td>
											</tr>
											<tr>
											    <th>${msgs.TX038}</th>
											    <td>
													<select id="selectSelfTestLogLocation" name="selectSelfTestLogLocation" class="form-control">
													  <option value="-1">${msgs.TX033}</option>
													  <option value="1" <c:if test="${selfTestLogListInfo.selectSelfTestLogLocation eq 1}">selected</c:if>>H</option>
													  <option value="2" <c:if test="${selfTestLogListInfo.selectSelfTestLogLocation eq 2}">selected</c:if>>N</option>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
		                       		<div class="searchHideBtn">
										<span class="searchHideText" data-toggle="tooltip" data-placement="left" title="${msgs.TX031}${msgs.TX121}">⇲</span>
									</div>
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="processChkBtn" class="iconBtn startBtn sendStartBtn" data-toggle="tooltip" data-placement="right" title="${msgs.TX096}"></span>
	                            	</div>
	                            
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${selfTestLogListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
										  		<option value="10" <c:out value="${selfTestLogListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
										  		<option value="50" <c:out value="${selfTestLogListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>
												<option value="100" <c:out value="${selfTestLogListInfo.listCount eq '100'?'selected':''}"/>>100개씩</option>
												<option value="150" <c:out value="${selfTestLogListInfo.listCount eq '150'?'selected':''}"/>>150개씩</option>
												<option value="200" <c:out value="${selfTestLogListInfo.listCount eq '200'?'selected':''}"/>>200개씩</option>									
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
													<col width="10%" />
												</colgroup>
												<thead>
											          <tr class="title">
											            <th width="4%">No</th>
											            <th width="8%">${msgs.TX065}</th>
											            <th width="8%">${msgs.TX038}</th>
											            <th width="8%">${msgs.TX037}</th>
											            <th width="8%">${msgs.TX035}</th>
											            <th width="10%">${msgs.TX020}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${selfTestLogListInfo.count eq 0 }">
														<tr>
															<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((selfTestLogListInfo.page - 1) * selfTestLogListInfo.listCount)}"/>
														<c:forEach var="selfTestLogList" items="${selfTestLogListInfo.selfTestLogList}" varStatus="log" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<c:choose>
																	<c:when test="${selfTestLogList.node eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${selfTestLogList.node}" /></td>
																	</c:otherwise>
																</c:choose>
																<c:choose>
																	<c:when test="${selfTestLogList.location eq 1}">
																		<td class="colorTdH">H</td>
																	</c:when>
																	<c:when test="${selfTestLogList.location eq 2}">
																		<td class="colorTdN">N</td>
																	</c:when>
																	<c:when test="${selfTestLogList.location eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${selfTestLogList.location}" /></td>
																	</c:otherwise>
																</c:choose>
																<c:choose>
																	<c:when test="${selfTestLogList.type eq 1}">
																		<td>${msgs.TX067}</td>
																	</c:when>
																	<c:when test="${selfTestLogList.type eq 2}">
																		<td>${msgs.TX068}</td>
																	</c:when>
																	<c:when test="${selfTestLogList.type eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${selfTestLogList.type}" /></td>
																	</c:otherwise>
																</c:choose>
																<c:choose>
																	<c:when test="${selfTestLogList.code eq 1}">
																		<td>${msgs.TX004}</td>
																	</c:when>
																	<c:when test="${selfTestLogList.code eq 2}">
																		<td>${msgs.TX005}</td>
																	</c:when>
																	<c:when test="${selfTestLogList.code eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${selfTestLogList.code}" /></td>
																	</c:otherwise>
																</c:choose>
																<td><c:out value="${selfTestLogList.timestamp}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
										
										<div class="pagingWrap">
											<c:if test="${selfTestLogListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${selfTestLogListInfo.count}" pg="${selfTestLogListInfo.page}"
														groupSize="${selfTestLogListInfo.listCount}" pagingSize="10"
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
			<div class="modal fade" id="selfTestLogWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">${msgs.LO023}</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">${msgs.LO024}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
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
			      	<p class="modalInitMsg">${msgs.DI004}</p>
			      	<ul class="modalInitSubMsgDiv">
			      		<li class="modalDelSubMsg">${msgs.DI017}</li>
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