<%@page import="java.util.List"%>
<%@page import="java.util.ArrayList"%>
<%@page import="com.secrab.na.vo.AdmUserVO"%>
<%@page import="com.secrab.na.session.SessionConfig"%>
<%@page import="com.secrab.na.util.Pbkdf2PasswordEncoderUtil"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

<% 
	String pageName = request.getParameter("page");
	AdmUserVO vo = (AdmUserVO) session.getAttribute(SessionConfig.USER_INFO_KEY);
    String enSessionID = Pbkdf2PasswordEncoderUtil.encode(session.getId());
%>

<c:set var="pageUri" value="${pageContext.request.requestURI}"/>
<c:set var="pageParam" value="${param.page}"/>

<!-- Logo -->
<!-- <a href="/main" class="logo"> -->
<a href="/main?<% out.print(enSessionID); %>" class="logo">
  <div class="logo-min"><img src="/img/kcds-logo.png"></div>
</a>

<div class="navbar">
	<ul class="nav">
		<li class="user_name">
	    	<p class="user_icon"></p>
	    	<span class="hidden-xs"><% out.print(vo.getId()); %></span>
	    </li>
	    <%-- <li class="iconBtn manual_btn" data-toggle="tooltip" data-placement="top" title="${msgs.TX015}">
	    	<a href="/css/download/KCDS-GUARD 1000_v1.1 운용메뉴얼_v1.1.pdf" download><img src="/img/n_icon_mudown.png"/></a>
	   	</li> --%>
	   	<li class="menuInfoDiv">
	   		<div class="iconBtn setting_btn menuIcon" data-toggle="tooltip" data-placement="top" title="${msgs.TX016}" style="margin-left: 20px; margin-right: 5px;"> <!-- 운용메뉴얼 주석 삭제 시 해당 style 코드 삭제 -->
		   		<a href="javascript:showdropdown()" class="my_info"><img src="/img/icon-set.png"/></a>
		   	</div>
		   	<div class="iconBtn logout_btn menuIcon" data-toggle="tooltip" data-placement="top" title="${msgs.TX017}">
		   		<button type="button" onclick="logout('logout')"><img src="/img/icon-ogout.png"/></button>
		   	</div>
	   	</li>
	</ul>
</div>

<section class="sidebar">
	<ul class="sidebar-menu">
		<c:forEach var="menu" items="${menuList}">
			<c:forEach var="mainMenu" items="${menu.mainMenu}">
				<c:choose>
					<c:when test="${mainMenu.menu_code eq 'dashboard'}">
						<li class="treeview home ${pageUri eq '/WEB-INF/main/dashboard.jsp' ? 'focus' : ''}">
					      <a href="${mainMenu.url}?<% out.print(enSessionID); %>">
					        <p class="tree_icon">&nbsp;</p>
					        <span class="tree_text">${mainMenu.menu_name}</span>
					      </a>
				    	</li>
					</c:when>
					<c:otherwise>
						<c:if test="${fn:indexOf(pageParam, mainMenu.menu_code) != -1}">
				       		<li class="treeview focus ${mainMenu.menu_code}">
				        </c:if>
				       	<c:if test="${fn:indexOf(pageParam, mainMenu.menu_code) == -1}">
				       		<li class="treeview ${mainMenu.menu_code}">
				       	</c:if>
							<a href="#">
								<p class="tree_icon">&nbsp;</p>
						        <span class="tree_text">${mainMenu.menu_name}</span>
						        <span class="tree_drop"></span>
							</a>
							
		       				<c:set var="menu_code" value="${mainMenu.menu_code}" />
							<% 
								String menuCode = (String) pageContext.getAttribute("menu_code");
								if(pageName.equals(menuCode)) { %>
					        	<ul class="treeview-menu" style="display:block;">
					        <% } else { %>
					        	<ul class="treeview-menu" style="display:none;">
					        <% } %>
					         	<c:forEach var="subMenu" items="${menu.subMenu}">
					        		<c:if test="${subMenu.menu_top eq mainMenu.menu_code}">
						        		<c:set var="jspUrl" value="/WEB-INF/${subMenu.menu_top}/${subMenu.menu_code}.jsp" />
						        		<li class="${pageUri eq jspUrl ? 'active' : ''}"><a href="${subMenu.url}?<% out.print(enSessionID); %>">${subMenu.menu_name}</a></li>
						        	</c:if>
					        	</c:forEach>
								</ul>
					    </li>
					</c:otherwise>
				</c:choose>		
			</c:forEach>
		</c:forEach>
	</ul>
</section>
<script>
	var msgs = ${scriptMsgs};
	var userlevel = ${userlevel};
	var adm_policy=${adm_policy};
	
	//세션 타임 아웃 설정
	$(document).ready(function(){
		var url = document.documentURI;
		
		if (!url.match("main")){ //대시보드 타이머 제외
			var sessionTime = 10;
			if ( adm_policy.session_time != undefined || adm_policy.session_time != 0){
				sessionTime = adm_policy.session_time;
			}
			var time = sessionTime*60000;
		    var LogOutTimer = function() {
			    var S = {
					timer: null,
					limit: time,
					fnc: function() {},
					start: function() {
						S.timer = window.setTimeout(S.fnc, S.limit);
					},
					reset : function() {
						window.clearTimeout(S.timer);
							S.start();
					}
				};
			    document.onmousemove = function() { S.reset(); };
			    
			    return S;
			}();
		  
			// 로그아웃 체크시간 설정
			LogOutTimer.limit = time;
			  
			// 로그아웃 함수 설정
			LogOutTimer.fnc = function() {
				logout("timeout");
				alert(msgs.SE001);
			}
			
			// 로그아웃 타이머 실행
			LogOutTimer.start();	  
		}
	});
</script>