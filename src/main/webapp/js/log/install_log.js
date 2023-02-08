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
		
		var form = document.getElementById("installLogForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
});

function search() {
	var form = document.getElementById("installLogForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("installLogForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("installLogForm");
	
	form.action = "/installLogExcel";
	
	form.submit();

	return false;
}
