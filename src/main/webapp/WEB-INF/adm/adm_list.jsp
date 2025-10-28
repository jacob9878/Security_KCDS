<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/adm/adm.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="adm"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<section class="content-wrapper">
				<div>
				<form id="admForm" commandName="admInfo" action="adm" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${admListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN002}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN010}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN010}</h3>
							<!-- <div class="excelDiv">
								<span id="admExportBtn" class="exportBtn" onclick="doExcel()"></span>
	                			<span id="admImportBtn" class="importBtn"></span>
							</div> -->
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>${msgs.TX001}</th>
											    <td><input class="form-control" type="text" id="selectAdmId" name="selectAdmId" value="${admListInfo.selectAdmId}"></td>
											    <th>${msgs.TX018}</th>
											    <td><input class="form-control" type="text" id="selectdmName" name="selectdmName" value="${admListInfo.selectdmName}"></td>
											    <th>${msgs.TX082}</th>
											    <td>
													<select id="selectAdmLevel" name="selectAdmLevel" class="form-control">
													  <option value="0">${msgs.TX036}</option>
													  <option value="1" <c:if test="${admListInfo.selectAdmLevel eq 1}">selected</c:if>>${msgs.TX231}</option>
													  <option value="2" <c:if test="${admListInfo.selectAdmLevel eq 2}">selected</c:if>>${msgs.TX232}</option>
													</select>
											    </td>
											    <th>${msgs.TX186}</th>
											    <td><input class="form-control" type="text" id="selectAdmDept" name="selectAdmDept" value="${admListInfo.selectAdmDept}"></td>
											    <%-- <th>등록일시</th>
											    <td><input class="form-control" type="text" id="reservation" name="selectAdmDate" value="${admListInfo.selectAdmDate}"></td> --%>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="admRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="admModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="admDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
			                            <span id="admPasswordInittBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX187}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${admListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${admListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${admListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${admListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${admListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${admListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>				 								
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="10%" />
													<col width="8%" />
													<col width="8%" />
													<col width="4%" />
													<col width="8%" />
													<col width="10%" />
													<col width="4%" />
													<col />
													<col width="6%" />
													<col width="10%" />
													<col width="10%" />
													<col width="10%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="10%">${msgs.TX001}</th>
											            <th width="8%">${msgs.TX018}</th>
											            <th width="8%">${msgs.TX188}</th>
											            <th width="4%">${msgs.TX082}</th>
											            <th width="8%">${msgs.TX186}</th>
											            <th width="10%">${msgs.TX132}</th>
											            <th width="4%">${msgs.TX098}</th>
											            <th>${msgs.TX175}</th>
											            <th width="6%">${msgs.TX189}</th>
											            <th width="10%">${msgs.TX190}</th>
											            <th width="10%">${msgs.TX020}</th>
											            <th width="10%">${msgs.TX021}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${admListInfo.count eq 0 }">
														<tr>
															<td colspan="13" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((admListInfo.page - 1) * admListInfo.listCount)}"/>
														<c:forEach var="admList" items="${admListInfo.admList}" varStatus="adm" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectAdmIdx')">	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectAdmIdx" value="${admList.idx}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${admList.id}" /></td>
																<td><c:out value="${admList.name}" /></td>
																<td><c:out value="${admList.hp}" /></td>
																<c:choose>
																	<c:when test="${admList.level eq '1'}">
																		<td>${msgs.TX231}</td>
																	</c:when>
																	<c:when test="${admList.level eq '2'}">
																		<td>${msgs.TX232}</td>
																	</c:when>
																	<c:when test="${admList.level eq '999'}">
																		<td>${msgs.TX191}</td>
																	</c:when>
																	<c:otherwise>
																		<c:out value="${admList.level}" />
																	</c:otherwise>
																</c:choose>
																<td><c:out value="${admList.dept}" /></td>
																<td><c:out value="${admList.mail}" /></td>
																<c:if test="${admList.use_yn eq '2'}">
																	<td>${msgs.TX100}</td>
																</c:if>
																<c:if test="${admList.use_yn eq '1'}">
																	<td>${msgs.TX099}</td>
																</c:if>
																<td><c:out value="${admList.ip}" /></td>
																<td><c:out value="${admList.fail_cnt}" /></td>
																<td><c:out value="${admList.lock_date}" /></td>
																<td><c:out value="${admList.ins_date}" /></td>
																<td><c:out value="${admList.upd_date}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${admListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${admListInfo.count}" pg="${admListInfo.page}"
														groupSize="${admListInfo.listCount}" pagingSize="10"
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
			</section>
			
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="admModal" role="dialog" data-keyboard="false" data-backdrop="static" aria-hidden="true">
			  <div class="modal-dialog modal-adm-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.MN021} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-adm-body">
			        <ul>
			        	<li>
			        		<span class="madalSub admSub">* ${msgs.TX001}</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalAdmId" name="modalAdmId" />
			        		<button type="button" class="btn modalChkBtn">${msgs.TX110}</button>
			        		
			        		<p class="modalChkText modalIdChkText" style="display: none;"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* ${msgs.TX002}</span>
			        		<input class="form-control modalInput" type="password" id="modalAdmPswd" name="modalAdmPswd" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* ${msgs.TX003}</span>
			        		<input class="form-control modalInput" type="password" id="modalAdmPswdChk" name="modalAdmPswdChk" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* ${msgs.TX018}</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmName" name="modalAdmName" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* ${msgs.TX082}</span>
			        		<select class="form-control modalInput" id="modalAdmLevel" name="modalAdmLevel">
								<option value="">${msgs.TX041}</option>
							  	<option value="1">${msgs.TX231}</option>
							  	<option value="2">${msgs.TX232}</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">${msgs.TX098}</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalAdmUse" name="modalAdmUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* ${msgs.TX175}</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalAdmIp" name="modalAdmIp" disabled="disabled"/>
			        		<button type="button" class="btn modalChkBtn2" id="modalIpSearchBtn">${msgs.TX031}</button>
			        		<p class="modalIpChkText" style="display: none;"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">${msgs.TX186}</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmDept" name="modalAdmDept" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">${msgs.TX188}</span>
			        		<input class="form-control modalInput modalInput4" type="tel" id="modalAdmHp01" name="modalAdmHp01" />
			        		<input class="form-control modalInput modalInput3" type="tel" id="modalAdmHp02" name="modalAdmHp02" />
			        		<input class="form-control modalInput modalInput3" type="tel" id="modalAdmHp03" name="modalAdmHp03" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">${msgs.TX192}</span>
			        		<input class="form-control modalInput modalInput4" type="tel" id="modalAdmTel01" name="modalAdmTel01" />
			        		<input class="form-control modalInput modalInput3" type="tel" id="modalAdmTel02" name="modalAdmTel02" />
			        		<input class="form-control modalInput modalInput3" type="tel" id="modalAdmTel03" name="modalAdmTel03" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">${msgs.TX132}</span>
			        		<input class="form-control modalInput modalInput6" type="text" id="modalAdmMail01" name="modalAdmMail01" />@
			        		<input class="form-control modalInput modalInput5" type="text" id="modalAdmMail02" name="modalAdmMail02" />
			        		<select class="form-control modalInput modalInput6" id="modalAdmMail03" name="modalAdmMail03">
								<option value="0">${msgs.TX193}</option>
							  	<option value="naver.com">naver.com</option>
							  	<option value="daum.com">daum.com</option>
							  	<option value="gmail.com">gmail.com</option>
							  	<option value="hanmail.net">hanmail.net</option>
							</select>
			        	</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modalAdmIdx" name="modalAdmIdx" />
			        	</li>
			        </ul>
			        
			        <ul class="modalAdmIpDiv" style="display: none;">
			        	<li>
			        		<input class="form-control modalInput modalInput8" type="text" id="modalSvrKeySearch" name="modalSvrKeySearch" onkeyup="enterKeyEvent('admIp')" />
			        	</li>
			        	
			        	<li class="modalKeyLiDiv">
			        		<div class="modalAdmIpTableSubDiv">
								<table class="modalAdmIpTable tableList" id="selectTable">
									<thead>
								    	<tr class="modalSubTitle modalAdmIpSubTitle">
								        	<th>&nbsp;</th>
								            <th>${msgs.TX175}</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn2" id="modalAdmIpSelectBtn" onclick="modalAdmIpSelectBtn()">${msgs.TX041}</button>
			        		<input class="form-control modalInput" type="hidden" id="modalAdmIpSelect" name="modalAdmIpSelect" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="modalRegistBtn()">${msgs.TX008}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="admDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			<div class="modal fade" id="admWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">${msgs.MN010}${msgs.DI019}</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* ${msgs.MN010} ${msgs.TX009} 시 ${msgs.TX009}${msgs.MN008}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 초기화 Modal -->
			<div class="modal fade" id="admInitModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalInitMsg">${msgs.TX189}${msgs.DI034}</p>
			      	<ul class="modalInitSubMsgDiv">
			      		<li class="modalDelSubMsg">${msgs.DI035}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalInitBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- Password 확인 Modal -->
			<div class="modal fade" id="admPswdChkModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="pswdModal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="admPswdMadal-title">${msgs.TX002} ${msgs.DI002}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<p class="admPswdChkModalText">* ${msgs.DI036}</p>
			        	</li>
			        	<li>
			        		<span class="admPswdMadalSub">* ${msgs.TX002}</span>
							<input class="form-control modalInput" type="password" id="admPswdChk" name="admPswdChk" onkeyup="enterKeyEvent('admPswd')" />
						</li>
			        	<li>
			        		<p class="admPswdChkModalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="admPswdChkModalBtn" onclick="admPswdChkModalBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>