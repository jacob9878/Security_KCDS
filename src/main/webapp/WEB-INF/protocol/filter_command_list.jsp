<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<!DOCTYPE html>
<html>
	<head>
		<script src="/js/protocol/filtercommand.js"></script>
		<meta charset="UTF-8">
	</head>
	<body>
		<div class="wrapper">
			<div class="content-wrapper2">
				<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
				
				<section class="content">
					<!-- left command 목록 start -->
					<div class="box-body-inner box-body-inner-left_45">
						<input type="hidden" id="selectProtocolVer"  name="version_idx" value="${commandListInfo.version_idx}" />
						<div class="content">
							<!-- command 검색 -->
							<div class="tableDiv3">
	                       		<table class="table">
									<tbody>
										<tr>
											<th>${msgs.TX205}</th>
											<td>
												<input class="form-control" type="text" id="selectCommand" name="selectCommand"/>
											</td>
										</tr>
									</tbody>
								</table>
	                   		</div>
	                   		<!-- command_list 데이터 출력 -->
	                   		<div class="mt-15">
								<div class="listBox">
									<div id="commandCheckbox" class="check_count">${msgs.TX041}<span class="check_num">0</span></div>
									<div class="tableSubDiv40">
										<table class="table-bordered tableList" id="commandTable">
											<colgroup>
												<col width="1%"/>
							         			<col width="15%"/>
							         			<col width="15%"/>
											</colgroup>
											<thead>
												<tr id="tableTopTitle" class="topTitle3">
													<th colspan="10%">${msgs.TX205} ${msgs.TX159}</th>
												</tr>
												<tr class="subTitle4">
													<th width="1%"><input type="checkbox" id="selectCommandIdxAll"></th>
													<th width="15%">${msgs.TX205}</th>
													<th width="15%">${msgs.TX209}</th>
												</tr>
											</thead>
											<tbody class="tbodyLine">
												<c:choose>
													<c:when test="${commandListInfo.commandCount eq 0}">
														<tr>
															<td colspan="3" class="nosearch_row">${msgs.TX022}</td>
														</tr>
													</c:when>
													<c:otherwise>
														<c:forEach var="commandList" items="${commandListInfo.commandList}" varStatus="command">
															<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" class="selectCommandTr">
					         									<td><input type="checkbox" name="selectCommandIdx" value="${commandList.idx}" ></td>
					         									<td class="inLine"><c:out value="${commandList.command}" /></td>
					         									<td class="inLine"><c:out value="${commandList.options}" /></td>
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
					       	<span id="filterCommandRegistBtn" class="iconBtn arrow_registBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX008}"></span><br>
					       	<span id="filterCommandDeleteBtn" class="iconBtn arrow_delBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX010}"></span>
			         	</div>
					</div>
					<!-- filter_command list start -->
					<div class="box-body-inner box-body-inner-right_45">
						<div class="content">
							<div class="tableDiv3">
	                       		<table class="table">
									<tbody>
										<tr>
											<th>${msgs.TX205}</th>
											<td>
												<input class="form-control" type="text" id="selectFilterCommand" name="selectFilterCommand" />
											</td>
										</tr>
									</tbody>
								</table>
                    		</div>
                    		<div class="mt-15">
                    			<div class="listBox">
									<div id="filterCommandCheckbox" class="check_count">${msgs.TX041}<span class="check_num">0</span></div>
									<div class="tableSubDiv40">
										<table class="table-bordered tableList" id="filterCommandTable">
											<colgroup>
												<col width="1%"/>
						         				<col width="15%"/>
						         				<col width="%"/>
						         				<col width="15%"/>
											</colgroup>
											<thead>
												<tr id="tableTopTitle" class="topTitle3">
													<th colspan="10%">${msgs.TX125} ${msgs.TX205}</th>
												</tr>
												<tr class="subTitle4">
													<th width="1%"><input type="checkbox" id="selectfilterCommandAll"></th>
													<th width="15%">${msgs.TX205}</th>
													<th width="%">${msgs.TX209}</th>
													<th width="15%">${msgs.TX123}</th>
												</tr>
											</thead>
											<tbody class="tbodyLine">
												<c:choose>
													<c:when test="${commandListInfo.filterCommandCount eq 0}">
						         						<tr>
															<td colspan="4" class="nosearch_row">${msgs.TX022}</td>
														</tr>
					         						</c:when>
					         					<c:otherwise>
					         						<c:forEach var="filterCommandList" items="${commandListInfo.filterCommandList}" varStatus="filterCommand">
					         							<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);"  class="selectFilterCommandTr">
					         								<td><input type="checkbox" name="selectfilterCommandIdx" value="${filterCommandList.idx}"></td>
					         								<td class="inLine"><c:out value="${filterCommandList.command}"/></td>
					         								<td class="inLine"><c:out value="${filterCommandList.options}"/></td>
					         								<td class="inLine">
						         								<c:choose>
							         								<c:when test="${filterCommandList.blocked eq 1}">${msgs.TX125}</c:when>
							         								<c:when test="${filterCommandList.blocked eq 2}">${msgs.TX126}</c:when>
							         							</c:choose>
						         							</td>       								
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