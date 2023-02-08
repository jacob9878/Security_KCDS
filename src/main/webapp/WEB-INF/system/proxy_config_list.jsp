<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/system/proxy_config.js"></script>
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
				<form id="proxyConfigForm" commandName="proxyConfigInfo" action="proxyConfig" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${proxyConfigListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 시스템 설정</span></a></li>
						    <li><a href="#"><span>/ 정책 설정</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">정책 관리</h3>
							<!-- <div class="excelDiv">
	                			<span id="proxyConfigImportBtn" class="importBtn"></span>
							</div> -->
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>Key</th>
											    <td><input class="form-control" type="text" id="inputProxyConfigKey" name="inputProxyConfigKey" value="${proxyConfigListInfo.inputProxyConfigKey}"></td>
											    <%-- <th>사용여부</th>
											    <td>
													<select id="selectProxyConfigUse" name="selectProxyConfigUse" class="form-control">
													  <option value="0">선택</option>
													  <option value="2" <c:if test="${proxyConfigListInfo.selectProxyConfigUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${proxyConfigListInfo.selectProxyConfigUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td> --%>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
			                            <span id="proxyConfigModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${proxyConfigListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${proxyConfigListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${proxyConfigListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${proxyConfigListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${proxyConfigListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${proxyConfigListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>												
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
											            <th width="10%">Key</th>
											            <th width="10%">Key 설명</th>
											            <th width="20%">Value</th>
											            <th width="20%">설명</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${proxyConfigListInfo.count eq 0 }">
														<tr>
															<td colspan="7" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((proxyConfigListInfo.page - 1) * proxyConfigListInfo.listCount)}"/>
														<c:forEach var="proxyConfigList" items="${proxyConfigListInfo.proxyConfigList}" varStatus="adm" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectProxyConfigKey')">	
																<td class="hiddenRadio"><input type=radio id="selectProxyConfigKey" class="hiddenRadio" name="selectProxyConfigKey" value="${proxyConfigList.pkey}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${proxyConfigList.pkey}" /></td>
																<td><c:out value="${proxyConfigList.pkey_note}" /></td>
																<td><c:out value="${proxyConfigList.value}" /></td>
																<%-- <c:if test="${proxyConfigList.use_yn eq '2'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${proxyConfigList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if> --%>
																<td><c:out value="${proxyConfigList.note}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${proxyConfigListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${proxyConfigListInfo.count}" pg="${proxyConfigListInfo.page}"
														groupSize="${proxyConfigListInfo.listCount}" pagingSize="10"
														jsFuncNm="goPage"
														prevImg="img src='/img/icon_arrow_before_on.png' title='이전목록' alt='이전목록'"
														nextImg="img src='/img/icon_arrow_back_on.png' title='다음목록' alt='다음목록'"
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
			<div class="modal fade" id="proxyConfigModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">정책 수정</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* Key</span>
			        		<input class="form-control modalInput" type="text" id="modalProxyConfigKey" name="modalProxyConfigKey" disabled="disabled"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* Key 설명</span>
			        		<input class="form-control modalInput" type="text" id="modalProxyConfigKeyNote" name="modalProxyConfigKeyNote" disabled="disabled"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* Value</span>
			        		<input class="form-control modalInput" type="text" id="modalProxyConfigValue" name="modalProxyConfigValue" />
			        		<input type="hidden" id="valueFilter" />
			        	</li>
			        	<!-- <li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalProxyConfigUse" name="modalProxyConfigUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li> -->
			        	<li>
			        		<span class="madalSub">비고</span>
			        		<input class="form-control modalInput" type="text" id="modalProxyConfigNote" name="modalProxyConfigNote" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalProxyConfigPswdLen" name="modalProxyConfigPswdLen" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="modalRegistBtn()">수정</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="proxyConfigWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">정책을 선택하세요.</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* 정책 수정 시 정책이 선택되어야 합니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>