$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("proxyConfigForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//수정 버튼
	$("#proxyConfigModifyBtn").click(function(){
		//필수 값 체크
		var proxyConfigKey = $(":input:radio[name=selectProxyConfigKey]:checked").val();
		
		var dataObj = {
				pkey: proxyConfigKey
		}
		
		if(!proxyConfigKey){
			$('#proxyConfigWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/proxyConfigModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("proxyConfigModifyView err : "+e.responseText);
				},
				success: function(data){
					console.log(data);
					
					$('#modalProxyConfigKey').val(data[0].pkey);
					$('#modalProxyConfigKeyNote').val(data[0].pkey_note);
					$('#valueFilter').val(data[0].filter);
					
					$('#modalProxyConfigValue').val(data[0].value);
					$('#modalProxyConfigValue').prop("type", "text");
					
					if(data[0].use_yn != 0) {
						$('#modalProxyConfigUse').prop("checked", true);
					} else {
						$('#modalProxyConfigUse').prop("checked", false);
					}

					$('#modalProxyConfigNote').val(data[0].note);
					
					$('#modalProxyConfigPswdLen').val(data[0].pswd_len);
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$('#proxyConfigModal').modal('show');
				}
			});
		}
	});
});

function search() {
	var form = document.getElementById("proxyConfigForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("proxyConfigForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

//수정 모달
function modalRegistBtn(){
	var pkey = $("#modalProxyConfigKey").val(),
		pkey_note = $("#modalProxyConfigKeyNote").val(),
		filter = $('#valueFilter').val(),
		use_yn = 1,//($("input:checkbox[name=modalProxyConfigUse]").is(":checked") == true) ? 1 : 2,
		note = $("#modalProxyConfigNote").val(),
		useyn_text = (use_yn == 2) ? "미사용" : "사용";
		value = "",
		value_chk = 0;
		
	//패스워드 최대 길이
	var pswdLen = $("#modalProxyConfigPswdLen").val();
	
	if(pkey == "log_cycle_type" || pkey == "log_cycle_num") {
		value = $("#modalProxyConfigValue").val();
		value_chk = 2;
	} else {
		value = $("#modalProxyConfigValue").val();
		value_chk = 0;
	}

	var value_msg = (pkey == "default_pswd") ? "*****************" : value;
	var	msg = "관리자 정책 관리 수정 : Key = "+pkey+", Key 설명 = "+pkey_note+", Value = "+value_msg+", 사용여부 = "+useyn_text+", 설명 = "+note;
		
	var objArr = [
		{ key : "TEXT_PATTERN", value : pkey_note, min:1, max:32, text:"Key 설명" },
		{ key: filter, value : value, range:true, min:1, max:256, text:"Value" }
	 ];
	
	//필수 값 체크
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}

	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
    }
	
	var dataObj = {
			pkey: pkey,
			pkey_note: pkey_note,
			value: value,
			use_yn: Number(use_yn),
			note: note,
			value_chk: Number(value_chk),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/proxyConfigModify",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("modify err : "+e.responseText);
			alert("수정에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
		   		alert("수정에 성공하였습니다.\n서비스를 재기동합니다.");
		   		window.location.reload();
		   		
		   		//로그아웃
				var form = $('<form></form>');
			    form.attr('action', "/login/logout");
			    form.attr('method', 'post');
			    form.appendTo('body');
			    var idx = $("<input type='hidden' value='restart' name='key'>");
			    var csrf = $("<input type='hidden' name='${_csrf.parameterName}' value='${_csrf.token}'>");
			    form.append(idx);
			    form.append(csrf);
			    form.submit();
		   	} else {
		   		alert("수정에 실패하였습니다.");
		   	}
		}
	});
}