<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<!DOCTYPE html>
<html>
	<head>
		<script src="/js/protocol/filtermime.js"></script>
		<meta charset="UTF-8">
	</head>
	<body>
		<div class="wrapper">
			<div class="content-wrapper2">
				<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
				
				<section class="content">
					<!-- left mime_type_list 목록 start -->
					<div class="box-body-inner box-body-inner-left_45">
						<input type="hidden" id="selectProtocolVer"  name="version_idx" value="${mimeTypeListInfo.version_idx}" />
						<div class="content">
							<!-- mime 검색 -->
							<div class="tableDiv3">
	                       		<table class="table">
									<tbody>
										<tr>
											<th>${msgs.TX103}</th>
											<td>
												<input class="form-control" type="text" id="selectMime" name="selectMime"/>
											</td>
										</tr>
									</tbody>
								</table>
	                   		</div>
	                   		<!-- mime_type_list 데이터 출력 -->
	                   		<div class="mt-15">
								<div class="listBox">
									<div id="mimeCheckbox" class="check_count">${msgs.TX041}<span class="check_num">0</span></div>
									<div class="tableSubDiv40">
										<table class="table-bordered tableList" id="mimeTable">
											<colgroup>
												<col width="1%"/>
							         			<col width="20%"/>
							         			<col width="20%"/>
											</colgroup>
											<thead>
												<tr id="tableTopTitle" class="topTitle3">
													<th colspan="10%">${msgs.TX103} ${msgs.TX159}</th>
												</tr>
												<tr class="subTitle4">
													<th width="1%"><input type="checkbox" id="selectMimeIdxAll"></th>
													<th width="20%">${msgs.TX102}</th>
													<th width="20%">${msgs.TX103}</th>
												</tr>
											</thead>
											<tbody class="tbodyLine">
												<c:choose>
													<c:when test="${mimeTypeListInfo.mimeCount eq 0}">
														<tr>
															<td colspan="3" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:forEach var="mimeList" items="${mimeTypeListInfo.mimeTypeList}" varStatus="mime">
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='checkboxClickListEvent(this, "selectMimeIdx")'>
					         									<td><input type="checkbox" name="selectMimeIdx" value="${mimeList.idx}" ></td>
					         									<td class="inLine"><c:out value="${mimeList.grp_name}" /></td>
					         									<td class="inLine"><c:out value="${mimeList.mime}" /></td>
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
					<div class="box-body-inner-center">
				        <div class="btnDiv">
					       	<span id="filterMimeRegistBtn" class="iconBtn arrow_registBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX008}"></span><br>
					       	<span id="filterDeleteBtn" class="iconBtn arrow_delBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX010}"></span>
			         	</div>
					</div>
					<!-- filter_mime list start -->
					<div class="box-body-inner box-body-inner-right_45">
						<div class="content">
							<div class="tableDiv3">
	                       		<table class="table">
									<tbody>
										<tr>
											<th>${msgs.TX103}</th>
											<td>
												<input class="form-control" type="text" id="selectFilterMime" name="selectFilterMime" />
											</td>
										</tr>
									</tbody>
								</table>
                    		</div>
                    		<div class="mt-15">
                    			<div class="listBox">
									<div id="filterMimeCheckbox" class="check_count">${msgs.TX041}<span class="check_num">0</span></div>
									<div class="tableSubDiv40">
										<table class="table-bordered tableList" id="filterMimeTable">
											<colgroup>
												<col width="1%"/>
						         				<col width="20%"/>
						         				<col width="20%"/>
						         				<col width="%"/>
											</colgroup>
											<thead>
												<tr id="tableTopTitle" class="topTitle3">
													<th colspan="10%">${msgs.TX008} ${msgs.TX103}</th>
												</tr>
												<tr class="subTitle4">
													<th width="1%"><input type="checkbox" id="selectfilterMimeAll"></th>
													<th width="20%">${msgs.TX102}</th>
													<th width="20%">${msgs.TX123}</th>
													<th width="%">${msgs.TX103}</th>
												</tr>
											</thead>
											<tbody class="tbodyLine">
												<c:choose>
													<c:when test="${mimeTypeListInfo.filterMimeCount eq 0}">
						         						<tr>
															<td colspan="4" class="nosearch_row">${msgs.TX022}</td>
														</tr>
					         						</c:when>
					         					<c:otherwise>
					         						<c:forEach var="filterMimeList" items="${mimeTypeListInfo.filterMimeList}" varStatus="filterMime">
					         							<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='checkboxClickListEvent(this, "selectfilterMimeIdx")'>
					         								<td><input type="checkbox" name="selectfilterMimeIdx" value="${filterMimeList.idx}"></td>
					         								<td class="inLine"><c:out value="${filterMimeList.grp_name}"/></td>
					         								<td class="inLine">
						         								<c:choose>
							         								<c:when test="${filterMimeList.blocked eq 1}">${msgs.TX125}</c:when>
							         								<c:when test="${filterMimeList.blocked eq 2}">${msgs.TX126}</c:when>
							         							</c:choose>
						         							</td>
					         								<td class="inLine"><c:out value="${filterMimeList.mime}" /></td>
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
					
				</section>
			</div>
		</div>
	</body>