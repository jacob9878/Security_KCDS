<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<script src="/js/protocol/filteruser.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<div class="content-wrapper2">
					<input type="hidden" id="version_idx" name="version_idx" value="${filterUserListInfo.version_idx}"/>
					<section class="content">
						<div class="box-body-inner">    
		                	<div class="content">
			                   <div class="mt-20">
			                   		<div class="btnDiv">
			                   			<span id="filterUserRegBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="buttom" title="${msgs.TX009}"></span>
					               		<span id="filterUserModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="buttom" title="${msgs.TX009}"></span>
			                      		<span id="filterUserDelBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="buttom" title="${msgs.TX009}"></span>
			                      	</div>
			                     	<div class="listBox">
			                          <div class="page_count2">
										<div class="total_box2">${msgs.TX033} <c:out value="${filterUserListInfo.count}" /></div>
									  </div>
			                          <div class="tableSubDiv20">
										<table class="table-bordered tableList" id="filterUserTable">
											<colgroup>
												<col width="1%" />
												<col width="4%" />
												<col width="20%" />
												<col width="25%" />
												<col width="25%" />		
												<col width="%" />			
											</colgroup>
											<thead>
												<tr id="tableTopTitle" class="topTitle3">
													  <th colspan="6">${msgs.TX210}</th>
												</tr>
												<tr class="subTitle4">
													  <th width="1%">&nbsp;</th>
													  <th width="4%">NO</th>
													  <th width="20%">${msgs.TX210}</th>
													  <th width="25%">${msgs.TX211}</th>
													  <th width="25%">${msgs.TX212}</th>
													  <th width="%">${msgs.TX020}</th>
												</tr>
											</thead>
											<tbody>
												<c:choose>
														<c:when test="${filterUserListInfo.count eq 0 }">
															<tr>
																<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:set var="index" value="1"/>
															<c:set var="todayYmd">
																<fmt:formatDate value="${today}" pattern="yyyy-MM-dd"/>
															</c:set>
															<c:forEach var="filterUserList" items="${filterUserListInfo.filterUserList}" varStatus="filterUser" > 
																<c:set var="endYmd">
																	<fmt:formatDate value="${filterUserList.end_date}" pattern="yyyy-MM-dd"/>
																</c:set>
																<tr id="row-${index}" onclick='clickListEvent(this, "filterUserIdx")' onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);">	
																	<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="filterUserIdx" value="<c:out value="${filterUserList.idx}" />">
																	<td><c:out value="${index}" /></td>
																	<td><c:out value="${filterUserList.user}" /></td>
																	<td><fmt:formatDate value="${filterUserList.start_date}" pattern="yyyy-MM-dd" /></td>
																	<td class="${endYmd lt todayYmd ? 'colorTdGray' : ''}">
																		<fmt:formatDate value="${filterUserList.end_date}" pattern="yyyy-MM-dd" />
																	</td>
																	<td><c:out value="${filterUserList.ins_date}" /></td>
																</tr>
																<c:set var="index" value="${index+1}"/>
															</c:forEach>
														</c:otherwise>
													</c:choose>
												</tbody>
											</table>
										</div>
			                        </div>
		                   		</div>
		                   </div>
		              </div>
		         </section>
			</div>
			<!-- 1. filter user 관리 : 등록/수정 Modal -->
			<div class="modal fade" id="filterUserModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.TX210} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX210} </span>
			        		<input class="form-control modalInput" type="text" id="modalUser" name="modalUser" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX211}</span>
			        		<input type="text" class="form-control modalInput" name="modalStartDate" readonly="readonly"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX212}</span>
			        		<input type="text" class="form-control modalInput" name="modalEndDate"  readonly="readonly"/>
			        	</li>
			        	<li>
			        		<p class="modalWarnText" style="display: none;">* ${msgs.TX030}<span></span></p>
			        		<input class="form-control modalInput" type="hidden" id="modalfilterUserfIdx" name="modalfilterUserfIdx" />
			        	</li>
			        	<%-- <li>
			        		<span class="madalSub">* ${msgs.TX123}</span>
			        		<label class="switch modalInput">
									<input class="switch-input" type="checkbox" id="modalBlocked" name="modalBlocked" checked="checked"/>
									<span class="switch-label"></span> 
									<span class="switch-handle"></span> 
							</label>			
			        	</li> --%>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalFilterUserRegistBtn">${msgs.TX008}</button>
			      </div>
			    </div>
			  </div>
			</div>
		</div>
	</body>
</html>