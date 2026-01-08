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
				<form id="menuForm" action="menu" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${menuListInfo.page}"/>
			
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN001}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN008}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN008}</h3>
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
												<th>${msgs.TX237} ${msgs.DI009}</th>
											    <td>
													<select id="selectMenuDiv" name="selectMenuDiv" class="form-control" value="${menuListInfo.selectMenuDiv}">
														<option value="0">${msgs.TX041}</option>
														<option value="1" <c:if test="${menuListInfo.selectMenuDiv eq 1}">selected</c:if>>${msgs.TX238}</option>
														<option value="2" <c:if test="${menuListInfo.selectMenuDiv eq 2}">selected</c:if>>${msgs.TX237}</option>
													</select>
											    </td>
											    <th>${msgs.TX237} ${msgs.TX234}</th>
											    <td><input class="form-control" type="text" id="selectMenuCode" name="selectMenuCode" value="${menuListInfo.selectMenuCode}"></td>
											    <th>${msgs.TX237} ${msgs.TX101}</th>
											    <td><input class="form-control" type="text" id="selectMenuName" name="selectMenuName" value="${menuListInfo.selectMenuName}"></td>
											    <th>${msgs.TX098}</th>
											    <td>
													<select id="selectMenuUse" name="selectMenuUse" class="form-control" value="${menuListInfo.selectMenuUse}">
													  <option value="0">${msgs.TX036}</option>
													  <option value="2" <c:if test="${menuListInfo.selectMenuUse eq 2}">selected</c:if>>${msgs.TX100}</option>
													  <option value="1" <c:if test="${menuListInfo.selectMenuUse eq 1}">selected</c:if>>${msgs.TX099}</option>
													</select>
											    </td>
											</tr>
											
											<tr>
												<th>${msgs.TX082}</th>
											    <td>
													<select id="selectMenuLevel" name="selectMenuLevel" class="form-control">
														<option value="0">${msgs.TX041}</option>
							  							<option value="999" <c:if test="${menuListInfo.selectMenuLevel eq 999}">selected</c:if>>${msgs.TX191}</option>
							  							<option value="1" <c:if test="${menuListInfo.selectMenuLevel eq 1}">selected</c:if>>${msgs.TX231}</option>
													  	<option value="2" <c:if test="${menuListInfo.selectMenuLevel eq 2}">selected</c:if>>${msgs.TX232}</option>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="menuRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="menuModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="menuDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${menuListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${menuListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${menuListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${menuListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${menuListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${menuListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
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
										            <th width="4%">${msgs.TX042}</th>
										            <th width="4%">${msgs.TX236}</th>
										            <th width="10%">${msgs.TX237}${msgs.DI009}</th>
										            <th width="10%">${msgs.TX238}</th>
										            <th width="10%">${msgs.TX237} ${msgs.TX234}</th>
										            <th width="10%">${msgs.TX066} ${msgs.TX234}</th>
										            <th width="20%">${msgs.TX237} ${msgs.TX101}</th>
										            <th width="4%">${msgs.TX098}</th>
										            <th>${msgs.TX239}</th>
										            <th width="4%">${msgs.TX082}</th>
										            <th width="10%">${msgs.TX024}</th>
										          </tr>
										      </thead>
										      <tbody>
											<c:choose>
												<c:when test="${menuListInfo.count eq 0 }">
													<tr>
														<td colspan="11" class="nosearch_row">${msgs.TX022}</td>
													</tr>
												</c:when>
												<c:otherwise>
													<c:set var="index" value="${1 + ((menuListInfo.page - 1) * menuListInfo.listCount)}"/>
													<c:forEach var="menuList" items="${menuListInfo.menuList}" varStatus="system" >
														<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectMenuIdx')">	
															<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectMenuIdx" value="${menuList.menu_idx}"></td>
															<td><c:out value="${index}" /></td>
															<td><c:out value="${menuList.sort}" /></td>
															<c:if test="${menuList.menu_div eq 1}">
																<td>${msgs.TX238}</td>
															</c:if>
															<c:if test="${menuList.menu_div eq 2}">
																<td>${msgs.TX237}</td>
															</c:if>
															<td><c:out value="${menuList.menu_name}" /></td>  
															<td><c:out value="${menuList.menu_code}" /></td>
															<td><c:out value="${menuList.msg_code}" /></td>
															<td><c:out value="${menuList.menu_name}" /></td>
															<c:if test="${menuList.use_yn eq 2}">
																<td>${msgs.TX100}</td>
															</c:if>
															<c:if test="${menuList.use_yn eq 1}">
																<td>${msgs.TX099}</td>
															</c:if>
															<td><c:out value="${menuList.url}" /></td>
															<c:if test="${menuList.level eq 999}">
																<td>${msgs.TX191}</td>
															</c:if>
															<c:if test="${menuList.level eq 1}">
																<td>${msgs.TX231}</td>
															</c:if>
															<c:if test="${menuList.level eq 2}">
																<td>${msgs.TX232}</td>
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
													prevImg="img src='/img/icon_arrow_before_on.png' title='${msgs.TX028}' alt='${msgs.TX028}'"
													nextImg="img src='/img/icon_arrow_back_on.png' title='${msgs.TX029}' alt='${msgs.TX029}'"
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
			        <h4 class="modal-title">${msgs.TX237} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-menu-body">	
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX237}${msgs.DI009}</span>	
			        		<select class="form-control modalInput" id="modalMenuDiv" name="modalMenuDiv">
								<option value="">${msgs.TX041}</option>
							  	<option value="1">${msgs.TX238}</option>
							  	<option value="2">${msgs.TX237}</option>
							</select>
			        	</li>
			        	<!-- 상위 메뉴 추가 -->
			        	<li class="liMenuTop" style="display:none;"> <!-- 어차피 메뉴구분 값을 '메뉴'로 선택했어도 menu_div 값을 '1'로 하드코딩 해주니까 해당 영역 안 보이게 처리 -->
			        		<span class="madalSub">* ${msgs.TX238}</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalMenuTop" name="modalMenuTop" disabled="disabled" />
			        		<button type="button" class="btn modalChkBtn" id="modalMenuTopSearchBtn">검색</button>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX237} ${msgs.TX234}</span>
			        		<input class="form-control modalInput" type="text" id="modalMenuCode" name="modalMenuCode" />
			        		<!-- <button type="button" class="btn modalChkBtn" id="modalMenuSearchBtn">검색</button> -->
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX066} ${msgs.TX234}</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalMenuMsgCode" name="modalMenuMsgCode" disabled="disabled" />
			        		<button type="button" class="btn modalChkBtn" id="modalMsgSearchBtn">${msgs.TX031}</button>
			        	</li>
			        	
			        	<li class="modalMenuNameDiv" style="display: none;">
			        		<span class="madalSub">${msgs.TX237} ${msgs.TX101}</span>
			        		<p class="modalPText modalMenuName"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX098}</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalMenuUse" name="modalMenuUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
						<li>
			        		<span class="madalSub">* ${msgs.TX239}</span>
			        		<input class="form-control modalInput" type="text" id="modalMenuUrl" name="modalMenuUrl" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX082}</span>
			        		<select class="form-control modalInput" id="modalMenuLevel" name="modalMenuLevel">
								<option value="">${msgs.TX041}</option>
							  	<option value="999">${msgs.TX191}</option>
							  	<option value="1">${msgs.TX231}</option>
							  	<option value="2">${msgs.TX232}</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX236}</span>
			        		<input class="form-control modalInput" type="text" id="modalMenuSort" name="modalMenuSort" />
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX024}</span>
			        		<input class="form-control modalInput" type="text" id="modalMenuNote" name="modalMenuNote" />
			        	</li>
			        	<li>
			        	<!-- '메뉴 구분' 선택하지 않고, '상위 메뉴' 검색 시 경고 문구 -->
			        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalMenuIdx" name="modalMenuIdx" />
			        	</li>
			        </ul>
			        
			        <!-- 상위 메뉴 추가 --> 
			        <ul class="modalMenuTopDiv" style="display: none;"> 
			        	<li>
			        		<input class="form-control modalInput modalInput12" type="text" id="menuTopModalSvrKeySearch" name="menuTopModalSvrKeySearch" onkeyup="enterKeyEvent('menuTop')" /> 
			        	</li>
			        	
			        	<li class="modalKeyLiDiv">
			        		<div class="modalMenuTopTableSubDiv">	
								<table class="modalMenuTopTable tableList" id="menuTopTable"> 
									<thead>
								    	<tr class="modalSubTitle3 modalMenuTopSubTitle"> 
								        	<th>&nbsp;</th>
								            <th>${msgs.TX238}</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn2" id="modalMenuTopSelectBtn" onclick="modalMenuTopSelectBtn()">${msgs.TX041}</button> 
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
								<table class="modalMessageCodeTable tableList" id="msgsTable"> 
									<thead>
								    	<tr class="modalSubTitle3 modalMessageCodeSubTitle"> 
								        	<th>&nbsp;</th>
								            <th>${msgs.TX066} ${msg.TX234}</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn2" id="modalMessageCodeSelectBtn" onclick="modalMessageCodeSelectBtn()">${msgs.TX041}</button> 
			        		<input class="form-control modalInput" type="hidden" id="modalMenuTopSelect" name="modalMenuTopSelect" />
			        	</li>
			        </ul>
			        
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="modalRegistBtn()">${msgs.TX008}</button>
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
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalDelMsg">${msgs.DI005}</p>
			      	<ul class="modalDelSubMsgDiv">
			      		<li class="modalDelSubMsg">* ${msgs.DI006}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalDeleteBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>