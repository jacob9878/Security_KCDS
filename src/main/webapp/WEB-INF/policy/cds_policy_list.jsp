<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>


<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/policy/cds_policy.js"></script>
		<script src="/js/policy/proxy.js"></script>
		<script src="/js/policy/ipmac.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="policy"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper">
				<section class="content-header">
					<ol>
						<li><a href="#"><img src="/img/icon-home.png"/></a></li>
					    <li><a href="#"><span>/ 정책 설정</span></a></li>
					    <li><a href="#"><span>/ 범용보안통제서버</span></a></li>
					</ol>
				</section>
				
				<section class="content">
					<ul class="nav menu-tab">
					  <li class="nav-item active">
					    <a class="nav-link active" data-toggle="tab" href="#cdspolicy">정책 관리</a>
					  </li>
					  <li class="nav-item">
					    <a class="nav-link" data-toggle="tab" href="#cdsproxy">Proxy 관리</a>
					  </li>
					  <li class="nav-item">
					    <a class="nav-link" data-toggle="tab" href="#cdsipmac">IP·MAC 관리</a>
					  </li>
					</ul>
					
					<div class="excelDiv">
						<span id="cdsPolicySynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
						<input type="hidden" id="tabId" name="tabId"/>
					</div>
					
					<div class="box-body tab-pane fade show active in" id="cdspolicy">
						<form id="cdsPolicyForm" commandName="cdsPolicyInfo" action="cdsPolicy" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="page" name="page" value="${cdsPolicyListInfo.page}"/>
							<input type="hidden" id="errCode" name="errCode" value="${cdsPolicyListInfo.errCode}"/>
					
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>접속 방향</th>
											    <td>
													<select id="selectCdsPolicyAllow" name="selectCdsPolicyAllow" class="form-control">
														<option value="0">전체</option>
													  	<option value="1" <c:if test="${cdsPolicyListInfo.selectCdsPolicyAllow eq 1}">selected</c:if>>H->N</option>
													  	<option value="2" <c:if test="${cdsPolicyListInfo.selectCdsPolicyAllow eq 2}">selected</c:if>>N->H</option>
													</select>
											    </td>
											    <th>정책명</th>
											    <td><input class="form-control" type="text" id="selectCdsPolicyName" name="selectCdsPolicyName" value="${cdsPolicyListInfo.selectCdsPolicyName}" ></td>
											    <th>출발지 IP</th>
											    <td><input class="form-control" type="text" id="selectCdsPolicySrcIp" name="selectCdsPolicySrcIp" value="${cdsPolicyListInfo.selectCdsPolicySrcIp}"/></td>
											    <th>목적지 IP</th>
											    <td><input class="form-control" type="text" id="selectCdsPolicyDestIp" name="selectCdsPolicyDestIp" value="${cdsPolicyListInfo.selectCdsPolicyDestIp}" /></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="cdsPolicyRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
		                				<!-- <span id="policyCopyBtn" class="copyBtn"></span> -->
			                            <span id="cdsPolicyModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="cdsPolicyDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
			                           
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${cdsPolicyListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${cdsPolicyListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${cdsPolicyListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${cdsPolicyListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${cdsPolicyListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${cdsPolicyListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="6%" />
													<col width="10%" />
													<col width="4%" />
													<col width="6%" />
													<col width="6%" />
													<col width="12%" />
													<col width="6%" />
													<col width="8%" />
													<col width="6%" />
													<col width="12%" />
													<col width="8%" />
													<col width="6%" />
													<col width="6%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="6%">접속 방향</th>
											            <th width="10%">정책명</th>
											            <th width="4%">사용여부</th>
											            <th width="6%">권한</th>
											            <th width="6">출발지<br/>프로토콜</th>
											            <th width="12%">출발지 IP</th>
											            <th width="6%">출발지 옵션</th>
											            <th width="8%">중계 PORT</th>
											            <th width="6%">목적지<br/>프로토콜</th>
											            <th width="12%">목적지 IP</th>
											            <th width="8%">목적지<br/>PORT</th>
											            <th width="6%">목적지 옵션</th>
											            <th width="6%">로그 Mask</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${cdsPolicyListInfo.count eq 0 }">
														<tr>
															<td colspan="15" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((cdsPolicyListInfo.page - 1) * cdsPolicyListInfo.listCount)}"/>
														<c:forEach var="cdsPolicyList" items="${cdsPolicyListInfo.cdsPolicyList}" varStatus="policy" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectCdsPolicyIdx")'>	
																<td class="hiddenRadio"><input type=radio id="selectCdsPolicyIdx" class="hiddenRadio" name="selectCdsPolicyIdx" value="${cdsPolicyList.idx}"></td>
																<td><c:out value="${index}" /></td>
																<c:if test="${cdsPolicyList.connection_dir eq '1'}">
																	<td class="colorTd">H->N</td>
																</c:if>
																<c:if test="${cdsPolicyList.connection_dir eq '2'}">
																	<td>N->H</td>
																</c:if>
																<td><c:out value="${cdsPolicyList.label}" /></td>
																<c:if test="${cdsPolicyList.enabled eq '0'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${cdsPolicyList.enabled eq '1'}">
																	<td>사용</td>
																</c:if>
																<c:choose>
																	<c:when test="${cdsPolicyList.permission eq '3'}">
																		<td>송수신</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.permission eq '2'}">
																		<td>수신</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.permission eq '1'}">
																		<td>송신</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.permission eq '0'}">
																		<td>권한없음</td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${cdsPolicyList.permission}" /></td>
																	</c:otherwise>
																</c:choose>
																<c:forEach var="srcProtocolList" items="${cdsPolicyListInfo.srcProtocolList}" varStatus="srcProtocol" >
																	<c:if test="${cdsPolicyList.src_protocol eq srcProtocolList.key_code}">
																		<td><c:out value="${srcProtocolList.msg_code}" /></td>
																	</c:if>
																</c:forEach>
																<td><c:out value="${cdsPolicyList.src_ip}" /></td>
																<c:choose>
																	<c:when test="${cdsPolicyList.src_options eq 0}">
																		<td>없음</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 3}">
																		<td>MAC검증<br/>악성코드검사</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 5}">
																		<td>MAC검증<br/>KCDS헤더</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 6}">
																		<td>악성코드검사<br/>KCDS헤더</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 7}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS 헤더</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 9}">
																		<td>MAC검증<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 10}">
																		<td>악성코드검사<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 11}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 12}">
																		<td>KCDS헤더<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 13}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 14}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 15}">
																		<td>MAC검증<br/>악성코드검사<br/><br/>KCDS헤더<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 17}">
																		<td>MAC검증<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 18}">
																		<td>악성코드검사<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 19}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 20}">
																		<td>KCDS헤더<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 21}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 22}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 23}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 24}">
																		<td>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 25}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 26}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 27}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 28}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 29}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 30}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 31}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33}">
																		<td>MAC검증<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 34}">
																		<td>악성코드검사<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 35}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 36}">
																		<td>KCDS 헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 37}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 38}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 39}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS 헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 40}">
																		<td>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 41}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 42}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 43}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 44}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 45}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 46}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 47}">
																		<td>MAC검증<br/>악성코드검사<br/><br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 48}">
																		<td>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 49}">
																		<td>MAC검증<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 50}">
																		<td>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 51}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 52}">
																		<td>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 53}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 54}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 55}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 56}">
																		<td>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 57}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 58}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 59}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 60}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 61}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 62}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 63}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 257}">
																		<td>MAC검증<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 258}">
																		<td>악성코드검사<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 259}">
																		<td>MAC검증<br/>악성코드검사<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 260}">
																		<td>KCDS헤더<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 261}">
																		<td>MAC검증<br/>KCDS헤더<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 262}">
																		<td>악성코드검사<br/>KCDS헤더<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 263}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS 헤더<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 264}">
																		<td>Labeling<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 265}">
																		<td>MAC검증<br/>Labeling<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 266}">
																		<td>악성코드검사<br/>Labeling<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 267}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 268}">
																		<td>KCDS헤더<br/>Labeling<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 269}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 270}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 271}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 272}">
																		<td>(D)TLS<br/>L7검출/td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 273}">
																		<td>MAC검증<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 274}">
																		<td>악성코드검사<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 275}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 276}">
																		<td>KCDS헤더<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 277}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 278}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 279}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 280}">
																		<td>Labeling<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 281}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 282}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 283}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 284}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 285}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 286}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 287}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 288}">
																		<td>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 289}">
																		<td>MAC검증<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 290}">
																		<td>악성코드검사<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 291}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 292}">
																		<td>KCDS 헤더<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 293}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 294}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 295}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS 헤더<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 296}">
																		<td>Labeling<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 297}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 298}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 299}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 300}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 301}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 302}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 303}">
																		<td>MAC검증<br/>악성코드검사<br/><br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 304}">
																		<td>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 305}">
																		<td>MAC검증<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 306}">
																		<td>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 307}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 308}">
																		<td>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 309}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 310}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 311}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 312}">
																		<td>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 313}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 314}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 315}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 316}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 317}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 318}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 319}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32769}">
																		<td>MAC검증<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32770}">
																		<td>악성코드검사<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32771}">
																		<td>MAC검증<br/>악성코드검사<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32772}">
																		<td>KCDS헤더<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32773}">
																		<td>MAC검증<br/>KCDS헤더<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32774}">
																		<td>악성코드검사<br/>KCDS헤더<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32775}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS 헤더<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32776}">
																		<td>Labeling<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32777}">
																		<td>MAC검증<br/>Labeling<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32778}">
																		<td>악성코드검사<br/>Labeling<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32779}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32780}">
																		<td>KCDS헤더<br/>Labeling<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32781}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32782}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32783}">
																		<td>MAC검증<br/>악성코드검사<br/>>KCDS헤더<br/>Labeling<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32784}">
																		<td>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32785}">
																		<td>MAC검증<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32786}">
																		<td>악성코드검사<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32787}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32788}">
																		<td>KCDS헤더<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32789}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32790}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32791}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32792}">
																		<td>Labeling<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32793}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32794}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32795}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32796}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32797}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32798}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32799}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32800}">
																		<td>(D)TLS Legacy<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32801}">
																		<td>MAC검증<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32802}">
																		<td>악성코드검사<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32803}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32804}">
																		<td>KCDS 헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32805}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32806}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32807}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS 헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32808}">
																		<td>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32809}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32810}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32811}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32812}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32813}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32814}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32815}">
																		<td>MAC검증<br/>악성코드검사<br/><br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32816}">
																		<td>MAC검증<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32817}">
																		<td>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32818}">
																		<td>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32819}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32820}">
																		<td>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32821}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32822}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32823}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32824}">
																		<td>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32825}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32826}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32827}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32828}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32829}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32830}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 32831}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33024}">
																		<td>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33025}">
																		<td>MAC검증<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33026}">
																		<td>악성코드검사<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33027}">
																		<td>MAC검증<br/>악성코드검사<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33028}">
																		<td>KCDS헤더<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33029}">
																		<td>MAC검증<br/>KCDS헤더<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33030}">
																		<td>악성코드검사<br/>KCDS헤더<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33031}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS 헤더<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33032}">
																		<td>Labeling<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33033}">
																		<td>MAC검증<br/>Labeling<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33034}">
																		<td>악성코드검사<br/>Labeling<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33035}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33036}">
																		<td>KCDS헤더<br/>Labeling<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33037}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33038}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33039}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33040}">
																		<td>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33041}">
																		<td>MAC검증<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33042}">
																		<td>악성코드검사<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33043}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33044}">
																		<td>KCDS헤더<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33045}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33046}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33047}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33048}">
																		<td>Labeling<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33049}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33050}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33051}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33052}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33053}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33054}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33055}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33056}">
																		<td>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33057}">
																		<td>MAC검증<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33058}">
																		<td>악성코드검사<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33059}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33060}">
																		<td>KCDS 헤더<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33061}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33062}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33063}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS 헤더<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33064}">
																		<td>Labeling<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33065}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33066}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33067}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33068}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33069}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33070}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33071}">
																		<td>MAC검증<br/>악성코드검사<br/><br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33072}">
																		<td>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33073}">
																		<td>MAC검증<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33074}">
																		<td>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33075}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33076}">
																		<td>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33077}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33078}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33079}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33080}">
																		<td>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33081}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33082}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33083}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33084}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33085}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33086}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.src_options eq 33087}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>L7검출<br/>포트예외</td>
																	</c:when>
																	<c:otherwise>
																		<c:forEach var="srcOptionsList" items="${cdsPolicyListInfo.srcOptionsList}" varStatus="srcOptions" >
	                                                                           <c:if test="${cdsPolicyList.src_options eq srcOptionsList.key_code}">
	                                                                               <td><c:out value="${srcOptionsList.msg_code}" /></td>
	                                                                           </c:if>    
	                                                                       </c:forEach>
																	</c:otherwise>
																</c:choose>
																<td><c:out value="${cdsPolicyList.proxy_port}" /></td>
																<c:forEach var="dstProtocolList" items="${cdsPolicyListInfo.dstProtocolList}" varStatus="dstProtocol" >
																	<c:if test="${cdsPolicyList.dst_protocol eq dstProtocolList.key_code}">
																		<td><c:out value="${dstProtocolList.msg_code}" /></td>
																	</c:if>
																</c:forEach>
																<td><c:out value="${cdsPolicyList.dst_ip}" /></td>
																<td><c:out value="${cdsPolicyList.dst_port}" /></td>
																<c:choose>
																	<c:when test="${cdsPolicyList.dst_options eq 0}">
																		<td>없음</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 3}">
																		<td>MAC검증<br/>악성코드검사</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 5}">
																		<td>MAC검증<br/>KCDS헤더</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 6}">
																		<td>악성코드검사<br/>KCDS헤더</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 7}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 9}">
																		<td>MAC검증<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 10}">
																		<td>악성코드검사<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 11}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 12}">
																		<td>KCDS헤더<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 13}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 14}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 15}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 17}">
																		<td>MAC검증<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 18}">
																		<td>악성코드검사<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 19}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 20}">
																		<td>KCDS헤더<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 21}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 22}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 23}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 24}">
																		<td>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 25}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 26}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 27}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 28}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 29}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 30}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 31}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 33}">
																		<td>MAC검증<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 34}">
																		<td>악성코드검사<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 35}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 36}">
																		<td>KCDS헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 37}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 38}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 39}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 40}">
																		<td>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 41}">
																		<td>MAC검증<br/>Labeling<<br/>(D)TLS Legacy/td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 42}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 43}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 44}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 45}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 46}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 47}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 48}">
																		<td>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 49}">
																		<td>MAC검증<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 50}">
																		<td>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 51}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 52}">
																		<td>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 53}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 54}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 55}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 56}">
																		<td>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 57}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 58}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 59}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 60}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 61}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 62}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 63}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 257}">
																		<td>MAC검증<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 258}">
																		<td>악성코드검사<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 259}">
																		<td>MAC검증<br/>악성코드검사<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 260}">
																		<td>KCDS헤더<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 261}">
																		<td>MAC검증<br/>KCDS헤더<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 262}">
																		<td>악성코드검사<br/>KCDS헤더<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 263}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 264}">
																		<td>Labeling<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 265}">
																		<td>MAC검증<br/>Labeling<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 266}">
																		<td>악성코드검사<br/>Labeling<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 267}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 268}">
																		<td>KCDS헤더<br/>Labeling<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 269}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 270}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 271}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 272}">
																		<td>(D)TL<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 273}">
																		<td>MAC검증<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 274}">
																		<td>악성코드검사<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 275}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 276}">
																		<td>KCDS헤더<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 277}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 278}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 279}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 280}">
																		<td>Labeling<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 281}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 282}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 283}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 284}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 285}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 286}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 287}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>출발지포트유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 288}">
																		<td>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 289}">
																		<td>MAC검증<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 290}">
																		<td>악성코드검사<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 291}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 292}">
																		<td>KCDS헤더<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 293}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 294}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 295}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 296}">
																		<td>Labeling<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 297}">
																		<td>MAC검증<br/>Labeling<<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 298}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 299}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 300}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 301}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 302}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 303}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 304}">
																		<td>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 305}">
																		<td>MAC검증<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 306}">
																		<td>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 307}">
																		<td>MAC검증<br/>악성코드검사<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 308}">
																		<td>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 309}">
																		<td>MAC검증<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 310}">
																		<td>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 311}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 312}">
																		<td>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 313}">
																		<td>MAC검증<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 314}">
																		<td>악성코드검사<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 315}">
																		<td>MAC검증<br/>악성코드검사<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 316}">
																		<td>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 317}">
																		<td>MAC검증<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 318}">
																		<td>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:when test="${cdsPolicyList.dst_options eq 319}">
																		<td>MAC검증<br/>악성코드검사<br/>KCDS헤더<br/>Labeling<br/>(D)TLS<br/>(D)TLS Legacy<br/>출발지포트 유지</td>
																	</c:when>
																	<c:otherwise>
																		<c:forEach var="dstOptionsList" items="${cdsPolicyListInfo.dstOptionsList}" varStatus="dstOptions" >
                                                                           <c:if test="${cdsPolicyList.dst_options eq dstOptionsList.key_code}">
                                                                               <td><c:out value="${dstOptionsList.msg_code}" /></td>
                                                                           </c:if>
                                                                       </c:forEach>
																	</c:otherwise>
																</c:choose>
																<td><c:out value="${cdsPolicyList.log_mask}" /></td>
															</tr>
															<c:set var="index" value="${index+1  }"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${cdsPolicyListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${cdsPolicyListInfo.count}" pg="${cdsPolicyListInfo.page}"
														groupSize="${cdsPolicyListInfo.listCount}" pagingSize="10"
														jsFuncNm="goPage"
														prevImg="img src='/img/icon_arrow_before_on.png' title='이전목록' alt='이전목록'"
														nextImg="img src='/img/icon_arrow_back_on.png' title='다음목록' alt='다음목록'"
														styleNo="1" />
												</div>
											</c:if>
										</div>
	                          		</div>
	                          	</div>
			                </div>
		                </form>
		          	</div>
		          	
		          	<div class="box-body tab-pane fade" id="cdsproxy">
						<form id="proxyForm" commandName="proxyInfo" action="proxy" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="proxyPage" name="proxyPage" value="${proxyListInfo.proxyPage}"/>
							<input type="hidden" id="proxyTab" name="proxyTab" value="${proxyListInfo.proxyTab}"/>

	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>도메인</th>
											    <td>
													<select id="selectproxyAllow" name="selectProxyLocation" class="form-control">
														<option value="0">전체</option>
													  	<option value="1" <c:if test="${proxyListInfo.selectProxyLocation eq 1}">selected</c:if>>H</option>
													  	<option value="2" <c:if test="${proxyListInfo.selectProxyLocation eq 2}">selected</c:if>>N</option>
													</select>
											    </td>
											    <th>이름</th>
											    <td><input class="form-control" type="text" id="selectProxyName" name="selectProxyName" value="${proxyListInfo.selectProxyName}" ></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="proxySearch()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
			                            <span id="proxyModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count"> 
										  	<div class="total_box">Total <c:out value="${proxyListInfo.proxyCount}" /></div>
										  	
										  	<select class="page_box" id="proxyPageNumList" name="proxyListCount">
												<option value="10" <c:out value="${proxyListInfo.proxyListCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${proxyListInfo.proxyListCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${proxyListInfo.proxyListCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${proxyListInfo.proxyListCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${proxyListInfo.proxyListCount eq '50'?'selected':''}"/>>50개씩</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="6%" />
													<col width="15%" />
													<col />
													<col width="20%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="6%">도메인</th>
											            <th width="15%">이름</th>
											            <th>Value</th>
											            <th width="20%">Description</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${proxyListInfo.proxyCount eq 0 }">
														<tr>
															<td colspan="6" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((proxyListInfo.proxyPage - 1) * proxyListInfo.proxyListCount)}"/>
														<c:forEach var="proxyList" items="${proxyListInfo.proxyList}" varStatus="proxy" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectProxyIdx")'>	
																<td class="hiddenRadio"><input type=radio id="selectProxyIdx" class="hiddenRadio" name="selectProxyIdx" value="${proxyList.idx}"></td>
																<td><c:out value="${proxyIndex}" /></td>
																<c:if test="${proxyList.location eq '1'}">
																	<td class="colorTd">H</td>
																</c:if>
																<c:if test="${proxyList.location eq '2'}">
																	<td>N</td>
																</c:if>
																<td><c:out value="${proxyList.name}" /></td>
																<td><c:out value="${proxyList.value}" /></td>
																<td><c:out value="${proxyList.description}" /></td>
															</tr>
															<c:set var="proxyIndex" value="${proxyIndex+1  }"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${proxyListInfo.proxyCount ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${proxyListInfo.proxyCount}" pg="${proxyListInfo.proxyPage}"
														groupSize="${proxyListInfo.proxyListCount}" pagingSize="10"
														jsFuncNm="proxyGoPage"
														prevImg="img src='/img/icon_arrow_before_on.png' title='이전목록' alt='이전목록'"
														nextImg="img src='/img/icon_arrow_back_on.png' title='다음목록' alt='다음목록'"
														styleNo="1" />
												</div>
											</c:if>
										</div>
	                          		</div>
	                          	</div>
			                </div>
		                </form>
		          	</div>
		          	
		          	<div class="box-body tab-pane fade" id="cdsipmac">
						<form id="ipmacForm" commandName="ipmacInfo" action="ipmac" method="POST">	
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="ipmacPage" name="ipmacPage" value="${ipmacListInfo.ipmacPage}"/>
							<input type="hidden" id="ipmacTab" name="ipmacTab" value="${ipmacListInfo.ipmacTab}"/>
						
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>도메인</th>
											    <td>
													<select id="selectIpmacAllow" name="selectIpmacAllow" class="form-control">
														<option value="0">전체</option>
														<option value="1" <c:if test="${ipmacListInfo.selectIpmacAllow eq 1}">selected</c:if>>H</option>
														<option value="2" <c:if test="${ipmacListInfo.selectIpmacAllow eq 2}">selected</c:if>>N</option>
													</select>
											    </td>
											    <th>IP</th>
											    <td><input class="form-control" type="text" id="selectIpmacIp" name="selectIpmacIp" value="${ipmacListInfo.selectIpmacIp}"></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="ipmacSearch()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="ipmacRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="ipmacModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="ipmacDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${ipmacListInfo.ipmacCount}" /></div>
										  	
										  	<select class="page_box" id="ipmacPageNumList" name="ipmacListCount">
												<option value="10" <c:out value="${ipmacListInfo.ipmacListCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${ipmacListInfo.ipmacListCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${ipmacListInfo.ipmacListCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${ipmacListInfo.ipmacListCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${ipmacListInfo.ipmacListCount eq '50'?'selected':''}"/>>50개씩</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="10%" />
													<col width="10%" />
													<col width="20%" />
													<col width="20%" />
													<col />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="10%">도메인</th>
											            <th width="10%">사용여부</th>
											            <th width="20%">이름</th>
											            <th width="20%">IP</th>
											            <th>MAC</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${ipmacListInfo.ipmacCount eq 0 }">
														<tr>
															<td colspan="7" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((ipmacListInfo.ipmacPage - 1) * ipmacListInfo.ipmacListCount)}"/>
														<c:forEach var="ipmacList" items="${ipmacListInfo.ipmacList}" varStatus="ipmac" >
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick="clickListEvent(this,'selectIpmacIdx')">	
																<td class="hiddenRadio"><input type=radio id="selectIpmacIdx" class="hiddenRadio" name="selectIpmacIdx" value="${ipmacList.idx}"></td>
																<td>${ipmacIndex}</td>
																<c:if test="${ipmacList.location eq '1'}">
																	<td class="colorTd">H</td>
																</c:if>
																<c:if test="${ipmacList.location eq '2'}">
																	<td>N</td>
																</c:if>
																<c:if test="${ipmacList.enabled eq '0'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${ipmacList.enabled eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${ipmacList.label}" /></td>
																<td><c:out value="${ipmacList.ip}" /></td>
																<td><c:out value="${ipmacList.mac}" /></td>
															</tr>
															<c:set var="ipmacIndex" value="${ipmacIndex+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>
										
										<div class="pagingWrap">
											<c:if test="${ipmacListInfo.ipmacCount ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${ipmacListInfo.ipmacCount}" pg="${ipmacListInfo.ipmacPage}"
														groupSize="${ipmacListInfo.ipmacCount}" pagingSize="10"
														jsFuncNm="ipmacGoPage"
														prevImg="img src='/img/icon_arrow_before_on.png' title='이전목록' alt='이전목록'"
														nextImg="img src='/img/icon_arrow_back_on.png' title='다음목록' alt='다음목록'"
														styleNo="1" />
												</div>
											</c:if>
										</div>
	                          		</div>
	                          	</div>
			                </div>
		                </form>
		          	</div>
				</section>
			</div>
			
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="cdsPolicyModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-cdsPolicy-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">정책 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 접속 방향</span>
			        		<select class="form-control modalInput modalInput10" id="modalPolicyDirect" name="modalPolicyDirect">
								<option value="">선택</option>
							  	<option value="1">H->N</option>
							  	<option value="2">N->H</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 정책명</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyName" name="modalPolicyName" />
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput modalInput10">
								<input class="switch-input" type="checkbox" id="modalPolicycUse" name="modalPolicycUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 권한</span>
			        		<div class="modalInput modalInput10" id="modalPolicyPermission">
			        			<div class="modalPolicyPermissionDiv">
				        			<input type='checkbox' id='permission' name='permissionSend' value="1">송신</input>
				        		</div>
			        			<div class="modalPolicyPermissionDiv">
				        			<input type='checkbox' id='permission' name='permissionReceive' value="2">수신</input>
				        		</div>
			        		</div>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 출발지 프로토콜</span>
							<select class="form-control modalInput modalInput10" id="modalPolicySrcProtocol" name="modalPolicySrcProtocol"></select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 출발지 IP</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicySrcIp" name="modalPolicySrcIp"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">출발지 옵션</span>
			        		<!-- <select class="form-control modalInput" id="modalPolicySrcOptions" name="modalPolicySrcOptions"></select> -->
			        		<div class="modalInput modalInput10" id="modalPolicySrcOptions"></div>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 중계 PORT</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyProxyPort" name="modalPolicyProxyPort" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* 목적지 프로토콜</span>
							<select class="form-control modalInput modalInput10" id="modalPolicyDstProtocol" name="modalPolicyDstProtocol"></select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 목적지 IP</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyDstIp" name="modalPolicyDstIp"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 목적지 PORT</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyDstPort" name="modalPolicyDstPort" />
			        	</li>
			        	<li>
			        		<span class="madalSub">목적지 옵션</span>
			        		<!-- <select class="form-control modalInput" id="modalPolicyDstOptions" name="modalPolicyDstOptions"></select> -->
			        		<div class="modalInput modalInput10" id="modalPolicyDstOptions"></div>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 로그 Mask</span>
							<!-- <select class="form-control modalInput" id="modalPolicyLogMask" name="modalPolicyLogMask"></select> -->
							<div class="modalInput modalInput10" id="modalPolicyLogMask"></div>
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalPolicyLogMode" name="modalPolicyLogMode" />
			        	<input class="form-control modalInput" type="hidden" id="modalPolicyDemand" name="modalPolicyDemand" />
			        	<input class="form-control modalInput" type="hidden" id="modalPolicyState" name="modalPolicyState" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="modalRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="cdsPolicyDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalDelMsg">삭제하시겠습니까?</p>
			      	<ul class="modalDelSubMsgDiv">
			      		<li class="modalDelSubMsg">* 삭제한 정책(은/는) 복구하실 수 없습니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalDeleteBtn()">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="cdsPolicyWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">정책을 선택하세요.</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* 정책 수정 시 정책이 선택되어야 합니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 동기화 Modal -->
			<div class="modal fade" id="cdsPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_help.png" />
			      	<p class="modalSyncMsg">동기화하시겠습니까?</p>
			      	<ul class="modalSyncSubMsgDiv">
			      		<li class="modalSyncSubMsg">* 동기화 전에는 정책이 반영 되지 않습니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalSyncBtn()">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- Proxy 관리 -->
			<!-- 수정 Modal -->
			<div class="modal fade" id="proxyModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">Proxy 수정</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 도메인</span>
			        		<select class="form-control modalInput" id="modalProxyLocation" name="modalProxyLocation">
								<option value="">선택</option>
							  	<option value="1">H</option>
							  	<option value="2">N</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 이름</span>
			        		<input class="form-control modalInput" type="text" id="modalProxyName" name="modalProxyName" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Value</span>
			        		<input class="form-control modalInput" type="text" id="modalProxyValue" name="modalProxyValue" />
			        		<div class="modalInput" id="modalProxyLogMask"></div>
			        	</li>
			        	<li>
			        		<span class="madalSub">Description</span>
			        		<input class="form-control modalInput" type="text" id="modalProxyDescription" name="modalProxyDescription" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalProxyIdx" name="modalProxyIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="proxyModalRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- ipmac -->
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="ipmacModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">IP·MAC 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 도메인</span>
			        		<select class="form-control modalInput" id="modalIpmacLocation" name="modalIpmacLocation">
								<option value="">선택</option>
							  	<option value="1">H</option>
							  	<option value="2">N</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalIpmacUse" name="modalIpmacUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">이름</span>
			        		<input class="form-control modalInput" type="text" id="modalIpmacLabel" name="modalIpmacLabel" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* IP</span>
			        		<input class="form-control modalInput" type="text" id="modalIpmacIp" name="modalIpmacIp" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* MAC</span>
			        		<input class="form-control modalInput" type="text" id="modalIpmacMac" name="modalIpmacMac" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalIpmacIdx" name="modalIpmacIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="ipmacModalRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>