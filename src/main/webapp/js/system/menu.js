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
		
		var form = document.getElementById("menuForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//등록 버튼
	$("#menuRegistBtn").click(function(){
		modalClear();
		
		$('#menuModal').modal('show');
	});

	//수정 버튼
	$("#menuModifyBtn").click(function(){
		var menuIdx = $(":input:radio[name=selectMenuIdx]:checked").val();
		
		var dataObj = {
				menu_idx: Number(menuIdx)
		}
		
		$.ajax({
			url: "/menuModifyView",
			contentType: "application/json; charset=utf-8",
			data: JSON.stringify(dataObj),
			type: "POST",
			error: function(e){
				console.log("menuModifyView err : "+e.responseText);
			},
			success: function(data){
				mode = 1;
				
				$(".modal-title").text("메뉴 수정");
				$("#modalRegistBtn").text("수정");
				
				$('#modalMenuDiv').val(data[0].menu_div).prop("selected", true);
				$('#modalMenuCode').val(data[0].menu_code);
				$('#modalMenuMsgCode').val(data[0].msg_code);
				
				$(".modalMenuNameDiv").css("display","block");
				$(".modalMenuName").text(data[0].menu_name);
				
				if(data[0].use_yn != 2) {
					$('#modalMenuUse').prop("checked", true);
				} else {
					$('#modalMenuUse').prop("checked", false);
				}
				
				$('#modalMenuUrl').val(data[0].url);
				$('#modalMenuLevel').val(data[0].level).prop("selected", true);
				$('#modalMenuSort').val(data[0].sort);
				$('#modalMenuNote').val(data[0].note);
				$('#modalMenuIdx').val(data[0].menu_idx);
			},
			complete: function(response, textStatus) {
				$(".modalWarnText").hide();
				$('#menuModal').modal('show');
			}
		});
	});

	//삭제 버튼
	$("#menuDeleteBtn").click(function(){
		$('#menuDelModal').modal('show');
	});
	
	//메뉴 코드 검색 버튼
	$("#modalMenuSearchBtn").click(function(){
		var menu_code = $("#modalMenuCode").val();
		
		var dataObj = {
				menu_code: menu_code
		}
	});
	
	//메시지 코드 중복확인 버튼
	$("#modalMsgSearchBtn").click(function(){
		var msg_code = $("#modalMenuMsgCode").val();
		
		var dataObj = {
				msg_code: msg_code
		}
	});
});

function search() {
	var form = document.getElementById("menuForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("menuForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

//등록/수정 모달
function modalRegistBtn(){
	var menu_idx = $("#modalMenuIdx").val(), 
		menu_div = $("#modalMenuDiv").val(),
		menu_code = $("#modalMenuCode").val(),
		msg_code = $("#modalMenuMsgCode").val(),
		use_yn = ($("input:checkbox[name=modalMenuUse]").is(":checked") == true) ? 1 : 2,
		url = $("#modalMenuUrl").val(),
		level = $("#modalMenuLevel").val(),
		sort = $("#modalMenuSort").val(),
		note = $("#modalMenuNote").val();
	
	var dataObj = {
			menu_idx: Number(menu_idx),
			menu_div: Number(menu_div),
			menu_code: menu_code,
			msg_code: msg_code,
			use_yn: Number(use_yn),
			url: url,
			level: Number(level),
			sort: Number(sort),
			note: note
	}
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/menuRegist",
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
			url: "/menuModify",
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
	var menuIdx = $(":input:radio[name=selectMenuIdx]:checked").val();
	
	var dataObj = {
			menu_idx: Number(menuIdx)
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/menuDelete",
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
	
	$(".modal-title").text("메뉴 등록");
	$("#modalRegistBtn").text("등록");
	
	$('#modalMenuDiv').val("");
	$('#modalMenuCode').val("");
	$('#modalMenuMsgCode').val("");
	
	$(".modalMenuNameDiv").css("display","none");
	$(".modalMenuName").text("");
	
	$('#modalMenuUse').prop("checked", true);
	
	$('#modalMenuUrl').val("");
	$('#modalMenuLevel').val("");
	$('#modalMenuSort').val("");
	$('#modalMenuNote').val("");
	$('#modalMenuIdx').val("");
}