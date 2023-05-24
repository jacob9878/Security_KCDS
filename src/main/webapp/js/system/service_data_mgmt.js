$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$(".colorTd1").parent().css("background-image", "linear-gradient(90deg, #f08435, #f1f0e8 30%)");
	$(".colorTd2").parent().css("background-image", "linear-gradient(90deg, #7f4d28, #f1f0e8 30%)");
	$(".colorTd3").parent().css("background-image", "linear-gradient(90deg, #f08435, #e9eff1 30%)");
	$(".colorTd4").parent().css("background-image", "linear-gradient(90deg, #7f4d28, #e9eff1 30%)");
	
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

