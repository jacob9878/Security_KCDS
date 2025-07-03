<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<!DOCTYPE html>
<html>
	<head>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/protocol/res_content.js"></script>
		<meta charset="UTF-8">
	</head>
<body>
	<div class="wrapper">
		<div class="content-wrapper2">
			<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
			
			<section class="content">
				<div class="box-body-inner">
					<div class="mt-15">
						<div class="btnDiv">
							<span id="resContentModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX009}"></span>
						</div>
						<div class="listBox">
							<div class="tableSubDiv20">
								<table class="table-bordered tableList" id="resContentTable">
									<colgroup>
										<col width="100%"/>
									</colgroup>
									<thead>
										<tr id="tableTopTitle" class="topTitle3">
											<th colspan="1">${msgs.TX160}</th>
										</tr>
										<tr class="subTitle4">
											<th width="100%">${msgs.TX157}</th>
										</tr>
									</thead>
									<tbody>
										<tr>
											<td>
												<textarea class="form-control tabJsonSchemaTextarea" id="resContentTextArea" placeholder="${msgs.TX022}" readonly="readonly"><c:out value="${resContentVO}" /></textarea>
											</td>
										</tr>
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