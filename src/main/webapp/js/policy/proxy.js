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
		$('#proxyWarnModal').modal('show');
	}
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("proxyForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$(".colorTd").parent().css("background-color", "#E7E2DD");
	
	//수정 버튼
	$("#proxyModifyBtn").click(function(){
		var proxyIdx = $(":input:radio[name=selectProxyIdx]:checked").val();
		
		var dataObj = {
				idx: Number(proxyIdx)
		}
		
		if(!proxyIdx){
			$(".modalWarnMsg").text("* Proxy를 선택하세요.");
			$(".modalWarnSubMsg").text("* Proxy 수정 시 Proxy가 선택되어야 합니다.");
			
			$('#proxyWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/proxyCodeList",
				contentType: "application/json",
				type: "POST",
				dataType: "json",
				error: function(e){
					console.log("search err : "+e.responseText);
				},
				success: function(result){
					$("#modalProxyLogMask").empty();
					
					var logMaskData = result.logMaskList;
					
					$.each(logMaskData, function(i){
						$("#modalProxyLogMask").append("<div class='modalProxyLogMaskDiv'><input type='checkbox' id='logMask' name='logMask"+logMaskData[i].msg_code+"' value='"+logMaskData[i].key_code+"'>"+logMaskData[i].msg_code+"</input></div>");
					});
					
					$.ajax({
						url: "/proxyModifyView",
						contentType: "application/json; charset=utf-8",
						data: JSON.stringify(dataObj),
						type: "POST",
						error: function(e){
							console.log("proxyModifyView err : "+e.responseText);
						},
						success: function(data){
							mode = 1;
							
							$(".modal-title").text("Proxy 수정");
							$("#modalRegistBtn").text("수정");
							
							$('#modalProxyLocation').val(data[0].location).prop("selected", true);
							
							$('#modalProxyName').val(data[0].name);
							
							if(data[0].name == "log_mask"){
								$('#modalProxyValue').hide();
								$('#modalProxyLogMask').show();
								
								logMaskCheckBox(data[0].value);
							} else {
								$('#modalProxyLogMask').hide();
								$('#modalProxyValue').show();
								$('#modalProxyValue').val(data[0].value);
							}
							
							$('#modalProxyDescription').val(data[0].description);
							$('#modalProxyIdx').val(data[0].idx);
						},
						complete: function(response, textStatus) {
							$(".modalWarnText").hide();
							$('#proxyModal').modal('show');
						}
					});
				}
			});
		}
	});

	//동기화 버튼
	$("#proxySynctBtn").click(function(){
		$('#proxySyncModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("proxyForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("proxyForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("proxyForm");
	
	form.action = "/proxyExcel";
	
	form.submit();

	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var idx = $("#modalProxyIdx").val(), 
		location = $("#modalProxyLocation option:selected").val(),
		name = $("#modalProxyName").val(),
		value = $("#modalProxyValue").val(),
		description = $("#modalProxyDescription").val(),
		log_mask = 9,
		direct_text = (location == 2) ? "N" : "H",
		logMask_text = "",
		msg = "Proxy 수정 : 도메인 = "+direct_text+", 이름 = "+name+", value = "+value+", description = "+description;
	
	var chkValue = 0;
	
	if($('input:checkbox[id="logMask"]:checked').length > 0){
		if($('input[name="logMaskINFO"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskINFO"]').val());
			logMask_text += " INFO";
		}
		if($('input[name="logMaskDEBUG"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskDEBUG"]').val());
			logMask_text += " DEBUG";
		}
		if($('input[name="logMaskWARNING"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskWARNING"]').val());
			logMask_text += " WARNING";
		}
		if($('input[name="logMaskERROR"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskERROR"]').val());
			logMask_text += " ERROR";
		}
		
		log_mask = chkValue;
	}
	
	if(name=="log_mask" && (value == "" || value == null)){
		value = String(log_mask)
	}
	
	var dataObj = {
			idx: Number(idx),
			location: Number(location),
			name: name,
			value: value,
			description: description,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
		{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
		{ key : "TEXT", value : value, min:1, max:255, text:"value" },
		{ key : "ALLTEXT", value : description, required:false, min:1, max:255, text:"Description" }
	 ];
	
	var objArr2 = [
		{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
		{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
		{ key : "ALLTEXT", value : description, required:false, min:1, max:255, text:"Description" }
	 ];
	
	var retObj = nullChk(objArr2);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	if(name == "log_mask"){
		//유효성 검사
		retObj = validChk(objArr2);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (name == "integrity_schedule"){
		var objArr = [
			{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
			{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
			{ key : "NUM_10_1440", value : value, range:true, min:2, max:4, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (name == "integrity_precision") {
		var objArr = [
			{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
			{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
			{ key : "NUM_0_1", value : value, range:true, min:1, max:1, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (name == "na_address") {
		var objArr = [
			{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
			{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
			{ key : "IPV46_PATTERN", value : value, min:7, max:45, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else {
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	}
	
	//log_mask 중복 등록 방지
	if(mode < 1 && name == "log_mask"){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text("이미 등록된 설정이 있습니다.");
		
		return;
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/proxyModify",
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

//동기화 모달
function modalSyncBtn(){
	var msg = "Proxy 동기화 요청";
	
	var dataObj = {
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/proxySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("proxySync err : "+e.responseText);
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
	
	$('#modalProxyLocation').val("");
	
	$('#modalProxyName').val("");
	$('#modalProxyValue').val("");
	
	$('#modalproxyIdx').val("");
	
	$('#modalProxyLogMask').hide();
	$('#modalProxyValue').show();
}