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
		
		var form = document.getElementById("admIpForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//등록 버튼
	$("#admIpRegistBtn").click(function(){
		modalClear();
		
		$('#admIpModal').modal('show');
	});
	
	//수정 버튼
	$("#admIpModifyBtn").click(function(){
		var admIdx = $(":input:radio[name=selectAdmIpIdx]:checked").val();
		
		var dataObj = {
				idx: Number(admIdx)
		}
		
		if(!admIdx){
			$(".modalWarnMsg").text("* IP를 선택하세요.");
			$(".modalWarnSubMsg").text("* IP 수정 시 IP가 선택되어야 합니다.");
			
			$('#admIpWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/admIpModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("admIpModify err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					
					$(".modal-title").text("IP 수정");
					$("#modalRegistBtn").text("수정");
					
					$('#modalAdmIp').val(data[0].ip);
					
					$('#modalAdmIpLevel').val(data[0].level).prop("selected", true);
					$('#modalAdmIpLevel').attr('disabled', true);
					
					$('#modalAdmIpNote').val(data[0].note);
					
					$('#modaladmIpId').val(data[0].adm_id);
					$('#modaladmIpIdx').val(data[0].idx);
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$('#admIpModal').modal('show');
				}
			});
		}
	});

	//삭제 버튼
	$("#admIpDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=selectAdmIpIdx]:checked").val(),
			level = $(":input:radio[name=selectAdmIp]:checked").parent().parent().children().eq(3).text();
		
		if(!selectChk){
			$(".modalWarnMsg").text("* IP를 선택하세요.");
			$(".modalWarnSubMsg").text("* IP 삭제 시 IP가 선택되어야 합니다.");
			
			$('#admIpWarnModal').modal('show');
		} else {
			if(level != "Lv1"){
				$('#admIpDelModal').modal('show');
			} else {
				var dataObj = {
					ip: selectChk
				}
				
				//Lv1 관리자 최소 1명 존재해야함
				$.ajax({
					url: "/admIpLvNumCnt",
					contentType: "application/json; charset=utf-8",
					type: "POST",
					cache: false,
					dataType: "json",
					data: JSON.stringify(dataObj),
					error: function(e){
						console.log("admIpLvNumCnt err : "+e.responseText);
						alert("삭제에 실패하였습니다.");
					},
					success: function(data){
						if(data > 1) {
							$('#admIpDelModal').modal('show');
						} else {
							alert("Lv1 IP는 최소 1개가 등록되어 있어야 합니다.");
						}
					}
				});
			}
		}
	});
});

function search() {
	var form = document.getElementById("admIpForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("admIpForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("admIpForm");
	
	form.action = "/admIpExcel";
	
	form.submit();

	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var ip = $("#modalAdmIp").val(),
		level = $("#modalAdmIpLevel option:selected").val(),
		adm_id = $("#modaladmIpId").val(),
		idx = $("#modaladmIpIdx").val(),
		note = $("#modalAdmIpNote").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		level_text = (level > 1) ? "Lv2" : "Lv1",
		msg = "관리자 IP "+mode_text+" : ip = "+ip+", 권한 = "+level_text+", 비고 = "+note;
	
	var dataObj = {
			idx: Number(idx),
			ip: ip,
			level: Number(level),
			adm_id: adm_id,
			note: note,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "IP_PATTERN", value : ip, min:1, max:32, text:"IP" },
		{ key : "NUM", value : level, min:1, max:2, text:"권한" },
		{ key : "TEXT_PATTERN", value : note, required:false, min:0, max:256, text:"비고" }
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
		//관리자 IP 중복체크
		$.ajax({
			url: "/admIpChk",
			contentType: "application/json; charset=utf-8",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("admIpLvNumCnt err : "+e.responseText);
				alert("중복체크에 실패하였습니다.");
			},
			success: function(data){
				if(data > 0) {
					alert("이미 등록된 IP가 존재합니다.");
				} else {
					var level = $("#modalAdmIpLevel option:selected").val();
					
					if(level == 1){
						//관리자 Lv1 IP 갯수 제한 (최대 2개)
						$.ajax({
							url: "/admIpLvNumCnt",
							contentType: "application/json; charset=utf-8",
							type: "POST",
							cache: false,
							dataType: "json",
							data: JSON.stringify(dataObj),
							error: function(e){
								console.log("admIpLvNumCnt err : "+e.responseText);
								alert("중복체크에 실패하였습니다.");
							},
							success: function(data){
								if(data > 1) {
									alert("Lv1 관리자 IP는 최대 2개만 등록 가능합니다.");
								} else {
									$.ajax({
										contentType: "application/json; charset=utf-8",
										url: "/admIpRegist",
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
								}
							}
						});
					} else {
						$.ajax({
							contentType: "application/json; charset=utf-8",
							url: "/admIpRegist",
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
					}
				}
			}
		});
	} else { //수정
		//관리자 IP 중복체크
		$.ajax({
			url: "/admIpChk",
			contentType: "application/json; charset=utf-8",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("admIpLvNumCnt err : "+e.responseText);
				alert("중복체크에 실패하였습니다.");
			},
			success: function(data){
				if(data > 0) {
					alert("이미 등록된 IP가 존재합니다.");
				} else {
					$.ajax({
						contentType: "application/json; charset=utf-8",
						url: "/admIpModify",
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
		});
	}
}

//삭제 모달
function modalDeleteBtn(){
	var idx = $(":input:radio[name=selectAdmIpIdx]:checked").val(),
		ip = $(":input:radio[name=selectAdmIpIdx]:checked").parent().parent().children().eq(2).text(),
		msg = "관리자 IP 삭제 : IP = "+ip;
	
	var dataObj = {
			idx: Number(idx),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/admIpDelete",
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

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text("IP 등록");
	$("#modalRegistBtn").text("등록");
	
	$('#modalAdmIp').val("");
	$('#modalAdmIpLevel').val("");
	$('#modalAdmIpLevel').attr('disabled', false);
	$('#modalAdmIpNote').val("");
	
	$('#modaladmIpId').val("");
	$('#modaladmIpIdx').val("");
}