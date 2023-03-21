$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	//뒤로가기 막기
	history.pushState(null, null, location.href);
	window.addEventListener('popstate', function (event) {
		return false;
	});
	
	function submitAction( ) {
		var url = "/loginChk";
		var formdata = $(this).serializeArray();
		var data = {};
		formdata.some(function(obj){  
		    data[obj.name] = obj.value;
		});
		var objArr = [
			{ value : data.id,	text:"ID"},
			{ value : data.pswd,text:"PASSWORD"}
		 ];
		var retObj =  nullChk(objArr);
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