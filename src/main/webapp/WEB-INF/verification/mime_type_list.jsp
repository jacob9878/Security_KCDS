<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/verification/mime_type.js"></script>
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
				<form id="mimeTypeForm" action="mimeType" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${mimeTypeListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN046}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN047}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN047}</h3>
						</div>
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>${msgs.TX102}</th>
											    <td>
													<input class="form-control" type="text" id="selectGroupName" name="selectGroupName" value="${mimeTypeListInfo.selectGroupName}">
											    </td>
											    <th>${msgs.TX103}</th>
											    <td>
											    	<input class="form-control" type="text" id="selectMimeType" name="selectMimeType" value="${mimeTypeListInfo.selectMimeType}">
											    </td>
											    <th>${msgs.TX104}</th>
											    <td>
											    	<select id="selectEditable" name="selectEditable" class="form-control">
													  <option value="" <c:if test="${mimeTypeListInfo.selectEditable eq ''}">selected</c:if>>${msgs.TX036}</option>
													  <option value="0" <c:if test="${mimeTypeListInfo.selectEditable eq '0'}">selected</c:if>>${msgs.TX106}</option>
													  <option value="1" <c:if test="${mimeTypeListInfo.selectEditable eq '1'}">selected</c:if>>${msgs.TX105}</option>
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
	                            		<span id="mimeTypeRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="mimeTypeModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="mimeTypeDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${mimeTypeListInfo.mimeCount}" /></div>
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="20" <c:out value="${mimeTypeListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${mimeTypeListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${mimeTypeListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${mimeTypeListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>
												<option value="60" <c:out value="${mimeTypeListInfo.listCount eq '60'?'selected':''}"/>>60${msgs.TX032}</option>												
											</select>
										</div>
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="mimeTypeTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="30%" />
													<col width="35%" />
													<col width="30%" />
												</colgroup>
												<thead>
										          <tr class="title">
										          	<th width="1%">&nbsp;</th>
										            <th width="4%">No</th>
										            <th width="30%">${msgs.TX102}</th>
										            <th width="35%">${msgs.TX103}</th>
										            <th width="30%">${msgs.TX104}</th>
										          </tr>
										      </thead>
										      <tbody class="tbodyLine">
												<c:choose>
													<c:when test="${mimeTypeListInfo.mimeCount eq 0 }">
														<tr>
															<td colspan="11" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((mimeTypeListInfo.page - 1) * mimeTypeListInfo.listCount)}"/>
														<c:forEach var="mimeTypeList" items="${mimeTypeListInfo.mimeTypeList}" varStatus="system" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectMimeTypeIdx')">	
																<td class="hiddenRadio">
																	<c:if test="${mimeTypeList.editable eq 1}">
																		<input type=radio class="hiddenRadio" name="selectMimeTypeIdx" value="${mimeTypeList.idx}">
																	</c:if>
																</td>
																<td><c:out value="${index}" /></td>
																<td class="inLine"><c:out value="${mimeTypeList.grp_name}" /></td>
																<td class="inLine"><c:out value="${mimeTypeList.mime}" /></td>  
																<c:choose>
																	<c:when test="${mimeTypeList.editable eq 1}">
																		<td>${msgs.TX105}</td>
																	</c:when>
																	<c:when test="${mimeTypeList.editable eq 0}">
																		<td class="colorTdGray">${msgs.TX106}</td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${mimeTypeList.editable}" /></td>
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
										<c:if test="${mimeTypeListInfo.mimeCount ne 0}">
											<div class="paging">
												<navi:pager totalCnt="${mimeTypeListInfo.mimeCount}" pg="${mimeTypeListInfo.page}"
													groupSize="${mimeTypeListInfo.listCount}" pagingSize="10"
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
		<div class="modal fade" id="mimeTypeModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
		        		<span class="madalSub">* ${msgs.TX102}</span>
		        		<input class="form-control modalInput" type="text" id="modalGrpName" name="modalGrpName" />
		        	</li>
		        	<li>
		        		<span class="madalSub">* ${msgs.TX103}</span>
		        		<input class="form-control modalInput" type="text" id="modalMime" name="modalMime" />
		        	</li>
		        	<li>
			        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalMimeTypeIdx" name="modalMimeTypeIdx" />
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