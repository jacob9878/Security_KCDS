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
		
		var form = document.getElementById("antivirusForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//등록 버튼
	$("#antivirusRegistBtn").click(function(){
		$('#antivirusModal').modal('show');
	});

	//수정 버튼
	$("#antivirusModifyBtn").click(function(){
		var idx = $(":input:radio[name=selectAntivirusIdx]:checked").val();
		
		var dataObj = {
				idx: Number(idx)
		}
		
		$.ajax({
			url: "/antivirusModifyView",
			contentType: "application/json; charset=utf-8",
			data: JSON.stringify(dataObj),
			type: "POST",
			error: function(e){
				console.log("antivirusModifyView err : "+e.responseText);
			},
			success: function(data){
				mode = 1;
				
				$(".modal-title").text("백신 정보 수정");
				$("#modalRegistBtn").text("수정");
				
				$('#modalAntivirusDist').val(data[0].name).prop("selected", true);
				$('#modalAntivirusDist').attr('disabled', true);

				if(data[0].use_yn != 0) {
					$('#modalAntivirusUse').prop("checked", true);
				} else {
					$('#modalAntivirusUse').prop("checked", false);
				}
				
				$('#modalAntivirusIp').val(data[0].ip);
				$('#modalAntivirusPort').val(data[0].port);
				$('#modalAntivirusUrl').val(data[0].url);
				$('#modalAntivirusId').val(data[0].id);
				$('#modalAntivirusIdx').val(data[0].idx);
			},
			complete: function(response, textStatus) {
				$(".modalWarnText").hide();
				$('#antivirusModal').modal('show');
			}
		});
	});

	//삭제 버튼
	$("#antivirusDeleteBtn").click(function(){
		$('#antivirusDelModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("antivirusForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("antivirusForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("antivirusForm");
	
	form.action = "/antivirusExcel";
	
	form.submit();

	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var idx = $("#modalAntivirusIdx").val(),
		name = $("#modalAntivirusDist option:selected").val(),
		use_yn = ($("input:checkbox[name=modalAntivirusUse]").is(":checked") == true) ? 1 : 2,
		ip = $("#modalAntivirusIp").val(),
		port = $("#modalAntivirusPort").val(),
		url = $("#modalAntivirusUrl").val(),
		id = $("#modalAntivirusUrl").val(),
		pswd = $("#modalAntivirusPswd").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (use_yn < 1) ? "미사용" : "사용",
		msg = "백신 관리 "+mode_text+" : 백신명 = "+name+", 사용여부 = "+useyn_text+", IP = "+ip+", PORT = "+port+", URL = "+url+", ID = "+id;
	
	var encPswd = CryptoJS.SHA512(pswd);
	
	var dataObj = {
			idx: Number(idx),
			name: name,
			use_yn: Number(use_yn),
			ip: ip,
			port: Number(port),
			url: url,
			id: id,
			pswd: encPswd.toString(),
			msg: msg
	}
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/AntivirusRegist",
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
			url: "/antivirusModify",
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
	var idx = $(":input:radio[name=selectAntivirusIdx]:checked").val(),
		name = $(":input:radio[name=selectAntivirusIdx]:checked").parent().parent().children().eq(2).text(),
		msg = "백신 삭제 : 백신명 = "+name;
	
	var dataObj = {
			idx: Number(idx),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/antivirusDelete",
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