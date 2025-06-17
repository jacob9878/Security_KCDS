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
			<div class="content-wrapper2">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="selectCvipProtocolVer" name="version_idx" value="${cvipListInfo.version_idx}"/>
					<section class="content">
						<div class="box-body-inner">
	                       	<div class="content">
	                          	<div class="mt-10 div_left">
	                          		<div class="div_left_top"> <!-- leftListBox -->
		                            	<div class="btnDiv">
		                            		<c:if test="${cvipListInfo.frameCount eq 0 }"><span id="frameRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX008}"></span></c:if>
		                            		<c:if test="${cvipListInfo.frameCount > 0}"><span id="frameModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX009}"></span></c:if>
		                            	</div>
		                            	
		                          		<div class="rightToplistBox">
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
												          	<th colspan="10">${msgs.TX111}</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="1%">&nbsp;</th>
												          	<th width="4%">${msgs.TX112}</th>
												          	<th width="8%">${msgs.TX113}${msgs.TX116}</th>
												          	<th width="8%">${msgs.TX114}${msgs.TX116}</th>
												          	<th width="8%">${msgs.TX115}${msgs.TX116}</th>
												          	<th width="10%">${msgs.TX127}${msgs.TX129}</th>
												          	<th width="10%">${msgs.TX111}${msgs.TX117}</th>
												          	<th width="13%">${msgs.TX114}${msgs.TX127}${msgs.TX117}</th>
												          	<th width="10%">${msgs.TX114}${msgs.TX128}${msgs.TX117}</th>
												          	<th width="8%">${msgs.TX118}</th>
												        </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${cvipListInfo.frameCount eq 0 }">
															<tr>
																<td colspan="10" class="nosearch_row">${msgs.TX050}</td>
															</tr>
														</c:when>
														<c:otherwise>
															<c:forEach var="cvipFrameList" items="${cvipListInfo.cvipFrameList}" varStatus="frame" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectCvipFrameIdx")'>	
																	<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectCvipFrameIdx" value="${cvipFrameList.frame_idx}" checked></td>
																	<td><c:out value="${cvipFrameList.frame_idx}" /></td>
																	<td><c:out value="${cvipFrameList.len_col_no}" /></td>
																	<td><c:out value="${cvipFrameList.type_col_no}" /></td>
																	<td><c:out value="${cvipFrameList.cnt_col_no}" /></td>
																	<td><c:out value="${cvipFrameList.frame_head_size}" /></td>
																	<c:choose>
																		<c:when test="${cvipFrameList.frame_memb_check eq 0 }">
																			<td>${msgs.TX138}</td>
																		</c:when>
																		<c:when test="${cvipFrameList.frame_memb_check eq 1 }">
																			<td>${msgs.TX137}</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameList.frame_memb_check}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<c:choose>
																		<c:when test="${cvipFrameList.typeh_memb_check eq 0 }">
																			<td>${msgs.TX138}</td>
																		</c:when>
																		<c:when test="${cvipFrameList.typeh_memb_check eq 1 }">
																			<td>${msgs.TX137}</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipFrameList.typeh_memb_check}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<c:choose>
																		<c:when test="${cvipFrameList.typeb_memb_check eq 0 }">
																			<td>${msgs.TX138}</td>
																		</c:when>
																		<c:when test="${cvipFrameList.typeb_memb_check eq 1 }">
																			<td>${msgs.TX137}</td>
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
		                            		<span id="frameMemRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
		                            		<!-- <span id="bodyCopyBtn" class="copyBtn"></span> -->
				                            <span id="frameMemModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
				                            <span id="frameMemDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
		                            	</div>
		                            	
		                          		<div class="rightBottomlistBox">
		                          			<div class="page_count2" style="top:-106px;">
											  	<div class="total_box" style="width: 50px;">${msgs.TX033} <c:out value="${cvipListInfo.frameMemCount}" /></div>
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
														<col width="10%" />
														<col width="10%" />
														<col />
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="11">${msgs.TX111} ${msgs.TX119}</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="1%">&nbsp;</th>
												          	<th width="6%">${msgs.TX042}</th>
												          	<th width="6%">${msgs.TX112}</th>
												          	<th width="10%">${msgs.TX101}</th>
												          	<th width="10%">${msgs.TX120}</th>
												          	<th width="10%">${msgs.TX113}</th>
												          	<th width="10%">${msgs.TX121} ${msgs.TX120}</th>
												          	<th width="10%">${msgs.TX121} ${msgs.TX122}</th>
												          	<th width="10%">${msgs.TX123}</th>
												          	<th width="10%">${msgs.TX124}</th>
												          	<th>${msgs.TX024}</th>
												        </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${cvipListInfo.frameMemCount eq 0 }">
															<tr>
																<td colspan="11" class="nosearch_row">${msgs.TX022}</td>
															</tr>
															<tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr>
														</c:when>
														<c:otherwise>
															<c:forEach var="cvipFrameMemList" items="${cvipListInfo.cvipFrameMemberList}" varStatus="cvip" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectCvipFrameMemberIdx")'>	
																	<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectCvipFrameMemberIdx" value="${cvipFrameMemList.member_idx}"></td>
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
																	<td><c:out value="${cvipFrameMemList.valid_value}" /></td>
																	<c:choose>
																		<c:when test="${cvipFrameMemList.allow eq 0 }">
																			<td>${msgs.TX100}</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.allow eq 1 }">
																			<td>${msgs.TX125}</td>
																		</c:when>
																		<c:when test="${cvipFrameMemList.allow eq 2 }">
																			<td>${msgs.TX126}</td>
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
	                          		<div class="div_right_top div_cvip_right_top" style="height: 24%;">
		                            	<div class="btnDiv">
		                            		<span id="typeRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX008}"></span>
		                            		<!-- <span id="headerCopyBtn" class="copyBtn"></span> -->
				                            <span id="typeModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX009}"></span>
				                            <span id="typeDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX010}"></span>
		                            	</div>
		                            	
		                          		<div class="rightToplistBox">
		                          			<div class="page_count2">
											  	<div class="total_box" style="width: 50px;">${msgs.TX033} <c:out value="${cvipListInfo.typeCount}" /></div>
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
												          	<th colspan="10">${msgs.TX114}</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="1%">&nbsp;</th>
												          	<th width="6%">${msgs.TX112}</th>
												          	<th width="10%">${msgs.TX113}${msgs.TX116}</th>
												          	<th width="10%">${msgs.TX114}${msgs.TX116}</th>
												          	<th width="10%">${msgs.TX114}${msgs.TX122}</th>
												          	<th width="10%">${msgs.TX127}${msgs.TX113}</th>
												          	<th width="10%">${msgs.TX127}${msgs.TX130}</th>
												          	<th width="10%">${msgs.TX128}${msgs.TX113}</th>
												          	<th width="10%">${msgs.TX128}${msgs.TX130}</th>
												          	<th width="10%">${msgs.TX118}</th>
												        </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${cvipListInfo.typeCount eq 0 }">
															<tr>
																<td colspan="10" class="nosearch_row">${msgs.TX022}</td>
															</tr>
															<tr><td></td></tr><tr><td></td></tr>
														</c:when>
														<c:otherwise>
															<c:forEach var="cvipTypeList" items="${cvipListInfo.cvipTypeList}" varStatus="cvip" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectCvipTypeIdx")'>	
																	<td class="hiddenRadio">
																		<input type=radio class="hiddenRadio" name="selectCvipTypeIdx" value="${cvipTypeList.type_idx}"
																		<c:if test="${cvipListInfo.type_idx eq cvipTypeList.type_idx}">checked</c:if>>
																	</td>
																	<td><c:out value="${cvipTypeList.type_idx}" /></td>
																	<td><c:out value="${cvipTypeList.len_col_no}" /></td>
																	<td><c:out value="${cvipTypeList.type_col_no}" /></td>
																	<td><c:out value="${cvipTypeList.type_value}" /></td>
																	<td><c:out value="${cvipTypeList.head_size}" /></td>
																	<c:choose>
																		<c:when test="${cvipTypeList.head_repeat eq 0 }">
																			<td>${msgs.TX134}</td>
																		</c:when>
																		<c:when test="${cvipTypeList.head_repeat eq 1 }">
																			<td>${msgs.TX135}</td>
																		</c:when>
																		<c:otherwise>
																			<td><c:out value="${cvipTypeList.head_repeat}" /></td>
																		</c:otherwise>
																	</c:choose>
																	<td><c:out value="${cvipTypeList.body_size}" /></td>
																	<c:choose>
																		<c:when test="${cvipTypeList.body_repeat eq 0 }">
																			<td>${msgs.TX134}</td>
																		</c:when>
																		<c:when test="${cvipTypeList.body_repeat eq 1 }">
																			<td>${msgs.TX135}</td>
																		</c:when>
																		<c:when test="${cvipTypeList.body_repeat eq 2 }">
																			<td>${msgs.TX136}</td>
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
		                            		<span id="typeMemRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX008}"></span>
		                            		<!-- <span id="bodyCopyBtn" class="copyBtn"></span> -->
				                            <span id="typeMemModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX009}"></span>
				                            <span id="typeMemDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="${msgs.TX010}"></span>
		                            	</div>
		                            	
		                          		<div class="rightBottomlistBox">
		                          			<div class="page_count2">
											  	<div class="total_box" style="width: 50px;">${msgs.TX033} <c:out value="${cvipListInfo.typeMemCount}" /></div>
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
												          	<th colspan="12">${msgs.TX114} ${msgs.TX119}</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="1%">&nbsp;</th>
												          	<th width="6%">${msgs.DI009}</th>
												          	<th width="6%">${msgs.TX042}</th>
												          	<th width="6%">${msgs.TX112}</th>
												          	<th width="10%">${msgs.TX101}</th>
												          	<th width="10%">${msgs.TX114}</th>
												          	<th width="10%">${msgs.TX113}</th>
												          	<th width="10%">${msgs.TX121}${msgs.TX120}</th>
												          	<th width="10%">${msgs.TX121}${msgs.TX122}</th>
												          	<th width="8%">${msgs.TX123}</th>
												          	<th width="8%">${msgs.TX124}</th>
												          	<th >${msgs.TX024}</th>
												        </tr>
												      </thead>
												      <tbody>
													<c:choose>
														<c:when test="${cvipListInfo.typeMemCount eq 0 }">
															<tr>
																<td colspan="12" class="nosearch_row">${msgs.TX022}</td>
															</tr>
															<tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr><tr><td></td></tr>
														</c:when>
														<c:otherwise>
															<c:forEach var="cvipTypeMemberList" items="${cvipListInfo.cvipTypeMemberList}" varStatus="cvip" >
																<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectCvipTypeMemberIdx")'>	
																	<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectCvipTypeMemberIdx" value="${cvipTypeMemberList.member_idx}"></td>
																	<c:choose>
																		<c:when test="${cvipTypeMemberList.col_kind eq 1 }">
																			<td>${msgs.TX127}</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.col_kind eq 2 }">
																			<td>${msgs.TX128}</td>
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
																	<td><c:out value="${cvipTypeMemberList.valid_value}" /></td>
																	<c:choose>
																		<c:when test="${cvipTypeMemberList.allow eq 0 }">
																			<td>${msgs.TX100}</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.allow eq 1 }">
																			<td>${msgs.TX125}</td>
																		</c:when>
																		<c:when test="${cvipTypeMemberList.allow eq 2 }">
																			<td>${msgs.TX126}</td>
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
			</div>
			
			<!-- Frame 등록/수정 Modal -->
			<div class="modal fade" id="cvipFrameModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-cvipFrame-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title"></h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* ${msgs.TX113}${msgs.TX116} </span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameLenColNo" name="modalCvipFrameLenColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* ${msgs.TX114}${msgs.TX116}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameTypeColNo" name="modalCvipFrameTypeColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* ${msgs.TX115}${msgs.TX116}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameCntColNo" name="modalCvipFrameCntColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* ${msgs.TX111}${msgs.TX119} ${msgs.TX117}</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalCvipFrameMemberCheck" name="modalCvipFrameMemberCheck" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* ${msgs.TX114}${msgs.TX127} ${msgs.TX117}</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalCvipFrameTypeHeaderMemberCheck" name="modalCvipFrameTypeHeaderMemberCheck" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* ${msgs.TX114}${msgs.TX128} ${msgs.TX117}</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalCvipFrameTypeBodyMemberCheck" name="modalCvipFrameTypeBodyMemberCheck" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub cvipFrameSub">* ${msgs.TX118}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipMinusLen" name="modalCvipMinusLen" />
			        	</li>
			        	<li>
				        	<p class="modalWarnText" style="display: none;">* ${msgs.TX030}<span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modalCvipFrameIdx" name="modalCvipFrameIdx" />
				        </li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalFrameRegistBtn">${msgs.TX008}</button>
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
			        <h4 class="modal-title"></h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX042}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberColNo" name="modalCvipFrameMemberColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX101}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberColName" name="modalCvipFrameMemberColName" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX114}</span>
			        		<select class="form-control modalInput" id="modalCvipFrameMemberColType" name="modalCvipFrameMemberColType">
								<option value="">${msgs.TX041}</option>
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
			        		<span class="madalSub">* ${msgs.TX113}</span>
			        		<select class="form-control modalInput" id="modalCvipFrameMemberColLen" name="modalCvipFrameMemberColLen">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="1">1</option>
							  	<option value="2">2</option>
							  	<option value="4">4</option>
							  	<option value="8">8</option>
			        		</select>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberColLenInput" name="modalCvipFrameMemberColLenInput" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX121}${msgs.TX120}</span>
							<select class="form-control modalInput" id="modalCvipFrameMemberVaildType" name="modalCvipFrameMemberVaildType">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="0">None</option>
							  	<option value="1">List</option>
							  	<option value="2">Regx</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipFrameMemberGrp">* ${msgs.TX121} ${msgs.TX122}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberVaildValue" name="modalCvipFrameMemberVaildValue" />
			        		<select class="form-control modalInput" id="modalCvipFrameMemberRegxGrpKey" name="modalCvipFrameMemberRegxGrpKey">
								<option value="">${msgs.TX041}</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX123}</span>
							<select class="form-control modalInput" id="modalCvipFrameMemberAllow" name="modalCvipFrameMemberAllow">
							  	<option value="0">${msgs.TX100}</option>
							  	<option value="1">${msgs.TX125}</option>
							  	<option value="2">${msgs.TX126}</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipFrameMemberEndianGrp">${msgs.TX124}</span>
			        		<select class="form-control modalInput" id="modalCvipFrameMemberEndian" name="modalCvipFrameMemberEndian">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="0">little</option>
							  	<option value="1">big</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX024}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipFrameMemberNote" name="modalCvipFrameMemberNote" />
			        	</li>
			        	<li>
				        	<p class="modalFrameMemberWarnText" style="display: none;">* ${msgs.TX030}<span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modalCvipFrameMemberIdx" name="modalCvipFrameMemberIdx" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalFrameMemberRegistBtn">${msgs.TX008}</button>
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
			        <h4 class="modal-title"></h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX113}${msgs.TX116}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeLenColNo" name="modalCvipTypeLenColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX114}${msgs.TX116}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeColNo" name="modalCvipTypeColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX114}${msgs.TX122}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeValue" name="modalCvipTypeValue" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX127}${msgs.TX130}</span>
			        		<select class="form-control modalInput" id="modalCvipTypeHeadRepeat" name="modalCvipTypeHeadRepeat">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="0">${msgs.TX134}</option>
							  	<option value="1">${msgs.TX135}</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX128}${msgs.TX130}</span>
			        		<select class="form-control modalInput" id="modalCvipTypeBodyRepeat" name="modalCvipTypeBodyRepeat">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="0">${msgs.TX134}</option>
							  	<option value="1">${msgs.TX135}</option>
							  	<option value="1">${msgs.TX136}</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX118}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMinusLen" name="modalCvipTypeMinusLen" />
			        	</li>
			        	<li>
				        	<p class="modalTypeWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modalCvipTypeFrameIdx" name="modalCvipTypeFrameIdx" />
				        	<input class="form-control modalInput" type="hidden" id="modalCvipTypeIdx" name="modalCvipTypeIdx" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalTypeRegistBtn">${msgs.TX008}</button>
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
			        <h4 class="modal-title"></h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* ${msgs.DI009}</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberColKind" name="modalCvipTypeMemberColKind">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="1">${msgs.TX127}</option>
							  	<option value="2">${msgs.TX128}</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX042}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMemberColNo" name="modalCvipTypeMemberColNo" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX101}</span>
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
			        		<span class="madalSub modalCvipTypeMemberColType">* ${msgs.TX114}</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberColType" name="modalCvipTypeMemberColType">
								<option value="">${msgs.TX041}</option>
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
			        		<span class="madalSub modalCvipTypeMemberColType2">* ${msgs.TX113}(Size-Data)</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberColType2" name="modalCvipTypeMemberColType2">
								<option value="">${msgs.TX041}</option>
							  	<option value="1">Integer-Hexa</option>
							  	<option value="2">Integer-Text</option>
							  	<option value="3">Text-Hexa</option>
							  	<option value="4">Text-Text</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX113}</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberColLen" name="modalCvipTypeMemberColLen">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="1">1</option>
							  	<option value="2">2</option>
							  	<option value="4">4</option>
							  	<option value="8">8</option>
			        		</select>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMemberColLenInput" name="modalCvipTypeMemberColLenInput" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX121} ${msgs.TX120}</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberVaildType" name="modalCvipTypeMemberVaildType">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="0">None</option>
							  	<option value="1">List</option>
							  	<option value="2">Regx</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipTypeMemberGrp">* ${msgs.TX121} ${msgs.TX122}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMemberVaildValue" name="modalCvipTypeMemberVaildValue" />
			        		<select class="form-control modalInput" id="modalCvipTypeMemberRegxGrpKey" name="modalCvipTypeMemberRegxGrpKey">
								<option value="">${msgs.TX041}</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX123}</span>
							<select class="form-control modalInput" id="modalCvipTypeMemberAllow" name="modalCvipTypeMemberAllow">
							  	<option value="0" selected>${msgs.TX100}</option>
							  	<option value="1">${msgs.TX125}</option>
							  	<option value="2">${msgs.TX126}</option>
							</select>
			        	</li>
			        	<li>
			        		<span class="madalSub modalCvipTypeMemberEndianGrp">${msgs.TX124}</span>
			        		<select class="form-control modalInput" id="modalCvipTypeMemberEndian" name="modalCvipTypeMemberEndian">
			        			<option value="">${msgs.TX041}</option>
							  	<option value="0">little</option>
							  	<option value="1">big</option>
			        		</select>
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX024}</span>
			        		<input class="form-control modalInput" type="text" id="modalCvipTypeMemberNote" name="modalCvipTypeMemberNote" />
			        	</li>
			        	<li>
				        	<p class="modalTypeMemberWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
				        	<input class="form-control modalInput" type="hidden" id="modalCvipMemberTypeIdx" name="modalCvipMemberTypeIdx" />
				        	<input class="form-control modalInput" type="hidden" id="modalCvipTypeMemberIdx" name="modalCvipTypeMemberIdx" />
			        	</li>
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" id="modalTypeMemRegistBtn">${msgs.TX008}</button>
			      </div>
			    </div>
			  </div>
			</div>
		</div>
	</body>
</html>