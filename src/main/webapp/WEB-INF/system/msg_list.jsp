<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/system/msg.js"></script>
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
				<form id="msgForm" action="msg" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${msgListInfo.page}"/>
				
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN001}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN009}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN009}</h3>
							<div class="excelDiv">
	                			<span id="msgImportBtn" class="importBtn"></span>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX241}</th>
											    <td><input class="form-control" type="text" id="selectMsgCode" name="selectMsgCode" value="${msgListInfo.selectMsgCode}"></td>
											    <th>${msgs.TX066}</th>
											    <td><input class="form-control" type="text" id="selectMsg" name="selectMsg" value="${msgListInfo.selectMsg}"></td>
											    <th>${msgs.TX098}</th>
											    <td>
													<select id="selectMsgUse" name="selectMsgUse" class="form-control">
													  <option value="0">${msgs.TX036}</option>
													  <option value="2" <c:if test="${msgListInfo.selectMsgUse eq 2}">selected</c:if>>${msgs.TX100}</option>
													  <option value="1" <c:if test="${msgListInfo.selectMsgUse eq 1}">selected</c:if>>${msgs.TX099}</option>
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
	                            		<span id="msgRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="msgModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="msgDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
			                            <span id="msgInfoBtn" class="iconBtn infoBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX242}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${msgListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${msgListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${msgListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${msgListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${msgListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${msgListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="4%" />
													<col width="4%" />
													<col width="30%" />
													<col width="15%" />
													<col width="15%" />
													<col width="15%" />
													<col width="%"/>
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">${msgs.TX042}</th>
											            <th width="4%">${msgs.TX234}</th>
											            <th width="4%">${msgs.TX098}</th>
											            <th width="30%" id="text-left">${msgs.TX243}</th>
											            <th width="15%" id="text-left">${msgs.TX244}</th>
											            <th width="15%" id="text-left">${msgs.TX245}</th>
											            <th width="15%" id="text-left">${msgs.TX246}</th>
											            <th width="%">${msgs.TX024}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${msgListInfo.count eq 0 }">
														<tr>
															<td colspan="9" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((msgListInfo.page - 1) * msgListInfo.listCount)}"/>
														<c:forEach var="msgList" items="${msgListInfo.msgList}" varStatus="system" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectMsgCode')">	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectMsgCode" value="${msgList.code}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${msgList.code}" /></td>
																<c:if test="${msgList.use_yn eq '2'}">
																	<td>${msgs.TX100}</td>
																</c:if>
																<c:if test="${msgList.use_yn eq '1'}">
																	<td>${msgs.TX099}</td>
																</c:if>
																<td id="text-left"><c:out value="${msgList.kor}" /></td>
																<td id="text-left"><c:out value="${msgList.eng}" /></td>
																<td id="text-left"><c:out value="${msgList.jp}" /></td>
																<td id="text-left"><c:out value="${msgList.cn}" /></td>
																<td><c:out value="${msgList.note}" /></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${msgListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${msgListInfo.count}" pg="${msgListInfo.page}"
														groupSize="${msgListInfo.listCount}" pagingSize="10"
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
			          	</div>
					</section>
				</form>
			</div>
			
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="msgModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.TX066} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX241}</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalMsgCode" name="modalMsgCode" />
			        		<button type="button" class="btn modalChkBtn">${msgs.TX110}</button>
			        		
			        		<p class="modalChkText modalCodeChkText" style="display: none;"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX098}</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalMsgUse" name="modalMsgUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
						<li>
			        		<span class="madalSub">* ${msgs.TX243}</span>
			        		<input class="form-control modalInput" type="text" id="modalMsgKor" name="modalMsgKor" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX244}</span>
			        		<input class="form-control modalInput" type="text" id="modalMsgEng" name="modalMsgEng" />
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX245}</span>
			        		<input class="form-control modalInput" type="text" id="modalMsgJp" name="modalMsgJp" />
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX246}</span>
			        		<input class="form-control modalInput" type="text" id="modalMsgCn" name="modalMsgCn" />
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX024}</span>
			        		<input class="form-control modalInput" type="text" id="modalMsgNote" name="modalMsgNote" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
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
			<div class="modal fade" id="msgDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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