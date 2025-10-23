<%@page import="com.secrab.na.vo.AdmKeyListVO"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/adm/adm_key.js"></script>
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
				<form id="admKeyForm" commandName="admKeyInfo" action="admKey" method="POST">	
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${admKeyListInfo.page}"/>
					<input type="hidden" id="pairUseYn" value="${use_yn}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN002}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN029}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN029}</h3>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX197}</th>
											    <td>
													<select id="selectAdmKeyMsg" name="selectAdmKeyMsg" class="form-control">
														<option value="0">${msgs.TX033}</option>
														<option value="1" <c:if test="${admKeyListInfo.selectAdmKeyMsg eq 1}">selected</c:if>>${msgs.TX195} ${msgs.TX152}</option>
														<option value="2" <c:if test="${admKeyListInfo.selectAdmKeyMsg eq 2}">selected</c:if>>${msgs.TX033} ${msgs.TX198}</option>
														<option value="3" <c:if test="${admKeyListInfo.selectAdmKeyMsg eq 3}">selected</c:if>>${msgs.TX033} ${msgs.TX199}</option>
														<option value="4" <c:if test="${admKeyListInfo.selectAdmKeyMsg eq 4}">selected</c:if>>${msgs.TX200}</option>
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
	                            		
	                            		<c:if test="${userlevel eq 999}"><span id="admKeyGenerateBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX201}"></span></c:if>
	                            		<span id="admKeyImportBtn" class="iconBtn allImportBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX033} ${msgs.TX198}"></span>
	                            		<span id="admKeyExportBtn" class="iconBtn allExportBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX033} ${msgs.TX199}"></span>
	                            		<span id="admKeyIssueBtn" class="iconBtn issueImportBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX200}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${admKeyListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${admKeyListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${admKeyListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${admKeyListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${admKeyListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${admKeyListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="4%" />
													<col width="10%" />
													<col width="10%" />
													<col width="20%" />
													<col width="10%" />
													<col />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="4%">No</th>
											            <th width="10%">${msgs.TX001}</th>
											            <th width="10%">${msgs.TX097}</th>
											            <th width="20%">${msgs.TX197}</th>
											            <th width="10%">${msgs.TX020}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${admKeyListInfo.count eq 0 }">
														<tr>
															<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((admKeyListInfo.page - 1) * admKeyListInfo.listCount)}"/>
														<c:forEach var="admKeyList" items="${admKeyListInfo.admKeyList}" varStatus="admKey" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<td><c:out value="${admKeyList.adm_id}" /></td>
																<td><c:out value="${admKeyList.adm_ip}" /></td>
																<td><c:out value="${admKeyList.msg}" /></td>
																<td><c:out value="${admKeyList.ins_date}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${admKeyListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${admKeyListInfo.count}" pg="${admKeyListInfo.page}"
														groupSize="${admKeyListInfo.listCount}" pagingSize="10"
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
			
			<!-- Password 입력 모달 -->
			<div class="modal fade" id="admKeyPswdModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="pswdModal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="admPswdMadal-title">${msgs.TX002} ${msgs.TX202}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<p class="admPswdChkModalText">${msgs.DI051}</p>
			        	</li>
			        	<li>
			        		<span class="admPswdMadalSub">* ${msgs.TX002}</span>
							<input class="form-control modalInput" type="password" id="admPswdChk" name="admPswdChk" />
						</li>
						<li>
			        		<span class="madalSub">* ${msgs.TX203}</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmKeyIndex" name="modalAdmKeyIndex" />
			        	</li>
			        	<li>
			        	<div class="keyProgressDiv">
							<div class="loadingDiv"><img src="/img/loading.gif"/></div>
							<p>${msgs.DI052}</p>
						</div>
			        	
			        	<div class="selectRestoreDiv" style="top: auto;left: 10px;">
			        		<span class="admPswdMadalSub" style="margin-right: 10px;">* ${msgs.TX204}</span>
			      			<input type="checkbox" id="selectCheckCdsH" name="selectCds" value="1"><label for="selectCheckCdsH">CDS H</label>
     						<input type="checkbox" id="selectCheckCdsN" name="selectCds" value="2"><label for="selectCheckCdsN">CDS N</label>
			      		</div>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalAdmKeyCommand" name="modalAdmKeyCommand" />
			        	<input class="form-control modalInput" type="hidden" id="modalAdmKeyMsg" name="modalAdmKeyMsg" />
			        	<input type="hidden" id="RSAModulus" value="${RSAModulus}" />
						<input type="hidden" id="RSAExponent" value="${RSAExponent}" />
			        	<p class="admPswdChkModalWarnText" style="display: none;">* ${msgs.TX030} : <span></span></p>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="admKeyPswdModalBtn">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="admKeyWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalDelMsg">${msgs.DI053}</p>
			      	<ul class="modalDelSubMsgDiv">
			      		<li class="modalDelSubMsg">* ${msgs.DI054}</li>
			      	</ul>
			      	<div class="selectRestoreDiv">
			      		<input type="checkbox" id="selectCheckCreateCdsH" name="selectCds" value="1"><label for="selectCheckCreateCdsH">CDS H</label>
     					<input type="checkbox" id="selectCheckCreateCdsN" name="selectCds" value="2"><label for="selectCheckCreateCdsN">CDS N</label>
			      	</div>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" id="admKeyWanOk">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>