<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/policy/snat_ip.js"></script>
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
						<li><a href="#"><span>/ ${msgs.MN045}</span></a></li>
					</ol>
						
					<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
				</section>
					
				<section class="content">
					<ul class="nav menu-tab">
						 <li class="nav-item active">
						   <a id="tabsnatip" class="nav-link active" data-toggle="tab" href="#snatip">${msgs.MN045}</a>
						 </li>
						 <c:if test="${userlevel eq 999}">
							 <li class="nav-item">
							   <a id="tabnasnatip" class="nav-link" data-toggle="tab" href="#nasnatip">${msgs.MN035}</a>
							 </li>
							 <li class="nav-item">
							   <a id="tabcdssnatip" class="nav-link" data-toggle="tab" href="#cdssnatip">${msgs.MN034}</a>
							 </li>
						 </c:if>
					</ul>
						
					<div class="excelDiv tabDiv">
						<span id="snatIpSyncBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
						<input type="hidden" id="tabId" name="tabId" value="${tabId}"/>
						<input type="hidden" id="syncTag" name="syncTag" value="${syncTag}"/>
					</div>
						
					<div class="box-body tab-pane fade show active in" id="snatip">
						<form id="snatIpForm" action="snatIp" method="POST">
						<input type="hidden" id="page" name="page" value="${snatIpListInfo.page}"/>
						<input type="hidden" name="tabId" value="${tabId}"/>
						<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
		                     <div class="content">
		                       	<div class="tableDiv">
		                       		<table class="table">
										<tbody>
											<tr>
												<th>${msgs.TX038}</th>
												<td>
													<select id="selectSnatIpLocation" name="selectSnatIpLocation" class="form-control">
														<option value="0">${msgs.TX036}</option>
														<option value="1" <c:if test="${snatIpListInfo.selectSnatIpLocation eq 1}">selected</c:if>>H</option>
														<option value="2" <c:if test="${snatIpListInfo.selectSnatIpLocation eq 2}">selected</c:if>>N</option>						
													</select>
												</td>
												<th>${msgs.TX098}</th>
												<td>
													<select id="selectSnatIpEnable" name="selectSnatIpEnable" class="form-control">
														<option value="-1">${msgs.TX036}</option>
														<option value="1" <c:if test="${snatIpListInfo.selectSnatIpEnable eq 1}">selected</c:if>>${msgs.TX099}</option>
														<option value="0" <c:if test="${snatIpListInfo.selectSnatIpEnable eq 0}">selected</c:if>>${msgs.TX100}</option> 
													</select>
												</td>
												<th>${msgs.TX220}</th>
												<td>
													<input class="form-control" type="text" id="inputSourceIp" name="inputSourceIp" value="${snatIpListInfo.inputSourceIp}">
												</td>
												<th>${msgs.TX222}</th>
												<td>
													<input class="form-control" type="text" id="inputNATIp" name="inputNATIp" value="${snatIpListInfo.inputNATIp}">
												</td>
												<th>${msgs.TX101}</th>
												<td>
													<input class="form-control" type="text" id="inputName" name="inputName" value="${snatIpListInfo.inputName}">
												</td>
											</tr>
										</tbody>
									</table>
			                       	
			                       	<div class="search_btn">
										<button class="btn" onclick="search()">${msgs.TX031}</button>
									</div>
		                       	</div>
			                       	
		                            <div class="mt-10">
		                            	<div class="btnDiv">
				                            <span id="snatIpRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
				                            <span id="snatIpModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
					              			<span id="snatIpDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
		                            	</div>
		                            	
		                          		<div class="listBox">
		                          			<div class="page_count">
											  	<div class="total_box">Total <c:out value="${snatIpListInfo.count}" /></div>
											  	
											  	<select class="page_box" id="pageNumList" name="listCount">
													<option value="10" <c:out value="${snatIpListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
													<option value="20" <c:out value="${snatIpListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
													<option value="30" <c:out value="${snatIpListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
													<option value="40" <c:out value="${snatIpListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
													<option value="50" <c:out value="${snatIpListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
												</select>
											</div>
											
											<div class="tableSubDiv">
												<table class="table-bordered tableList" id="selectTable">
													<colgroup>
														<col width="1%" />
														<col width="4%" />
														<col width="5%" />
														<col width="5%" />
														<col width="15%" />
														<col width="15%" />
														<col width="20%" />
													</colgroup>
													<thead>
												          <tr class="title">
												          	<th width="1%">&nbsp;</th>
												            <th width="4%">No</th>
												            <th width="5%">${msgs.TX038}</th>
												            <th width="5%">${msgs.TX098}</th>
												            <th width="15%">${msgs.TX220}</th>
												            <th width="15%">${msgs.TX222}</th>
												            <th width="20%">${msgs.TX101}</th>
												          </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${snatIpListInfo.count eq 0 }">
															<tr>
																<td colspan="7" class="nosearch_row">${msgs.TX022}</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:set var="index" value="${1 + ((snatIpListInfo.page - 1) * snatIpListInfo.listCount)}"/>
															<c:forEach var="snatIpList" items="${snatIpListInfo.snatIpList}" varStatus="policy" >
																<tr id="row-${index}" onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectSnatIpIdx')">	
																	<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectSnatIpIdx" value="${snatIpList.idx}"></td>
																	<td><c:out value="${index}" /></td>
																	<c:if test="${snatIpList.location eq '1'}">
																		<td class="colorTdH">H</td>
																	</c:if>
																	<c:if test="${snatIpList.location eq '2'}">
																		<td class="colorTdN">N</td>
																	</c:if>
																	<c:if test="${snatIpList.enabled eq '0'}">
																		<td>${msgs.TX100}</td>
																	</c:if>
																	<c:if test="${snatIpList.enabled eq '1'}">
																		<td>${msgs.TX099}</td>
																	</c:if>
																	<td><c:out value="${snatIpList.org_ip}" /></td>
																	<td><c:out value="${snatIpList.nat_ip}" /></td>
																	<td><c:out value="${snatIpList.label}" /></td>
																</tr>
																<c:set var="index" value="${index+1}"/>
															</c:forEach>
														</c:otherwise>
													</c:choose>
													</tbody>
												</table>
											</div>
											
											<div class="pagingWrap">
												<c:if test="${snatIpListInfo.count ne 0}">
													<div class="paging">
														<navi:pager totalCnt="${snatIpListInfo.count}" pg="${snatIpListInfo.page}"
															groupSize="${snatIpListInfo.listCount}" pagingSize="10"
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
			          	
			          	<div class="box-body tab-pane fade" id="nasnatip" >
				          	<form id="naSnatIpForm" action="snatIp" method="POST">
				          		<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
				          		<input type="hidden" id="naPage" name="naPage" value="${snatIpListInfo.naPage}"/>
				          		<input type="hidden" name="tabId" value="${tabId}"/>
			                       	<div class="content">
			                       		<div class="tableDiv">
			                       			<table class="table">
												<tbody>
													<tr>
														<th>${msgs.TX038}</th>
													    <td><select id="selectNaSnatIpLocation" name="selectNaSnatIpLocation" class="form-control">
																<option value="0">${msgs.TX036}</option>
															  	<option value="1" <c:if test="${snatIpListInfo.selectNaSnatIpLocation eq 1}">selected</c:if>>H</option>
															  	<option value="2" <c:if test="${snatIpListInfo.selectNaSnatIpLocation eq 2}">selected</c:if>>N</option>
															</select></td>
													    <th>사용여부</th>
														<td>
															<select id="selectNaSnatIpEnable" name="selectNaSnatIpEnable" class="form-control">
																<option value="-1">${msgs.TX098}</option>
																<option value="1" <c:if test="${snatIpListInfo.selectNaSnatIpEnable eq 1}">selected</c:if>>사용</option>
																<option value="0" <c:if test="${snatIpListInfo.selectNaSnatIpEnable eq 0}">selected</c:if>>미사용</option> 
															</select>
														</td>
														<th>${msgs.TX220}</th>
														<td>
															<input class="form-control" type="text" id="inputNaSourceIp" name="inputNaSourceIp" value="${snatIpListInfo.inputNaSourceIp}">
														</td>
														<th>${msgs.TX222}</th>
														<td>
															<input class="form-control" type="text" id="inputNaNATIp" name="inputNaNATIp" value="${snatIpListInfo.inputNaNATIp}">
														</td>
														<th>${msgs.TX101}</th>
														<td>
															<input class="form-control" type="text" id="inputNaName" name="inputNaName" value="${snatIpListInfo.inputNaName}">
														</td>
													</tr>
												</tbody>
											</table>
				                       	
				                       		<div class="search_btn">
												<button class="btn" onclick="search()">${msgs.TX031}</button>
											</div>
			                       		</div>
				                       	
			                            <div class="mt-10">
					                            <div class="btnDiv">
					                            	<span id="naSnatIpRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
							                        <span id="naSnatIpModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
								              		<span id="naSnatIpDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
		                            			</div>
			                            	
			                            	
			                          		<div class="listBox">
			                          			<div class="page_count">
												  	<div class="total_box">${msgs.TX033} <c:out value="${naSnatIpListInfo.naCount}" /></div>
												  	
												  	<select class="page_box" id="naPageNumList" name="naListCount">
														<option value="10" <c:out value="${snatIpListInfo.naListCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
														<option value="20" <c:out value="${snatIpListInfo.naListCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
														<option value="30" <c:out value="${snatIpListInfo.naListCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
														<option value="40" <c:out value="${snatIpListInfo.naListCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
														<option value="50" <c:out value="${snatIpListInfo.naListCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
													</select>
												</div>
												
												<div class="tableSubDiv">
													<table class="table-bordered tableList" id="selectTable">
														<colgroup>
															<col width="1%" />
															<col width="4%" />
															<col width="5%" />
															<col width="5%" />
															<col width="15%" />
															<col width="15%" />
															<col width="20%" />
														</colgroup>
														<thead>
													        <tr class="title">
													          	<th width="1%">&nbsp;</th>
													            <th width="4%">No</th>
													            <th width="5%">${msgs.TX038}</th>
													            <th width="5%">${msgs.TX098}</th>
													            <th width="15%">${msgs.TX220}</th>
													            <th width="15%">${msgs.TX222}</th>
													            <th width="20%">${msgs.TX101}</th>
												          	</tr>
													     </thead>
													     <tbody>
															 <c:choose>
																<c:when test="${snatIpListInfo.naCount eq 0 }">
																	<tr>
																		<td colspan="7" class="nosearch_row">${msgs.TX022}</td>
																	</tr>
																</c:when>
																<c:otherwise>
																	<c:set var="index" value="${1 + ((snatIpListInfo.naPage - 1) * snatIpListInfo.naListCount)}"/>
																	<c:forEach var="naSnatIpList" items="${snatIpListInfo.naSnatIpList}" varStatus="policy" >
																		<tr id="row-${index}" onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectNaSnatIpIdx')">	
																			<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectNaSnatIpIdx" value="${naSnatIpList.idx}"></td>
																			<td><c:out value="${index}" /></td>
																			<c:if test="${naSnatIpList.location eq '1'}">
																				<td class="colorTdH">H</td>
																			</c:if>
																			<c:if test="${naSnatIpList.location eq '2'}">
																				<td class="colorTdN">N</td>
																			</c:if>
																			<c:if test="${naSnatIpList.enabled eq '0'}">
																				<td>${msgs.TX100}</td>
																			</c:if>
																			<c:if test="${naSnatIpList.enabled eq '1'}">
																				<td>${msgs.TX099}</td>
																			</c:if>
																			<td><c:out value="${naSnatIpList.org_ip}" /></td>
																			<td><c:out value="${naSnatIpList.nat_ip}" /></td>
																			<td><c:out value="${naSnatIpList.label}" /></td>
																		</tr>
																		<c:set var="index" value="${index+1}"/>
																	</c:forEach>
																</c:otherwise>
															</c:choose>
														</tbody>
													</table>
												</div>
												
												<div class="pagingWrap">
													 <c:if test="${snatIpListInfo.naCount ne 0}">
														<div class="paging">
															<navi:pager totalCnt="${snatIpListInfo.naCount}" pg="${snatIpListInfo.naPage}"
																groupSize="${snatIpListInfo.naListCount}" pagingSize="10"
																jsFuncNm="naGoPage"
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
			          	<div class="box-body tab-pane fade" id="cdssnatip" >
			          		<form id="cdsSnatIpForm" action="snatIp" method="POST">
			          			<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
								<input type="hidden" id="cdsPage" name="cdsPage" value="${snatIpListInfo.cdsPage}"/>
								<input type="hidden" name="tabId" value="${tabId}"/>
			          			<div class="content">
			          				<div class="tableDiv">
			          					<table class="table">
			          						<tbody>
			          							<tr>
													<th>${msgs.TX038}</th>
												    <td><select id="selectCdsSnatIpLocation" name="selectCdsSnatIpLocation" class="form-control">
															<option value="0">${msgs.TX036}</option>
														  	<option value="1" <c:if test="${snatIpListInfo.selectCdsSnatIpLocation eq 1}">selected</c:if>>H</option>
														  	<option value="2" <c:if test="${snatIpListInfo.selectCdsSnatIpLocation eq 2}">selected</c:if>>N</option>
														</select></td>
												     <th>${msgs.TX098}</th>
													 <td>
														<select id="selectCdsSnatIpEnable" name="selectCdsSnatIpEnable" class="form-control">
															<option value="-1">${msgs.TX036}</option>
															<option value="1" <c:if test="${snatIpListInfo.selectCdsSnatIpEnable eq 1}">selected</c:if>>${msgs.TX099}</option>
															<option value="0" <c:if test="${snatIpListInfo.selectCdsSnatIpEnable eq 0}">selected</c:if>>${msgs.TX100}</option> 
														</select>
													</td>
													<th>${msgs.TX219}</th>
													<td>
														<input class="form-control" type="text" id="inputCdsSourceIp" name="inputCdsSourceIp" value="${snatIpListInfo.inputCdsSourceIp}">
													</td>
													<th>${msgs.TX221}</th>
													<td>
														<input class="form-control" type="text" id="inputCdsNATIp" name="inputCdsNATIp" value="${snatIpListInfo.inputCdsNATIp}">
													</td>
													<th>${msgs.TX101}</th>
													<td>
														<input class="form-control" type="text" id="inputCdsName" name="inputCdsName" value="${snatIpListInfo.inputCdsName}">
													</td>
												</tr>
			          						</tbody>				
			          					</table>
			          					<div class="search_btn">
											<button class="btn" onclick="search()">${msgs.TX031}</button>
										</div>
			          				</div>
			          				<div class="mt-10">
			          					<div class="btnDiv">
					                        <span id="cdsSnatIpRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
					                        <span id="cdsSnatIpModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
						              		<span id="cdsSnatIpDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
			                            </div>
			                            <div class="listBox">
			                            	<div class="page_count">
											<div class="total_box">Total <c:out value="${snatIpListInfo.cdsCount}" /></div>  	
												<select class="page_box" id="cdsPageNumList" name="cdsListCount">
													<option value="10" <c:out value="${snatIpListInfo.cdsListCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
													<option value="20" <c:out value="${snatIpListInfo.cdsListCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
													<option value="30" <c:out value="${snatIpListInfo.cdsListCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
													<option value="40" <c:out value="${snatIpListInfo.cdsListCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
													<option value="50" <c:out value="${snatIpListInfo.cdsListCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
												</select>
											</div>
											<div class="tableSubDiv">
												<table class="table-bordered tableList" id="selectTable">
													<colgroup>
														<col width="1%" />
														<col width="4%" />
														<col width="5%" />
														<col width="5%" />
														<col width="15%" />
														<col width="15%" />
														<col width="20%" />
													</colgroup>
													<thead>
												          <tr class="title">
												          	<th width="1%">&nbsp;</th>
												            <th width="4%">No</th>
												            <th width="5%">${msgs.TX038}</th>
												            <th width="5%">${msgs.TX098}</th>
												            <th width="15%">${msgs.TX219}</th>
												            <th width="15%">${msgs.TX221}</th>
												            <th width="20%">${msgs.TX101}</th>
												          </tr>
												     </thead>
													 <tbody>
														<c:choose>
															<c:when test="${snatIpListInfo.cdsCount eq 0 }">
																<tr>
																	<td colspan="7" class="nosearch_row">${msgs.TX022}</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="${1 + ((snatIpListInfo.cdsPage - 1) * snatIpListInfo.cdsListCount)}"/>
																<c:forEach var="cdsSnatIpList" items="${snatIpListInfo.cdsSnatIpList}" varStatus="policy" >
																	<tr id="row-${index}" onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectCdsSnatIpIdx')">	
																		<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectCdsSnatIpIdx" value="${cdsSnatIpList.idx}"></td>
																		<td><c:out value="${index}" /></td>
																		<c:if test="${cdsSnatIpList.location eq '1'}">
																			<td class="colorTdH">H</td>
																		</c:if>
																		<c:if test="${cdsSnatIpList.location eq '2'}">
																			<td class="colorTdN">N</td>
																		</c:if>										
																		<c:if test="${cdsSnatIpList.enabled eq '0'}">
																			<td>${msgs.TX100}</td>
																		</c:if>
																		<c:if test="${cdsSnatIpList.enabled eq '1'}">
																			<td>${msgs.TX099}</td>
																		</c:if>
																		<td><c:out value="${cdsSnatIpList.org_ip}" /></td>
																		<td><c:out value="${cdsSnatIpList.nat_ip}" /></td>
																		<td><c:out value="${cdsSnatIpList.label}" /></td>
																	</tr>
																	<c:set var="index" value="${index+1}"/>
																</c:forEach>
															</c:otherwise>
														</c:choose>
													</tbody>
												</table>
											</div>
											<div class="pagingWrap">
												<c:if test="${snatIpListInfo.cdsCount ne 0}">
													<div class="paging">
														<navi:pager totalCnt="${snatIpListInfo.cdsCount}" pg="${snatIpListInfo.cdsPage}"
															groupSize="${snatIpListInfo.cdsListCount}" pagingSize="10"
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
			<!-------------------------------------------------------- Modal 팝업 창 영역 ----------------------------------------------------------------------------------------------->			
			<!-- 1. snat-ip 관리 : 등록/수정 Modal -->
			<div class="modal fade" id="snatModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.TX223} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX038} </span>
			        		<select class="form-control modalInput" id="modalSelectLocation" name="modalSelectLocation">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="1">H</option>
							  	<option value="2">N</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX098}</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalSelectEnable" name="modalSelectEnable" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX101}</span>
			        		<input class="form-control modalInput" type="text" id="modalLabel"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX219}</span>
			        		<input class="form-control modalInput" type="text" id="modalSourceIp" name="modalSourceIp" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX221}</span>
			        		<input class="form-control modalInput" type="text" id="modalNatIp" name="modalNatIp" />
			        	</li>
			        	<li>
			        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030} : <span></span></p>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="modalRegistBtn()" data-dismiss="modal">${msgs.TX008}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="snatIpWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">${msgsg.TX223} ${msgs.DI007}</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* ${msgs.DI063}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="snatDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalDelMsg">${msgs.DI005}</p>
			      	<ul class="modalDelSubMsgDiv">
			      		<li class="modalDelSubMsg">* ${msgs.DI006}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 동기화 Modal -->
			<div class="modal fade" id="snatSyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_help.png" />
			      	<p class="modalSyncMsg">${msgs.DI028}</p>
			      	<ul class="modalSyncSubMsgDiv">
			      		<li class="modalSyncSubMsg">* ${msgs.DI029}</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalSyncBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>