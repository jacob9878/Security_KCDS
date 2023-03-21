<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/policy/ipmac.js"></script>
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
				<form id="ipmacForm" commandName="ipmacInfo" action="ipmac" method="POST">	
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${ipmacListInfo.page}"/>
					<input type="hidden" id="errCode" name="errCode" value="${ipmacListInfo.errCode}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 정책 설정</span></a></li>
						    <li><a href="#"><span>/ IP·MAC 관리</span></a></li>
						</ol>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">IP·MAC 관리</h3>
							<div class="excelDiv">
								<span id="ipmacSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
								<!-- <span id="policyExportBtn" class="exportBtn" onclick="doExcel()"></span>
	                			<span id="policyImportBtn" class="importBtn"></span> -->
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>도메인</th>
											    <td>
													<select id="selectIpmacAllow" name="selectIpmacAllow" class="form-control">
														<option value="0">전체</option>
														<option value="1" <c:if test="${ipmacListInfo.selectIpmacAllow eq 1}">selected</c:if>>H</option>
														<option value="2" <c:if test="${ipmacListInfo.selectIpmacAllow eq 2}">selected</c:if>>N</option>
													</select>
											    </td>
											    <th>IP</th>
											    <td><input class="form-control" type="text" id="selectIpmacIp" name="selectIpmacIp" value="${ipmacListInfo.selectIpmacIp}"></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="ipmacRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="ipmacModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="ipmacDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${ipmacListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${ipmacListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${ipmacListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${ipmacListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${ipmacListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${ipmacListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>									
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
													<col />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="10%">도메인</th>
											            <th width="10%">사용여부</th>
											            <th width="20%">이름</th>
											            <th width="20%">IP</th>
											            <th>MAC</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${ipmacListInfo.count eq 0 }">
														<tr>
															<td colspan="6" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((ipmacListInfo.page - 1) * ipmacListInfo.listCount)}"/>
														<c:forEach var="ipmacList" items="${ipmacListInfo.ipmacList}" varStatus="policy" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectIpmacIdx')">	
																<td class="hiddenRadio"><input type=radio id="selectIpmacIdx" class="hiddenRadio" name="selectIpmacIdx" value="${ipmacList.idx}"></td>
																<td>${index}</td>
																<c:if test="${ipmacList.location eq '1'}">
																	<td class="colorTd">H</td>
																</c:if>
																<c:if test="${ipmacList.location eq '2'}">
																	<td>N</td>
																</c:if>
																<c:if test="${ipmacList.enabled eq '0'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${ipmacList.enabled eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${ipmacList.label}" /></td>
																<td><c:out value="${ipmacList.ip}" /></td>
																<td><c:out value="${ipmacList.mac}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${ipmacListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${ipmacListInfo.count}" pg="${ipmacListInfo.page}"
														groupSize="${ipmacListInfo.listCount}" pagingSize="10"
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
			
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="ipmacModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">IP·MAC 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 도메인</span>
			        		<select class="form-control modalInput" id="modalIpmacLocation" name="modalIpmacLocation">
								<option value="">선택</option>
							  	<option value="1">H</option>
							  	<option value="2">N</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalIpmacUse" name="modalIpmacUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">이름</span>
			        		<input class="form-control modalInput" type="text" id="modalIpmacLabel" name="modalIpmacLabel" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* IP</span>
			        		<input class="form-control modalInput" type="text" id="modalIpmacIp" name="modalIpmacIp" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* MAC</span>
			        		<input class="form-control modalInput" type="text" id="modalIpmacMac" name="modalIpmacMac" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalIpmacIdx" name="modalIpmacIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="modalRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="ipmacDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalDelMsg">삭제하시겠습니까?</p>
			      	<ul class="modalDelSubMsgDiv">
			      		<li class="modalDelSubMsg">* 삭제한 IP·MAC(은/는) 복구하실 수 없습니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalDeleteBtn()">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="ipmacWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">IP·MAC을 선택하세요.</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* IP·MAC 수정 시 IP·MAC이 선택되어야 합니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 동기화 Modal -->
			<div class="modal fade" id="ipmacSyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_help.png" />
			      	<p class="modalSyncMsg">동기화하시겠습니까?</p>
			      	<ul class="modalSyncSubMsgDiv">
			      		<li class="modalSyncSubMsg">* 동기화 전에는 IP·MAC이 반영 되지 않습니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalSyncBtn()">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>