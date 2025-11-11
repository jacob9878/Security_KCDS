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
		
		var form = document.getElementById("msgForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//등록 버튼
	$("#msgRegistBtn").click(function(){
		modalClear();
		
		$('#msgModal').modal('show');
	});

	//수정 버튼
	$("#msgModifyBtn").click(function(){
		var msgCode = $(":input:radio[name=selectMsgCode]:checked").val();
		
		var dataObj = {
				code: msgCode
		}
		
		$.ajax({
			url: "/msgModifyView",
			contentType: "application/json; charset=utf-8",
			data: JSON.stringify(dataObj),
			type: "POST",
			error: function(e){
				console.log("msgModifyView err : "+e.responseText);
			},
			success: function(data){
				mode = 1;
				
				$(".modal-title").text(msgs.TX066+" " + msgs.TX009);
				$("#modalRegistBtn").text("수정");
				
				$('#modalMsgCode').val(data[0].code);
				$('#modalMsgCode').attr('disabled', true);
				
				if(data[0].use_yn != 2) {
					$('#modalMsgUse').prop("checked", true);
				} else {
					$('#modalMsgUse').prop("checked", false);
				}
				
				$('#modalMsgKor').val(data[0].kor);
				$('#modalMsgEng').val(data[0].eng);
				$('#modalMsgJp').val(data[0].jp);
				$('#modalMsgCn').val(data[0].cn);
				$('#modalMsgNote').val(data[0].note);
			},
			complete: function(response, textStatus) {
				$(".modalWarnText").hide();
				$('#msgModal').modal('show');
			}
		});
	});

	//삭제 버튼
	$("#msgDeleteBtn").click(function(){
		$('#msgDelModal').modal('show');
	});
	
	//중복확인 버튼
	$(".modalChkBtn").click(function(){
		var code = $("#modalMsgCode").val();
		
		var dataObj = {
				code: code
		}
		
		if (code != ""){
			$.ajax({
				url: "/msgCodeChk",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("msgCodeChk err : "+e.responseText);
				},
				success: function(data){
					if(data > 0) {
						//중복된 ID 존재
						$(".modalWarnText").hide();
						$(".modalCodeChkText").show();
						$(".modalCodeChkText").css("color", "red");
						$(".modalCodeChkText").text(msgs.DI096);
					} else {
						$(".modalWarnText").hide();
						$(".modalCodeChkText").show();
						$(".modalCodeChkText").css("color", "green");
						$(".modalCodeChkText").text(msgs.DI097);
					}
				}
			});
		} else {
			$(".modalCodeChkText").hide();
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI091);
		}
	});
});

function search() {
	var form = document.getElementById("msgForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("msgForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

//등록/수정 모달
function modalRegistBtn(){
	var code = $("#modalMsgCode").val(), 
		use_yn = ($("input:checkbox[name=modalMsgUse]").is(":checked") == true) ? 1 : 2,
		kor = $("#modalMsgKor").val(),
		eng = $("#modalMsgEng").val(),
		jp = $("#modalMsgJp").val(),
		cn = $("#modalMsgCn").val(),
		note = $("#modalMsgNote").val();
	
	var dataObj = {
			code: code,
			use_yn: Number(use_yn),
			kor: kor,
			eng: eng,
			jp: jp,
			cn: cn,
			note: note
	}
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/msgRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(msgs.TX008 + msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(msgs.TX008 + msgs.AL001);
			   		window.location.reload();
			   	} else {
			   		alert(msgs.TX008 + msgs.AL002);
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/msgModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("modify err : "+e.responseText);
				alert(msgs.TX009 + msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(msgs.TX009 + msgs.AL001);
			   		window.location.reload();
			   	} else {
			   		alert(msgs.TX008 + msgs.AL002);
			   	}
			}
		});
	}
}

//삭제 모달
function modalDeleteBtn(){
	var msgCode = $(":input:radio[name=selectMsgCode]:checked").val();
	
	var dataObj = {
			code: msgCode
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/msgDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert(msgs.TX010 + msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
		   		alert(msgs.TX010 + msgs.AL001);
		   		window.location.reload();
		   	} else {
		   		alert(msgs.TX010 + msgs.AL002);
		   	}
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text(msgs.TX066+ msgs.TX008);
	$("#modalRegistBtn").text(msgs.TX008);
	
	$('#modalMsgCode').val("");
	$('#modalMsgCode').attr('disabled', false);
	
	$('#modalMsgUse').prop("checked", true);
	
	$('#modalMsgKor').val("");
	$('#modalMsgEng').val("");
	$('#modalMsgJp').val("");
	$('#modalMsgCn').val("");
	$('#modalMsgNote').val("");
}