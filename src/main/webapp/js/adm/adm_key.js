//0: 등록, 1: 수정
var mode = 0;

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	 
	 // 이벤트 리스너 추가
    $('.selectRestoreDiv input[type="checkbox"]').change(function() {
        // 현재 선택된 체크박스를 제외한 다른 모든 체크박스의 체크를 해제
        $('input[type="checkbox"]').not(this).prop('checked', false);
    });
	 
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("admKeyForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//전체 키내보내기 버튼
	$("#admKeyExportBtn").unbind("click").bind("click",function(){
		$('input:checkbox[name=selectCds]').prop("checked", false);
		modalClear();
		
		// 싱글 모드 인지 페어모드인지 체크
		if($('#pairUseYn').val() == 1){
			$('.selectRestoreDiv').show();
		}else{
			$('.selectRestoreDiv').hide();
		}
		
		$('#modalAdmKeyCommand').val("export");
		$('#modalAdmKeyMsg').val(msgs.TX033 + msgs.TX199);
		$('.admPswdChkModalText').text(msgs.DI055);
		
		$('#admKeyPswdModal').modal('show');
	});
	
	//전체 키가져오기 버튼
	$("#admKeyImportBtn").unbind("click").bind("click",function(){
		$('input:checkbox[name=selectCds]').prop("checked", false);
		modalClear();
		// 싱글 모드 인지 페어모드인지 체크
		if($('#pairUseYn').val() == 1){
			$('.selectRestoreDiv').show();
		}else{
			$('.selectRestoreDiv').hide();
		}
		
		$('#modalAdmKeyCommand').val("import");
		$('#modalAdmKeyMsg').val(msgs.TX033 + msgs.TX198);
		$('.admPswdChkModalText').text("전체 키가져오기를 위해 Password를 입력해주세요.");
		
		$('#admKeyPswdModal').modal('show');
	});
	
	//USB 키수령
	$("#admKeyIssueBtn").unbind("click").bind("click",function(){
		$('input:checkbox[name=selectCds]').prop("checked", false);
		modalClear();
		
		// 싱글 모드 인지 페어모드인지 체크
		if($('#pairUseYn').val() == 1){
			$('.selectRestoreDiv').show();
		}else{
			$('.selectRestoreDiv').hide();
		}
		
		$(".madalSub").show();
		$('#modalAdmKeyIndex').show();
		
		$('#modalAdmKeyCommand').val("issue");
		$('#modalAdmKeyMsg').val(msgs.TX200);
		$('.admPswdChkModalText').text("보안저장매체 키수령을 위해 Password를 입력해주세요.");
		
		$('#admKeyPswdModal').modal('show');
	});
	
	//키 생성 확인 버튼 클릭
	$("#admKeyWanOk").click(function(){
		
		if($('input:checkbox[name=selectCds]:checked').length > 0){
			var chkValue = null;
			if($('input[id="selectCheckCdsH"]').is(":checked")) {
				chkValue = $('input:checkbox[id="selectCheckCdsH"]').val();
			}
			else if($('input[id="selectCheckCdsN"]').is(":checked")) {
				chkValue = $('input:checkbox[id="selectCheckCdsN"]').val();
			}
			else{
				server = "1";
			}
		
			console.log("server : "+ chkValue);
			var dataObj = {
				server: chkValue,
				command: "generate",
				msg: msgs.TX201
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
						alert(msgs.TX201+ msgs.TX004);
						window.location.reload();
					} else {
						alert("키 생성 실패.\n ※ 로그를 확인해주세요."+"Reason > H : "+result);
						window.location.reload();
					}
				}
			});
		} else {
			var dataObj = {
				server: "1",
				command: "generate",
				msg: msgs.TX201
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
						alert(msgs.TX201+ msgs.TX004);
						window.location.reload();
					} else {
						alert("키 생성 실패.\n ※ 로그를 확인해주세요."+"Reason > H : "+result);
						window.location.reload();
					}
				}
			});
		}
	}),
	
	//키생성
	$("#admKeyGenerateBtn").click(function(){
		$('input:checkbox[name=selectCds]').prop("checked", false);
		// 싱글 모드 인지 페어모드인지 체크
		if($('#pairUseYn').val() == 1){
			$('.selectRestoreDiv').show();
		}else{
			$('.selectRestoreDiv').hide();
		}
		$("#admKeyWarnModal").modal("show");
	}),
	
	$("#admKeyPswdModalBtn").click(function(){
		if($('input:checkbox[name=selectCds]:checked').length > 0){
			var chkValue = null;
			if($('input[id="selectCheckCdsH"]').is(":checked")) {
				chkValue = $('input:checkbox[id="selectCheckCdsH"]').val();
			}
			else if($('input[id="selectCheckCdsN"]').is(":checked")) {
				chkValue = $('input:checkbox[id="selectCheckCdsN"]').val();
			}
			else{
				chkValue =1;
			}
			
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
				server: chkValue,
				pswd: encPswd,
				command: command,
				index: Number(index),
				msg: msg
			}
			
			//필수 값 체크
			var objArr = [
				{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002}
			 ];
			
			//필수 값 체크 - usb key발급
			var objArr2 = [
				{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002},
				{ key : "USBKEYIDX_PATTERN", value : index, min:1, max:2, text:msgs.TX203}
				];
			
			var retObj = nullChk(objArr);
			if (!retObj.ret){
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
							alert(msg+msgs.TX004);
						} else {
							alert(msg+" 실패.\n ※ 로그를 확인해주세요."+"Reason > H : "+result);
						}
						$("#admKeyPswdModal").modal("hide");
						search();
					}
				});
			}, 1);
			
		
		}else{
		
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
				server : "1",
				pswd: encPswd,
				command: command,
				index: Number(index),
				msg: msg
			}
			
			//필수 값 체크
			var objArr = [
				{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002}
			 ];
			
			//필수 값 체크 - usb key발급
			var objArr2 = [
				{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002},
				{ key : "USBKEYIDX_PATTERN", value : index, min:1, max:2, text:msgs.TX203}
				];
			
			var retObj = nullChk(objArr);
			if (!retObj.ret){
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
							alert(msg+msgs.TX004);
						} else {
							alert(msg+" 실패.\n ※ 로그를 확인해주세요."+"Reason > H : "+result);
						}
						$("#admKeyPswdModal").modal("hide");
						search();
					}
				});
			}, 1);
		}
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