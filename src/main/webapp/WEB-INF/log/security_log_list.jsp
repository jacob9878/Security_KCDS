<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/log/security_log.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="log"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper">
				<form id="securityLogForm" action="securityLog" method="POST" onsubmit="return false">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${securityLogListInfo.page}"/>
					<input type="hidden" id="selectSecurityLogType" name="selectSecurityLogType" value="${securityLogListInfo.selectSecurityLogType}"/>
					<input type="hidden" id="errCode" name="errCode" value="${securityLogListInfo.errCode}"/>
					<input type="hidden" id="selectHideBtn" name="selectHideBtn" value="${securityLogListInfo.selectHideBtn}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN005}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN020}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN020}</h3>
							<div class="excelDiv">
								<span id="securityLogExportBtn" class="iconBtn exportBtn" onclick="doExcel()" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX012}"></span>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table securityLogTable">
										<tbody>
											<tr>
												<th class="securityLogTh">${msgs.DI009}</th>
											    <td>
													<select id="selectSecurityLogServer" name="selectSecurityLogServer" class="form-control form-control5">
													  <option value="1" <c:if test="${securityLogListInfo.selectSecurityLogServer eq 1}">selected</c:if>>${msgs.MN034}</option>
													  <option value="2" <c:if test="${securityLogListInfo.selectSecurityLogServer eq 2}">selected</c:if>>${msgs.MN035}</option>
													</select>
											    </td>
											    <th class="securityLogTh">${msgs.TX071}</th>
											    <td>
													<select id="selectSecurityLogLocation" name="selectSecurityLogLocation" class="form-control form-control5">
														<option value="-1">${msgs.TX033}</option>
													  	<option value="1" <c:if test="${securityLogListInfo.selectSecurityLogLocation eq 1}">selected</c:if>>H->N</option>
													  	<option value="2" <c:if test="${securityLogListInfo.selectSecurityLogLocation eq 2}">selected</c:if>>N->H</option>
													</select>
											    </td>
											    <th class="securityLogTh">${msgs.DI010}</th>
											    <td>
													<div class="form-control form-control2" id="selectSecurityLogTypeGrp" style="width: 100%;">
									        			<div class="selectSecurityLogTypeDiv">
									        				<label>
										        				<input type="checkbox" id="all" name="selectSecurityLogType" data-toggle="checkbox" value="" 
									        					   <c:if test="${(not empty securityLogListInfo.selectSecurityLogType and fn:length(securityLogListInfo.selectSecurityLogType) > 20)
           																		  or (securityLogListInfo.selectSecurityLogType eq '')}">checked</c:if>/>${msgs.TX036}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
									        				<label>
										        				<input type="checkbox" id="general" name="selectSecurityLogType" data-toggle="checkbox" value="1" 
										        					   <c:if test="${fn:contains(securityLogListInfo.selectSecurityLogType, '1')}">checked</c:if>/>${msgs.TX057}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
									        				<label>
										        				<input type="checkbox" id="unauthorized_access" name="selectSecurityLogType" data-toggle="checkbox" value="2" 
										        					   <c:if test="${fn:contains(securityLogListInfo.selectSecurityLogType, '2')}">checked</c:if>/>${msgs.TX072}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="accept" name="selectSecurityLogType" data-toggle="checkbox" value="3" 
										        					   <c:if test="${fn:contains(securityLogListInfo.selectSecurityLogType, '3')}">checked</c:if>/>${msgs.TX073}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="establish" name="selectSecurityLogType" data-toggle="checkbox" value="4" 
										        					   <c:if test="${fn:contains(securityLogListInfo.selectSecurityLogType, '4')}">checked</c:if>/>${msgs.TX074}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="packet" name="selectSecurityLogType" data-toggle="checkbox" value="5" 
										        					   <c:if test="${fn:contains(securityLogListInfo.selectSecurityLogType, '5')}">checked</c:if>/>${msgs.TX064}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="disconnect" name="selectSecurityLogType" data-toggle="checkbox" value="6" 
										        					   <c:if test="${fn:contains(securityLogListInfo.selectSecurityLogType, '6')}">checked</c:if>/>${msgs.TX075}
										        			</label>
										        		</div>
									        		</div>
											    </td>
											</tr>
											<tr>
												<th class="securityLogTh">${msgs.TX076}</th>
											    <td>
											    	<input class="form-control form-control5" type="text" id="selectSecurityLogSessionId" name="selectSecurityLogSessionId" value="${securityLogListInfo.selectSecurityLogSessionId}" >
											    </td>
												<th class="securityLogTh">${msgs.TX077}</th>
											    <td><input class="form-control form-control5" type="text" id="selectSecurityLogSrcIp" name="selectSecurityLogSrcIp" value="${securityLogListInfo.selectSecurityLogSrcIp}" ></td>
												<th class="securityLogTh">${msgs.TX078}</th>
											    <td><input class="form-control form-control5" type="text" id="selectSecurityLogSrcPort" name="selectSecurityLogSrcPort" value="${securityLogListInfo.selectSecurityLogSrcPort}" ></td>
												<th class="securityLogTh">${msgs.TX079}</th>
											    <td><input class="form-control form-control5" type="text" id="selectSecurityLogDstIp" name="selectSecurityLogDstIp" value="${securityLogListInfo.selectSecurityLogDstIp}" ></td>
												<th class="securityLogTh">${msgs.TX080}</th>
											    <td><input class="form-control form-control5" type="text" id="selectSecurityLogDstPort" name="selectSecurityLogDstPort" value="${securityLogListInfo.selectSecurityLogDstPort}" ></td>
											</tr>
											<tr>
												<th class="securityLogTh">${msgs.TX020}</th>
											    <td>
											    	<input class="form-control form-control15" type="text" id="reservation" name="selectSecurityLogDate" value="${securityLogListInfo.selectSecurityLogDate}">
											    </td>
												<th class="securityLogTh">${msgs.TX081}</th>
												<td>
													<select id="selectSecurityLogCodeType" name="selectSecurityLogCodeType" class="form-control form-control5">
														<option value="0" <c:if test="${securityLogListInfo.selectSecurityLogCodeType eq '0'}">selected</c:if>>${msgs.TX033}</option>
														<option value="-1" <c:if test="${securityLogListInfo.selectSecurityLogCodeType eq '-1'}">selected</c:if>>${msgs.TX150}</option>
														<c:forEach var="options" items="${securityLogListInfo.codeList}" varStatus="CodeVO" >
													  		<option value="${options.key_code}" <c:if test="${securityLogListInfo.selectSecurityLogCodeType eq options.key_code}">selected</c:if>>${options.kor}</option>
									        			</c:forEach>
													</select>
											    </td>
												<td>
													<input class="form-control form-control14" type="number" id="selectSecurityLogCodeGte" name="selectSecurityLogCodeGte" placeholder="min" min="0"
													value="${securityLogListInfo.selectSecurityLogCodeGte}" <c:if test="${securityLogListInfo.selectSecurityLogCodeType != '-1'}">disabled</c:if>>
												</td>
												<td>
													<input class="form-control form-control14" type="number" id="selectSecurityLogCodeLte" name="selectSecurityLogCodeLte" placeholder="max" min="1"
													value="${securityLogListInfo.selectSecurityLogCodeLte}" <c:if test="${securityLogListInfo.selectSecurityLogCodeType != '-1'}">disabled</c:if>>
												</td>
												<th class="securityLogTh">${msgs.TX059}</th>
												<td>
													<div class="form-control form-control2" id="selectSecurityLogLog" style="width: 100%;">
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="logAll" name="securityLogLevel" data-toggle="checkbox" value="" 
										        					  <c:if test="${(not empty securityLogListInfo.securityLogLevel and fn:length(securityLogListInfo.securityLogLevel) > 8)
           																		  or (securityLogListInfo.securityLogLevel eq '')}">checked</c:if>/>${msgs.TX036}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="log${msgs.TX060}" name="securityLogLevel" data-toggle="checkbox" value="1" 
										        					   <c:if test="${securityLogListInfo.securityLogLevel eq '1' or fn:contains(securityLogListInfo.securityLogLevel, '1,')}">checked</c:if>/>${msgs.TX060}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="log${msgs.TX061}" name="securityLogLevel" data-toggle="checkbox" value="2" 
										        					   <c:if test="${fn:contains(securityLogListInfo.securityLogLevel, '2')}">checked</c:if>/>${msgs.TX061}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="log${msgs.TX062}" name="securityLogLevel" data-toggle="checkbox" value="4" 
										        					   <c:if test="${fn:contains(securityLogListInfo.securityLogLevel, '4')}">checked</c:if>/>${msgs.TX062}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="log${msgs.TX063}" name="securityLogLevel" data-toggle="checkbox" value="8" 
										        					   <c:if test="${fn:contains(securityLogListInfo.securityLogLevel, '8')}">checked</c:if>/>${msgs.TX063}
										        			</label>
										        		</div>
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="log${msgs.TX064}" name="securityLogLevel" data-toggle="checkbox" value="16" 
										        					   <c:if test="${fn:contains(securityLogListInfo.securityLogLevel, '16')}">checked</c:if>/>${msgs.TX064}
										        			</label>
										        		</div>
									        		</div>
									        		<input type="text" style="display: none;" id="selectDateFilter" name="selectDateFilter" value="${securityLogListInfo.selectDateFilter}" >
											    </td>
											</tr>
										</tbody>
									</table>
		                       		<div class="searchHideBtn">
										<span class="searchHideText" data-toggle="tooltip" data-placement="left" title="${msgs.TX031}${msgs.TX121}">⇲</span>
									</div>
									<div class="search_text">* ${msgs.DI092}</div>
		                       		<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
	                       		</div>
		                       	
	                            <div class="mt-10">
	                          		<div class="listBox">
	                          			<div class="page_count">
										  	<div class="total_box">${msgs.TX033} <c:out value="${securityLogListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${securityLogListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="50" <c:out value="${securityLogListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>
												<option value="100" <c:out value="${securityLogListInfo.listCount eq '100'?'selected':''}"/>>100${msgs.TX032}</option>
												<option value="150" <c:out value="${securityLogListInfo.listCount eq '150'?'selected':''}"/>>150${msgs.TX032}</option>
												<option value="200" <c:out value="${securityLogListInfo.listCount eq '200'?'selected':''}"/>>200${msgs.TX032}</option>									
											</select>
										</div>
										
										<div class="tableSubDiv">
											<table class="table-bordered tableList" id="selectTable">
												<colgroup>
													<col width="3%" />
													<col width="4%" />
													<col width="4%" />
													<col width="4%" />
													<col width="4%" />
													<col width="6%" />
													<col width="4%" />
													<col width="4%" />
													<col width="4%" />
													<col width="10%" />
													<col width="5%" />
													<col width="4%" />
													<col width="10%" />
													<col width="5%" />
													<col width="4%" />
													<col width="4%" />
													<col width="12%" />
													<col width="10%" />
												</colgroup>
												<thead>
											          <tr class="title">
											            <th width="3%">No</th>
											            <th width="4%">${msgs.TX071}</th>
											            <th width="4%">${msgs.TX065}</th>
											            <th width="4%">${msgs.DI010}</th>
											            <th width="4%">${msgs.TX059}</th>
											            <th width="6%">${msgs.TX081}</th>
											            <th width="4%">${msgs.TX076}</th>
											            <th width="4%">${msgs.TX082}</th>
											            <th width="4%">
											            <c:if test="${securityLogListInfo.selectSecurityLogServer eq 2}">${msgs.TX083}</c:if>
											            <c:if test="${securityLogListInfo.selectSecurityLogServer eq 1}">${msgs.TX084}</c:if>
											            </th>
											            <th width="10%">${msgs.TX077}</th>
											            <th width="5%">${msgs.TX078}</th>
											            <th width="4%">
											            <c:if test="${securityLogListInfo.selectSecurityLogServer eq 2}">${msgs.TX085}</c:if>
											            <c:if test="${securityLogListInfo.selectSecurityLogServer eq 1}">${msgs.TX086}</c:if>
											            </th>
											            <th width="10%">${msgs.TX079}</th>
											            <th width="5%">${msgs.TX080}</th>
											            <th width="4%">${msgs.TX087}</th>
											            <th width="4%">${msgs.TX088}</th>
											            <th width="12%">${msgs.TX066}</th>
											            <th width="10%">${msgs.TX020} 
											            	<button class="filter_sort" value="${securityLogListInfo.selectDateFilter}"
											            		<c:if test="${empty securityLogListInfo.selectSecurityLogSessionId}">style="display: none;"</c:if> 
											            	>
											            		<c:choose>
																	<c:when test="${securityLogListInfo.selectDateFilter eq 1}">⥘</c:when>
																	<c:when test="${securityLogListInfo.selectDateFilter eq 2}">⥙</c:when>
																	<c:otherwise>⍊</c:otherwise>
																</c:choose>
															</button>
														</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${securityLogListInfo.count eq 0 }">
														<tr>
															<td colspan="16" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((securityLogListInfo.page - 1) * securityLogListInfo.listCount)}"/>
														<c:forEach var="securityLogList" items="${securityLogListInfo.securityLogList}" varStatus="log" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<c:choose>
																	<c:when test="${securityLogList.location eq 1}">
																		<td class="colorTdH">H->N</td>
																	</c:when>
																	<c:when test="${securityLogList.location eq 2}">
																		<td class="colorTdN">N->H</td>
																	</c:when>
																	<c:when test="${securityLogList.location eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${securityLogList.location}" /></td>
																	</c:otherwise>
																</c:choose>
																<td>
																	<c:out value="${securityLogList.node}" />
																</td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.type eq 1}">${msgs.TX057}</c:when>
																		<c:when test="${securityLogList.type eq 2}">${msgs.TX072}</c:when>
																		<c:when test="${securityLogList.type eq 3}">${msgs.TX073}</c:when>
																		<c:when test="${securityLogList.type eq 4}">${msgs.TX074}</c:when>
																		<c:when test="${securityLogList.type eq 5}">${msgs.TX064}</c:when>
																		<c:when test="${securityLogList.type eq 6}">${msgs.TX075}</c:when>
																		<c:when test="${securityLogList.type eq -1}"></c:when>
																		<c:otherwise><c:out value="${securityLogList.type}" /></c:otherwise>
																	</c:choose>
																</td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.level eq 1}">${msgs.TX060}</c:when>
																		<c:when test="${securityLogList.level eq 2}">${msgs.TX061}</c:when>
																		<c:when test="${securityLogList.level eq 4}">${msgs.TX062}</c:when>
																		<c:when test="${securityLogList.level eq 8}">${msgs.TX063}</c:when>
																		<c:when test="${securityLogList.level eq 16}">${msgs.TX064}</c:when>
																		<c:otherwise><c:out value="${securityLogList.level}" /></c:otherwise>
																	</c:choose>
																</td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.type > 4 and securityLogList.code eq 0}">${msgs.TX089}</c:when>
																		<c:when test="${securityLogList.type eq 2 and securityLogList.code eq 0}">${msgs.TX089}</c:when>
																		<c:when test="${securityLogList.type eq 2 and securityLogList.code eq 1}">${msgs.TX034}</c:when>
																		<c:when test="${securityLogList.type eq 2 and securityLogList.code eq 2}">${msgs.TX091}</c:when>
																		<c:when test="${securityLogList.type eq 5 and securityLogList.code eq 1}">${msgs.TX161}</c:when>
																		<c:when test="${securityLogList.type eq 5 and securityLogList.code eq 2}">${msgs.TX162}</c:when>
																		<c:when test="${securityLogList.type eq 6 and securityLogList.code eq 3}">${msgs.TX163}</c:when>
																		<c:when test="${securityLogList.type eq 6 and securityLogList.code eq 4}">${msgs.TX092}</c:when>
																		<c:when test="${securityLogList.type eq 6 and securityLogList.code eq 5}">${msgs.TX164}</c:when>
																		<c:when test="${securityLogList.type eq 6 and securityLogList.code eq 12 or securityLogList.code eq 13}">${msgs.TX155}</c:when>
																		<c:when test="${securityLogList.type eq 6 and securityLogList.code >= 256 and securityLogList.code < 768}">${msgs.TX165}</c:when>
																		<c:when test="${securityLogList.type eq 6 and securityLogList.code >= 768 and securityLogList.code < 1024}">${msgs.TX166}</c:when>
																		<c:when test="${securityLogList.type eq 6 and securityLogList.code >= 1024 and securityLogList.code < 1536}">${msgs.TX167}</c:when>
																		<c:when test="${securityLogList.type eq 6 and securityLogList.code >= 1536 and securityLogList.code < 4095}">${msgs.TX168}</c:when>
																		<c:when test="${securityLogList.type eq 6 and securityLogList.code > 4095}">${msgs.TX169}</c:when>
																		<c:otherwise></c:otherwise>
																	</c:choose>
																	<c:if test="${securityLogList.code > 0}">(${securityLogList.code})</c:if>
																</td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.session_id eq -1}"></c:when>
																		<c:otherwise><c:out value="${securityLogList.session_id}" /></c:otherwise>
																	</c:choose>
																</td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.permission eq 3}">${msgs.TX093}</c:when>
																		<c:when test="${securityLogList.permission eq 2}">${msgs.TX094}</c:when>
																		<c:when test="${securityLogList.permission eq 1}">${msgs.TX095}</c:when>
																		<c:when test="${securityLogList.permission eq -1}"></c:when>
																		<c:otherwise><c:out value="${securityLogList.permission}" /></c:otherwise>
																	</c:choose>
																</td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.src_protocol eq -1}"></c:when>
																		<c:otherwise>
																			<c:set var="srcProtocolChk" value="0" />
																			<c:forEach var="srcProtocolList" items="${securityLogListInfo.srcProtocolList}" varStatus="srcProtocol" >
																				<c:if test="${securityLogList.src_protocol eq srcProtocolList.key_code}">
																					<c:out value="${srcProtocolList.msg_code}" />
																					<c:set var="srcProtocolChk" value="1" />
																				</c:if>
																			</c:forEach>
																			<c:if test="${srcProtocolChk ne 1}"><c:out value="${securityLogList.src_protocol}" /></c:if>
																		</c:otherwise>
																	</c:choose>
																</td>
																<td><c:out value="${securityLogList.src_ip}" /></td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.proxy_port eq -1}"></c:when>
																		<c:otherwise><c:out value="${securityLogList.proxy_port}" /></c:otherwise>
																	</c:choose>
																</td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.dst_protocol eq -1}"></c:when>
																		<c:otherwise>
																			<c:set var="dstProtocolChk" value="0" />
																			<c:forEach var="dstProtocolList" items="${securityLogListInfo.dstProtocolList}" varStatus="dstProtocol" >
																				<c:if test="${securityLogList.dst_protocol eq dstProtocolList.key_code}">
																					<c:out value="${dstProtocolList.msg_code}" />
																					<c:set var="dstProtocolChk" value="1" />
																				</c:if>
																			</c:forEach>
																			<c:if test="${dstProtocolChk ne 1}">
																				<c:out value="${securityLogList.dst_protocol}" />
																			</c:if>
																		</c:otherwise>
																	</c:choose>
																</td>
																<td><c:out value="${securityLogList.dst_ip}" /></td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.dst_port eq -1}"></c:when>
																		<c:otherwise><c:out value="${securityLogList.dst_port}" /></c:otherwise>
																	</c:choose>
																</td>
																<td>
																	<c:choose>
																		<c:when test="${securityLogList.tx_bytes eq -1}"></c:when>
																		<c:otherwise><c:out value="${securityLogList.tx_bytes}" /></c:otherwise>
																	</c:choose>
																</td>
																<td>
																<c:choose>
																	<c:when test="${securityLogList.rx_bytes eq -1}"></c:when>
																	<c:otherwise><c:out value="${securityLogList.rx_bytes}" /></c:otherwise>
																</c:choose>
																</td>
																<td><c:out value="${securityLogList.message}" /></td>
																<td><c:out value="${securityLogList.timestamp}" /></td>
															</tr>
															<tr id="selecetList" class="hide">
															</tr>
															<c:set var="index" value="${index+1}"/>
														</c:forEach>
													</c:otherwise>
												</c:choose>
												</tbody>
											</table>
	                          			</div>
										
										<div class="pagingWrap">
											<c:if test="${securityLogListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${securityLogListInfo.count}" pg="${securityLogListInfo.page}"
														groupSize="${securityLogListInfo.listCount}" pagingSize="10"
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
			          	</div>
					</section>
				</form>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="securityLogWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">${msgs.LO023}</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">${msgs.LO024}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@ include file="/WEB-INF/includes/footer.jsp" %>
		</div>
	</body>
</html>