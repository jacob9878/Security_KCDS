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
		
		var form = document.getElementById("admPolicyForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//수정 버튼
	$("#admPolicyModifyBtn").click(function(){
		//필수 값 체크
		var admPolicyKey = $(":input:radio[name=selectAdmPolicyKey]:checked").val();
		
		var dataObj = {
				pkey: admPolicyKey
		}
		
		if(!admPolicyKey){
			$('#admPolicyWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/admPolicyModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("admPolicyModifyView err : "+e.responseText);
				},
				success: function(data){
					$('#modalAdmPolicyKey').val(data[0].pkey);
					$('#modalAdmPolicyKeyNote').val(data[0].pkey_note);
					$('#valueFilter').val(data[0].filter);
					
					
					if(data[0].pkey == "default_pswd" || data[0].pkey == "mail_pswd"){
						$('.hidden_pswd').val(data[0].value);
						$('#modalAdmPolicyValue').val("*****************");
						$('#modalAdmPolicyValue').prop("type", "password");
					
					} else if(data[0].pkey == "mail_user"){
						$('#modalAdmPolicyValue').val(data[0].mail_user);
						$('#modalAdmPolicyValue').prop("type", "text");
					} else{
						$('#modalAdmPolicyValue').val(data[0].value);
						$('#modalAdmPolicyValue').prop("type", "text");
					}
					
					if(data[0].use_yn != 0) {
						$('#modalAdmPolicyUse').prop("checked", true);
					} else {
						$('#modalAdmPolicyUse').prop("checked", false);
					}

					$('#modalAdmPolicyNote').val(data[0].note);
					
					$('#modalAdmPolicyPswdLen').val(data[0].pswd_len);
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$('#admPolicyModal').modal('show');
				}
			});
		}
	});
});

function search() {
	var form = document.getElementById("admPolicyForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("admPolicyForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

//수정 모달
function modalRegistBtn(){
	var pkey = $("#modalAdmPolicyKey").val(),
		pkey_note = $("#modalAdmPolicyKeyNote").val(),
		filter = $('#valueFilter').val(),
		use_yn = 1,//($("input:checkbox[name=modalAdmPolicyUse]").is(":checked") == true) ? 1 : 2,
		note = $("#modalAdmPolicyNote").val(),
		useyn_text = (use_yn == 2) ? "미사용" : "사용";
		value = "",
		value_chk = 0;
		
	//패스워드 최대 길이
	var pswdLen = $("#modalAdmPolicyPswdLen").val();
	
	if(pkey == "log_cycle_type" || pkey == "log_cycle_num") {
		value = $("#modalAdmPolicyValue").val();
		value_chk = 2;
	} else {
		value = $("#modalAdmPolicyValue").val();
		value_chk = 0;
	}

	var value_msg = (pkey == "default_pswd" || pkey == "mail_pswd") ? "*****************" : value;
	var	msg = "관리자 정책 관리 수정 : Key = "+pkey+", Key 설명 = "+pkey_note+", Value = "+value_msg+", 사용여부 = "+useyn_text+", 설명 = "+note;
		
	var objArr = [
		{ key : "TEXT_PATTERN", value : pkey_note, min:1, max:32, text:"Key 설명" },
		{ key: filter, value : value, range:true, min:1, max:256, text:"Value" }
	 ];
	
	if((pkey == "default_pswd" || pkey == "mail_pswd") && $("#modalAdmPolicyValue").val() == "*****************"){
		value = $(".hidden_pswd").val();
		objArr[1].key = "";
		value_chk = 0;
	} 
	else if(pkey == "default_pswd") {
		value = CryptoJS.SHA512($("#modalAdmPolicyValue").val()).toString();
		
		var id = $(".hidden-xs").text(), 
			pswd = $("#modalAdmPolicyValue").val();
		
		var key = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^*+=-])(?=.*[0-9])/;
		
		//Password 길이 체크
		if(pswd.length < 9 || pswd.length > pswdLen) {
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("Password는 9~"+pswdLen+"자를 사용하세요.");
			
			vaildChk = 0;
			return;
		}
		
		//Password 형식 체크
		var pattern = eval(key);
		if (!pattern.test(pswd)){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("Password에 영문대/소문자,숫자,특수문자를 사용하세요.");
			
			vaildChk = 0;
			return;
	    }
		
		//Password ID 포함여부 체크
		if (pswd.search(id) > -1 ){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("Password에 ID가 포함되어 있습니다.");
			
			vaildChk = 0;
			return ;
		}
		
		//Password 키보드 연속문자 포함여부 체크
		if(!vaildKeyBoard(pswd)) {
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("Password에 연속되는 문자가 포함되어 있습니다.");
			
			vaildChk = 0;
			return ;
		}
		
		if(/(\w)\1\1\1/.test(pswd)){
			event.stopPropagation();
	        event.preventDefault();
	        
	        $(".modalWarnText").show();
			$(".modalWarnText > span").text("Password에 동일문자는 4회 이상 반복이 불가능합니다.");
			
			vaildChk = 0;
			return ;
		}
		
		value_chk = 1; //패스워드 일 경우
	} else if(pkey == "mail_pswd") {
		var mailUser = $(".mailUser").text(),
			idArr = mailUser.split("@");
			
		var id = idArr[0], 
			pswd = $("#modalAdmPolicyValue").val();
			
		//Password 길이 체크
		if(pswd.length < 6) {
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("Password는 6자 이상을 사용하세요.");
			
			vaildChk = 0;
			return;
		}
			
		//ID 없을 시 예외처리
        if(id != ""){
            //Password ID 포함여부 체크
            if (pswd.search(id) > -1 ){
                event.stopPropagation();
                event.preventDefault();
                
                $(".modalWarnText").show();
                $(".modalWarnText > span").text("Password에 메일 서버 ID가 포함되어 있습니다.");
                
                vaildChk = 0;
                return ;
            }
		}
		
		//RSA 암호화 생성
		var rsa = new RSAKey();
		rsa.setPublic($("#RSAModulus").val(), $("#RSAExponent").val());
		
		if($("#modalAdmPolicyValue").val() == "*****************") {
			value = rsa.encrypt($(".hidden_pswd").val());
		} else {
			value = rsa.encrypt($("#modalAdmPolicyValue").val());
		}
		
		value_chk = 3; //이메일 패스워드 일 경우
	}
	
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
		url: "/admPolicyModify",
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
		   		alert("수정에 성공하였습니다.");
		   		window.location.reload();
		   	} else {
		   		alert("수정에 실패하였습니다.");
		   	}
		}
	});
}