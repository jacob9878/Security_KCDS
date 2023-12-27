<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/system/menu.js"></script>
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
				<form id="menuForm" commandName="menuInfo" action="menu" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${menuListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 시스템 설정</span></a></li>
						    <li><a href="#"><span>/ 메뉴 관리</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">메뉴 관리</h3>
							<div class="excelDiv">
	                			<span id="menuImportBtn" class="importBtn"></span>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>메뉴 구분</th>
											    <td>
													<select id="selectMenuDiv" name="selectMenuDiv" class="form-control" value="${menuListInfo.selectMenuDiv}">
														<option value="0">선택</option>
														<option value="1" <c:if test="${menuListInfo.selectMenuDiv eq 1}">selected</c:if>>상위 메뉴</option>
														<option value="2" <c:if test="${menuListInfo.selectMenuDiv eq 2}">selected</c:if>>메뉴</option>
													</select>
											    </td>
											    <th>메뉴 코드</th>
											    <td><input class="form-control" type="text" id="selectMenuCode" name="selectMenuCode" value="${menuListInfo.selectMenuCode}"></td>
											    <th>메뉴 명</th>
											    <td><input class="form-control" type="text" id="selectMenuName" name="selectMenuName" value="${menuListInfo.selectMenuName}"></td>
											    <th>사용여부</th>
											    <td>
													<select id="selectMenuUse" name="selectMenuUse" class="form-control" value="${menuListInfo.selectMenuUse}">
													  <option value="0">전체</option>
													  <option value="2" <c:if test="${menuListInfo.selectMenuUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${menuListInfo.selectMenuUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td>
											</tr>
											
											<tr>
												<th>권한</th>
											    <td>
													<select id="selectMenuLevel" name="selectMenuLevel" class="form-control">
														<option value="0">선택</option>
							  							<option value="999" <c:if test="${menuListInfo.selectMenuLevel eq 999}">selected</c:if>>엔지니어</option>
							  							<option value="1" <c:if test="${menuListInfo.selectMenuLevel eq 1}">selected</c:if>>Lv1</option>
													  	<option value="2" <c:if test="${menuListInfo.selectMenuLevel eq 2}">selected</c:if>>Lv2</option>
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
	                            		<span id="menuRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="menuModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="menuDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${menuListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${menuListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${menuListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${menuListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${menuListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${menuListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
										<table class="table-bordered tableList" id="selectTable">
											<colgroup>
												<col width="1%" />
												<col width="4%" />
												<col width="4%" />
												<col width="10%" />
												<col width="10%" />
												<col width="10%" />
												<col width="10%" />
												<col width="20%" />
												<col width="4%"/>
												<col />
												<col width="4%" />
												<col width="10%" />
											</colgroup>
											<thead>
										          <tr class="title">
										          	<th width="1%">&nbsp;</th>
										            <th width="4%">No</th>
										            <th width="4%">정렬</th>
										            <th width="10%">메뉴구분</th>
										            <th width="10%">상위 메뉴</th>
										            <th width="10%">메뉴 코드</th>
										            <th width="10%">메시지 코드</th>
										            <th width="20%">메뉴 명</th>
										            <th width="4%">사용여부</th>
										            <th>URL</th>
										            <th width="4%">권한</th>
										            <th width="10%">비고</th>
										          </tr>
										      </thead>
										      <tbody>
											<c:choose>
												<c:when test="${menuListInfo.count eq 0 }">
													<tr>
														<td colspan="11" class="nosearch_row">검색 결과가 없습니다.</td>
													</tr>
												</c:when>
												<c:otherwise>
													<c:set var="index" value="${1 + ((menuListInfo.page - 1) * menuListInfo.listCount)}"/>
													<c:forEach var="menuList" items="${menuListInfo.menuList}" varStatus="system" >
														<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectMenuIdx')">	
															<td class="hiddenRadio"><input type=radio id="selectMenuIdx" class="hiddenRadio" name="selectMenuIdx" value="${menuList.menu_idx}"></td>
															<td><c:out value="${index}" /></td>
															<td><c:out value="${menuList.sort}" /></td>
															<c:if test="${menuList.menu_div eq 1}">
																<td>상위 메뉴</td>
															</c:if>
															<c:if test="${menuList.menu_div eq 2}">
																<td>메뉴</td>
															</c:if>
															<td><c:out value="${menuList.menu_name}" /></td>  
															<td><c:out value="${menuList.menu_code}" /></td>
															<td><c:out value="${menuList.msg_code}" /></td>
															<td><c:out value="${menuList.menu_name}" /></td>
															<c:if test="${menuList.use_yn eq 2}">
																<td>미사용</td>
															</c:if>
															<c:if test="${menuList.use_yn eq 1}">
																<td>사용</td>
															</c:if>
															<td><c:out value="${menuList.url}" /></td>
															<c:if test="${menuList.level eq 999}">
																<td>엔지니어</td>
															</c:if>
															<c:if test="${menuList.level eq 1}">
																<td>Lv1</td>
															</c:if>
															<c:if test="${menuList.level eq 2}">
																<td>Lv2</td>
															</c:if>
															<td><c:out value="${menuList.note}" /></td>
														</tr>
														<c:set var="index" value="${index+1}"/>
													</c:forEach>
												</c:otherwise>
											</c:choose>
											</tbody>
										</table>
	                          		</div>
	                          		
	                          		<div class="pagingWrap">
										<c:if test="${menuListInfo.count ne 0}">
											<div class="paging">
												<navi:pager totalCnt="${menuListInfo.count}" pg="${menuListInfo.page}"
													groupSize="${menuListInfo.listCount}" pagingSize="10"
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
					</section>
				</form>
			</div>
			
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="menuModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">	
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">메뉴 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-menu-body">	
			        <ul>
			        	<li>
			        		<span class="madalSub">* 메뉴구분</span>	
			        		<select class="form-control modalInput" id="modalMenuDiv" name="modalMenuDiv">
								<option value="">선택</option>
							  	<option value="1">상위 메뉴</option>
							  	<option value="2">메뉴</option>
							</select>
			        	</li>
			        	<!-- 상위 메뉴 추가 -->
			        	<li class="liMenuTop" style="display:none;"> <!-- 어차피 메뉴구분 값을 '메뉴'로 선택했어도 menu_div 값을 '1'로 하드코딩 해주니까 해당 영역 안 보이게 처리 -->
			        		<span class="madalSub">* 상위 메뉴</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalMenuTop" name="modalMenuTop" disabled="disabled" />
			        		<button type="button" class="btn modalChkBtn" id="modalMenuTopSearchBtn">검색</button>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 메뉴 코드</span>
			        		<input class="form-control modalInput" type="text" id="modalMenuCode" name="modalMenuCode" />
			        		<!-- <button type="button" class="btn modalChkBtn" id="modalMenuSearchBtn">검색</button> -->
			        	</li>
			        	<li>
			        		<span class="madalSub">* 메시지 코드</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalMenuMsgCode" name="modalMenuMsgCode" disabled="disabled" />
			        		<button type="button" class="btn modalChkBtn" id="modalMsgSearchBtn">검색</button>
			        	</li>
			        	
			        	<li class="modalMenuNameDiv" style="display: none;">
			        		<span class="madalSub">메뉴 명</span>
			        		<p class="modalPText modalMenuName"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalMenuUse" name="modalMenuUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
						<li>
			        		<span class="madalSub">* URL</span>
			        		<input class="form-control modalInput" type="text" id="modalMenuUrl" name="modalMenuUrl" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* 권한</span>
			        		<select class="form-control modalInput" id="modalMenuLevel" name="modalMenuLevel">
								<option value="">선택</option>
							  	<option value="999">엔지니어</option>
							  	<option value="1">Lv1</option>
							  	<option value="2">Lv2</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">정렬</span>
			        		<input class="form-control modalInput" type="text" id="modalMenuSort" name="modalMenuSort" />
			        	</li>
			        	<li>
			        		<span class="madalSub">비고</span>
			        		<input class="form-control modalInput" type="text" id="modalMenuNote" name="modalMenuNote" />
			        	</li>
			        	
			        	<!-- '메뉴 구분' 선택하지 않고, '상위 메뉴' 검색 시 경고 문구 -->
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalMenuIdx" name="modalMenuIdx" />
			        </ul>
			        
			        <!-- 상위 메뉴 추가 --> 
			        <ul class="modalMenuTopDiv" style="display: none;"> 
			        	<li>
			        		<input class="form-control modalInput modalInput12" type="text" id="menuTopModalSvrKeySearch" name="menuTopModalSvrKeySearch" onkeyup="enterKeyEvent('menuTop')" /> 
			        	</li>
			        	
			        	<li class="modalKeyLiDiv">
			        		<div class="modalMenuTopTableSubDiv">	
								<table class="modalMenuTopTable tableList" id="selectTable"> 
									<thead>
								    	<tr class="modalSubTitle3 modalMenuTopSubTitle"> 
								        	<th>&nbsp;</th>
								            <th>상위 메뉴</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn2" id="modalMenuTopSelectBtn" onclick="modalMenuTopSelectBtn()">선택</button> 
			        		<input class="form-control modalInput" type="hidden" id="modalMenuTopSelect" name="modalMenuTopSelect" />
			        	</li>
			        </ul>
			        
			        <!-- 메시지 코드 추가 --> 
			       <ul class="modalMessageCodeDiv" style="display: none;"> 
			        	<li>
			        		<input class="form-control modalInput modalInput12" type="text" id="msgCodeModalSvrKeySearch" name="msgCodeModalSvrKeySearch" onkeyup="enterKeyEvent('messageCode')" /> 
			        	</li>
			        	
			        	<li class="modalKeyLiDiv">
			        		<div class="modalMessageCodeTableSubDiv">	
								<table class="modalMessageCodeTable tableList" id="selectTable"> 
									<thead>
								    	<tr class="modalSubTitle3 modalMessageCodeSubTitle"> 
								        	<th>&nbsp;</th>
								            <th>메시지 코드</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn2" id="modalMessageCodeSelectBtn" onclick="modalMessageCodeSelectBtn()">선택</button> 
			        		<input class="form-control modalInput" type="hidden" id="modalMenuTopSelect" name="modalMenuTopSelect" />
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
			<div class="modal fade" id="menuDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg">* 삭제한 메뉴(은/는) 복구하실 수 없습니다.</li>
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