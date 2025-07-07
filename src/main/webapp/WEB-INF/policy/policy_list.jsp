<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/policy/policy.js"></script>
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
					    <li><a href="#"><span>/ ${msgs.MN004}</span></a></li>
					    <li><a href="#"><span>/ ${msgs.MN011}</span></a></li>
					</ol>
					
					<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
				</section>
				
				<section class="content">
					<ul class="nav menu-tab">
					  <li class="nav-item active">
					    <a id="tabcommonPolicy" class="nav-link active" data-toggle="tab" href="#commonPolicy">${msgs.MN011}</a>
					  </li>
					  <c:if test="${userlevel eq 999}">
						  <li class="nav-item">
						    <a id="tabnaPolicy" class="nav-link" data-toggle="tab" href="#naPolicy">${msgs.MN035}</a>
						  </li>
						  <li class="nav-item">
						    <a id="tabcdsPolicy" class="nav-link" data-toggle="tab" href="#cdsPolicy">${msgs.MN034}</a>
						  </li>
					  </c:if>
					</ul>
			
					<div class="excelDiv tabDiv">
						<span id="policySynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX011}"></span>
						<input type="hidden" id="tabId" name="tabId" value="${tabId}"/>
						<input type="hidden" id="syncTag" name="syncTag" value="${syncTag}"/>
					</div>
					
					<div class="box-body tab-pane fade show active in" id="commonPolicy">
						<form id="commonPolicyForm" action="policy" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="l7Protocol" name="l7Protocol" value="${policyListInfo.selectL4Protocol}"/>
							<input type="hidden" id="page" name="page" value="${policyListInfo.page}"/>
							<input type="hidden" name="tabId" value="${tabId}"/>
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>정책명</th>
											    <td><input class="form-control" type="text" id="selectPolicyName" name="selectPolicyName" value="${policyListInfo.selectPolicyName}" ></td>
											    <th>접속 방향</th>
											    <td>
													<select id="selectPolicyDirect" name="selectPolicyDirect" class="form-control">
														<option value="0">${msgs.TX036}</option>
													  	<option value="1" <c:if test="${policyListInfo.selectPolicyDirect eq 1}">selected</c:if>>H->N</option>
													  	<option value="2" <c:if test="${policyListInfo.selectPolicyDirect eq 2}">selected</c:if>>N->H</option>
													</select>
											    </td>
											    <th>사용여부</th>
											    <td>
											    	<select id="selectPolicyUse" name="selectPolicyUse" class="form-control">
													  <option value="0">${msgs.TX036}</option>
													  <option value="2" <c:if test="${policyListInfo.selectPolicyUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${policyListInfo.selectPolicyUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td>
											    <th>프로토콜<c:out value="${policyListInfo.selectL7Protocol}" /></th>
											    <td>
											    	<select id="selectL4Protocol" name="selectL4Protocol" class="form-control form-control11 l4Selectbox">
													  <option value="">${msgs.TX036}</option>
													  	<c:forEach var="l4Options" items="${policyListInfo.l4ProtocolList}" varStatus="l4Opt" >
													  		<option value="<c:out value="${l4Options.msg_code}" />"
													  		<c:if test="${policyListInfo.selectL4Protocol eq l4Options.msg_code}">selected</c:if>>
													  		<c:out value="${l4Options.msg_code}" /></option>
									        			</c:forEach>
													</select>
												</td>
												<td>
													<select id="selectL7Protocol" name="selectL7Protocol" class="form-control form-control12 l7Selectbox">
													  <option value="">${msgs.TX036}</option>
													 	 <c:forEach var="l7Options" items="${policyListInfo.l7ProtocolList}" varStatus="l7Opt" >
													  		<option value="<c:out value="${l7Options.key_code}" />"
													  		<c:if test="${policyListInfo.selectL7Protocol eq l7Options.key_code}">selected</c:if>>
													  		<c:out value="${l7Options.msg_code}" /></option>
									        			</c:forEach>
													</select>
										    	</td>
											</tr>
											<tr>
											    <th>출발지 IP</th>
											    <td><input class="form-control" type="text" id="selectPolicySrcIp" name="selectPolicySrcIp" value="${policyListInfo.selectPolicySrcIp}"/></td>
											    <th>중계 PORT</th>
											    <td><input class="form-control" type="text" id="selectPolicyPort" name="selectPolicySrcPort" value="${policyListInfo.selectPolicySrcPort}"/></td>
											    <th>목적지 IP</th>
											    <td><input class="form-control" type="text" id="selectPolicyDstIp" name="selectPolicyDstIp" value="${policyListInfo.selectPolicyDstIp}" /></td>
											    <th>목적지 PORT</th>
											    <td><input class="form-control" type="text" id="selectPolicyDstPort" name="selectPolicyDstPort" value="${policyListInfo.selectPolicyDstPort}" /></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="policyRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="policyModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="policyDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${policyListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${policyListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${policyListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${policyListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${policyListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${policyListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<div class="custom-tooltip" id="tooltip"></div>
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="2%" />
													<col width="4%" />
													<col width="4%" />
													<col width="4%" />
													<col width="%" />
													<col width="4%" />
													<col width="4%" />
													<col width="6%" />
													<col width="6%" />
													<col width="8%" />
													<col width="8%" /> 
													<col width="4%" />
													<col width="6%" />
													<col width="8%" />
													<col width="4%" />
													<col width="6%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="2%">No</th>
											            <th width="4%">정책<br/>번호</th>
											            <th width="4%">접속<br/>방향</th>
											            <th width="4%">사용<br/>여부</th>
											            <th width="%">정책명</th>
											            <th width="4%">권한</th>
											            <th width="4%">프로토콜</th>
											            <th width="6%">송신필터</th>
											            <th width="6%">수신필터</th>
											            <th width="8%">출발지 IP</th>
											            <th width="8%">중계 IP</th>
											            <th width="4%">중계<br/>PORT</th>
											            <th width="6%">출발지 옵션</th>
											            <th width="8%">목적지 IP</th>
											            <th width="4%">목적지<br/>PORT</th>
											            <th width="6%">목적지 옵션</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${policyListInfo.count eq 0 }">
														<tr>
															<td colspan="12" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((policyListInfo.page - 1) * policyListInfo.listCount)}"/>
														<c:forEach var="policyList" items="${policyListInfo.policyList}" varStatus="policy" >
															<tr onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick='clickListEventHN(this, "selectcommonPolicyNo")'>	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectcommonPolicyNo" value="${policyList.policy_no}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${policyList.policy_no}" /></td>
																<!-- 접속방향 -->
																<c:if test="${policyList.direct eq '1'}">
																	<td class="colorTdH">H->N</td>
																</c:if>
																<c:if test="${policyList.direct eq '2'}">
																	<td class="colorTdN">N->H</td>
																</c:if>
																<!-- 사용여부 -->
																<c:if test="${policyList.use_yn eq '0'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${policyList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${policyList.name}" /></td>
																<!-- 사용여부 -->
																<td>
																<c:if test="${policyList.flow_out != '2'}">송</c:if><c:if test="${policyList.flow_in != '2'}">수</c:if><c:if test="${policyList.flow_in != '2'||policyList.flow_out != '2'}">신</c:if>
																<c:if test="${policyList.flow_in eq '2'||policyList.flow_out eq '2'}">권한없음</c:if>
																</td>
																<td><c:out value="${policyList.protocol_text}" /></td>
																<td><c:out value="${policyList.flow_out_ver}" /></td>
																<td><c:out value="${policyList.flow_in_ver}" /></td>
																<td class="tdEllipsis tooltip-col" data-tooltip="${policyList.s_ip}"><c:out value="${policyList.s_ip}" /></td>
																<td><c:out value="${policyList.b_ip}" /></td>
																<td><c:out value="${policyList.b_port}" /></td>
																<td><c:out value="${policyList.src_options_text}" escapeXml="false"/></td>
																<td><c:out value="${policyList.d_ip}" /></td>
																<c:if test="${policyList.d_port eq '0'}">
																	<td><c:out value="${policyList.b_port}" /></td>
																</c:if>
																<c:if test="${policyList.d_port != '0'}">
																	<td><c:out value="${policyList.d_port}" /></td>
																</c:if>
																<td><c:out value="${policyList.dst_options_text}" escapeXml="false"/></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${policyListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${policyListInfo.count}" pg="${policyListInfo.page}"
														groupSize="${policyListInfo.listCount}" pagingSize="10"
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
			        	</form>
		          	</div>
		          	
		          	<div class="box-body tab-pane fade show active in" id="naPolicy">
						<form id="naPolicyForm" action="policy" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="naPage" name="naPage" value="${policyListInfo.naPage}"/>
							<input type="hidden" name="tabId" value="${tabId}"/>
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>정책명</th>
											    <td><input class="form-control" type="text" id="selectNaPolicyName" name="selectPolicyName" value="${policyListInfo.selectPolicyName}" ></td>
											    <th>접속 방향</th>
											    <td>
													<select id="selectNaPolicyDirect" name="selectPolicyDirect" class="form-control">
														<option value="0">${msgs.TX036}</option>
													  	<option value="1" <c:if test="${policyListInfo.selectPolicyDirect eq 1}">selected</c:if>>H->N</option>
													  	<option value="2" <c:if test="${policyListInfo.selectPolicyDirect eq 2}">selected</c:if>>N->H</option>
													</select>
											    </td>
											    <th>사용여부</th>
											    <td>
											    	<select id="selectNaPolicyUse" name="selectPolicyUse" class="form-control">
													  <option value="0">${msgs.TX036}</option>
													  <option value="2" <c:if test="${policyListInfo.selectPolicyUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${policyListInfo.selectPolicyUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td>
											    <th>프로토콜<c:out value="${policyListInfo.selectL4Protocol}" /></th>
											    <td>
											    	<select id="selectNaL4Protocol" name="selectL4Protocol" class="form-control form-control11 l4Selectbox">
													  <option value="">${msgs.TX036}</option>
													  	<c:forEach var="l4Options" items="${policyListInfo.l4ProtocolList}" varStatus="l4Opt" >
													  		<option value="<c:out value="${l4Options.msg_code}" />"
													  		<c:if test="${policyListInfo.selectL4Protocol eq l4Options.msg_code}">selected</c:if>>
													  		<c:out value="${l4Options.msg_code}" /></option>
									        			</c:forEach>
													</select>
												</td>
												<td>
													<select id="selectNaL7Protocol" name="selectL7Protocol" class="form-control form-control12 l7Selectbox">
													  <option value="">${msgs.TX036}</option>
													   <c:forEach var="l7Options" items="${policyListInfo.l7ProtocolList}" varStatus="l7Opt" >
													  		<option value="<c:out value="${l7Options.key_code}" />"
													  		<c:if test="${policyListInfo.selectL7Protocol eq l7Options.key_code}">selected</c:if>>
													  		<c:out value="${l7Options.msg_code}" /></option>
									        			</c:forEach>
													</select>
										    	</td>
											</tr>
											<tr>
											    <th>출발지 IP</th>
											    <td><input class="form-control" type="text" id="selectNaPolicySrcIp" name="selectPolicySrcIp" value="${policyListInfo.selectPolicySrcIp}"/></td>
											    <th>중계 PORT</th>
											    <td><input class="form-control" type="text" id="selectNaPolicyPort" name="selectPolicySrcPort" value="${policyListInfo.selectPolicySrcPort}"/></td>
											    <th>목적지 IP</th>
											    <td><input class="form-control" type="text" id="selectNaPolicyDstIp" name="selectPolicyDstIp" value="${policyListInfo.selectPolicyDstIp}" /></td>
											    <th>목적지 PORT</th>
											    <td><input class="form-control" type="text" id="selectNaPolicyDstPort" name="selectPolicyDstPort" value="${policyListInfo.selectPolicyDstPort}" /></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="naPolicyRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="naPolicyModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="naPolicyDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${policyListInfo.naCount}" /></div>
										  	
										  	<select class="page_box" id="naListCount" name="naListCount">
												<option value="10" <c:out value="${policyListInfo.naListCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${policyListInfo.naListCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${policyListInfo.naListCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${policyListInfo.naListCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${policyListInfo.naListCount eq '50'?'selected':''}"/>>50개씩</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectNaTable">
												<colgroup>
													<col width="1%" />
													<col width="2%" />
													<col width="4%" />
													<col width="4%" />
													<col width="4%" />
													<col width="%" />
													<col width="4%" />
													<col width="4%" />
													<col width="6%" />
													<col width="6%" />
													<col width="8%" />
													<col width="8%" /> 
													<col width="4%" />
													<col width="6%" />
													<col width="8%" />
													<col width="4%" />
													<col width="6%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="2%">No</th>
											            <th width="4%">정책<br/>번호</th>
											            <th width="4%">접속<br/>방향</th>
											            <th width="4%">사용<br/>여부</th>
											            <th width="%">정책명</th>
											            <th width="4%">권한</th>
											            <th width="4%">프로토콜</th>
											            <th width="6%">송신필터</th>
											            <th width="6%">수신필터</th>
											            <th width="8%">출발지 IP</th>
											            <th width="8%">중계 IP</th>
											            <th width="4%">중계<br/>PORT</th>
											            <th width="6%">출발지 옵션</th>
											            <th width="8%">목적지 IP</th>
											            <th width="4%">목적지<br/>PORT</th>
											            <th width="6%">목적지 옵션</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${policyListInfo.naCount eq 0 }">
														<tr>
															<td colspan="12" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((policyListInfo.naPage - 1) * policyListInfo.naListCount)}"/>
														<c:forEach var="naPolicyList" items="${policyListInfo.naPolicyList}" varStatus="policy" >
															<tr onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick='clickListEventHN(this, "selectnaPolicyNo")'>	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectnaPolicyNo" value="${naPolicyList.policy_no}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${naPolicyList.policy_no}" /></td>
																<!-- 접속방향 -->
																<c:if test="${naPolicyList.direct eq '1'}">
																	<td class="colorTdH">H->N</td>
																</c:if>
																<c:if test="${naPolicyList.direct eq '2'}">
																	<td class="colorTdN">N->H</td>
																</c:if>
																<!-- 사용여부 -->
																<c:if test="${naPolicyList.use_yn eq '0'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${naPolicyList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${naPolicyList.name}" /></td>
																<!-- 사용여부 -->
																<td>
																<c:if test="${naPolicyList.flow_out != '2'}">송</c:if><c:if test="${naPolicyList.flow_in != '2'}">수</c:if><c:if test="${naPolicyList.flow_in != '2'||naPolicyList.flow_out != '2'}">신</c:if>
																<c:if test="${naPolicyList.flow_in eq '2'||naPolicyList.flow_out eq '2'}">권한없음</c:if>
																</td>
																<td><c:out value="${naPolicyList.protocol_text}" /></td>
																<td><c:out value="${naPolicyList.flow_out_ver}" /></td>
																<td><c:out value="${naPolicyList.flow_in_ver}" /></td>
																<td><c:out value="${naPolicyList.s_ip}" /></td>
																<td><c:out value="${naPolicyList.b_ip}" /></td>
																<td><c:out value="${naPolicyList.b_port}" /></td>
																<td><c:out value="${naPolicyList.src_options_text}" escapeXml="false"/></td>
																<td><c:out value="${naPolicyList.d_ip}" /></td>
																<c:if test="${naPolicyList.d_port eq '0'}">
																	<td><c:out value="${naPolicyList.b_port}" /></td>
																</c:if>
																<c:if test="${naPolicyList.d_port != '0'}">
																	<td><c:out value="${naPolicyList.d_port}" /></td>
																</c:if>
																<td><c:out value="${naPolicyList.dst_options_text}" escapeXml="false"/></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${policyListInfo.naCount ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${policyListInfo.naCount}" pg="${policyListInfo.naPage}"
														groupSize="${policyListInfo.naListCount}" pagingSize="10"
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
			        	</form>
		          	</div>
		          	
		          	<div class="box-body tab-pane fade" id="cdsPolicy">
		          		<form id="cdsPolicyForm" action="policy" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="cdsPage" name="cdsPage" value="${policyListInfo.cdsPage}"/>
							<input type="hidden" name="tabId" value="${tabId}"/>
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>정책명</th>
											    <td><input class="form-control" type="text" id="selectCdsPolicyName" name="selectPolicyName" value="${policyListInfo.selectPolicyName}" ></td>
											    <th>접속 방향</th>
											    <td>
													<select id="selectCdsPolicyDirect" name="selectPolicyDirect" class="form-control">
														<option value="0">${msgs.TX036}</option>
													  	<option value="1" <c:if test="${policyListInfo.selectPolicyDirect eq 1}">selected</c:if>>H->N</option>
													  	<option value="2" <c:if test="${policyListInfo.selectPolicyDirect eq 2}">selected</c:if>>N->H</option>
													</select>
											    </td>
											    <th>사용여부</th>
											    <td>
											    	<select id="selectCdsPolicyUse" name="selectPolicyUse" class="form-control">
													  <option value="0">${msgs.TX036}</option>
													  <option value="2" <c:if test="${policyListInfo.selectPolicyUse eq 2}">selected</c:if>>${msgs.TX099}</option>
													  <option value="1" <c:if test="${policyListInfo.selectPolicyUse eq 1}">selected</c:if>>${msgs.TX098}</option>
													</select>
											    </td>
											    <th>프로토콜</th>
											    <td>
											    	<select id="selectSrcProtocol" name="selectSrcProtocol" class="form-control form-control13">
													  <option value="">출발지</option>
													  	<c:forEach var="srcProtocols" items="${policyListInfo.srcProtocolList}" varStatus="srcOpt" >
													  		<option value="<c:out value="${srcProtocols.key_code}" />"
													  		<c:if test="${policyListInfo.selectSrcProtocol eq srcProtocols.key_code}">selected</c:if>>
													  		<c:out value="${srcProtocols.msg_code}" /></option>
									        			</c:forEach>
													</select>
												</td>
												<td>
													<select id="selectDstProtocol" name="selectDstProtocol" class="form-control form-control13">
													  <option value="">목적지</option>
													  	<c:forEach var="dstProtocols" items="${policyListInfo.dstProtocolList}" varStatus="dstOpt" >
													  		<option value="<c:out value="${dstProtocols.key_code}" />" 
													  		<c:if test="${policyListInfo.selectDstProtocol eq dstProtocols.key_code}">selected</c:if>>
													  		<c:out value="${dstProtocols.msg_code}" />
													  		</option>
									        			</c:forEach>
													</select>
												</td>
											</tr>
											<tr>
											    <th>출발지 IP</th>
											    <td><input class="form-control" type="text" id="selectCdsPolicySrcIp" name="selectPolicySrcIp" value="${policyListInfo.selectPolicySrcIp}"/></td>
											    <th>중계 PORT</th>
											    <td><input class="form-control" type="text" id="selectCdsPolicyPort" name="selectPolicySrcPort" value="${policyListInfo.selectPolicySrcPort}"/></td>
											    <th>목적지 IP</th>
											    <td><input class="form-control" type="text" id="selectCdsPolicyDstIp" name="selectPolicyDstIp" value="${policyListInfo.selectPolicyDstIp}" /></td>
											    <th>목적지 PORT</th>
											    <td><input class="form-control" type="text" id="selectCdsPolicyDstPort" name="selectPolicyDstPort" value="${policyListInfo.selectPolicyDstPort}" /></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="cdsPolicyRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
			                            <span id="cdsPolicyModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            <span id="cdsPolicyDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${policyListInfo.cdsCount}" /></div>
										  	
										  	<select class="page_box" id="cdsListCount" name="cdsListCount">
												<option value="10" <c:out value="${policyListInfo.cdsListCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${policyListInfo.cdsListCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${policyListInfo.cdsListCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${policyListInfo.cdsListCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${policyListInfo.cdsListCount eq '50'?'selected':''}"/>>50개씩</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectCdsTable">
												<colgroup>
													<col width="1%" />
													<col width="2%" />
													<col width="4%" />
													<col width="4%" />
													<col width="4%" />
													<col width="%" />
													<col width="4%" />
													<col width="6%" />
													<col width="8%" />
													<col width="8%" />
													<col width="4%" />
													<col width="6%" />
													<col width="6%" />
													<col width="8%" />
													<col width="4%" />
													<col width="6%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="2%">No</th>
											            <th width="4%">정책<br/>번호</th>
											            <th width="4%">접속<br/>방향</th>
											            <th width="4%">${msgs.TX098}</th>
											            <th width="%">정책명</th>
											            <th width="4%">${msgs.TX082}</th>
											            <th width="6%">출발지<br/>프로토콜</th>
											            <th width="8%">출발지 IP</th>
											            <th width="8%">중계 IP</th>
											            <th width="4%">중계<br/>PORT</th>
											            <th width="6%">출발지 옵션</th>
											            <th width="6%">목적지<br/>프로토콜</th>
											            <th width="8%">목적지 IP</th>
											            <th width="4%">목적지<br/>PORT</th>
											            <th width="6%">목적지 옵션</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${policyListInfo.cdsCount eq 0 }">
														<tr>
															<td colspan="12" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((policyListInfo.cdsPage - 1) * policyListInfo.cdsListCount)}"/>
														<c:forEach var="cdsPolicyList" items="${policyListInfo.cdsPolicyList}" varStatus="policy" >
															<tr onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick='clickListEventHN(this, "selectcdsPolicyNo")'>	
																<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectcdsPolicyNo" value="${cdsPolicyList.idx}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${cdsPolicyList.idx}" /></td>
																<!-- 접속방향 -->
																<c:if test="${cdsPolicyList.connection_dir eq '1'}">
																	<td class="colorTdH">H->N</td>
																</c:if>
																<c:if test="${cdsPolicyList.connection_dir eq '2'}">
																	<td class="colorTdN">N->H</td>
																</c:if>
																<!-- 사용여부 -->
																<c:if test="${cdsPolicyList.enabled eq '0'}">
																	<td>${msgs.TX100}</td>
																</c:if>
																<c:if test="${cdsPolicyList.enabled eq '1'}">
																	<td>${msgs.TX099}</td>
																</c:if>
																<td><c:out value="${cdsPolicyList.label}" /></td>
																<!-- 권한 -->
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
																<td><c:out value="${cdsPolicyList.src_protocol_name}" /></td>
																<td><c:out value="${cdsPolicyList.src_ip}" /></td>
																<td><c:out value="${cdsPolicyList.proxy_ip}" /></td>
																<td><c:out value="${cdsPolicyList.proxy_port}" /></td>
																<td><c:out value="${cdsPolicyList.src_options_text}" escapeXml="false"/></td>
																<td><c:out value="${cdsPolicyList.dst_protocol_name}" /></td>
																<td><c:out value="${cdsPolicyList.dst_ip}" /></td>
																<c:if test="${cdsPolicyList.dst_port eq '0'}">
																	<td><c:out value="${cdsPolicyList.dst_port}" /></td>
																</c:if>
																<c:if test="${cdsPolicyList.dst_port != '0'}">
																	<td><c:out value="${cdsPolicyList.dst_port}" /></td>
																</c:if>
																<td><c:out value="${cdsPolicyList.dst_options_text}" escapeXml="false"/></td>
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${policyListInfo.cdsCount ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${policyListInfo.cdsCount}" pg="${policyListInfo.cdsPage}"
														groupSize="${policyListInfo.cdsListCount}" pagingSize="10"
														jsFuncNm="cdsGoPage"
														prevImg="img src='/img/icon_arrow_before_on.png' title='${msgs.TX028}' alt='${msgs.TX028}'"
														nextImg="img src='/img/icon_arrow_back_on.png' title='${msgs.TX029}' alt='${msgs.TX029}'"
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
			<div class="modal fade" id="policyModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog" style="margin-top:3% !important;">
			    <div class="modal-content modal-cdsPolicy-dialog">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">정책 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-policy-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 접속방향</span>
			        		<select class="form-control modalInput modalInput10" id="modalPolicyDirect" name="modalPolicyDirect">
								<option value="">선택</option>
							  	<option value="1">H->N</option>
							  	<option value="2">N->H</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 정책명</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyLabel" name="modalPolicyLabel" />
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput modalInput10">
								<input class="switch-input" type="checkbox" id="modalPolicyEnabled" name="modalPolicyEnabled" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 권한</span>
			        		<div class="modalInput modalInput10" id="modalPolicyPermission">
			        			<div class="modalPolicyPermissionDiv">
			        				<label>
				        			<input type='checkbox' id='permissionSend' name='permission' value="1" checked="checked"/>송신
				        			</label>
				        		</div>
			        			<div class="modalPolicyPermissionDiv">
			        				<label>
				        			<input type='checkbox' id='permissionReceive' name='permission' value="2" checked="checked"/>수신
				        			</label>
				        		</div>
			        		</div>
			        	</li>
			        	<li id="modalPolicyProtocolDiv">
			        		<span class="madalSub">* 프로토콜</span>
							<select class="form-control modalInput modalInput11 l4Selectbox" id="modalL4Protocol" name="modalL4Protocol">
								<option value="">선택</option>
								<c:forEach var="l4Options" items="${policyListInfo.l4ProtocolList}" varStatus="l4Opt" >
							  		<option value="<c:out value="${l4Options.key_code}" />"><c:out value="${l4Options.msg_code}" /></option>
			        			</c:forEach>
							</select>
							<select class="form-control modalInput modalInput15 l7Selectbox" id="modalL7Protocol" name="modalL7Protocol">
								<option value="">선택</option>
							</select>
			        	</li>
			        	<li id="modalSrcProtocolLi">
			        		<span class="madalSub">* 출발지 프로토콜</span>
							<select class="form-control modalInput modalInput10" id="modalSrcProtocol" name="modalSrcProtocol">
								<option value="">선택</option>
								<c:forEach var="srcProtols" items="${policyListInfo.srcProtocolList}" varStatus="srcPOpt" >
							  		<option value="<c:out value="${srcProtols.key_code}" />"><c:out value="${srcProtols.msg_code}" /></option>
			        			</c:forEach>
							</select>
			        	</li>
			        	<li id="modalSendProtocolLi">
			        		<span class="madalSub">* 송신 필터</span>
			        		<select class="form-control modalInput modalInput10" id="modalPolicyFlowOut" name="modalPolicyFlowIn">
			        			<option value="">선택</option>
			        		</select>
			        	</li>
			        	<li id="modalRecvProtocolLi">
			        		<span class="madalSub">* 수신 필터</span>
			        		<select class="form-control modalInput modalInput10" id="modalPolicyFlowIn" name="modalPolicyFlowOut">
			        			<option value="">선택</option>
			        		</select>
			        	</li>
			        	<li id="modalMultiCastIpLi" style="display: none;">
			        		<span class="madalSub">멀티캐스트 IP</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyMulticastIp" name="modalPolicyMulticastIp"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 출발지 IP</span>
			        		<input class="form-control modalInput modalInput15" type="text" id="modalPolicySrcIp" name="modalPolicySrcIp"/>
			        		<button type="button" class="btn modalChkBtn" id="modalSrcIpBtn">${msgs.TX031}</button>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 중계 PORT</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyBindPort" name="modalPolicyBindPort" />
			        	</li>
			        	<li>
			        		<span class="madalSub">출발지 옵션</span>
			        		<div class="modalInput modalInput10" id="modalPolicySrcOptions">
			        			<div class='modalPolicySrcOptionsDiv'>
			        			<c:forEach var="srcOptions" items="${policyListInfo.srcOptions}" varStatus="srcOpt" >
			        				<c:if test="${srcOptions.key_code != 4 && srcOptions.key_code != 8 && srcOptions.key_code != 32}">
				        				<label>
				        				<input type='checkbox' name='srcOptions' value='<c:out value="${srcOptions.key_code}" />'>
				        				<span><c:out value="${srcOptions.msg_code}" /></span>
				        				</label>
			        				</c:if>
			        			</c:forEach>
			        			</div>
			        		</div>
			        	</li>
			        	<li id="modalDstProtocolLi">
			        		<span class="madalSub">* 목적지 프로토콜</span>
							<select class="form-control modalInput modalInput10" id="modalDstProtocol" name="modalDstProtocol">
								<option value="">선택</option>
								<c:forEach var="dstProtols" items="${policyListInfo.dstProtocolList}" varStatus="dstPOpt" >
							  		<option value="<c:out value="${dstProtols.key_code}" />"><c:out value="${dstProtols.msg_code}" /></option>
			        			</c:forEach>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 목적지 IP</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyDstIp" name="modalPolicyDstIp" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* 목적지 PORT</span>
			        		<label><input type="checkbox" id="dstPortCheckbox" value="1"><span>중계 PORT와 동일</span></label>
			        		<input class="form-control modalInput modalInput16" type="text" id="modalPolicyDstport" name="modalPolicyDstport" />
			        	</li>
			        	<li class="optionLi">
			        		<span class="madalSub">목적지 옵션</span>
			        		<div class="modalInput modalInput10" id="modalPolicyDstOptions">
			        			<div class='modalPolicyDstOptionsDiv'>
			        			<c:forEach var="dstOptions" items="${policyListInfo.dstOptions}" varStatus="dstOpt" >
			        				<c:if test="${dstOptions.key_code != 4 && dstOptions.key_code != 8 && dstOptions.key_code != 32}">
				        				<label>
				        				<input type='checkbox' name='dstOptions' value='<c:out value="${dstOptions.key_code}" />'>
				        				<c:out value="${dstOptions.msg_code}" />
				        				</label>
			        				</c:if>
			        			</c:forEach>
			        			</div>
			        		</div>
			        	</li>
			        	<li>
			        		<button type="button" class="btn modalChkBtn modalChkBtn5" id="modalDetailShowBtn">상세정책 보기</button>
			        	</li>
			        	<li>
				        	<!-- index -->
			        		<input class="form-control modalInput" type="hidden" id="modalPolicyIdx" name="modalPolicyIdx" />
			        		<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	</li>
			        </ul>
			        <ul class="modalDetailDiv" style="display: none;">
			        	<li>
			        		<span class="madalSub">로그 옵션</span>
			        		<div class="modalInput modalInput10" id="modalPolicyLogOptions">
			        			<c:forEach var="logOption" items="${policyListInfo.logList}" varStatus="logOpt" >
			        				<label>
			        				<input type='checkbox' name='logOptions' value='<c:out value="${logOption.key_code}" />'>
			        				<c:out value="${logOption.msg_code}" />
			        				</label>
			        			</c:forEach>
			        		</div>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 중계 IP</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyBindIp" name="modalPolicyBindIp"/>
			        	</li>
			        	<li id="naProxyPortLi">
			        		<span class="madalSub"> 내부 중계 PORT</span>
			        		<label><input type="checkbox" id="proxyPortCheckbox" value="1"><span>중계 PORT와 동일</span></label>
			        		<input class="form-control modalInput modalInput16" type="text" id="modalPolicyProxyPort" name="modalPolicyProxyPort" />
			        	</li>
			        	<li>
			        		<span class="madalSub">내부 옵션</span>
			        		<c:forEach var="proxyOptions" items="${policyListInfo.dstOptions}" varStatus="proxyOpt" >
		        				<c:if test="${proxyOptions.key_code == 4 || proxyOptions.key_code == 8 || proxyOptions.key_code == 32}">
			        				<label>
			        				<input type='checkbox' name='proxyOptions' value='<c:out value="${proxyOptions.key_code}" />'>
			        				<c:out value="${proxyOptions.msg_code}" />
			        				</label>
		        				</c:if>
		        			</c:forEach>
			        	</li>
			        	<li>
			        		<p class="modalProxyWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
			        	</li>
			        	<li>
			        		<button type="button" class="btn modalChkBtn modalChkBtn5" id="modalDetailHideBtn">상세정책 닫기</button>
			        	</li>
			        </ul>
			        <ul class="modalIpDiv">
			        	<li>
				        <input class="form-control modalInput modalInput10" type="text" id="searchSrcIpTable" name="searchSrcIpTable" />
				        </li>
				        <li>
				        	<p>* IP는 최대 12개까지만 선택이 가능합니다.</p>
				        </li>
			        	<li class="modalSrcIpListDiv">
			        		<div class="modalSrcIpcListTableSubDiv">
								<table class="modalIpMacTable tableList" id="selectSrcTable">
									<colgroup>
										<col width="2%" />
										<col width="38%" />
										<col width="60%" />
									</colgroup>
									<thead>
								    	<tr class="modalSubTitle modalSvrKeySubTitle modalSrcIpTitle">
								        	<th width="2%">&nbsp;</th>
								            <th width="38%">${msgs.TX101}</th>
								            <th width="60%">${msgs.TX034}</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        	</li>
			        	<li>
			        		<button type="button" class="btn modalChkBtn modalChkBtn7" id="modalSrcCloseBtn">${msgs.DI003}</button>
			        		<button type="button" class="btn modalChkBtn modalChkBtn6" id="modalSrcSelectBtn">${msgs.TX041}</button>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="modalRegistBtn()">${msgs.TX008}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="policyDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="policyWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      	<button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalSyncBtn()">확인</button>
			       <!--  <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button> -->
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 동기화 Modal -->
			<div class="modal fade" id="policySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalSyncSubMsg">* 동기화 전에는 정책이 반영되지 않습니다.</li>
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
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>