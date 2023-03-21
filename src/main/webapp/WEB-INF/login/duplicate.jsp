<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jstl/core_rt" prefix="c"%>

<!DOCTYPE html>
<html>
	<head>
		<meta charset=utf-8>
		<meta name="_csrf" content="${_csrf.token}"/>
		<meta http-equiv="refresh" content="0; url=/login">
		<link rel="shortcut icon" type="image/x-icon" href="/img/title_logo.png"/>
		<title>KCDS-Guard</title>
	</head>
	<body>
		<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
	</body>
</html>