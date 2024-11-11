<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/adm/adm_zt_cds.js"></script>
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
				<form id="admZtCdsForm" commandName="admZtCdsInfo" action="admZtCds" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${admZtCdsListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN002}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN039}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN039}</h3>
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
											    <td><input class="form-control" type="text" id="selectUserId" name="selectUserId" value="${admZtCdsListInfo.selectUserId}"></td>
											    <th>${msgs.TX018}</th>
											    <td><input class="form-control" type="text" id="selectdmName" name="selectUserName" value="${admZtCdsListInfo.selectUserName}"></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="admZtCdsRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="admZtCdsModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="admZtCdsDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${admZtCdsListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${admZtCdsListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${admZtCdsListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${admZtCdsListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${admZtCdsListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${admZtCdsListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>				 								
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="10%" />
													<col width="10%"/>
													<col width="10%"/>
													<col width="%" />
													<col width="10%" />
													<col width="10%" />
													<col width="10%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="10%">${msgs.TX001}</th>
											            <th width="10%">${msgs.TX018}</th>
											            <th width="10%">머신 ID</th>
											            <th width="%">QR코드</th>
											            <th width="10%">${msgs.TX019}</th>
											            <th width="10%">${msgs.TX020}</th>
											            <th width="10%">${msgs.TX021}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${admZtCdsListInfo.count eq 0 }">
														<tr>
															<td colspan="13" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((admZtCdsListInfo.page - 1) * admZtCdsListInfo.listCount)}"/>
														<c:forEach var="admZtCdsList" items="${admZtCdsListInfo.admZtCdsList}" varStatus="adm" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectAdmZtCdsIdx')">	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectAdmZtCdsIdx" value="${admZtCdsList.idx}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${admZtCdsList.user_id}" /></td>
																<td><c:out value="${admZtCdsList.user_name}" /></td>
																<td><c:out value="${admZtCdsList.machin_id}" /></td>
																<td>
																	<a class="showQrCode">QR 코드 보기</a>
																	<input class=".qrData" type="hidden" value="${admZtCdsList.otp_qr}"></input>
																	<input class=".qrKey" type="hidden" value="${admZtCdsList.otp_key}"></input>
																</td>
																<td><c:out value="${admZtCdsList.fail_cnt}" /></td>
																<td><c:out value="${admZtCdsList.ins_date}" /></td>
																<td><c:out value="${admZtCdsList.upd_date}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${admZtCdsListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${admZtCdsListInfo.count}" pg="${admZtCdsListInfo.page}"
														groupSize="${admZtCdsListInfo.listCount}" pagingSize="10"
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
			<div class="modal fade" id="admZtCdsModal" role="dialog" data-keyboard="false" data-backdrop="static" aria-hidden="true">
			  <div class="modal-dialog modal-adm-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">단말 사용자 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-admZtCds-body-img" style="display: none;">
			      	<ul>
			        	<li>
			      		<img id="modalQrCode" alt="QR Code" src="" width="280px" height="280px">
			      		</li>
			      		<li>
			      			<span id="modalOtpCode" style="font-size: 14px !important;font-weight: bold;"></span>
			      		</li>
			      		<li style="text-align: right;padding-right: 3px;">
			      		<button type="button" id="modalImgCloseBtn" class="btn btn-default">닫기</button>
			      		</li>
		      		</ul>
			      </div>
			      <div class="modal-body modal-admZtCds-body">
			        <ul>
			        	<li>
			        		<span class="madalSub admSub">* ID</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalAdmZtCdsUserId" name="modalAdmZtCdsUserId" />
			        		<button type="button" id="modalIdCheckBtn" class="btn modalChkBtn">중복확인</button>
			        		
			        		<p class="modalChkText modalIdChkText" style="display: none;"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* Password</span>
			        		<input class="form-control modalInput" type="password" id="modalAdmZtCdsPswd" name="modalAdmZtCdsPswd" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* Password 확인</span>
			        		<input class="form-control modalInput" type="password" id="modalAdmZtCdsPswdChk" name="modalAdmZtCdsPswdChk" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub"> * 머신 ID</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmZtCdsMasineID" name="modalAdmZtCdsMasineID" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub"> 성명</span>
			        		<input class="form-control modalInput" type="text" id="modalAdmZtCdsUserName" name="modalAdmZtCdsUserName" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub">* QR 코드 생성</span>
			        		<button type="button" id="modalQrBtn" class="btn modalChkBtn" style="width: 285px">QR 코드생성</button>
			        		<input class="form-control modalInput" type="hidden" id="modalAdmZtCdsOtpKey" name="modalAdmZtCdsOtpKey" />
			        		<input class="form-control modalInput" type="hidden" id="modalAdmZtCdsQrCode" name="modalAdmZtCdsQrCode" />
			        	</li>
			        	<li>
			        		<span class="madalSub admSub"></span>
			        		<span style="color: #e65454; font-weight: bold;">* QR코드 생성 버튼 클릭시 단말 재 등록이 필요합니다.</span>
			        	</li>
			        	<li>
			        		<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        		<input class="form-control modalInput" type="hidden" id="modalAdmZtCdsIdx" name="modalAdmZtCdsIdx" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="modalRegistBtn()">등록</button>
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
			      		<li class="modalDelSubMsg">* 삭제한 단말 사용자(은/는) 복구하실 수 없습니다.</li>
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
			      	<p class="modalWarnMsg">단말 사용자를 선택하세요.</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* 단말 사용자 수정 시 단말 사용자가 선택되어야 합니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!--QR Modal -->
			<div class="modal fade" id="admZtCdsQRModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">QR 코드</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img id="modalShowQrCode" alt="QR Code" width="300px" height="300px"/>
			      	<br>
			      	<span id="modalShowOtpCode" style="font-size: 14px !important;font-weight: bold;"></span>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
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
			        	<p class="admPswdChkModalText">단말 사용자 수정을 위해 Password를 입력해주세요.</p>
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