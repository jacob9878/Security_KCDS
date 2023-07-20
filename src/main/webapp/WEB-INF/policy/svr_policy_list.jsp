<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/policy/svr_policy.js"></script>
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
				<form id="svrPolicyForm" commandName="svrPolicyListInfo" action="svrPolicy" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${svrPolicyListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 정책 설정</span></a></li>
						    <li><a href="#"><span>/ 상세 정책 관리</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">상세 정책 관리</h3>
							<div class="excelDiv">
								<span id="svrPolicySynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
	                			<!-- <span id="svrPolicyImportBtn" class="importBtn"></span> -->
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>정책 번호</th>
											    <td><input class="form-control" type="text" id="selectSvrPolicyNo" name="selectSvrPolicyNo" value="${svrPolicyListInfo.selectSvrPolicyNo}"></td>
											    <th>Key</th>
											    <td><input class="form-control" type="text" id="selectSvrPolicyKey" name="selectSvrPolicyKey" value="${svrPolicyListInfo.selectSvrPolicyKey}"></td>
											    <th>사용여부</th>
											    <td>
													<select id="selectSvrPolicyUse" name="selectSvrPolicyUse" class="form-control">
													  <option value="0">전체</option>
													  <option value="2" <c:if test="${svrPolicyListInfo.selectSvrPolicyUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${svrPolicyListInfo.selectSvrPolicyUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="svrPolicyRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="svrPolicyModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="svrPolicyDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${svrPolicyListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${svrPolicyListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${svrPolicyListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${svrPolicyListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${svrPolicyListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${svrPolicyListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="4%" />
													<col width="8%" />
													<col width="15%" />
													<col width="10%" />
													<col width="20%"/>
													<col width="4%" />
													<col width="15%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="4%">서비스 번호</th>
											            <th width="8%">정책명</th>
											            <th width="15%">Key</th>
											            <th width="10%">Value</th>
											            <th width="20%">Name</th>
											            <th width="4%">사용여부</th>
											            <th width="15%">비고</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${svrPolicyListInfo.count eq 0 }">
														<tr>
															<td colspan="9" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((svrPolicyListInfo.page - 1) * svrPolicyListInfo.listCount)}"/>
														<c:forEach var="svrPolicyList" items="${svrPolicyListInfo.svrPolicyList}" varStatus="system" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectSvrPolicyIdx')">	
																<td class="hiddenRadio"><input type=radio id="selectSvrPolicyIdx" class="hiddenRadio" name="selectSvrPolicyIdx" value="${svrPolicyList.idx}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${svrPolicyList.policy_no}" /></td>
																<td><c:out value="${svrPolicyList.policy_name}" /></td>
																<td><c:out value="${svrPolicyList.conf_key}" /></td>
																<td><c:out value="${svrPolicyList.conf_value}" /></td>
																<td><c:out value="${svrPolicyList.conf_name}" /></td>
																<c:if test="${svrPolicyList.use_yn eq '2'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${svrPolicyList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${svrPolicyList.note}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${svrPolicyListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${svrPolicyListInfo.count}" pg="${svrPolicyListInfo.page}"
														groupSize="${svrPolicyListInfo.listCount}" pagingSize="10"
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
			<div class="modal fade" id="svrPolicyModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-svrPolicy-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">상세 정책 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-svrPolicy-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 서비스 번호</span>
			        		<input class="form-control modalInput" type="text" id="modalSvrPolicyNo" name="modalSvrPolicyNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Key</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalSvrPolicyKey" name="modalSvrPolicyKey" disabled="disabled"/>
			        		<button type="button" class="btn modalChkBtn" id="modalMenuSearchBtn">검색</button>
			        	</li>
			        	<li>
			        		<span class="madalSub">* Value</span>
			        		<input class="form-control modalInput" type="text" id="modalSvrPolicyValue" name="modalSvrPolicyValue" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Name</span>
			        		<input class="form-control modalInput" type="text" id="modalSvrPolicyName" name="modalSvrPolicyName" />
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalSvrPolicyUse" name="modalSvrPolicyUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">비고</span>
			        		<input class="form-control modalInput" type="text" id="modalSvrPolicyNote" name="modalSvrPolicyNote" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalSvrPolicyIdx" name="modalSvrPolicyIdx" />
			        </ul>
			        
			        <ul class="modalSvrKeyDiv" style="display: none;">
			        	<!-- <li>
			        		<input class="form-control modalInput modalInput8" type="text" id="modalSvrKeySearch" name="modalSvrKeySearch" />
			        	</li> -->
			        	
			        	<li class="modalKeyLiDiv">
			        		<div class="modalSvrKeyTableSubDiv">
								<table class="modalSvrKeyTable tableList" id="selectTable">
									<thead>
								    	<tr class="modalSubTitle modalSvrKeySubTitle">
								        	<th>&nbsp;</th>
								            <th>Key</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn" id="modalSvrKeySelectBtn" onclick="modalSvrKeySelectBtn()">선택</button>
			        		<input class="form-control modalInput" type="hidden" id="modalSvrKeySelectCode" name="modalSvrKeySelectCode" />
			        	</li>
			        	
			        	<p class="modalSourceIpWarnText" style="display: none;">* 오류메세지 : <span></span></p>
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
			<div class="modal fade" id="svrPolicyDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">xl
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
			      		<li class="modalDelSubMsg">* 삭제한 상세 정책(은/는) 복구하실 수 없습니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalSvrDeleteBtn()">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="svrPolicyWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">상세 정책을 선택하세요.</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* 상세 정책 수정 시 정책이 선택되어야 합니다.</li>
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
			<div class="modal fade" id="svrPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalSyncSubMsg">* 동기화 전에는 상세 정책이 반영되지 않습니다.</li>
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