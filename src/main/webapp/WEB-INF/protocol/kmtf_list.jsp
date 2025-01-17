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
		<script src="/js/protocol/kmtf.js"></script>	<!-- kmtf 관리 화면 관련 js -->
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
				<form id="kmtfListForm" commandName="kmtfListInfo" action="kmtf" method="POST">	<!-- kmtf 관리 form 시작 -->
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="page" name="page" value="${kmtfListInfo.page}"/>	
					<input type="hidden" id="version_idx" name="version_idx" value="${kmtfListInfo.version_idx}"/>
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ ${msgs.MN003}</span></a></li>
						    <li><a href="#"><span>/ ${msgs.MN043}</span></a></li>
						</ol>
					
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
				
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">${msgs.MN043}</h3>
							<div class="excelDiv">
								<span id="kmtfPolicySynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX011}"></span>
							</div>
						</div>	
						
						<!-- (kmft 관리) start of div class="content" -->
						<div class="box-body">    
		                	<div class="content">               	
		                      <div class="tableDiv">
		                       	<table class="table">
									<tbody>
										<tr>
											<th>${msgs.TX040}</th>
											<td>
												<select class="form-control selectKmtfProtocolVer" id="selectKmtfProtocolVer" name="selectKmtfProtocolVer">
													<option value="-1">${msgs.TX041}</option>
												</select>
											</td>
										</tr>
										
										<input type="hidden" id="selectKmtfProtocolVerValue"  name="selectKmtfProtocolVerValue" value="${kmtfListInfo.version_idx}" />
									</tbody>
								</table>
		                       </div>
			                       	
			                   <!-- kmtf 관리 : start of div class="mt-10" -->
			                   <div class="mt-10">
			                   		<div class="btnDiv">
			                       		<span id="kmtfRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
					               		<span id="kmtfModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
					              		<span id="kmtfDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
			                      	</div>
			                            	
			                     	<div class="listBox">	<!-- 1. KMTF 관리 : div class="listBox" -->
			                          <div class="page_count2">
										<div class="total_box2">${msgs.TX033} <c:out value="${kmtfListInfo.count}" /></div>
									  </div>
			                            
			                          <!-- kmtf 관리 : div class="tableSubDiv10" -->
			                          <div class="tableSubDiv10">
										<table class="table-bordered tableList" id="jsonUriTable">
											<colgroup>
												<col width="1%" />
												<col width="2%" />
												<col width="16%" />
												<col width="11%" />
												<col width="10%" />
												<col width="10%" />
												<col width="10%" />
												<col width="10%" />
												<col width="10%" />
												<col width="10%" />					
											</colgroup>
											<thead>
												<tr id="tableTopTitle" class="topTitle3">
													  <th colspan="11">${msgs.TX050}</th>
												</tr>
												<tr class="subTitle4">
													  <th width="1%">&nbsp;</th>
													  <th width="2%">${msgs.TX042}</th>
													  <th width="16%">${msgs.TX043}</th>
													  <th width="11%">${msgs.TX044}</th>
													  <th width="10%">${msgs.TX045}</th>
													  <th width="10%">${msgs.TX046}</th>
													  <th width="10%">${msgs.TX047}</th>
													  <th width="10%">${msgs.TX048}</th>
													  <th width="10%">${msgs.TX048}</th>
													  <th width="10%">${msgs.TX020}</th>
													  <th width="10%">${msgs.TX021}</th>
												</tr>
											</thead>
											<tbody>
												<c:choose>
														<c:when test="${kmtfListInfo.count eq 0 }">
															<tr>
																<td colspan="11" class="nosearch_row">${msgs.TX022}</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:set var="index" value="${1 + ((kmtfListInfo.page - 1) * kmtfListInfo.listCount)}"/>
															<c:forEach var="kmtfList" items="${kmtfListInfo.kmtfList}" varStatus="kmtf_header" > 
																<tr id="row-${index}" onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectKmtfIdx")'>	
																	<td class="hiddenRadio"><input type=radio id="selectKmtfIdx" class="hiddenRadio" name="selectKmtfIdx" value="${kmtfList.idx}"></td>
																	<td><c:out value="${index}" /></td>
																	<td><c:out value="${kmtfList.mid}" /></td>
																	<td><c:out value="${kmtfList.mode}" /></td>
																	<td><c:out value="${kmtfList.version}" /></td>
																	<%-- <td><c:out value="${kmtfList.curd}" /></td> --%>
																	<c:choose>
																		<c:when test="${kmtfList.curd eq 'CU'}">
																			<td>Create, Update</td>
																		</c:when>
																		<c:when test="${kmtfList.curd eq 'C'}">
																			<td>Create</td>
																		</c:when>
																		<c:when test="${kmtfList.curd eq 'U'}">
																			<td>Update</td>
																		</c:when>
																		<c:when test="${kmtfList.curd eq 'M'}">
																			<td>Modify</td>
																		</c:when>
																		<c:when test="${kmtfList.curd eq 'D'}">
																			<td>Delete</td>
																		</c:when>
																	</c:choose>
																	<td><c:out value="${kmtfList.send_id}" /></td>
																	<td><c:out value="${kmtfList.recv_id}" /></td>
																	<td><c:out value="${kmtfList.send_time}" /></td>
																	<td><c:out value="${kmtfList.ins_date}" /></td>
																	<td><c:out value="${kmtfList.upd_date}" /></td>
																</tr>
																<c:set var="index" value="${index+1}"/>
															</c:forEach>
														</c:otherwise>
													</c:choose>
												</tbody>
											</table>
										</div>	<!-- 1. KMTF 관리 : div class="tableSubDiv7" -->
											
											
										<div class="pagingWrap">	<!-- KMTL 관리 : 페이징 영역 -->
	                                 		<c:if test="${kmtfListInfo.count ne 0}">
	                                    		<div class="paging">
	                                       			<navi:pager totalCnt="${kmtfListInfo.count}" pg="${kmtfListInfo.page}"
	                                          					groupSize="${kmtfListInfo.listCount}" pagingSize="10"
	                                          					jsFuncNm="goPage"
	                                          					prevImg="img src='/img/icon_arrow_before_on.png' title='${msgs.TX028}' alt='${msgs.TX028}'"
	                                         	 				nextImg="img src='/img/icon_arrow_back_on.png' title='${msgs.TX029}' alt='${msgs.TX029}'"
	                                          					styleNo="1" />
	                                    		</div>
	                                 		</c:if>
	                              		</div> <!-- KMTF 관리 : 페이징 영역 -->            			
			                        </div>	<!-- KMTF 관리 : div class="listBox" -->
			                   </div>	<!-- KMTF 관리 : end of div class="mt-10" -->
			                   </div>
			              </div>		<!-- content -->
			         </section>
		        </form>	 	<!-- KMTFListForm -->
			</div>
 <!-------------------------------------------------------- Modal 팝업 창 영역 ----------------------------------------------------------------------------------------------->			

			<!-- 1. kmtf 관리 : 등록/수정 Modal -->
			<div class="modal fade" id="kmtfModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">${msgs.TX051} ${msgs.TX008}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX044} </span>
			        		<select class="form-control modalInput" id="modalSelectKmtfMode" name="modalSelectKmtfMode"></select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX045}</span>
			        		<select class="form-control modalInput" id="modalSelectKmtfVersion" name="modalSelectKmtfVersion"></select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX046}</span>
			        		<div class="modalInput modalInput" id="modalKmtfCurd"></div>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX048}</span>
			        		<input class="form-control modalInput" type="text" id="modalKmtfSendid" name="modalKmtfSendid" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX047}</span>
			        		<input class="form-control modalInput" type="text" id="modalKmtfRecvid" name="modalKmtfRecvid" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX043}</span>
			        		<input class="form-control modalInput14" type="text" readonly="readonly" id="modalKmtfSendRecvCombined" name="modalKmtfSendRecvCombined" />
			        		<input class="form-control modalInput14" type="text" id="modalKmtfUserSerial" name="modalKmtfUserSerial" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX049} </span>
			        		<select class="form-control modalInput" id="modalSelectKmtfSendTime" name="modalSelectKmtfSendTime"></select>				
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalKmtfIdx" name="modalKmtfIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalRegistBtn" onclick="modalRegistBtn()" data-dismiss="modal">${msgs.TX008}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 1. kmtf 관리 : 경고 Modal -->
			<div class="modal fade" id="kmtfWarnModal" role="dialog" data-keyboard="false" data-backdrop="static" aria-hiden="false">
			  <div class="modal-dialog3">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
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
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- kmtf 관리 : 삭제 Modal -->
			<div class="modal fade" id="kmtfDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg"></li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalKmtfDeleteBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!--kmtf 동기화 Modal -->
			<div class="modal fade" id="kmtfSyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_help.png" />
			      	<p class="modalSyncMsg">${msgs.TX052}</p>
			      	<ul class="modalSyncSubMsgDiv">
			      		<li class="modalSyncSubMsg">*${msgs.TX053}</li>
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
			
 <!-------------------------------------------------------- Modal 팝업 창 영역 ----------------------------------------------------------------------------------------------->			
	
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>