<%@page import="com.secrab.na.vo.AdmUserVO"%>
<%@page import="com.secrab.na.session.SessionConfig"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<% 
	AdmUserVO vo = (AdmUserVO) session.getAttribute(SessionConfig.USER_INFO_KEY);
%>

<div class="loginInfoDiv" style="display: none;">
	<span class="icon_box"></span>

	<div class="info_box">
		<p>마지막 접속 시간 : <span><% out.print(vo.getLast_login()); %></span></p>
		<p>접속 IP : <span><% out.print(vo.getIp()); %></span></p>
		<p>KCDS-GUARD v1.2 버전 정보 : <span>v<% out.print(vo.getVersion2()); %></span></p>
		<p>CDS-Proxy H 버전 정보 : <span><% out.print(vo.getProxy_h_ver()); %></span></p>
		<p>CDS-Proxy N 버전 정보 : <span><% out.print(vo.getProxy_n_ver()); %></span></p>
		<p>NA-Proxy H 버전 정보 : <span><% out.print(vo.getNa_proxy_h_ver()); %></span></p>
		<p class="naProxyNVerDiv">NA-Proxy N 버전 정보 : <span><% out.print(vo.getNa_proxy_n_ver()); %></span></p>
		<input type="hidden" id="pairmode" name="pairmode" value="<% out.print(vo.getNa_pairmode()); %>"/>
	</div>
	
	<p class="pswdChangeBtn" onclick="changePswd()">Password 변경</p>
</div>

<!-- Password 변경 Modal -->
<div class="modal fade" id="pswdModal" role="dialog" data-keyboard="false" data-backdrop="static">
  <div class="pswdModal-dialog">
    <div class="modal-content">
      <div class="modal-header">
        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
        <h4 class="pswdModal-title">Password 변경</h4>
        <hr class="modal-hr"/>
      </div>
      <div class="modal-body">
        <ul>
        	<li>
        		<span class="pswdMadalSub">* 이전 Password</span>
				<input class="form-control modalInput" type="password" id="pswdModalBefore" name="pswdModalBefore" onkeyup="enterKeyEvent('infoPswd')" />
			</li>
        	<li>
        		<span class="pswdMadalSub">* 변경 Password</span>
				<input class="form-control modalInput" type="password" id="pswdModalAfter" name="pswdModalAfter" onkeyup="enterKeyEvent('infoPswd')" />
			</li>
        	<li>
        		<span class="pswdMadalSub">* Password 확인</span>
				<input class="form-control modalInput" type="password" id="pswdModalAfterChk" name="pswdModalAfterChk" onkeyup="enterKeyEvent('infoPswd')" />
			</li>
        	
        	<p class="pswdModalWarnText" style="display: none;">* 오류메세지 : <span></span></p>
        	<input class="form-control modalInput" type="hidden" id="modalPswdLen" name="modalPswdLen" value="<% out.print(vo.getPswd_len() == 0 ? 16 : vo.getPswd_len()); %>" />
        </ul>
      </div>
      <div class="modal-footer">
        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
        <button type="button" class="btn btn-default" id="pswdModalBtn" data-dismiss="modal" onclick="pswdModalBtn()">변경</button>
      </div>
    </div>
  </div>
</div>

<script type="text/javascript">	
	let naPairmode = $("#pairmode").val();
	
	if(naPairmode < 1) {
		$(".naProxyNVerDiv").hide();
	} else {
		$(".naProxyNVerDiv").show();
		$(".loginInfoDiv").css("height", "178px");
	}
</script>