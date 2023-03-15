<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
<head>
	<meta charset=utf-8>
	<link rel="shortcut icon" type="image/x-icon" href="/img/title_logo.png"/>
	<link rel="stylesheet" href="/css/login/login.css">
	<script src="/js/include/jquery-3.2.1.min.js"></script>
	<script src="/js/login/login.js"></script>
	<title>KCDS-Guard</title>
</head>
	<body class="login_body">
		<form name="loginFrm" action="/login" method="POST">
			<div class="login_contents">
	      		<div class="login_logo">
					<p><img src="/img/login_logo.png" alt="logo"></p>
					<p><img src="/img/login_logo.png" alt="logo"></p>
					<p style="color:#000">해당 URL은 존재하지 않습니다..</p>
					<button type="submit" class="login_btn" tabindex="4">처음으로</button>
				</div>
	      	</div>

	      	<div class="copyright">
				<p>KCDS Guard @2020 Created by SECRAB</p>
				<img alt="SECRAB" src="/img/logo-secrab.png">
			</div>
		</form>
	</body>
</html>