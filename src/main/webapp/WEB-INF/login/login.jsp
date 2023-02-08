<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jstl/core_rt" prefix="c"%>

<!DOCTYPE html>
<html>
	<head>
		<meta charset=utf-8>
		<meta name="_csrf" content="${_csrf.token}"/>
		<link rel="shortcut icon" type="image/x-icon" href="/img/title_logo.png"/>
		<link rel="stylesheet" href="/css/login/login.css">
		    <link rel="stylesheet" href="/css/common.css"/>
		<script src="/js/include/jquery-3.6.0.min.js"></script>
		<script src="/js/include/crypto/core-min.js"></script>
		<script src="/js/include/crypto/sha512.js"></script>
		<script src="/js/include/crypto/enc-base64-min.js"></script>
		<script src="/js/login/login.js"></script>
		<script src="/js/validate.js"></script>
		<title>KCDS-Guard</title>
	</head>
	<script type="text/javascript">
	 	window.history.forward();
	 	function noBack(){window.history.forward();}
	</script>
	<body class="login_body" onload="noBack();" onpageshow="if(event.persisted) noBack();" onunload="">
		<form id="loginFrm" action="loginChk" method="POST">
			<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
			<div class="login_contents">
	      		<div class="login_logo">
					<p><img src="/img/logo.png" alt="logo"></p>
				</div>
	      		<div class="login_body">
	      			<p class="login_notice">※ 본 화면은 인가된 사용자 이외는 열람을 금합니다.</p>
	      			
	                <div class="login_form">
	                    <div class="login_form_group">
	                   		 <input id="userId" name="id" class="login_input" tabindex="1" placeholder="ID" autocomplete="on"/>
	                    </div>
	                    <div class="login_form_group">
	                    	<input type="password" id="userPwd" name="pswd" class="login_input" tabindex="2" placeholder="PASSWORD" autocomplete="off"/>
	                    </div>
	                </div>
	                
	                <p class="login_err">&nbsp;${ret.error}</p>
	                <button id="loginSubmit" type="submit" class="login_btn" tabindex="4">Login</button>
	            </div>
	      	</div>
	      	<div class="copyright">
				<p>KCDS Guard @2020 Created by SECRAB</p> 
				<img alt="SECRAB" src="/img/logo-secrab.png">
			</div>
		</form>
	</body>
</html>