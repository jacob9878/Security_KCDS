//0: 등록, 1: 수정
var mode = 0;
//ID 중복체크 여부
var idChkValue = false;
//유효성 체크
var vaildChk = 1;
//패스워드 최대 길이
var pswdLen = 0;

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
		
		var form = document.getElementById("admForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$('[data-toggle="tooltip"]').tooltip();
	
	//등록 버튼
	$("#admZtCdsRegistBtn").click(function(){
		modalClear();
		idChkValue = false;
		$('#admZtCdsModal').modal('show');
	});

	//수정 버튼
	$("#admZtCdsModifyBtn").click(function(){
		modalClear();
		
		//필수 값 체크
		var admZtCdsIdx = $(":input:radio[name=selectAdmZtCdsIdx]:checked").val();
		
		if(!admZtCdsIdx){
			$(".modalWarnSubMsg").text("* 관리자 수정 시 관리자가 선택되어야 합니다.");
			$('#admWarnModal').modal('show');
		} else {
			idChkValue = true;
			$('#admPswdChk').val("");
			$(".admPswdChkModalWarnText").hide();
			$(".admPswdChkModalWarnText > span").text("");
			$('#admPswdChkModal').modal('show');
		}
	});

	//삭제 버튼
	$("#admZtCdsDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectAdmZtCdsIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* 단말 사용자 삭제 시 단말 사용자가 선택되어야 합니다.");
			$('#admWarnModal').modal('show');
		} else {
			$('#admDelModal').modal('show');
		}
	});
	
	//중복확인 버튼
	$("#modalIdCheckBtn").click(function(){
		var user_id = $("#modalAdmZtCdsUserId").val();
		
		var dataObj = {
				user_id: user_id
		}
		
		if (user_id != ""){
			$.ajax({
				url: "/admZtCdsIdChk",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("admZtCdsIdChk err : "+e.responseText);
				},
				success: function(data){
					if(data > 0) {
						//중복된 ID 존재
						$(".modalWarnText").hide();
						$(".modalIdChkText").show();
						$(".modalIdChkText").text("이미 사용 중인 ID입니다.");
						
						idChkValue = false;
					} else {
						
						var retObj = regxChk("ID_PATTERN", user_id, true);
						//사용 가능한 ID 입력 값 체크
						if ( !retObj.ret ){
							$(".modalWarnText").show();
							$(".modalWarnText > span").text("ID의 입력값이 유효하지 않습니다.");
							$(".modalIdChkText").show();
							$(".modalIdChkText").text("사용 불가능한 ID입니다.");
				        } else {
				        	$(".modalWarnText").hide();
							$(".modalIdChkText").show();
							$(".modalIdChkText").css("color", "green");
							$(".modalIdChkText").text("사용 가능한 ID입니다.");
							
							idChkValue = true;
				        }
					}
				}
			});
		} else {
			$(".modalIdChkText").hide();
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("ID를 입력하세요.");
		}
	});
	
	//QR코드 생성버튼
	$("#modalQrBtn").click(function(){
		
		if ( idChkValue ){
			var dataObj = {
					user_id: $("#modalAdmZtCdsUserId").val()
			}
			$.ajax({
				url: "/admZtCdsMakeQR",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("admZtCdsMakeQR err : "+e.responseText);
					$(".modalWarnText").show();
					$(".modalWarnText > span").text("QR 생성에 실패하였습니다.");
				},
				success: function(data){
					console.log(data);
					if ( data.result == "success" ){
						
						$("#modalAdmZtCdsOtpKey").val(data.key);
						$("#modalAdmZtCdsQrCode").val(data.imgData);
						$("#modalQrCode").attr("src", "data:image/png;base64,"+data.imgData);
						$("#modalOtpCode").text(data.key);
						$(".modal-admZtCds-body-img").css("display","block");
						$(".modal-footer").css("display","none");
						$(".modal-admZtCds-body").css("display","none");	
					}
					else{
						$(".modalWarnText").show();
						$(".modalWarnText > span").text("QR 생성에 실패하였습니다.");
					}
					
				}
			});
		}
		else{
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("ID 중복 확인을 해주세요.");
		}
		
	});
	
	//QR코드 이미지 닫기버튼
	$("#modalImgCloseBtn").click(function(){
		$(".modal-admZtCds-body-img").css("display","none");
		$(".modal-footer").css("display","block");
		$(".modal-admZtCds-body").css("display","block");
	});
	
	//ID 변경 시 중복확인 flag 초기화
	$("#modalAdmZtCdsUserId").change(function(){
		$(".modalIdChkText").hide();
		idChkValue = false;
	});
	
	$(".showQrCode").click(function(){
		var qrData = $(this).parents().children().eq(1).val();
		var qrKey = $(this).parents().children().eq(2).val();
		$("#modalShowQrCode").attr("src", "data:image/png;base64,"+qrData);
		$("#modalShowOtpCode").text(qrKey);
		
		$("#admZtCdsQRModal").modal('show');
	});
});

function search() {
	var form = document.getElementById("admZtCdsForm");
	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("admZtCdsForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("admForm");
	
	form.action = "/admExcel";
	
	form.submit();

	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var idx = $("#modalAdmZtCdsIdx").val(),
		user_id = $("#modalAdmZtCdsUserId").val(),
		pswd = $("#modalAdmZtCdsPswd").val(),
		pswd_chk = $("#modalAdmZtCdsPswdChk").val(),
		machin_id = $("#modalAdmZtCdsMasineID").val(),
		user_name = $("#modalAdmZtCdsUserName").val(),
		otp_key = $("#modalAdmZtCdsOtpKey").val(),
		otp_qr = $("#modalAdmZtCdsQrCode").val();
	
	//비밀번호 암호화
	var encPswd = (pswd!="" ? CryptoJS.SHA256(pswd) : pswd);
	var mode_text = (mode < 1) ? "등록" : "수정";
	var msg = "단말 사용자 관리 "+mode_text+" : ID = "+user_id+", 성명 = "+user_name+", 머신 ID = "+machin_id;
	
	pswdLen = $("#modalPswdLen").val();
	
	var dataObj = {
			idx: Number(idx),
			user_id: user_id,
			pswd: encPswd.toString(),
			user_name: user_name,
			machin_id : machin_id,
			otp_key: otp_key,
			otp_qr: otp_qr,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "ID_PATTERN", value : user_id, min:4, max:32, text:msgs.TX001 },
		{ key : "TEXT_PATTERN", value : machin_id, min:2, max:36, text:"머신 ID" },
		{ key : "NAME_PATTERN", value : user_name, required:false, min:2, max:32, text:"성명" },
		{ key : "TEXT_PATTERN", value : otp_key, min:2, max:32, text:"Qr코드" }
	 ];
	//등록
	if(mode < 1) {
		//필수 값 체크
		objArr.push({ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002 });
		objArr.push({ key : "PASSWORD01_PATTERN", value : pswd_chk, min:9, max:pswdLen, text:msgs.TX003 });
		
		admVaild(objArr, user_id, pswd, pswd_chk, pswdLen);
		
		if(vaildChk > 0){
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/admZtCdsRegist",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("regist err : "+e.responseText);
					alert("등록에 실패하였습니다.");
				},
				success: function(responseData) {
					var myJObject = eval(responseData);
				    var result = myJObject.result;
				    
				   	if(result == "success"){
				   		alert("등록에 성공하였습니다.");
				   		$("#admZtCdsModal").modal('hide');
				   		search();
				   	} else {
				   		alert("등록에 실패하였습니다.");
				   		$("#admZtCdsModal").modal('hide');
				   	}
				}
			});
		}
	} else { //수정
		if ( pswd !="" ){ //비밀번호가 있는 경우 유효성 처리
			objArr.push({ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002 });
			objArr.push({ key : "PASSWORD01_PATTERN", value : pswd_chk, min:9, max:pswdLen, text:msgs.TX003 });
			admVaild(objArr, user_id, pswd, pswd_chk, pswdLen);
		}
		else{
			var retObj = nullChk(objArr);
			if (!retObj.ret){
				$(".modalWarnText").show();
				$(".modalWarnText > span").text(retObj.msg);
				return;
			}
			
			//유효성 검사
			retObj = validChk(objArr);
			if (!retObj.ret){
				$(".modalWarnText").show();
				$(".modalWarnText > span").text(retObj.msg);
				return;
		    }
		}
		
		if(vaildChk > 0){
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/admZtCdsModify",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("regist err : "+e.responseText);
					alert("수정에 실패하였습니다.");
				},
				success: function(data) {
					if( data.result == "success"){
				   		alert("수정에 성공하였습니다.");
				   		$("#admZtCdsModal").modal('hide');
				   		search();
				   	}else if ( data.result == "-2"){
						alert("이전에 사용하신 PASSWORD(은/는) 사용이 불가합니다.");
					}
					else{
						alert("수정에 실패하였습니다.");
				   		$("#admZtCdsModal").modal('hide');
					}
				}
			});
		}
	}
}

//삭제 모달
function modalDeleteBtn(){
	var idx = $(":input:radio[name=selectAdmZtCdsIdx]:checked").val(),
		id = $(":input:radio[name=selectAdmZtCdsIdx]:checked").parent().parent().children().eq(2).text(),
		msg = "단말사용자 삭제 : ID = "+id;
	
	var dataObj = {
			idx: Number(idx),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/admZtCdsDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert("삭제에 실패하였습니다.");
		},
		success: function(data) {
		   	if(data.result == "success"){
		   		alert("삭제에 성공하였습니다.");
		   		search();
		   	} else {
		   		alert("삭제에 실패하였습니다.");
		   	}
		}
	});
}

function admVaild(objArr, id, pswd, pswd_chk, pswdLen){
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		vaildChk = 0;
		return;
	}
	
	//ID 중복 확인 체크
	if( !idChkValue && mode < 1) {
        $(".modalWarnText").show();
		$(".modalWarnText > span").text("ID 중복 확인을 해주세요.");
		
		vaildChk = 0;
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		vaildChk = 0;
		return;
    }
	
	//Password 일치 여부 체크
	if(pswd != pswd_chk) {
		$(".modalWarnText").show();
		$(".modalWarnText > span").text("Password가 일치하지 않습니다.");
		
		vaildChk = 0;
		return;
	} else {
		//Password 유효성 검사
		$(".modalWarnText").hide();
		//Password 길이 체크
		if(pswd.length < 9 || pswd.length > pswdLen) {
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("Password는 9~"+pswdLen+"자를 사용하세요.");
			
			vaildChk = 0;
			return;
		}
		
		//Password ID 포함여부 체크
		if (pswd.search(id) > -1 ){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("Password에 ID가 포함되어 있습니다.");
			
			vaildChk = 0;
			return ;
		}
		
		//Password 키보드 연속문자 포함여부 체크
		if(!vaildKeyBoard(pswd)) {
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("Password에 연속되는 문자가 포함되어 있습니다.");
			
			vaildChk = 0;
			return ;
		}
	}
	
	vaildChk = 1;
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text("단말 사용자 등록");
	$("#modalRegistBtn").text("등록");
	
	$('#modalAdmZtCdsUserId').val("");
	$('#modalAdmZtCdsPswd').val("");
	$('#modalAdmZtCdsPswdChk').val("");
	$('#modalAdmZtCdsMasineID').val("");
	$('#modalAdmZtCdsUserName').val("");
	$('#modalAdmZtCdsOtpKey').val("");
	$('#modalAdmZtCdsQrCode').val("");
	$('#modalAdmZtCdsIdx').val("");
	
	$('.modalIdChkText').hide();
	$('.modalIdChkText').val("");
	$('.modalWarnText').hide();
	$('.modalWarnText').val("");
	
	$('#modalAdmZtCdsUserId').attr('disabled', false);
	$('.modalChkBtn').attr('disabled', false);
	$(".modal-admZtCds-body-img").css("display","none");
	$(".modal-footer").css("display","block");
	$(".modal-admZtCds-body").css("display","block");
}

//수정시 비밀번호 확인
function admPswdChkModalBtn(){
	var id = $(".hidden-xs").text(),
		pswd = $("#admPswdChk").val();
	
	//비밀번호 암호화
	var encPswd = CryptoJS.SHA512(pswd);
	
	var dataObj = {
		id: id,
		pswd: encPswd.toString()
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:100, text:"Password" }
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
	    event.preventDefault();
		
		$(".admPswdChkModalWarnText").show();
		$(".admPswdChkModalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/admPswdChk",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("admPswdChk err : "+e.responseText);
			alert("Password가 일치하지 않습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
				var idx = $(":input:radio[name=selectAdmZtCdsIdx]:checked").val();
				var dataObj = {
						idx: Number(idx)
				}
		   		
		   		$.ajax({
					url: "/admZtCdsModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("admZtCdsModifyView err : "+e.responseText);
					},
					success: function(data){
						mode = 1;
						
						$(".modal-title").text("단말 사용자 수정");
						$("#modalRegistBtn").text("수정");
						
						$("#modalAdmZtCdsUserId").val(data[0].user_id);
						$('#modalAdmZtCdsUserId').attr('disabled', true);
						$('#modalIdCheckBtn').attr('disabled', true);
						$("#modalAdmZtCdsMasineID").val(data[0].machin_id);
						$("#modalAdmZtCdsUserName").val(data[0].user_name);
						$("#modalAdmZtCdsOtpKey").val(data[0].otp_key);
						$("#modalAdmZtCdsQrCode").val(data[0].otp_qr);
						$("#modalAdmZtCdsIdx").val(idx);
						
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#admZtCdsModal').modal('show');
					}
				});
		   	} else {
		   		alert("Password가 일치하지 않습니다.");
		   	}
		}
	});
	
	$('#admPswdChkModal').modal('hide');
}