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
		
		$('#restfulLogWarnModal').modal('show');
	} 
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		var form = document.getElementById("restfulLogForm");
		
		document.getElementById("page").value = page;
		document.getElementById("listCount").value = listCount;
		form.submit();
	});
	
	$("#processChkBtn").click(function(){
		$('#dashboardProcessChkModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("restfulLogForm");
	form.submit();
	return false;
}

function goPage(page) {
	var form = document.getElementById("restfulLogForm");
	document.getElementById("page").value = page;
	form.submit();
}

function doExcel() {
	var form = document.getElementById("restfulLogForm");
	var act = form.action;
	form.action = "/restfulLogExcel";
	form.submit();
	
	form.action = act;
}
