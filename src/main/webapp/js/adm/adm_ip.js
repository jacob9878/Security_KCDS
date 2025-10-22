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
			$(".modalWarnMsg").text("* "+ msgs.TX175 + msgs.DI007);
			$(".modalWarnSubMsg").text("* "+ msgs.DI067);
			
			$('#warnModal').modal('show');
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
			$(".modalWarnMsg").text("* "+ msgs.TX175 + msgs.DI019);
			$(".modalWarnSubMsg").text("* "+msgs.DI068);
			
			$('#warnModal').modal('show');
		} else {
			if(level != "Lv1"){
				$("#deleteModal").modal("show");
				$("#deleteModal .btn-default").attr("id", "admIpDel");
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
						alert(msgs.TX010+msgs.AL002);
					},
					success: function(data){
						if(data > 1) {
							$("#deleteModal").modal("show");
							$("#deleteModal .btn-default").attr("id", "admIpDel");
						} else {
							alert(msgs.AL003);
						}
					}
				});
			}
		}
	});
});

//삭제 확인 버튼 클릭 시
$(document).on('click', '#admIpDel', function(e) {
	var idx = $(":input:radio[name=selectAdmIpIdx]:checked").val(),
		ip = $(":input:radio[name=selectAdmIpIdx]:checked").parent().parent().children().eq(2).text(),
		msg = msgs.MN010 + msgs.TX175+msgs.TX010 +" : "+ msgs.TX175 +" = " +ip;
	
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
			alert(msgs.TX010+msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
		   		alert(msgs.TX010+msgs.AL001);
		   		window.location.reload();
		   	} else {
		   		alert(msgs.TX010+msgs.AL002);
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
		mode_text = (mode < 1) ? msgs.TX008 : msgs.TX009,
		level_text = (level > 1) ? "Lv2" : "Lv1",
		msg = msgs.MN010+ msgs.TX175+ " : " +mode_text+" : "+ msgs.TX175+" = "+ip+", "+msgs.TX082 + " = "+level_text+", "+msgs.TX024 +" = "+note;
	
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
		{ key : "IP_PATTERN", value : ip, min:1, max:32, text:msgs.TX175},
		{ key : "NUM", value : level, min:1, max:2, text:msgs.TX082},
		{ key : "TEXT_PATTERN", value : note, required:false, min:0, max:256, text:msgs.TX024}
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
				alert(msgs.TX185+msgs.AL002);
			},
			success: function(data){
				if(data > 0) {
					alert(msgs.AL004);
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
								alert(msgs.TX185+msgs.AL002);
							},
							success: function(data){
								if(data > 1) {
									alert(msgs.AL006);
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
											alert(msgs.TX008+ msgs.AL002);
										},
										success: function(responseData) {
											var myJObject = eval(responseData);
										    var result = myJObject.result;
										    
										   	if(result == "success"){
										   		alert(msgs.TX008+ msgs.AL001);
										   		window.location.reload();
										   	} else {
										   		alert(msgs.TX008+ msgs.AL002);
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
								alert(msgs.TX008+ AL002);
							},
							success: function(responseData) {
								var myJObject = eval(responseData);
							    var result = myJObject.result;
							    
							   	if(result == "success"){
							   		alert(msgs.TX008+ msgs.AL001);
							   		window.location.reload();
							   	} else {
							   		alert(msgs.TX008+ msgs.AL001);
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
				alert(msgs.TX009+ AL002);
			},
			success: function(data){
				if(data > 0) {
					alert(msgs.AL004);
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
							alert(msgs.TX009+ AL002);
						},
						success: function(responseData) {
							var myJObject = eval(responseData);
						    var result = myJObject.result;
						    
						   	if(result == "success"){
						   		alert(msgs.TX009+ AL001);
						   		window.location.reload();
						   	} else {
						   		alert(msgs.TX009+ AL002);
						   	}
						}
					});
				}
			}
		});
	}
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