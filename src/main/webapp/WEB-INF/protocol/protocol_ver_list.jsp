<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/protocol/protocol_ver.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="protocol"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper">
				<form id="protocolVerForm" commandName="protocolVerInfo" action="protocolVer" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${protocolVerListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 프로토콜 설정</span></a></li>
						    <li><a href="#"><span>/ 프로토콜 버전 관리</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">프로토콜 버전 관리</h3>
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
											    <th>프로토콜</th>
											    <td>
											    	<select id="selectL4Protocol" name="selectL4Protocol" class="form-control form-control11 l4Selectbox">
													  <option value="0">전체</option>
													  	<c:forEach var="l4Options" items="${protocolVerListInfo.l4ProtocolCodeList}" varStatus="l4Opt" >
													  		<option value="<c:out value="${l4Options.msg_code}" />" <c:if test="${l4Options.msg_code == protocolVerListInfo.selectL4Protocol}">selected</c:if>><c:out value="${l4Options.msg_code}" /></option>
									        			</c:forEach>
													</select>
												</td>
												<td>
													<select id="selectL7Protocol" name="selectL7Protocol" class="form-control form-control12 l7Selectbox">
													  <option value="0">전체</option>
													  <c:forEach var="l7Options" items="${protocolVerListInfo.l7ProtocolCodeList}" varStatus="l7Opt" >
													  		<option value="<c:out value="${l7Options.msg_code}" />" <c:if test="${l7Options.msg_code == protocolVerListInfo.selectL7Protocol}">selected</c:if>><c:out value="${l7Options.msg_code}" /></option>
									        			</c:forEach>
													</select>
										    	</td>
											    <th>사용여부</th>
											    <td>
													<select id="selectProtocolVerUse" name="selectProtocolVerUse" class="form-control">
													  <option value="0">전체</option>
													  <option value="2" <c:if test="${protocolVerListInfo.selectProtocolVerUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${protocolVerListInfo.selectProtocolVerUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td>
											</tr>
											
											<input type="hidden" id="selectProtocolVerValue" value="${protocolVerListInfo.protocol_version}" />
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="protocolRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="protocolModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="protocolDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${protocolVerListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${protocolVerListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${protocolVerListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${protocolVerListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${protocolVerListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${protocolVerListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="20%" />
													<col width="20%" />
													<col width="10%" />
													<col />
													<col width="10%" />
													<col width="10%" />
													<col />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="20%">프로토콜</th>
											            <th width="20%">프로토콜 버전</th>
											            <th width="10%">사용여부</th>
											            <th>비고</th>
											            <th width="10%">등록일시</th>
											            <th width="10%">수정일시</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${protocolVerListInfo.count eq 0 }">
														<tr>
															<td colspan="8" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((protocolVerListInfo.page - 1) * protocolVerListInfo.listCount)}"/>
														<c:forEach var="protocolVerList" items="${protocolVerListInfo.protocolVerList}" varStatus="protocol" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectProtocolVerIdx")'>	
																<td class="hiddenRadio"><input type=radio id="selectProtocolVerIdx" class="hiddenRadio" name="selectProtocolVerIdx" value="${protocolVerList.version_idx}"></td>
																<td><c:out value="${protocol.count}" /></td>
																<td><c:out value="${protocolVerList.protocol}" /></td>
																<td><c:out value="${protocolVerList.version}" /></td>
																<c:if test="${protocolVerList.use_yn eq '2'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${protocolVerList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${protocolVerList.note}" /></td>
																<td><c:out value="${protocolVerList.ins_date}" /></td>
																<td><c:out value="${protocolVerList.upd_date}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${protocolVerListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${protocolVerListInfo.count}" pg="${protocolVerListInfo.page}"
														groupSize="${protocolVerListInfo.listCount}" pagingSize="10"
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
			<div class="modal fade" id="protocolVerModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">프로토콜 버전 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 프로토콜</span>
							<select class="form-control modalInput modalInput11 l4Selectbox" id="modalL4Protocol" name="modalL4Protocol">
								<option value="">선택</option>
								<c:forEach var="l4Options" items="${protocolVerListInfo.l4ProtocolCodeList}" varStatus="l4Opt" >
							  		<option value="<c:out value="${l4Options.msg_code}" />"><c:out value="${l4Options.msg_code}" /></option>
			        			</c:forEach>
							</select>
							<select class="form-control modalInput modalInput2 l7Selectbox" id="modalL7Protocol" name="modalL7Protocol">
								<option value="">선택</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 프로토콜 버전</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalProtocolVer" name="modalProtocolVer" />
			        		<button type="button" class="btn modalChkBtn">중복확인</button>
			        		
			        		<p class="modalChkText modalProtocolChkText" style="display: none;"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalProtocolUse" name="modalProtocolUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">비고</span>
			        		<input class="form-control modalInput" type="text" id="modalProtocolNote" name="modalProtocolNote" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalProtocolVerIdx" name="modalProtocolVerIdx" />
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
			<div class="modal fade" id="protocolVerDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg">* 삭제한 프로토콜 버전(은/는) 복구하실 수 없습니다.</li>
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
			<div class="modal fade" id="protocolVerWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">프로토콜 버전을 선택하세요.</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* 프로토콜 버전 수정 시 프로토콜 버전이 선택되어야 합니다.</li>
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