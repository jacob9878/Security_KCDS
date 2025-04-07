<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@ include file="/WEB-INF/includes/common.jsp" %>
		<script src="/js/policy/common_proxy_config.js"></script>
		<script src="/js/policy/na_proxy_config.js"></script>
		<script src="/js/policy/cds_proxy_config.js"></script>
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
						<li><a href="#"><span>/ PROXY 관리</span></a></li>
					</ol>
						
					<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
				</section>
					
				<section class="content">
					<ul class="nav menu-tab">
						 <li class="nav-item active">
						   <a class="nav-link active" data-toggle="tab" href="#commonproxy">PROXY 관리</a>
						 </li>
						 <c:if test="${userlevel eq 999}">
							 <li class="nav-item">
							   <a class="nav-link" data-toggle="tab" href="#naproxy">${msgs.MN035}</a>
							 </li>
							 <li class="nav-item">
							   <a class="nav-link" data-toggle="tab" href="#cdsproxy">${msgs.MN034}</a>
							 </li>
						 </c:if>
					</ul>
						
					<div class="excelDiv tabDiv">
						<span id="proxyConfigSyncBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
						<input type="hidden" id="tabId" name="tabId" value="#commonproxy"/>
						<input type="hidden" id="syncTag" name="syncTag" value="${commonConfigListInfo.syncTag}"/>
					</div>
						
					<div class="box-body tab-pane fade show active in" id="commonproxy">
						<form id="commonProxyForm" commandName="proxyConfigVO" action="proxyConfig" method="POST">
						<input type="hidden" id="page" name="page" value="${commonConfigListInfo.page}"/>
						<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
		                     <div class="content">
		                       	<div class="tableDiv">
		                       		<table class="table">
										<tbody>
											<tr>
												<th>도메인</th>
												<td>
													<select id="selectCommonProxyLocation" name="selectCommonProxyLocation" class="form-control">
														<option value="0">전체</option>
														<option value="1" <c:if test="${commonConfigListInfo.selectCommonProxyLocation eq 1}">selected</c:if>>H</option>
														<option value="2" <c:if test="${commonConfigListInfo.selectCommonProxyLocation eq 2}">selected</c:if>>N</option>
													</select>
												</td>
												<th>key</th>
												<td>
													<input class="form-control" type="text" id="commonInputProxyConfigKey" name="commonInputProxyConfigKey" value="${commonConfigListInfo.commonInputProxyConfigKey}">
												</td>
											</tr>
										</tbody>
									</table>
			                       	
			                       	<div class="search_btn">
										<button class="btn" onclick="search()">검색</button>
									</div>
		                       	</div>
			                       	
		                            <div class="mt-10">
		                            	<div class="btnDiv">
				                            <span id="proxyConfigModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
		                            	</div>
		                            	
		                          		<div class="listBox">
		                          			<div class="page_count">
											  	<div class="total_box">Total <c:out value="${commonConfigListInfo.count}" /></div>
											  	
											  	<select class="page_box" id="pageNumList" name="listCount">
													<option value="10" <c:out value="${commonConfigListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
													<option value="20" <c:out value="${commonConfigListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
													<option value="30" <c:out value="${commonConfigListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
													<option value="40" <c:out value="${commonConfigListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
													<option value="50" <c:out value="${commonConfigListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>												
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
												            <th width="4%">No</th>
												            <th width="5%">도메인</th>
												            <th width="10%">Key</th>
												            <th width="5%">Value</th>
												            <th width="20%">설명</th>
												            <th width="20%">수정일시</th>
												          </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${commonConfigListInfo.count eq 0 }">
															<tr>
																<td colspan="7" class="nosearch_row">검색 결과가 없습니다.</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:set var="index" value="${1 + ((commonConfigListInfo.page - 1) * commonConfigListInfo.listCount)}"/>
															<c:forEach var="commonProxyConfigList" items="${commonConfigListInfo.proxyConfigList}" varStatus="policy" >
																<tr id="row-${index}" onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectCommonProxyConfigKey')">	
																	<td class="hiddenRadio"><input type=radio id="selectCommonProxyConfigKey" class="hiddenRadio" name="selectCommonProxyConfigKey" value="${commonProxyConfigList.idx}"></td>
																	<td><c:out value="${index}" /></td>
																	<c:if test="${commonProxyConfigList.location eq '1'}">
																		<td class="colorTdH">H</td>
																	</c:if>
																	<c:if test="${commonProxyConfigList.location eq '2'}">
																		<td class="colorTdN">N</td>
																	</c:if>
																	<td><c:out value="${commonProxyConfigList.pkey}" /></td>
																	<td><c:out value="${commonProxyConfigList.value}" /></td>
																	<td><c:out value="${commonProxyConfigList.note}" /></td>
																	<td><c:out value="${commonProxyConfigList.upd_date}" /></td>
																</tr>
																<c:set var="index" value="${index+1}"/>
															</c:forEach>
														</c:otherwise>
													</c:choose>
													</tbody>
												</table>
											</div>
											
											<div class="pagingWrap">
												<c:if test="${commonConfigListInfo.count ne 0}">
													<div class="paging">
														<navi:pager totalCnt="${commonConfigListInfo.count}" pg="${commonConfigListInfo.page}"
															groupSize="${commonConfigListInfo.listCount}" pagingSize="10"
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
			          	
			          	<div class="box-body tab-pane fade" id="naproxy" >
				          	<form id="naProxyForm" commandName="naProxyInfo" action="naproxyconfig" method="POST">
				          		<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
				          		<input type="hidden" id="naPage" name="naPage" value="${proxyConfigListInfo.naPage}"/>
								<input type="hidden" id="naProxyConfigTab" name="naProxyConfigTab" value="${proxyConfigListInfo.naProxyConfigTab}"/>
			                       	<div class="content">
			                       		<div class="tableDiv">
			                       			<table class="table">
												<tbody>
													<tr>
														<th>도메인</th>
													    <td><select id="selectNaProxyLocation" name="selectNaProxyLocation" class="form-control">
																<option value="0">전체</option>
															  	<option value="1" <c:if test="${proxyConfigListInfo.selectNaProxyLocation eq 1}">selected</c:if>>H</option>
															  	<option value="2" <c:if test="${proxyConfigListInfo.selectNaProxyLocation eq 2}">selected</c:if>>N</option>
															</select></td>
													     <th>key</th>
													    <td>
															<input class="form-control" type="text" id="inputProxyConfigKey" name="inputProxyConfigKey" value="${proxyConfigListInfo.inputProxyConfigKey}">
													    </td>
													</tr>
												</tbody>
											</table>
				                       	
				                       		<div class="search_btn">
												<button class="btn" onclick="nasearch()">검색</button>
											</div>
			                       		</div>
				                       	
			                            <div class="mt-10">
			                            	<div class="btnDiv">
					                            <span id="proxyNaConfigModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            	</div>
			                            	
			                          		<div class="listBox">
			                          			<div class="page_count">
												  	<div class="total_box">Total <c:out value="${proxyConfigListInfo.naCount}" /></div>
												  	
												  	<select class="page_box" id="naPageNumList" name="listCount">
														<option value="10" <c:out value="${proxyConfigListInfo.naListCount eq '10'?'selected':''}"/>>10개씩</option>
														<option value="20" <c:out value="${proxyConfigListInfo.naListCount eq '20'?'selected':''}"/>>20개씩</option>
														<option value="30" <c:out value="${proxyConfigListInfo.naListCount eq '30'?'selected':''}"/>>30개씩</option>
														<option value="40" <c:out value="${proxyConfigListInfo.naListCount eq '40'?'selected':''}"/>>40개씩</option>
														<option value="50" <c:out value="${proxyConfigListInfo.naListCount eq '50'?'selected':''}"/>>50개씩</option>												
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
													            <th width="4%">No</th>
													            <th width="5%">도메인</th>
													            <th width="10%">Key</th>
													            <th width="5%">Value</th>
													            <th width="20%">설명</th>
													            <th width="20%">수정일시</th>
													          </tr>
													      </thead>
													      <tbody>
														<c:choose>
															<c:when test="${proxyConfigListInfo.naCount eq 0 }">
																<tr>
																	<td colspan="7" class="nosearch_row">검색 결과가 없습니다.</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="${1 + ((proxyConfigListInfo.naPage - 1) * proxyConfigListInfo.naListCount)}"/>
																<c:forEach var="proxyConfigList" items="${proxyConfigListInfo.proxyConfigList}" varStatus="policy" >
																	<tr id="row-${index}" onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectProxyConfigKey')">	
																		<td class="hiddenRadio"><input type=radio id="selectProxyConfigKey" class="hiddenRadio" name="selectProxyConfigKey" value="${proxyConfigList.idx}"></td>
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
													<c:if test="${proxyConfigListInfo.naCount ne 0}">
														<div class="paging">
															<navi:pager totalCnt="${proxyConfigListInfo.naCount}" pg="${proxyConfigListInfo.naPage}"
																groupSize="${proxyConfigListInfo.naListCount}" pagingSize="10"
																jsFuncNm="naGoPage"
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
			          	<div class="box-body tab-pane fade" id="cdsproxy" >
			          		<form id="cdsProxyForm" commandName="cdsProxyInfo" action="cdsproxy" method="POST">
			          			<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
								<input type="hidden" id="proxyPage" name="proxyPage" value="${cdsProxyConfigListInfo.proxyPage}"/>
								<input type="hidden" id="proxyTab" name="proxyTab" value="${cdsProxyConfigListInfo.proxyTab}"/>
			          			<div class="content">
			          				<div class="tableDiv">
			          					<table class="table">
			          						<tbody>
			          							<tr>
													<th>도메인</th>
												    <td><select id="selectProxyLocation" name="selectProxyLocation" class="form-control">
															<option value="0">전체</option>
														  	<option value="1" <c:if test="${cdsProxyConfigListInfo.selectProxyLocation eq 1}">selected</c:if>>H</option>
														  	<option value="2" <c:if test="${cdsProxyConfigListInfo.selectProxyLocation eq 2}">selected</c:if>>N</option>
														</select></td>
												     <th>key</th>
												    <td>
														<input class="form-control" type="text" id="inputProxyConfigKey" name="inputProxyConfigKey" value="${cdsProxyConfigListInfo.inputProxyConfigKey}">
												    </td>
												</tr>
			          						</tbody>				
			          					</table>
			          					<div class="search_btn">
											<button class="btn" onclick="cdsProxysearch()">검색</button>
										</div>
			          				</div>
			          				<div class="mt-10">
			          					<div class="btnDiv">
					                        <span id="cdsProxyConfigModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
			                            </div>
			                            <div class="listBox">
			                            	<div class="page_count">
											<div class="total_box">Total <c:out value="${cdsProxyConfigListInfo.proxyCount}" /></div>  	
												<select class="page_box" id="cdsPageNumList" name="proxyListCount">
													<option value="10" <c:out value="${cdsProxyConfigListInfo.proxyListCount eq '10'?'selected':''}"/>>10개씩</option>
													<option value="20" <c:out value="${cdsProxyConfigListInfo.proxyListCount eq '20'?'selected':''}"/>>20개씩</option>
													<option value="30" <c:out value="${cdsProxyConfigListInfo.proxyListCount eq '30'?'selected':''}"/>>30개씩</option>
													<option value="40" <c:out value="${cdsProxyConfigListInfo.proxyListCount eq '40'?'selected':''}"/>>40개씩</option>
													<option value="50" <c:out value="${cdsProxyConfigListInfo.proxyListCount eq '50'?'selected':''}"/>>50개씩</option>												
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
													        <th width="4%">No</th>
													        <th width="5%">도메인</th>
													        <th width="10%">Key</th>
													        <th width="5%">Value</th>
													        <th width="20%">설명</th>
													        <th width="20%">수정일시</th>
													     </tr>
													</thead>
													<tbody>
														<c:choose>
															<c:when test="${cdsProxyConfigListInfo.proxyCount eq 0 }">
																<tr>
																	<td colspan="6" class="nosearch_row">검색 결과가 없습니다.</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="${1 + ((cdsProxyConfigListInfo.proxyPage - 1) * cdsConfigProxyListInfo.proxyListCount)}"/>
																<c:forEach var="cdsConfigProxyList" items="${cdsProxyConfigListInfo.proxyList}" varStatus="policy" >
																	<tr id="row-${index}" onMouseOver="mouseOverListRowHN(this);" onMouseOut="mouseOutListRowHN(this);" onclick="clickListEventHN(this,'selectCdsProxyConfigKey')">	
																		<td class="hiddenRadio"><input type=radio id="selectCdsProxyConfigKey" class="hiddenRadio" name="selectCdsProxyConfigKey" value="${cdsConfigProxyList.idx}"></td>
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
												<c:if test="${cdsProxyConfigListInfo.proxyCount ne 0}">
													<div class="paging">
														<navi:pager totalCnt="${cdsProxyConfigListInfo.proxyCount}" pg="${cdsProxyConfigListInfo.proxyPage}"
															groupSize="${cdsProxyConfigListInfo.proxyListCount}" pagingSize="10"
															jsFuncNm="cdsGoPage"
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
			
			<!-- 수정 Modal -->
			<div class="modal fade" id="proxyConfigModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">proxy 수정</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 도메인</span>
			        		<input class="form-control modalInput" type="text" readonly="readonly" id="modalNaProxyLocation" name="modalNaProxyLocation" disabled="disabled"/>
			        		<!-- <select class="form-control modalInput" id="modalNaProxyLocation" name="modalNaProxyLocation">
								<option value="">선택</option>
							  	<option value="1">H</option>
							  	<option value="2">N</option>
							</select> -->
			        	</li>
			        	<li>
			        		<span class="madalSub">* Key</span>
			        		<input class="form-control modalInput" type="text" readonly="readonly" id="modalProxyConfigKey" name="modalProxyConfigKey" disabled="disabled"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* Value</span>
			        		<input class="form-control modalInput" type="text" id="modalProxyConfigValue" name="modalProxyConfigValue" />
			        		<div class="modalInput" id="modalProxyConfigLogMask"></div>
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
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalNaProxyIdx" name="modalNaProxyIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="naModalRegistBtn()">수정</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- cds cofig proxy 수정 Modal -->
			<div class="modal fade" id="cdsProxyConfigModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">proxy 수정</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 도메인</span>
			        		<input class="form-control modalInput" type="text" readonly="readonly" id="modalCdsProxyLocation" name="modalCdsProxyLocation" />
			        		<!-- <select class="form-control modalInput" id="modalProxyLocation" name="modalProxyLocation">
								<option value="">선택</option>
							  	<option value="1">H</option>
							  	<option value="2">N</option>
							</select> -->
			        	</li>
			        	<li>
			        		<span class="madalSub">* 이름</span>
			        		<input class="form-control modalInput" type="text" readonly="readonly" id="modalProxyName" name="modalProxyName" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Value</span>
			        		<input class="form-control modalInput" type="text" id="modalCdsProxyValue" name="modalCdsProxyValue" />
			        		<div class="modalInput" id="modalCdsProxyLogMask"></div>
			        		<input type="hidden" id="cdsValueFilter" />
			        		<label class="switch modalInput" id="cdsUseYNPattern">
								<input class="switch-input" type="checkbox" id="cdsUseYNPatternValue" name="cdsUseYNPatternValue" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        		
			        	</li>
			        	<li>
			        		<span class="madalSub">Description</span>
			        		<input class="form-control modalInput" type="text" readonly="readonly" id="modalProxyDescription" name="modalProxyDescription" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalCdsProxyIdx" name="modalCdsProxyIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="proxyModalRegistBtn()">수정</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 경고 Modal -->
			<div class="modal fade" id="proxyConfigWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			<div class="modal fade" id="proxySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>