<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/protocol/http.js"></script>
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
				<form id="httpForm" commandName="httpInfo" action="http" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="version_idx" name="version_idx" value="${httpListInfo.version_idx}"/>
					<input type="hidden" id="protocol" name="protocol" value="http" />
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN003}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN032}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN032}</h3>
							<div class="excelDiv">
								<span id="httpSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
								<!-- <span id="httpExportBtn" class="iconBtn exportBtn" data-toggle="tooltip" data-placement="bottom" title="엑셀 다운로드"></span> -->
	                			<!-- <span id="cvipImportBtn" class="importBtn"></span> -->
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>프로토콜 버전</th>
											    <td>
													<select id="selectProtocolVer" name="selectProtocolVer" class="form-control">
														<option value="-1">선택</option>
													</select>
											    </td>
											</tr>
											
											<input type="hidden" id="selectProtocolVerValue" value="${httpListInfo.protocol_version}" />
										</tbody>
									</table>
	                       		</div>
		                       	<div class="mt-10">
		                            	<div class="btnDiv">
		                            		<span id="httpConfRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
				                            <span id="httpConfModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
				                            <span id="httpConfDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                            	</div>
		                            	<div class="listBox">
			                            	<div class="page_count">
											  	<div class="total_box">Total <c:out value="${httpListInfo.configCount}" /></div>
											</div>
		                            	
		                          			<div class="tableSubDiv7">
												<table class="table-bordered tableList" id="httpConfigTable">
													<colgroup>
														<col width="1%" />
														<col width="6%" />
														<col width="6%" />
														<col width="15%" />
														<col width="15%"/>
														<col width="10%" />
														<col />
														<col width="10%" />
														<col width="10%" />
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle3">
												          	<th colspan="9">Http Config</th>
												        </tr>
												        <tr class="subTitle4">
												          	<th width="1%">&nbsp;</th>
												          	<th width="6%">No</th>
												          	<th width="6%">Idx</th>
												          	<th width="15%">Key</th>
												          	<th width="15%">Value</th>
												          	<th width="10%">사용여부</th>
												          	<th>비고</th>
												          	<th width="10%">등록일</th>
												          	<th width="10%">수정일</th>
												        </tr>
												      </thead>
											     	 <tbody>
														<c:choose>
															<c:when test="${httpListInfo.configCount eq 0 }">
																<tr>
																	<td colspan="9" class="nosearch_row">검색 결과가 없습니다.</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="${1 + ((httpListInfo.page - 1) * httpListInfo.configCount)}"/>
																<c:forEach var="httpConfigList" items="${httpListInfo.httpConfigList}" varStatus="http" >
																	<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectHttpConfigIdx")'>	
																		<td class="hiddenRadio"><input type=radio id="selectHttpConfigIdx" class="hiddenRadio" name="selectHttpConfigIdx" value="${httpConfigList.idx}"></td>
																		<td><c:out value="${index}" /></td>
																		<td><c:out value="${httpConfigList.idx}" /></td>
																		<td><c:out value="${httpConfigList.conf_key}" /></td>
																		<td><c:out value="${httpConfigList.conf_value}" /></td>
																		<c:choose>
																			<c:when test="${httpConfigList.use_yn eq 2 }">
																				<td>미사용</td>
																			</c:when>
																			<c:when test="${httpConfigList.use_yn eq 1 }">
																				<td>사용</td>
																			</c:when>
																			<c:otherwise>
																				<td><c:out value="${httpConfigList.use_yn}" /></td>
																			</c:otherwise>
																		</c:choose>
																		<td><c:out value="${httpConfigList.note}" /></td>
																		<td><c:out value="${httpConfigList.ins_date}" /></td>
																		<td><c:out value="${httpConfigList.upd_date}" /></td>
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
	                          	 <div class="mt-10 div_left2">
	                          		<div class="div_left_bottom"> <!-- leftListBox -->
		                            	<div class="btnDiv">
		                            		<span id="httpMimeRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
		                            		<!-- <span id="headerCopyBtn" class="copyBtn"></span> -->
				                            <span id="httpMimeDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                            	</div>
		                            	
		                          		<div class="rightToplistBox">
		                          			<div class="page_count2">
											  	<div class="total_box2">Total <c:out value="${httpListInfo.mimeCount}" /></div>
											</div>
											
											<div class="tableSubDiv9">
												<table class="table-bordered tableList" id="mimeTypeTable">
													<colgroup>
														<col width="2%" />
														<col width="4%" />
														<col width="4%" />
														<col width="10%" />
														<%-- <col width="10%" /> --%>
														<col width="15%"/>
														<col width="%"/>
														<col width="20%"/>
														<col width="20%"/>
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="10">확장자 유형(MIME TYPE)</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="2%">&nbsp;</th>
												          	<th width="4%">NO</th>
												          	<th width="4%">Idx</th>
												          	<!-- <th width="10%">정책</th> -->
												          	<th width="10%">확장자</th>
												          	<th width="15%">Value</th>
												          	<th width="%">비고</th>
												          	<th width="20%">등록일</th>
												          	<th width="20%">수정일</th>
												        </tr>
												      </thead>
												      <tbody>
													 <c:choose>
														<c:when test="${httpListInfo.mimeCount eq 0 }">
															<tr>
																<td colspan="9" class="nosearch_row">검색 결과가 없습니다.</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:set var="index2" value="${1 + ((httpListInfo.page - 1) * httpListInfo.mimeCount)}"/>
															<c:forEach var="httpMimeList" items="${httpListInfo.httpMimeList}" varStatus="http" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectHttpMimeIdx")'>	
																	<td class="hiddenRadio"><input type=radio id="selectHttpMimeIdx" class="hiddenRadio" name="selectHttpMimeIdx" value="${httpMimeList.idx}"></td>
																	<td><c:out value="${index2}" /></td>
																	<td><c:out value="${httpMimeList.idx}" /></td>
																	<%-- <c:choose>
																		<c:when test="${httpMimeList.filter_type eq 2 }">
																			<td>White</td>
																		</c:when>
																		<c:when test="${httpMimeList.filter_type eq 1 }">
																			<td>Black</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${httpMimeList.filter_type}" /></td>
																		</c:otherwise>
																	</c:choose> --%>
																	<td><c:out value="${httpMimeList.filter_extension}" /></td>
																	<td><c:out value="${httpMimeList.filter_value}" /></td>
																	<td><c:out value="${httpMimeList.note}" /></td>
																	<td><c:out value="${httpMimeList.ins_date}" /></td>
																	<td><c:out value="${httpMimeList.upd_date}" /></td>
																</tr>
																<c:set var="index2" value="${index2+1}"/>
															</c:forEach>
														</c:otherwise>
													</c:choose>
													</tbody>
												</table>
											</div>
		                          		</div>
		                          	</div>
	                          	</div>
	                          	
	                          	<div class="mt-10 div_right2">
	                          		<div class="div_right_top div_cvip_right_top" style="height: 15%;">
		                            	<div class="btnDiv">
		                            		<span id="uriRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
		                            		<!-- <span id="headerCopyBtn" class="copyBtn"></span> -->
				                            <span id="uriModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
				                            <span id="uriDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                            	</div>
		                            	
		                          		<div class="rightToplistBox">
		                          			<div class="page_count2">
											  	<div class="total_box2">Total <c:out value="${httpListInfo.uriCount}" /></div>
											</div>
											
											<div class="tableSubDiv9">
												<table class="table-bordered tableList" id="mimeUriTable">
													<colgroup>
														<col width="1%" />
														<col width="4%" />
														<col width="4%" />
														<%-- <col width="10%" /> --%>
														<col width="20%" />
														<col width="%"/>
														<col width="20%" />
														<col width="20%" />
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="10">URI</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="1%">&nbsp;</th>
												          	<th width="4%">NO</th>
												          	<th width="4%">Idx</th>
												          	<!-- <th width="10%">정책</th> -->
												          	<th width="20%">URI</th>
												          	<th width="%">비고</th>
												          	<th width="20%">등록일</th>
												          	<th width="20%">수정일</th>
												        </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${httpListInfo.uriCount eq 0 }">
															<tr>
																<td colspan="8" class="nosearch_row">검색 결과가 없습니다.</td>
															</tr>
															<tr><td></td></tr><tr><td></td></tr>
														</c:when>
														<c:otherwise>
															<c:set var="index3" value="${1 + ((httpListInfo.page - 1) * httpListInfo.uriCount)}"/>
															<c:forEach var="httpUriList" items="${httpListInfo.httpUriList}" varStatus="http" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectHttpUriIdx")'>	
																	<td class="hiddenRadio"><input type=radio id="selectHttpUriIdx" class="hiddenRadio" name="selectHttpUriIdx" value="${httpUriList.idx}"></td>
																	<td><c:out value="${index3}" /></td>
																	<td><c:out value="${httpUriList.idx}" /></td>
																	<%-- <c:choose>
																		<c:when test="${httpUriList.filter_type eq 2 }">
																			<td>White</td>
																		</c:when>
																		<c:when test="${httpUriList.filter_type eq 1 }">
																			<td>Black</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${httpUriList.filter_type}" /></td>
																		</c:otherwise>
																	</c:choose> --%>
																	<td><c:out value="${httpUriList.filter_value}" /></td>
																	<td><c:out value="${httpUriList.note}" /></td>
																	<td><c                                                                                                                                                                                                                                                                                                                                                                                                                                                        :out value="${httpUriList.ins_date}" /></td>
																	<td><c:out value="${httpUriList.upd_date}" /></td>
																</tr>
																<c:set var="index3" value="${index3+1}"/>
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
			          	</div>
					</section>
				</form>
			</div>
			
			<!-- Config 등록/수정 Modal -->
			<div class="modal fade" id="httpConfModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-httpConf-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">Http Config 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* Key </span>
			        		<select class="form-control modalInput" id="modalHttpConfKey" name="modalHttpConfKey">
								<option value="">선택</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* Value</span>
			        		<input class="form-control modalInput" type="text" id="modalHttpConfValue" name="modalHttpConfValue" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* 사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalHttpConfUse" name="modalHttpConfUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">  비고</span>
			        		<input class="form-control modalInput" type="text" id="modalHttpConfNote" name="modalHttpConfNote" />
			        	</li>
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalHttpConfIdx" name="modalHttpConfIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalConfRegistBtn" data-dismiss="modal" onclick="modalConfRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 확장자유형(Mime) 등록/수정 Modal -->
			<div class="modal fade" id="httpMimeModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-http-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">확장자 유형(MIME TYPE) 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<div class="modalSvrKeyTableSubDiv modalSvrKeyTableSubDiv3">
								<table class="modalSvrKeyTable tableList" id="selectTable">
									<colgroup>
										<col width="5%" />
										<%-- <col width="20%" /> --%>
										<col width="20%" />
										<col width="55%" />
										<col width="20%"/>
									</colgroup>
								
									<thead>
								    	<tr class="modalSubTitle modalSvrKeySubTitle modalSvrKeySubTitle3">
								            <th width="5%"><input type="checkbox" id="modalHttpMimeChkAll" name="modalHttpMimeChkAll" /></th>
								            <!-- <th width="20%">정책</th> -->
								            <th width="20%">확장자</th>
								            <th width="55%">Value</th>
								            <th width="20%">비고</th>
								        </tr>
								     </thead>
								     <tbody></tbody>
								</table>
			        		</div>
			        	</li>
			        	<p class=" modalWarnText modalHttpMimeWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalHttpMimeRegistBtn" data-dismiss="modal" onclick="modalHttpMimeRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- Uri 등록/수정 Modal -->
			<div class="modal fade" id="httpUriModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">HTTP URI 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<!-- <li>
			        		<span class="madalSub">* 정책</span>
			        		<select class="form-control modalInput" id="modalHttpUriType" name="modalHttpUriType">
			        			<option value="0">선택</option>
							  	<option value="1">Black</option>
							  	<option value="2">White</option>
			        		</select>
			        	</li> -->
			        	<li>
			        		<span class="madalSub">* URI</span>
			        		<input class="form-control modalInput" type="text" id="modalHttpUriValue" name="modalHttpUriValue" />
			        	</li>
			        	<li>
			        		<span class="madalSub">  비고</span>
			        		<input class="form-control modalInput" type="text" id="modalHttpUriNote" name="modalHttpUriNote" />
			        	</li>
			        	
			        	<p class="modalTypeWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalHttpUriIdx" name="modalHttpUriIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalUrRegistBtn" data-dismiss="modal" onclick="modalUrRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="httpDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg"></li>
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
			<div class="modal fade" id="httpWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog3">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg"></p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg"></li>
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
			<div class="modal fade" id="httpSyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalSyncSubMsg">* 동기화 전에는 HTTP 정책(이/가) 반영 되지 않습니다.</li>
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