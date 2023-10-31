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
		
		var form = document.getElementById("tableEventSyncForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
});

function search() {
	//var form = document.getElementById("tableEventSyncForm");
	
	tableEventSyncSearch();
	
	//form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("tableEventSyncForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("tableEventSyncForm");
	
	form.action = "/table_event_sync_Excel";
	
	form.submit();

	return false;
}

/**
 * 테이블 명 검색 시 정규식 체크 
 */
function tableEventSyncSearch(){
	
	// modal 호출 시 빨리 닫히는 현상 방지하기 위함
	event.stopPropagation();
    event.preventDefault();
    
	var tableEvent = $("#selectTableEvent").val();
	
	var dataObj = {
		tableEvent: tableEvent
	}
	
	var objArr = [
		{ key: "TEXT_PATTERN", value: tableEvent, min:1, max:32, text: "테이블명" }
	];
	
    
    if(!tableEvent){
		
		$(".modalWarnMsg").text("* 테이블명을 입력해주세요.");
		$(".modalWarnSubMsg").text("* 동기화 로그 검색 시 테이블명을 입력해주세요.");
			
		$('#tableEventWarnModal').modal('show'); 
		
	}else{
		$.ajax({
			url: "/table_event_sync",
			contentType: "application/json; charset=utf-8",
			type: "GET",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("tableEventSearch err : "+e.responseText);
			},
			success: function(responseData){	
				var myJObject = eval(responseData);
				var result = myJObject.result;
										    
				if(result == "success"){
					alert("테이블명 검색에 성공하였습니다.");
					window.location.reload();
				} else {
					alert("테이블명 검색에 실패하였습니다.");
				}
			}
		});
	}
	
}