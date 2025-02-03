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
               <input type="hidden" id="errCode" name="errCode" value="${systemLogListInfo.errCode}"/>
               
               <section class="content-header">
                  <ol>
                     <li><a href="#"><img src="/img/icon-home.png"/></a></li>
                      <li><a href="#"><span>/ 감사 로그관리</span></a></li>
                      <li><a href="#"><span>/ 시스템 로그</span></a></li>
                  </ol>
                  
                  <div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
               </section>
               
               <section class="content">
                  <div class="box-header">
                     <h3 class="box-title">시스템 로그</h3>
                     <div class="excelDiv">
                            <span id="systemLogExportBtn" class="iconBtn exportBtn" onclick="doExcel()" data-toggle="tooltip" data-placement="bottom" title="엑셀 다운로드"></span>
                     </div>
                  </div>
                  
                  <div class="box-body">
                             <div class="content">
                                <!-- 검색 영역 start -->
                                <div class="tableDiv">
                                   <table class="table">
                              <tbody>
                                 <tr>
                                     <th>구분</th>
                                     <td>
                                       <select id="selectSystemLogServer" name="selectSystemLogServer" class="form-control">
                                         <option value="1" <c:if test="${systemLogListInfo.selectSystemLogServer eq 1}">selected</c:if>>범용보안통제서버</option>
                                         <option value="2" <c:if test="${systemLogListInfo.selectSystemLogServer eq 2}">selected</c:if>>체계연동통제서버</option>
                                       </select>
                                     </td>
                                     <th>등록일시</th>
                                     <td><input class="form-control form-control3" type="text" id="reservation" name="selectSystemLogDate" value="${systemLogListInfo.selectSystemLogDate}"></td>
                                     <!-- 2024-02-26 추가 -->
                                    <th>도메인</th>
                                     <td>
                                       <select id="selectSystemLogLocation" name="selectSystemLogLocation" class="form-control">
                                         <option value="-1">전체</option>
                                         <option value="1" <c:if test="${systemLogListInfo.selectSystemLogLocation eq 1}">selected</c:if>>H (High Security Domain)</option>
                                         <option value="2" <c:if test="${systemLogListInfo.selectSystemLogLocation eq 2}">selected</c:if>>N (Normal Security Domain)</option>
                                       </select>
                                     </td>
                                     <th>Type</th>
                                              <td>
                                                  <div class="form-control" id="selectSystemLogTypeGrp">
                                                     <div class="selectSystemLogTypeDiv">
                                                           <input type="checkbox" id="all" data-toggle="checkbox" value="0"  <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogType,',')}" var="type"> <c:if test="${type =='0'}">checked="checked"</c:if> </c:forEach>>All</input>
                                                     </div>
                                                  <div class="selectSystemLogTypeDiv">
                                                           <input type="checkbox" id="general" name="systemLogType" data-toggle="checkbox" value="1" <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogType,',')}" var="type"><c:if test="${type =='0'|| type=='1'}">checked="checked"</c:if></c:forEach>>General</input>
                                                  </div>
                                                  <div class="selectSystemLogTypeDiv">
                                                        <input type="checkbox" id="start" name="systemLogType" data-toggle="checkbox" value="2" <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogType,',')}" var="type"><c:if test="${type =='0'|| type=='2'}">checked="checked"</c:if></c:forEach>>Start</input>
                                                  </div>
                                                  <div class="selectSystemLogTypeDiv">
                                                        <input type="checkbox" id="stop" name="systemLogType" data-toggle="checkbox" value="3" <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogType,',')}" var="type"><c:if test="${type =='0'|| type=='3'}">checked="checked"</c:if></c:forEach>>Stop</input>
                                                  </div>
                                               </div>
                                           </td>
                                     <th>Module</th>
                                     <td><input class="form-control" type="text" id="selectSystemLogModule" name="selectSystemLogModule" value="${systemLogListInfo.selectSystemLogModule}" ></td>
                                    <th>Level</th>
                                     <td>
                                        <div class="form-control form-control7" id="selectSystemLogLevelGrp">
                                           <div class="selectSystemLogLevelDiv">
                                              <input type="checkbox" id="level_all" data-toggle="checkbox" value="0" <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> <c:if test="${level =='0'}">checked="checked"</c:if> </c:forEach>>전체</input> 
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
                                              <input type="checkbox" id="info" name="systemLogLevel" data-toggle="checkbox" value="1" 
                                              <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> 
                                             	 <c:if test="${level =='0' || level == '1'}">checked="checked"</c:if> 
                                              </c:forEach>>Info</input>
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
                                              <input type="checkbox" id="debug" name="systemLogLevel" data-toggle="checkbox" value="2" <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> <c:if test="${level =='0' || level == '2'}">checked="checked"</c:if> </c:forEach>>Debug</input>
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
                                              <input type="checkbox" id="warning" name="systemLogLevel" data-toggle="checkbox" value="4" <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> <c:if test="${level =='0' || level == '4'}">checked="checked"</c:if> </c:forEach>>Warning</input>
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
                                              <input type="checkbox" id="error" name="systemLogLevel" data-toggle="checkbox" value="8" <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> <c:if test="${level =='0' || level == '8'}">checked="checked"</c:if> </c:forEach>>Error</input>
                                           </div>
                                           <div class="selectSystemLogLevelDiv">
                                              <input type="checkbox" id="packet" name="systemLogLevel" data-toggle="checkbox" value="16" <c:forEach items="${fn:split(systemLogListInfo.selectSystemLogLevel,',')}" var="level"> <c:if test="${level =='0' || level == '16'}">checked="checked"</c:if> </c:forEach>>Packet</input>
                                           </div>
                                       </div>
                                     </td>
                                 </tr>
                              </tbody>
                           </table>
                                
                                   <div class="search_btn">
                              <button class="btn" onclick="search()">검색</button>
                           </div>
                                </div>
                                <!-- 검색 영역 end -->
                                
                               <div class="mt-10">
                                   <div class="listBox">
                                      <div class="page_count">
                                   <div class="total_box">Total <c:out value="${systemLogListInfo.count}" /></div>
                                   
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
                                             <th width="4%">No</th>
                                             <th width="6%">Level</th>
                                             <th width="6%">Node</th>
                                             <th width="6%">도메인</th>
                                             <th width="6%">Type</th>
                                             <th>메세지</th>
                                             <th width="10%">Module</th>
                                             <th width="10%">등록일시</th>
                                           </tr>
                                       </thead>
                                       <tbody>
                                    <c:choose>
                                       <c:when test="${systemLogListInfo.count eq 0 }">
                                          <tr>
                                             <td colspan="8" class="nosearch_row">검색 결과가 없습니다.</td>
                                          </tr>
                                       </c:when>
                                       <c:otherwise>
                                          <c:set var="index" value="${1 + ((systemLogListInfo.page - 1) * systemLogListInfo.listCount)}"/>
                                          <c:forEach var="systemLogList" items="${systemLogListInfo.systemLogList}" varStatus="log" >
                                             <tr>   
                                                <td><c:out value="${index}" /></td>
                                                <c:choose>
                                                   <c:when test="${systemLogList.level eq 1}">
                                                      <td>INFO</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.level eq 2}">
                                                      <td>DEBUG</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.level eq 4}">
                                                      <td>WARNING</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.level eq 8}">
                                                      <td>ERROR</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.level eq 16}">
                                                      <td>PACKET</td>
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
                                                      <td>General</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.type eq 2}">
                                                      <td>Start</td>
                                                   </c:when>
                                                   <c:when test="${systemLogList.type eq 3}">
                                                      <td>Stop</td>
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
                                          prevImg="img src='/img/icon_arrow_before_on.png' title='이전목록' alt='이전목록'"
                                          nextImg="img src='/img/icon_arrow_back_on.png' title='다음목록' alt='다음목록'"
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
                 <h4 class="modal-title3">알림</h4>
                 <hr class="modal-hr"/>
               </div>
               <div class="modal-body">
                  <img class="modalImg" src="/img/img-notice_err.png" />
                  <p class="modalWarnMsg">Elasticsearch의 상태를 확인하세요.</p>
                  <ul class="modalWarnSubMsgDiv">
                     <li class="modalWarnSubMsg">* Elasticsearch와 연결이 실패하였습니다.</li>
                  </ul>
                  <hr class="modal-hr2"/>
               </div>
               <div class="modal-footer2">
                 <button type="button" class="btn btn-warn-modal" data-dismiss="modal">확인</button>
               </div>
             </div>
           </div>
         </div>
         
         <%@ include file="/WEB-INF/includes/footer.jsp" %>
      </div>
   </body>
</html>