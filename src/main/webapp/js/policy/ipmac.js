//0: 등록, 1: 수정
var mode = 0;

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	
	var errCode = $("#errCode").val();
	
	if(errCode == 500){
		$(".modalWarnMsg").text("범용보안통제서버 Database의 상태를 확인하세요.");
		$(".modalWarnSubMsg").text("* Database와 연결이 실패하였습니다.");
		$('#ipmacWarnModal').modal('show');
	}
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("ipmacForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$(".colorTd").parent().css("background-color", "#E7E2DD");
	
	//등록 버튼
	$("#ipmacRegistBtn").click(function(){
		modalClear();
		
		$('#ipmacModal').modal('show');
	});

	//수정 버튼
	$("#ipmacModifyBtn").click(function(){
		var ipmacIdx = $(":input:radio[name=selectIpmacIdx]:checked").val();
		
		var dataObj = {
				idx: Number(ipmacIdx)
		}
		
		if(!ipmacIdx){
			$(".modalWarnSubMsg").text("* IP·MAC 수정 시 IP·MAC이 선택되어야 합니다.");
			
			$('#ipmacWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/ipmacModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("ipmacModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					
					$(".modal-title").text("IP·MAC 수정");
					$("#modalRegistBtn").text("수정");
					
					$('#modalIpmacLocation').val(data[0].location).prop("selected", true);
					
					if(data[0].enabled != 0) {
						$('#modalIpmacUse').prop("checked", true);
					} else {
						$('#modalIpmacUse').prop("checked", false);
					}
					
					$('#modalIpmacLabel').val(data[0].label);
					$('#modalIpmacIp').val(data[0].ip);
					$('#modalIpmacMac').val(data[0].mac);
					
					$('#modalIpmacIdx').val(data[0].idx);
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$('#ipmacModal').modal('show');
				}
			});
		}
	});

	//삭제 버튼
	$("#ipmacDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectIpmacIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* IP·MAC 삭제 시 IP·MAC이 선택되어야 합니다.");
			
			$('#ipmacWarnModal').modal('show');
		} else {
			$('#ipmacDelModal').modal('show');
		}
	});
	
	//동기화 버튼
	$("#ipmacSynctBtn").click(function(){
		$('#ipmacSyncModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("ipmacForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("ipmacForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("ipmacForm");
	
	form.action = "/ipmacExcel";
	
	form.submit();

	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var idx = $("#modalIpmacIdx").val(), 
		location = $("#modalIpmacLocation option:selected").val(),
		enabled = ($("input:checkbox[name=modalIpmacUse]").is(":checked") == true) ? 1 : 0,
		label = $("#modalIpmacLabel").val(),
		ip = $("#modalIpmacIp").val(),
		mac = $("#modalIpmacMac").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (enabled == 0) ? "미사용" : "사용",
		direct_text = (location == 2) ? "L" : "H",
		msg = "IP·MAC  "+mode_text+" : 도메인 = "+direct_text+", 사용여부 = "+useyn_text+", IP = "+ip+", MAC = "+mac;
	
	var dataObj = {
			idx: Number(idx),
			location: Number(location),
			enabled: Number(enabled),
			label: label,
			ip: ip,
			mac: mac,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
		{ key : "TEXT", value : label, required:false, min:0, max:63, text:"이름" },
		{ key : "IPV46_PATTERN", value : ip, min:7, max:45, text:"IP" },
		{ key : "MAC_PATTERN", value : mac, min:7, max:17, text:"MAC" }
	 ];
	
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
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/ipmacRegist",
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
			   		window.location.reload();
			   	} else {
			   		alert("등록에 실패하였습니다.");
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/ipmacModify",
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
}

//삭제 모달
function modalDeleteBtn(){
	var idx = $(":input:radio[name=selectIpmacIdx]:checked").val(),
		ip = $(":input:radio[name=selectIpmacIdx]:checked").parent().parent().children().eq(5).text(),
		mac = $(":input:radio[name=selectIpmacIdx]:checked").parent().parent().children().eq(6).text(),
		msg = "IP·MAC 삭제 : IP = "+ip+", MAC = "+mac;
	
	var dataObj = {
			idx: Number(idx),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/ipmacDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert("삭제에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
		   		alert("삭제에 성공하였습니다.");
		   		window.location.reload();
		   	} else {
		   		alert("삭제에 실패하였습니다.");
		   	}
		}
	});
}

//동기화 모달
function modalSyncBtn(){
	var msg = "IP·MAC 동기화 요청";
	
	var dataObj = {
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/ipmacSync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("ipmacSync err : "+e.responseText);
			alert("동기화 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result,
				outResult = myJObject.outResult;
			
			if ( result==outResult && result == "ok" ){
				alert("동기화 요청에 성공하였습니다.");
				window.location.reload();
			} else if ( result==outResult && result == "conn_fail" ){
				alert("동기화 요청 연결에 실패하였습니다.");
			} else {
				alert("동기화 요청에 실패하였습니다.\n Reason >> H : "+result+" / N : "+outResult);
			}
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text("IP·MAC 등록");
	$("#modalRegistBtn").text("등록");
	
	$('#modalIpmacLocation').val("");
	
	$('#modalIpmacUse').prop("checked", true);
	
	$('#modalIpmacLabel').val("");
	$('#modalIpmacIp').val("");
	$('#modalIpmacMac').val("");
	
	$('#modalIpmacIdx').val("");
}