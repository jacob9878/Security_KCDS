<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/system/service_data_mgmt.js"></script>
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
				<form id="ServiceDataMgmtForm" action="serviceDataMgmt" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${serviceDataMgmtListInfo.page}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN001}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN036}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN036}</h3>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>${msgs.DI009}</th>
											    <td>
													<select id="selectServiceDataMgmtType" name="selectServiceDataMgmtType" class="form-control">
														<option value="0">${msgs.TX036}</option>
														<option value="1" <c:if test="${serviceDataMgmtListInfo.selectServiceDataMgmtType eq 1}">selected</c:if>>${msgs.MN034}</option>
														<option value="2" <c:if test="${serviceDataMgmtListInfo.selectServiceDataMgmtType eq 2}">selected</c:if>>${msgs.MN035}</option>
													</select>
											    </td>
											    <th>${msgs.TX038}</th>
											    <td>
													<select id="selectServiceDataMgmtDomain" name="selectServiceDataMgmtDomain" class="form-control">
														<option value="0">${msgs.TX036}</option>
														<option value="1" <c:if test="${serviceDataMgmtListInfo.selectServiceDataMgmtDomain eq 1}">selected</c:if>>${msgs.TX225}</option>
														<option value="2" <c:if test="${serviceDataMgmtListInfo.selectServiceDataMgmtDomain eq 2}">selected</c:if>>${msgs.TX226}</option>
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
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box serviceDataMgmt_total">${msgs.TX033} <c:out value="${serviceDataMgmtListInfo.count}" /></div>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="4%" />
													<col width="15%" />
													<col width="15%" />
													<col width="30%" />
													<col/>
												</colgroup>
												<thead>
											          <tr class="title">
											            <th width="4%">${msgs.TX042}</th>
											            <th width="15%">${msgs.DI009}</th>
											            <th width="15%">${msgs.TX038}</th>
											            <th width="30%">${msgs.TX254}</th>
											            <th>${msgs.TX255}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${serviceDataMgmtListInfo.count eq 0 }">
														<tr>
															<td colspan="5" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((serviceDataMgmtListInfo.page - 1) * serviceDataMgmtListInfo.listCount)}"/>
														<c:forEach var="serviceDataMgmt" items="${serviceDataMgmtListInfo.serviceDataMgmtList}" varStatus="log" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<c:if test="${serviceDataMgmt.service_domain eq msgs.TX225 && serviceDataMgmt.service_server eq msgs.MN034}">
																	<td class="colorTd1"><c:out value="${serviceDataMgmt.service_server}" /></td>
																</c:if>
																<c:if test="${serviceDataMgmt.service_domain eq msgs.TX225 && serviceDataMgmt.service_server eq msgs.MN035}">
																	<td class="colorTd2"><c:out value="${serviceDataMgmt.service_server}" /></td>
																</c:if>
																<c:if test="${serviceDataMgmt.service_domain eq msgs.TX226 && serviceDataMgmt.service_server eq msgs.MN034}">
																	<td class="colorTd3"><c:out value="${serviceDataMgmt.service_server}" /></td>
																</c:if>
																<c:if test="${serviceDataMgmt.service_domain eq msgs.TX226 && serviceDataMgmt.service_server eq msgs.MN035}">
																	<td class="colorTd4"><c:out value="${serviceDataMgmt.service_server}" /></td>
																</c:if>
																<td><c:out value="${fn:substring(serviceDataMgmt.service_domain,0,1)}" /></td>
																<td><c:out value="${serviceDataMgmt.service_name}" /></td>
																<td><c:out value="${serviceDataMgmt.service_info}" /></td>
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
				</form>
			</div>
			
			<%@ include file="/WEB-INF/includes/footer.jsp" %>
		</div>
	</body>
</html>