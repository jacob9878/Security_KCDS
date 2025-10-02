<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/verification/significant_archive.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="verification"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper">
				<form id="significantArchiveForm" action="significantArchive" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${significantArchiveListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN046}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN051}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN051}</h3>
						</div>
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX103}</th>
											    <td>
											    	<input class="form-control" type="text" id="selectSignificant" name="selectSignificant" value="${significantArchiveListInfo.selectSignificant}">
											    </td>
											    <th>${msgs.TX098}</th>
											    <td>
											    	<select id="selectEnabled" name="selectEnabled" class="form-control">
													  <option value="" <c:if test="${significantArchiveListInfo.selectEnabled eq ''}">selected</c:if>>${msgs.TX036}</option>
													  <option value="0" <c:if test="${significantArchiveListInfo.selectEnabled eq '0'}">selected</c:if>>${msgs.TX100}</option>
													  <option value="1" <c:if test="${significantArchiveListInfo.selectEnabled eq '1'}">selected</c:if>>${msgs.TX099}</option>
													</select>
											    </td>
											    <th>${msgs.TX104}</th>
											    <td>
											    	<select id="selectEditable" name="selectEditable" class="form-control">
													  <option value="" <c:if test="${significantArchiveListInfo.selectEditable eq ''}">selected</c:if>>${msgs.TX036}</option>
													  <option value="0" <c:if test="${significantArchiveListInfo.selectEditable eq '0'}">selected</c:if>>${msgs.TX106}</option>
													  <option value="1" <c:if test="${significantArchiveListInfo.selectEditable eq '1'}">selected</c:if>>${msgs.TX105}</option>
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
	                            	<div class="btnDiv">
	                            		<span id="significantArchiveRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="significantArchiveModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="significantArchiveDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${significantArchiveListInfo.count}" /></div>
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="20" <c:out value="${significantArchiveListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${significantArchiveListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${significantArchiveListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${significantArchiveListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>
												<option value="60" <c:out value="${significantArchiveListInfo.listCount eq '60'?'selected':''}"/>>60${msgs.TX032}</option>												
											</select>
										</div>
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="significantArchiveTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="%" />
													<col width="10%" />
													<col width="10%" />
												</colgroup>
												<thead>
										          <tr class="title">
										          	<th width="1%">&nbsp;</th>
										            <th width="4%">No</th>
										            <th width="%">${msgs.TX103}</th>
										            <th width="10%">${msgs.TX098}</th>
										            <th width="10%">${msgs.TX104}</th>
										          </tr>
										      </thead>
										      <tbody class="tbodyLine">
												<c:choose>
													<c:when test="${significantArchiveListInfo.count eq 0 }">
														<tr>
															<td colspan="11" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((significantArchiveListInfo.page - 1) * significantArchiveListInfo.listCount)}"/>
														<c:forEach var="significantArchiveList" items="${significantArchiveListInfo.significantArchiveList}" varStatus="system" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectSignificantArchiveIdx')">	
																<td class="hiddenRadio">
																	<c:if test="${significantArchiveList.editable eq 1}">
																		<input type=radio class="hiddenRadio" name="selectSignificantArchiveIdx" value="${significantArchiveList.idx}">
																	</c:if>
																</td>
																<td><c:out value="${index}" /></td>
																<td class="inLine"><c:out value="${significantArchiveList.significant}" /></td>  
																<c:choose>
																	<c:when test="${significantArchiveList.enabled eq 1}">
																		<td>${msgs.TX099}</td>
																	</c:when>
																	<c:when test="${significantArchiveList.enabled eq 0}">
																		<td>${msgs.TX100}</td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${significantArchiveList.editable}" /></td>
																	</c:otherwise>
																</c:choose>
																<c:choose>
																	<c:when test="${significantArchiveList.editable eq 1}">
																		<td>${msgs.TX105}</td>
																	</c:when>
																	<c:when test="${significantArchiveList.editable eq 0}">
																		<td class="colorTdGray">${msgs.TX106}</td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${significantArchiveList.editable}" /></td>
																	</c:otherwise>
																</c:choose>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
											</tbody>
										</table>
	                          		</div>
	                          		<div class="pagingWrap">
										<c:if test="${significantArchiveListInfo.count ne 0}">
											<div class="paging">
												<navi:pager totalCnt="${significantArchiveListInfo.count}" pg="${significantArchiveListInfo.page}"
													groupSize="${significantArchiveListInfo.listCount}" pagingSize="10"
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
			
		<!-- 등록/수정 Modal -->
		<div class="modal fade" id="significantArchiveModal" role="dialog" data-keyboard="false" data-backdrop="static">
		  <div class="modal-dialog">	
		    <div class="modal-content">
		      <div class="modal-header">
		        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
		        <h4 class="modal-title">${msgs.TX103} ${msgs.TX008}</h4>
		        <hr class="modal-hr"/>
		      </div>
		      <div class="modal-body">
		        <ul>
		        	<li>
		        		<span class="madalSub">* ${msgs.TX103}</span>
		        		<input class="form-control modalInput" type="text" id="modalSignificant" name="modalSignificant" />
		        	</li>
		        	<li>
		        		<span class="madalSub">${msgs.TX098}</span>
		        		<label class="switch modalInput">
							<input class="switch-input" type="checkbox" id="modalEnabled" name="modalEnabled" checked="checked"/>
							<span class="switch-label"></span> 
							<span class="switch-handle"></span> 
						</label>
		        	</li>
		        	<li>
			        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
		        	</li>
		        </ul>
		      </div>
		      <div class="modal-footer">
		        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
		        <button type="button" class="btn btn-default" id="modalRegistBtn">${msgs.TX008}</button>
		      </div>
		    </div>
		  </div>
		</div>
			<%@include file="/WEB-INF/includes/modal.jsp"%>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>