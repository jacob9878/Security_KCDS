<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/policy/ip_pool.js"></script>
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
				<form id="ipPoolForm" commandName="ipPoolListInfo" action="ipPool" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${ipPoolListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN004}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN040}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN040}</h3>
							<!-- <div class="excelDiv">
								<span id="protocolExportBtn" class="exportBtn" onclick="doExcel()"></span>
	                			<span id="protocolImportBtn" class="importBtn"></span>
							</div> -->
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX034} ${msgs.TX026}</th>
												<td><input class="form-control" type="text" id="inputIps" name="inputIps" value="${ipPoolListInfo.inputIps}"></td>
												<th>${msgs.TX025}</th>
												<td><input class="form-control" type="text" id="inputDstIp" name="inputDstIp" value="${ipPoolListInfo.inputDstIp}"></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="ipPoolRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
	                            		<span id="ipPoolModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="ipPoolDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${ipPoolListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${ipPoolListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${ipPoolListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${ipPoolListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${ipPoolListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${ipPoolListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="16%" />
													<col width="10%" />
													<col width="10%" />
													<col width="10%" />
													<col width="10%" />
													<col width="10%" />
													<col width="10%" />
													<col width="8%" />
													<col width="8%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="16%">${msgs.TX025}</th>
											            <th width="10%">${msgs.TX026} 1</th>
											            <th width="10%">${msgs.TX026} 2</th>
											            <th width="10%">${msgs.TX026} 3</th>
											            <th width="10%">${msgs.TX026} 4</th>
											            <th width="10%">${msgs.TX023}</th>
											            <th width="10%">${msgs.TX024}</th>
											            <th width="8%">${msgs.TX020}</th>
											            <th width="8%">${msgs.TX021}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${ipPoolListInfo.count eq 0 }">
														<tr>
															<td colspan="8" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((ipPoolListInfo.page - 1) * ipPoolListInfo.listCount)}"/>
														<c:forEach var="ipPoolList" items="${ipPoolListInfo.ipPoolList}" varStatus="ipPool" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectIpPoolIdx")'>	
																<td class="hiddenRadio"><input type=radio id="selectIpPoolIdx" class="hiddenRadio" name="selectIpPoolIdx" value="${ipPoolList.idx}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${ipPoolList.dst_ip}" /></td>
																<td <c:if test="${ipPoolList.active eq 1}">
																	style="background-color: rgb(233, 239, 241);"
																	</c:if>>
																	<c:out value="${ipPoolList.ip_1}" />
																	<c:if test="${ipPoolList.active eq 1}">
																		<span style="color: #3f91d7;">(${msgs.TX027})</span>
																	</c:if>
																</td>
																<td <c:if test="${ipPoolList.active eq 2}">
																	style="background-color: rgb(233, 239, 241);"
																	</c:if>>
																	<c:out value="${ipPoolList.ip_2}" />
																	<c:if test="${ipPoolList.active eq 2}">
																		<span style="color: #3f91d7;">(${msgs.TX027})</span>
																	</c:if>
																</td>
																<td <c:if test="${ipPoolList.active eq 3}">
																	style="background-color: rgb(233, 239, 241);"
																	</c:if>>
																	<c:out value="${ipPoolList.ip_3}" />
																	<c:if test="${ipPoolList.active eq 3}">
																		<span style="color: #3f91d7;">(${msgs.TX027})</span>
																	</c:if>
																</td>
																<td <c:if test="${ipPoolList.active eq 4}">
																	style="background-color: rgb(233, 239, 241);"
																	</c:if>>
																	<c:out value="${ipPoolList.ip_4}" />
																	<c:if test="${ipPoolList.active eq 4}">
																		<span style="color: #3f91d7;">(${msgs.TX027})</span>
																	</c:if>
																</td>
																<td><c:out value="${ipPoolList.change_date}" /></td>
																<td><c:out value="${ipPoolList.note}" /></td>
																<td><c:out value="${ipPoolList.ins_date}" /></td>
																<td><c:out value="${ipPoolList.upd_date}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${ipPoolListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${ipPoolListInfo.count}" pg="${ipPoolListInfo.page}"
														groupSize="${ipPoolListInfo.listCount}" pagingSize="10"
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
			<div class="modal fade" id="ipPoolModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.MN040} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX025}</span>
			        		<input class="form-control modalInput" type="text" id="modalDstIp" name="modalDstIp" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX026} 1</span>
			        		<input class="form-control modalInput" type="text" id="modalIp1" name="modalIp1" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX026} 2</span>
			        		<input class="form-control modalInput" type="text" id="modalIp2" name="modalIp2" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX026} 3</span>
			        		<input class="form-control modalInput" type="text" id="modalIp3" name="modalIp3" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX026} 4</span>
			        		<input class="form-control modalInput" type="text" id="modalIp4" name="modalIp4" />
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX024}</span>
			        		<input class="form-control modalInput" type="text" id="modalIpPoolNote" name="modalIpPoolNote" />
			        	</li>
			        	<li>
			        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalIpPoolIdx" name="modalIpPoolIdx" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="modalRegistBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="IpPoolDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalDeleteBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="IpPoolWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg"></p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg"></li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>