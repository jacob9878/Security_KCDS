<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<!DOCTYPE html>
<html>
<head>
	<%@include file="/WEB-INF/includes/common.jsp"%>
	<script src="/js/protocol/json.js"></script>
	<meta charset="UTF-8">
</head>
<body>
	<div class="wrapper">
		<div class="content-wrapper2">
			<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
			
			<section class="content">
				<div class="box-body-inner box-body-inner-left-40">
					<div class="content2">
		            	<input type="hidden" id="version_idx"  name="version_idx" value="${jsonListInfo.version_idx}" />
                    	<div class="mt-95">
							<div class="btnDiv">
			               		<span id="jsonUriRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX008}"></span>
					       		<span id="jsonUriModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX009}"></span>
					       		<span id="jsonUriDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX010}"></span>
					       		<span id="jsonUriTestBtn" class="iconBtn startBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX153}"></span>
			         		</div>
				         	<div class="listBox">
				         		<div class="page_count2">
									<div class="total_box2">${msgs.TX033} <c:out value="${jsonListInfo.uriCount}" /></div>
								</div>
					         	<div class="tableSubDiv20">
					         		<table class="table-bordered tableList" id="jsonUriTable">
					         			<colgroup>
						         			<col width="1%"/>
						         			<col width="8%"/>
						         			<col width="%"/>
						         			<col width="20%"/>
						         			<col width="20%"/>
						         		</colgroup>
					         			<thead>
					         				<tr id="tableTopTitle" class="topTitle3">
												<th colspan="10%">${msgs.TX140}</th>
											</tr>
											<tr class="subTitle4">
												<th width="1%">&nbsp;</th>
												<th width="8%">${msgs.TX042}</th>
												<th width="%">${msgs.TX140}</th>
												<th width="20%">${msgs.TX024}</th>
												<th width="20%">${msgs.TX020}</th>
											</tr>
					         			</thead>
					         			<tbody>
					         				<c:choose>
					         					<c:when test="${jsonListInfo.uriCount eq 0}">
					         						<tr>
														<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
													</tr>
					         					</c:when>
					         					<c:otherwise>
													<c:set var="index" value="1"/>
					         						<c:forEach var="uriList" items="${jsonListInfo.uriList}" varStatus="uri">
					         							<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectUriIdx")'
					         								style=" <c:if test="${jsonListInfo.selectUriIdx eq uriList.uri_key}">background-color:#F0F0D0</c:if>">	
					         							<td class="hiddenRadio"><input type="radio" class="hiddenRadio" name="selectUriIdx" value="${uriList.uri_key}" <c:if test="${jsonListInfo.selectUriIdx eq uriList.uri_key}">checked</c:if>></td>
					         							<td><c:out value="${index}" /></td>
					         							<td><c:out value="${uriList.uri}" /></td>
					         							<td><c:out value="${uriList.note}" /></td>
					         							<td><c:out value="${uriList.ins_date}" /></td>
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
				<div class="box-body-inner box-body-inner-right-60">
					<div class="content2">
                    	<div class="mt-70">
							<div class="btnDiv">
			               		<span id="jsonSchemaRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX008}"></span>
					       		<span id="jsonSchemaModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX009}"></span>
					       		<span id="jsonSchemaDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX010}"></span>
			         		</div>
				         	<div class="listBox">
				         		<div class="page_count2">
									<div class="total_box2">${msgs.TX033} <c:out value="${jsonListInfo.schemaCount}" /></div>
								</div>
					         	<div class="tableSubDiv20">
					         		<table class="table-bordered tableList" id="jsonSchemaTable">
					         			<colgroup>
						         			<col width="1%"/>
						         			<col width="8%"/>
						         			<col width="%"/>
						         			<col width="8%"/>
						         			<col width="10%"/>
						         			<col width="20%"/>
						         		</colgroup>
					         			<thead>
					         				<tr id="tableTopTitle" class="topTitle3">
												<th colspan="10%">${msgs.TX147} ${msgs.TX148}</th>
											</tr>
											<tr class="subTitle4">
												<th width="1%">&nbsp;</th>
												<th width="8%">${msgs.TX042}</th>
												<th width="%">${msgs.TX149}</th>
												<th width="8%">${msgs.TX122}</th>
												<th width="10%">${msgs.TX098}</th>
												<th width="20%">${msgs.TX020}</th>
											</tr>
					         			</thead>
					         			<tbody>
					         				<c:choose>
					         					<c:when test="${jsonListInfo.schemaCount eq 0}">
					         						<tr>
														<td colspan="6" class="nosearch_row">${msgs.TX022}</td>
													</tr>
					         					</c:when>
					         					<c:otherwise>
					         						<c:set var="index" value="1"/>
					         						<c:forEach var="schemaList" items="${jsonListInfo.schemaList}" varStatus="uri">
					         							<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectSchemaIdx")'>	
					         							<td class="hiddenRadio"><input type=radio class="hiddenRadio" name="selectSchemaIdx" value="${schemaList.idx}"></td>
					         							<td><c:out value="${index}" /></td>
					         							<td><c:out value="${schemaList.json_path}" /></td>
					         							<td><c:out value="${schemaList.match_value}" /></td>
					         							<td>
					         							<c:choose>
					         								<c:when test="${schemaList.use_yn eq 1}">${msgs.TX099}</c:when>
					         								<c:when test="${schemaList.use_yn eq 0}">${msgs.TX100}</c:when>
					         							</c:choose>
					         							</td>
					         							<td><c:out value="${schemaList.ins_date}" /></td>
					         							<td style="display: none;"><c:out value="${schemaList.schema}" /></td>
					         							<c:set var="index" value="${index+1}"/>
					         						</c:forEach>
					         					</c:otherwise>
					         				</c:choose>
					         			</tbody>
					         		</table>
					     	 	</div>
					     	</div>
						</div>
						<div class="mt-30">
							<div class="tableSubDiv30">
								<table class="table-bordered tableList" style="height: 78%;">
									<thead>
										<tr id="tableTopTitle" class="title">
								          	<th>${msgs.TX147} ${msgs.TX148}</th>
								        </tr>
								      </thead>
								      <tbody>
								      	<tr>
								      		<td>
								      			<textarea class="form-control tabJsonSchemaTextarea" id="jsonSchemaTextArea" placeholder="${msgs.TX022}" readonly="readonly" value ="${jsonTypeSchemaListInfo.schemaPage}"></textarea>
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
	<!-- URI 등록 -->
	<div class="modal fade" id="jsonUriModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
	        		<span class="madalSub">* ${msgs.TX140} </span>
	        		<select class="form-control modalInput" id="modalJsonUri" name="modalJsonUri">
						<option value="0">${msgs.TX036}</option>
						<option value="1">${msgs.TX150}</option>
					</select>
	        	</li>
	        	<li class="modalJsonUriInputDiv" style="display: none;">
	        		<span class="madalSub">* ${msgs.TX140}(${msgs.TX150})</span>
	        		<input class="form-control modalInput" type="text" id="modalJsonUriInput" name="modalJsonUriInput" />
	        	</li>
	        	<li>
	        		<span class="madalSub">  ${msgs.TX024}</span>
	        		<input class="form-control modalInput" type="text" id="modalJsonUriNote" name="modalJsonUriNote" />
	        	</li>
	        </ul>
			<p class="modalWarnText" style="display: none;">* ${msgs.TX030} <span></span></p>
	      </div>
	      <div class="modal-footer">
		        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
		        <button type="button" class="btn btn-default" id="modalJsonUriRegistBtn">${msgs.TX008}</button>
	      </div>
	    </div>
	  </div>
	</div>
	
	<!-- schema 등록 -->
	<div class="modal fade" id="jsonSchemaModal" role="dialog" data-keyboard="false" data-backdrop="static">
		<div class="modal-dialog modal-schema-dialog">
			<div class="modal-content">
				<div class="modal-header">
					<button type="button" class="close" id="modal-x-close" data-dismiss="modal"><img src="/img/close.png"/></button>
					<h4 class="modal-title"></h4>
					<hr class="modal-hr"/>
				</div>
				<div class="modal-body">
					<ul style="padding-left: 0px;">						
			        	<li>
			        		<span class="madalSub">* ${msgs.TX140}</span>
			        		<span class="modalChkText modalLocalIp" id="modalUriText"></span>
			        		<input type ="hidden" id="modalUriKey" name="modalUriKey"/>
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX149}</span>
			        		<input class="form-control modalInput" type="text" id="modalJsonSchemaKeyPath" name="modalJsonSchemaKeyPath" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* ${msgs.TX122}</span>
			        		<input class="form-control modalInput" type="text" id="modalJsonSchemaValue" name="modalJsonSchemaValue" />
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX098}</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalJsonSchemaUse" name="modalJsonSchemaUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">${msgs.TX147}</span>
			        		<textarea class="form-control modalInput" style="height: 25%;" id="modalJsonTextarea"></textarea>
			        	</li>
			        	<li>
			        		<button type="button" class="btn modalChkBtn3" id="modalJsonSchemaCreateBtn">${msgs.TX148} 생성</button>
			        	</li>
			        	<li><p class="modalWarnText" style="display: none;">* ${msgs.TX030}<span></span></p></li>
			        </ul>
	     			<ul class="modalJsonSchemaDiv">
						<li class="modalJsonSchemaURIListDiv">
							<div class="tableSubDiv14">
								<table>
									<colgroup> 
										<col width="100%">
									</colgroup>
									<thead>
										<tr id="tableTopTitle" class="topTitle5">
											<th colspan="3" style="text-align:center">* ${msgs.TX147} ${msgs.TX148}</th>
										 </tr>
									</thead>
									<tbody>
										<tr>
											<td><textarea class="modalJsonSchemaTextarea" id="modalJsonSchemaTextarea" style="width: 400px; height: 384px;"></textarea></td>
										</tr>
									</tbody>
								</table>
							</div>
							<div id ="validate_result"></div>
	       				</li> 
	     		  	</ul>
	      		</div>	<!-- end of modal-body -->
				<div class="modal-footer">
				<button type="button" class="btn btn-cancle" data-dismiss="modal" id ="modal-cancle" style="margin-bottom: 0px;margin-top: 0;margin-right: 30px;">${msgs.DI003}</button>
				<button type="button" class="btn btn-default" id="modalJsonSchemaRegistBtn"  style="margin-bottom: 0px;margin-top: 0;margin-right: 55px;margin-left: ‒10;margin-left: -23;">${msgs.TX008}</button>
				</div>
			</div>
		</div>
	</div>
	
	<!-- schema 테스트 -->
	<div class="modal fade" id="jsonSchemaTestModal" role="dialog" data-keyboard="false" data-backdrop="static">
		<div class="modal-dialog">
			<div class="modal-content">
				<div class="modal-header">
					<button type="button" class="close" id="modal-x-close" data-dismiss="modal"><img src="/img/close.png"/></button>
					<h4 class="modal-title">${msgs.TX147} ${msgs.TX153}</h4>
					<hr class="modal-hr"/>
				</div>
				<div class="modal-body">
					<ul style="padding-left: 0px;">
			        	<li>
			        		<span class="madalSub">* ${msgs.TX147}</span>
			        		<textarea class="form-control modalInput" style="height: 35%; width:70%" id="modalJsonTest"></textarea>
			        	</li>
			        	<li><p class="modalWarnText" style="display: none;">* ${msgs.TX030}<span></span></p></li>
			        </ul>
	      		</div>
				<div class="modal-footer">
				<button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
				<button type="button" class="btn btn-default" id="modalJsonSchemaTestBtn">${msgs.TX153}</button>
				</div>
			</div>
		</div>
	</div>
</body>
</html>