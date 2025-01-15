<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<meta http-equiv="Content-Type" content="text/html; charset=utf-8" />
<meta http-equiv="X-UA-Compatible" content="IE=edge" />
<meta name="viewport" content="width=974;"  />
<meta name="_csrf" content="${_csrf.token}"/>
<title>에러페이지</title>
<link rel="stylesheet" type="text/css" href="/css/error/reset.css"/>
<link rel="stylesheet" type="text/css" href="/css/error/common.css"/>
<style>
html,body{height:100%}
</style>
</head>
<script type="text/javascript">
	 window.history.forward();
	 function noBack(){window.history.forward();}
</script>
<body onload="noBack();" onpageshow="if(event.persisted) noBack();" onunload="">
	<div id="error_wrap">
		<div class="error-box">
			<div class="error-txt">
				<ul class="error-info">
					<li><img src="/img/error/error01.png" border="0" alt="에러이미지"></li>
					<li><img src="/img/error/error_lineimg.png" border="0" alt=""></li>
					<li>
					<span class="error-codename">METHOD NOT ALLOWED</span><br>
					<br>
					<span class="error-mass">요청하신 페이지가 작동하지 않습니다.</span><br>
					<span class="error-mass_s">We're sorry, There was an unexpected error.</span><br>
					<span class="error-mass_s">이용에 불편을 드려 죄송합니다.</span><br>
					<span class="txt_gray"></span><br>
					</li>
				</ul>
			</div><!-- error-txt end -->
			<div class="info_mass">
				<span class="error-mass_s">지속적으로 발생하는 경우 관리자에게 문의 하세요</span>
				<div class="btn_refresh1">
				<a href="/errlogout">이전 페이지로</a>
				</div>
			</div>
		</div><!-- error-box end -->
	</div>
</body>