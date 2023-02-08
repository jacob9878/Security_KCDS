$(function() {
	function submitAction(){
		var csrfToken = $("meta[name='_csrf']").attr("content");
		$.ajaxPrefilter(function(options, originalOptions, jqXHR){
			if (options['type'].toLowerCase() === "post") {
				jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
			}
		});
		
		var formdata = $(this).serializeArray();
		var data = {};
		formdata.some(function(obj){
		    data[obj.name] = obj.value;
		});
		
		var pswdLen = $("#modalPswdLen").val();
		
		var objArr = [
						{ key : "PASSWORD_PATTERN", value : data.pswd, min:9, max:pswdLen, text:msgs.TX002 },
						{ key : "PASSWORD_PATTERN", value : data.pswd2, min:9, max:pswdLen, text:msgs.TX003}
					 ];
		
		//null 체크
		var retObj =  nullChk(objArr);
		if ( !retObj.ret ){
			$(".login_err").text(retObj.msg);
			return false;
		}
		//동일여부 체크
		if ( !sameValidChk(data.pswd,data.pswd2) ){
			$(".login_err").text(getMsg(msgs.RG003, [msgs.TX002, msgs.TX003]));
			return false;
		}
		
		//Password ID 포함여부 체크
		if ( data.pswd.search(data.id) > -1 && data.id !="" ){
			$(".login_err").text(getMsg(msgs.RG004, [msgs.TX002, msgs.TX001]));
			return false;
		}
		
		//Password 키보드 연속문자 포함여부 체크
		if(!vaildKeyBoard(data.pswd)) {
			$(".login_err").text("Password에 연속되는 문자가 포함되어 있습니다.");
			return false;
		}
		
		//유효성 체크
		retObj =  validChk(objArr);
		if ( !retObj.ret ){
			$(".login_err").text(retObj.msg);
			return false;
		}
		
		//Password 암호화하여 전송
		var encPswd = CryptoJS.SHA512(data.pswd);
		data.pswd=(data.pswd=="")?"":encPswd.toString();
		$("#userPwd").val(data.pswd);
	};
	
	
	$('form').bind('submit', submitAction);
});

function vaildKeyBoard(pswd) {
	var returnCode = true;
	var val_con = "~!@#$%^&*()_+`1234567890-=QWERTYUIOP{}ASDFGHJKL:\"ZXCVBNM<>?qwertyuiop[]asdfghjkl;'zxcvbnm,./";
	
	var pwArr = new Array();
	pwArr.push(val_con);
	pwArr.push(reverselt(val_con));
	
	var checkItem = "";
	
	for (var i=0; i<pswd.length-3; i++) {
		checkItem = pswd.charAt(i)+""+pswd.charAt(i+1)+""+pswd.charAt(i+2)+"";
		
		for(var j=0; j<pwArr.length; j++) {
			if(pwArr[j].indexOf(checkItem) != -1 ) {
				returnCode = false;
			}
		}
	}
	
	return returnCode;
}

//비밀번호 동일문자 체크 (3회까지)
function samePswdChk(pswd) {
	var returnCode = false;
	var cnt = 0;
	
	for(var i=0; i<pswd.length-1; i++) {
		if(pswd.charAt(i) == pswd.charAt(i+1)) {
			cnt = cnt+1;
		}
	}
	
	if(cnt > 2) {
		returnCode = true;
	}
	
	return returnCode;
}