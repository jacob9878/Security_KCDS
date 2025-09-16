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
		$("input[name='tabId']").val(tabId);
	});
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	var tabId = $("#tabId").val().replace("#","");
	$("#tab"+tabId).click();
});

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	// 메뉴 클릭시 동기화 여부 확인 절차 추가
	$('.sidebar-menu a').on('click', function (e) {
		var syncTag = $("#syncTag").val();
		if( syncTag == "false" ){
			e.preventDefault(); // (선택) 링크 이동 막기
			alert(msgs.AL010);
		}
	});	
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");

	$(".page_box , .tableDiv .form-control").change(function(){
		search();
	});
	
	$(".registBtn").click(function(){
		modalClear();
		$('#snatModal').modal('show');	
		// 🚀 모달이 열린 후 드래그 가능하게 적용
   		$(".modal-dialog").draggable();
	});
	
	//수정 버튼 클릭시 이벤트
	$(".modifybtn").click(function(){
		var tab =getTabId();
		var idx = $(":input:radio[name=select"+tab+"SnatIpIdx]:checked").val();
					console.log(idx);
		var dataObj = {
			idx : Number(idx),
			tabId : $("#tabId").val()
		}
		
		if(!idx) {
			$(".modalWarnMsg").text(msgs.TX223+msgs.AL009);
			$(".modalWarnSubMsg").text("* "+ msgs.DI063);
			
			$('#warnModal').modal('show');	
			
			// 🚀 모달이 열린 후 드래그 가능하게 적용
   			$(".modal-dialog2").draggable();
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
					$(".modal-title").text(msgs.TX223+" "+msgs.TX009);
					$("#modalRegistBtn").text(msgs.TX009);
					$("#modalSelectLocation").val(data[0].location);
					$("#modalSelectEnable").val(data[0].enabled);
					$("#modalLabel").val(data[0].label);
					$("#modalSourceIp").val(data[0].org_ip);
					$("#modalNatIp").val(data[0].nat_ip);						
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$("#snatModal").modal('show');
					// 🚀 모달이 열린 후 드래그 가능하게 적용
   					$(".modal-dialog").draggable();
					
				}
			});	
		}
		
	});
	
	$(".delBtn").click(function(){
		//필수 값 체크
		var idx = $(":input:radio[name=select"+getTabId()+"SnatIpIdx]:checked").val();
		if(!idx){
			$(".modalWarnMsg").text(msgs.TX223+msgs.DI007);
			$(".modalWarnSubMsg").text("* "+msgs.DI064);
			$("#warnModal").modal('show');
			// 🚀 모달이 열린 후 드래그 가능하게 적용
   			$(".modal-dialog2").draggable();
			
		} else{
			$("#deleteModal").modal("show");
			// 🚀 모달이 열린 후 드래그 가능하게 적용
   			$(".modal-dialog2").draggable();
			$("#deleteModal .btn-default").attr("id", "snatDelModal");
		}
		
	});
	//동기화 버튼
	$("#snatIpSyncBtn").click(function(){
		$("#syncModal").modal('show');
		// 🚀 모달이 열린 후 드래그 가능하게 적용
   		$(".modal-dialog2").draggable();
		$("#syncModal .btn-default").attr("id", "snatIPSync");
	});
	
});


//삭제 확인 버튼 클릭 시
$(document).on('click', '#snatDelModal', function(e) {
	var idx =$(":input:radio[name=select"+getTabId()+"SnatIpIdx]:checked").val();
		var dataObj = {
			idx : Number(idx),
			tabId : $("#tabId").val()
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
				alert(msgs.TX010+msgs.AL002);
			},
			success: function(responseData) {
			 var myJObject = eval(responseData);
			 var result = myJObject.result;
			 if(result == "success"){
			   	alert(msgs.TX010+msgs.AL001);
			   	$("#syncTag").val(false);
			   	search();
			}else {
			   	alert(msgs.TX010+msgs.AL002);
			}
		}
	});
});

//동기화 확인 클릭
$(document).on('click', '#snatIPSync', function(e) {
	e.stopImmediatePropagation();

	var tabId = $('#tabId').val();
	$("#syncTag").val(true);
	var msg = msgs.MN016+" "+msgs.TX011+msgs.TX054+"/"+tabId;
		var dataObj = {
			tabId : tabId,
			msg: msg
		}
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/snatSync",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("SnatIPSync err : "+e.responseText);
				alert(msgs.TX011+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if(result == "success"){
					alert(msgs.TX011+msgs.AL001);
					search();
				} else {
					alert(msgs.TX011+msgs.AL002+ " " +result);
				}
			}
		});
});

function search() {
	var form = document.getElementById(getFormId());
	var syncTag = $("#syncTag").val();
	if ($(form).find('input[name="syncTag"]').length === 0) {
		const newInput = $('<input>', {
			type: 'hidden',
			name: 'syncTag',
			value: syncTag
		});
		$(form).append(newInput);
	}else{
		$('input[name="syncTag"]').val(syncTag);
	}
	form.submit();
	return false;
}

function goPage(page) {
	var form = document.getElementById(getFormId());
	var syncTag = $("#syncTag").val();
	if ($(form).find('input[name="syncTag"]').length === 0) {
		const newInput = $('<input>', {
			type: 'hidden',
			name: 'syncTag',
			value: syncTag
		});
		$(form).append(newInput);
	}else{
		$('input[name="syncTag"]').val(syncTag);
	}
	document.getElementById("page").value = page;
	
	form.submit();
}

function naGoPage(page) {
	var form = document.getElementById(getFormId());
	var syncTag = $("#syncTag").val();
	if ($(form).find('input[name="syncTag"]').length === 0) {
		const newInput = $('<input>', {
			type: 'hidden',
			name: 'syncTag',
			value: syncTag
		});
		$(form).append(newInput);
	}else{
		$('input[name="syncTag"]').val(syncTag);
	}
	document.getElementById("naPage").value = page;
	
	form.submit();
}

function cdsGoPage(page) {
	var form = document.getElementById(getFormId());
	var syncTag = $("#syncTag").val();
	if ($(form).find('input[name="syncTag"]').length === 0) {
		const newInput = $('<input>', {
			type: 'hidden',
			name: 'syncTag',
			value: syncTag
		});
		$(form).append(newInput);
	}else{
		$('input[name="syncTag"]').val(syncTag);
	}
	document.getElementById("cdsPage").value = page;
	form.submit();
}

//수정 모달
function modalRegistBtn(){
	var tab =getTabId(),
		idx = (reg_mode == 0 ? 0 : $(":input:radio[name=select"+tab+"SnatIpIdx]:checked").val()),
		location = $("#modalSelectLocation option:selected").val(),
		enabled = ($("input:checkbox[name=modalSelectEnable]").is(":checked") == true) ? 1 : 0,
		label = $("#modalLabel").val(),
		org_ip = $("#modalSourceIp").val(),
		nat_ip = $("#modalNatIp").val(),
		tabId = $("#tabId").val(),
		msg=msgs.MN045+" "+(reg_mode == 0? msgs.TX008 : msgs.TX009)+"[ "+msgs.TX219+ ": "+org_ip+", "+msgs.TX221 + " : "+nat_ip+"]";

	var dataObj={
		idx: Number(idx),
		location: Number(location),
		enabled: Number(enabled),
		label: label,
		org_ip: org_ip,
		nat_ip: nat_ip,
		tabId: tabId,
		msg : msg
	}
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : location, min:1, max:2, text:msgs.TX038},
		{ key : "TEXT", value : label, max:16, text:msgs.TX101},
		{ key : "IPV46_PATTERN", value : org_ip, min:1, max:32, text:msgs.TX219},
		{ key : "IPV46_PATTERN", value : nat_ip, min:1, max:32, text:msgs.TX221}
	 ];
	 
	 var retObj = nullChk(objArr);
	 if (!retObj.ret){
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		return;
	}
	
	retObj = validChk(objArr);
	if (!retObj.ret){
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
				   	alert(msgs.TX008+msgs.AL001);
					$('#snatModal').modal('hide');
				   	$("#syncTag").val(false);
				   	search();
				} else {
				   	alert(msgs.TX008+msgs.AL002);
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
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("snatModify err : "+e.responseText);
				alert(msgs.TX008 + msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(msgs.TX008 + msgs.AL001);
			   		$('#snatModal').modal('hide');
			   		$("#syncTag").val(false);
			   		search();
			   	} else {
			   		alert(msgs.TX008 + msgs.AL002);
			   	}
			}
		});	
	}
	
}

function modalClear(){
	reg_mode = 0;	
	$("#modalSelectNaLocation").val("");
	$(".modalWarnText").hide();
	$("#modalLabel").val("");
	$("#modalSourceIp").val("");
	$("#modalNatIp").val("");
	$("#modalNaLabel").val("");
	$("#modalNaSourceIp").val("");
	$("#modalNaNatIp").val("");
	$("#modalCdsLabel").val("");
	$("#modalCdsSourceIp").val("");
	$("#modalSelectCdsLocation").val("");
	$("#modalCdsNatIp").val("");
}

function getFormId(){
	var activeTab = $("#tabId").val(), retStr="snatIpForm";
	
	if(activeTab=="#cdssnatip"){
		retStr = "cdsSnatIpForm";
	} 
	else if (activeTab=="#nasnatip"){
		retStr = "naSnatIpForm";
	}
	return retStr;
}

function getTabId(){
	let str = "";
	if ( $("#tabId").val() == "#nasnatip" ){
		str = "Na";
	}
	else if ($("#tabId").val() == "#cdssnatip" ){
		str = "Cds";
	}
	return str;
}