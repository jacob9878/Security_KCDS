<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib prefix="navi" uri="/tld/navi.tld"%>

<!DOCTYPE html>
<meta charset="utf-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width,initial-scale=1">
<meta name="_csrf" content="${_csrf.token}"/>
<link rel="shortcut icon" type="image/x-icon" href="/img/title_logo.png"/>
<title>KCDS-Guard</title>
<!-- CSS  -->
<link href="/css/include/bootstrap.min.css" rel="stylesheet">
<link href="/css/include/daterangepicker-bs3.css" rel="stylesheet">
<link href="/css/common.css" rel="stylesheet">
<link href="/css/layout.css" rel="stylesheet">
<link href="/css/tabLayout.css" rel="stylesheet">
<link href="/css/include/jquery-ui.css" rel="stylesheet">

<!-- JS -->
<script src="/js/include/jquery.min.js"></script>
<script src="/js/include/jquery-ui.js"></script>
<script src="/js/include/app.min.js"></script>
<script src="/js/include/bootstrap.min.js"></script>
<script src="/js/include/crypto/core-min.js"></script>
<script src="/js/include/crypto/sha256.js"></script>
<script src="/js/include/crypto/sha512.js"></script>
<script src="/js/include/crypto/enc-base64-min.js"></script>
<script src="/js/include/daterangepicker/moment.min.js"></script>
<script src="/js/include/daterangepicker/moment-with-locales.js"></script>
<script src="/js/include/daterangepicker/daterangepicker.js"></script>
<script src="/js/include/iCheck/icheck.min.js"></script>
<script src="/js/common.js"></script>
<script src="/js/validate.js"></script>