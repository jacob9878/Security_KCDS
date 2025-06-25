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
					<div class="box-body-inner">
						<div class="content">
							<input type="hidden" id="selectProtocolVer"  name="version_idx" value="${filterMimeListInfo.version_idx}" />
							
							<!-- start of mt-10 div_left -->
							<div class="mt-10 div_left3">
								<div class="tableDiv3">
									<table class="table">
										<tbody>
											<tr>
												<th>${msgs.TX103}</th>
												<td>
													<input class="form-control" type="text" id="selectrMime" name="selectrMime" value="${mimeListInfo.selectrMime}" />
												</td>
											</tr>
										</tbody>
									</table>
								</div>
								<div class="tableSubDiv20">
									<table class="table-bordered tableList" id="mimeListTable">
										<colgroup>
											<col width="1%"/>
											<col width="15%"/>
											<col width="15%"/>
										</colgroup>
										<thead>
											<tr>		
												<th width="20%">${msgs.TX102}</th>
												<th width="20%">${msgs.TX103}</th>
											</tr>
										</thead>
										<tbody>
											<c:choose>
												<c:when test="${mimeListInfo.count eq 0}">
					         						<tr>
														<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
													</tr>
					         					</c:when>
					         					<c:otherwise>
					         						<c:forEach var="mimeList" items="${mimeListInfo.mimeList}" varStatus="mime">
					         							<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectMimeIdx")'>
					         								<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectMimeIdx" value="${mimeList.idx}"></td>
					         								<td><c:out value="${mimeList.grp_name}" /></td>
					         								<td><c:out value="${mimeList.mime}" /></td>
					         							</tr>
					         						</c:forEach> 
					         					</c:otherwise>
											</c:choose>
										</tbody>
									</table>
								</div>
							</div>
							<!-- end of div_left_top -->
							<div class="mt-10 div_right3">
								<div class="tableDiv3">
									<table class="table">
										<tbody>
											<tr>
												<th>${msgs.TX103}</th>
												<td>
													<input class="form-control" type="text" id="selectFilterMime" name="selectFilterMime" value="${filterMimeListInfo.selectFilterMime}" />
												</td>
											</tr>
										</tbody>
									</table>
								</div>
								<div class="tableSubDiv20">
									<table class="table-bordered tableList" id="filterMimeListTable">
										<thead>
											<tr>		
												<th width="20%">${msgs.TX102}</th>
												<th width="20%">${msgs.TX103}</th>
											</tr>
										</thead>
										<tbody>
											<c:choose>
												<c:when test="${filterMimeListInfo.count eq 0}">
													<tr>
														<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
													</tr>
												</c:when>
												<c:otherwise>
													<c:forEach var="filterMimeList" items="${filterMimeListInfo.filterMimeList}" varStatus="filtermime">
														<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectFilterMimeIdx")'>
															<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectFilterMimeIdx" value="${filterMimeList.mime_idx}"></td>
															<td><c:out value="${filterMimeList.grp_name}" /></td>
					         								<td><c:out value="${filterMimeList.mime}" /></td>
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
				</section>
			</div>
		</div>
	</body>
</html>