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
	
	$.ajax({
		url: "/logCodeList",
		contentType: "application/json",
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			//select box 초기화
			$("#selectAdmLogDist").find("option").remove().end().append("<option value=''>"+ msgs.TX033 + "</option>");
			
			var codeData = result.codeList;
			var selectVer = $("#selectAdmLogDistValue").val();
			
			$.each(codeData, function(i){
				if(selectVer == codeData[i].msg_code){
					$("#selectAdmLogDist").append("<option value='"+codeData[i].key_code+"'selected='selected'>"+codeData[i].msg_code+"</option>");
				} else {
					$("#selectAdmLogDist").append("<option value='"+codeData[i].key_code+"'>"+codeData[i].msg_code+"</option>");
				}
			}); 
		}
	});
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("admLogForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
});

function search() {
	var form = document.getElementById("admLogForm");
	form.action = "/admLog";
	$("#admLogForm").attr("onsubmit", "return true");
	form.submit();
	return false;
}

function goPage(page) {
	var form = document.getElementById("admLogForm");
	form.action = "/admLog";
	$("#admLogForm").attr("onsubmit", "return true");
	document.getElementById("page").value = page;
	form.submit();
}

function doExcel() {
	var form = document.getElementById("admLogForm");
	form.action = "/admLogExcel";
	$("#admLogForm").attr("onsubmit", "return true");
	form.submit();
	return false;
}