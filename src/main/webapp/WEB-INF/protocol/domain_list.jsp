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
				<div class="box-body-inner <c:if test="${domainListInfo.urlUsed > 0}">box-body-inner-left</c:if>">
					<div class="content">
		            	<input type="hidden" id="selectProtocolVer"  name="version_idx" value="${domainListInfo.version_idx}" />
		            	<div class="tableDiv3">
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
                    	<div class="mt-15">
							<div class="btnDiv">
			               		<span id="domainRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX008}"></span>
					       		<span id="domainModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX009}"></span>
					       		<span id="domainDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX010}"></span>
			         		</div>
				         	<div class="listBox">
				         		<div class="page_count2">
									<div class="total_box2">${msgs.TX033} <c:out value="${domainListInfo.domainCount}" /></div>
								</div>
					         	<div class="tableSubDiv20">
					         		<table class="table-bordered tableList" id="domainTable">
					         			<colgroup>
						         			<col width="1%"/>
						         			<col width="8%"/>
						         			<col width="20%"/>
						         			<col width="20%"/>
						         			<col width="%"/>
						         			<col width="15%"/>
						         		</colgroup>
					         			<thead>
					         				<tr id="tableTopTitle" class="topTitle3">
												<th colspan="10%">${msgs.TX038}</th>
											</tr>
											<tr class="subTitle4">
												<th width="1%">&nbsp;</th>
												<th width="8%">${msgs.TX042}</th>
												<th width="20%">${msgs.DI009}</th>
												<th width="20%">${msgs.TX131}</th>
												<th width="%">${msgs.TX038}</th>
												<th width="15%">${msgs.TX123}</th>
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
													<c:set var="index" value="1"/>
					         						<c:forEach var="domainList" items="${domainListInfo.domainList}" varStatus="domain">
					         							<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectDomainIdx")'
					         								style=" <c:if test="${domainListInfo.selectDomainIdx eq domainList.idx}">background-color:#F0F0D0</c:if>">	
					         							<td class="hiddenRadio"><input type="radio" class="hiddenRadio" name="selectDomainIdx" value="${domainList.idx}" <c:if test="${domainListInfo.selectDomainIdx eq domainList.idx}">checked</c:if>></td>
					         							<td><c:out value="${index}" /></td>
					         							<td class="<c:out value="${domainList.division}" />"><c:out value="${domainList.divisionText}" /></td>
					         							<td class="<c:out value="${domainList.verifie_type}" />"><c:out value="${domainList.verifieText}" /></td>
					         							<td><c:out value="${domainList.domain}" /></td>
					         							<td class="<c:out value="${domainList.blocked}" />">
						         							<c:choose>
						         								<c:when test="${domainList.blocked eq 1}">${msgs.TX125}</c:when>
						         								<c:when test="${domainList.blocked eq 2}">${msgs.TX126}</c:when>
						         							</c:choose>
					         							</td>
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
				<c:if test="${domainListInfo.urlUsed > 0}">
				<div class="box-body-inner box-body-inner-right">
					<div class="content">
		            	<div class="tableDiv3">
                       		<table class="table">
								<tbody>
									<tr>
										<th>${msgs.TX140}</th>
										<td>
											<input class="form-control" type="text" id="selectUri" name="selectUri" value="${domainListInfo.selectUri}" />
										</td>
										<td><span class="warningText">* ${msgs.TX038}${msgs.DI024}</span></td>
									</tr>
								</tbody>
							</table>
                    	</div>
                    	<div class="mt-15">
							<div class="btnDiv">
			               		<span id="uriRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX008}"></span>
					       		<span id="uriModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX009}"></span>
					       		<span id="uriDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX010}"></span>
			         		</div>
				         	<div class="listBox">
				         		<div class="page_count2">
									<div class="total_box2">${msgs.TX033} <c:out value="${domainListInfo.uriCount}" /></div>
								</div>
					         	<div class="tableSubDiv20">
					         		<table class="table-bordered tableList" id="uriTable">
					         			<colgroup>
						         			<col width="1%"/>
						         			<col width="8%"/>
						         			<col width="20%"/>
						         			<col width="%"/>
						         			<col width="15%"/>
						         		</colgroup>
					         			<thead>
					         				<tr id="tableTopTitle" class="topTitle3">
												<th colspan="10%">${msgs.TX140}</th>
											</tr>
											<tr class="subTitle4">
												<th width="1%">&nbsp;</th>
												<th width="8%">${msgs.TX112}</th>
												<th width="20%">${msgs.TX131}</th>
												<th width="%">${msgs.TX140}</th>
												<th width="15%">${msgs.TX123}</th>
											</tr>
					         			</thead>
					         			<tbody>
					         				<c:choose>
					         					<c:when test="${domainListInfo.uriCount eq 0}">
					         						<tr>
														<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
													</tr>
					         					</c:when>
					         					<c:otherwise>
					         						<c:forEach var="uriList" items="${domainListInfo.uriList}" varStatus="uri">
					         							<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectUriIdx")'>	
					         							<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectUriIdx" value="${uriList.idx}"></td>
					         							<td><c:out value="${uriList.idx}" /></td>
					         							<td class="<c:out value="${uriList.verifie_type}" />"><c:out value="${uriList.verifieText}" /></td>
					         							<td><c:out value="${uriList.uri}" /></td>
					         							<td class="<c:out value="${uriList.blocked}" />">
					         							<c:choose>
					         								<c:when test="${uriList.blocked eq 1}">${msgs.TX125}</c:when>
					         								<c:when test="${uriList.blocked eq 2}">${msgs.TX126}</c:when>
					         							</c:choose>
					         							</td>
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
				</c:if>
			</section>
		</div>
		
		<!-- 도메인 등록/수정 Modal -->
		<div class="modal fade" id="domainRegistModal" role="dialog" data-keyboard="false" data-backdrop="static">
			<div class="modal-dialog modal-domain-dialog">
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
			        			<select class="form-control modalInput" id="modalDivision" name="modalDivision">
				        			<option value="">${msgs.TX041}</option>
			        				<c:forEach var="options" items="${domainListInfo.divisionOptions}" varStatus="CodeVO" >
								  		<option value="${options.key_code}">${options.kor}</option>
				        			</c:forEach>
			        			</select>
							</li>
							<li>
								<span class="madalSub domainSub">* ${msgs.TX131}</span>		        	
			        			<select class="form-control modalInput" id="modalVerifieType" name="modalVerifieType">
				        			<option value="">${msgs.TX041}</option>
			        				<c:forEach var="options" items="${domainListInfo.verifieTypeOptions}" varStatus="CodeVO" >
								  		<option value="${options.key_code}">${options.kor}</option>
				        			</c:forEach>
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
						<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalDomainIdx" name="modalDomainIdx" />
					</div>
					<div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
				        <button type="button" class="btn btn-default" id="modalDomainRegistBtn">${msgs.TX008}</button>
			      	</div>	
				</div>
			</div>
		</div>
		<!-- URI 등록/수정 Modal -->
		<div class="modal fade" id="uriRegistModal" role="dialog" data-keyboard="false" data-backdrop="static">
			<div class="modal-dialog modal-domain-dialog">
				<div class="modal-content">
					<div class="modal-header">
						<button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title"></h4>
				        <hr class="modal-hr"/>
					</div>
					<div class="modal-body">
						<ul>
							<li>
								<span class="madalSub domainSub">* ${msgs.TX131}</span>		        	
			        			<select class="form-control modalInput" id="modalUriVerifieType">
				        			<option value="">${msgs.TX041}</option>
			        				<c:forEach var="options" items="${domainListInfo.verifieTypeOptions}" varStatus="CodeVO" >
								  		<option value="${options.key_code}">${options.kor}</option>
				        			</c:forEach>
			        			</select>
							</li>
							<li>
								<span class="madalSub domainSub">* ${msgs.TX140}</span>
			        			<input class="form-control modalInput" type="text" id="modalUri" name="modalUri" />
							</li>
							<li>
								<span class="madalSub domainSub">* ${msgs.TX123}</span>
			        			<label class="switch modalInput">
									<input class="switch-input" type="checkbox" id="modalUriBlocked" name="modalUriBlocked" checked="checked"/>
									<span class="switch-label"></span> 
									<span class="switch-handle"></span> 
								</label>
							</li>
						</ul>
						<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
					</div>
					<div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
				        <button type="button" class="btn btn-default" id="modalUriRegistBtn">${msgs.TX008}</button>
			      	</div>	
				</div>
			</div>
		</div>
	</div><!-- end -->
</body>
</html>