<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/policy/policy_ip_mac.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="policy"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper">
				<section class="content-header">
					<ol>
						<li><a href="#"><img src="/img/icon-home.png"/></a></li>
					    <li><a href="#"><span>/ ${msgs.MN004}</span></a></li>
					    <li><a href="#"><span>/ ${msgs.MN016}</span></a></li>
					</ol>
					
					<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
				</section>
				
				<section class="content">
					<ul class="nav menu-tab">
					  <li class="nav-item active">
					    <a id="tabcommonIpMac" class="nav-link active" data-toggle="tab" href="#commonIpMac">${msgs.MN016}</a>
					  </li>
					  <c:if test="${userlevel eq 999}">
						  <li class="nav-item" >
						    <a id="tabnaIpMac" class="nav-link" data-toggle="tab" href="#naIpMac">${msgs.MN035}</a>
						  </li>
						  <li class="nav-item">
						    <a id="tabcdsIpMac" class="nav-link" data-toggle="tab" href="#cdsIpMac">${msgs.MN034}</a>
						  </li>
					  </c:if>
					</ul>
			
					<div class="excelDiv tabDiv">
						<span id="policySynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX011}"></span>
						<input type="hidden" id="tabId" name="ipMacTabId" value="${ipMacTabId}"/>
						<input type="hidden" id="syncTag" name="syncTag" value="${ipMacListInfo.syncTag}"/>
					</div>
					
					<div class="box-body tab-pane fade show active in" id="commonIpMac">
						<form id="commonIpMacForm" action="policyIpMac" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="page" name="page" value="${ipMacListInfo.page}"/>
							<input type="hidden" name="ipMacTabId" value="${ipMacTabId}"/>
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX038}</th>
											    <td>
													<select id="selectIpMacDomain" name="selectIpMacDomain" class="form-control">
														<option value="0">${msgs.TX033}</option>
														<option value="1" <c:if test="${ipMacListInfo.selectIpMacDomain eq 1}">selected</c:if>>H</option>
													  	<option value="2" <c:if test="${ipMacListInfo.selectIpMacDomain eq 2}">selected</c:if>>N</option>
													</select>
											    </td>
											    <th>${msgs.TX098}</th>
											    <td>
											    	<select id="selectIpMacEnabled" name="selectIpMacEnabled" class="form-control">
													  <option value="-1">${msgs.TX033}</option>
													  <option value="0" <c:if test="${ipMacListInfo.selectIpMacEnabled eq 0}">selected</c:if>>${msgs.TX100}</option>
													  <option value="1" <c:if test="${ipMacListInfo.selectIpMacEnabled eq 1}">selected</c:if>>${msgs.TX099}</option>
													</select>
											    </td>
											    <th>${msgs.TX034}</th>
											    <td><input class="form-control" type="text" id="selectIpmacIp" name="selectIpmacIp" value="${ipMacListInfo.selectIpmacIp}"/></td>
											    <th>${msgs.TX091}</th>
											    <td><input class="form-control" type="text" id="selectIpmacMAC" name="selectIpmacMAC" value="${ipMacListInfo.selectIpmacMAC}"/></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="commonIpMacRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="commonIpMacModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="commonIpMacDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${ipMacListInfo.count}" /></div>
										  	
										  	<select class="page_box" name="listCount">
												<option value="10" <c:out value="${ipMacListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${ipMacListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${ipMacListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${ipMacListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${ipMacListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="commonTable">
												<colgroup>
													<col width="1%" />
													<col width="2%" />
													<col width="6%" />
													<col width="6%" />
													<col width="%" />
													<col width="35%" />
													<col width="35%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="2%">No</th>
											            <th width="6%">${msgs.TX038}</th>
											            <th width="6%">${msgs.TX098}</th>
											            <th width="%">${msgs.TX101}</th>
											            <th width="35%">${msgs.TX034}</th>
											            <th width="35%">${msgs.TX091}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${ipMacListInfo.count eq 0 }">
														<tr>
															<td colspan="12" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((ipMacListInfo.page - 1) * ipMacListInfo.listCount)}"/>
														<c:forEach var="ipMacList" items="${ipMacListInfo.ipmacList}" varStatus="ipMac" >
															<tr onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick='clickListEventHN(this, "selectCoomonIdx")'>	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectCoomonIdx" value="${ipMacList.idx}"></td>
																<td><c:out value="${index}" /></td>
																<c:if test="${ipMacList.location eq '1'}">
																	<td class="colorTdH">H</td>
																</c:if>
																<c:if test="${ipMacList.location eq '2'}">
																	<td class="colorTdN">N</td>
																</c:if>
																<c:if test="${ipMacList.enabled eq '0'}">
																	<td>${msgs.TX100}</td>
																</c:if>
																<c:if test="${ipMacList.enabled eq '1'}">
																	<td>${msgs.TX099}</td>
																</c:if>
																<td><c:out value="${ipMacList.label}" /></td>
																<td><c:out value="${ipMacList.ip}" /></td>
																<td><c:out value="${ipMacList.mac}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${ipMacListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${ipMacListInfo.count}" pg="${ipMacListInfo.page}"
														groupSize="${ipMacListInfo.listCount}" pagingSize="10"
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
			        	</form>
		          	</div>
		          	
		          	<div class="box-body tab-pane fade" id="naIpMac">
		          		<form id="naIpMacForm" action="policyIpMac" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="naPage" name="naPage" value="${ipMacListInfo.naPage}"/>
							<input type="hidden" name="ipMacTabId" value="${ipMacTabId}"/>
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX038}</th>
											    <td>
													<select id="selectNaIpMacDomain" name="selectNaIpMacDomain" class="form-control">
														<option value="0">${msgs.TX033}</option>
														<option value="1" <c:if test="${ipMacListInfo.selectNaIpMacDomain eq 1}">selected</c:if>>H</option>
													  	<option value="2" <c:if test="${ipMacListInfo.selectNaIpMacDomain eq 2}">selected</c:if>>N</option>
													</select>
											    </td>
											    <th>${msgs.TX098}</th>
											    <td>
											    	<select id="selectNaIpMacEnabled" name="selectNaIpMacEnabled" class="form-control">
													  <option value="-1">${msgs.TX033}</option>
													  <option value="0" <c:if test="${ipMacListInfo.selectNaIpMacEnabled eq 0}">selected</c:if>>${msgs.TX100}</option>
													  <option value="1" <c:if test="${ipMacListInfo.selectNaIpMacEnabled eq 1}">selected</c:if>>${msgs.TX099}</option>
													</select>
											    </td>
											    <th>${msgs.TX034}</th>
											    <td><input class="form-control" type="text" id="selectNaIpMacIp" name="selectNaIpMacIp" value="${ipMacListInfo.selectNaIpMacIp}"/></td>
											    <th>${msgs.TX091}</th>
											    <td><input class="form-control" type="text" id="selectNaIpMacMAC" name="selectNaIpMacMAC" value="${ipMacListInfo.selectNaIpMacMAC}"/></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="naIpMacRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="naIpMacModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="naIpMacDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${ipMacListInfo.naCount}" /></div>
										  	
										  	<select class="page_box" name="listCount">
												<option value="10" <c:out value="${ipMacListInfo.naListCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${ipMacListInfo.naListCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${ipMacListInfo.naListCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${ipMacListInfo.naListCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${ipMacListInfo.naListCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="naTable">
												<colgroup>
													<col width="1%" />
													<col width="2%" />
													<col width="6%" />
													<col width="6%" />
													<col width="%" />
													<col width="35%" />
													<col width="35%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="2%">No</th>
											            <th width="6%">${msgs.TX038}</th>
											            <th width="6%">${msgs.TX098}</th>
											            <th width="%">${msgs.TX101}</th>
											            <th width="35%">${msgs.TX034}</th>
											            <th width="35%">${msgs.TX091}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${ipMacListInfo.naCount eq 0 }">
														<tr>
															<td colspan="12" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((ipMacListInfo.naPage - 1) * ipMacListInfo.naListCount)}"/>
														<c:forEach var="ipMacList" items="${ipMacListInfo.naIpmacList}" varStatus="ipMac" >
															<tr onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick='clickListEventHN(this, "selectNaIdx")'>	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectNaIdx" value="${ipMacList.idx}"></td>
																<td><c:out value="${index}" /></td>
																<c:if test="${ipMacList.location eq '1'}">
																	<td class="colorTdH">H</td>
																</c:if>
																<c:if test="${ipMacList.location eq '2'}">
																	<td class="colorTdN">N</td>
																</c:if>
																<c:if test="${ipMacList.enabled eq '0'}">
																	<td>${msgs.TX100}</td>
																</c:if>
																<c:if test="${ipMacList.enabled eq '1'}">
																	<td>${msgs.TX099}</td>
																</c:if>
																<td><c:out value="${ipMacList.label}" /></td>
																<td><c:out value="${ipMacList.ip}" /></td>
																<td><c:out value="${ipMacList.mac}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${ipMacListInfo.naCount ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${ipMacListInfo.naCount}" pg="${ipMacListInfo.naPage}"
														groupSize="${ipMacListInfo.naListCount}" pagingSize="10"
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
			        	</form>
		          	</div>
		          	<div class="box-body tab-pane fade" id="cdsIpMac">
		          		<form id="cdsIpMacForm" action="policyIpMac" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="ipmacPage" name="ipmacPage" value="${ipMacListInfo.ipmacPage}"/>
							<input type="hidden" name="ipMacTabId" value="${ipMacTabId}"/>
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX038}</th>
											    <td>
													<select id="selectCdsIpMacDomain" name="selectCdsIpMacDomain" class="form-control">
														<option value="0">${msgs.TX033}</option>
														<option value="1" <c:if test="${ipMacListInfo.selectCdsIpMacDomain eq 1}">selected</c:if>>H</option>
													  	<option value="2" <c:if test="${ipMacListInfo.selectCdsIpMacDomain eq 2}">selected</c:if>>N</option>
													</select>
											    </td>
											    <th>${msgs.TX098}</th>
											    <td>
											    	<select id="selectCdsIpMacEnabled" name="selectCdsIpMacEnabled" class="form-control">
													  <option value="-1">${msgs.TX033}</option>
													  <option value="0" <c:if test="${ipMacListInfo.selectCdsIpMacEnabled eq 0}">selected</c:if>>${msgs.TX100}</option>
													  <option value="1" <c:if test="${ipMacListInfo.selectCdsIpMacEnabled eq 1}">selected</c:if>>${msgs.TX099}</option>
													</select>
											    </td>
											    <th>${msgs.TX034}</th>
											    <td><input class="form-control" type="text" id="selectCdsIpMacIp" name="selectCdsIpMacIp" value="${ipMacListInfo.selectCdsIpMacIp}"/></td>
											    <th>${msgs.TX091}</th>
											    <td><input class="form-control" type="text" id="selectCdsIpMacMAC" name="selectCdsIpMacMAC" value="${ipMacListInfo.selectCdsIpMacMAC}"/></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="cdsIpMacRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="cdsIpMacModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="cdsIpMacDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${ipMacListInfo.ipmacCount}" /></div>
										  	
										  	<select class="page_box" name="listCount">
												<option value="10" <c:out value="${ipMacListInfo.ipmacListCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${ipMacListInfo.ipmacListCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${ipMacListInfo.ipmacListCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${ipMacListInfo.ipmacListCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${ipMacListInfo.ipmacListCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="cdsTable">
												<colgroup>
													<col width="1%" />
													<col width="2%" />
													<col width="6%" />
													<col width="6%" />
													<col width="%" />
													<col width="35%" />
													<col width="35%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="2%">No</th>
											            <th width="6%">${msgs.TX038}</th>
											            <th width="6%">${msgs.TX098}</th>
											            <th width="%">${msgs.TX101}</th>
											            <th width="35%">${msgs.TX034}</th>
											            <th width="35%">${msgs.TX091}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${ipMacListInfo.ipmacCount eq 0 }">
														<tr>
															<td colspan="12" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((ipMacListInfo.ipmacPage - 1) * ipMacListInfo.ipmacListCount)}"/>
														<c:forEach var="cdsIpMacList" items="${ipMacListInfo.cdsIpmacList}" varStatus="ipMac" >
															<tr onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick='clickListEventHN(this, "selectCdsIdx")'>	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectCdsIdx" value="${cdsIpMacList.idx}"></td>
																<td><c:out value="${index}" /></td>
																<c:if test="${cdsIpMacList.location eq '1'}">
																	<td class="colorTdH">H</td>
																</c:if>
																<c:if test="${cdsIpMacList.location eq '2'}">
																	<td class="colorTdN">N</td>
																</c:if>
																<c:if test="${cdsIpMacList.enabled eq '0'}">
																	<td>${msgs.TX100}</td>
																</c:if>
																<c:if test="${cdsIpMacList.enabled eq '1'}">
																	<td>${msgs.TX099}</td>
																</c:if>
																<td><c:out value="${cdsIpMacList.label}" /></td>
																<td><c:out value="${cdsIpMacList.ip}" /></td>
																<td><c:out value="${cdsIpMacList.mac}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${ipMacListInfo.ipmacCount ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${ipMacListInfo.ipmacCount}" pg="${ipMacListInfo.ipmacPage}"
														groupSize="${ipMacListInfo.ipmacListCount}" pagingSize="10"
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
			        	</form>
		          	</div>
				</section>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="policyIpMAcDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalDelMsg">${msgs.DI005}</p>
			      	<ul class="modalDelSubMsgDiv">
			      		<li class="modalDelSubMsg">* ${msgs.DI006}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="delIpMacBtn">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="policyWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">${msgs.TX009} ${msgs.DI007}</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* ${msgs.TX009} ${msgs.DI008}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 동기화 Modal -->
			<div class="modal fade" id="policyIpMacSyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_help.png" />
			      	<p class="modalSyncMsg">${msgs.TX052}</p>
			      	<ul class="modalSyncSubMsgDiv">
			      		<li class="modalSyncSubMsg">* ${msgs.TX053}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" id="modalSyncOkBtn">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="policyIpMacModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-ipmac-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.MN016} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-ipmac-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX038}</span>
			        		<select class="form-control modalInput" id="modalIpMacDomain" name="modalIpMacDomain">
								<option value="">${msgs.TX041}</option>
							  	<option value="1">H</option>
							  	<option value="2">N</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX098}</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalIpMacUse" name="modalIpMacUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX034}</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalIpMacIp" name="modalIpMacIp" />
			        		<button type="button" class="btn modalChkBtn" id="modalIpMacMacBtn">${msgs.TX031}</button>
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX091}</span>
			        		<input class="form-control modalInput" type="text" id="modalIpMacMac" name="modalIpMacMac" />
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX101}</span>
			        		<input class="form-control modalInput" type="text" id="modalIpMacLabel" name="modalIpMacLabel" />
			        	</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modalIpMacIdx" name="modalIpMacIdx" />
			        	</li>
			        </ul>
			        
			        <ul class="modalIpMacDiv" style="display: none;">
				        <li>
				        <input class="form-control modalInput modalInput17" type="text" id="searchIpMacTable" name="searchIpMacTable" />
				        </li>
			        	<li class="modalIpMacNetListDiv">
			        		<div class="modalIpMacNetListTableSubDiv">
								<table class="modalIpMacTable tableList" id="selectIpMacTable">
									<thead>
								    	<tr class="modalSubTitle modalSvrKeySubTitle modalIpmacSubTitle">
								        	<th>&nbsp;</th>
								            <th>${msgs.TX034}</th>
								            <th>${msgs.TX091}</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn" id="modalIpMacSelectBtn">${msgs.TX041}</button>
			        	</li>
			        	<li>
			        		<p class="modalSourceIpWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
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
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>