$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	var errCode = $("#errCode").val();
	
	if(errCode == 500){
		$(".modalWarnMsg").text("Elasticsearch의 상태를 확인하세요.");
		$(".modalWarnSubMsg").text("* Elasticsearch와 연결이 실패하였습니다.");
		
		$('#selfTestLogWarnModal').modal('show');
	} 
	
	$(".colorTd").parent().css("background-color", "#E7E2DD");
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("selfTestLogForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$('input:checkbox[name="selfTestLogType"]').click(function(){
		if($('input:checkbox[name="selfTestLogType"]:checked').length > 1 && $('input[id="all"]').is(":checked") && $(this).val() != 0){
			$('input:checkbox[id="all"]').prop("checked", false);
		} else if($('input:checkbox[name="selfTestLogType"]:checked').length < 1){
			$('input:checkbox[id="all"]').prop("checked", true);
		} else if($('input:checkbox[name="selfTestLogType"]:checked').length > 2){
			$('input:checkbox[id="all"]').prop("checked", true);
		}
	});
	
	$("#processChkBtn").click(function(){
		$('#dashboardProcessChkModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("selfTestLogForm");
	
	checkboxValue();

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("selfTestLogForm");
	
	document.getElementById("page").value = page;
	
	checkboxValue();
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("selfTestLogForm");
	var act = form.action;
	
	form.action = "/selfTestLogExcel";
	
	checkboxValue();
	
	form.submit();
	
	form.action = act;
}

function checkboxValue() {
	var chkValue = "";
	if($('input[id="all"]').is(":checked")){
		document.getElementById("selectSelfTestLogType").value = $('input[id="all"]').val();
	} else {
		if($('input[id="schedule"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="schedule"]').val())+",";
		}
		if($('input[id="manual"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="manual"]').val())+",";
		}
		
		document.getElementById("selectSelfTestLogType").value = chkValue;
	}
}

function modalProcessChkBtn(){
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/getProcessStatus",
		type: "POST",
		cache: false,
		dataType: "json",
		error: function(e){
			alert("프로세스 수동 검사에 실패하였습니다.");
			console.log("getProcessStatus err : "+e.responseText);
		},
		success: function(responseData) {
			var statusData = responseData.status;
			
			if ( statusData > 0 ){
				alert("프로세스 수동검사 성공.");
				window.location.reload();
			} else{
				alert("프로세스 수동검사 실패.\n ※ 프로세스를 확인해주세요."+"Reason>"+statusData);
				window.location.reload();
			}
		}
	});
}