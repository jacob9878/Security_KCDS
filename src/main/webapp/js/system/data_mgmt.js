//0: 등록, 1: 수정
var mode = 0;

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
		
		var form = document.getElementById("dataMgmtForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$(".colorTd").parent().css("background-color", "#E7E2DD");
	
	//DB Password 변경 버튼
	$("#dataMgmtDBPswdBtn").click(function(){
		modalClear();
		
		$('#modalDataMgmtCommand').val(msgs.TX253);
		$('#modalDataMgmtMsg').val(msgs.TX247);
		
		$('#userLi').show();
		$('#dataMgmtPswdModal').modal('show');
	});
	
	//ElasticSearch Password 변경 버튼
	$("#dataMgmtESPswdBtn").click(function(){
		modalClear();
		
		$('#modalDataMgmtCommand').val("es");
		$('#modalDataMgmtMsg').val(msgs.TX248);
		$('#userLi').hide();
		$('#dataMgmtPswdModal').modal('show');
	});
	
	//데이터 복구 버튼 
	$("#dataMgmtRestoreBtn").click(function(){
		modalClear();
		
		$('#dataMgmtRestoreModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("dataMgmtForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("dataMgmtForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function dataMgmtPswdChkModalBtn(){
	var user = $("#dataMngtModalSelect").val(),
		pswd = $("#modalDataMgmtPswd").val(),
		pswd_chk = $("#modalDataMgmtPswdChk").val(),
		command = $("#modalDataMgmtCommand").val(),
		msg = $("#modalDataMgmtMsg").val(),
		id = $(".hidden-xs").text();
	
	//패스워드 최대 길이
	var pswdLen = $("#modalPswdLen").val();
	
	//RSA 암호화 생성
	var rsa = new RSAKey();
	rsa.setPublic($("#RSAModulus").val(), $("#RSAExponent").val());
	var encPswd = rsa.encrypt(pswd);
	var dataObj = {
		user : user,
		pswd: encPswd,
		command: command,
		msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002 },
		{ key : "PASSWORD01_PATTERN", value : pswd_chk, min:9, max:pswdLen, text:msgs.TX003 }
	];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		$(".dataMgmtPswdChkModalWarnText").show();
		$(".dataMgmtPswdChkModalWarnText > span").text(retObj.msg);
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		$(".dataMgmtPswdChkModalWarnText").show();
		$(".dataMgmtPswdChkModalWarnText > span").text(retObj.msg);
		
		vaildChk = 0;
		return;
    }
	
	//Password 일치 여부 체크
	if(pswd != pswd_chk) {
		$(".dataMgmtPswdChkModalWarnText").show();
		$(".dataMgmtPswdChkModalWarnText > span").text(msgs.DI043);
		
		return;
	} else {
		//Password 유효성 검사
		$(".pswdModalWarnText").hide();
		
		//Password 길이 체크
		if(pswd.length < 9 || pswd.length > pswdLen) {
			$(".dataMgmtPswdChkModalWarnText").show();
			$(".dataMgmtPswdChkModalWarnText > span").text("Password는 9~"+pswdLen+"자를 사용하세요.");
			
			return;
		}
		
		//Password ID 포함여부 체크
		if (pswd.search(id) > -1 ){
			$(".dataMgmtPswdChkModalWarnText").show();
			$(".dataMgmtPswdChkModalWarnText > span").text(msgs.DI044);
			
			return ;
		}
		
		//Password 키보드 연속문자 포함여부 체크
		if(!vaildKeyBoard(pswd)) {
			$(".dataMgmtPswdChkModalWarnText").show();
			$(".dataMgmtPswdChkModalWarnText > span").text(msgs.DI045);
			
			vaildChk = 0;
			return ;
		}
	}
	
	$(".dataMgmtPswdChkModalWarnText").hide();
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/dataMgmtProcess",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			alert("dataMgmtProcess err : "+e.responseText);
			window.location.reload();
		},
		success: function(res) {
			var result = res.result;
			
			if ( result == "success" ){
				alert(msg+msgs.AL001);
				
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
			} else if (result == "error" ){
				alert(msgs.AL008);
			} else {
				alert(msg+msgs.AL002+res.msg);
				window.location.reload();
			}
		}
	});
}

//ElasticSearch Data 복구 버튼
function modalRestoreBtn(){
	var admIdx = $(":input:radio[name=selectAdmIdx]:checked").val(),
		id = $(":input:radio[name=selectAdmIdx]:checked").parent().parent().children().eq(2).text(),
		msg =  msgs.TX249+" : ";
		
	var chkValue = 0;
		
	if($('input:checkbox[name=selectDataMgmtRestore]:checked').length > 0){
		if($('input[id="selectRestoreCds"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="selectRestoreCds"]').val());
		}
		if($('input[id="selectRestoreNa"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="selectRestoreNa"]').val());
		}
		
		var dataObj = {
			id: id,
			msg: msg,
			server: chkValue
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/dataRestore",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("dataRestore err : "+e.responseText);
				alert(msgs.TX249+ msgs.AL002);
			},
			success: function(responseData) {
			    var result = responseData.result;
			   	if(result == "success"){
			   		alert(msgs.TX249+ msgs.AL001);
			   		window.location.reload();
			   	} else {
			   		alert(msgs.TX249+ msgs.AL002+ result);
			   		window.location.reload();
			   	}
			}
		});
	} else {
		event.stopPropagation();
        event.preventDefault();
	}
}

//모달 초기화
function modalClear(){
	$('#modalDataMgmtPswd').val("");
	$('#modalDataMgmtPswdChk').val("");
	$('.dataMgmtPswdChkModalWarnText').hide();
	
	$('input:checkbox[name=selectDataMgmtRestore]').prop("checked", false);
}