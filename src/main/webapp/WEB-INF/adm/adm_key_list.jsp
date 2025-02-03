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
						    <li><a href="#"><span>/ 관리자 설정</span></a></li>
						    <li><a href="#"><span>/ 보안저장매체 관리</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">보안저장매체 관리</h3>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>작업내용</th>
											    <td>
													<select id="selectAdmKeyMsg" name="selectAdmKeyMsg" class="form-control">
														<option value="0">전체</option>
														<option value="1" <c:if test="${admKeyListInfo.selectAdmKeyMsg eq 1}">selected</c:if>>키 생성</option>
														<option value="2" <c:if test="${admKeyListInfo.selectAdmKeyMsg eq 2}">selected</c:if>>전체 키가져오기</option>
														<option value="3" <c:if test="${admKeyListInfo.selectAdmKeyMsg eq 3}">selected</c:if>>전체 키내보내기</option>
														<option value="4" <c:if test="${admKeyListInfo.selectAdmKeyMsg eq 4}">selected</c:if>>보안저장매체 키수령</option>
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
	                            		
	                            		<c:if test="${userlevel eq 999}"><span id="admKeyGenerateBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="키 생성"></span></c:if>
	                            		<span id="admKeyImportBtn" class="iconBtn allImportBtn" data-toggle="tooltip" data-placement="top" title="전체 키가져오기"></span>
	                            		<span id="admKeyExportBtn" class="iconBtn allExportBtn" data-toggle="tooltip" data-placement="top" title="전체 키내보내기"></span>
	                            		<span id="admKeyIssueBtn" class="iconBtn issueImportBtn" data-toggle="tooltip" data-placement="top" title="보안저장매체 키수령"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${admKeyListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${admKeyListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${admKeyListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${admKeyListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${admKeyListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${admKeyListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>									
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
											            <th width="10%">ID</th>
											            <th width="10%">접속 IP</th>
											            <th width="20%">작업 내용</th>
											            <th width="10%">등록일시</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${admKeyListInfo.count eq 0 }">
														<tr>
															<td colspan="6" class="nosearch_row">검색 결과가 없습니다.</td>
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
			
			<!-- Password 입력 모달 -->
			<div class="modal fade" id="admKeyPswdModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="pswdModal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="admPswdMadal-title">Password 입력</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<p class="admPswdChkModalText">키 생성을 위해 Password를 입력해주세요.</p>
			        	<li>
			        		<span class="admPswdMadalSub">* Password</span>
							<input class="form-control modalInput" type="password" id="admPswdChk" name="admPswdChk" />
						</li>
						<li>
			        		<span class="madalSub">* Group Index</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmKeyIndex" name="modalAdmKeyIndex" />
			        	</li>
			        	
			        	<div class="keyProgressDiv">
							<div class="loadingDiv"><img src="/img/loading.gif"/></div>
							<p>약 1분 이상의 시간이 소요될 수 있습니다.</p>
						</div>
			        	
			        	<div class="selectRestoreDiv" style="top: auto;left: 10px;">
			        		<span class="admPswdMadalSub" style="margin-right: 10px;">* Server Type</span>
			      			<input type="checkbox" id="selectCheckCdsH" name="selectCds" value="1"><label for="selectCheckCdsH">CDS H</label>
     						<input type="checkbox" id="selectCheckCdsN" name="selectCds" value="2"><label for="selectCheckCdsN">CDS N</label>
			      		</div>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalAdmKeyCommand" name="modalAdmKeyCommand" />
			        	<input class="form-control modalInput" type="hidden" id="modalAdmKeyMsg" name="modalAdmKeyMsg" />
			        	<input type="hidden" id="RSAModulus" value="${RSAModulus}" />
						<input type="hidden" id="RSAExponent" value="${RSAExponent}" />
			        	<p class="admPswdChkModalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="admKeyPswdModalBtn">확인</button>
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
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalDelMsg">키를 생성하시겠습니까?</p>
			      	<ul class="modalDelSubMsgDiv">
			      		<li class="modalDelSubMsg">* 키 생성 후 동기화전까지 서비스 사용이 불가합니다.</li>
			      	</ul>
			      	<div class="selectRestoreDiv">
			      		<input type="checkbox" id="selectCheckCreateCdsH" name="selectCds" value="1"><label for="selectCheckCreateCdsH">CDS H</label>
     					<input type="checkbox" id="selectCheckCreateCdsN" name="selectCds" value="2"><label for="selectCheckCreateCdsN">CDS N</label>
			      	</div>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" id="admKeyWanOk">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>