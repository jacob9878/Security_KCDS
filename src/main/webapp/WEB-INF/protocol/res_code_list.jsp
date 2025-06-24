<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<script src="/js/protocol/res_code.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<div class="content-wrapper2">
					<input type="hidden" id="version_idx" name="version_idx" value="${resCodeListInfo.version_idx}"/>
					<section class="content">
						<div class="box-body-inner">    
		                	<div class="content">
			                   <div class="mt-20">
			                   		<div class="btnDiv">
					               		<span id="resCodeModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="buttom" title="${msgs.TX009}"></span>
			                      	</div>
			                     	<div class="listBox">
			                          <div class="page_count2">
										<div class="total_box2">${msgs.TX033} <c:out value="${resCodeListInfo.count}" /></div>
									  </div>
			                          <div class="tableSubDiv20">
										<table class="table-bordered tableList" id="resCodeTable">
											<colgroup>
												<col width="1%" />
												<col width="2%" />
												<col width="%" />
												<col width="20%" />
												<col width="20%" />					
											</colgroup>
											<thead>
												<tr id="tableTopTitle" class="topTitle3">
													  <th colspan="5">${msgs.TX145}</th>
												</tr>
												<tr class="subTitle4">
													  <th width="1%">&nbsp;</th>
													  <th width="2%">${msgs.TX042}</th>
													  <th width="%">${msgs.TX145}</th>
													  <th width="20%">${msgs.TX123}</th>
													  <th width="20%">${msgs.TX020}</th>
												</tr>
											</thead>
											<tbody>
												<c:choose>
														<c:when test="${resCodeListInfo.count eq 0 }">
															<tr>
																<td colspan="5" class="nosearch_row">${msgs.TX022}</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:set var="index" value="1"/>
															<c:forEach var="resCodeList" items="${resCodeListInfo.resCodeList}" varStatus="resCode" > 
																<tr id="row-${index}" onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);">	
																	<td>
																		<input type="hidden" name="resCodeIdx" value="<c:out value="${resCodeList.idx}" />">
																	</td>
																	<td><c:out value="${index}" /></td>
																	<td><c:out value="${resCodeList.msg_code}" /></td>
																	<c:choose>
								         								<c:when test="${resCodeList.blocked eq 2}"><td class="colorTdGray">${msgs.TX126}</td></c:when>
								         								<c:otherwise><td>${msgs.TX125}</td></c:otherwise>
								         							</c:choose>
																	<td><c:out value="${resCodeList.ins_date}" /></td>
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
			<div class="modal fade" id="resCodeModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title"></h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
							<span class="madalSub">* ${msgs.TX145}</span>
							<div class='modalOptionsDiv'>
								<label>
		        					<input type='checkbox' id='codeAllOptions' value='-1'>${msgs.TX036} 
		        				</label>
			        			<c:forEach var="options" items="${resCodeListInfo.resCodeList}" varStatus="CodeList" >
			        				<label>
			        				<input type='checkbox' name='codeOptions' value='${options.key_code}' class="<c:if test="${options.blocked eq 1}">isChecked</c:if>"<c:if test="${options.blocked eq 1}">checked</c:if>>
			        				${options.msg_code}
			        				</label>
			        			</c:forEach>
		        			</div>
						</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030}<span></span></p>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalResCodegistBtn">${msgs.TX009}</button>
			      </div>
			    </div>
			  </div>
			</div>
		</div>
	</body>
</html>