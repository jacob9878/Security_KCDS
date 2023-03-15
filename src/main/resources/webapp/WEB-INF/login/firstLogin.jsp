<%@page import="com.secrab.na.vo.AdmUserVO"%>
<%@page import="com.secrab.na.session.SessionConfig"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jstl/core_rt" prefix="c"%>
<% 
	AdmUserVO vo = (AdmUserVO) session.getAttribute(SessionConfig.USER_INFO_KEY);
%>

<!DOCTYPE html>
<html>
<head>
	<meta charset=utf-8>
	<meta name="_csrf" content="${_csrf.token}"/>
	<link rel="shortcut icon" type="image/x-icon" href="/img/title_logo.png"/>
	<link rel="stylesheet" href="/css/login/login.css">
	<script src="/js/include/jquery-3.2.1.min.js"></script>
	<script src="/js/include/crypto/core-min.js"></script>
	<script src="/js/include/crypto/sha512.js"></script>
	<script src="/js/include/crypto/enc-base64-min.js"></script>
	<%@include file="/WEB-INF/includes/common.jsp"%>
	<script src="/js/login/firstLogin.js"></script>
	<title>KCDS-Guard</title>
</head>
	<body class="login_body">
		<form id="loginFrm" action="firstLoginUpd" method="POST">
			<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
			<div class="login_contents">
	      		<div class="login_logo">
					<p><img src="/img/logo.png" alt="logo"></p>
				</div>
	      		<div class="login_body">
	      			<p class="login_notice">※ 최초 로그인시 ID, Password를 변경해주세요.</p>
	                <div class="login_form">
	                    <div class="login_form_group">
	                   		 <input id="userId" name="id" value="${ret.id}" style="display: none;"/>
	                   		 <input id="userId2" name="id2" class="login_input" tabindex="1" placeholder="ID" autocomplete="on"/>
	                    </div>
	                    <div class="login_form_group">
	                    	<input type="password" id="userPwd" name="pswd" class="login_input" tabindex="2" placeholder="PASSWORD" autocomplete="off"/>
	                    </div>
	                    <div class="login_form_group">
	                    	<input type="password" id="userPwd2" name="pswd2" class="login_input" tabindex="2" placeholder="PASSWORD확인" autocomplete="off"/>
	                    </div>
	                </div>
	                <p class="login_err">&nbsp;${ret.error}</p>
	                <input type="hidden" id="modalPswdLen" name="modalPswdLen" value="<% out.print(vo.getPswd_len()); %>" />
	                
	                <button id="loginSubmit" type="submit" class="login_btn" tabindex="4">변경</button>
	            </div>
	      	</div>
	      	<div class="copyright">
				<p>KCDS Guard @2020 Created by SECRAB</p>
				<img alt="SECRAB" src="/img/logo-secrab.png">
			</div>
		</form>
	</body>
<script>
var adm_policy = ${adm_policy};
var msgs = ${scriptMsgs};
</script>
</html>