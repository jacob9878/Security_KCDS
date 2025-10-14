//0: 등록, 1: 수정
var mode = 0;
$(function() {
	//수정시 검색
	$("#pageNumList, .tableDiv .form-control").change(function(){
		search();
	});
	
	//등록 버튼 클릭 시
	$("#significantArchiveRegistBtn").click(function(){
		modalClear(0);
		$("#significantArchiveModal").modal("show");
	});
	
	//수정 버튼 클릭 시
	$("#significantArchiveModifyBtn").click(function(){
		modalClear(1);
		var idx = $(":input:radio[name=selectSignificantArchiveIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			const tr = idx.closest('tr');
			$("#modalSignificant").val(tr.find('td').eq(2).text());
			$("#modalEnabled").prop("checked", (tr.find('td').eq(3).text() == msgs.TX099)? 1 : 0 );
			$("#significantArchiveModal").modal("show");
		}
	});
	
	//삭제 버튼 클릭 시
	$("#significantArchiveDeleteBtn").click(function(){
		var idx = $(":input:radio[name=selectSignificantArchiveIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{		
			//2025-09-26 수정			
			$("#deleteModal .modalDelSubMsg").text("*" + msgs.DI005);
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "significantArchiveDelete");
		}
	});
	
	//모달 등록 / 수정 버튼 클릭 시
	$("#modalRegistBtn").click(function(){
		var idx = $(":input:radio[name=selectSignificantArchiveIdx]:checked").val(),
		significant = $("#modalSignificant").val(),
		enabled = ($("input:checkbox[name=modalEnabled]").is(":checked") == true) ? 1 : 0,
		enabledText = (enabled > 0 ? msgs.TX099 : msgs.TX100),
		mode_text = (mode < 1) ? msgs.TX008 : msgs.TX009,
		url = (mode < 1) ?  "/significantArchiveRegist" : "/significantArchiveModify";
		var msg = msgs.TX103+""+msgs.TX103+" "+mode_text+" ("+msgs.TX103+" = "+significant+" "+msgs.TX098+enabledText+")";
		var dataObj = {
			idx: Number(idx),
			significant: significant,
			enabled: enabled,
			msg : msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "MIME_PATTERN", value : significant, min:1, max:256, text:msgs.TX103 }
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
	    
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: url,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(mode_text+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(mode_text+msgs.AL001);
			   		$("#syncTag").val("false");
			   		search();
			   	} else {
			   		alert(mode_text+msgs.AL002);
			   	}
			}
		});
	});
	// 동기화 버튼
	$("#significantSyncBtn").click(function(){
		$("#syncModal").modal("show");
		$("#syncModal  .btn-default").attr("id", "siginificantSync");
	});
});

//동기화
$(document).on('click', '#siginificantSync', function(e) {
	e.stopImmediatePropagation();
	var	msg =  msgs.MN051+" "+msgs.TX011;
	$("#syncTag").val("true");
	$("#syncModal").modal("hide");
	var dataObj = {
		msg : msg,
		tabId : "#na",
		cmd : "significant_archive"
	}
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policySyncCmd",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("siginificantSync err : "+e.responseText);
		   	alert(msgs.TX011+msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		   	if(result == "success"){
		   		alert(msgs.TX011+msgs.AL001);
		   	} else {
		   		alert(msgs.TX011+msgs.AL002);
		   	}
		}
	});
});

//삭제 확인 버튼 클릭 시
$(document).on('click', '#significantArchiveDelete', function() {
  	var idx = $(":input:radio[name=selectSignificantArchiveIdx]:checked").val(),
  	msg = msgs.TX103+msgs.TX010+" : "+msgs.TX103+" = "+idx;
  	var dataObj = {
		idx: Number(idx),
		mime_idx: Number(idx),
		msg : msg
	}
  	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/significantArchiveDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("regist err : "+e.responseText);
			alert(msgs.TX010+msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		   	if(result == "success"){
		   		alert(msgs.TX010+msgs.AL001);
		   		$("#syncTag").val("false");
		   		search();
		   	} else {
		   		alert(msgs.TX010+msgs.AL002);
		   	}
		}
	});
});

//검색
function search() {
	var form = document.getElementById("significantArchiveForm");
	form.submit();
}

//페이징
function goPage(page) {
	$("#page").val(page);
	search();
}

//모달 초기화
function modalClear( getMode ){
	mode = getMode;
	$(".modal-title").text(msgs.TX103+" "+(mode == 0 ? msgs.TX008 : msgs.TX009));
	$("#modalRegistBtn").text((mode == 0 ? msgs.TX008 : msgs.TX009));
	$('#modalSignificant').val("");
	$('#modalEnabled').prop("checked", true);
	$('.modalWarnText span').text("");
	$(".modalWarnText").hide();
}