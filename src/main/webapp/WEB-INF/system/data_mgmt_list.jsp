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
				<form id="dataMgmtForm" commandName="dataMgmtInfo" action="dataMgmt" method="POST">	
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${dataMgmtListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 시스템 설정</span></a></li>
						    <li><a href="#"><span>/ 로그 데이터 관리</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">로그 데이터 관리</h3>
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
											    <th>작업내용</th>
											    <td>
													<select id="selectDataMgmtMsg" name="selectDataMgmtMsg" class="form-control">
														<option value="0">전체</option>
														<option value="1" <c:if test="${dataMgmtListInfo.selectDataMgmtMsg eq 1}">selected</c:if>>DB Password 변경</option>
														<option value="2" <c:if test="${dataMgmtListInfo.selectDataMgmtMsg eq 2}">selected</c:if>>ElasticSearch Password 변경</option>
														<option value="3" <c:if test="${dataMgmtListInfo.selectDataMgmtMsg eq 3}">selected</c:if>>ElasticSearch Data 복구</option>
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
	                            		<span id="dataMgmtDBPswdBtn" class="iconBtn dbPswdChangebtn" data-toggle="tooltip" data-placement="top" title="DB Password 변경"></span>
	                            		<span id="dataMgmtESPswdBtn" class="iconBtn esPswdChangebtn" data-toggle="tooltip" data-placement="top" title="ElasticSearch Password 변경"></span>
	                            		<span id="dataMgmtRestoreBtn" class="iconBtn esRestoreBtn" data-toggle="tooltip" data-placement="top" title="ElasticSearch Data 복구"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${dataMgmtListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${dataMgmtListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${dataMgmtListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${dataMgmtListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${dataMgmtListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${dataMgmtListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>									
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
													<c:when test="${dataMgmtListInfo.count eq 0 }">
														<tr>
															<td colspan="6" class="nosearch_row">검색 결과가 없습니다.</td>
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
			<div class="modal fade" id="dataMgmtPswdModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="pswdModal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="admPswdMadal-title">Password 입력</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
	        	        <ul class="modalDataMgmtMsgDiv">
                        	<li class="dataMgmtPswdChkModalText">변경 할 Password를 입력해주세요.<br/>Password 변경 시에는 로그아웃 후 서비스가 재기동됩니다.</li>
                        </ul>
                        <li id="userLi">
			        		<span class="dataMgmtPswdMadalSub">* User</span>
							<select id="dataMngtModalSelect" class="form-control modalInput">
								<option value="secrab" selected="selected">secrab</option>
								<option value="root">root</option>
							</select>
						</li>
			        	<li>
			        		<span class="dataMgmtPswdMadalSub">* Password</span>
							<input class="form-control modalInput" type="password" id="modalDataMgmtPswd" name="modalDataMgmtPswd" onkeyup="enterKeyEvent('pswd')" />
						</li>
						<li>
			        		<span class="pswdMadalSub">* Password 확인</span>
							<input class="form-control modalInput" type="password" id="modalDataMgmtPswdChk" name="modalDataMgmtPswdChk" onkeyup="enterKeyEvent('pswd')" />
						</li>
			        	<li>
				        	<input class="form-control modalInput" type="hidden" id="modalDataMgmtCommand" name="modalDataMgmtCommand" />
				        	<input class="form-control modalInput" type="hidden" id="modalDataMgmtMsg" name="modalDataMgmtMsg" />
				        	<input type="hidden" id="RSAModulus" value="${RSAModulus}" />
							<input type="hidden" id="RSAExponent" value="${RSAExponent}" />
				        	<p class="dataMgmtPswdChkModalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="dataMgmtChkModalBtn" onclick="dataMgmtPswdChkModalBtn()">확인</button>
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
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalInitMsg">ElasticSearch Data 복구를 진행하시겠습니까?</p>
			      	<ul class="modalInitSubMsgDiv">
		 		    	<li class="modalDelSubMsg">* Data 복구 시 최신 데이터가 아닐 수 있습니다.</li>
		 		    	<li class="modalDelSubMsg">* Data를 복구할 서버를 선택해주세요.</li>
			      	</ul>
			      	<div class="selectRestoreDiv">
			      		<input type="checkbox" id="selectRestoreCds" name="selectDataMgmtRestore" value="1"><label for="selectRestoreCds">범용보안통제서버</label>
     					<input type="checkbox" id="selectRestoreNa" name="selectDataMgmtRestore" value="2"><label for="selectRestoreNa">체계연동통제서버</label>
			      	</div>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalRestoreBtn()">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>