//0: 등록, 1: 수정
var mode = 0;
$(function() {
	
	const columnIndex = 2; // 병합할 열 인덱스 (0: 첫 번째 열)
	let prevCell = null;
	let rowspan = 1;
	$("#mimeTypeTable tr").each(function () {
		const cell = $(this).find("td").eq(columnIndex);
		if (prevCell && cell.text() === prevCell.text()) {
			rowspan++;
			prevCell.attr("rowspan", rowspan);
			cell.hide(); // 현재 셀은 숨김
		} else {
			prevCell = cell;
			rowspan = 1;
		}
	});
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		 if (options['type'].toLowerCase() === "post") {
			 jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		 }
	});
	
	//수정시 검색
	$("#pageNumList, .tableDiv .form-control").change(function(){
		search();
	});
	
	//리스트 색상 초기화
	$(".colorTdGray").parent().css("background-color", "#e8e8e8");
	
	//등록 버튼 클릭 시
	$("#mimeTypeRegistBtn").click(function(){
		modalClear(0);
		$("#mimeTypeModal").modal("show");
	});
	
	//수정 버튼 클릭 시
	$("#mimeTypeModifyBtn").click(function(){
		modalClear(1);
		var idx = $(":input:radio[name=selectMimeTypeIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			const tr = idx.closest('tr');
			$("#modalMimeTypeIdx").val(idx.val());
			$("#modalGrpName").val(tr.find('td').eq(2).text());
			$("#modalMime").val(tr.find('td').eq(3).text());
			$("#mimeTypeModal").modal("show");
		}
	});
	
	//삭제 버튼 클릭 시
	$("#mimeTypeDeleteBtn").click(function(){
		var idx = $(":input:radio[name=selectMimeTypeIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{		
			//2025-09-26 수정			
			$("#deleteModal .modalDelSubMsg").text("*" + msgs.DI072);
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "mimeTypeDelete");
		}
	});
	
	//모달 등록 / 수정 버튼 클릭 시
	$("#modalRegistBtn").click(function(){
		var idx = $(":input:radio[name=selectMimeTypeIdx]:checked").val(),
		grp_name = $("#modalGrpName").val(),
		mime = $("#modalMime").val(),
		mode_text = (mode < 1) ? msgs.TX008 : msgs.TX009,
		url = (mode < 1) ?  "/mimeTypeRegist" : "/mimeTypeModify";
		var msg = msgs.TX103+" "+mode_text+" ("+msgs.TX102+" = "+grp_name+", "+msgs.TX103+" = "+mime+")";
		var dataObj = {
			idx: Number(idx),
			grp_name: grp_name,
			mime: mime,
			msg : msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "TEXT02_PATTERN", value : grp_name, min:1, max:32, text:msgs.TX102 },
			{ key : "MIME_PATTERN", value : mime, min:1, max:256, text:msgs.TX103 }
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
});
//삭제 확인 버튼 클릭 시
$(document).on('click', '#mimeTypeDelete', function() {
  	var idx = $(":input:radio[name=selectMimeTypeIdx]:checked").val(),
  	msg = msgs.TX103+msgs.TX010+" : "+msgs.TX103+" = "+idx;
  	var dataObj = {
		idx: Number(idx),
		mime_idx: Number(idx),
		msg : msg
	}
  	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/mimeTypeDelete",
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
	var form = document.getElementById("mimeTypeForm");
	document.getElementById("page").value = $("#page").val();
	form.submit();
}

//페이징
function goPage(page) {
	var form = document.getElementById("mimeTypeForm");
	document.getElementById("page").value = page;
	form.submit();
}

//모달 초기화
function modalClear( getMode ){
	mode = getMode;
	$(".modal-title").text(msgs.TX103+" "+(mode == 0 ? msgs.TX008 : msgs.TX009));
	$("#modalRegistBtn").text((mode == 0 ? msgs.TX008 : msgs.TX009));
	$('#modalGrpName').val("");
	$('#modalMime').val("");
	$('.modalWarnText span').text("");
	$(".modalWarnText").hide();
}