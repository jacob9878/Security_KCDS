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
        <script src="/js/system/server_info.js"></script>
        <script src="/js/system/cdsserver_info.js"></script>
    </head>
    <body>
      	<c:if test="${not empty errorMessage}">
	        <script type="text/javascript">
	            alert("${errorMessage}");
	        </script>
    	</c:if>
    	<div class="wrapper">
    		<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="system"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper">
				<section class="content-header">
						<ol>
							<li><a href="#"><img src="/img/icon-home.png"/></a></li>
						    <li><a href="#"><span>/ 시스템 설정</span></a></li>
						    <li><a href="#"><span>/ 서버 구성 관리</span></a></li>
						</ol>
						
						<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
						<div class="excelDiv tabDiv">
							<input type="hidden" id="tabId" name="tabId"/>
						</div>
					</section>
					
					<section class="content">
						<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
				    	<input type="hidden" id="cdsHighSingleCount" name="cdsHighSingleCount"  value="${cdsHighSingleServerInfo.count}"/>
				    	<input type="hidden" id="cdsNormalSingleCount" name="cdsNormalSingleCount"  value="${cdsNormalSingleServerInfo.count}"/>
						<div class="tableDiv">
							<table class="table">
								<tr>
									<th>서버 구성</th>
									<td>
										<!-- 처음 등록할 때 한번 등록된 후 값을 변경할 수 없기 때문에 더이상 보여주지 않는다. -->
										<select id="selectMode" name="selectMode" class="form-control">
											<option value="0" <c:if test="${mode eq 0}">selected</c:if>>Single</option>
											<option value="1" <c:if test="${mode eq 1}">selected</c:if>>Pair</option>
										</select>
									</td>			
								</tr>
							</table>
						</div>
						
					
						<ul class="nav menu-tab" id="menuTab">
							<li class="nav-item active">
								<a class="nav-link active" data-toggle="tab" href="#naserver">na</a>
							</li>
							<li class="nav-item">
								<a class="nav-link" data-toggle="tab" href="#cdsserver">cds</a>
 							</li>
						</ul>
						
						<div class="box-body tab-pane fade show active in" id="naserver">
								<div class="content" id="naSingleMode">
									<form id="naSingleServerForm" commandName="naSingleServerInfo" action="serverInfo" method="POST">
									<input type="hidden" id="naSingleCount" name="naSingleCount" value="${naSingleServerInfo.count}"/>
										<div class="mt-10">
									        <!-- <div class="btnDiv"> -->
									        <div>
									            <span id="serverInfoRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="등록"></span>
											    <span id="serverInfoDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="삭제"></span>
											    <span id="naSinglepolicySynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="적용"></span>
									        </div>
									        
									        <div class="listBox">
									        	<div class="tableSubDiv">
									        		<table class="table-bordered tableList" id="naSingleselectTable">
									        			<colgroup>
									        				<col width="1%" />
									        				<col width="49%"/>
									        				<col width="50%"/>
									        			</colgroup>
									        			<thead>
									        				<tr id="tableTopTitle" class="topTitle3">
									        					<th colspan="3">NaGuard High Security</th>
									        				</tr>
									        				<tr class="subTitle4">
									        					<th width="1%">&nbsp;</th>
									        					<th width="49%">ip</th>
									        					<th width="50%">name</th>
									        				</tr>
									        			</thead>
									        			<tbody>
									        				 <c:choose>
									        					<c:when test="${naSingleServerInfo.count eq 0 }">
																	<!-- <tr>
																		<td colspan="12" class="nosearch_row">등록된 서버 정보가 없습니다.</td>
																	</tr> -->
																</c:when>
																<c:otherwise>
																	<c:set var="index" value="${1 + naSingleServerInfo.count}"/>
																	<c:forEach var="naSingleServerList" items="${naSingleServerInfo.cdsKcdsIpList}" varStatus="server" >
																		<input type="hidden" id="naSingleDirect" name="naSingleDirect"/>
																		<tr>
																			<td class="hiddenRadio"><input type=radio id="selectNaSingleInfoIdx_${index}" class="hiddenRadio" name="naServerIdx" value="${index}"></td>
																			<td><c:out value="${naSingleServerList.ip}"/></td>
																			<td><c:out value="${naSingleServerList.name}"/></td>
																		</tr>	
																	</c:forEach>
																</c:otherwise>
									        				</c:choose>
									        			</tbody>
									        		</table>
									        	</div>
									        </div>
									    </div>
									    </form>
									 </div>
									<div class="content" id="naPairMode">
										<form id="naPairServerForm" commandName="naPairServerInfo" action="serverInfo" method="POST">
											<div class="mt-10 div-left">
										        <div style="margin-top: 10px; margin-bottom: -35;">
										            <span id="naPairHighServerInfoRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="등록"></span>
												    <span id="naPairHighServerInfoDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="삭제"></span>
												    <span id="naPairHighServerInfoSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="적용"></span>
										        </div>
										        
										        <div class="rightBottomlistBox">
										        	<div class="tableSubDiv6">
										        		<table class="table-bordered tableList" id="naPairHighselectTable">
										        			<colgroup>
										        				<col width="1%" />
										        				<col width="25%"/>
										        				<col width="24%"/>	
										        			</colgroup>
										        			<thead>
										        				<tr id="tableTopTitle" class="topTitle3">
										        					<th colspan="3">NA High Security</th>
										        				</tr>
										        				<tr class="subTitle4">
										        					<th width="1%">&nbsp;</th>
										        					<th width="25%">ip</th>
										        					<th width="24%">name</th>
										        				</tr>
										        			</thead>
										        			<tbody>
										        				<c:choose>
										        					<c:when test="${naHighPairServerInfo.count eq 0 }">
																		<!-- <tr>
																			<td colspan="12" class="nosearch_row">등록된 서버 정보가 없습니다.</td>
																		</tr> -->
																	</c:when>
																	<c:otherwise>
																		<c:set var="index" value="${1 + naHighPairServerInfo.count}"/>
																		<c:forEach var="naHighPairServerInfo" items="${naHighPairServerInfo.cdsKcdsIpList}" varStatus="naPairHighserver" >
																		<input type="hidden" id="naPairHighDirect" name="naPairHighDirect" value="${naHighPairServerInfo.direct}"/>
																			<tr>
																				<td class="hiddenRadio"><input type=radio id="selectNaHighPairInfoIdx" class="hiddenRadio" name="naPairHighServerIdx" value="${index}"></td>
																				<td><c:out value="${naHighPairServerInfo.ip}"/></td>
																				<td><c:out value="${naHighPairServerInfo.name}"/></td>
																			</tr>	
																		</c:forEach>
																	</c:otherwise>
									        					</c:choose>
										        			</tbody>
										        		</table>
										        	</div>
										        </div>
									    </div>
									    
									
										    <div class="mt-10 div-right">
										    
										        <div style="margin-top: 10px; margin-bottom: -35;">
										            <span id="naNormalpairServerInfoRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="등록"></span>
												    <span id="naNormalpairServerInfoDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="삭제"></span>
												    <span id="naNormalpairServerInfoSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="적용"></span>
										        </div>
										        
										        <div class="rightToplistBox">
										        	<div class="tableSubDiv6">
										        		<table class="table-bordered tableList" id="naPairNormalselectTable">
										        			<colgroup>
										        				<col width="1%" />
										        				<col width="25%"/>
										        				<col width="24%"/>
										        			</colgroup>
										        			<thead>
										        				<tr id="tableTopTitle" class="topTitle3">
										        					<th colspan="3">NA Normal Security</th>
										        				</tr>
										        				<tr class="subTitle4">
										        					<th width="1%">&nbsp;</th>
										        					<th width="25%">ip</th>
										        					<th width="24%">name</th>
										        				</tr>
										        			</thead>
										        			<tbody>
										        				<c:choose>
											        					<c:when test="${naPairNormalServerInfoList.count eq 0 }">
																			<!-- <tr>
																				<td colspan="12" class="nosearch_row">등록된 서버 정보가 없습니다.</td>
																			</tr> -->
																		</c:when>
																		<c:otherwise>
																			<c:set var="index" value="${1 + naPairNormalServerInfoList.count}"/>
																			<c:forEach var="naPairNormalServerInfo" items="${naPairNormalServerInfoList.cdsKcdsIpList}" varStatus="cdsHighserver" >
																			<input type="hidden" id="naPairNormalDirect" name="naPairNormalDirect" value="${naPairNormalServerInfo.direct}"/>
																				<tr>
																					<td class="hiddenRadio"><input type=radio id="selectNaPairInfoIdx" class="hiddenRadio" name="naNormalPairServerIdx" value="${index}"></td>
																					<td><c:out value="${naPairNormalServerInfo.ip}"/></td>
																					<td><c:out value="${naPairNormalServerInfo.name}"/></td>
																				</tr>	
																			</c:forEach>
																		</c:otherwise>
										        					</c:choose>
										        			</tbody>
										        		</table>
										        	</div>
										        </div>
										        </div>
									</form>	
								</div>      
		          			</div>
							<div class="box-body tab-pane fade" id="cdsserver">
									<div class="content" id="cdsSingleMode">
									<form id="cdsSingleServerForm" commandName="cdsSingleServerInfo" action="serverInfo" method="POST">
									
										<div class="mt-10 div-left">
										        <div style="margin-top: 10px; margin-bottom: -35;">
										            <span id="cdsHighSinlgeServerInfoRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="등록"></span>
												    <span id="cdsHighSingleServerInfoDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="삭제"></span>
												    <span id="cdsHighSinlgeServerInfoSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="적용"></span>
										        </div>
										        
										        <div class="rightBottomlistBox">
										        	<div class="tableSubDiv6">
										        		<table class="table-bordered tableList" id="cdsSingleHighselectTable">
										        			<colgroup>
										        				<col width="1%" />
										        				<col width="25%"/>
										        				<col width="24%"/>	
										        			</colgroup>
										        			<thead>
										        				<tr id="tableTopTitle" class="topTitle3">
										        					<th colspan="3">CDS High Security</th>
										        				</tr>
										        				<tr class="subTitle4">
										        					<th width="1%">&nbsp;</th>
										        					<th width="25%">ip</th>
										        					<th width="24%">name</th>
										        				</tr>
										        			</thead>
										        			<tbody>
										        				<c:choose>
										        					<c:when test="${cdsHighSingleServerInfo.count eq 0 }">
																		<!-- <tr>
																			<td colspan="12" class="nosearch_row">등록된 서버 정보가 없습니다.</td>
																		</tr> -->
																	</c:when>
																	<c:otherwise>
																		<c:set var="index" value="${1 + cdsHighSingleServerInfo.count}"/>
																		<c:forEach var="cdsHighSingleServerList" items="${cdsHighSingleServerInfo.kcdsIpList}" varStatus="cdsHighserver" >
																			<input type="hidden" id="cdsHighSingleDirect" name="cdsHighSingleDirect" value="${cdsHighSingleServerList.direct}">
																			<tr>
																				<td class="hiddenRadio"><input type=radio id="selectCdsHighSingleInfoIdx_${index}" class="hiddenRadio" name="cdsHighServerIdx" value="${index}"></td>
																				<td><c:out value="${cdsHighSingleServerList.ip}"/></td>
																				<td><c:out value="${cdsHighSingleServerList.name}"/></td>
																			</tr>	
																		</c:forEach>
																	</c:otherwise>
									        					</c:choose>
										        			</tbody>
										        		</table>
										        	</div>
										        </div>
									    </div>
									    
									
										    <div class="mt-10 div-right">
										    
										        <div style="margin-top: 10px; margin-bottom: -35;">
										            <span id="cdsNormalServerInfoRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="등록"></span>
												    <span id="cdsNormalSingleserverInfoDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="삭제"></span>
												    <span id="cdsNormalSingleServerInfoSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="적용"></span>
										        </div>
										        
										        <div class="rightToplistBox">
										        	<div class="tableSubDiv6">
										        		<table class="table-bordered tableList" id="cdsSingleNormalselectTable">
										        			<colgroup>
										        				<col width="1%" />
										        				<col width="25%"/>
										        				<col width="24%"/>
										        			</colgroup>
										        			<thead>
										        				<tr id="tableTopTitle" class="topTitle3">
										        					<th colspan="3">CDS Normal Security</th>
										        				</tr>
										        				<tr class="subTitle4">
										        					<th width="1%">&nbsp;</th>
										        					<th width="25%">ip</th>
										        					<th width="24%">name</th>
										        				</tr>
										        			</thead>
										        			<tbody>
										        				<c:choose>
											        					<c:when test="${cdsNormalSingleServerInfo.count eq 0 }">
																			<!-- <tr>
																				<td colspan="12" class="nosearch_row">등록된 서버 정보가 없습니다.</td>
																			</tr> -->
																		</c:when>
																		<c:otherwise>
																			<c:set var="index" value="${1 + cdsNormalSingleServerInfo.count}"/>
																			<c:forEach var="cdsNormalSingleServerList" items="${cdsNormalSingleServerInfo.kcdsIpList}" varStatus="cdsHighserver" >
																				<tr>
																					<td class="hiddenRadio"><input type=radio id="selectCdsNormalSingleInfoIdx_${index}" class="hiddenRadio" name="cdsNormalServerIdx" value="${index}"></td>
																					<td><c:out value="${cdsNormalSingleServerList.ip}"/></td>
																					<td><c:out value="${cdsNormalSingleServerList.name}"/></td>
																				</tr>	
																			</c:forEach>
																		</c:otherwise>
										        					</c:choose>
										        			</tbody>
										        		</table>
										        	</div>
										        </div>
										        </div>

									        </form>
									       </div>
									       
									       <div class="content" id="cdsPairMode">
									       <form id="cdsPairServerForm" commandName="cdsPairServerInfo" action="serverInfo" method="POST">
									       
									        <div class="mt-10 div-left">
										        <div style="margin-top: 10px; margin-bottom: -35;">
										            <span id="cdsHighPairServerInfoRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="등록"></span>
												    <span id="cdsHighPairServerInfoDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="삭제"></span>
												    <span id="cdsHighPairServerInfoSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="적용"></span>
										        </div>
										        
										        <div class="rightBottomlistBox">
										        	<div class="tableSubDiv6">
										        		<table class="table-bordered tableList" id="cdsPairHighselectTable">
										        			<colgroup>
										        				<col width="1%" />
										        				<col width="25%"/>
										        				<col width="24%"/>	
										        			</colgroup>
										        			<thead>
										        				<tr id="tableTopTitle" class="topTitle3">
										        					<th colspan="3">CDS High Security</th>
										        				</tr>
										        				<tr class="subTitle4">
										        					<th width="1%">&nbsp;</th>
										        					<th width="25%">ip</th>
										        					<th width="24%">name</th>
										        				</tr>
										        			</thead>
										        			<tbody>
										        				<c:choose>
										        					<c:when test="${cdsPairHighServerInfoList.count eq 0 }">
																		<!-- <tr>
																			<td colspan="12" class="nosearch_row">등록된 서버 정보가 없습니다.</td>
																		</tr> -->
																	</c:when>
																	<c:otherwise>
																		<c:set var="index" value="${1 + cdsPairHighServerInfoList.count}"/>
																		<c:forEach var="cdsHighPairServerList" items="${cdsPairHighServerInfoList.kcdsIpList}" varStatus="cdsHighserver" >
																		<input type="hidden" id="cdsPairHighDirect" name="cdsPairHighDirect" value="${cdsHighPairServerList.direct}"/>
																			<tr>
																				<td class="hiddenRadio"><input type=radio id="selectCdsHighPairInfoIdx_${index}" class="hiddenRadio" name="cdsPairHighServerIdx" value="${index}"></td>
																				<td><c:out value="${cdsHighPairServerList.ip}"/></td>
																				<td><c:out value="${cdsHighPairServerList.name}"/></td>
																			</tr>	
																		</c:forEach>
																	</c:otherwise>
									        					</c:choose>
										        			</tbody>
										        		</table>
										        	</div>
										        </div>
									    </div>
									    <div class="mt-10 div-right">
									    
									        <div style="margin-top: 10px; margin-bottom: -35;">
									            <span id="cdsNormalPairServerInfoRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="bottom" title="등록"></span>
											    <span id="cdsNormalPairServerPairInfoDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="bottom" title="삭제"></span>
											    <span id="cdsNormalPairServerInfoSynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="bottom" title="적용"></span>
									        </div>
									        
									        <div class="rightToplistBox">
									        	<div class="tableSubDiv6">
									        		<table class="table-bordered tableList" id="cdsPairNormalselectTable">
									        			<colgroup>
									        				<col width="1%" />
									        				<col width="25%"/>
									        				<col width="24%"/>
									        			</colgroup>
									        			<thead>
									        				<tr id="tableTopTitle" class="topTitle3">
									        					<th colspan="3">CDS Normal Security</th>
									        				</tr>
									        				<tr class="subTitle4">
									        					<th width="1%">&nbsp;</th>
									        					<th width="25%">ip</th>
									        					<th width="24%">name</th>
									        				</tr>
									        			</thead>
									        			<tbody>
									        				<c:choose>
										        					<c:when test="${cdsPairNormalServerInfoList.count eq 0 }">
																		<!-- <tr>
																			<td colspan="12" class="nosearch_row">등록된 서버 정보가 없습니다.</td>
																		</tr> -->
																	</c:when>
																	<c:otherwise>
																		<c:set var="index" value="${1 + cdsPairNormalServerInfoList.count}"/>
																		<c:forEach var="cdsNormalPairServerList" items="${cdsPairNormalServerInfoList.kcdsIpList}" varStatus="cdsHighserver" >
																			<tr>
																				<td class="hiddenRadio"><input type=radio id="selectCdsNormalPairInfoIdx_${index}" class="hiddenRadio" name="cdsPairNormalServerIdx" value="${index}"></td>
																				<td><c:out value="${cdsNormalPairServerList.ip}"/></td>
																				<td><c:out value="${cdsNormalPairServerList.name}"/></td>
																			</tr>	
																		</c:forEach>
																	</c:otherwise>
									        					</c:choose>
									        			</tbody>
									        		</table>
									        	</div>
									        </div>
									        </div>
									        
									        </form>
									        </div>
									    
									 </div>   
								</section> 
							</div> 
			  		</div>
			
					    

		    
		      <!-- 경고 Modal -->
			  <div class="modal fade" id="serverPolicyWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog2">
				    <div class="modal-content">
				      <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title3">알림</h4>
				        <hr class="modal-hr"/>
				      </div>
				      <div class="modal-body">
				      	<img class="modalImg" src="/img/img-notice_err.png" />
				      	<p class="modalWarnMsg">정책을 선택하세요.</p>
				      	<ul class="modalWarnSubMsgDiv">
				      		<li class="modalWarnSubMsg">* 정책 삭제 시 정책이 선택되어야 합니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				      </div>
				      <div class="modal-footer2">
				        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
				      </div>
				    </div>
				  </div>
				</div>
				
			  <!-- 적용 시 경고 Modal -->
			  <div class="modal fade" id="serverPolicySyncWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog2">
				    <div class="modal-content">
				      <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title3">알림</h4>
				        <hr class="modal-hr"/>
				      </div>
				      <div class="modal-body">
				      	<img class="modalImg" src="/img/img-notice_err.png" />
				      	<p class="modalWarnMsg">정책을 등록해주세요.</p>
				      	<ul class="modalWarnSubMsgDiv">
				      		<li class="modalWarnSubMsg">* 정책 적용 시 적용 시킬 정책이 존재해야합니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				      </div>
				      <div class="modal-footer2">
				        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
				      </div>
				    </div>
				  </div>
				</div>
				
				
				
				<!-- mode 변경 시 주의 Modal -->
				<div class="modal fade" id="serverModeChangeModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
				      		<li class="modalDelSubMsg">* 변경 시 모든 데이터가 초기화 됩니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				      </div>
				      <div class="modal-footer2">
				        <button type="button" class="btn btn-cancle" id="modeChangeCancle" data-dismiss="modal">취소</button>
				        <button type="button" class="btn btn-default" id="modeChangeOk"data-dismiss="modal">확인</button>
				      </div>
				    </div>
				  </div>
				</div>
				
				
				<!-- 삭제 Modal -->
				<div class="modal fade" id="serverPolicyDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
				      		<li class="modalDelSubMsg">* 삭제한 정책(은/는) 복구하실 수 없습니다.</li>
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
				
				<!-- NA SINLGE 등록/수정 Modal -->
				<div class="modal fade" id="serverPolicyModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog modal-svrPolicy-dialog">
				    <div class="modal-content">
				      <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title">서버 정보 수정</h4>
				        <hr class="modal-hr"/>
				      </div>
				      <div class="modal-body modal-svrPolicy-body">
				        <ul>
				        	<li>
				        		<span class="madalSub">서버 IP</span>
				        		<input class="form-control modalInput" type="text" id="modalServerPolicyIp" name="modalServerPolicyIp" />
				        	</li>
				        	<li>
				        		<span class="madalSub">서버 이름</span>
				        		<input class="form-control modalInput" type="text" id="modalServerPolicyName" name="modalServerPolicyName" />
				        	</li>
				        	
				        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
				        	
				        	<input class="form-control modalInput" type="hidden" id="modalSvrPolicyIdx" name="modalSvrPolicyIdx" />
				        </ul>
				      </div>
				      <div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="naSingleserverPolicyModalRegistBtn()">적용</button>
				      </div>
				    </div>
				  </div>
				</div>
				
				
				<!-- NA pair High server 등록/수정 Modal -->
				<div class="modal fade" id="naPairHighServerRegModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog modal-svrPolicy-dialog">
				    <div class="modal-content">
				      <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title">서버 정보 수정</h4>
				        <hr class="modal-hr"/>
				      </div>
				      <div class="modal-body modal-svrPolicy-body">
				        <ul>
				        	<li>
				        		<span class="madalSub">High IP</span>
				        		<input class="form-control modalInput" type="text" id="modalNaPairHighServerPolicyIp" name="modalNaPairHighServerPolicyIp" />
				        	</li>
				        	<li>
				        		<span class="madalSub">High 서버이름</span>
				        		<input class="form-control modalInput" type="text" id="modalNaPairHighServerPolicyName" name="modalNaPairHighServerPolicyName" />
				        	</li>
				        	
				        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
				        	
				        </ul>
				      </div>
				      <div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="naPairHighServerPolicyModalRegistBtn()">적용</button>
				      </div>
				    </div>
				  </div>
				</div>
				
				<!-- NA pair Normal server 등록/수정 Modal -->
				<div class="modal fade" id="naPairNormalServerRegModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog modal-svrPolicy-dialog">
				    <div class="modal-content">
				      <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title">서버 정보 수정</h4>
				        <hr class="modal-hr"/>
				      </div>
				      <div class="modal-body modal-svrPolicy-body">
				        <ul>
				        	<li>
				        		<span class="madalSub">Normal IP</span>
				        		<input class="form-control modalInput" type="text" id="modalNaPairNormalServerPolicyIp" name="modalNaPairNormalServerPolicyIp" />
				        	</li>
				        	<li>
				        		<span class="madalSub">Normal 서버이름</span>
				        		<input class="form-control modalInput" type="text" id="modalNaPairNormalServerPolicyName" name="modalNaNormalPairServerPolicyName" />
				        	</li>
				        	
				        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
				        	
				        </ul>
				      </div>
				      <div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="naPairNormalServerPolicyModalRegistBtn()">적용</button>
				      </div>
				    </div>
				  </div>
				</div>
				
				<!-- CDS HighSINLGE 등록/수정 Modal -->
				<div class="modal fade" id="cdsHighServerPolicyModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog modal-svrPolicy-dialog">
				    <div class="modal-content">
				      <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title">서버 정보 등록</h4>
				        <hr class="modal-hr"/>
				      </div>
				      <div class="modal-body modal-svrPolicy-body">
				        <ul>
				        	<li>
				        		<span class="madalSub">High IP</span>
				        		<input class="form-control modalInput" type="text" id="modalCdsServerPolicyIp" name="modalCdsServerPolicyIp" />
				        	</li>
				        	<li>
				        		<span class="madalSub">High 서버이름</span>
				        		<input class="form-control modalInput" type="text" id="modalCdsServerPolicyName" name="modalCdsServerPolicyName" />
				        	</li>

				        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
				        	
				        </ul>
				      </div>
				      <div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="cdsHighSingleserverPolicyModalRegistBtn()">등록</button>
				      </div>
				    </div>
				  </div>
				</div>
				
				<!-- CDS NormalSINLGE 등록/수정 Modal -->
				<div class="modal fade" id="cdsNormalServerPolicyModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog modal-svrPolicy-dialog">
				    <div class="modal-content">
				      <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title">서버 정보 수정</h4>
				        <hr class="modal-hr"/>
				      </div>
				      <div class="modal-body modal-svrPolicy-body">
				        <ul>

				        	<li>
				        		<span class="madalSub">Normal IP</span>
				        		<input class="form-control modalInput" type="text" id="modalCdsNormalServerPolicyIp" name="modalCdsNormalServerPolicyIp" />
				        	</li>
				        	<li>
				        		<span class="madalSub">Normal 서버이름</span>
				        		<input class="form-control modalInput" type="text" id="modalCdsNormalServerPolicyName" name="modalCdsNormalServerPolicyName" />
				        	</li>
				        	
				        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
				        	
				        </ul>
				      </div>
				      <div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="cdsNormalSingleserverPolicyModalRegistBtn()">적용</button>
				      </div>
				    </div>
				  </div>
				</div>
				
				
				<!-- CDS High Pair 등록/수정 Modal -->
				<div class="modal fade" id="cdsHighPairServerPolicyModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog modal-svrPolicy-dialog">
				    <div class="modal-content">
				      <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title">서버 정보 수정</h4>
				        <hr class="modal-hr"/>
				      </div>
				      <div class="modal-body modal-svrPolicy-body">
				        <ul>
				        	<li>
				        		<span class="madalSub">High IP</span>
				        		<input class="form-control modalInput" type="text" id="modalCdsHighPairServerPolicyIp" name="modalCdsHighPairServerPolicyIp" />
				        	</li>
				        	<li>
				        		<span class="madalSub">High 서버이름</span>
				        		<input class="form-control modalInput" type="text" id="modalCdsHighPairServerPolicyName" name="modalCdsHighPairServerPolicyName" />
				        	</li>

				        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
				        	
				        </ul>
				      </div>
				      <div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="cdsHighPairserverPolicyModalRegistBtn()">적용</button>
				      </div>
				    </div>
				  </div>
				</div>
				
				<!-- CDS Normal Pair 등록/수정 Modal -->
				<div class="modal fade" id="cdsNormalPiarServerPolicyModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog modal-svrPolicy-dialog">
				    <div class="modal-content">
				      <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title">서버 정보 수정</h4>
				        <hr class="modal-hr"/>
				      </div>
				      <div class="modal-body modal-svrPolicy-body">
				        <ul>

				        	<li>
				        		<span class="madalSub">Normal IP</span>
				        		<input class="form-control modalInput" type="text" id="modalCdsNormalPairServerPolicyIp" name="modalCdsNormalPairServerPolicyIp" />
				        	</li>
				        	<li>
				        		<span class="madalSub">Normal 서버이름</span>
				        		<input class="form-control modalInput" type="text" id="modalCdsNormalPairServerPolicyName" name="modalCdsNormalPairServerPolicyName" />
				        	</li>
				        	
				        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
				        	
				        </ul>
				      </div>
				      <div class="modal-footer">
				        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				        <button type="button" class="btn btn-default" id="modalRegistBtn" data-dismiss="modal" onclick="cdsNormalPairserverPolicyModalRegistBtn()">적용</button>
				      </div>
				    </div>
				  </div>
				</div>
				
				<!-- na single 적용 Modal -->
				<div class="modal fade" id="naSinlgeServerPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog2">
				    <div class="modal-content">
				     <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title3">알림</h4>
				        <hr class="modal-hr"/>
				     </div>
				     <div class="modal-body">
				      	<img class="modalImg" src="/img/img-notice_help.png" />
				      	<p class="modalSyncMsg">적용하시겠습니까?</p>
				      	<ul class="modalSyncSubMsgDiv">
				      		<li class="modalSyncSubMsg">* 적용 전에는 정책이 반영되지 않습니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				     </div>
				     <div class="modal-footer2">
				       <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				       <button type="button" class="btn btn-default" data-dismiss="modal" onclick="naSinglemodalSyncBtn()">확인</button>
				     </div>
				   </div>
				</div>
			</div>
			
			<div class="modal fade" id="naPairHighServerPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog2">
				    <div class="modal-content">
				     <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title3">알림</h4>
				        <hr class="modal-hr"/>
				     </div>
				     <div class="modal-body">
				      	<img class="modalImg" src="/img/img-notice_help.png" />
				      	<p class="modalSyncMsg">적용하시겠습니까?</p>
				      	<ul class="modalSyncSubMsgDiv">
				      		<li class="modalSyncSubMsg">* 적용 전에는 정책이 반영되지 않습니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				     </div>
				     <div class="modal-footer2">
				       <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				       <button type="button" class="btn btn-default" data-dismiss="modal" onclick="naHighPairModalSyncBtn()">확인</button>
				     </div>
				   </div>
				</div>
			</div>
			
			
			<div class="modal fade" id="naPairNormalServerPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog2">
				    <div class="modal-content">
				     <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title3">알림</h4>
				        <hr class="modal-hr"/>
				     </div>
				     <div class="modal-body">
				      	<img class="modalImg" src="/img/img-notice_help.png" />
				      	<p class="modalSyncMsg">적용하시겠습니까?</p>
				      	<ul class="modalSyncSubMsgDiv">
				      		<li class="modalSyncSubMsg">* 적용 전에는 정책이 반영되지 않습니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				     </div>
				     <div class="modal-footer2">
				       <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				       <button type="button" class="btn btn-default" data-dismiss="modal" onclick="naNormalPairModalSyncBtn()">확인</button>
				     </div>
				   </div>
				</div>
			</div>
			
			<!-- cds high single 적용 Modal -->
				<div class="modal fade" id="cdsHighSinlgeServerPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog2">
				    <div class="modal-content">
				     <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title3">알림</h4>
				        <hr class="modal-hr"/>
				     </div>
				     <div class="modal-body">
				      	<img class="modalImg" src="/img/img-notice_help.png" />
				      	<p class="modalSyncMsg">적용하시겠습니까?</p>
				      	<ul class="modalSyncSubMsgDiv">
				      		<li class="modalSyncSubMsg">* 적용 전에는 정책이 반영되지 않습니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				     </div>
				     <div class="modal-footer2">
				       <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				       <button type="button" class="btn btn-default" data-dismiss="modal" onclick="cdsHighSinglemodalSyncBtn()">확인</button>
				     </div>
				   </div>
				</div>
			</div>
			
			<!-- cds normal single 적용 Modal -->
				<div class="modal fade" id="cdsNormalSinlgeServerPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog2">
				    <div class="modal-content">
				     <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title3">알림</h4>
				        <hr class="modal-hr"/>
				     </div>
				     <div class="modal-body">
				      	<img class="modalImg" src="/img/img-notice_help.png" />
				      	<p class="modalSyncMsg">적용하시겠습니까?</p>
				      	<ul class="modalSyncSubMsgDiv">
				      		<li class="modalSyncSubMsg">* 적용 전에는 정책이 반영되지 않습니다. </br> * 정책 적용 후엔 추가, 수정이 불가함으로 신중히 진행하시길 바랍니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				     </div>
				     <div class="modal-footer2">
				       <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				       <button type="button" class="btn btn-default" data-dismiss="modal" onclick="cdsNormalSinglemodalSyncBtn()">확인</button>
				     </div>
				   </div>
				</div>
			</div>
			
			<!-- cds high pair 적용 Modal -->
				<div class="modal fade" id="cdsHighPairServerPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog2">
				    <div class="modal-content">
				     <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title3">알림</h4>
				        <hr class="modal-hr"/>
				     </div>
				     <div class="modal-body">
				      	<img class="modalImg" src="/img/img-notice_help.png" />
				      	<p class="modalSyncMsg">적용하시겠습니까?</p>
				      	<ul class="modalSyncSubMsgDiv">
				      		<li class="modalSyncSubMsg">* 적용 전에는 정책이 반영되지 않습니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				     </div>
				     <div class="modal-footer2">
				       <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				       <button type="button" class="btn btn-default" data-dismiss="modal" onclick="cdsHighPairServerPolicySync()">확인</button>
				     </div>
				   </div>
				</div>
			</div>
			
			<!-- cds normal pair 적용 Modal -->
				<div class="modal fade" id="cdsNormalPairServerPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
				  <div class="modal-dialog2">
				    <div class="modal-content">
				     <div class="modal-header">
				        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
				        <h4 class="modal-title3">알림</h4>
				        <hr class="modal-hr"/>
				     </div>
				     <div class="modal-body">
				      	<img class="modalImg" src="/img/img-notice_help.png" />
				      	<p class="modalSyncMsg">적용하시겠습니까?</p>
				      	<ul class="modalSyncSubMsgDiv">
				      		<li class="modalSyncSubMsg">* 적용 전에는 정책이 반영되지 않습니다. </br> * 정책 적용 후엔 추가, 수정이 불가함으로 신중히 진행하시길 바랍니다.</li>
				      	</ul>
				      	<hr class="modal-hr2"/>
				     </div>
				     <div class="modal-footer2">
				       <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
				       <button type="button" class="btn btn-default" data-dismiss="modal" onclick="cdsNormalPairemodalSyncBtn()">확인</button>
				     </div>
				   </div>
				</div>
			</div>
	
    </body>
</html>
