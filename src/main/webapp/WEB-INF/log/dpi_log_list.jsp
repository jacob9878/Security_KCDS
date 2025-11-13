<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/log/dpi_log.js"></script>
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
				<form id="dpiLogForm" action="dpiLog" method="POST" onsubmit="return false">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${dpiLogListInfo.page}"/>
					<input type="hidden" id="errCode" name="errCode" value="${dpiLogListInfo.errCode}"/>
					<input type="hidden" id="exportTag" name="exportTag"/>
					<input type="hidden" id="selectHideBtn" name="selectHideBtn" value="${dpiLogListInfo.selectHideBtn}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN005}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN050}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN050}</h3>
							<div class="excelDiv">
								<span id="dpiLogExportBtn" class="iconBtn exportBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX012}"></span>
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table dpiTable">
										<tbody>
											<tr>
												<th>${msgs.DI009}</th>
											    <td>
													<select id="selectServer" name="selectServer" class="form-control form-control5">
													  <option value="1" <c:if test="${dpiLogListInfo.selectServer eq 1}">selected</c:if>>${msgs.MN034}</option>
													  <option value="2" <c:if test="${dpiLogListInfo.selectServer eq 2}">selected</c:if>>${msgs.MN035}</option>
													</select>
											    </td>
											    <th>${msgs.TX071}</th>
											    <td>
													<select id="selectLocation" name="selectLocation" class="form-control form-control5">
														<option value="-1">${msgs.TX033}</option>
													  	<option value="1" <c:if test="${dpiLogListInfo.selectLocation eq 1}">selected</c:if>>H->N</option>
													  	<option value="2" <c:if test="${dpiLogListInfo.selectLocation eq 2}">selected</c:if>>N->H</option>
													</select>
											    </td>
											    <th>${msgs.DI010}</th>
											    <td>
													<div class="form-control form-control2" id="selectTypeGrp" style="width: 100%;">
														<div class="selectSecurityLogTypeDiv">
									        				<label>
										        				<input type="checkbox" id="allType" name="selectType" data-toggle="checkbox" value="" 
									        					   <c:if test="${(not empty dpiLogListInfo.selectType and fn:length(dpiLogListInfo.selectType) > 20)
           																		  or (dpiLogListInfo.selectType eq '')}">checked</c:if>/>${msgs.TX036}
										        			</label>
										        		</div>
														<c:forEach var="typeList" items="${dpiLogListInfo.typeList}" varStatus="type" >
									        				<div class="selectSecurityLogTypeDiv">
																<label>
											        				<input type="checkbox" id="select${typeList.msg_code}" name="selectType" data-toggle="checkbox" value="${typeList.key_code}" 
																	<c:forEach items="${fn:split(dpiLogListInfo.selectType,',')}" var="type"> 
																		<c:if test="${type == typeList.key_code}">checked</c:if> 
																	</c:forEach>/>
																	<c:choose>
																        <c:when test="${msgs[typeList.msg_code] != null}">
																            ${msgs[typeList.msg_code]}
																        </c:when>
																        <c:otherwise>
																        	${typeList.msg_code}
																        </c:otherwise>
																    </c:choose>
											        			</label>
										        			</div>
														</c:forEach>
									        		</div>
											    </td>
											</tr>
											<tr>
												<th>${msgs.TX076}</th>
											    <td>
											    	<input class="form-control form-control5" type="text" id="selectSessionId" name="selectSessionId" value="${dpiLogListInfo.selectSessionId}" >
											    </td>
												<th>${msgs.TX081}</th>
											    <td>
											    	<div class="form-control form-control2" id="selectTypeGrp" style="width: 100%;">
											    		<div class="selectSecurityLogTypeDiv">
									        				<label>
										        				<input type="checkbox" id="allCode" name="selectCode" data-toggle="checkbox" value="" 
									        					   <c:if test="${(not empty dpiLogListInfo.selectCode and fn:length(dpiLogListInfo.selectCode) > 14)
	          																		  or (dpiLogListInfo.selectCode eq '')}">checked</c:if>/>${msgs.TX036}
										        			</label>
										        		</div>
														<c:forEach var="codeList" items="${dpiLogListInfo.codeList}" varStatus="code" >
									        				<div class="selectSecurityLogTypeDiv">
																<label>
											        				<input type="checkbox" id="select${codeList.msg_code}" name="selectCode" data-toggle="checkbox" value="${codeList.key_code}" 
																	<c:forEach items="${fn:split(dpiLogListInfo.selectCode,',')}" var="code"> 
																		<c:if test="${code == codeList.key_code}">checked</c:if> 
																	</c:forEach>/>
																	<c:choose>
																        <c:when test="${msgs[codeList.msg_code] != null}">
																            ${msgs[codeList.msg_code]}
																        </c:when>
																        <c:otherwise>
																        	${codeList.msg_code}
																        </c:otherwise>
																    </c:choose>
											        			</label>
										        			</div>
														</c:forEach>
													</div>
												</td>
												<th>${msgs.TX059}</th>
												<td>
													<div class="form-control form-control2" id="selectSecurityLogLog" style="width: 100%;">
									        			<div class="selectSecurityLogTypeDiv">
										        			<label>
										        				<input type="checkbox" id="allLevel" name="selectLevel" data-toggle="checkbox" value="" 
										        					  <c:if test="${(not empty dpiLogListInfo.selectLevel and fn:length(dpiLogListInfo.selectLevel) > 8)
           																		  or (dpiLogListInfo.selectLevel eq '')}">checked</c:if>/>${msgs.TX036}
										        			</label>
										        		</div>
										        		<c:forEach var="levelList" items="${dpiLogListInfo.levelList}" varStatus="level" >
									        				<div class="selectSecurityLogTypeDiv">
																<label>
											        				<input type="checkbox" id="select${levelList.msg_code}" name="selectLevel" data-toggle="checkbox" value="${levelList.key_code}" 
																	<c:forEach items="${fn:split(dpiLogListInfo.selectLevel,',')}" var="level"> 
																		<c:if test="${level == levelList.key_code}">checked</c:if> 
																	</c:forEach>/>
																	<c:choose>
																        <c:when test="${msgs[levelList.msg_code] != null}">
																            ${msgs[levelList.msg_code]}
																        </c:when>
																        <c:otherwise>
																        	${levelList.msg_code}
																        </c:otherwise>
																    </c:choose>
											        			</label>
										        			</div>
														</c:forEach>
									        		</div>
											    </td>
											</tr>
											<tr>
												<th class="securityLogTh">${msgs.TX020}</th>
											    <td>
											    	<input class="form-control form-control3" type="text" id="reservation" name="selectDate" value="${dpiLogListInfo.selectDate}">
											    </td>
											    <th class="securityLogTh">${msgs.TX107}</th>
											    <td>
											    	<select id="selectProtocol" name="selectProtocol" class="form-control form-control5">
														<option value="">${msgs.TX033}</option>
													  	<c:forEach var="protocolList" items="${dpiLogListInfo.protocolList}" varStatus="protocol" >
														    <option value="${protocolList.key_code}" <c:if test="${dpiLogListInfo.selectProtocol eq protocolList.key_code}">selected</c:if>>
															    <c:choose>
															        <c:when test="${msgs[protocolList.msg_code] != null}">
															            ${msgs[protocolList.msg_code]}
															        </c:when>
															        <c:otherwise>
															        	${protocolList.msg_code}
															        </c:otherwise>
															    </c:choose>
														    </option>
														</c:forEach>
													</select>
											    </td>
												<th class="securityLogTh">${msgs.TX066}</th>
											    <td>
											    	<input class="form-control form-control6" type="text" id="selectDetail" name="selectDetail" value="${dpiLogListInfo.selectDetail}">
											    </td>
												<th class="securityLogTh">${msgs.TX070}</th>
											    <td>
											    	<input class="form-control form-control6" type="text" id="selectFilename" name="selectFilename" value="${dpiLogListInfo.selectFilename}" >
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
										  	<div class="total_box">${msgs.TX033} <c:out value="${dpiLogListInfo.count}" /></div>
										  	
										  	<select class="page_box" id="pageNumList" name="listCount">
												<option value="10" <c:out value="${dpiLogListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
												<option value="50" <c:out value="${dpiLogListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>
												<option value="100" <c:out value="${dpiLogListInfo.listCount eq '100'?'selected':''}"/>>100${msgs.TX032}</option>
												<option value="150" <c:out value="${dpiLogListInfo.listCount eq '150'?'selected':''}"/>>150${msgs.TX032}</option>
												<option value="200" <c:out value="${dpiLogListInfo.listCount eq '200'?'selected':''}"/>>200${msgs.TX032}</option>									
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
													<col width="10%" />
													<col width="%" />
													<col width="14%" />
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
											            <th width="4%">${msgs.TX107}</th>
											            <th width="10%">${msgs.TX040}</th>
											            <th width="%">${msgs.TX066}</th>
											            <th width="14%">${msgs.TX070}</th>
											            <th width="10%">${msgs.TX020}</th>
											          </tr>
											      </thead>
											      <tbody>
												<c:choose>
													<c:when test="${dpiLogListInfo.count eq 0 }">
														<tr>
															<td colspan="16" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:set var="index" value="${1 + ((dpiLogListInfo.page - 1) * dpiLogListInfo.listCount)}"/>
														<c:forEach var="dpiLogList" items="${dpiLogListInfo.dpiLogList}" varStatus="log" >
															<tr>	
																<td><c:out value="${index}" /></td>
																<c:choose>
																	<c:when test="${dpiLogList.location eq 1}">
																		<td class="colorTdH">H->N</td>
																	</c:when>
																	<c:when test="${dpiLogList.location eq 2}">
																		<td class="colorTdN">N->H</td>
																	</c:when>
																	<c:when test="${dpiLogList.location eq -1}">
																		<td></td>
																	</c:when>
																	<c:otherwise>
																		<td><c:out value="${dpiLogList.location}" /></td>
																	</c:otherwise>
																</c:choose>
																<td>
																	<c:out value="${dpiLogList.node}" />
																</td>
																<td>
																	<c:forEach var="typeList" items="${dpiLogListInfo.typeList}" varStatus="type" >
																		<c:if test="${dpiLogList.type eq typeList.key_code}">
																			<c:choose>
																		        <c:when test="${msgs[typeList.msg_code] != null}">
																		            ${msgs[typeList.msg_code]}
																		        </c:when>
																		        <c:otherwise>
																		        	${typeList.msg_code}
																		        </c:otherwise>
																		    </c:choose>
																		</c:if>
																	</c:forEach>
																</td>
																<td>
																	<c:forEach var="levelList" items="${dpiLogListInfo.levelList}" varStatus="level" >
																		<c:if test="${dpiLogList.level eq levelList.key_code}">
																			<c:choose>
																		        <c:when test="${msgs[levelList.msg_code] != null}"> 
																		            ${msgs[levelList.msg_code]}
																		        </c:when>
																		        <c:otherwise>
																		        	${levelList.msg_code}
																		        </c:otherwise>
																		    </c:choose>
																		</c:if>
																	</c:forEach>
																</td>
																<td>
																	<c:forEach var="codeList" items="${dpiLogListInfo.codeList}" varStatus="code" >
																		<c:if test="${dpiLogList.code eq codeList.key_code}">
																			<c:choose>
																		        <c:when test="${msgs[codeList.msg_code] != null}"> 
																		            ${msgs[codeList.msg_code]}
																		        </c:when>
																		        <c:otherwise>
																		        	${codeList.msg_code}
																		        </c:otherwise>
																		    </c:choose>
																		</c:if>
																	</c:forEach>
																	<c:if test="${dpiLogList.code > 100}">${msgs.TX007}(${dpiLogList.code})</c:if>
																</td>
																<td>
																	<c:choose>
																		<c:when test="${dpiLogList.session_id eq -1}"></c:when>
																		<c:otherwise><c:out value="${dpiLogList.session_id}" /></c:otherwise>
																	</c:choose>
																</td>
																<td>
																	<c:choose>
																		<c:when test="${dpiLogList.protocol eq -1}"></c:when>
																		<c:otherwise>
																			<c:set var="protocolChk" value="0" />
																			<c:forEach var="protocolList" items="${dpiLogListInfo.protocolList}" varStatus="protocol" >
																				<c:if test="${dpiLogList.protocol eq protocolList.key_code}">
																					<c:out value="${protocolList.msg_code}" />
																					<c:set var="srcProtocolChk" value="1" />
																				</c:if>
																			</c:forEach>
																		</c:otherwise>
																	</c:choose>
																</td>
																<td><c:out value="${dpiLogList.version}" /></td>
																<td><c:out value="${dpiLogList.detail}" /></td>
																<td><c:out value="${dpiLogList.filename}" /></td>
																<td><c:out value="${dpiLogList.timestamp}" /></td>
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
											<c:if test="${dpiLogListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${dpiLogListInfo.count}" pg="${dpiLogListInfo.page}"
														groupSize="${dpiLogListInfo.listCount}" pagingSize="10"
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
			<%@ include file="/WEB-INF/includes/modal.jsp" %>
			<%@ include file="/WEB-INF/includes/footer.jsp" %>
		</div>
	</body>
</html>