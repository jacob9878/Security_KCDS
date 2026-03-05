<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/adm/adm_policy.js"></script>
		<script src="/js/include/crypto/jsbn.js"></script>
		<script src="/js/include/crypto/rsa.js"></script>
		<script src="/js/include/crypto/prng4.js"></script>
		<script src="/js/include/crypto/rng.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="adm"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper">
				<form id="admPolicyForm" action="admPolicy" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${admPolicyListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN002}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN011}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN011}</h3>
							<!-- <div class="excelDiv">
	                			<span id="admPolicyImportBtn" class="importBtn"></span>
							</div> -->
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>${msgs.TX195}</th>
											    <td><input class="form-control" type="text" id="inputAdmPolicyKey" name="inputAdmPolicyKey" value="${admPolicyListInfo.inputAdmPolicyKey}"></td>
											    <%-- <th>사용여부</th>
											    <td>
													<select id="selectAdmPolicyUse" name="selectAdmPolicyUse" class="form-control">
													  <option value="0">선택</option>
													  <option value="2" <c:if test="${admPolicyListInfo.selectAdmPolicyUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${admPolicyListInfo.selectAdmPolicyUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td> --%>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
			                            <span id="admPolicyModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${admPolicyListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${admPolicyListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${admPolicyListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${admPolicyListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${admPolicyListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${admPolicyListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="10%" />
													<col width="10%" />
													<col width="20%" />
													<col width="20%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="10%">${msgs.TX195}</th>
											            <th width="10%">${msgs.TX195} ${msgs.TX196}</th>
											            <th width="20%">${msgs.TX122}</th>
											            <th width="20%">${msgs.TX196}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${admPolicyListInfo.count eq 0 }">
														<tr>
															<td colspan="7" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((admPolicyListInfo.page - 1) * admPolicyListInfo.listCount)}"/>
														<c:forEach var="admPolicyList" items="${admPolicyListInfo.admPolicyList}" varStatus="adm" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectAdmPolicyKey')">	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectAdmPolicyKey" value="${admPolicyList.pkey}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${admPolicyList.pkey}" /></td>
																<td><c:out value="${admPolicyList.pkey_note}" /></td>
																<c:choose>
                                                                    <c:when test="${admPolicyList.pkey eq 'default_pswd' or admPolicyList.pkey eq 'mail_pswd'}">
																		<td>*****************</td>
																	</c:when>
                                                                    <c:when test="${admPolicyList.pkey eq 'mail_user'}">
																		<td class="mailUser"><c:out value="${admPolicyListInfo.admPolicyMailUser}" /></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${admPolicyList.value}" /></td>
																	</c:otherwise>
																</c:choose>
																<%-- <c:if test="${admPolicyList.use_yn eq '2'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${admPolicyList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if> --%>
																<td><c:out value="${admPolicyList.note}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${admPolicyListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${admPolicyListInfo.count}" pg="${admPolicyListInfo.page}"
														groupSize="${admPolicyListInfo.listCount}" pagingSize="10"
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
			
			<!-- 수정 Modal -->
			<div class="modal fade" id="admPolicyModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.TX170} ${msgs.TX009}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX195}</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmPolicyKey" name="modalAdmPolicyKey" disabled="disabled"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX195} ${msgs.TX196}</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmPolicyKeyNote" name="modalAdmPolicyKeyNote" disabled="disabled"/>
			        	</li>
			        	<li id="modalValueLi">
			        		<span class="madalSub">* ${msgs.TX122}</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmPolicyValue" name="modalAdmPolicyValue" />
			        		<input type="hidden" class="hidden_pswd" />
			        		<input type="hidden" id="valueFilter" />
			        		<input type="hidden" id="RSAModulus" value="${RSAModulus}" />
							<input type="hidden" id="RSAExponent" value="${RSAExponent}" />
			        	</li>
			        	<li id="sqlDelDaysLi" style="display:none;">
			        		<span class="madalSub">* ${msgs.TX122}</span>
			        		<div style="margin-top: 8px;">
			        			<label class="radio-inline" style="margin-right: 20px;">
			        				<input type="radio" name="sqlDelDaysRadio" id="sqlDelDays7" value="7"> 1주일
			        			</label>
			        			<label class="radio-inline">
			        				<input type="radio" name="sqlDelDaysRadio" id="sqlDelDays30" value="30"> 한달
			        			</label>
			        		</div>
			        	</li>
			        	<!-- <li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalAdmPolicyUse" name="modalAdmPolicyUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li> -->
			        	<li>
			        		<span class="madalSub">${msgs.TX196}</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmPolicyNote" name="modalAdmPolicyNote" disabled/>
			        	</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} : <span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modalAdmPolicyPswdLen" name="modalAdmPolicyPswdLen" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="modalRegistBtn()">${msgs.TX009}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="admPolicyWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">${msgs.TX170} ${msgs.AL009}</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* ${msgs.DI046}</li>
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