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
		
		var form = document.getElementById("policyIpForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//등록 버튼
	$("#policyIpRegistBtn").click(function(){
		modalClear();
		
		$('#policyIpModal').modal('show');
	});

	//수정 버튼
	$("#policyIpModifyBtn").click(function(){
		var policyIpIdx = $(":input:radio[name=selectPolicyIpIdx]:checked").val();
		
		var dataObj = {
				idx: Number(policyIpIdx)
		}
		
		if(!policyIpIdx){
			$(".modalWarnSubMsg").text("* 정책 IP 수정 시 정책 IP가 선택되어야 합니다.");
			
			$('#policyIpWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/policyIpModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("policyIpModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					
					$(".modal-title").text("정책 IP 수정");
					$("#modalRegistBtn").text("수정");
					$(".modalPolicyNoDiv").css("display","block");
					
					$('#modalPolicyIpDirect').val(data[0].direct).prop("selected", true);
					$('#modalPolicyIpDomain').val(data[0].ip);
					
					if(data[0].use_yn != 2) {
						$('#modalPolicyIpUse').prop("checked", true);
					} else {
						$('#modalPolicyIpUse').prop("checked", false);
					}
					
					$('#modalPolicyIpIdx').val(data[0].idx);
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$('#policyIpModal').modal('show');
				}
			});
		}
	});

	//삭제 버튼
	$("#policyIpDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectPolicyIpIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* 정책 IP 삭제 시 정책 IP가 선택되어야 합니다.");
			
			$('#policyIpWarnModal').modal('show');
		} else {
			$('#policyIpDelModal').modal('show');
		}
	});
});

function search() {
	var form = document.getElementById("policyIpForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("policyIpForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("policyIpForm");
	
	form.action = "/policyIpExcel";
	
	form.submit();

	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var idx = $("#modalPolicyIpIdx").val(), 
		direct = $("#modalPolicyIpDirect option:selected").val(),
		ip = $("#modalPolicyIpDomain").val(),
		use_yn = ($("input:checkbox[name=modalPolicyIpUse]").is(":checked") == true) ? 1 : 2,
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (use_yn == 2) ? "미사용" : "사용",
		direct_text = (direct == 2) ? "연동->체계" : "체계->연동",
		msg = "정책 IP "+mode_text+" : 방향 = "+direct_text+", IP = "+ip+", 사용여부 = "+useyn_text;
	
	var dataObj = {
			idx: Number(idx),
			direct: Number(direct),
			ip: ip,
			use_yn: Number(use_yn),
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : direct, min:1, max:2, text:"방향" },
		{ key : "IPSP_PATTERN", value : ip, min:7, max:32, text:"IP" }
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
			url: "/policyIpRegist",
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
			url: "/policyIpModify",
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
	var policyIpIdx = $(":input:radio[name=selectPolicyIpIdx]:checked").val(),
		ip = $(":input:radio[name=selectPolicyIpIdx]:checked").parent().parent().children().eq(3).text(),
		msg = "정책 IP 삭제 : IP = "+ip;
	
	var dataObj = {
			idx: Number(policyIpIdx),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policyIpDelete",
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
	
	$(".modal-title").text("정책 IP 등록");
	$("#modalRegistBtn").text("등록");
	$(".modalPolicyNoDiv").css("display","none");
	
	$('#modalPolicyIpDirect').val("");
	$('#modalPolicyIpDomain').val("");
	
	$('#modalPolicyIpUse').prop("checked", true);
	
	$('#modalPolicyIpIdx').val("");
}