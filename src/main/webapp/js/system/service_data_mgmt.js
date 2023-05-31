$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$(".colorTd1").parent().css("background-color", "#f1f0e8");
	$(".colorTd1").css("color", "#f08435");
	$(".colorTd1").css("font-weight", "600");
	$(".colorTd2").parent().css("background-color", "#f1f0e8");
	$(".colorTd2").css("color", "#7f4d28");
	$(".colorTd2").css("font-weight", "600");
	$(".colorTd3").parent().css("background-color", "#e9eff1");
	$(".colorTd3").css("color", "#f08435");
	$(".colorTd3").css("font-weight", "600");
	$(".colorTd4").parent().css("background-color", "#e9eff1");
	$(".colorTd4").css("color", "#7f4d28");
	$(".colorTd4").css("font-weight", "600");
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("ServiceDataMgmtForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
});

function search() {
	var form = document.getElementById("ServiceDataMgmtForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("ServiceDataMgmtForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

