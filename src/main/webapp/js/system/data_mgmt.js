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
		
		$('#modalDataMgmtCommand').val("db");
		$('#modalDataMgmtMsg').val("DB Password 변경");
		
		$('#dataMgmtPswdModal').modal('show');
	});
	
	//ElasticSearch Password 변경 버튼
	$("#dataMgmtESPswdBtn").click(function(){
		modalClear();
		
		$('#modalDataMgmtCommand').val("es");
		$('#modalDataMgmtMsg').val("ElasticSearch Password 변경");
		
		$('#dataMgmtPswdModal').modal('show');
	});
	
	//Password Fail Count 초기화 
	$("#dataMgmtRestoreBtn").click(function(){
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

function enterKeyEvent(key) {
	if (window.event.keyCode == 13) {
		if (key == "pswd") {
			admPswdChkModalBtn();
		}
	}
}

function dataMgmtPswdChkModalBtn(){
	event.stopPropagation();
    event.preventDefault();
	
	var pswd = $("#modalDataMgmtPswd").val(),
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
		pswd: encPswd,
		command: command,
		msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:"Password" },
		{ key : "PASSWORD01_PATTERN", value : pswd_chk, min:9, max:pswdLen, text:"Password 확인" }
	];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
	    event.preventDefault();
		
		$(".dataMgmtPswdChkModalWarnText").show();
		$(".dataMgmtPswdChkModalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".dataMgmtPswdChkModalWarnText").show();
		$(".dataMgmtPswdChkModalWarnText > span").text(retObj.msg);
		
		vaildChk = 0;
		return;
    }
	
	//Password 일치 여부 체크
	if(pswd != pswd_chk) {
		event.stopPropagation();
        event.preventDefault();
        
		$(".dataMgmtPswdChkModalWarnText").show();
		$(".dataMgmtPswdChkModalWarnText > span").text("Password가 일치하지 않습니다.");
		
		return;
	} else {
		//Password 유효성 검사
		$(".pswdModalWarnText").hide();
		event.stopPropagation();
        event.preventDefault();
		
		//Password 길이 체크
		if(pswd.length < 9 || pswd.length > pswdLen) {
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".dataMgmtPswdChkModalWarnText").show();
			$(".dataMgmtPswdChkModalWarnText > span").text("Password는 9~"+pswdLen+"자를 사용하세요.");
			
			return;
		}
		
		//Password ID 포함여부 체크
		if (pswd.search(id) > -1 ){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".dataMgmtPswdChkModalWarnText").show();
			$(".dataMgmtPswdChkModalWarnText > span").text("Password에 ID가 포함되어 있습니다.");
			
			return ;
		}
		
		//Password 키보드 연속문자 포함여부 체크
		if(!vaildKeyBoard(pswd)) {
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".dataMgmtPswdChkModalWarnText").show();
			$(".dataMgmtPswdChkModalWarnText > span").text("Password에 연속되는 문자가 포함되어 있습니다.");
			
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
			alert("admKeyConn err : "+e.responseText);
			window.location.reload();
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if ( result == "success" ){
				alert(msg+"에 성공하였습니다.");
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
			} else if (result == "error" ){
				alert("이전에 사용하신 Password(은/는) 사용이 불가합니다.");
			} else {
				alert(msg+"에 실패하였습니다.");
				window.location.reload();
			}
		}
	});
}

//ElasticSearch Data 복구 버튼
function modalRestoreBtn(){
	var admIdx = $(":input:radio[name=selectAdmIdx]:checked").val(),
		id = $(":input:radio[name=selectAdmIdx]:checked").parent().parent().children().eq(2).text(),
		msg = "ElasticSearch Data 복구 : ";
		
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
				alert("ElasticSearch Data 복구에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("ElasticSearch Data 복구에 성공하였습니다.");
			   		window.location.reload();
			   	} else {
			   		alert("ElasticSearch Data 복구에 실패하였습니다. "+ result);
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
}