<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/system/data_mgmt.js"></script>
		<script src="/js/include/crypto/jsbn.js"></script>
		<script src="/js/include/crypto/rsa.js"></script>
		<script src="/js/include/crypto/prng4.js"></script>
		<script src="/js/include/crypto/rng.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="system"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper">
				<form id="dataMgmtForm" action="dataMgmt" method="POST">	
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${dataMgmtListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN001}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN031}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN031}</h3>
							<!-- <div class="excelDiv">
								<span id="admKeySynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
								<span id="admKeyExportBtn" class="exportBtn" onclick="doExcel()"></span>
	                			<span id="admKeyImportBtn" class="importBtn"></span>
							</div> -->
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX197}</th>
											    <td>
													<select id="selectDataMgmtMsg" name="selectDataMgmtMsg" class="form-control">
														<option value="0">${msgs.TX036}</option>
														<option value="1" <c:if test="${dataMgmtListInfo.selectDataMgmtMsg eq 1}">selected</c:if>>${msgs.TX247}</option>
														<option value="2" <c:if test="${dataMgmtListInfo.selectDataMgmtMsg eq 2}">selected</c:if>>${msgs.TX248}</option>
														<option value="3" <c:if test="${dataMgmtListInfo.selectDataMgmtMsg eq 3}">selected</c:if>>${msgs.TX249}</option>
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
	                            		<span id="dataMgmtDBPswdBtn" class="iconBtn dbPswdChangebtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX247}"></span>
	                            		<span id="dataMgmtESPswdBtn" class="iconBtn esPswdChangebtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX248}"></span>
	                            		<span id="dataMgmtRestoreBtn" class="iconBtn esRestoreBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX249}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${dataMgmtListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${dataMgmtListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${dataMgmtListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${dataMgmtListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${dataMgmtListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${dataMgmtListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>									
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
											          	<th width="4%">${msgs.TX042}</th>
											            <th width="10%">${msgs.TX001}</th>
											            <th width="10%">${msgs.TX097}</th>
											            <th width="20%">${msgs.TX297}</th>
											            <th width="10%">${msgs.TX020}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${dataMgmtListInfo.count eq 0 }">
														<tr>
															<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((dataMgmtListInfo.page - 1) * dataMgmtListInfo.listCount)}"/>
														<c:forEach var="dataMgmtList" items="${dataMgmtListInfo.dataMgmtList}" varStatus="dataMgmt" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<td><c:out value="${dataMgmtList.adm_id}" /></td>
																<td><c:out value="${dataMgmtList.adm_ip}" /></td>
																<td><c:out value="${dataMgmtList.msg}" /></td>
																<td><c:out value="${dataMgmtList.ins_date}" /></td>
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
													<navi:pager totalCnt="${dataMgmtListInfo.count}" pg="${dataMgmtListInfo.page}"
														groupSize="${dataMgmtListInfo.listCount}" pagingSize="10"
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
			<div class="modal fade" id="dataMgmtPswdModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="pswdModal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="admPswdMadal-title">${msgs.TX250}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
		        	        <ul class="modalDataMgmtMsgDiv">
	                        	<li class="dataMgmtPswdChkModalText">${msgs.DI098}</li>
	                        </ul>
                        </li>
                        <li id="userLi">
			        		<span class="dataMgmtPswdMadalSub">* ${msgs.TX210}</span>
							<select id="dataMngtModalSelect" class="form-control modalInput">
								<option value="secrab" selected="selected">${msgs.TX251}</option>
								<option value="root">${msgs.TX252}</option>
							</select>
						</li>
			        	<li>
			        		<span class="dataMgmtPswdMadalSub">* ${msgs.TX002}</span>
							<input class="form-control modalInput" type="password" id="modalDataMgmtPswd" name="modalDataMgmtPswd" onkeyup="enterKeyEvent('pswd')" />
						</li>
						<li>
			        		<span class="pswdMadalSub">* ${msgs.TX003}</span>
							<input class="form-control modalInput" type="password" id="modalDataMgmtPswdChk" name="modalDataMgmtPswdChk" onkeyup="enterKeyEvent('pswd')" />
						</li>
			        	<li>
				        	<input class="form-control modalInput" type="hidden" id="modalDataMgmtCommand" name="modalDataMgmtCommand" />
				        	<input class="form-control modalInput" type="hidden" id="modalDataMgmtMsg" name="modalDataMgmtMsg" />
				        	<input type="hidden" id="RSAModulus" value="${RSAModulus}" />
							<input type="hidden" id="RSAExponent" value="${RSAExponent}" />
				        	<p class="dataMgmtPswdChkModalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="dataMgmtChkModalBtn" onclick="dataMgmtPswdChkModalBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 복구 Modal -->
			<div class="modal fade" id="dataMgmtRestoreModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalInitMsg">${msgs.DI099}</p>
			      	<ul class="modalInitSubMsgDiv">
		 		    	<li class="modalDelSubMsg">* ${msgs.DI100}</li>
		 		    	<li class="modalDelSubMsg">* ${msgs.DI101}</li>
			      	</ul>
			      	<div class="selectRestoreDiv">
			      		<input type="checkbox" id="selectRestoreCds" name="selectDataMgmtRestore" value="1"><label for="selectRestoreCds">${msgs.MN034}</label>
     					<input type="checkbox" id="selectRestoreNa" name="selectDataMgmtRestore" value="2"><label for="selectRestoreNa">${msgs.MN035}</label>
			      	</div>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalRestoreBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>