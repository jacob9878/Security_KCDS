<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<script src="/js/protocol/block_word.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<div class="content-wrapper2">
					<input type="hidden" id="version_idx" name="version_idx" value="${blockWordListInfo.version_idx}"/>
					<section class="content">
						<div class="box-body-inner">    
		                	<div class="content">
			                   <div class="tableDiv3">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.TX143}</th>
											    <td>
											    	<input class="form-control" type="text" id="selectBlockWord" name="selectBlockWord" value="${blockWordListInfo.selectBlockWord}" />
											    </td>
											</tr>
										</tbody>
									</table>
	                       		</div>
			                   <div class="mt-15">
			                   		<div class="btnDiv">
			                       		<span id="blockWordRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
					               		<span id="blockWordModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
					              		<span id="blockWordDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
			                      	</div>
			                            	
			                     	<div class="listBox">
			                          <div class="page_count2">
										<div class="total_box2">${msgs.TX033} <c:out value="${blockWordListInfo.count}" /></div>
									  </div>
			                          <div class="tableSubDiv20">
										<table class="table-bordered tableList" id="blockWordTable">
											<colgroup>
												<col width="1%" />
												<col width="2%" />
												<col width="16%" />
												<col width="%" />
												<col width="10%" />					
											</colgroup>
											<thead>
												<tr id="tableTopTitle" class="topTitle3">
													  <th colspan="5">${msgs.TX143}</th>
												</tr>
												<tr class="subTitle4">
													  <th width="1%">&nbsp;</th>
													  <th width="2%">${msgs.TX042}</th>
													  <th width="16%">${msgs.DI009}</th>
													  <th width="%">${msgs.TX143}</th>
													  <th width="10%">${msgs.TX020}</th>
												</tr>
											</thead>
											<tbody>
												<c:choose>
														<c:when test="${blockWordListInfo.count eq 0 }">
															<tr>
																<td colspan="5" class="nosearch_row">${msgs.TX022}</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:set var="index" value="1"/>
															<c:forEach var="blockWordList" items="${blockWordListInfo.blockWordList}" varStatus="blockWord" > 
																<tr id="row-${index}" onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectBlockWordIdx")'>	
																	<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectBlockWordIdx" value="${blockWordList.idx}"></td>
																	<td><c:out value="${index}" /></td>
																	<td class="<c:out value="${blockWordList.division}"/>"><c:out value="${blockWordList.divisionText}" /></td>
																	<td><c:out value="${blockWordList.word}" /></td>
																	<td><c:out value="${blockWordList.ins_date}" /></td>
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
			<div class="modal fade" id="blockWordModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
							<span class="madalSub domainSub">* ${msgs.DI009}</span>		        	
		        			<select class="form-control modalInput" id="modalBlockWordDivision">
			        			<%-- <option value="">${msgs.TX041}</option> --%>
		        				<c:forEach var="options" items="${blockWordListInfo.divisionOptions}" varStatus="CodeVO" >
							  		<option value="${options.key_code}">${options.kor}</option>
			        			</c:forEach>
		        			</select>
						</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX143}</span>
			        		<input class="form-control modalInput" type="text" id="modalBlockWord" name="modalBlockWord" />
			        	</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030}<span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modalKmtfIdx" name="modalKmtfIdx" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalBlockWordRegistBtn">${msgs.TX008}</button>
			      </div>
			    </div>
			  </div>
			</div>
		</div>
	</body>
</html>