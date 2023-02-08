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
		
		var form = document.getElementById("admKeyForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$(".colorTd").parent().css("background-color", "#E7E2DD");
	
	//USB 키발급
	$("#admKeyIssueBtn").click(function(){
		modalClear();
		$(".madalSub").show();
		$('#modalAdmKeyIndex').show();
		
		$('#modalAdmKeyCommand').val("issue");
		$('#modalAdmKeyMsg').val("보안저장매체 키 정보 변경");
		$('.admPswdChkModalText').text("보안저장매체 키 정보 변경을 위해 Password를 입력해주세요.");
		
		$('#admKeyPswdModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("admKeyForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("admKeyForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("admKeyForm");
	
	form.action = "/admKeyExcel";
	
	form.submit();

	return false;
}

function enterKeyEvent(key) {
	if (window.event.keyCode == 13) {
		if (key == "pswd") {
			admPswdChkModalBtn();
		}
	}
}

function admPswdChkModalBtn(){
	var pswd = $("#admPswdChk").val(),
		index = $("#modalAdmKeyIndex").val(),
		msg = $("#modalAdmKeyMsg").val();
	
	//패스워드 최대 길이
	var pswdLen = $("#modalPswdLen").val();
	
	//RSA 암호화 생성
	var rsa = new RSAKey();
	rsa.setPublic($("#RSAModulus").val(), $("#RSAExponent").val());
		
	var encPswd = rsa.encrypt(pswd);
	
	var dataObj = {
		pswd: encPswd,
		index: Number(index),
		msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:"Password" },
		{ key : "USBKEYIDX_PATTERN", value : index, min:1, max:2, text:"Group Index" }
		];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
	    event.preventDefault();
		
		$(".admPswdChkModalWarnText").show();
		$(".admPswdChkModalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	retObj = validChk(objArr);
	
	//유효성 검사
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".admPswdChkModalWarnText").show();
		$(".admPswdChkModalWarnText > span").text(retObj.msg);
		
		vaildChk = 0;
		return;
    }
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/admKeyConn",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("admPswdChk err : "+e.responseText);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result,
				outResult = myJObject.outResult;
			
			if ( result == "success" ){
				alert(msg+" 성공.");
				window.location.reload();
			} else {
				alert(msg+" 실패.\n ※ 로그를 확인해주세요."+"Reason > H : "+result);
				window.location.reload();
			}
		}
	});
}

//모달 초기화
function modalClear(){
	$('#admPswdChk').val("");
	$('#modalAdmKeyIndex').val("");
	
	$(".madalSub").hide();
	$('#modalAdmKeyIndex').hide();
	$(".admPswdChkModalWarnText").hide();
}