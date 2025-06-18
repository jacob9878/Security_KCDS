<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<!DOCTYPE html>
<html>
<head>
	<%@include file="/WEB-INF/includes/common.jsp"%>
	<script src="/js/protocol/domain.js"></script>
	<meta charset="UTF-8">
</head>
<body>
	<div class="wrapper">
		<div class="content-wrapper2">
			<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
			
			<section class="content">
				<div class="box-body-inner">
					<div class="content">
						<div class="mt-10 div_left">
							<!-- domain 관리 : start of div class="mt-10" -->
			            	<input type="hidden" id="selectHttpProtocolVer"  name="version_idx" value="${domainListInfo.version_idx}" />
			            	<div class="tableDiv">
	                       		<table class="table">
									<tbody>
										<tr>
											<th>${msgs.TX038}</th>
											<td>
												<input class="form-control" type="text" id="selectDomain" name="selectDomain" value="${domainListInfo.selectDomain}" />
											</td>
										</tr>
									</tbody>
								</table>
	                    	</div>
	                    	<div class="div_left_top">  
								<div class="btnDiv" style="top: 80px;">
				               		<span id="domainRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX008}"></span>
						       		<span id="domainModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX009}"></span>
						       		<span id="domainDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX010}"></span>
				         		</div>
				        	</div>
				         
				        	 <!-- start of domainList -->
				         	<div class="rightToplistBox">
					         	<div class="tableSubDiv6" style="margin-top: 130px;">
					         		<table class="table-bordered tableList" id="domainTable">
					         			<colgroup>
						         			<col width="1%"/>
						         			<col width="9%"/>
						         			<col width="5%"/>
						         			<col width="5%"/>
						         			<col width="15%"/>
						         			<col width="5%"/>
						         		</colgroup>
					         			<thead>
					         				<tr id="tableTopTitle" class="topTitle">
												<th colspan="10%">${msgs.TX038}</th>
											</tr>
											<tr class="subTitle">
												<th width="1%">&nbsp;</th>
												<th width="9%">${msgs.TX112}</th>
												<th width="5%">${msgs.TX114}</th>
												<th width="5%">${msgs.TX131}</th>
												<th width="15%">${msgs.TX038}</th>
												<th width="5%">${msgs.TX123}</th>
											</tr>
					         			</thead>
					         			<tbody>
					         				<c:choose>
					         					<c:when test="${domainListInfo.domainCount eq 0}">
					         						<tr>
														<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
													</tr>
					         					</c:when>
					         					<c:otherwise>
					         						<c:forEach var="domainList" items="${domainListInfo.domainList}" varStatus="domain">
					         							<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectDomainIdx")'>	
					         							<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectCvipFrameIdx" value="${domainList.idx}" checked></td>
					         							<td><c:out value="${domainList.idx}" /></td>
					         							<c:choose>
						         							<c:when test="${domainList.verifie_type eq 1 }">
						         								<td>${msgs.TX038}</td>
						         							</c:when>
						         							<c:when test="${domainList.verifie_type eq 2 }">
						         								<td>${msgs.TX132}</td>
						         							</c:when>
						         							<c:when test="${domainList.verifie_type eq 3 }">
						         								<td>${msgs.TX034}</td>
						         							</c:when>
						         							<c:when test="${domainList.verifie_type eq 4 }">
						         								<td>${msgs.TX133}</td>
						         							</c:when>
					         							</c:choose>
					         							<td><c:out value="${domainList.domain}" /></td>
					         							
					         							<c:choose>
					         								<c:when test="${domainList.blocked eq 1}">
					         									<td>${msgs.TX126}</td>
					         								</c:when>
					         								<c:when test="${domainList.blocked eq 2}">
					         									<td>${msgs.TX127}</td>
					         								</c:when>
					         							</c:choose>
					         						</c:forEach>
					         					</c:otherwise>
					         				</c:choose>
					         			</tbody>
					         		</table>
					     	 	</div>
					     	</div>
						</div>
						<div class="mt-10 div_right" style="height: 88%">
						</div>
					</div>    
				</div>
			</section>
		</div>
		<!-- 도메인 등록/수정 Modal -->
		<div class="modal fade" id="domainRegistModal" role="dialog" data-keyboard="false" data-backdrop="static">
			<div class="modal-dialog modal-domain-dialog">
				<div class="modal-content">
					<div class="modal-header">
						<button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title">domain 등록</h4>
				        <hr class="modal-hr"/>
					</div>
					<div class="modal-body">
						<ul>
							<li>
								<span class="madalSub domainSub">* ${msgs.TX114}</span>		        			
			        			<select class="form-control modalInput" id="modalDivision" name="modalDivision">
				        			<option value="">선택</option>
								  	<option value="1">${msgs.TX038}</option>
								  	<option value="2">${msgs.TX132}</option>
								  	<option value="3">${msgs.TX034}</option>
								  	<option value="4">${msgs.TX133}</option>
			        			</select>
							</li>
							<li>
								<span class="madalSub domainSub">* ${msgs.TX131}</span>		        	
			        			<select class="form-control modalInput" id="modalVerifieType" name="modalVerifieType">
				        			<option value="">선택</option>
								  	<option value="1">${msgs.TX038}</option>
								  	<option value="2">${msgs.TX132}</option>
								  	<option value="3">${msgs.TX034}</option>
								  	<option value="4">${msgs.TX133}</option>
			        			</select>
							</li>
							<li>
								<span class="madalSub domainSub">* ${msgs.TX038}</span>
			        			<input class="form-control modalInput" type="text" id="modalDomain" name="modalDomain" />
							</li>
							<li>
								<span class="madalSub domainSub">* ${msgs.TX123}</span>
			        			<label class="switch modalInput">
									<input class="switch-input" type="checkbox" id="modalBlocked" name="modalBlocked" checked="checked"/>
									<span class="switch-label"></span> 
									<span class="switch-handle"></span> 
								</label>
							</li>
						</ul>
						<p class="modalDomainWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalDomainIdx" name="modalDomainIdx" />
					</div>
					<div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				        <button type="button" class="btn btn-default" id="modalDomainRegistBtn" data-dismiss="modal" onclick="modalDomainRegistBtn()">등록</button>
			      	</div>	
				</div>
			</div>
		</div>
		
	</div>

</body>
</html>