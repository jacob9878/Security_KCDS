<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/system/code.js"></script>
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
				<form id="codeForm" commandName="codeInfo" action="code" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${codeListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 시스템 설정</span></a></li>
						    <li><a href="#"><span>/ 코드 관리</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">코드 관리</h3>
							<div class="excelDiv">
	                			<span id="codeImportBtn" class="importBtn"></span>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>그룹 코드</th>
											    <td><input class="form-control" type="text" id="selectCodeGrp" name="selectCodeGrp" value="${codeListInfo.selectCodeGrp}"></td>
											    <th>그룹 코드 명</th>
											    <td><input class="form-control" type="text" id="selectCodeGrpName" name="selectCodeGrpName" value="${codeListInfo.selectCodeGrpName}"></td>
											    <th>코드 명</th>
											    <td><input class="form-control" type="text" id="selectCodeKey" name="selectCodeKey" value="${codeListInfo.selectCodeKey}"></td>
											    <th>사용여부</th>
											    <td>
													<select id="selectCodeUse" name="selectCodeUse" class="form-control">
													  <option value="0">전체</option>
													  <option value="2" <c:if test="${codeListInfo.selectCodeUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${codeListInfo.selectCodeUse eq 1}">selected</c:if>>사용</option>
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
	                            		<span id="codeRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="codeModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="codeDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${codeListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${codeListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${codeListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${codeListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${codeListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${codeListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="15%" />
													<col width="15%" />
													<col width="4%" />
													<col width="15%" />
													<col />
													<col width="4%" />
													<col width="15%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="15%">그룹 코드</th>
											            <th width="15%">그룹 코드 명</th>
											            <th width="4%">사용여부</th>
											            <th width="15%">코드 키</th>
											            <th >메시지 코드</th>
											            <th width="4%">정렬</th>
											            <th width="15%">비고</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${codeListInfo.count eq 0 }">
														<tr>
															<td colspan="9" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((codeListInfo.page - 1) * codeListInfo.listCount)}"/>
														<c:forEach var="codeList" items="${codeListInfo.codeList}" varStatus="system" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectCodeKey')">	
																<td class="hiddenRadio"><input type=radio id="selectCodeKey" class="hiddenRadio" name="selectCodeKey" value="${codeList.key_code}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${codeList.grp}" /></td>
																<td><c:out value="${codeList.grp_name}" /></td>
																<c:if test="${codeList.use_yn eq '2'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${codeList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${codeList.key_code}" /></td>
																<td><c:out value="${codeList.msg_code}" /></td>
																<td><c:out value="${codeList.sort}" /></td>
																<td><c:out value="${codeList.note}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${codeListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${codeListInfo.count}" pg="${codeListInfo.page}"
														groupSize="${codeListInfo.listCount}" pagingSize="10"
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
			<div class="modal fade" id="codeModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">코드 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 그룹 코드</span>
			        		<input class="form-control modalInput" type="text" id="modalCodeGrp" name="modalCodeGrp" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* 그룹 코드 명</span>
			        		<input class="form-control modalInput" type="text" id="modalCodeGrpName" name="modalCodeGrpName" />
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalCodeUse" name="modalCodeUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
						<li>
			        		<span class="madalSub">* 코드</span>
			        		<input class="form-control modalInput" type="text" id="modalCodeKey" name="modalCodeKey" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* 메시지 코드</span>
			        		<input class="form-control modalInput" type="text" id="modalCodeValue" name="modalCodeValue" />
			        	</li>
			        	<li>
			        		<span class="madalSub">정렬</span>
			        		<input class="form-control modalInput" type="text" id="modalCodeSort" name="modalCodeSort" />
			        	</li>
			        	<li>
			        		<span class="madalSub">비고</span>
			        		<input class="form-control modalInput" type="text" id="modalCodeNote" name="modalCodeNote" />
			        	</li>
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
			<div class="modal fade" id="codeDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg">* 삭제한 코드(은/는) 복구하실 수 없습니다.</li>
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
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>