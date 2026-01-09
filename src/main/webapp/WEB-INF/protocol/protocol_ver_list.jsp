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
				<form id="protocolVerForm" action="protocolVer" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${protocolVerListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN003}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN013}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN013}</h3>
							<div class="excelDiv">
								<span id="protocolVerSyncBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX011}"></span>
								<input type="hidden" id="syncTag" name="syncTag" value="${syncTag}"/>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX107}</th>
											    <td>
											    	<select id="selectL4Protocol" name="selectL4Protocol" class="form-control form-control11 l4Selectbox">
													  <option value="">${msgs.TX036}</option>
													  	<c:forEach var="l4Options" items="${protocolVerListInfo.l4ProtocolCodeList}" varStatus="l4Opt" >
													  		<option value="<c:out value="${l4Options.msg_code}" />" <c:if test="${l4Options.msg_code == protocolVerListInfo.selectL4Protocol}">selected</c:if>><c:out value="${l4Options.msg_code}" /></option>
									        			</c:forEach>
													</select>
												</td>
												<td>
													<select id="selectL7Protocol" name="selectL7Protocol" class="form-control form-control12 l7Selectbox">
													  <option value="">${msgs.TX036}</option>
													  <c:forEach var="l7Options" items="${protocolVerListInfo.l7ProtocolCodeList}" varStatus="l7Opt" >
													  		<c:if test="${l7Options.msg_code != 'DSCMS'}"><!-- DSCMS의 경우 Accept만 등록할수 있도록 하기 위해 추가 -->
													  			<option value="<c:out value="${l7Options.msg_code}" />" <c:if test="${l7Options.msg_code == protocolVerListInfo.selectL7Protocol}">selected</c:if>><c:out value="${l7Options.msg_code}" /></option>
													  		</c:if>
									        			</c:forEach>
													</select>
										    	</td>
											    <th>${msgs.TX040}</th>
											    <td>
													<input class="form-control" type="text" id="selectProtocolVer" name="selectProtocolVer" value="${protocolVerListInfo.selectProtocolVer}" >
											    </td>
											</tr>
										</tbody>
									</table>
									<input type="hidden" id="selectProtocolVerValue" value="${protocolVerListInfo.protocol_version}" />
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="protocolRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="protocolModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="protocolDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${protocolVerListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${protocolVerListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="20" <c:out value="${protocolVerListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
												<option value="30" <c:out value="${protocolVerListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
												<option value="40" <c:out value="${protocolVerListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
												<option value="50" <c:out value="${protocolVerListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="4%" />
													<col width="20%" />
													<col width="20%" />
													<col width="10%" />
													<col />
													<col width="5%" />
													<col width="10%" />
													<col />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">${msgs.TX042}</th>
											            <th width="4%">${msgs.TX112}</th>
											            <th width="20%">${msgs.TX107}</th>
											            <th width="20%">${msgs.TX040}</th>
											            <th width="10%">${msgs.TX108}</th>
											            <th>${msgs.TX109}</th>
											            <th width="5%">${msgs.TX170}${msgs.TX098}</th>
											            <th width="10%">${msgs.TX020}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${protocolVerListInfo.count eq 0 }">
														<tr>
															<td colspan="8" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((protocolVerListInfo.page - 1) * protocolVerListInfo.listCount)}"/>
														<c:forEach var="protocolVerList" items="${protocolVerListInfo.protocolVerList}" varStatus="protocol" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectProtocolVerIdx")'>	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectProtocolVerIdx" value="${protocolVerList.version_idx}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${protocolVerList.version_idx}" /></td>
																<td><c:out value="${protocolVerList.protocol}" /></td>
																<td><c:out value="${protocolVerList.version}" /></td>
																<td><c:out value="${protocolVerList.common_options_text}" /></td>
																<td><c:out value="${protocolVerList.detail_options_text}" /></td>
																<td class="<c:if test="${protocolVerList.policyUsed eq '1'}">colorTdGray</c:if>">
																	<c:if test="${protocolVerList.policyUsed eq '0'}">${msgs.TX100}</c:if>
																	<c:if test="${protocolVerList.policyUsed eq '1'}">${msgs.TX099}</c:if>
																</td>
																<td><c:out value="${protocolVerList.ins_date}" /></td>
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
			<div class="modal fade" id="protocolVerModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.TX040} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX107}</span>
							<select class="form-control modalInput modalInput11 l4Selectbox" id="modalL4Protocol" name="modalL4Protocol">
								<option value="">${msgs.TX041}</option>
								<c:forEach var="l4Options" items="${protocolVerListInfo.l4ProtocolCodeList}" varStatus="l4Opt" >
							  		<option value="<c:out value="${l4Options.msg_code}" />"><c:out value="${l4Options.msg_code}" /></option>
			        			</c:forEach>
							</select>
							<select class="form-control modalInput modalInput2 l7Selectbox" id="modalL7Protocol" name="modalL7Protocol">
								<option value="">${msgs.TX041}</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX040}</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalProtocolVer" name="modalProtocolVer" />
			        		<button type="button" class="btn modalChkBtn">${msgs.TX110}</button>
			        		<p class="modalChkText modalProtocolChkText" style="display: none;"></p>
			        	</li>
			        	<li class="options" id="commonOptions">
			        		<div class="option-group">
				        		<span class="madalSub">* ${msgs.TX108}</span>
				        		<div class="option-group-row2">
					        		<c:forEach var="commonOptions" items="${protocolVerListInfo.commonOptions}" varStatus="commonOpt" >
								  		<label class="commonOptionsLabel">
				        				<input type='checkbox' name='commonOptions' value='<c:out value="${commonOptions.key_code}" />'>
				        				<span><c:out value="${commonOptions.msg_code}" /></span>
				        				</label>
				        			</c:forEach>
			        			</div>
		        			</div>
			        	</li>
			        	<li class="options" id="detailOptions">
			        		<div class="option-group">
				        		<span class="madalSub">* ${msgs.TX109}</span>
				        		<div class="option-group-row2">
					        		<c:forEach var="detailOptions" items="${protocolVerListInfo.detailOptions}" varStatus="detailOpt" >
								  		<label class="detailOptionsLabel">
				        				<input type='checkbox' name='detailOptions' value='<c:out value="${detailOptions.key_code}" />'>
				        				<span><c:out value="${detailOptions.msg_code}" /></span>
				        				</label>
				        			</c:forEach>
			        			</div>
		        			</div>
			        	</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modalProtocolVerIdx" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn">${msgs.TX008}</button>
			      </div>
			    </div>
			  </div>
			</div>
			<%@include file="/WEB-INF/includes/modal.jsp"%>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>