$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	//검색조건 보이는것 초기화
	if ( $("#selectHideBtn").val() > 0 ){
		$(".searchHideText").trigger("click");
	}
	
	var errCode = $("#errCode").val();
	if(errCode == 500){
		$(".modalWarnMsg").text(msgs.LO023);
		$(".modalWarnSubMsg").text(msgs.LO024);
		$('#securityLogWarnModal').modal('show');
	}
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#pageNumList").change(function(){
		var form = document.getElementById("securityLogForm");
		document.getElementById("page").value = $("#page").val();
		form.submit();
	});
	//log type
	$('input:checkbox[name="selectSecurityLogType"]').click(function(){
		if ( $(this).attr("id") == "all" && $(this).prop("checked")){
			$('input:checkbox[name="selectSecurityLogType"]:checked').prop("checked", false);
			$('#all').prop("checked", true);
		}
		if($('input:checkbox[name="selectSecurityLogType"]:checked').length > 1 && $('input[id="all"]').is(":checked") && $(this).val() != ''){
			$('#all').prop("checked", false);
		} else if($('input:checkbox[name="selectSecurityLogType"]:checked').length > 5){
			$('input:checkbox[name="selectSecurityLogType"]:checked').prop("checked", false);
			$('#all').prop("checked", true);
		}
		if ( $('input:checkbox[name="selectSecurityLogType"]:checked').length == 0 ){
			$('#all').prop("checked", true);
		}
	});
	//log level
	$('input:checkbox[name="securityLogLevel"]').click(function(){
		if ( $(this).attr("id") == "logAll" && $(this).prop("checked")){
			$('input:checkbox[name="securityLogLevel"]:checked').prop("checked", false);
			$('#logAll').prop("checked", true);
		}
		if($('input:checkbox[name="securityLogLevel"]:checked').length > 1 && $('#logAll').is(":checked") && $(this).val() != ''){
			$('#logAll').prop("checked", false);
		} else if($('input:checkbox[name="securityLogLevel"]:checked').length > 4){
			$('input:checkbox[name="securityLogLevel"]:checked').prop("checked", false);
			$('#logAll').prop("checked", true);
		}
		
		if ( $('input:checkbox[name="securityLogLevel"]:checked').length == 0 ){
			$('#logAll').prop("checked", true);
		}
	});
	
	// Code list change
	$("#selectSecurityLogCodeType").change(function(){
		var value = $(this).val();
		$("#selectSecurityLogCodeGte").val("");
		$("#selectSecurityLogCodeLte").val("");
		$("#selectSecurityLogCodeGte").prop('disabled', true);
		$("#selectSecurityLogCodeLte").prop('disabled', true);
		switch(value){
			case "-1" :
				$("#selectSecurityLogCodeGte").prop('disabled', false);
				$("#selectSecurityLogCodeLte").prop('disabled', false);
			break;
			default :
				if( value != "0"){
					var valueStr = value.split(",");
					$("#selectSecurityLogCodeGte").val(valueStr[0]);
					$("#selectSecurityLogCodeLte").val(valueStr.length < 2 ? valueStr[0] : valueStr[1]);
				}
			break;
		}
	});
});

function search() {
	var form = document.getElementById("securityLogForm");
	form.action = "/securityLog";
	$("#securityLogForm").attr("onsubmit", "return true");
	$("#selectSecurityLogCodeGte").prop('disabled', false);
	$("#selectSecurityLogCodeLte").prop('disabled', false);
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