<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/protocol/protocol_detail.js"></script>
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
				<form id="protocolDetailForm" action="protocolDetail" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN003}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN048}</span></a></li>
						</ol>
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN048}</h3>
						</div>
						<div class="excelDiv tabDiv">
							<span id="protocolSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX011}"></span>
							<input type="hidden" id="syncTag" name="syncTag" value="${syncTag}"/>
						</div>
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv2">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>${msgs.TX107}</th>
											    <td>
											    	<select id="selectL4Protocol" name="selectL4Protocol" class="form-control form-control11 l4Selectbox">
													  <option value="">${msgs.TX036}</option>
													  	<c:forEach var="l4Options" items="${protocolDetailListInfo.l4ProtocolCodeList}" varStatus="l4Opt" >
													  		<option value="<c:out value="${l4Options.msg_code}" />" <c:if test="${l4Options.msg_code == protocolDetailListInfo.selectL4Protocol}">selected</c:if>><c:out value="${l4Options.msg_code}" /></option>
									        			</c:forEach>
													</select>
												</td>
												<td>
													<select id="selectL7Protocol" name="selectL7Protocol" class="form-control form-control12 l7Selectbox">
													  <option value="">${msgs.TX036}</option>
													  <c:forEach var="l7Options" items="${protocolDetailListInfo.l7ProtocolCodeList}" varStatus="l7Opt" >
													  		<option value="<c:out value="${l7Options.msg_code}" />" <c:if test="${l7Options.msg_code == protocolDetailListInfo.selectL7Protocol}">selected</c:if>><c:out value="${l7Options.msg_code}" /></option>
									        			</c:forEach>
													</select>
										    	</td>
											    <th>${msgs.TX040}</th>
											    <td>
											    	<select id="selectProtocolVer" name="selectProtocolVer" class="form-control">
														<option value="-1">${msgs.TX041}</option>
													    <c:forEach var="protocolVersions" items="${protocolDetailListInfo.protocolVerList}" varStatus="protocolVerOpt" >
													  		<option value="${protocolVersions.version_idx}" <c:if test="${protocolDetailListInfo.selectProtocolVer == protocolVersions.version_idx}">selected</c:if>>${protocolVersions.version}</option>
									        			</c:forEach>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
									<input type="hidden" id="selectTabIdx" name="selectTabIdx" value="${protocolDetailListInfo.selectTabIdx}" />
	                       		</div>
	                       		<div>
	                       			<c:if test="${protocolDetailListInfo.selectProtocolVer > 0}">
		                       			<div class="tab-container">
										    <span class="nav-btn" id="prevBtn">&lt;</span>
										    <div class="tabs" id="tabWrapper">
										        <c:forEach var="tab" items="${protocolDetailListInfo.commonOptionList}">
										            <div class="tab" data-url="${tab.note}">${tab.kor}</div>
										        </c:forEach>
										        <c:forEach var="tab" items="${protocolDetailListInfo.detailOptionList}">
										            <div class="tab" data-url="${tab.note}">${tab.kor}</div>
										        </c:forEach>
										    </div>
										    <span class="nav-btn" id="nextBtn">&gt;</span>
										</div>
									</c:if>
									<div class="bodyContent">
									</div>
	                       		</div>
			                </div>
			          	</div>
					</section>
				</form>
			</div>
			<%@include file="/WEB-INF/includes/modal.jsp"%>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>