<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/system/dbbackup.js"></script>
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
				<form id="dbBackupForm" action="dbbackup" method="POST">	
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${dbBackupManagementListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN001}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN052}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN052}</h3>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX197}</th>
											    <td>
													<select id="selectServer" name="selectServer" class="form-control">
														<option value="0">${msgs.TX036}</option>
														<option value="2" <c:if test="${dbBackupManagementListInfo.selectServer eq 2}">selected</c:if>>${msgs.MN035}</option>
														<option value="1" <c:if test="${dbBackupManagementListInfo.selectServer eq 1}">selected</c:if>>${msgs.MN034}</option>
													</select>
											    </td>
											    <th></th>
											    <th>${msgs.TX020}</th>
                                     <td><input class="form-control form-control3" type="text" id="reservation" name="selectBackupDate" value="${systemLogListInfo.selectSystemLogDate}"></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">            
	                            		<span id="DbBackupBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX271}"></span>
	                            		<span id="DbRestoreBtn" class="iconBtn esRestoreBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX274}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${dbBackupManagementListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${dbBackupManagementListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${dbBackupManagementListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${dbBackupManagementListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${dbBackupManagementListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${dbBackupManagementListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>									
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
													<col width="10%" />
													<col />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%"></th>
											          	<th width="4%">No</th>
											            <th width="10%">${msgs.TX267}</th>
											            <th width="10%">${msgs.TX101}</th>
											            <th width="20%">${msgs.TX268}</th>
											            <th width="10%">${msgs.TX270}</th>
											          </tr>
											      </thead>
											      <tbody>
													<c:choose>
														<c:when test="${dbBackupManagementListInfo.count eq 0 }">
															<tr>
																<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:set var="index" value="${1 + ((dbBackupManagementListInfo.page - 1) * dbBackupManagementListInfo.listCount)}"/>
															<c:forEach var="DbBackupList" items="${dbBackupManagementListInfo.dbBackupManagementList}" varStatus="DbBackup" >
																<tr onMouseOver="mouseOverListRowThreeColor(this);" onMouseOut="mouseOutListRowThreeColor(this);" onclick='clickListEventThreeColor(this, "selectDbBackupNo")'>	
																	<td class="hiddenRadio">
																		 <c:if test="${DbBackupList.delete_yn ne '1'}">
																	        <input type="radio"
																	               class="hiddenRadio"
																	               name="selectDbBackupNo"
																	               value="${DbBackupList.idx}">
   																	 	 </c:if>
																	</td>
																	<td><c:out value="${index}" /></td>
																	<c:if test="${DbBackupList.server_type eq '0'}">
																			<td class="colorTdALL">${msgs.TX036}</td>
																		</c:if>
																		<c:if test="${DbBackupList.server_type eq '1'}">
																			<td class="colorTdN">${msgs.MN034}</td>
																		</c:if>
																		<c:if test="${DbBackupList.server_type eq '2'}">
																			<td class="colorTdH">${msgs.MN035}</td>
																	</c:if>
																	<td><c:out value="${DbBackupList.backup_key}" /></td>
																	<td><c:out value="${DbBackupList.bak_date}" /></td>
																	<td><c:out value="${DbBackupList.end_date}" /></td>
																</tr>
																<c:set var="index" value="${index+1}"/>
															</c:forEach>
														</c:otherwise>
													</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${dbBackupManagementListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${dbBackupManagementListInfo.count}" pg="${dbBackupManagementListInfo.page}"
														groupSize="${dbBackupManagementListInfo.listCount}" pagingSize="10"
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
			
			<!-- 백업 Password 입력 모달 -->
			<div class="modal fade" id="dbBackupPswdModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="pswdModal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="admPswdMadal-title">${msgs.TX271}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul class="modalNoPadding" id="dataInput">
			        	<li class="modalDelSubMsg">
			        		<p class="dbBackupPswdChkModalText">${msgs.DI112}</p>
			        	</li>
			        	<li>
			        		<span class="dataMgmtPswdMadalSub">* ${msgs.TX002}</span>
							<input class="form-control modalInput" type="password" id="dbBackupPswdChk" name="dbBackupPswdChk" />
						</li>
			        	<li class="selectLiChkBtn">
			        		<span class="dataMgmtPswdMadalSub">* ${msgs.TX204}</span>
				        	<div class="selectChkBtn">
				      			<input type="checkbox" name="selectServerType" id="selectCheckNa" value="2"><label for="selectCheckNa">${msgs.MN035}</label>
	     						<input type="checkbox" name="selectServerType" id="selectCheckCds" value="1"><label for="selectCheckCds">${msgs.MN034}</label>
				      		</div>
			        	</li>
			        	<li>
							<input class="form-control modalInput" type="hidden" id="modalDbBackupMsg" name="modalDbBackupMsg" />
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	</li>
			        	<li>
							<div class="keyProgressDiv">
								<div class="loadingDiv"><img src="/img/loading.gif"/></div>
								<p>${msgs.DI113}</p>
							</div>
			        	</li>
			        </ul>
			        <ul class="modalNoPadding" id="tableLists">
			        	<li class="modalDelSubMsg">
			        		<p class="dbBackupPswdChkModalText">* 백업할 테이블을 선택 해주세요.</p>
			        	</li>
			        	<li class="liTableLists">
			        		<ul id="naTableListUl">
			        			<li>
					        		<input class="form-control modalInput modalInput99" type="text" id="modalNaSearch"/>
					        	</li>
					        	<li class="modalKeyLiDiv">
					        		<div class="modalTableList">
										<table class="table-bordered tableList" id="naTableList">
											<thead>
										    	<tr class="modalSubTitle modalListSubTitle">
										        	<th>&nbsp;</th>
										            <th>${msgs.MN035}</th>
										        </tr>
										     </thead>
										     <tbody></tbody>
										</table>
					        		</div>
					        	</li>
			        		</ul>
			        		<ul id="cdsTableListUl">
			        			<li>
					        		<input class="form-control modalInput modalInput99" type="text" id="modalCdsSearch" />
					        	</li>
					        	<li class="modalKeyLiDiv">
					        		<div class="modalTableList">
										<table class="table-bordered tableList" id="cdsTableList">
											<thead>
										    	<tr class="modalSubTitle modalListSubTitle">
										        	<th>&nbsp;</th>
										            <th>${msgs.MN034}</th>
										        </tr>
										     </thead>
										     <tbody></tbody>
										</table>
					        		</div>
					        	</li>
			        		</ul>
			        	</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer3">
			        <button type="button" class="btn btn-cancle" id="dbBackupBackBtn">이전</button>
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="dbBackupNextBtn">다음</button>
			        <button type="button" class="btn btn-default" id="dbBackupBtn">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 복구 Modal -->
			<div class="modal fade" id="DbBackupRestoreModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalInitMsg">${msgs.DI114}</p>
			      	<ul class="modalInitSubMsgDiv">
			      		<li class="modalDelSubMsg">* 주의 : DB 복구 진행됩니다</li>
			      	</ul> 
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalRestorePswdBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 복구 Password 입력 모달 -->
			<div class="modal fade" id="dbRestorePswdModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="pswdModal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="dbBackupPswdModal-title">${msgs.TX002} ${msgs.TX202}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<p class="dbBackupPswdChkModalText">${msgs.DI118}</p>
			        	</li>
			        	<li>
			        		<span class="dbBackupPswdMadalSub">* ${msgs.TX002}</span>
							<input class="form-control modalInput" type="password" id="dbRestorePswdChk" name="dbRestorePswdChk" />
						</li>
			        	<li>
							<div class="keyProgressDiv">
								<div class="loadingDiv"><img src="/img/loading.gif"/></div>
								<p>${msgs.DI119}</p>
							</div>
			        	
				        	<input class="form-control modalInput" type="hidden" id="modalDbBackupMsg" name="modalDbBackupMsg" />
				        	<p class="dbBackupChkModalWarnText" style="display: none;">* ${msgs.TX030} : <span></span></p>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="dbRestorePswdModalBtn">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/modal.jsp"%>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>