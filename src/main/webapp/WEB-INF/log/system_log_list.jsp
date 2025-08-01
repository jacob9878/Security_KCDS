<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>
<html>
   <meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
   <head>
      <meta name="_csrf" content="${_csrf.token}"/>
      <%@ include file="/WEB-INF/includes/common.jsp" %>
      <script src="/js/log/system_log.js"></script>
   </head>
   <body>
      <div class="wrapper">
         <aside class="main-sidebar">
            <jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
               <jsp:param name="page" value="log"/>
            </jsp:include>
         </aside>
         
         <%@ include file="/WEB-INF/includes/info.jsp" %>
         
         <div class="content-wrapper">
            <form id="systemLogForm" commandName="systemLogInfo" action="systemLog" method="POST"  onsubmit="return false">
            <form:checkbox path="/systemLog"/>
               <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
               <input type="hidden" id="page" name="page" value="${systemLogListInfo.page}"/>
               <input type="hidden" id="selectSystemLogType" name="selectSystemLogType" value="${systemLogListInfo.selectSystemLogType}"/>
               <input type="hidden" id="selectSystemLogLevel" name="selectSystemLogLevel" value="${systemLogListInfo.selectSystemLogLevel}"/>
			   <input type="hidden" id="selectHideBtn" name="selectHideBtn" value="${systemLogListInfo.selectHideBtn}"/>
               <input type="hidden" id="errCode" name="errCode" value="${systemLogListInfo.errCode}"/>
               
               <section class="content-header">
                  <ol>
                     <li><a href="#"><img src="/img/icon-home.png"/></a></li>
                      <li><a href="#"><span>/ ${msgs.MN005}</span></a></li>
                      <li><a href="#"><span>/ ${msgs.MN018}</span></a></li>
                  </ol>
                  
                  <div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
               </section>
               
               <section class="content">
                  <div class="box-header">
                     <h3 class="box-title">${msgs.MN018}</h3>
                     <div class="excelDiv">
                            <span id="systemLogExportBtn" class="iconBtn exportBtn" onclick="doExcel()" data-toggle="tooltip" data-placement="bottom" title="${msgs.TX012}"></span>
                     </div>
                  </div>
                  
                  <div class="box-body">
                             <div class="content">
                                <!-- 검색 영역 start -->
                                <div class="tableDiv">
                                   <table class="table">
                              <tbody>
                                 <tr>
                                     <th>${msgs.DI009}</th>
                                     <td>
                                       <select id="selectSystemLogServer" name="selectSystemLogServer" class="form-control">
                                         <option value="1" <c:if test="${systemLogListInfo.selectSystemLogServer eq 1}">selected</c:if>>${msgs.MN034}</option>
                                         <option value="2" <c:if test="${systemLogListInfo.selectSystemLogServer eq 2}">selected</c:if>>${msgs.MN035}</option>
                                       </select>
                                     </td>
                                     <th>${msgs.TX020}</th>
                                     <td><input class="form-control form-control3" type="text" id="reservation" name="selectSystemLogDate" value="${systemLogListInfo.selectSystemLogDate}"></td>
                                     <!-- 2024-02-26 추가 -->
                                    <th>${msgs.TX038}</th>
                                     <td>
                                       <select id="selectSystemLogLocation" name="selectSystemLogLocation" class="form-control">
                                         <option value="-1">${msgs.TX036}</option>
                                         <option value="1" <c:if test="${systemLogListInfo.selectSystemLogLocation eq 1}">selected</c:if>>H (High Security Domain)</option>
                                         <option value="2" <c:if test="${systemLogListInfo.selectSystemLogLocation eq 2}">selected</c:if>>N (Normal Security Domain)</option>
                                       </select>
                                     </td>
                                     <th>${msgs.TX058}</th>
                                     <td><input class="form-control" type="text" id="selectSystemLogModule" name="selectSystemLogModule" value="${systemLogListInfo.selectSystemLogModule}" ></td>
								</tr>
								<tr>
									<th>${msgs.TX059}</th>
                                     <td>
                                        <div class="form-control form-control7" id="selectSystemLogLevelGrp">
                                           <div class="selectSystemLogLevelDiv">
                                              <label>
                                              	<input type="checkbox" id="level_all" data-toggle="checkbox" value="0" 
                                              		<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> 
                                              			<c:if test="${level =='0'}">checked="checked"</c:if> 
                                              		</c:forEach>
                                              	>${msgs.TX036}
                                              </label> 
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
												<label>
													<input type="checkbox" id="info" name="systemLogLevel" data-toggle="checkbox" value="1" 
														<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> 
															<c:if test="${level =='0' || level == '1'}">checked="checked"</c:if> 
														</c:forEach>
													>${msgs.TX060}
												</label>
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
												<label>
													<input type="checkbox" id="debug" name="systemLogLevel" data-toggle="checkbox" value="2" 
														<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> 
															<c:if test="${level =='0' || level == '2'}">checked="checked"</c:if> 
														</c:forEach>
													>${msgs.TX061}
												</label>
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
												<label>
													<input type="checkbox" id="warning" name="systemLogLevel" data-toggle="checkbox" value="4" 
														<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level">
															<c:if test="${level =='0' || level == '4'}">checked="checked"</c:if>
														</c:forEach>
													>${msgs.TX062}
												</label>
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
												<label>
													<input type="checkbox" id="error" name="systemLogLevel" data-toggle="checkbox" value="8" 
														<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> 
															<c:if test="${level =='0' || level == '8'}">checked="checked"</c:if> 
														</c:forEach>
													>${msgs.TX063}
												</label>
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
												<label>
													<input type="checkbox" id="packet" name="systemLogLevel" data-toggle="checkbox" value="16" 
														<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level">
															<c:if test="${level =='0' || level == '16'}">checked="checked"</c:if>
														</c:forEach>
													>${msgs.TX064}
												</label>
                                           </div>
                                       </div>
                                     </td>
                                     <th>${msgs.DI010}</th>
                                      <td>
                                          <div class="form-control" id="selectSystemLogTypeGrp" style="width: 100%">
                                             <div class="selectSystemLogTypeDiv">
												<label>
													<input type="checkbox" id="all" data-toggle="checkbox" value="0"  
														<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogType,',')}" var="type"> 
															<c:if test="${type =='0'}">checked="checked"</c:if>
														</c:forEach>
													>${msgs.TX036}
												</label>
                                             </div>
                                          <div class="selectSystemLogTypeDiv">
                                          	<label>
                                          		<input type="checkbox" id="general" name="systemLogType" data-toggle="checkbox" value="1" 
                                          			<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogType,',')}" var="type">
                                          				<c:if test="${type =='0'|| type=='1'}">checked="checked"</c:if>
                                          			</c:forEach>
                                          		>${msgs.TX057}
											</label>
                                          </div>
                                          <div class="selectSystemLogTypeDiv">
                                          	<label>
                                          		<input type="checkbox" id="start" name="systemLogType" data-toggle="checkbox" value="2" 
                                          			<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogType,',')}" var="type">
                                          				<c:if test="${type =='0'|| type=='2'}">checked="checked"</c:if>
                                          			</c:forEach>
                                          		>${msgs.TX055}
                                          	</label>
                                          </div>
                                          <div class="selectSystemLogTypeDiv">
                                          	<label>
                                                <input type="checkbox" id="stop" name="systemLogType" data-toggle="checkbox" value="3" 
                                                	<c:forEach items="${fn:split(systemLogListInfo.selectSystemLogType,',')}" var="type">
                                                		<c:if test="${type =='0'|| type=='3'}">checked="checked"</c:if>
                                                	</c:forEach>
                                                >${msgs.TX056}
                                              </label>
                                          </div>
                                       </div>
                                   	</td>
                                 </tr>
                              </tbody>
                           </table>
                           <div class="searchHideBtn">
								<span class="searchHideText" data-toggle="tooltip" data-placement="left" title="${msgs.TX031}${msgs.TX121}">⇲</span>
							</div>     
                           <div class="search_btn">
                              <button class="btn" onclick="search()">${msgs.TX031}</button>
                           </div>
                                </div>
                                <!-- 검색 영역 end -->
                                
                               <div class="mt-10">
                                   <div class="listBox">
                                      <div class="page_count">
                                   <div class="total_box">${msgs.TX033} <c:out value="${systemLogListInfo.count}" /></div>
                                   
                                   <select class="page_box" id="pageNumList" name="listCount">
                                      <option value="10" <c:out value="${systemLogListInfo.listCount eq '10'?'selected':''}"/>>10개씩</option>
                                      <option value="50" <c:out value="${systemLogListInfo.listCount eq '50'?'selected':''}"/>>50개씩</option>
                                    <option value="100" <c:out value="${systemLogListInfo.listCount eq '100'?'selected':''}"/>>100개씩</option>
                                    <option value="150" <c:out value="${systemLogListInfo.listCount eq '150'?'selected':''}"/>>150개씩</option>
                                    <option value="200" <c:out value="${systemLogListInfo.listCount eq '200'?'selected':''}"/>>200개씩</option>                           
                                 </select>
                              </div>
                              
                              <div class="tableSubDiv">
                                 <table class="table-bordered tableList" id="selectTable">
                                    <colgroup>
                                       <col width="4%" />
                                       <col width="6%" />
                                       <col width="6%" />
                                       <col width="6%" />
                                       <col width="6%" />
                                       <col/>
                                       <col width="10%" />
                                       <col width="10%" />
                                    </colgroup>
                                    <thead>
                                           <tr class="title">
                                             <th width="4%">${msgs.TX042}</th>
                                             <th width="6%">${msgs.TX059}</th>
                                             <th width="6%">${msgs.TX065}</th>
                                             <th width="6%">${msgs.TX038}</th>
                                             <th width="6%">${msgs.DI010}</th>
                                             <th>${msgs.TX066}</th>
                                             <th width="10%">${msgs.TX058}</th>
                                             <th width="10%">${msgs.TX020}</th>
                                           </tr>
                                       </thead>
                                       <tbody>
                                    <c:choose>
                                       <c:when test="${systemLogListInfo.count eq 0 }">
                                          <tr>
                                             <td colspan="8" class="nosearch_row">${msgs.TX022}</td>
                                          </tr>
                                       </c:when>
                                       <c:otherwise>
                                          <c:set var="index" value="${1 + ((systemLogListInfo.page - 1) * systemLogListInfo.listCount)}"/>
                                          <c:forEach var="systemLogList" items="${systemLogListInfo.systemLogList}" varStatus="log" >
                                             <tr>   
                                                <td><c:out value="${index}" /></td>
                                                <c:choose>
                                                   <c:when test="${systemLogList.level eq 1}">
                                                      <td>${msgs.TX060}</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.level eq 2}">
                                                      <td>${msgs.TX061}</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.level eq 4}">
                                                      <td>${msgs.TX062}</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.level eq 8}">
                                                      <td>${msgs.TX063}</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.level eq 16}">
                                                      <td>${msgs.TX064}</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.level eq -1}">
                                                      <td></td>
                                                   </c:when>
                                                   <c:otherwise>
                                                      <td><c:out value="${systemLogList.level}" /></td>
                                                   </c:otherwise>
                                                </c:choose>
                                                <c:choose>
                                                   <c:when test="${systemLogList.node eq -1}">
                                                      <td></td>
                                                   </c:when>
                                                   <c:otherwise>
                                                      <td><c:out value="${systemLogList.node}" /></td>
                                                   </c:otherwise>
                                                </c:choose>
                                                <c:choose>
                                                   <c:when test="${systemLogList.location eq 1}">
                                                      <td class="colorTdH">H</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.location eq 2}">
                                                      <td class="colorTdN">N</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.location eq -1}">
                                                      <td></td>
                                                   </c:when>
                                                   <c:otherwise>
                                                      <td><c:out value="${systemLogList.location}" /></td>
                                                   </c:otherwise>
                                                </c:choose>
                                                <c:choose>
                                                   <c:when test="${systemLogList.type eq 1}">
                                                      <td>${msgs.TX057}</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.type eq 2}">
                                                      <td>${msgs.TX055}</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.type eq 3}">
                                                      <td>${msgs.TX056}</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.type eq -1}">
                                                      <td></td>
                                                   </c:when>
                                                   <c:otherwise>
                                                      <td><c:out value="${systemLogList.type}" /></td>
                                                   </c:otherwise>
                                                </c:choose>
                                                <td><c:out value="${systemLogList.message}" /></td>
                                                <td><c:out value="${systemLogList.module}" /></td>
                                                <td><c:out value="${systemLogList.timestamp}" /></td>
                                             </tr>
                                             <c:set var="index" value="${index+1}"/>
                                          </c:forEach>
                                       </c:otherwise>
                                    </c:choose>
                                    </tbody>
                                 </table>
                                      </div>
                              
                              <div class="pagingWrap">
                                 <c:if test="${systemLogListInfo.count ne 0}">
                                    <div class="paging">
                                       <navi:pager totalCnt="${systemLogListInfo.count}" pg="${systemLogListInfo.page}"
                                          groupSize="${systemLogListInfo.listCount}" pagingSize="10"
                                          jsFuncNm="goPage"
                                          prevImg="img src='/img/icon_arrow_before_on.png' title='${msgs.TX028}' alt='${msgs.TX028}'"
                                          nextImg="img src='/img/icon_arrow_back_on.png' title='${msgs.TX029}' alt='${msgs.TX029}'"
                                          styleNo="1" />
                                    </div>
                                 </c:if>
                              </div>
                                   </div>
                                </div>
                         </div>
                      </div>
               </section>
            </form>
         </div>
         
         <!-- 경고 Modal -->
         <div class="modal fade" id="systemLogWarnModal" role="dialog" data-keyboard="false" data-backdrop="static">
           <div class="modal-dialog2">
             <div class="modal-content">
               <div class="modal-header">
                 <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
                 <h4 class="modal-title3">${msgs.DI001}</h4>
                 <hr class="modal-hr"/>
               </div>
               <div class="modal-body">
                  <img class="modalImg" src="/img/img-notice_err.png" />
                  <p class="modalWarnMsg">${msgs.LO023}</p>
                  <ul class="modalWarnSubMsgDiv">
                     <li class="modalWarnSubMsg">${msgs.LO024}</li>
                  </ul>
                  <hr class="modal-hr2"/>
               </div>
               <div class="modal-footer2">
                 <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
               </div>
             </div>
           </div>
         </div>
         
         <%@ include file="/WEB-INF/includes/footer.jsp" %>
      </div>
   </body>
</html>