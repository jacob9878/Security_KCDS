<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script>
			var mode = ${mode};
		</script>
		<script src="/js/system/server_info.js"></script>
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
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN001}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN042}</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN042}</h3>
							<div class="excelDiv">
								<span id="serverSaveBtn" class="iconBtn saveBtn" data-toggle="tooltip" data-placement="bottom" title="저장"></span>
								<span id="serverSyncBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
								<input type="hidden" id="syncTag" name="syncTag" value="${syncTag}"/>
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
											    <th>모드</th>
											    <td>
													<select id="selectServerMode" name="selectServerMode" class="form-control">
														<option value="0" <c:if test="${mode eq 0}">selected</c:if>>Single(싱글)</option>
														<option value="1" <c:if test="${mode eq 1}">selected</c:if>>Pair(페어)</option>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
	                       		</div>
	                       		<!-- NA-H -->
	                          	 <div id="naH" class="mt-10 div_divisions_3">
	                          		<div class="div_left_bottom"> <!-- leftListBox -->
		                            	<div class="btnDiv">
		                            		<span id="naHRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
				                            <span id="naHDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                          			<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
		                            	</div>
		                          		<div class="rightToplistBox">
		                          			<div class="page_count2">
											  	<div class="total_box3">Total <c:out value="${naHInfoList.count}" /></div>
											  	<input type="hidden" id="naHCnt" value="<c:out value="${naHInfoList.count}"/>">
											</div>
											
											<div class="tableSubDiv8">
												<table class="table-bordered tableList" id="naHTable">
													<colgroup>
														<col width="4%" />
														<col width="16%" />
														<col width="40%"/>
														<col width="40%"/>
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="10">
												          		NA - H IP
												          		<br>
												          		<small>(NetworkApplication - High Security IP)</small>
												          	</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="4%">&nbsp;</th>
												          	<th width="16%">NO</th>
												          	<th width="40%">이름</th>
												          	<th width="40%">IP</th>
												        </tr>
												      </thead>
												      <tbody>
														 <c:choose>
															<c:when test="${naHInfoList.count eq 0 }">
																<tr>
																	<td colspan="4" class="nosearch_row">검색 결과가 없습니다.</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="1"/>
																<c:forEach var="naHList" items="${naHInfoList.kcdsIpList}" varStatus="naH" >
																	<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectnaHListIdx")'>	
																		<td class="hiddenRadio">
																			<input type=radio class="hiddenRadio" name="selectnaHListIdx" value="${index}">
																		</td>
																		<td><c:out value="${index}" /></td>
																		<td><input type="text" class="table-input input-name" name="naHName" value="${naHList.name}"></td>
																		<td><input type="text" class="table-input input-ip" name="naHIp" value="${naHList.ip}"></td>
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
	                          	<!-- CDS-H -->
	                          	<div id="cdsH" class="mt-10 div_divisions_3">
	                          		<div class="div_right_top div_cvip_right_top" style="height: 15%;">
		                            	<div class="btnDiv">
		                            		<span id="cdsHRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
				                            <span id="cdsHDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
				                            <p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
		                            	</div>
		                            	
		                          		<div class="rightToplistBox">
		                          			<div class="page_count2">
											  	<div class="total_box3">Total <c:out value="${cdsHInfoList.count}" /></div>
											  	<input type="hidden" id="cdsHCnt" value="<c:out value="${cdsHInfoList.count}" />">
											</div>
											
											<div class="tableSubDiv8">
												<table class="table-bordered tableList" id="cdsHTable">
													<colgroup>
														<col width="4%" />
														<col width="16%" />
														<col width="40%"/>
														<col width="40%"/>
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="10">
												          		CDS - H IP
												          		<br>
												          		<small>(CrossDomainSolution - High Security IP)</small>
												          	</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="4%">&nbsp;</th>
												          	<th width="16%">NO</th>
												          	<th width="40%">이름</th>
												          	<th width="40%">IP</th>
												        </tr>
												      </thead>
												      <tbody>
														<c:choose>
															<c:when test="${cdsHInfoList.count eq 0 }">
																<tr>
																	<td colspan="4" class="nosearch_row">검색 결과가 없습니다.</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="1"/>
																<c:forEach var="cdsHList" items="${cdsHInfoList.kcdsIpList}" varStatus="naH" >
																	<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectcdsHListIdx")'>
																		<td class="hiddenRadio">
																			<input type=radio class="hiddenRadio" name="selectcdsHListIdx" value="${index}">
																		</td>	
																		<td><c:out value="${index}" /></td>
																		<td><input type="text" class="table-input input-name" name="cdsHName" value="${cdsHList.name}"></td>
																		<td><input type="text" class="table-input input-ip" name="cdsHIp" value="${cdsHList.ip}"></td>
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
	                          	<!-- CDS-N -->
	                          	<div id="cdsN" class="mt-10 div_divisions_3">
	                          		<div class="div_right_top div_cvip_right_top" style="height: 15%;">
		                            	<div class="btnDiv">
		                            		<span id="cdsNRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
				                            <span id="cdsNDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
				                            <p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
		                            	</div>
		                            	
		                          		<div class="rightToplistBox">
		                          			<div class="page_count2">
											  	<div class="total_box3">Total <c:out value="${cdsNInfoList.count}" /></div>
											  	<input type="hidden" id="cdsNCnt" value="<c:out value='${cdsNInfoList.count}' />">
											</div>
											
											<div class="tableSubDiv8">
												<table class="table-bordered tableList" id="cdsNTable">
													<colgroup>
														<col width="4%" />
														<col width="16%" />
														<col width="40%"/>
														<col width="40%"/>
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="10">
												          		CDS - N IP
												          		<br>
												          		<small>(CrossDomainSolution - Normal Security IP)</small>
												          	</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="4%">&nbsp;</th>
												          	<th width="16%">NO</th>
												          	<th width="40%">이름</th>
												          	<th width="40%">IP</th>
												        </tr>
												      </thead>
												      <tbody>
														<c:choose>
															<c:when test="${cdsNInfoList.count eq 0 }">
																<tr>
																	<td colspan="4" class="nosearch_row">검색 결과가 없습니다.</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="1"/>
																<c:forEach var="cdsNList" items="${cdsNInfoList.kcdsIpList}" varStatus="naH" >
																	<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectcdsNListIdx")'>	
																		<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectcdsNListIdx" value="${index}"></td>
																		<td><c:out value="${index}" /></td>
																		<td><input type="text" class="table-input input-name" name="cdsNName" value="${cdsNList.name}"></td>
																		<td><input type="text" class="table-input input-ip" name="cdsNIp" value="${cdsNList.ip}"></td>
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
	                          	<!-- NA-N -->
	                          	<div id="naN" class="mt-10 div_divisions_4" style="display: none;">
	                          		<div class="div_right_top div_cvip_right_top" style="height: 15%;">
		                            	<div class="btnDiv">
		                            		<span id="naNRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
				                            <span id="naNDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
				                            <p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
		                            	</div>
		                            	
		                          		<div class="rightToplistBox">
		                          			<div class="page_count2">
											  	<div class="total_box3">Total <c:out value="${naNInfoList.count}" /></div>
											  	<input type="hidden" id="naNCnt" value="<c:out value='${naNInfoList.count}' />">
											</div>
											
											<div class="tableSubDiv8">
												<table class="table-bordered tableList" id="naNTable">
													<colgroup>
														<col width="4%" />
														<col width="16%" />
														<col width="40%"/>
														<col width="40%"/>
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="10">
												          		NA - N IP
												          		<br>
												          		<small>(NetworkApplication - Normal Security IP)</small>
												          	</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="4%">&nbsp;</th>
												          	<th width="16%">NO</th>
												          	<th width="40%">이름</th>
												          	<th width="40%">IP</th>
												        </tr>
												      </thead>
												      <tbody>
														<c:choose>
																<c:when test="${naNInfoList.count eq 0 }">
																	<tr>
																		<td colspan="4" class="nosearch_row">검색 결과가 없습니다.</td>
																	</tr>
																</c:when>
																<c:otherwise>
																	<c:set var="index" value="1"/>
																	<c:forEach var="naNList" items="${naNInfoList.kcdsIpList}" varStatus="naH" >
																		<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent("selectnaNListIdx")'>	
																			<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectnaNListIdx" value="${index}"></td>
																			<td><c:out value="${index}" /></td>
																			<td><input type="text" class="table-input input-name" name="naNName" value="${naNList.name}"></td>
																		<td><input type="text" class="table-input input-ip" name="naNIp" value="${naNList.ip}"></td>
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
			          	</div>
					</section>
			</div>
			
			<!-- 모드 변경 Modal -->
			<div class="modal fade" id="modeChangeModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalDelMsg">모드를 변경하시겠습니까?</p>
			      	<ul class="modalDelSubMsgDiv">
			      		<li class="modalDelSubMsg"> * 변경 시 기존 데이터가 모두 삭제되며 복원이 불가 합니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 저장 Modal -->
			<div class="modal fade" id="serverSaveModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalDelMsg">저장하시겠습니까?</p>
			      	<ul class="modalDelSubMsgDiv">
			      		<li class="modalDelSubMsg"> * 저장한 이후에는 복원이 불가 합니다. <br>동기화버튼 클릭후 저장 데이터가 서버에 반영됩니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 동기화 Modal -->
			<div class="modal fade" id="serverSyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalSyncSubMsg">* 동기화 전에는 서버 구성 정책(이/가) 반영 되지 않습니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			<!-- 대기 알림창 -->
			<div class="modal fade" id="spinerModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-loading-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_ok.png" />
			      	<p class="modalSyncMsg">동기화 중입니다. </p>
			      	<ul class="modalSyncSubMsgDiv">
			      		<li class="modalSyncSubMsg">잠시만 기다려 주세요.</li>
			      	</ul>
			      	<img class="modalImg" src="/img/loading.gif" />
			      </div>
			    </div>
			  </div>
			</div>
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>