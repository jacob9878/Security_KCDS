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
		<script src="/js/policy/svr_policy.js"></script>
		<script src="/js/policy/na_ip_mac_policy.js"></script>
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
					    <li><a href="#"><span>/ 체계연동통제서버</span></a></li>
					</ol>
					
					<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
				</section>
				
				<section class="content">
					<ul class="nav menu-tab">
					  <li class="nav-item active">
					    <a id="tabnapolicy" class="nav-link active" data-toggle="tab" href="#napolicy">정책 관리</a>
					  </li>
					  <li class="nav-item">
					    <a id="tabnaproxy" class="nav-link" data-toggle="tab" href="#naproxy">Proxy 관리</a>
					  </li>
					  <li class="nav-item">
					    <a id="tabnaIpMac" class="nav-link" data-toggle="tab" href="#naIpMac">IP·MAC 관리</a>
					  </li>
					</ul>
			
					<div class="excelDiv tabDiv">
						<span id="policySynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
						<input type="hidden" id="tabId" name="tabId" value="${tabId}"/>
					</div>
					
					<div class="box-body tab-pane fade show active in" id="napolicy">
						<form id="policyForm" action="policy" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="page" name="page" value="${policyListInfo.page}"/>
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>정책명</th>
											    <td><input class="form-control" type="text" id="selectPolicyName" name="selectPolicyName" value="${policyListInfo.selectPolicyName}" ></td>
											    <th>방향</th>
											    <td>
													<select id="selectPolicyAllow" name="selectPolicyAllow" class="form-control">
														<option value="0">전체</option>
													  	<option value="1" <c:if test="${policyListInfo.selectPolicyAllow eq 1}">selected</c:if>>H->N</option>
													  	<option value="2" <c:if test="${policyListInfo.selectPolicyAllow eq 2}">selected</c:if>>N->H</option>
													</select>
											    </td>
											    <th>상태</th>
											    <td>
													<select id="selectPolicyStatus" name="selectPolicyStatus" class="form-control">
													  <option value="-1">전체</option>
													  <option value="0" <c:if test="${policyListInfo.selectPolicyStatus eq 0}">selected</c:if>>정지</option>
													  <option value="1" <c:if test="${policyListInfo.selectPolicyStatus eq 1}">selected</c:if>>기동</option>
													</select>
											    </td>
											    <th>사용여부</th>
											    <td>
											    	<select id="selectPolicyUse" name="selectPolicyUse" class="form-control">
													  <option value="0">전체</option>
													  <option value="2" <c:if test="${policyListInfo.selectPolicyUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${policyListInfo.selectPolicyUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td>
											</tr>
											
											<tr>
											    <th>출발지 IP</th>
											    <td><input class="form-control" type="text" id="selectPolicySrcIp" name="selectPolicySrcIp" value="${policyListInfo.selectPolicySrcIp}"/></td>
											    <th>중계 PORT</th>
											    <td><input class="form-control" type="text" id="selectPolicyPort" name="selectPolicyPort" value="${policyListInfo.selectPolicyPort}"/></td>
											    <th>목적지 IP</th>
											    <td><input class="form-control" type="text" id="selectPolicyDestIp" name="selectPolicyDestIp" value="${policyListInfo.selectPolicyDestIp}" /></td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="policyRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="policyModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="policyDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
			                            <span id="policyStartBtn" class="iconBtn startBtn" data-toggle="tooltip" data-placement="top" title="기동"></span>
			                            <span id="policyStopBtn" class="iconBtn stopBtn" data-toggle="tooltip" data-placement="top" title="정지"></span>
			                            <span id="policyDetailsBtn" class="iconBtn detailsBtn" data-toggle="tooltip" data-placement="top" title="상세정책"></span>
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
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="2%" />
													<col width="4%" />
													<col width="4%" />
													<col width="6%" />
													<col width="2%" />
													<col width="2%" />
													<col width="5%" />
													<col width="%" />
													<col width="7.5%" />
													<col width="7.5%" />
													<col width="7.5%" /> 
													<col width="7.5%" />
													<col width="7.5%" />
													<col width="7.5%" />
													<col width="7.5%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="2%">No</th>
											            <th width="4%">서비스<br/>번호</th>
											            <th width="4%">방향</th>
											            <th width="6%">요청<br/>상태</th>
											            <th width="2%">기동<br/>상태</th>
											            <th width="2%">사용<br/>여부</th>
											            <th width="5%">프로토콜</th>
											            <th width="%">정책명</th>
											            <th width="7.5%">반입</th>
											            <th width="7.5%">반출</th>
											            <th width="7.5%">출발지 IP</th>
											            <th width="7.5%">중계 IP</th>
											            <th width="7.5%">중계<br/>PORT</th>
											            <th width="7.5%">목적지 IP</th>
											            <th width="7.5%">목적지<br/>PORT</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${policyListInfo.count eq 0 }">
														<tr>
															<td colspan="12" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((policyListInfo.page - 1) * policyListInfo.listCount)}"/>
														<c:forEach var="policyList" items="${policyListInfo.policyList}" varStatus="policy" >
															<tr onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick='clickListEventHN(this, "selectPolicyNo")'>	
																<td class="hiddenRadio"><input type=radio id="selectPolicyNo" class="hiddenRadio" name="selectPolicyNo" value="${policyList.policy_no}"></td>
																<td><c:out value="${index}" /></td>
																<td><c:out value="${policyList.policy_no}" /></td>
																<c:if test="${policyList.direct eq '1'}">
																	<td class="colorTdH">H->N</td>
																</c:if>
																<c:if test="${policyList.direct eq '2'}">
																	<td class="colorTdN">N->H</td>
																</c:if>
																<!-- 요청상태 -->
																<c:if test="${policyList.demand eq '0'}">
																	<td>정지요청</td>
																</c:if>
																<c:if test="${policyList.demand eq '1'}">
																	<td>기동요청</td>
																</c:if>
																<!-- 기동상태 -->
																<c:choose>
																	<c:when test="${policyList.process eq 'na_proxy2'}">
																		<td>-</td>
																	</c:when>
																	<c:otherwise>
																		<c:if test="${policyList.status eq '0'}">
																			<td>정지</td>
																		</c:if>
																		<c:if test="${policyList.status eq '1'}">
																			<td>기동</td>
																		</c:if>
																	</c:otherwise>
																</c:choose>
																<c:if test="${policyList.use_yn eq '2'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${policyList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${policyList.protocol}" /></td>
																<td><c:out value="${policyList.name}" /></td>
																<td><c:out value="${policyList.flow_in_ver}" /></td>
																<td><c:out value="${policyList.flow_out_ver}" /></td>
																<td><c:out value="${policyList.s_ip}" /></td>
																<td><c:out value="${policyList.b_ip}" /></td>
																<td><c:out value="${policyList.b_port}" /></td>
																<td><c:out value="${policyList.d_ip}" /></td>
																<td><c:out value="${policyList.d_port}" /></td>
																<td style="display: none;"><c:out value="${policyList.process}" /></td>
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
		          	
		          	<div class="box-body tab-pane fade" id="naproxy">
		          		<form id="svrPolicyForm" action="svrPolicy" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="svrPage" name="svrPage" value="${svrPolicyListInfo.svrPage}"/>
							
							<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>Key</th>
											    <td><input class="form-control" type="text" id="selectSvrPolicyKey" name="selectSvrPolicyKey" value="${svrPolicyListInfo.selectSvrPolicyKey}"></td>
											    <th>사용여부</th>
											    <td>
													<select id="selectSvrPolicyUse" name="selectSvrPolicyUse" class="form-control">
													  <option value="0">전체</option>
													  <option value="2" <c:if test="${svrPolicyListInfo.selectSvrPolicyUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${svrPolicyListInfo.selectSvrPolicyUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="svrSearch()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="svrPolicyRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="svrPolicyModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="svrPolicyDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${svrPolicyListInfo.svrCount}" /></div>
										  	
										  	<select class="page_box" id="svrPageNumList" name="svrListCount">
												<option value="10" <c:out value="${svrPolicyListInfo.svrListCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${svrPolicyListInfo.svrListCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${svrPolicyListInfo.svrListCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${svrPolicyListInfo.svrListCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${svrPolicyListInfo.svrListCount eq '50'?'selected':''}"/>>50개씩</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="15%" />
													<col width="10%" />
													<col width="20%"/>
													<col width="4%" />
													<col width="15%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="15%">Key</th>
											            <th width="10%">Value</th>
											            <th width="20%">Name</th>
											            <th width="4%">사용여부</th>
											            <th width="15%">비고</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${svrPolicyListInfo.svrCount eq 0 }">
														<tr>
															<td colspan="9" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="svrIndex" value="${1 + ((svrPolicyListInfo.svrPage - 1) * svrPolicyListInfo.svrListCount)}"/>
														<c:forEach var="svrPolicyList" items="${svrPolicyListInfo.svrPolicyList}" varStatus="svrPolicy" >
															<tr onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectSvrPolicyIdx')">	
																<td class="hiddenRadio"><input type=radio id="selectSvrPolicyIdx" class="hiddenRadio" name="selectSvrPolicyIdx" value="${svrPolicyList.idx}"></td>
																<td><c:out value="${svrIndex}" /></td>
																<td><c:out value="${svrPolicyList.conf_key}" /></td>
																<td><c:out value="${svrPolicyList.conf_value}" /></td>
																<td><c:out value="${svrPolicyList.conf_name}" /></td>
																<c:if test="${svrPolicyList.use_yn eq '2'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${svrPolicyList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${svrPolicyList.note}" /></td>
															</tr>
															<c:set var="svrIndex" value="${svrIndex+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${svrPolicyListInfo.svrCount ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${svrPolicyListInfo.svrCount}" pg="${svrPolicyListInfo.svrPage}"
														groupSize="${svrPolicyListInfo.svrListCount}" pagingSize="10"
														jsFuncNm="svrGoPage"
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
		          	<div class="box-body tab-pane fade" id="naIpMac">
		          		<form id="naIpMacForm" action="naIpMac" method="POST">
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="naIpMacPage" name="naIpMacPage" value="${naIpMacListInfo.naIpMacPage}"/>
							<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>도메인</th>
											    <td>
											    	<select id="selectNaIpMacDirect" name="selectNaIpMacDirect" class="form-control">
													  <option value="0">전체</option>
													  <option value="2" <c:if test="${naIpMacListInfo.selectNaIpMacDirect eq 2}">selected</c:if>>N</option>
													  <option value="1" <c:if test="${naIpMacListInfo.selectNaIpMacDirect eq 1}">selected</c:if>>H</option>
													</select>
											    </td>
											    <th>IP</th>
											    <td><input class="form-control" type="text" id="selectNaIpMacIp" name="selectNaIpMacIp" value="${naIpMacListInfo.selectNaIpMacIp}"></td>
											    <th>사용여부</th>
											    <td>
													<select id="selectNaIpMacUse" name="selectNaIpMacUse" class="form-control">
													  <option value="0">전체</option>
													  <option value="2" <c:if test="${naIpMacListInfo.selectNaIpMacUse eq 2}">selected</c:if>>미사용</option>
													  <option value="1" <c:if test="${naIpMacListInfo.selectNaIpMacUse eq 1}">selected</c:if>>사용</option>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
		                       	
		                       		<div class="search_btn">
										<button class="btn" onclick="naIpMacSearch()">검색</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                            	<div class="btnDiv">
	                            		<span id="naIpMacRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
			                            <span id="naIpMacModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            <span id="naIpMacDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
	                            	</div>
	                            	
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">Total <c:out value="${naIpMacListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="naIpMacPageNumList" name="naIpMacListCount">
												<option value="10" <c:out value="${naIpMacListInfo.naIpMacListCount eq '10'?'selected':''}"/>>10개씩</option>
												<option value="20" <c:out value="${naIpMacListInfo.naIpMacListCount eq '20'?'selected':''}"/>>20개씩</option>
												<option value="30" <c:out value="${naIpMacListInfo.naIpMacListCount eq '30'?'selected':''}"/>>30개씩</option>
												<option value="40" <c:out value="${naIpMacListInfo.naIpMacListCount eq '40'?'selected':''}"/>>40개씩</option>
												<option value="50" <c:out value="${naIpMacListInfo.naIpMacListCount eq '50'?'selected':''}"/>>50개씩</option>												
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="1%" />
													<col width="4%" />
													<col width="5%" />
													<col width="%" />
													<col width="30%" />
													<col width="30%"/>
													<col width="4%" />
													<col width="15%" />
												</colgroup>
												<thead>
											          <tr class="title">
											          	<th width="1%">&nbsp;</th>
											            <th width="4%">No</th>
											            <th width="5%">도메인</th>
											            <th width="%">이름</th>
											            <th width="30%">IP</th>
											            <th width="30%">MAC</th>
											            <th width="4%">사용여부</th>
											            <th width="15%">등록일시</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${naIpMacListInfo.count eq 0 }">
														<tr>
															<td colspan="7" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="naIpMacIndex" value="${1 + ((naIpMacListInfo.naIpMacPage - 1) * naIpMacListInfo.naIpMacListCount)}"/>
														<c:forEach var="naIpMacList" items="${naIpMacListInfo.naIpMacList}" varStatus="naIpMac" >
															<tr onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectNaIpMacIndex')">	
																<td class="hiddenRadio"><input type=radio id="selectNaIpMacIndex" class="hiddenRadio" name="selectNaIpMacIndex" value="${naIpMacList.idx}"></td>
																<td><c:out value="${naIpMacIndex}" /></td>
																<c:if test="${naIpMacList.direct eq '2'}">
																	<td class="colorTdN">N</td>
																</c:if>
																<c:if test="${naIpMacList.direct eq '1'}">
																	<td class="colorTdH">H</td>
																</c:if>
																<td><c:out value="${naIpMacList.memo}" /></td>
																<td><c:out value="${naIpMacList.s_ip}" /></td>
																<td><c:out value="${naIpMacList.s_mac}" /></td>
																<c:if test="${naIpMacList.use_yn eq '2'}">
																	<td>미사용</td>
																</c:if>
																<c:if test="${naIpMacList.use_yn eq '1'}">
																	<td>사용</td>
																</c:if>
																<td><c:out value="${naIpMacList.ins_date}" /></td>
															</tr>
															<c:set var="naIpMacIndex" value="${naIpMacIndex+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
	                          			
	                          			<div class="pagingWrap">
											<c:if test="${naIpMacListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${naIpMacListInfo.count}" pg="${naIpMacListInfo.naIpMacPage}"
														groupSize="${naIpMacListInfo.naIpMacListCount}" pagingSize="10"
														jsFuncNm="naIpMacGoPage"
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
			<div class="modal fade" id="policyModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog" style="margin-top:3% !important;">
			    <div class="modal-content modal-cdsPolicy-dialog">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">정책 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li class="modalPolicyNoDiv" style="display: none;">
			        		<span class="madalSub">* 서비스 번호</span>
			        		<p class="modalPolicyNo modalPText"></p>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 방향</span>
			        		<select class="form-control modalInput modalInput10" id="modalPolicyDirect" name="modalPolicyDirect">
								<option value="">선택</option>
							  	<option value="1">H->N</option>
							  	<option value="2">N->H</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput modalInput10">
								<input class="switch-input" type="checkbox" id="modalPolicyUse" name="modalPolicyUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 정책명</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyName" name="modalPolicyName" />
			        	</li>
			        	<li id="modalPolicyProtocolDiv">
			        		<span class="madalSub">* 프로토콜</span>
							<select class="form-control modalInput modalInput10" id="modalPolicyFlowProtocol" name="modalPolicyFlowProtocol"></select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 반입</span>
			        		<select class="form-control modalInput modalInput10" id="modalPolicyFlowIn" name="modalPolicyFlowIn">
			        			<option value="">선택</option>
							  	<option value="1">Accpet</option>
							  	<option value="2">Block</option>
							  	<option value="3">Protocol</option>
			        		</select>
			        	</li>
			        	<li id="modalPolicyFlowInProtocolVerDiv" style="display: none;" >
			        		<span class="madalSub">* 프로토콜 버전</span>
			        		<select class="form-control modalInput modalInput10" id="modalPolicyFlowInProtocolVer" name="modalPolicyFlowInProtocolVer"></select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 반출</span>
			        		<select class="form-control modalInput modalInput10" id="modalPolicyFlowOut" name="modalPolicyFlowOut">
			        			<option value="">선택</option>
							  	<option value="1">Accpet</option>
							  	<option value="2">Block</option>
							  	<option value="3">Protocol</option>
			        		</select>
			        	</li>
			        	<li id="modalPolicyFlowOutProtocolVerDiv" style="display: none;">
			        		<span class="madalSub">* 프로토콜 버전</span>
			        		<select class="form-control modalInput modalInput10" id="modalPolicyFlowOutProtocolVer" name="modalPolicyFlowOutProtocolVer"></select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 출발지 IP</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicySIp" name="modalPolicySIp"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 중계 IP</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyBindIp" name="modalPolicyBindIp" placeholder="any"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 중계 PORT</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyBindPort" name="modalPolicyBindPort" />
			        	</li>
			        	<li>
			        		<span class="madalSub"> Proxy IP</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyProxyIp" name="modalPolicyProxyIp" placeholder="any"/>
			        	</li>
			        	<li>
			        		<span class="madalSub"> Proxy PORT</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyProxyPort" name="modalPolicyProxyPort" />
			        	</li>
			        	<li>
			        		<span class="madalSub"> 목적지 IP</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyDIp" name="modalPolicyDIp" />
			        	</li>
			        	<li>
			        		<span class="madalSub"> 목적지 PORT</span>
			        		<input class="form-control modalInput modalInput10" type="text" id="modalPolicyDport" name="modalPolicyDport" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* 로그 모드</span>
			        		<input type="radio" id='logMaskInfo' name='logMask' class="hiddenRadio" value='7'/>
			        		<label class="radioSpan" for="logMaskInfo">INFO</label>
			        		<input type='radio' id='logMaskDebug' name='logMask' class="hiddenRadio" value='31' checked="checked"/>
			        		<label class="radioSpan" for="logMaskDebug">DEBUG</label>
			        	</li>
			        	<li>
			        	 <p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	<!-- <input class="form-control modalInput" type="hidden" id="modalPolicyLogMode" name="modalPolicyLogMode" /> -->
			        	<input class="form-control modalInput" type="hidden" id="modalPolicyDemand" name="modalPolicyDemand" />
			        	<input class="form-control modalInput" type="hidden" id="modalPolicyState" name="modalPolicyState" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="modalRegistBtn()">등록</button>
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
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 기동/정지 Modal -->
			<div class="modal fade" id="policyDemandModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_help.png" />
			      	<p class="modalDemandMsg">기동 요청하시겠습니까?</p>
			      	<ul class="modalDemandSubMsgDiv">
			      		<li class="modalDemandSubMsg">* 동기화 전에는 정책이 기동되지 않습니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalDemandBtn()">확인</button>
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
			
			<!-- 상세정책 Modal -->
			<div class="modal fade" id="policyDetailsModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-svrPolicy2-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">상세 정책 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-svrPolicy-body">
			        <ul>
			        	<li>
			        		<div class="modalSvrKeyTableSubDiv modalSvrKeyTableSubDiv2">
								<table class="modalSvrKeyTable tableList" id="selectTable">
									<colgroup>
										<col width="50%" />
										<col />
									</colgroup>
								
									<thead>
								    	<tr class="modalSubTitle modalSvrKeySubTitle modalSvrKeySubTitle2">
								            <th width="50%">Key</th>
								            <th width="50%">Value</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        	</li>
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalSvrPolicyNo" name="modalSvrPolicyNo" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="policyDetailsModalRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- proxy -->
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="svrPolicyModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-svrPolicy-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">Proxy 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-svrPolicy-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* Key</span>
			        		<input class="form-control modalInput modalInput2" type="text" id="modalSvrPolicyKey" name="modalSvrPolicyKey" disabled="disabled"/>
			        		<button type="button" class="btn modalChkBtn" id="modalMenuSearchBtn">검색</button>
			        	</li>
			        	<li>
			        		<span class="madalSub">* Value</span>
			        		<input class="form-control modalInput" type="text" id="modalSvrPolicyValue" name="modalSvrPolicyValue" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Name</span>
			        		<input class="form-control modalInput" type="text" id="modalSvrPolicyName" name="modalSvrPolicyName" />
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalSvrPolicyUse" name="modalSvrPolicyUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">비고</span>
			        		<input class="form-control modalInput" type="text" id="modalSvrPolicyNote" name="modalSvrPolicyNote" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalSvrPolicyIdx" name="modalSvrPolicyIdx" />
			        </ul>
			        
			        <ul class="modalSvrKeyDiv" style="display: none;">
			        	<li class="modalKeyLiDiv">
			        		<div class="modalSvrKeyTableSubDiv">
								<table class="modalSvrKeyTable tableList" id="selectTable">
									<thead>
								    	<tr class="modalSubTitle modalSvrKeySubTitle">
								        	<th>&nbsp;</th>
								            <th>Key</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn" id="modalSvrKeySelectBtn">선택</button>
			        		<input class="form-control modalInput" type="hidden" id="modalSvrKeySelectCode" name="modalSvrKeySelectCode" />
			        	</li>
			        	
			        	<p class="modalSourceIpWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="svrPolicyModalRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			
			<!-- IP/Mac -->
			<!-- 등록/수정 Modal -->
			<div class="modal fade" id="naIpMacModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-svrPolicy-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">IP·MAC 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body modal-svrPolicy-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 도메인</span>
			        		<select class="form-control modalInput" id="modalIpMacDirect" name="modalIpMacDirect">
								<option value="">선택</option>
							  	<option value="1">H</option>
							  	<option value="2">N</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalIpMacUse" name="modalIpMacUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">이름</span>
			        		<input class="form-control modalInput" type="text" id="modalIpMacMemo" name="modalIpMacMemo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* IP</span>
			        		<input class="form-control modalInput" type="text" id="modalIpMacSIp" name="modalIpMacSIp" />
			        		<!-- <button type="button" class="btn modalChkBtn" id="modalIpMacSearchBtn">검색</button> -->
			        	</li>
			        	<li>
			        		<span class="madalSub">* MAC</span>
			        		<input class="form-control modalInput" type="text" id="modalIpMacSMac" name="modalIpMacSMac" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalIpMacIdx" name="modalIpMacIdx" />
			        </ul>
			        
			        <ul class="modalIpMacDiv" style="display: none;">
			        	<li class="modalIpMacNetListDiv">
			        		<div class="modalIpMacNetListTableSubDiv">
								<table class="modalIpMacTable tableList" id="selectTable">
									<thead>
								    	<tr class="modalSubTitle modalSvrKeySubTitle modalIpmacSubTitle">
								        	<th>&nbsp;</th>
								            <th>IP</th>
								            <th>MAC</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        		
			        		<button type="button" class="btn modalChkBtn" id="modalIpMacSelectBtn" onclick="modalIpMacSelectBtn()">선택</button>
			        	</li>
			        	
			        	<p class="modalSourceIpWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="naIpMacModalBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>