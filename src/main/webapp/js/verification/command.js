//0: 등록, 1: 수정
var mode = 0;
$(function() {
	
	const columnIndex = 2; // 병합할 열 인덱스 (0: 첫 번째 열)
	let prevCell = null;
	let rowspan = 1;
	$("#commandTable tr").each(function () {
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
	$("#commandRegistBtn").click(function(){
		modalClear(0);
		$("#commandModal").modal("show");
	});
	
	//수정 버튼 클릭 시
	$("#commandModifyBtn").click(function(){
		modalClear(1);
		var idx = $(":input:radio[name=selectCommandIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			const tr = idx.closest('tr');
			$("#modalCommandIdx").val(idx.val());
			$("#modalCommand").val(tr.find('td').eq(2).text());
			$("#modalOptions").val(tr.find('td').eq(3).text());
			$("#commandModal").modal("show");
		}
	});
	
	//삭제 버튼 클릭 시
	$("#commandDeleteBtn").click(function(){
		var idx = $(":input:radio[name=selectCommandIdx]:checked");
		
		// 선택된 radio의 row 찾기
		var row = idx.closest("tr")
		
		// 그 row 안에서 name='deletable' 찾기
		var deletable = row.find("input[name='deletable']").val();
		
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
			return;
		}
		
		if (deletable === "0") {
			$("#warnModal .modalWarnSubMsg").text(msgs.DI056);
			$("#warnModal").modal("show");
			return;
		}	
		
		else{
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "commandDelete");
		}
		
	});
	
	//모달 등록 / 수정 버튼 클릭 시
	$("#modalRegistBtn").click(function(){
		var idx = $(":input:radio[name=selectCommandIdx]:checked").val(),
		command = $("#modalCommand").val(),
		options = $("#modalOptions").val(),
		mode_text = (mode < 1) ? msgs.TX008 : msgs.TX009,
		url = (mode < 1) ?  "/commandRegist" : "/commandModify";
		var msg = msgs.TX205+" "+mode_text+" ("+msgs.TX205+" = "+command+", "+msgs.TX139+" = "+options+")";
		var dataObj = {
			idx: Number(idx),
			command: command,
			options: options,
			msg : msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "COMMAND_PATTERN", value : command, min:1, max:32, text:msgs.TX205 },
			{ key : "OPTIONS_PATTERN", value : options, min:1, max:256, text:msgs.TX139 }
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
$(document).on('click', '#commandDelete', function() {
  	var idx = $(":input:radio[name=selectCommandIdx]:checked").val(),
  	msg = msgs.TX205+msgs.TX010+" : "+msgs.TX205+" = "+idx;
  	var dataObj = {
		idx: Number(idx),
		msg : msg
	}
  	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/commandDelete",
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
	var form = document.getElementById("commandForm");
	document.getElementById("page").value = $("#page").val();
	form.submit();
}

//페이징
function goPage(page) {
	var form = document.getElementById("commandForm");
	document.getElementById("page").value = page;
	form.submit();
}

//모달 초기화
function modalClear( getMode ){
	mode = getMode;
	$(".modal-title").text(msgs.TX205+" "+(mode == 0 ? msgs.TX008 : msgs.TX009));
	$("#modalRegistBtn").text((mode == 0 ? msgs.TX008 : msgs.TX009));
	$('#modalOptions').val("");
	$('#modalCommand').val("");
	$('.modalWarnText span').text("");
	$(".modalWarnText").hide();
}