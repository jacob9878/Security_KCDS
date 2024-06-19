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
		<script src="/js/protocol/json.js"></script>	<!-- uri 관리 화면 관련 -->
		<script src="/js/protocol/json_setting.js"></script>	<!-- JSON 관리 -->
		<script src="/js/protocol/json_test.js"></script>	<!-- JSON 테스트 -->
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
				<section class="content-header">
					<ol>
						<li><a href="#"><img src="/img/icon-home.png"/></a></li>
					    <li><a href="#"><span>/ 프로토콜 설정</span></a></li>
					    <li><a href="#"><span>/ JSON 관리</span></a></li>
					</ol>
					
					<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
				</section>
				
				<section class="content">
					<ul class="nav menu-tab">
					  <li class="nav-item active">
					    <a class="nav-link active" data-toggle="tab" href="#jsonurisetting">URI 관리</a>
					  </li>
					  <li class="nav-item">
					    <a class="nav-link" data-toggle="tab" href="#jsonsetting">Json 관리</a>
					  </li>
					  <li class="nav-item">
					    <a class="nav-link" data-toggle="tab" href="#jsontest">Json 테스트</a>
					  </li>
					</ul>
			
					<div class="excelDiv tabDiv">
						<span id="msgInfoBtn" class="iconBtn infoBtn" data-toggle="tooltip" data-placement="top" title="" data-original-title="도움말"></span>
						<span id="jsonPolicySynctBtn" class="iconBtn syncBtn" data-toggle="tooltip" data-placement="top" title="동기화"></span>
						<input type="hidden" id="tabId" name="tabId"/>
					</div>
					
 <!---------------------------------------------------------------- 탭 영역 시작 ----------------------------------------------------------------------------------------------->
					<div class="box-body tab-pane fade show active in" id="jsonurisetting">						<!-- 1. URI 관리 tab 시작 -->			
						<form id="jsonUriSettingForm" commandName="jsonTypeUriListInfo" action="jsonUriSetting" method="POST">	<!-- URI 관리 form 시작 -->
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="page" name="page" value="${jsonTypeUriListInfo.page}"/>	
							<input type="hidden" id="version_idx" name="version_idx" value="${jsonTypeUriListInfo.version_idx}"/>								<!-- 현재 프로토콜 버전 -->
							<input type="hidden" id="selected_version_idx" name="selected_version_idx" value="${jsonTypeUriListInfo.selected_version_idx}"/>	<!-- 기존 선택한 프로토콜 버전 유지하기 위함 -->
							<input type="hidden" id="uriFlag" name="uriFlag" value="0"/>
					
							<!-- (URI 관리) start of div class="content" -->    
	                       	<div class="content">
	                       	
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>프로토콜 버전</th>
											    <td>
													<select class="form-control selectJsonProtocolVer" id="selectJsonUriProtocolVer">
														<option value="-1">선택</option>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
	                       		</div>
		                       	
		                      	<!-- 1. URI 관리 : start of div class="mt-10" -->
		                     	<div class="mt-10">
		                            <div class="btnDiv">
		                            	<span id="jsonUriRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
				                        <span id="jsonUriModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
				                        <span id="jsonUriDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                            </div>
		                            	
		                            <div class="listBox">	<!-- 1. URI 관리 : div class="listBox" -->
		                            	<div class="page_count2">
											 <div class="total_box2">Total <c:out value="${jsonTypeUriListInfo.count}" /></div>
											 <select class="page_box" id="uriPageNumList" name="listCount">
													<option value="10" <c:out value="${jsonTypeUriListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
													<option value="20" <c:out value="${jsonTypeUriListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
													<option value="30" <c:out value="${jsonTypeUriListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
													<option value="40" <c:out value="${jsonTypeUriListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
													<option value="50" <c:out value="${jsonTypeUriListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>												
											</select>
										</div>
		                            
		                            	<!-- 1. URI 관리 : div class="tableSubDiv10" -->
		                          		<div class="tableSubDiv10">
											<table class="table-bordered tableList" id="jsonUriTable">
												<colgroup>
													<col width="1%" />
													<col width="6%" />
													<col width="6%" />
													<col width="15%" />
													<col />
													<col width="10%"/>
													<col width="10%" />
												</colgroup>
												<thead>
													<tr id="tableTopTitle" class="topTitle3">
												       <th colspan="9">URI List</th>
												    </tr>
												        <tr class="subTitle4">
												          	<th width="1%">&nbsp;</th>
												          	<th width="6%">No</th>
												          	<th width="6%">Idx</th>
												          	<th width="15%">URL PATH</th>
												          	<th>비고</th>
												          	<th width="10%">등록일</th>
												          	<th width="10%">수정일</th>
												     </tr>
												 </thead>
											     <tbody>
												<c:choose>
													<c:when test="${jsonTypeUriListInfo.count eq 0 }">
														<tr>
															<td colspan="7" class="nosearch_row">검색 결과가 없습니다.</td>
														</tr>
													</c:when>
												<c:otherwise>
													<c:set var="index" value="${1 + ((jsonTypeUriListInfo.page - 1) * jsonTypeUriListInfo.listCount)}"/>
													<c:forEach var="jsonTypeUriList" items="${jsonTypeUriListInfo.jsonTypeUriList}" varStatus="jsonUri" > 
														<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);" onclick='clickListEvent(this, "selectJsonUriIdx")'>	
															<td class="hiddenRadio"><input type=radio id="selectJsonUriIdx" class="hiddenRadio" name="selectJsonUriIdx" value="${jsonTypeUriList.uri_key}"></td>
															<td><c:out value="${index}" /></td>
															<td><c:out value="${jsonTypeUriList.uri_key}" /></td>
															<td><c:out value="${jsonTypeUriList.uri}" /></td>
															<td><c:out value="${jsonTypeUriList.note}" /></td>
															<td><c:out value="${jsonTypeUriList.ins_date}" /></td>
															<td><c:out value="${jsonTypeUriList.upd_date}" /></td>
														</tr>
														<c:set var="index" value="${index+1}"/>
													</c:forEach>
												</c:otherwise>
												</c:choose>
												</tbody>
											</table>
										</div>	<!-- 1. URI 관리 : div class="tableSubDiv7" -->
										
										
										<div class="pagingWrap">	<!-- 1. URI 관리 : 페이징 영역 -->
                                 			<c:if test="${jsonTypeUriListInfo.count ne 0}">
                                    			<div class="paging">
                                       				<navi:pager totalCnt="${jsonTypeUriListInfo.count}" pg="${jsonTypeUriListInfo.page}"
                                          						groupSize="${jsonTypeUriListInfo.listCount}" pagingSize="10"
                                          						jsFuncNm="goPage"
                                          						prevImg="img src='/img/icon_arrow_before_on.png' title='이전목록' alt='이전목록'"
                                         	 					nextImg="img src='/img/icon_arrow_back_on.png' title='다음목록' alt='다음목록'"
                                          						styleNo="1" />
                                    			</div>
                                 			</c:if>
                              			</div> <!-- 1. URI 관리 : 페이징 영역 -->
                              			
		                          	</div>	<!-- 1. URI 관리 : div class="listBox" -->
		                     	</div>	<!-- 1. URI 관리 : end of div class="mt-10" -->
		                     </div>		<!-- content -->
		                  </form>		<!-- jsonUriSettingForm -->
		                 </div>  <!-- 1. URI 관리 탭 끝 -->	
		                 
		                 <!-- 2. JSON 관리 tab 시작 -->	
		                <div class="box-body tab-pane fade show active in" id="jsonsetting">
		                <!-- 2. JSON 관리 form 시작 -->				
						<form id="jsonSettingForm" commandName="jsonTypeSchemaListInfo" action="jsonSchemaSetting" method="POST">	<!-- 2. JSON 관리 form 시작 -->
							<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
							<input type="hidden" id="schemaPage" name="schemaPage" value="${jsonTypeSchemaListInfo.schemaPage}"/>
							<input type="hidden" id="schema_version_idx" name="schema_version_idx" value="${jsonTypeSchemaListInfo.schema_version_idx}"/>	
							<input type="hidden" id="jsonSchemaTab" name="jsonSchemaTab" value="${jsonTypeSchemaListInfo.jsonSchemaTab}"/>
							<input type="hidden" id="selectedVersion" name="selectedVersion" value="${jsonTypeSchemaListInfo.selectedVersion}"/>
							<input type="hidden" id="flag" name="flag" value="0"/>
							<%-- <input type="hidden" id="count" name="count" value="${jsonTypeSchemaListInfo.count}"/> --%>
							

	                       	<div class="content">
	                       	
	                       		<div class="tableDiv">
	                       			<table class="table">
										<tbody>
											<tr>
											    <th>프로토콜 버전</th>
											    <td>
													<select id="selectJsonSettingProtocolVer" name="selectJsonSettingProtocolVer" class="form-control">
														<option value="-1">선택</option>
													</select>
											    </td>
											</tr>
										</tbody>
									</table>
	                       		</div>
		                       	
		                       	
		                       <!-- 2. JSON 관리 : 왼쪽 영역 시작  -->
		                       <!-- start of mt-10 div_left -->
	                          	 <div class="mt-10 div_left">
								 
								 	<!-- start of div_left_top -->
	                          		<div class="div_left_top2">  
		                            	<div class="btnDiv">
		                            		<span id="jsonSettingRegistBtn" class="iconBtn registBtn" data-toggle="tooltip" data-placement="top" title="등록"></span>
				                            <span id="jsonSettingModifyBtn" class="iconBtn modifybtn" data-toggle="tooltip" data-placement="top" title="수정"></span>
				                            <span id="jsonSettingDeleteBtn" class="iconBtn delBtn" data-toggle="tooltip" data-placement="top" title="삭제"></span>
		                            	</div>
		                            	
										<!-- start of rightToplistBox --> 
		                          		<div class="rightToplistBox">
		                          			<div class="page_count2">
											  	<div class="total_box2">Total <c:out value="${jsonTypeSchemaListInfo.count}" /></div>
											  	<select class="page_box" id="pageNumList" name="listCount">
													<option value="10" <c:out value="${jsonTypeSchemaListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
													<option value="20" <c:out value="${jsonTypeSchemaListInfo.listCount eq '20'?'selected':''}"/>>20개씩</option>
													<option value="30" <c:out value="${jsonTypeSchemaListInfo.listCount eq '30'?'selected':''}"/>>30개씩</option>
													<option value="40" <c:out value="${jsonTypeSchemaListInfo.listCount eq '40'?'selected':''}"/>>40개씩</option>
													<option value="50" <c:out value="${jsonTypeSchemaListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>												
												</select>
											</div>
											
											<!-- start of tableSubDiv11 -->
											<div class="tableSubDiv11">
												<table class="table-bordered tableList" id="jsonTypeSchemaList">
													<colgroup>
														<col width="2%" />
														<col width="4%" />
														<col width="4%" />
														<col width="10%" />
														<col width="15%" />
														<col width="20%"/>
														<col width="auto"/>
														<col width="15%"/>
														<col width="15%"/>
													</colgroup>
													<thead>
														<tr id="tableTopTitle" class="topTitle">
												          	<th colspan="10">Schema List</th>
												        </tr>
												        <tr class="subTitle">
												          	<th width="2%">&nbsp;</th>
												          	<th width="4%">NO</th>
												          	<th width="4%">Idx</th>
												          	<th width="10%" style="text-align: center;">URI</th>
												          	<th width="15%" style="text-align: center;">Key Path</th>
												          	<th width="20%" style="text-align: center;">Value</th>
												          	<th width="auto" style="text-align: center;">사용여부</th>
												          	<th width="15%" style="text-align: center;">등록일</th>
												          	<th width="15%" style="text-align: center;">수정일</th>
												        </tr>
												      </thead>
												      <tbody>
														 <c:choose>
															<c:when test="${jsonTypeSchemaListInfo.count eq 0 }">
																<tr>
																	<td colspan="8" class="nosearch_row">검색 결과가 없습니다.</td>
																</tr>
															</c:when>
															<c:otherwise>
																<c:set var="index" value="${1 + ((jsonTypeSchemaListInfo.schemaPage - 1) * jsonTypeSchemaListInfo.listCount)}"/>
																<c:forEach var="jsonTypeSchemaList" items="${jsonTypeSchemaListInfo.jsonTypeSchemaList}" varStatus="json" >
																	<tr class="getJsonSchemaDataContent "onclick='getjsonSchema(this,"selectjsonSchemaIdx")'>		
																		<td><input type=radio class="hiddenRadio" name="selectjsonSchemaIdx" value="${jsonTypeSchemaList.idx}"></td>
																		<td><c:out value="${index}" /></td>
																		<td><c:out value="${jsonTypeSchemaList.idx}" /></td>
																		<td><c:out value="${jsonTypeSchemaList.uri}" /></td>
																		<td><c:out value="${jsonTypeSchemaList.json_path}" /></td>
																		<td><c:out value="${jsonTypeSchemaList.match_value}" /></td>
																		<td>
  																			<c:choose>
   	 																			<c:when test="${jsonTypeSchemaList.use_yn == '1'}">사용</c:when>
    																			<c:otherwise>미사용</c:otherwise>
  																			</c:choose>
																		</td>
																		<td><c:out value="${jsonTypeSchemaList.ins_date}" /></td>
																		<td><c:out value="${jsonTypeSchemaList.upd_date}" /></td>
																	</tr>
																	<c:set var="index" value="${index+1}"/>
																</c:forEach>
															</c:otherwise>
														</c:choose>
													</tbody>
												</table>
											</div>
											<!-- end of tableSubDiv9 -->
											<div class="pagingWrap">
											<c:if test="${jsonTypeSchemaListInfo.count ne 0}">
												<div class="paging">
													<navi:pager totalCnt="${jsonTypeSchemaListInfo.count}" pg="${jsonTypeSchemaListInfo.schemaPage}"
														groupSize="${jsonTypeSchemaListInfo.listCount}" pagingSize="10"
														jsFuncNm="schemaGoPage"
														prevImg="img src='/img/icon_arrow_before_on.png' title='이전목록' alt='이전목록'"
														nextImg="img src='/img/icon_arrow_back_on.png' title='다음목록' alt='다음목록'"
														styleNo="1" />
												</div>
											</c:if>
										</div>
											
		                          		</div>
										<!-- end of rightToplistBox --> 
										
		                        	</div>  
									 <!-- end of div_left_top -->
									
	                          	</div>
								<!-- start of mt-10 div_left -->
		                       <!-- 2. JSON 관리 : 왼쪽 영역 끝 -->
		                       
		                       <!-- 2. JSON 관리 : 오른쪽 영역 시작 -->
		                       <div class="mt-10 div_right">	<!-- start of mt-10 div_right --> 
	                          		<div class="div_right_top2">	<!-- start of div_right_top div_cvip_right_top --> 
		                            	
										<!-- start of rightToplistBox -->
		                          		<div class="rightToplistBox">
											
											<!-- start of tableSubDiv9 -->
											<div class="tableSubDiv12">
												<table class="table-bordered tableList" style="height: 100%"> <!-- 2024-03-19 : tableList2 클래스는 common.css에 추가 -->
													<thead>
														<tr id="tableTopTitle" class="title">
												          	<th>Json Schema</th>
												        </tr>
												      </thead>
												      <tbody style="width: 100%">
												      	<tr>
												      		<td>
												      			<textarea class="form-control  form-control8 tabJsonSchemaTextarea" id="jsonSchemaTextarea" style="height: 100%" placeholder="선택된 데이터가 없습니다." readonly="readonly" value ="${jsonTypeSchemaListInfo.schemaPage}"></textarea>
												      		</td>
												      	</tr>
													</tbody>
												</table>
											</div>	<!-- end of tableSubDiv9 -->
		                          		</div>	<!-- end of rightToplistBox -->
		                          	</div>	<!-- end of div_right_top div_cvip_right_top --> 
	                          	</div>	<!-- end of mt-10 div_right --> 
		                       <!-- 2. JSON 관리 : 오른쪽 영역 끝 -->
		                      
		                     </div>		<!-- content -->
		                  </form>		<!-- jsonSettingForm -->
		                 </div>  <!-- 2. JSON 관리 탭 끝 -->
		                 
		                 <!-- 3. JSON 테스트 탭 시작 -->   
		                 <div class="box-body tab-pane fade show active in" id="jsontest">								
							<form id="jsonTestForm" action="jsonSchemaTest" method="POST">	<!-- JSON 테스트 form 시작 -->
								<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
								<input type="hidden" id="selectedJsonTestVersion" name="selectedVersion" value="${jsonTypeSchemaListInfo.selectedVersion}"/>
					
								<!-- 3. JSON 테스트 : start of content -->
	                       		<div class="content">
	                       			<div class="tableDiv">	<!-- 3. Json 테스트 : tableDiv 시작 -->
	                       				<table class="table">
											<tbody>
												<tr>
											    	<th>프로토콜 버전</th>
											    	<td>
														<select id="selectJsonTestProtocolVer" name="selectJsonTestProtocolVer" class="form-control">
															<option value="-1">선택</option>
														</select>
											    	</td>
												</tr>
											</tbody>
										</table>
	                       			</div>					
	                       			<!-- 3. Json 테스트 : tableDiv 끝 -->
		                       	
		                       		<!-- 3. JSON 테스트 : 왼쪽 영역 시작  -->
		                       		<!-- start of mt-10 div_left -->
	                          		<div class="mt-10 div_left3">
		                            	<div class="btnDiv">
		                            		<span id="jsonTestBtn" class="iconBtn chkBtn" data-toggle="tooltip" data-placement="top" title="테스트"></span>
				                        </div>
								 		<!-- start of div_left_top -->
	                          			<div class="div_left_top2">  
		                            	
											<!-- start of rightToplistBox --> 
		                          			<div class="rightToplistBox">
											
												<!-- start of tableSubDiv -->
												<div class="tableSubDiv19">
													<table class="table-bordered tableList"> <!-- 2024-03-19 : tableList2 클래스는 common.css에 추가 -->
														<thead>
															<tr id="tableTopTitle" class="title">
												        	  	<th>Json Data</th>
												        	</tr>
												      	</thead>
												      	<tbody>
												      		<tr>
												      			<td> 
												      				<textarea class="form-control9 tabJsonDataTextarea" id="jsonDataTextarea" style="width: 1224px; height: 535px;"></textarea>
												      			</td>
												      		</tr>
														</tbody>
													</table>
												</div>	
												<!-- end of tableSubDiv -->
		                          			</div>
										<!-- end of rightToplistBox --> 
		                        	</div>  
									<!-- end of div_left_top -->
	                          	</div>
								<!-- start of mt-10 div_left -->
		                        <!-- 3. JSON 테스트 : 왼쪽 영역 끝 -->
		                       
		                        <!-- 3. JSON 테스트 : 오른쪽 영역 시작 -->
		                        <div class="mt-10 div_right3">	<!-- start of mt-10 div_right --> 
	                          		<div class="div_right_top2">	<!-- start of div_right_top div_cvip_right_top --> 	
										<!-- start of rightToplistBox -->
		                          		<div class="rightToplistBox">
											
											<!-- start of tableSubDiv -->
											<div class="tableSubDiv15">
												<table class="table-bordered tableList" style="height: 550px;"> <!-- 2024-03-19 : tableList2 클래스는 common.css에 추가 -->
													<thead>
														<tr id="tableTopTitle" class="title">
												          	<th>검증 결과</th>
												        </tr>
												    </thead>
												    <tbody>
												     	<tr>
												     		<td>
												     			<!-- <textarea class="form-control9 tabJsonVerifTextarea" id="jsonDataValidTextarea" readonly="readonly"></textarea> -->
												     			<div class="form-control9 tabJsonVerifTextarea" id ="jsonDataValidTextarea"></div>
												     		</td>
												     	</tr>
													</tbody>
												</table>
											</div>	<!-- end of tableSubDiv -->
		                          		</div>	<!-- end of rightToplistBox -->
		                          	</div>	<!-- end of div_right_top div_cvip_right_top --> 
	                          	</div>	<!-- end of mt-10 div_right --> 
		                       <!-- 3. JSON 테스트 : 오른쪽 영역 끝 -->
		                       	
		                       	
		                       	
		                      
		                     </div>		<!-- 3. JSON 테스트 : end of content -->
		                  </form>		<!-- JSON 테스트 -->
		                 </div>  
		                 <!-- 3. JSON 테스트 탭 끝 --> 	
 <!---------------------------------------------------------------- 탭 영역 끝 ------------------------------------------------------------------------------------------------>
				</section>
			</div>
 <!-------------------------------------------------------- Modal 팝업 창 영역 ----------------------------------------------------------------------------------------------->			

			<!-- 1. URI 관리 : 등록/수정 Modal -->
			<div class="modal fade" id="jsonUriModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">JSON URI 등록</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			        <ul>
			        	<li>
			        		<span class="madalSub">* URI </span>
			        		<select class="form-control modalInput" id="selectJsonUri" name="selectJsonUri">
								<option value="0">전체</option>
								<option value="1">사용자 입력</option>
							</select>
			        	</li>
			        	<li class="modalJsonUriInputDiv" style="display: none;">
			        		<span class="madalSub">* URI (사용자 입력)</span>
			        		<input class="form-control modalInput" type="text" id="modalJsonUriInput" name="modalJsonUriInput" />
			        	</li>
			        	<li>
			        		<span class="madalSub">  비고</span>
			        		<input class="form-control modalInput" type="text" id="modalJsonUriNote" name="modalJsonUriNote" />
			        	</li>
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalJsonUriIdx" name="modalJsonUriIdx" />
			        </ul>
			      </div>
			      <div class="modal-footer">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" id="modalJsonUriRegistBtn" data-dismiss="modal">등록</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 1. URI 관리 : 경고 Modal -->
			<div class="modal fade" id="jsonUriWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog3">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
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
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 1. URI 관리 : 삭제 Modal -->
			<div class="modal fade" id="jsonUriDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg"></li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalJsonUriDeleteBtn()">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			
			<!-- 2. JSON 관리 시작  -->
			<!-- 2. JSON 관리 - 등록/수정 Modal -->
			<div class="modal fade" id="jsonSettingModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-uriList-dialog">
			    <div class="modal-content">	<!-- start of modal-content -->
			      <div class="modal-header">	<!-- start of modal-header -->
			        <button type="button" class="close" id="modal-x-close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">JSON Schema 등록</h4>
			        <hr class="modal-hr"/>
			      </div>						<!-- end of modal-header -->
			      <div class="modal-body">		<!-- start of modal-body -->
			        <ul style="padding-left: 0px;">						
			        <!-- start of ul 1 -->
			        	<li>
			        		<span class="madalSub">* URL Path</span>
			        		<input type ="hidden" id="uriInsertKey" name="uriInsertKey" value=""/>
			        		<input class="form-control modalInput13" type="text" id="modalJsonURLPath" name="modalJsonSchemaURLPath" disabled="disabled"/>
			        		<button type="button" class="btn modalChkBtn" id="modalURLPathSearchBtn">검색</button>
			        	</li>
			        	<li>
			        		<span class="madalSub">* Key Path</span>
			        		<input class="form-control modalInput" type="text" id="modalJsonSchemaKeyPath" name="modalJsonSchemaKeyPath" />
			        	</li>
			        	<li>
			        		<span class="madalSub">* Value</span>
			        		<input class="form-control modalInput" type="text" id="modalJsonSchemaValue" name="modalJsonSchemaValue" />
			        	</li>
			        	<li>
			        		<span class="madalSub">사용여부</span>
			        		<label class="switch modalInput">
								<input class="switch-input" type="checkbox" id="modalJsonSchemaUse" name="modalJsonSchemaUse" checked="checked"/>
								<span class="switch-label"></span> 
								<span class="switch-handle"></span> 
							</label>
			        	</li>
			        	<li>
			        		<span class="madalSub">Json Data</span>
			        		<textarea class="form-control modalJsonSchemaTextarea" id="modalJsonSchemaTextarea"></textarea>
			        		<!-- <input class="form-control modalInput14" type="text" id="modalJsonSchemaData" name="modalJsonSchemaData" />  -->
			        	</li>
			        	<li>
			        		<button type="button" class="btn modalChkBtn3" id="modalJsonSchemaCreateBtn">Schema 생성</button>
			        	</li>
			        	<p class="modalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
			        	<input class="form-control modalInput" type="hidden" id="modalJsonSettingIdx" name="modalJsonSettingIdx" />
			        </ul>						<!-- end of ul 1 -->
			        <!-- * json관리 > URI LIST 영역 --> 
			      <ul class="modalJsonUriDiv" style="display: none;"> <!-- start of modalJsonSchemaDiv -->
			        <li class="modalJsonURIListDiv">
			        	<div class="tableSubDiv13">
							<table class="table-bordered modalJsonUriListTable">
							<input type="hidden" name="selectJsonUriKey" id ="selectJsonUriKey" value="${uriList.uri_key}"/>	
								<colgroup> 
									<col width="2%">
									<col width="49%">
									<col width="49%">
								</colgroup>
								<thead>
									<tr id="tableTopTitle" class="topTitle4">	
										<th colspan="3">URI List</th>
									 </tr>
									<tr class="subTitle5">
										<th width="2%">&nbsp;</th>
										<th width="49%">NO</th>
										<th width="49%">URL PATH</th>
									</tr>
								</thead>
								<tbody>
									<tr>
										<td colspan="3" class="nosearch_row">검색 결과가 없습니다.</td>  
									</tr>
								</tbody>
							</table>
						</div>
						<button type="button" class="btn modalChkBtn4" id="modalJsonUriSelectBtn" style="margin-top: 7px;" onclick="modalJsonUriSelectBtn()">선택</button>
			        </li>
			       </ul>
			       
			      <!-- * json관리 > JSON Schema 데이터 영역 시작 --> 
			     <ul class="modalJsonSchemaDiv" style="display: none;"> <!-- start of modalJsonSchemaDiv -->
			        <li class="modalJsonSchemaURIListDiv">
			        	<div class="tableSubDiv14">
							<table>
								<colgroup> 
									<col width="100%">
								</colgroup>
								<thead>
									<tr id="tableTopTitle" class="topTitle5">	
										<th colspan="3" style="text-align:center">* Json Schema</th>
									 </tr>
								</thead>
								<tbody>
									<tr>
										<td><textarea class="modalJsonSchemaTextarea1" id="modalJsonSchemaTextarea1" style="width: 400px; height: 368px;"></textarea></td>
										<!-- <td><textarea class="form-control tabJsonDataTextarea" id="modalUriListTextarea"></textarea></td>  -->
									</tr>
								</tbody>
							</table>
						</div>
						<div id ="validate_result"></div>
			       		</li> 
			       	</ul>   												<!-- end of modalJsonSchemaDiv -->
			       <!-- 	<div id='validate_result'></div> -->
			      </div>	<!-- end of modal-body -->
			      <div class="modal-footer">	<!-- start of modal-footer -->
			        <button type="button" class="btn btn-cancle" data-dismiss="modal" id ="modal-cancle" style="margin-bottom: 0px;margin-top: 0;margin-right: 30px;">취소</button>
			        <button type="button" class="btn btn-default" id="modalJsonSettingRegistBtn"  style="margin-bottom: 0px;margin-top: 0;margin-right: 55px;margin-left: ‒10;margin-left: -23;">등록</button>
			      </div>						<!-- end of modal-footer -->
			    </div>	<!-- end of modal-content -->
			  </div>
			</div>
			
			<!-- 2. JSON 관리 schema textarea 모달창 -->
			<div class="modal fade" id="jsonSettingModal" role="dialog" data-keyboard="false" data-backdrop="static">
			
			</div>
			
			<!-- end of modal -->
			
			<!-- 2. JSON 관리 - 경고 Modal -->
			<div class="modal fade" id="jsonSettingWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog3">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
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
			        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<!-- 2. JSON 관리 : 삭제 Modal -->
			<div class="modal fade" id="jsonSettingDelModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalDelSubMsg"></li>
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
			<!-- 2. JSON 관리 끝 -->
			
			<!-- 3. Json 테스트 : Json Schema Test 시작 -->
			<div class="modal fade" id="jsonTestModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog modal-jsonTest-dialog">
			    <div class="modal-content">
			    
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title">JSON Schema Test</h4>
			        <hr class="modal-hr"/>
			      </div>
			      
			      <div class="modal-body">
			      	 <div class="tableDiv" style="margin-top: -21;">
	                    <table class="table2">
							<tbody>
								<tr>
									<th style="padding-right: 13px;padding-top: 9px;">*검증방식</th>
									<td>
										<select id="selectVerificataion" name="selectVerificataion" class="form-control form-control10">
											<option value="-1">전체</option>
											<option value="1">일부</option>
										</select>
									</td>
								</tr>
							</tbody>
						</table>
	                 </div>												
	                 <!-- end of modalJsonSchemaDiv -->
			      	 
			      	 <ul class="modalJsonTestDiv" style="margin-top: -30;"> 
			      	 	<!-- start of modalJsonSchemaDiv -->
			        	<li class="modalJsonTestListDiv">
			        		<div class="tableSubDiv17">
								<table class="table-bordered" id ="modalJsonSchemaListTable">	
									<colgroup> 
										<col width="2%">
										<col width="10%">
										<col width="44%">
										<col width="44%">
									</colgroup>
									<thead>
										<tr id="tableTopTitle" class="topTitle6">	
											<th colspan="3">Schema List</th>
									 	</tr>
										<tr class="subTitle6">
											<th width="2%">&nbsp;</th>
											<th width="10%">NO</th>
											<th width="44%">Key Path</th>
											<th width="44%">Value</th>
										</tr>
									</thead>
									<tbody>
										<tr>
											<td colspan="4" class="nosearch_row" style="text-align: center">* 전체 스키마 검증을 진행합니다.</td>  
										</tr> 
									</tbody>
								</table>
							</div>
			        	</li>
			       </ul>
			       
			      <!-- * Json 테스트 > JSON Schema 데이터 영역 시작 --> 
			       <ul class="modalJsonSchemaTestDiv"> 
			       		<!-- start of modalJsonSchemaDiv -->
			        	<li class="modalJsonSchemaTestListDiv">
			        		<div class="tableSubDiv18">
								<table>
									<colgroup> 
										<col width="100%">
									</colgroup>
									<thead>
										<tr id="tableTopTitle" class="topTitle7">	
											<th colspan="3" style="text-align:center">* Json Schema</th>
									 	</tr>
									</thead>
									<tbody>
										<tr>
											<td><textarea class="modalJsonSchemaTextarea1" id="modalJsonSchemaTestTextarea1" readonly="readonly" style="width: 384px;height: 357px;"></textarea></td>
										</tr>
									</tbody>
								</table>
							</div>
			       		</li> 
			       	</ul>      
			      </div>
			      
			      <div class="modal-footer">
			       <button type="button" class="btn modalChkBtn4" id="modalJsonSchemaSelectBtn" data-dismiss="modal" style="margin-top: 7px;" onclick="modalJsonFmtSchema()">확인</button>
			      </div>
			      
			    </div>
			  </div>
			</div>
			<!-- 3. Json 테스트 : Json Schema Test 끝 -->
			
			
			<!-- 정책 동기화 Modal -->
			<div class="modal fade" id="jsonPolicySyncModal" role="dialog" data-keyboard="false" data-backdrop="static">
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
			      		<li class="modalSyncSubMsg">* 동기화 전에는 정책이 반영되지 않습니다.</li>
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
			
 <!-------------------------------------------------------- Modal 팝업 창 영역 ----------------------------------------------------------------------------------------------->			
	
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>