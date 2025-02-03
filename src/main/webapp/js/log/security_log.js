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
		
		$('#securityLogWarnModal').modal('show');
	}
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("securityLogForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$('input:checkbox[name="securityLogType"]').click(function(){
		if($('input:checkbox[name="securityLogType"]:checked').length > 1 && $('input[id="all"]').is(":checked") && $(this).val() != 0){
			$('input:checkbox[id="all"]').prop("checked", false);
		} else if($('input:checkbox[name="securityLogType"]:checked').length < 1){
			$('input:checkbox[id="all"]').prop("checked", true);
		} else if($('input:checkbox[name="securityLogType"]:checked').length > 5){
			$('input:checkbox[id="all"]').prop("checked", true);
		}
	});
});

function search() {
	var form = document.getElementById("securityLogForm");
	form.action = "/securityLog";
	$("#securityLogForm").attr("onsubmit", "return true");
	checkboxValue();
	form.submit();
	return false;
}

function goPage(page) {
	var form = document.getElementById("securityLogForm");
	form.action = "/securityLog";
	$("#securityLogForm").attr("onsubmit", "return true");
	document.getElementById("page").value = page;
	checkboxValue();
	form.submit();
}

function doExcel() {
	var form = document.getElementById("securityLogForm");
	form.action = "/securityLogExcel";
	$("#securityLogForm").attr("onsubmit", "return true");
	checkboxValue();
	form.submit();
	return false;
}

function checkboxValue() {
	var chkValue = "";
	if($('input[id="all"]').is(":checked")){
		document.getElementById("selectSecurityLogType").value = $('input[id="all"]').val();
	} else {
		if($('input[id="general"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="general"]').val())+",";
		}
		if($('input[id="unauthorized_access"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="unauthorized_access"]').val())+",";
		}
		if($('input[id="accept"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="accept"]').val())+",";
		}
		if($('input[id="establish"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="establish"]').val())+",";
		}
		if($('input[id="packet"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="packet"]').val())+",";
		}
		if($('input[id="disconnect"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="disconnect"]').val())+",";
		}
		
		document.getElementById("selectSecurityLogType").value = chkValue;
	}
}