//0: 등록, 1: 수정
var reg_mode = 0;

$(document).ready(function (){
	//메뉴 클릭 이벤트
	var sBtn = $(".sidebar-menu > .treeview");
	sBtn.find("a").click(function(){
		sBtn.removeClass("focus");
		$(this).parent().addClass("focus");
	});
	
	var mTab = $(".nav.menu-tab > .nav-item");
	mTab.find("a").click(function(){
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		$(this).parent().addClass("active");
		$(this).addClass("active");
		
		var tabId = $(this).attr("href");
		if(tabId=="#snatip"){
			$("#nasnatip").removeClass("show active in");
			$("#nasnatip").hide();
			$("#cdssnatip").removeClass("show active in");
			$("#cdssnatip").hide();
		} else if(tabId=="#nasnatip"){
			$("#cdssnatip").removeClass("show active in");
			$("#cdssnatip").hide();
			$("#snatip").removeClass("show active in");
			$("#snatip").hide();
		} else {
			$("#snatip").removeClass("show active in");
			$("#snatip").hide();
			$("#nasnatip").removeClass("show active in");
			$("#nasnatip").hide();
		}
		
		$(tabId).addClass("show active in");
		$(tabId).show();
		$('#tabId').val(tabId);
	});
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
});

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");

	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("snatIpForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$("#snatIpRegistBtn").click(function(){
		modalClear();
		$('#snatModal').modal('show');	
	});
	
	$("#snatIpModifyBtn").click(function(){
		var idx = $(":input:radio[name=selectSnatIpIdx]:checked").val();
		
		var dataObj = {
			idx : Number(idx)
		}
		
		if(!idx) {
			$(".modalWarnMsg").text("snat-ip를 선택하세요.");
			$(".modalWarnSubMsg").text("* snat-ip 수정 시 snat-ip가 선택되어야 합니다.");
			
			$('#snatIpWarnModal').modal('show');	
		}else{
			$.ajax({
				url: "/snatModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("snatModify View err : "+e.responseText);
				},
				success: function(data) {
					reg_mode = 1;
					$(".modal-title").text("snat-ip 수정");
					$("#modalRegistBtn").text("수정");
					
					$("#modalSelectLocation").val(data[0].location);
					$("#modalSelectEnable").val(data[0].enabled);
					$("#modalLabel").val(data[0].label);
					$("#modalSourceIp").val(data[0].org_ip);
					$("#modalNatIp").val(data[0].nat_ip);						
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$("#snatModal").modal('show');
				}
			});	
		}
		
	});
	
	$("#snatIpDeleteBtn").click(function(){
		//필수 값 체크
		var idx = $(":input:radio[name=selectSnatIpIdx]:checked").val();
		if(!idx){
			$(".modalWarnMsg").text("snat-ip 정보를 선택하세요.");
			$(".modalWarnSubMsg").text("* snat-ip 정보 삭제 시 정책이 선택되어야 합니다.");
			$("#snatIpWarnModal").modal('show');
		} else{
			$('#snatDelModal .btn-default').removeAttr("onclick");
			$('#snatDelModal .btn-default').attr("onclick", "modalDeleteBtn()");
			$('#snatDelModal').modal('show');
		}
		
	});
});

function search() {
	var form = document.getElementById("snatIpForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("snatIpForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

//수정 모달
function modalRegistBtn(){
	var idx = $(":input:radio[name=selectSnatIpIdx]:checked").val(),
		location = $("#modalSelectLocation option:selected").val(),
		enabled = ($("input:checkbox[name=modalSelectEnable]").is(":checked") == true) ? 1 : 0,
		label = $("#modalLabel").val(),
		org_ip = $("#modalSourceIp").val(),
		nat_ip = $("#modalNatIp").val();
		
	var dataObj={
		location: Number(location),
		enabled: Number(enabled),
		label: label,
		org_ip: org_ip,
		nat_ip: nat_ip		
	}
	
	var dataObj1={
		idx: Number(idx),
		location: Number(location),
		enabled: Number(enabled),
		label: label,
		org_ip: org_ip,
		nat_ip: nat_ip		
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : location, min:1, max:2, text:"도메인"},
		{ key : "TEXT", value : label, max:8, text:"이름"},
		{ key : "IPV46_PATTERN", value : org_ip, min:1, max:9, text:"source-ip"},
		{ key : "IPV46_PATTERN", value : nat_ip, min:1, max:32, text:"nat-ip"}
	 ];
	 
	 var retObj = nullChk(objArr);
	 if (!retObj.ret){
		
		event.stopPropagation();
	    event.preventDefault();
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//등록
	if(reg_mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/snatIpRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(msgs.TX008 + msgs.AL002)
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("등록 성공 하였습니다.");
			   		$.ajax({
						contentType: "application/json; charset=utf-8",
						url: "/cdsSnatIpRegist",
						type: "POST",
						cache: false,
						dataType: "json",
						data: JSON.stringify(dataObj),
						error: function(e){
							console.log("regist err : "+e.responseText);
							alert(msgs.TX008 + msgs.AL002)
						},
						success: function(responseData) {
							var myJObject = eval(responseData);
						    var result = myJObject.result;
						    
						   	if(result == "success"){
						   		alert("cds Snat-ip 등록 성공 하였습니다.");
						   		$('#snatModal').modal('hide');
						   		search();
						   	} else {
						   		alert("등록 실패");
						   	}
						}
					});
			   	} else {
			   		alert("등록 실패");
			   	}
			}
		});
	} else{ // 수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/snatModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj1),
			error: function(e){
				console.log("snatModify err : "+e.responseText);
				alert(msgs.TX008 + msgs.AL002)
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		$.ajax({
						contentType: "application/json; charset=utf-8",
						url: "/cdsSnatModify",
						type: "POST",
						cache: false,
						dataType: "json",
						data: JSON.stringify(dataObj1),
						error: function(e){
							console.log("snatModify err : "+e.responseText);
							alert(msgs.TX008 + msgs.AL002)
						},
						success: function(responseData) {
							var myJObject = eval(responseData);
						    var result = myJObject.result;
						    
						   	if(result == "success"){
						   		alert("수정 성공 하였습니다.");
						   		$('#snatModal').modal('hide');
						   		search();
						   	} else {
						   		alert("수정 실패");
						   	}
						}
					});	
			   	} else {
			   		alert("수정 실패");
			   	}
			}
		});	
	}
	
}

function modalDeleteBtn(){
	var idx =$(":input:radio[name=selectSnatIpIdx]:checked").val();
	
	var dataObj = {
		idx : Number(idx)
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/snatDelete",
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
		   		$.ajax({
						contentType: "application/json; charset=utf-8",
						url: "/cdsSnatDelete",
						type: "POST",
						cache: false,
						dataType: "json",
						data: JSON.stringify(dataObj),
						error: function(e){
							console.log("cds delete err : "+e.responseText);
							alert(msgs.TX008 + msgs.AL002)
						},
						success: function(responseData) {
							var myJObject = eval(responseData);
						    var result = myJObject.result;
						    
						   	if(result == "success"){
						   		alert("삭제 성공 하였습니다.");
						   		search();
						   	} else {
						   		alert("삭제 실패하였습니다.");
						   	}
						}
					});
		   	} else {
		   		alert("삭제 실패하였습니다.");
		   	}
		}
	});
}

function modalSyncBtn(){
	var selectTab = $('#tabId').val();
	if(selectTab == "#snatip"){
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/proxySync",
			type: "POST",
			cache: false,
			dataType: "json",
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
		
	} else if(selectTab == "#nasnatip"){
		
	} else {
			
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/proxySync",
			type: "POST",
			cache: false,
			dataType: "json",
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
}

function modalClear(){
	reg_mode = 0;	
	
	$(".modalWarnText").hide();
	$("#modalLabel").val("");
	$("#modalSourceIp").val("");
	$("#modalNatIp").val("");
}