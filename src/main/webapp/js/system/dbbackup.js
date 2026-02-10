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
		
		var form = document.getElementById("DbBackupForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$(".colorTd").parent().css("background-color", "#E7E2DD");
	
	//db 백업 버튼
	$("#DbBackupBtn").unbind("click").bind("click",function(){
		modalClear();
	
		$('#modalDbBackupMsg').val(msgs.TX271);
		$('#dbBackupPswdModal').modal('show');
	});
	
	//Password Fail Count 초기화 
	$("#DbBackupRestoreBtn").click(function(){
		$('#DbBackupRestoreModal').modal('show');
	});
	
	// db 백업
	$("#dbBackupPswdModalBtn").click(function(){
		    var chkValue = $('input:radio[name="selectServerType"]:checked').val();
			
			if (!chkValue) {
		        alert(msgs.TX267+msgs.AL009); 
		        return;
		    }

			
			var pswd = $("#dbBackupPswdChk").val(),
				msg = $("#modalDbBackupMsg").text();
			
			//패스워드 최대 길이
			var pswdLen = $("#modalPswdLen").val();
			
			var dataObj = {
				server_type: chkValue,
				pswd: pswd,
				msg: msg
			}
			
			//필수 값 체크
			var objArr = [
				{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002}
			 ];
			
			var retObj = nullChk(objArr);
			if (!retObj.ret){
				$(".dbBackupChkModalWarnText").show();
				$(".dbBackupChkModalWarnText > span").text(retObj.msg);
				
				return;
			}
					
			//유효성 검사
			if (!retObj.ret){
				$(".dbBackupChkModalWarnText").show();
				$(".dbBackupChkModalWarnText > span").text(retObj.msg);
				
				vaildChk = 0;
				return;
		    }		
			
			setTimeout(function(){
				$(".keyProgressDiv").show();
				
				$.ajax({
					contentType: "application/json; charset=utf-8",
					url: "/dbBackupProcess",
					type: "POST",
					cache: false,
					dataType: "json",
					data: JSON.stringify(dataObj),
					async : false,
					error: function(e){
						alert("dbBackupProcess err : "+e.responseText);
						window.location.reload();
					},
					success: function(responseData) {
						$(".keyProgressDiv").hide();
						
						var myJObject = eval(responseData);
						var result = myJObject.result;
						
						if ( result == "success" ){
							alert(msg+msgs.TX004);
							window.location.reload();
						} else {
							alert(result+ " : "+myJObject.msg);
							return;
						}
						$("#dbBackupPswdModal").modal("hide");
						search();
					}
				});
			}, 1);
			
		
		});
	
	// db 복구 버튼 클릭
	$("#DbRestoreBtn").click(function(){
		var idx = $(":input:radio[name=selectDbBackupNo]:checked").val();
		
		if(!idx) {
			$(".modalWarnMsg").text(msgs.DI116);
			$(".modalWarnSubMsg").text("* "+ msgs.DI117);
			
			$('#warnModal').modal('show');	
			
		}else{
			$(".modalWarnText").hide();
			$("#DbBackupRestoreModal").modal('show');
		}
	});
	
	$("#dbRestorePswdModalBtn").click(function(){
		var idx = $(":input:radio[name=selectDbBackupNo]:checked").val(),
		msg = msgs.TX274,
		pswd = $("#dbRestorePswdChk").val();
		console.log(pswd);
	
		var dataObj = {
				idx: idx,
				msg: msg,
				pswd: pswd
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/dbRestoreProcess",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("dataRestore err : "+e.responseText);
				alert(msgs.TX274+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(msgs.TX274+msgs.AL001);
			   		window.location.reload();
			   	} else {
			   		// 서버가 준 메시지가 있으면 그걸 우선 표시
			        var serverMsg = responseData.msg;
			        if (serverMsg && serverMsg.length > 0) {
			            alert(serverMsg);
			        } else {
			            alert(msgs.TX274 + msgs.AL002);
			        }
			   	}
			}
		});
	});
});

function search() {
	var form = document.getElementById("dbBackupForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("dbBackupForm");
	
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

//Data 복구 비밀번호
function modalRestorePswdBtn(){
	modalClear();
	$("#dbRestorePswdModal").modal('show');

}

//모달 초기화
function modalClear(){
	$('#dbBackupPswdChk').val("");
	
	$(".madalSub").hide();
	
	$('.dbBackupChkModalWarnText').hide();
	
	$(".keyProgressDiv").hide();
	$('.modal-footer').show();
	$('.close').show();
	$('#dbBackupPswdChk').attr('disabled', false);
	$('input[name="selectServerType"]').prop('checked', false);
}