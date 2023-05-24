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
		
		$('#systemLogWarnModal').modal('show');
	} 
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("systemLogForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$('input:checkbox[name="systemLogType"]').click(function(){
		if($('input:checkbox[name="systemLogType"]:checked').length > 1 && $('input[id="all"]').is(":checked") && $(this).val() != 0){
			$('input:checkbox[id="all"]').prop("checked", false);
		} else if($('input:checkbox[name="systemLogType"]:checked').length < 1){
			$('input:checkbox[id="all"]').prop("checked", true);
		} else if($('input:checkbox[name="systemLogType"]:checked').length > 2){
			$('input:checkbox[id="all"]').prop("checked", true);
		}
	});
});

function search() {
	var form = document.getElementById("systemLogForm");

	checkboxValue();
	
	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("systemLogForm");
	
	document.getElementById("page").value = page;
	
	checkboxValue();
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("systemLogForm");
	var act = form.action;
	
	form.action = "/systemLogExcel";
	
	form.submit();
	
	form.action = act;
}

function checkboxValue() {
	var chkValue = "";
	if($('input[id="all"]').is(":checked")){
		document.getElementById("selectSystemLogType").value = $('input[id="all"]').val();
	} else {
		if($('input[id="general"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="general"]').val())+",";
		}
		if($('input[id="start"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="start"]').val())+",";
		}
		if($('input[id="stop"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="stop"]').val())+",";
		}
		
		document.getElementById("selectSystemLogType").value = chkValue;
	}
}