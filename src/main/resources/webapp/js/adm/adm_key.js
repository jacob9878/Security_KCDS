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
	
	//전체 키내보내기 버튼
	$("#admKeyExportBtn").unbind("click").bind("click",function(){
		modalClear();
		
		$('#modalAdmKeyCommand').val("export");
		$('#modalAdmKeyMsg').val("전체 키내보내기");
		$('.admPswdChkModalText').text("전체 키내보내기를 위해 Password를 입력해주세요.");
		
		$('#admKeyPswdModal').modal('show');
	});
	
	//전체 키가져오기 버튼
	$("#admKeyImportBtn").unbind("click").bind("click",function(){
		modalClear();
		
		$('#modalAdmKeyCommand').val("import");
		$('#modalAdmKeyMsg').val("전체 키가져오기");
		$('.admPswdChkModalText').text("전체 키가져오기를 위해 Password를 입력해주세요.");
		
		$('#admKeyPswdModal').modal('show');
	});
	
	//USB 키수령
	$("#admKeyIssueBtn").unbind("click").bind("click",function(){
		modalClear();
		$(".madalSub").show();
		$('#modalAdmKeyIndex').show();
		
		$('#modalAdmKeyCommand').val("issue");
		$('#modalAdmKeyMsg').val("보안저장매체 키수령");
		$('.admPswdChkModalText').text("보안저장매체 키수령을 위해 Password를 입력해주세요.");
		
		$('#admKeyPswdModal').modal('show');
	});
	
	//키생성
	$("#admKeyGenerateBtn").unbind("click").bind("click",function(){
		var dataObj = {
			command: "generate",
			msg: "키 생성"
		}
		
		$.ajax({
			url: "/admKeyConn",
			contentType: "application/json",
			type: "POST",
			dataType: "json",
			data: JSON.stringify(dataObj),
			async : false,
			error: function(e){
				if (e.responseText !="") {
					alert("admKeyConn Error : "+e.responseText);
				}
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result,
					outResult = myJObject.outResult;
				
				if ( result == "ok" ){
					alert("키 생성 성공.");
					window.location.reload();
				} else {
					alert("키 생성 실패.\n ※ 로그를 확인해주세요."+"Reason > H : "+result);
					window.location.reload();
				}
			}
		});
	});
	
	$("#admPswdChkModalBtn").unbind("click").bind("click",function(){
		event.stopPropagation();
	    event.preventDefault();
		
		var pswd = $("#admPswdChk").val(),
			command = $("#modalAdmKeyCommand").val(),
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
			command: command,
			index: Number(index),
			msg: msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:"Password" }
		 ];
		
		//필수 값 체크 - usb key발급
		var objArr2 = [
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
		
		if(command == "issue"){
			retObj = validChk(objArr2);
		} else {
			retObj = validChk(objArr);
		}
		
		//유효성 검사
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".admPswdChkModalWarnText").show();
			$(".admPswdChkModalWarnText > span").text(retObj.msg);
			
			vaildChk = 0;
			return;
	    }
	    
	    if(command != "issue"){
			$('.admPswdChkModalWarnText').hide();
			$('.modal-footer').hide();
			$('.close').hide();
			$('#admPswdChk').attr('disabled', true);
			$(".keyProgressDiv").show();
		}
		
		setTimeout(function(){
			$(".keyProgressDiv").show();
			
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/admKeyConn",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				async : false,
				error: function(e){
					alert("admKeyConn err : "+e.responseText);
					window.location.reload();
				},
				success: function(responseData) {
					$(".keyProgressDiv").hide();
					
					var myJObject = eval(responseData);
					var result = myJObject.result;
					
					if ( result == "ok" ){
						alert(msg+" 성공.");
						window.location.reload();
					} else {
						alert(msg+" 실패.\n ※ 로그를 확인해주세요."+"Reason > H : "+result);
						window.location.reload();
					}
				}
			});
		}, 1);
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

/*function enterKeyEvent(key) {
	if (window.event.keyCode == 13) {
		if (key == "pswd") {
			admPswdChkModalBtn();
		}
	}
}*/

//모달 초기화
function modalClear(){
	$('#admPswdChk').val("");
	$('#modalAdmKeyIndex').val("");
	
	$(".madalSub").hide();
	$('#modalAdmKeyIndex').hide();
	
	$('.admPswdChkModalWarnText').hide();
	
	$(".keyProgressDiv").hide();
	$("#ProgressBar").hide();
	$("#Progress").hide();
	$('.modal-footer').show();
	$('.close').show();
	$('#admPswdChk').attr('disabled', false);
}