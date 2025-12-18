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
		
		var form = document.getElementById("codeForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//등록 버튼
	$("#codeRegistBtn").click(function(){
		modalClear();
		$('#codeModal').modal('show');
	});

	//수정 버튼
	$("#codeModifyBtn").click(function(){
		if ( $(":input:radio[name=radioCodeKey]:checked").length == 0 ){
			$(".modalWarnSubMsg").text("* "+ msgs.TX009+msgs.DI008);
			$('#warnModal').modal('show');
			return;
		}
		var codeKey = $(":input:radio[name=radioCodeKey]:checked").val();
		var parts = codeKey.split("_", 2); // 최대 2개로만 split
		
		var dataObj = {
			grp_name: parts[0],
			key_code: parts[1]
		}
		
		$.ajax({
			url: "/codeModifyView",
			contentType: "application/json; charset=utf-8",
			data: JSON.stringify(dataObj),
			type: "POST",
			error: function(e){
				console.log("codeModifyView err : "+e.responseText);
			},
			success: function(data){
				mode = 1;
				
				$(".modal-title").text(msgs.TX234+ msgs.TX009);
				$("#modalRegistBtn").text(msgs.TX009);
				
				$('#modalCodeGrp').val(data[0].grp);
				$('#modalCodeGrpName').val(data[0].grp_name);
				
				if(data[0].use_yn != 2) {
					$('#modalCodeUse').prop("checked", true);
				} else {
					$('#modalCodeUse').prop("checked", false);
				}
				
				$('#modalCodeKey').val(data[0].key_code);
				$('#modalCodeKey').attr('disabled', true);
				
				$('#modalCodeValue').val(data[0].msg_code);
				$('#modalCodeSort').val(data[0].sort);
				$('#modalCodeNote').val(data[0].note);
			},
			complete: function(response, textStatus) {
				$(".modalWarnText").hide();
				$('#codeModal').modal('show');
			}
		});
	});

	//삭제 버튼
	$("#codeDeleteBtn").click(function(){
		$('#codeDelModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("codeForm");
	form.submit();
	return false;
}

function goPage(page) {
	$("#page").val(page);
	search();
}

//등록/수정 모달
function modalRegistBtn(){
	var grp = $("#modalCodeGrp").val(), 
		grp_name = $("#modalCodeGrpName").val(),
		use_yn = ($("input:checkbox[name=modalCodeUse]").is(":checked") == true) ? 1 : 2,
		key_code = $("#modalCodeKey").val(),
		msg_code = $("#modalCodeValue").val(),
		sort = $("#modalCodeSort").val(),
		note = $("#modalCodeNote").val();
	
	var dataObj = {
			grp: grp,
			grp_name: grp_name,
			use_yn: Number(use_yn),
			key_code: key_code,
			msg_code: msg_code,
			sort: Number(sort),
			note: note
	}
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/codeRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(msgs.TX008 + msgs.AL001);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(msgs.TX008 + msgs.AL001);
			   		window.location.reload();
			   	} else {
			   		alert(msgs.TX008 +msgs.AL002);
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/codeModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("modify err : "+e.responseText);
				alert(msgs.TX009 +AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(msgs.TX009 +AL001);
			   		search();
			   	} else {
			   		alert(msgs.TX009 +AL002);
			   	}
			}
		});
	}
}

//삭제 모달
function modalDeleteBtn(){
	var codeKey = $(":input:radio[name=radioCodeKey]:checked").val();
	var dataObj = {
			key_code: codeKey
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/codeDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert(msgs.TX010 +AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
		   		alert(msgs.TX010 +AL001);
		   		search();
		   	} else {
		   		alert(msgs.TX010 +AL002);
		   	}
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	$(".modal-title").text(msgs.TX234+ msgs.TX008);
	$("#modalRegistBtn").text(msgs.TX008);
	
	$('#modalCodeGrp').val("");
	$('#modalCodeGrpName').val("");
	
	$('#modalCodeUse').prop("checked", true);
	
	$('#modalCodeKey').val("");
	$('#modalCodeKey').attr('disabled', false);
	
	$('#modalCodeValue').val("");
	$('#modalCodeSort').val("");
	$('#modalCodeNote').val("");
}