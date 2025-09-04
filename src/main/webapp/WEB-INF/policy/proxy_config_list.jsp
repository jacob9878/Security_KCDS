<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/policy/proxy_config.js"></script>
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
						<li><a href="#"><span>/ ${msgs.MN044}</span></a></li>
					</ol>
						
					<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
				</section>
					
				<section class="content">
					<ul class="nav menu-tab">
						 <li class="nav-item active">
						   <a id="tabcommonproxy" class="nav-link active" data-toggle="tab" href="#commonproxy">${msgs.MN044}</a>
						 </li>
						 <c:if test="${userlevel eq 999}">
							 <li class="nav-item">
							   <a id="tabnaproxy" class="nav-link" data-toggle="tab" href="#naproxy">${msgs.MN035}</a>
							 </li>
							 <li class="nav-item">
							   <a id="tabcdsproxy" class="nav-link" data-toggle="tab" href="#cdsproxy">${msgs.MN034}</a>
							 </li>
						 </c:if>
					</ul>
						
					<div class="excelDiv tabDiv">
						<span id="proxyConfigSyncBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" onClick="modalSyncBtn()" title="${msgs.TX011}"></span>
						<input type="hidden" id="tabId" name="tabId" value="${tabId}"/>
						<input type="hidden" id="syncTag" name="syncTag" value="${proxyConfigListInfo.syncTag}"/>
					</div>
						
					<div class="box-body tab-pane fade show active in" id="commonproxy">
						<form id="commonProxyForm" action="proxyConfig" method="POST">
						<input type="hidden" name="tabId" value="${tabId}"/>
						<input type="hidden" id="page" name="page" value="${proxyConfigListInfo.page}"/>
						<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
		                     <div class="content">
		                       	<div class="tableDiv">
		                       		<table class="table">
										<tbody>
											<tr>
												<th>${msgs.TX038}</th>
												<td>
													<select id="selectCommonProxyLocation" name="selectProxyLocation" class="form-control">
														<option value="0">${msgs.TX036}</option>
														<option value="1" <c:if test="${proxyConfigListInfo.selectProxyLocation eq 1}">selected</c:if>>H</option>
														<option value="2" <c:if test="${proxyConfigListInfo.selectProxyLocation eq 2}">selected</c:if>>N</option>
													</select>
												</td>
												<th>${msgs.TX195}</th>
												<td>
													<input class="form-control" type="text" id="commonInputProxyConfigKey" name="inputProxyConfigKey" value="${proxyConfigListInfo.inputProxyConfigKey}">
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
				                            <span id="selectCommonProxyConfigKey" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="right" title="${msgs.TX009}"></span>
		                            	</div>
		                            	
		                          		<div class="listBox">
		                          			<div class="page_count">
											  	<div class="total_box">${msgs.TX033} <c:out value="${proxyConfigListInfo.count}" /></div>
											  	
											  	<select class="page_box" id="pageNumList" name="listCount">
													<option value="10" <c:out value="${proxyConfigListInfo.listCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
													<option value="20" <c:out value="${proxyConfigListInfo.listCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
													<option value="30" <c:out value="${proxyConfigListInfo.listCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
													<option value="40" <c:out value="${proxyConfigListInfo.listCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
													<option value="50" <c:out value="${proxyConfigListInfo.listCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
												</select>
											</div>
											
											<div class="tableSubDiv">
												<table class="table-bordered tableList" id="commonProxyTable">
													<colgroup>
														<col width="1%" />
														<col width="4%" />
														<col width="5%" />
														<col width="10%" />
														<col width="5%" />
														<col width="20%" />
														<col width="20%" />
													</colgroup>
													<thead>
												          <tr class="title">
												          	<th width="1%">&nbsp;</th>
												            <th width="4%">${msgs.TX042}</th>
												            <th width="5%">${msgs.TX038}</th>
												            <th width="10%">${msgs.TX195}</th>
												            <th width="5%">${msgs.TX122}</th>
												            <th width="20%">${msgs.TX196}</th>
												            <th width="20%">${msgs.TX021}</th>
												          </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${proxyConfigListInfo.count eq 0 }">
															<tr>
																<td colspan="7" class="nosearch_row">${msgs.TX022}</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:set var="index" value="${1 + ((proxyConfigListInfo.page - 1) * proxyConfigListInfo.listCount)}"/>
															<c:forEach var="proxyConfigList" items="${proxyConfigListInfo.proxyConfigList}" varStatus="policy" >
																<tr id="row-${index}" onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectCommonProxyConfigKey')">	
																	<td class="hiddenRadio"><input type=radio  class="hiddenRadio" name="selectCommonProxyConfigKey" value="${proxyConfigList.idx}"></td>
																	<td><c:out value="${index}" /></td>
																	<c:if test="${proxyConfigList.location eq '1'}">
																		<td class="colorTdH">H</td>
																	</c:if>
																	<c:if test="${proxyConfigList.location eq '2'}">
																		<td class="colorTdN">N</td>
																	</c:if>
																	<td><c:out value="${proxyConfigList.pkey}" /></td>
																	<td><c:out value="${proxyConfigList.value}" /></td>
																	<td><c:out value="${proxyConfigList.note}" /></td>
																	<td><c:out value="${proxyConfigList.upd_date}" /></td>
																</tr>
																<c:set var="index" value="${index+1}"/>
															</c:forEach>
														</c:otherwise>
													</c:choose>
													</tbody>
												</table>
											</div>
											
											<div class="pagingWrap">
												<c:if test="${proxyConfigListInfo.count ne 0}">
													<div class="paging">
														<navi:pager totalCnt="${proxyConfigListInfo.count}" pg="${proxyConfigListInfo.page}"
															groupSize="${proxyConfigListInfo.listCount}" pagingSize="10"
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
			          	
			          	<div class="box-body tab-pane fade" id="naproxy" >
				          	<form id="naProxyForm" action="proxyConfig" method="POST">
				          		<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
				          		<input type="hidden" id="naPage" name="naPage" value="${proxyConfigListInfo.naPage}"/>
								<input type="hidden" name="tabId" value="${tabId}"/>
			                       	<div class="content">
			                       		<div class="tableDiv">
			                       			<table class="table">
												<tbody>
													<tr>
														<th>${msgs.TX038}</th>
													    <td><select id="selectNaProxyLocation" name="selectNaProxyLocation" class="form-control">
																<option value="0">${msgs.TX036}</option>
															  	<option value="1" <c:if test="${proxyConfigListInfo.selectNaProxyLocation eq 1}">selected</c:if>>H</option>
															  	<option value="2" <c:if test="${proxyConfigListInfo.selectNaProxyLocation eq 2}">selected</c:if>>N</option>
															</select></td>
													     <th>${msgs.TX195}</th>
													    <td>
															<input class="form-control" type="text" id="naInputProxyConfigKey" name="naInputProxyConfigKey" value="${proxyConfigListInfo.naInputProxyConfigKey}">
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
					                            <span id="selectProxyConfigKey" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            	</div>
			                            	
			                          		<div class="listBox">
			                          			<div class="page_count">
												  	<div class="total_box">${msgs.TX033} <c:out value="${proxyConfigListInfo.naCount}" /></div>
												  	
												  	<select class="page_box" id="naPageNumList" name="listCount">
														<option value="10" <c:out value="${proxyConfigListInfo.naListCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
														<option value="20" <c:out value="${proxyConfigListInfo.naListCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
														<option value="30" <c:out value="${proxyConfigListInfo.naListCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
														<option value="40" <c:out value="${proxyConfigListInfo.naListCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
														<option value="50" <c:out value="${proxyConfigListInfo.naListCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
													</select>
												</div>
												
												<div class="tableSubDiv">
													<table class="table-bordered tableList" id="selectTable">
														<colgroup>
															<col width="1%" />
															<col width="4%" />
															<col width="5%" />
															<col width="10%" />
															<col width="5%" />
															<col width="20%" />
															<col width="20%" />
														</colgroup>
														<thead>
													          <tr class="title">
													          	<th width="1%">&nbsp;</th>
													            <th width="4%">${msgs.TX042}</th>
													            <th width="5%">${msgs.TX038}</th>
													            <th width="10%">${msgs.TX195}</th>
													            <th width="5%">${msgs.TX122}</th>
													            <th width="20%">${msgs.TX196}</th>
													            <th width="20%">${msgs.TX021}</th>
													          </tr>
													      </thead>
													      <tbody>
														<c:choose>
															<c:when test="${proxyConfigListInfo.naCount eq 0 }">
																<tr>
																	<td colspan="7" class="nosearch_row">${msgs.TX022}</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="${1 + ((proxyConfigListInfo.naPage - 1) * proxyConfigListInfo.naListCount)}"/>
																<c:forEach var="naProxyConfigList" items="${proxyConfigListInfo.naProxyConfigList}" varStatus="policy" >
																	<tr id="row-${index}" onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectProxyConfigKey')">	
																		<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectProxyConfigKey" value="${naProxyConfigList.idx}"></td>
																		<td><c:out value="${index}" /></td>
																		<c:if test="${naProxyConfigList.location eq '1'}">
																			<td class="colorTdH">H</td>
																		</c:if>
																		<c:if test="${naProxyConfigList.location eq '2'}">
																			<td class="colorTdN">N</td>
																		</c:if>
																		<td><c:out value="${naProxyConfigList.pkey}" /></td>
																		<td><c:out value="${naProxyConfigList.value}" /></td>
																		<td><c:out value="${naProxyConfigList.note}" /></td>
																		<td><c:out value="${naProxyConfigList.upd_date}" /></td>
																	</tr>
																	<c:set var="index" value="${index+1}"/>
																</c:forEach>
															</c:otherwise>
														</c:choose>
														</tbody>
													</table>
												</div>
												
												<div class="pagingWrap">
													<c:if test="${proxyConfigListInfo.naCount ne 0}">
														<div class="paging">
															<navi:pager totalCnt="${proxyConfigListInfo.naCount}" pg="${proxyConfigListInfo.naPage}"
																groupSize="${proxyConfigListInfo.naListCount}" pagingSize="10"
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
			          	<div class="box-body tab-pane fade" id="cdsproxy" >
			          		<form id="cdsProxyForm" action="proxyConfig" method="POST">
			          			<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
								<input type="hidden" id="proxyPage" name="proxyPage" value="${proxyConfigListInfo.proxyPage}"/>
								<input type="hidden" name="tabId" value="${tabId}"/>
			          			<div class="content">
			          				<div class="tableDiv">
			          					<table class="table">
			          						<tbody>
			          							<tr>
													<th>${msgs.TX038}</th>
												    <td><select id="selectCdsProxyLocation" name="selectCdsProxyLocation" class="form-control">
															<option value="0">${msgs.TX036}</option>
														  	<option value="1" <c:if test="${proxyConfigListInfo.selectCdsProxyLocation eq 1}">selected</c:if>>H</option>
														  	<option value="2" <c:if test="${proxyConfigListInfo.selectCdsProxyLocation eq 2}">selected</c:if>>N</option>
														</select></td>
												     <th>${msgs.TX195}</th>
												    <td>
														<input class="form-control" type="text" id="cdsInputProxyConfigKey" name="cdsInputProxyConfigKey" value="${proxyConfigListInfo.cdsInputProxyConfigKey}">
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
					                        <span id="selectCdsProxyConfigKey" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
			                            </div>
			                            <div class="listBox">
			                            	<div class="page_count">
											<div class="total_box">${msgs.TX033}<c:out value="${proxyConfigListInfo.proxyCount}" /></div>  	
												<select class="page_box" id="cdsPageNumList" name="proxyListCount">
													<option value="10" <c:out value="${proxyConfigListInfo.proxyListCount eq '10'?'selected':''}"/>>10${msgs.TX032}</option>
													<option value="20" <c:out value="${proxyConfigListInfo.proxyListCount eq '20'?'selected':''}"/>>20${msgs.TX032}</option>
													<option value="30" <c:out value="${proxyConfigListInfo.proxyListCount eq '30'?'selected':''}"/>>30${msgs.TX032}</option>
													<option value="40" <c:out value="${proxyConfigListInfo.proxyListCount eq '40'?'selected':''}"/>>40${msgs.TX032}</option>
													<option value="50" <c:out value="${proxyConfigListInfo.proxyListCount eq '50'?'selected':''}"/>>50${msgs.TX032}</option>												
												</select>
											</div>
											<div class="tableSubDiv">
												<table class="table-bordered tableList" id="selectTable">
													<colgroup>
														<col width="1%" />
														<col width="4%" />
														<col width="5%" />
														<col width="10%" />
														<col width="5%" />
														<col width="20%" />
														<col width="20%" />
													</colgroup>
													<thead>
													    <tr class="title">
													      	<th width="1%">&nbsp;</th>
												            <th width="4%">${msgs.TX042}</th>
												            <th width="5%">${msgs.TX038}</th>
												            <th width="10%">${msgs.TX195}</th>
												            <th width="5%">${msgs.TX122}</th>
												            <th width="20%">${msgs.TX196}</th>
												            <th width="20%">${msgs.TX021}</th>
													     </tr>
													</thead>
													<tbody>
														<c:choose>
															<c:when test="${cdsProxyConfigListInfo.proxyCount eq 0 }">
																<tr>
																	<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="${1 + ((proxyConfigListInfo.proxyPage - 1) * proxyConfigListInfo.proxyListCount)}"/>
																<c:forEach var="cdsConfigProxyList" items="${proxyConfigListInfo.cdsProxyConfigList}" varStatus="policy" >
																	<tr id="row-${index}" onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectCdsProxyConfigKey')">	
																		<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectCdsProxyConfigKey" value="${cdsConfigProxyList.idx}"></td>
																		<td><c:out value="${index}" /></td>
																		<c:if test="${cdsConfigProxyList.location eq '1'}">
																			<td class="colorTdH">H</td>
																		</c:if>
																		<c:if test="${cdsConfigProxyList.location eq '2'}">
																			<td class="colorTdN">N</td>
																		</c:if>
																		<td><c:out value="${cdsConfigProxyList.name}" /></td>
																		<td><c:out value="${cdsConfigProxyList.value}" /></td>
																		<td><c:out value="${cdsConfigProxyList.description}" /></td>
																		<td><c:out value="${cdsConfigProxyList.upd_date}" /></td>
																	</tr>
																	<c:set var="index" value="${index+1}"/>
																</c:forEach>
															</c:otherwise>
														</c:choose>
													</tbody>
												</table>
											</div>
											<div class="pagingWrap">
												<c:if test="${proxyConfigListInfo.proxyCount ne 0}">
													<div class="paging">
														<navi:pager totalCnt="${proxyConfigListInfo.proxyCount}" pg="${proxyConfigListInfo.proxyPage}"
															groupSize="${proxyConfigListInfo.proxyListCount}" pagingSize="10"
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
			          	
					</section>
			</div>
			
			<!-- 수정 Modal -->
			<div class="modal fade" id="proxyConfigModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.MN044} ${msgs.TX009}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX038}</span>
			        		<input class="form-control modalInput" type="text" readonly="readonly" id="modalNaProxyLocation" name="modalNaProxyLocation" disabled="disabled"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX195}</span>
			        		<input class="form-control modalInput" type="text" readonly="readonly" id="modalProxyConfigKey" name="modalProxyConfigKey" disabled="disabled"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX122}</span>
			        		<input class="form-control modalInput" type="text" id="modalProxyConfigValue" name="modalProxyConfigValue" />
			        		<div class="modalInput" id="modalProxyConfigLogMask"></div>
			        		<div class="modalInput" id="modalProxyConfigNtp" style="margin-left:119px; margin-top:4px;">
								<table class="modalAdmIpTable tableList" id="modalNtpTable">
									<thead>
								    	<tr class="modalSubTitle modalProxySubTitle">
								        	<th width="5%">&nbsp;</th>
								            <th width="25%">${msgs.TX114}</th>
								            <th width="70%">${msgs.TX034}</th>
								        </tr>
								     </thead>
								     <tbody>
									</tbody>
								</table>
								<button type="button" class="btn modalChkBtn8" id="modalNtpTableAdd">${msgs.TX008}</button>
								<button type="button" class="btn modalChkBtn8" id="modalNtpTableDel">${msgs.TX010}</button>
			        		</div>
			        		<input type="hidden" id="valueFilter" />
			        		<label class="switch modalInput" id="naUseYNPattern">
								<input class="switch-input" type="checkbox" id="naUseYNPatternValue" name="naUseYNPatternValue" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">note</span>
			        		<input class="form-control modalInput" type="text" readonly="readonly" id="modalProxyConfigNote" name="modalProxyConfigNote" />
			        	</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030}<span></span></p>
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalConfigProxyUpdtBtn" >${msgs.TX009}</button>
			      </div>
			    </div>
			  </div>
			</div>
			<%@include file="/WEB-INF/includes/modal.jsp"%>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>