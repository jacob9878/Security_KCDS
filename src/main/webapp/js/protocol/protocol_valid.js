//0: 등록, 1: 수정
var mode = 0;
var modalMode = 0; //1: 그룹, 2: REGX 필터

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	var grp_key = document.getElementById("grp_key").value;
		selectRow("selectProtocolValidGrpKey", grp_key);
	
	//REGX 필터 리스트
	$("#protocolVaildGrpTable > tbody > tr").click(function(){
		var grp_key = $(":input:radio[name=selectProtocolValidGrpKey]:checked").val();
		
		if(grp_key != undefined || grp_key != null){
			var form = document.getElementById("protocolValidForm");
			
			document.getElementById("grp_key").value = grp_key;
			
			form.submit();
		}
	});

	//유효성 그룹 등록 버튼
	$("#protocolValidGrpRegistBtn").click(function(){
		modalClear();
		
		$('#protocolValidGrpModal').modal('show');
	});
		
	//Regx 필터 등록 버튼
	$("#protocolValidRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectProtocolValidGrpKey]:checked").val();
		
		if(!selectChk){
			$(".modalWarnMsg").text("그룹을 선택하세요.");
			$(".modalWarnSubMsg").text("* REGX 필터 등록 시 그룹이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			modalClear();
			$('#modalProtocolValidRegxGrpKey').val(selectChk);
			
			$('#protocolValidModal').modal('show');
		}
	});

	//그룹 수정 버튼
	$("#protocolValidGrpModifyBtn").click(function(){
		var grp_key = $(":input:radio[name=selectProtocolValidGrpKey]:checked").val();
		
		var dataObj = {
				grp_key: Number(grp_key)
		}
		
		if(!grp_key){
			$(".modalWarnMsg").text("그룹을 선택하세요.");
			$(".modalWarnSubMsg").text("* 그룹 수정 시 그룹이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/protocolVaildGrpModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("protocolVaildGrpModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					
					$(".modal-title").text("그룹 수정");
					$("#modalProtocolVaildGrpRegistBtn").text("수정");
					
					$('#modalProtocolValidName').val(data[0].grp_name);
					
					if(data[0].use_yn != 2) {
						$('#modalProtocolValidGrpUse').prop("checked", true);
					} else {
						$('#modalProtocolValidGrpUse').prop("checked", false);
					}
					
					$('#modalProtocolValidRegxAll').val(data[0].regx_all);
					$('#modalProtocolValidGrpKey').val(data[0].grp_key);
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$('#protocolValidGrpModal').modal('show');
				}
			});
		}
	});

	//Regx 필터 수정 버튼
	$("#protocolValidModifyBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectProtocolValidGrpKey]:checked").val();
		
		if(!selectChk){
			$(".modalWarnMsg").text("그룹을 선택하세요.");
			$(".modalWarnSubMsg").text("* REGX 필터 수정 시 그룹이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			var idx = $(":input:radio[name=selectProtocolValidRegxIdx]:checked").val();
			
			var dataObj = {
				idx: Number(idx)
			}
			
			if(!idx){
				$(".modalWarnMsg").text("REGX 필터를 선택하세요.");
				$(".modalWarnSubMsg").text("* REGX 필터 수정 시 REGX 필터가 선택되어야 합니다.");
				
				$('#protocolWarnModal').modal('show');
			} else {
				$.ajax({
					url: "/protocolVaildModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("protocolVaildModifyView err : "+e.responseText);
					},
					success: function(data){
						mode = 1;
						
						$(".modal-title2").text("REGX 필터 수정");
						$("#modalRegistBtn").text("수정");
						
						$('#modalProtocolValidRegx').val(data[0].regx);
						
						if(data[0].use_yn != 2) {
							$('#modalProtocolValidUse').prop("checked", true);
						} else {
							$('#modalProtocolValidUse').prop("checked", false);
						}
						
						if(data[0].allow != 2) {
							$('#modalProtocolValidAllow').prop("checked", true);
						} else {
							$('#modalProtocolValidAllow').prop("checked", false);
						}
						
						$('#modalProtocolValidNote').val(data[0].note);
						$('#modalProtocolValidRegxGrpKey').val(data[0].grp_key);
						$('#modalProtocolValidRegxIdx').val(data[0].idx);
					},
					complete: function(response, textStatus) {
						$(".modalRegxWarnText").hide();
						$('#protocolValidModal').modal('show');
					}
				});
			}
		}
	});

	//그룹 삭제 버튼
	$("#protocolValidGrpDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=selectProtocolValidGrpKey]:checked").val();
		
		if(!selectChk){
			$(".modalWarnMsg").text("그룹을 선택하세요.");
			$(".modalWarnSubMsg").text("* 그룹 삭제 시 그룹이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			modalMode = 1;
			//$(".modalDelSubMsg").text("* 삭제한 그룹(은/는) 복구하실 수 없습니다."+"<br/>"+"**");
			$(".modalDelSubMsg").html("* 삭제한 그룹(은/는) 복구하실 수 없습니다."+"<br/>"+"* 그룹에 등록된 REGX 필터가 같이 삭제됩니다.");
			
			$('#protocolValidDelModal').modal('show');
		}
	});

	//Regx 필터 삭제 버튼
	$("#protocolValidDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=selectProtocolValidRegxIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnMsg").text("REGX 필터를 선택하세요.");
			$(".modalWarnSubMsg").text("* REGX 필터 삭제 시 REGX 필터가 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			modalMode = 2;
			$(".modalDelSubMsg").text("* 삭제한 REGX 필터(은/는) 복구하실 수 없습니다.");
			
			$('#protocolValidDelModal').modal('show');
		}
	});
	
	//동기화 버튼
	$("#protocolSynctBtn").click(function(){
		$('#protocolSyncModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("protocolValidForm");

	form.submit();

	return false;
}

function doExcel() {
	var form = document.getElementById("protocolValidForm");
	
	form.action = "/protocolValidExcel";
	
	form.submit();

	return false;
}

//그룹 등록/수정 모달
function modalProtocolVaildGrpRegistBtn(){
	var grp_name = $("#modalProtocolValidName").val(),
		use_yn = ($("input:checkbox[name=modalProtocolValidGrpUse]").is(":checked") == true) ? 1 : 2,
		regx_all = $("#modalProtocolValidRegxAll").val(),
		grp_key = $("#modalProtocolValidGrpKey").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (use_yn == 2) ? "미사용" : "사용",
		msg = "프로토콜 유효성 관리 그룹 "+mode_text+" : 그룹명 = "+grp_name+", 사용여부 = "+useyn_text;
	
	var dataObj = {
			grp_name: grp_name,
			use_yn: Number(use_yn),
			regx_all: regx_all,
			grp_key: Number(grp_key),
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "TEXT_PATTERN", value : grp_name, min:2, max:32, text:"그룹명" }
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
			url: "/protocolVaildGrpRegist",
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
			url: "/protocolVaildGrpModify",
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

//REGX 필터 등록/수정 모달
function modalRegistBtn(){

	event.stopPropagation();
    event.preventDefault();
    
	var regx = $("#modalProtocolValidRegx").val(),
		use_yn = ($("input:checkbox[name=modalProtocolValidUse]").is(":checked") == true) ? 1 : 2,
		allow = ($("input:checkbox[name=modalProtocolValidAllow]").is(":checked") == true) ? 1 : 2,
		note = $("#modalProtocolValidNote").val(),
		grp_key = $("#modalProtocolValidRegxGrpKey").val(),
		idx = $("#modalProtocolValidRegxIdx").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (use_yn == 2) ? "미사용" : "사용",
		allow_text = (allow == 2) ? "차단" : "허용",
		msg = "프로토콜 유효성 관리 REGX 필터 "+mode_text+" : REGX = "+regx+", 사용여부 = "+useyn_text+", 허용여부 = "+allow_text+", 비고 = "+note;
	
	var dataObj = {
			regx: regx,
			use_yn: Number(use_yn),
			allow: Number(allow),
			note: note,
			grp_key: Number(grp_key),
			idx: Number(idx),
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "TEXT_PATTERN", value : regx, min:3, max:64, text:"REGX" },
		{ key : "TEXT_PATTERN", value : note, required:false, min:0, max:256, text:"비고" }
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		$(".modalRegxWarnText").show();
		$(".modalRegxWarnText > span").text(retObj.msg);
		return;
	}
	
	retObj = validChk(objArr);
	if (!retObj.ret){
		$(".modalRegxWarnText").show();
		$(".modalRegxWarnText > span").text(retObj.msg);
		return;
    }
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/protocolVaildRegist",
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
			url: "/protocolVaildModify",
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
	if(modalMode == 1){
		//그룹 삭제
		var grp_key = $(":input:radio[name=selectProtocolValidGrpKey]:checked").val(),
			grp = $(":input:radio[name=selectProtocolValidGrpKey]:checked").parent().parent().children().eq(2).text(),
			msg = "프로토콜 유효성 관리 그룹 삭제 : 그룹명 = "+grp;
		
		var dataObj = {
				grp_key: Number(grp_key),
				msg: msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/protocolVaildGrpDelete",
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
	} else {
		//REGX 필터 삭제
		var idx = $(":input:radio[name=selectProtocolValidRegxIdx]:checked").val(),
			regx = $(":input:radio[name=selectProtocolValidRegxIdx]:checked").parent().parent().children().eq(2).text(),
			msg = "프로토콜 유효성 관리 REGX 필터 삭제 : REGX = "+regx;
		
		var dataObj = {
				idx: Number(idx),
				msg: msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/protocolVaildDelete",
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
}

//기동/정지 모달
function modalSyncBtn(){
	var msg = "프로토콜 유효성 필터 동기화 요청";
	
	var dataObj = {
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/protocolVaildSync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("protocolVaildSync err : "+e.responseText);
			alert("동기화 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert("동기화 요청에 성공하였습니다.");
				window.location.reload();
			} else {
				alert("동기화 요청에 실패하였습니다.");
			}
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text("그룹 등록");
	$("#modalProtocolVaildGrpRegistBtn").text("등록");
	
	$('#modalProtocolValidName').val("");
	
	$('#modalProtocolValidGrpUse').prop("checked", true);
	
	$('#modalProtocolValidRegxAll').val("");
	$('#modalProtocolValidGrpKey').val("");
	
	$(".modal-title2").text("REGX 필터 등록");
	$("#modalRegistBtn").text("등록");
	
	$('#modalProtocolValidRegx').val("");
	
	$('#modalProtocolValidUse').prop("checked", true);
	$('#modalProtocolValidAllow').prop("checked", true);
	
	$('#modalProtocolValidNote').val("");
	$('#modalProtocolValidRegxGrpKey').val("");
	$('#modalProtocolValidRegxIdx').val("");
}