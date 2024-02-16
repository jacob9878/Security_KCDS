<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/protocol/cvip.js"></script>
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
				<form id="cvipForm" commandName="cvipInfo" action="cvip" method="POST">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="version_idx" name="version_idx" value="${cvipListInfo.version_idx}"/>
					<input type="hidden" id="frame_idx" name="frame_idx" value="${cvipListInfo.frame_idx}"/>
					<input type="hidden" id="member_idx" name="member_idx" value="${cvipListInfo.member_idx}"/>
					<input type="hidden" id="type_idx" name="type_idx" value="${cvipListInfo.type_idx}"/>
					<input type="hidden" id="protocol" name="protocol" value="${cvipListInfo.protocol}" />
					<input type="hidden" id="type" name="type" value="${cvipListInfo.type}"/>
					
					<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 프로토콜 설정</span></a></li>
						    <li><a href="#"><span>/ CVIP 관리</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
					</section>
					
					<section class="content">
						<div class="box-header">
							<h3 class="box-title">CVIP 관리</h3>
							<div class="excelDiv">
								<span id="cvipSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="동기화"></span>
								<!-- <span id="cvipExportBtn" class="exportBtn" onclick="doExcel()"></span>
	                			<span id="cvipImportBtn" class="importBtn"></span> -->
							</div>
						</div>
						
						<div class="box-body">
	                       	<div class="content">
	                       		<div class="tableDiv tableDiv2">
	                       			<table class="table">
										<tbody>
											<tr>
												<th>프로토콜</th>
											    <td>
													<select id="selectProtocol" name="selectProtocol" class="form-control"></select>
											    </td>
											    <th>프로토콜 버전</th>
											    <td>
													<select id="selectProtocolVer" name="selectProtocolVer" class="form-control">
														<option value="-1">선택</option>
													</select>
											    </td>
											</tr>
											
											<input type="hidden" id="selectProtocolVerValue" value="${cvipListInfo.protocol_version}" />
										</tbody>
									</table>
	                       		</div>
		                       	
	                          	<div class="mt-10 div_left">
	                          		<div class="div_left_top"> <!-- leftListBox -->
		                            	<div class="btnDiv">
		                            		<span id="frameRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
		                            		<!-- <span id="headerCopyBtn" class="copyBtn"></span> -->
				                            <span id="frameModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
				                            <span id="frameDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                            	</div>
		                            	
		                          		<div class="rightToplistBox">
		                          			<%-- <div class="page_count2">
											  	<div class="total_box">Total <c:out value="${cvipListInfo.frameCount}" /></div>
											</div> --%>
											
											<div class="tableSubDiv6">
												<table class="table-bordered tableList" id="cvipFrameTable">
													<colgroup>
														<col width="1%" />
														<col width="4%" />
														<col width="8%" />
														<col width="8%" />
														<col width="8%"/>
														<col width="10%"/>
														<col width="10%"/>
														<col width="13%"/>
														<col width="10%"/>
														<col width="8%"/>
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="10">Frame</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="1%">&nbsp;</th>
												          	<th width="4%">Idx</th>
												          	<th width="8%">Len Col No</th>
												          	<th width="8%">Type Col No</th>
												          	<th width="8%">Cnt Col No</th>
												          	<th width="10%">Head Size</th>
												          	<th width="10%">Frame Check</th>
												          	<th width="13%">Type Header Check</th>
												          	<th width="10%">Type Body Check</th>
												          	<th width="8%">Minus len</th>
												        </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${cvipListInfo.frameCount eq 0 }">
															<tr>
																<td colspan="10" class="nosearch_row">검색 결과가 없습니다.</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:forEach var="cvipFrameList" items="${cvipListInfo.cvipFrameList}" varStatus="cvip" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectCvipFrameIdx")'>	
																	<td class="hiddenRadio"><input type=radio id="selectCvipFrameIdx" class="hiddenRadio" name="selectCvipFrameIdx" value="${cvipFrameList.frame_idx}"></td>
																	<td><c:out value="${cvipFrameList.frame_idx}" /></td>
																	<td><c:out value="${cvipFrameList.len_col_no}" /></td>
																	<td><c:out value="${cvipFrameList.type_col_no}" /></td>
																	<td><c:out value="${cvipFrameList.cnt_col_no}" /></td>
																	<td><c:out value="${cvipFrameList.frame_head_size}" /></td>
																	<c:choose>
																		<c:when test="${cvipFrameList.frame_memb_check eq 0 }">
																			<td>Non Check</td>
																		</c:when>
																		<c:when test="${cvipFrameList.frame_memb_check eq 1 }">
																			<td>Check</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameList.frame_memb_check}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<c:choose>
																		<c:when test="${cvipFrameList.typeh_memb_check eq 0 }">
																			<td>Non Check</td>
																		</c:when>
																		<c:when test="${cvipFrameList.typeh_memb_check eq 1 }">
																			<td>Check</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameList.typeh_memb_check}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<c:choose>
																		<c:when test="${cvipFrameList.typeb_memb_check eq 0 }">
																			<td>Non Check</td>
																		</c:when>
																		<c:when test="${cvipFrameList.typeb_memb_check eq 1 }">
																			<td>Check</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameList.typeb_memb_check}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<td><c:out value="${cvipFrameList.minus_len}" /></td>
																</tr>
															</c:forEach>
														</c:otherwise>
													</c:choose>
													</tbody>
												</table>
											</div>
		                          		</div>
		                          	</div>
		                          	
		                            <div class="mt-10 div_left_bottom">
		                            	<div class="btnDiv" style="top:-106px;">
		                            		<span id="frameMemRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
		                            		<!-- <span id="bodyCopyBtn" class="copyBtn"></span> -->
				                            <span id="frameMemModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
				                            <span id="frameMemDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                            	</div>
		                            	
		                          		<div class="rightBottomlistBox">
		                          			<div class="page_count2" style="top:-106px;">
											  	<div class="total_box" style="width: 50px;">Total <c:out value="${cvipListInfo.frameMemCount}" /></div>
											</div>
											
											<div class="tableSubDiv8">
												<table class="table-bordered tableList" id="cvipFrameMemTable">
													<colgroup>
														<col width="1%" />
														<col width="6%" />
														<col width="6%" />
														<col width="10%" />
														<col width="10%" />
														<col width="10%"/>
														<col width="10%" />
														<col width="10%" />
														<%-- <col width="10%" /> --%>
														<col width="10%" />
														<col width="10%" />
														<col />
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="11">Frame Member</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="1%">&nbsp;</th>
												          	<th width="6%">No</th>
												          	<th width="6%">Idx</th>
												          	<th width="10%">Name</th>
												          	<th width="10%">Type</th>
												          	<th width="10%">길이</th>
												          	<th width="10%">필터 타입</th>
												          	<th width="10%">필터 값</th>
												          	<!-- <th width="10%">Regx Grp Key</th> -->
												          	<th width="10%">허용여부</th>
												          	<th width="10%">Endian</th>
												          	<th>비고</th>
												        </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${cvipListInfo.frameMemCount eq 0 }">
															<tr>
																<td colspan="11" class="nosearch_row">검색 결과가 없습니다.</td>
															</tr>
															<tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr>
														</c:when>
														<c:otherwise>
															<c:forEach var="cvipFrameMemList" items="${cvipListInfo.cvipFrameMemberList}" varStatus="cvip" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectCvipFrameMemberIdx")'>	
																	<td class="hiddenRadio"><input type=radio id="selectCvipFrameMemberIdx" class="hiddenRadio" name="selectCvipFrameMemberIdx" value="${cvipFrameMemList.member_idx}"></td>
																	<td><c:out value="${cvipFrameMemList.col_no}" /></td>
																	<td><c:out value="${cvipFrameMemList.member_idx}" /></td>
																	<td><c:out value="${cvipFrameMemList.col_name}" /></td>
																	<c:choose>
																		<c:when test="${cvipFrameMemList.col_type eq 1 }">
																			<td>Integer</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.col_type eq 2 }">
																			<td>Float</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.col_type eq 3 }">
																			<td>Double</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.col_type eq 4 }">
																			<td>Text</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.col_type eq 5 }">
																			<td>Hexa</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.col_type eq 6 }">
																			<td>Bit</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.col_type eq 11 }">
																			<td>Unsigned<br>Integer</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameMemList.col_type}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<td><c:out value="${cvipFrameMemList.col_len}" /></td>
																	<c:choose>
																		<c:when test="${cvipFrameMemList.valid_type eq 0 }">
																			<td>None</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.valid_type eq 1 }">
																			<td>List</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.valid_type eq 2 }">
																			<td>Regx</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameMemList.valid_type}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<%-- <c:choose>
																		<c:when test="${cvipFrameMemList.valid_type eq 2 }">
																			<td><c:out value="${cvipFrameMemList.regx_grp_key}" /></td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameMemList.valid_value}" /></td>
																		</c:otherwise>
																	</c:choose> --%>
																	<td><c:out value="${cvipFrameMemList.valid_value}" /></td>
																	<c:choose>
																		<c:when test="${cvipFrameMemList.allow eq 0 }">
																			<td>미사용</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.allow eq 1 }">
																			<td>허용</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.allow eq 2 }">
																			<td>차단</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameMemList.allow}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<c:choose>
																		<c:when test="${cvipFrameMemList.endian eq 0}">
																			<td>little</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.endian eq 1}">
																			<td>big</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameMemList.endian}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<td><c:out value="${cvipFrameMemList.note}" /></td>
																</tr>
															</c:forEach>
														</c:otherwise>
													</c:choose>
													</tbody>
												</table>
											</div>
		                          		</div>
		                          	</div>
	                          	</div>
	                          	
	                          	<div class="mt-10 div_right" style="height: 88%">
	                          		<div class="div_right_top div_cvip_right_top" style="height: 15%;">
		                            	<div class="btnDiv">
		                            		<span id="typeRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
		                            		<!-- <span id="headerCopyBtn" class="copyBtn"></span> -->
				                            <span id="typeModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
				                            <span id="typeDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                            	</div>
		                            	
		                          		<div class="rightToplistBox">
		                          			<div class="page_count2">
											  	<div class="total_box" style="width: 50px;">Total <c:out value="${cvipListInfo.typeCount}" /></div>
											</div>
											
											<div class="tableSubDiv7">
												<table class="table-bordered tableList" id="cvipTypeTable">
													<colgroup>
														<col width="1%" />
														<col width="6%" />
														<col width="10%" />
														<col width="10%" />
														<col width="10%"/>
														<col width="10%" />
														<col width="10%" />
														<col width="10%" />
														<col width="10%" />
														<col width="10%" />
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="10">Type</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="1%">&nbsp;</th>
												          	<th width="6%">Idx</th>
												          	<th width="10%">Len col no</th>
												          	<th width="10%">Type col no</th>
												          	<th width="10%">Type value</th>
												          	<th width="10%">Head size</th>
												          	<th width="10%">Head repeat</th>
												          	<th width="10%">Body size</th>
												          	<th width="10%">Body repeat</th>
												          	<th width="10%">Minus len</th>
												        </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${cvipListInfo.typeCount eq 0 }">
															<tr>
																<td colspan="10" class="nosearch_row">검색 결과가 없습니다.</td>
															</tr>
															<tr><td></td></tr><tr><td></td></tr>
														</c:when>
														<c:otherwise>
															<c:forEach var="cvipTypeList" items="${cvipListInfo.cvipTypeList}" varStatus="cvip" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectCvipTypeIdx")'>	
																	<td class="hiddenRadio"><input type=radio id="selectCvipTypeIdx" class="hiddenRadio" name="selectCvipTypeIdx" value="${cvipTypeList.type_idx}"></td>
																	<td><c:out value="${cvipTypeList.type_idx}" /></td>
																	<td><c:out value="${cvipTypeList.len_col_no}" /></td>
																	<td><c:out value="${cvipTypeList.type_col_no}" /></td>
																	<td><c:out value="${cvipTypeList.type_value}" /></td>
																	<td><c:out value="${cvipTypeList.head_size}" /></td>
																	<c:choose>
																		<c:when test="${cvipTypeList.head_repeat eq 0 }">
																			<td>no repeat</td>
																		</c:when>
																		<c:when test="${cvipTypeList.head_repeat eq 1 }">
																			<td>repeat</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipTypeList.head_repeat}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<td><c:out value="${cvipTypeList.body_size}" /></td>
																	<c:choose>
																		<c:when test="${cvipTypeList.body_repeat eq 0 }">
																			<td>no repeat</td>
																		</c:when>
																		<c:when test="${cvipTypeList.body_repeat eq 1 }">
																			<td>repeat</td>
																		</c:when>
																		<c:when test="${cvipTypeList.body_repeat eq 2 }">
																			<td>self repeat</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipTypeList.body_repeat}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<td><c:out value="${cvipTypeList.minus_len}" /></td>
																</tr>
															</c:forEach>
														</c:otherwise>
													</c:choose>
													</tbody>
												</table>
											</div>
		                          		</div>
		                          	</div>
		                          	
		                            <div class="mt-10 div_right_bottom div_cvip_right_bottom">
		                            	<div class="btnDiv">
		                            		<span id="typeMemRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
		                            		<!-- <span id="bodyCopyBtn" class="copyBtn"></span> -->
				                            <span id="typeMemModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
				                            <span id="typeMemDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                            	</div>
		                            	
		                          		<div class="rightBottomlistBox">
		                          			<div class="page_count2">
											  	<div class="total_box" style="width: 50px;">Total <c:out value="${cvipListInfo.typeMemCount}" /></div>
											</div>
											
											<div class="tableSubDiv9">
												<table class="table-bordered tableList" id="cvipTypeMemTable">
													<colgroup>
														<col width="1%" />
														<col width="6%" />
														<col width="6%" />
														<col width="6%" />
														<col width="10%" />
														<col width="10%"/>
														<col width="10%" />
														<col width="10%" />
														<col width="10%" />
														<%-- <col width="10%" /> --%>
														<col width="8%" />
														<col width="8%" />
														<col />
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="12">Type Member</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="1%">&nbsp;</th>
												          	<th width="6%">구분</th>
												          	<th width="6%">No</th>
												          	<th width="6%">Idx</th>
												          	<th width="10%">Name</th>
												          	<th width="10%">Type</th>
												          	<th width="10%">길이</th>
												          	<th width="10%">필터 타입</th>
												          	<th width="10%">필터 값</th>
												          	<!-- <th width="10%">Regx grp key</th> -->
												          	<th width="8%">허용여부</th>
												          	<th width="8%">Endian</th>
												          	<th >비고</th>
												        </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${cvipListInfo.typeMemCount eq 0 }">
															<tr>
																<td colspan="12" class="nosearch_row">검색 결과가 없습니다.</td>
															</tr>
															<tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr>
														</c:when>
														<c:otherwise>
															<c:forEach var="cvipTypeMemberList" items="${cvipListInfo.cvipTypeMemberList}" varStatus="cvip" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectCvipTypeMemberIdx")'>	
																	<td class="hiddenRadio"><input type=radio id="selectCvipTypeMemberIdx" class="hiddenRadio" name="selectCvipTypeMemberIdx" value="${cvipTypeMemberList.member_idx}"></td>
																	<c:choose>
																		<c:when test="${cvipTypeMemberList.col_kind eq 1 }">
																			<td>header</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_kind eq 2 }">
																			<td>body</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipTypeMemberList.col_kind}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<td><c:out value="${cvipTypeMemberList.col_no}" /></td>
																	<td><c:out value="${cvipTypeMemberList.member_idx}" /></td>
																	<td><c:out value="${cvipTypeMemberList.col_name}" /></td>
																	<c:choose>
																		<c:when test="${cvipTypeMemberList.col_type eq 1 }">
																			<td>Integer</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 2 }">
																			<td>Float</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 3 }">
																			<td>Double</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 4 }">
																			<td>Text</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 5 }">
																			<td>Hexa</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 6 }">
																			<td>Bit</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 11 }">
																			<td>Unsigned<br>Integer</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 21 }">
																			<td>Integer<br>-Hexa</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 22 }">
																			<td>Integer<br>-Text</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 23 }">
																			<td>Text<br>-Hexa</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_type eq 24 }">
																			<td>Text<br>-Text</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipTypeMemberList.col_type}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<td><c:out value="${cvipTypeMemberList.col_len}" /></td>
																	<c:choose>
																		<c:when test="${cvipTypeMemberList.valid_type eq 0 }">
																			<td>None</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.valid_type eq 1 }">
																			<td>List</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.valid_type eq 2 }">
																			<td>Regx</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipTypeMemberList.valid_type}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<%-- <c:choose>
																		<c:when test="${cvipTypeMemberList.valid_type eq 2 }">
																			<td><c:out value="${cvipTypeMemberList.regx_grp_key}" /></td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipTypeMemberList.valid_value}" /></td>
																		</c:otherwise>
																	</c:choose> --%>
																	<td><c:out value="${cvipTypeMemberList.valid_value}" /></td>
																	<c:choose>
																		<c:when test="${cvipTypeMemberList.allow eq 0 }">
																			<td>미사용</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.allow eq 1 }">
																			<td>허용</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.allow eq 2 }">
																			<td>차단</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipTypeMemberList.allow}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<c:choose>
																		<c:when test="${cvipTypeMemberList.endian eq 0}">
																			<td>little</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.endian eq 1}">
																			<td>big</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipTypeMemberList.endian}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<td><c:out value="${cvipTypeMemberList.note}" /></td>
																</tr>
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
			
			<!-- Frame 등록/수정 Modal -->
			<div class="modal fade" id="cvipFrameModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-cvipFrame-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">CVIP Frame 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* Len col no </span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameLenColNo" name="modalCvipFrameLenColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* Type col no</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameTypeColNo" name="modalCvipFrameTypeColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* Cnt col no</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameCntColNo" name="modalCvipFrameCntColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* Frame Member Check</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalCvipFrameMemberCheck" name="modalCvipFrameMemberCheck" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* Type Header Member Check</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalCvipFrameTypeHeaderMemberCheck" name="modalCvipFrameTypeHeaderMemberCheck" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* Type Body Member Check</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalCvipFrameTypeBodyMemberCheck" name="modalCvipFrameTypeBodyMemberCheck" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* Minus len</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipMinusLen" name="modalCvipMinusLen" />
			        	</li>
			        	
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalCvipFrameIdx" name="modalCvipFrameIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalFrameRegistBtn" data-dismiss="modal" onclick="modalFrameRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- Frame Member 등록/수정 Modal -->
			<div class="modal fade" id="cvipFrameMemModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">CVIP Frame Member 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* No</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberColNo" name="modalCvipFrameMemberColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Name</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberColName" name="modalCvipFrameMemberColName" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Type</span>
			        		<select class="form-control modalInput" id="modalCvipFrameMemberColType" name="modalCvipFrameMemberColType">
								<option value="">선택</option>
							  	<option value="1">Integer</option>
							  	<option value="2">Float</option>
							  	<option value="3">Double</option>
							  	<option value="4">Text</option>
							  	<option value="5">Hexa</option>
							  	<option value="11">Unsigned Integer</option>
							  	<option value="6">Bit</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 길이</span>
			        		<select class="form-control modalInput" id="modalCvipFrameMemberColLen" name="modalCvipFrameMemberColLen">
			        			<option value="">선택</option>
							  	<option value="1">1</option>
							  	<option value="2">2</option>
							  	<option value="4">4</option>
							  	<option value="8">8</option>
			        		</select>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberColLenInput" name="modalCvipFrameMemberColLenInput" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* 필터 타입</span>
							<select class="form-control modalInput" id="modalCvipFrameMemberVaildType" name="modalCvipFrameMemberVaildType">
			        			<option value="">선택</option>
							  	<option value="0">None</option>
							  	<option value="1">List</option>
							  	<option value="2">Regx</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipFrameMemberGrp">* 필터 값</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberVaildValue" name="modalCvipFrameMemberVaildValue" />
			        		<select class="form-control modalInput" id="modalCvipFrameMemberRegxGrpKey" name="modalCvipFrameMemberRegxGrpKey">
								<option value="">선택</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 허용여부</span>
							<select class="form-control modalInput" id="modalCvipFrameMemberAllow" name="modalCvipFrameMemberAllow">
							  	<option value="0">미사용</option>
							  	<option value="1">허용</option>
							  	<option value="2">차단</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipFrameMemberEndianGrp">Endian</span>
			        		<select class="form-control modalInput" id="modalCvipFrameMemberEndian" name="modalCvipFrameMemberEndian">
			        			<option value="">선택</option>
							  	<option value="0">little</option>
							  	<option value="1">big</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">비고</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberNote" name="modalCvipFrameMemberNote" />
			        	</li>
			        	
			        	<p class="modalFrameMemberWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalCvipFrameMemberFrameIdx" name="modalCvipFrameMemberFrameIdx" />
			        	<input class="form-control modalInput" type="hidden" id="modalCvipFrameMemberIdx" name="modalCvipFrameMemberIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalFrameMemberRegistBtn" data-dismiss="modal" onclick="modalFrameMemberRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- Type 등록/수정 Modal -->
			<div class="modal fade" id="cvipTypeModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">CVIP Type 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* Len col no</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeLenColNo" name="modalCvipTypeLenColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Type col no</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeColNo" name="modalCvipTypeColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Type value</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeValue" name="modalCvipTypeValue" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Head repeat</span>
			        		<select class="form-control modalInput" id="modalCvipTypeHeadRepeat" name="modalCvipTypeHeadRepeat">
			        			<option value="">선택</option>
							  	<option value="0">no repeat</option>
							  	<option value="1">repeat</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* Body repeat</span>
			        		<select class="form-control modalInput" id="modalCvipTypeBodyRepeat" name="modalCvipTypeBodyRepeat">
			        			<option value="">선택</option>
							  	<option value="0">no repeat</option>
							  	<option value="1">repeat</option>
							  	<option value="2">self repeat</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* Minus len</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMinusLen" name="modalCvipTypeMinusLen" />
			        	</li>
			        	
			        	<p class="modalTypeWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalCvipTypeFrameIdx" name="modalCvipTypeFrameIdx" />
			        	<input class="form-control modalInput" type="hidden" id="modalCvipTypeIdx2" name="modalCvipTypeIdx2" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalTypeRegistBtn" data-dismiss="modal" onclick="modalTypeRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- Type Member 등록/수정 Modal -->
			<div class="modal fade" id="cvipTypeMemModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">CVIP Type Member 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* 구분</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberColKind" name="modalCvipTypeMemberColKind">
			        			<option value="">선택</option>
							  	<option value="1">header</option>
							  	<option value="2">body</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* No</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMemberColNo" name="modalCvipTypeMemberColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Name</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMemberColName" name="modalCvipTypeMemberColName" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Fixed</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberColTypeFixed" name="modalCvipTypeMemberColTypeFixed">
							  	<option value="0" selected="selected">Fixed</option>
							  	<option value="2">Variable</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipTypeMemberColType">* Type</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberColType" name="modalCvipTypeMemberColType">
								<option value="">선택</option>
							  	<option value="1">Integer</option>
							  	<option value="2">Float</option>
							  	<option value="3">Double</option>
							  	<option value="4">Text</option>
							  	<option value="5">Hexa</option>
							  	<option value="11">Unsigned Integer</option>
							  	<option value="6">Bit</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipTypeMemberColType2">* Type(Size-Data)</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberColType2" name="modalCvipTypeMemberColType2">
								<option value="">선택</option>
							  	<option value="1">Integer-Hexa</option>
							  	<option value="2">Integer-Text</option>
							  	<option value="3">Text-Hexa</option>
							  	<option value="4">Text-Text</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 길이</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberColLen" name="modalCvipTypeMemberColLen">
			        			<option value="">선택</option>
							  	<option value="1">1</option>
							  	<option value="2">2</option>
							  	<option value="4">4</option>
							  	<option value="8">8</option>
			        		</select>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMemberColLenInput" name="modalCvipTypeMemberColLenInput" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* 필터 타입</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberVaildType" name="modalCvipTypeMemberVaildType">
			        			<option value="">선택</option>
							  	<option value="0">None</option>
							  	<option value="1">List</option>
							  	<option value="2">Regx</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipTypeMemberGrp">* 필터 값</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMemberVaildValue" name="modalCvipTypeMemberVaildValue" />
			        		<select class="form-control modalInput" id="modalCvipTypeMemberRegxGrpKey" name="modalCvipTypeMemberRegxGrpKey">
								<option value="">선택</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* 허용여부</span>
							<select class="form-control modalInput" id="modalCvipTypeMemberAllow" name="modalCvipTypeMemberAllow">
							  	<option value="0">미사용</option>
							  	<option value="1">허용</option>
							  	<option value="2">차단</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipTypeMemberEndianGrp">Endian</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberEndian" name="modalCvipTypeMemberEndian">
			        			<option value="">선택</option>
							  	<option value="0">little</option>
							  	<option value="1">big</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">비고</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMemberNote" name="modalCvipTypeMemberNote" />
			        	</li>
			        	
			        	<p class="modalTypeMemberWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	
			        	<input class="form-control modalInput" type="hidden" id="modalCvipMemberTypeIdx" name="modalCvipMemberTypeIdx" />
			        	<input class="form-control modalInput" type="hidden" id="modalCvipTypeMemberIdx" name="modalCvipTypeMemberIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalTypeMemRegistBtn" data-dismiss="modal" onclick="modalTypeMemRegistBtn()">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 삭제 Modal -->
			<div class="modal fade" id="cvipDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg">* 삭제한 CVIP(은/는) 복구하실 수 없습니다.</li>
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
			<div class="modal fade" id="cvipWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog3">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_err.png" />
			      	<p class="modalWarnMsg">프로토콜 버전을 선택하세요.</p>
			      	<ul class="modalWarnSubMsgDiv">
			      		<li class="modalWarnSubMsg">* RAWS TYPE 등록 시 프로토콜 버전이 선택되어야 합니다.</li>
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
			<div class="modal fade" id="cvipSyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalSyncSubMsg">* 동기화 전에는 CVIP가 반영 되지 않습니다.</li>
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