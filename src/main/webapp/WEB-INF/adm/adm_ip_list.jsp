<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/adm/adm_ip.js"></script>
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
				<form id="admIpForm" commandName="admIpInfo" action="admIp" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${admIpListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN002}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN027}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN027}</h3>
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
											    <th>${msgs.TX175}</th>
												<td><input class="form-control" type="text" id="inputAdmIp" name="inputAdmIp" value="${admIpListInfo.inputAdmIp}"></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="admIpRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
	                            		<span id="admIpModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="admIpDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX036} <c:out value="${admIpListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${admIpListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${admIpListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${admIpListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${admIpListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${admIpListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="30%" />
													<col width="20%" />
													<col />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">${msgs.TX042}</th>
											            <th width="30%">${msgs.TX175}</th>
											            <th width="20%">${msgs.TX082}</th>
											            <th>${msgs.TX024}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${admIpListInfo.count eq 0 }">
														<tr>
															<td colspan="8" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((admIpListInfo.page - 1) * admIpListInfo.listCount)}"/>
														<c:forEach var="admIpList" items="${admIpListInfo.admIpList}" varStatus="admIp" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectAdmIpIdx")'>	
																<td class="hiddenRadio"><input type=radio id="selectAdmIpIdx" class="hiddenRadio" name="selectAdmIpIdx" value="${admIpList.idx}"></td>
																<td><c:out value="${admIp.count}" /></td>
																<td><c:out value="${admIpList.ip}" /></td>
																<c:choose>
																	<c:when test="${admIpList.level eq '1'}">
																		<td>${msgs.TX231}</td>
																	</c:when>
																	<c:when test="${admIpList.level eq '2'}">
																		<td>${msgs.TX232}</td>
																	</c:when>
																	<c:when test="${admIpList.level eq '999'}">
																		<td>${msgs.TX191}</td>
																	</c:when>
																	<c:otherwise>
																		<c:out value="${admIpList.level}" />
																	</c:otherwise>
																</c:choose>
																<td><c:out value="${admIpList.note}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${admIpListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${admIpListInfo.count}" pg="${admIpListInfo.page}"
														groupSize="${admIpListInfo.listCount}" pagingSize="10"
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
			<div class="modal fade" id="admIpModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.TX175} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX184} ${msgs.TX175}</span>
			        		<p class="modalChkText modalLocalIp">${admIpListInfo.localIp}</p>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX175}</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmIp" name="modalAdmIp" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX082}</span>
			        		<select class="form-control modalInput" id="modalAdmIpLevel" name="modalAdmIpLevel">
								<option value="">${msgs.TX041}</option>
							  	<option value="1">${msgs.TX231}</option>
							  	<option value="2">${msgs.TX232}</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX024}</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmIpNote" name="modalAdmIpNote" />
			        	</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modaladmIpId" name="modaladmIpId" />
				        	<input class="form-control modalInput" type="hidden" id="modaladmIpIdx" name="modaladmIpIdx" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="modalRegistBtn()">${msgs.TX008}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="admIpDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg">* ${msgs.DI006}<br/>* ${msgs.DI075}</li>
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
			<div class="modal fade" id="admIpWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">${msgs.TX175} ${msgs.DI019}</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* ${msgs.TX175} ${msgs.DI023}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/modal.jsp"%>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>