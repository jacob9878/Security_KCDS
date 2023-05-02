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
						    <li><a href="#"><span>/ 관리자 설정</span></a></li>
						    <li><a href="#"><span>/ 관리자</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">관리자</h3>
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
												<th>ID</th>
											    <td><input class="form-control" type="text" id="selectAdmId" name="selectAdmId" value="${admListInfo.selectAdmId}"></td>
											    <th>성명</th>
											    <td><input class="form-control" type="text" id="selectdmName" name="selectdmName" value="${admListInfo.selectdmName}"></td>
											    <th>권한</th>
											    <td>
													<select id="selectAdmLevel" name="selectAdmLevel" class="form-control">
													  <option value="0">전체</option>
													  <option value="1" <c:if test="${admListInfo.selectAdmLevel eq 1}">selected</c:if>>Lv1</option>
													  <option value="2" <c:if test="${admListInfo.selectAdmLevel eq 2}">selected</c:if>>Lv2</option>
													</select>
											    </td>
											    <th>부서</th>
											    <td><input class="form-control" type="text" id="selectAdmDept" name="selectAdmDept" value="${admListInfo.selectAdmDept}"></td>
											    <%-- <th>등록일시</th>
											    <td><input class="form-control" type="text" id="reservation" name="selectAdmDate" value="${admListInfo.selectAdmDate}"></td> --%>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="admRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="admModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="admDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
			                            <span id="admPasswordInittBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="top" title="초기화"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${admListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${admListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${admListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${admListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${admListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${admListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>				 								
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
											            <th width="10%">ID</th>
											            <th width="8%">성명</th>
											            <th width="8%">HP</th>
											            <th width="4%">권한</th>
											            <th width="8%">부서</th>
											            <th width="10%">이메일</th>
											            <th width="4%">사용여부</th>
											            <th>IP</th>
											            <th width="6%">로그인 실패 횟수</th>
											            <th width="10%">잠금 일시</th>
											            <th width="10%">등록일시</th>
											            <th width="10%">수정일시</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${admListInfo.count eq 0 }">
														<tr>
															<td colspan="13" class="nosearch_row">검색 결과가 없습니다.</td>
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
																		<td>Lv1</td>
																	</c:when>
																	<c:when test="${admList.level eq '2'}">
																		<td>Lv2</td>
																	</c:when>
																	<c:when test="${admList.level eq '999'}">
																		<td>엔지니어</td>
																	</c:when>
																	<c:otherwise>
																		<c:out value="${admList.level}" />
																	</c:otherwise>
																</c:choose>
																<td><c:out value="${admList.dept}" /></td>
																<td><c:out value="${admList.mail}" /></td>
																<c:if test="${admList.use_yn eq '2'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${admList.use_yn eq '1'}">
																	<td>사용</td>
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
			</section>
			
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="admModal" role="dialog" data-keyboard="false" data-backdrop="static" aria-hidden="true">
			  <div class="modal-dialog modal-adm-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">관리자 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-adm-body">
			        <ul>
			        	<li>
			        		<span class="madalSub admSub">* ID</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalAdmId" name="modalAdmId" />
			        		<button type="button" class="btn modalChkBtn">중복확인</button>
			        		
			        		<p class="modalChkText modalIdChkText" style="display: none;"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* Password</span>
			        		<input class="form-control modalInput" type="password" id="modalAdmPswd" name="modalAdmPswd" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* Password 확인</span>
			        		<input class="form-control modalInput" type="password" id="modalAdmPswdChk" name="modalAdmPswdChk" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* 성명</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmName" name="modalAdmName" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* 권한</span>
			        		<select class="form-control modalInput" id="modalAdmLevel" name="modalAdmLevel">
								<option value="">선택</option>
							  	<option value="1">Lv1</option>
							  	<option value="2">Lv2</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalAdmUse" name="modalAdmUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* IP</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalAdmIp" name="modalAdmIp" disabled="disabled"/>
			        		<button type="button" class="btn modalChkBtn2" id="modalIpSearchBtn">검색</button>
			        		<p class="modalIpChkText" style="display: none;"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">부서</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmDept" name="modalAdmDept" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">HP</span>
			        		<input class="form-control modalInput modalInput4" type="tel" id="modalAdmHp01" name="modalAdmHp01" />
			        		<input class="form-control modalInput modalInput3" type="tel" id="modalAdmHp02" name="modalAdmHp02" />
			        		<input class="form-control modalInput modalInput3" type="tel" id="modalAdmHp03" name="modalAdmHp03" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">TEL</span>
			        		<input class="form-control modalInput modalInput4" type="tel" id="modalAdmTel01" name="modalAdmTel01" />
			        		<input class="form-control modalInput modalInput3" type="tel" id="modalAdmTel02" name="modalAdmTel02" />
			        		<input class="form-control modalInput modalInput3" type="tel" id="modalAdmTel03" name="modalAdmTel03" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* 이메일</span>
			        		<input class="form-control modalInput modalInput6" type="text" id="modalAdmMail01" name="modalAdmMail01" />@
			        		<input class="form-control modalInput modalInput5" type="text" id="modalAdmMail02" name="modalAdmMail02" />
			        		<select class="form-control modalInput modalInput6" id="modalAdmMail03" name="modalAdmMail03">
								<option value="0">직접입력</option>
							  	<option value="naver.com">naver.com</option>
							  	<option value="daum.com">daum.com</option>
							  	<option value="gmail.com">gmail.com</option>
							  	<option value="hanmail.net">hanmail.net</option>
							</select>
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalAdmIdx" name="modalAdmIdx" />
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
								            <th>ip</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn2" id="modalAdmIpSelectBtn" onclick="modalAdmIpSelectBtn()">선택</button>
			        		<input class="form-control modalInput" type="hidden" id="modalAdmIpSelect" name="modalAdmIpSelect" />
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
			<div class="modal fade" id="admDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg">* 삭제한 관리자(은/는) 복구하실 수 없습니다.</li>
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
			<div class="modal fade" id="admWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">관리자를 선택하세요.</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* 관리자 수정 시 관리자가 선택되어야 합니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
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
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalInitMsg">로그인 실패 횟수를 초기화 하시겠습니까?</p>
			      	<ul class="modalInitSubMsgDiv">
			      		<li class="modalDelSubMsg">* 관리자의 Password가 초기 Password로 변경됩니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalInitBtn()">확인</button>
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
			        <h4 class="admPswdMadal-title">Password 확인</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<p class="admPswdChkModalText">관리자 수정을 위해 Password를 입력해주세요.</p>
			        	<li>
			        		<span class="admPswdMadalSub">* Password</span>
							<input class="form-control modalInput" type="password" id="admPswdChk" name="admPswdChk" onkeyup="enterKeyEvent('admPswd')" />
						</li>
			        	
			        	<p class="admPswdChkModalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="admPswdChkModalBtn" data-dismiss="modal" onclick="admPswdChkModalBtn()">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>