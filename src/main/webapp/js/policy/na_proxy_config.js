$(document).ready(function (){
	var proxyTabName = "#naproxy";
	var mTab = $(".nav.menu-tab > .nav-item");
	
	if($("#naProxyConfigTab").val()==proxyTabName){
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		
		$(mTab.eq(1)).addClass("active");
		$(mTab.eq(1)).children().addClass("active");
		
		$("#commonproxy").removeClass("show active in");
		$("#commonproxy").hide();
		$("#cdsproxy").removeClass("show active in");
		$("#cdsproxy").hide();
		
		$(proxyTabName).addClass("show active in");
		$(proxyTabName).show();
		$('#tabId').val(proxyTabName);
	} 
});
$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#naPageNumList").change(function(){
		var page = $("#naPage").val(),
			listCount = $("#naPageNumList option:selected").val();
		
		var form = document.getElementById("naProxyForm");
		
		document.getElementById("naPage").value = page;
		
		form.submit();
	});
});

function nasearch() {
	var form = document.getElementById("naProxyForm");

	var selectTab = $('#tabId').val();
		
	document.getElementById('naProxyConfigTab').value = selectTab;
	
	form.submit();

	return false;
}

function naGoPage(page) {
	var form = document.getElementById("naProxyForm");
	
	var selectTab = $('#tabId').val();
	
	document.getElementById("naPage").value = page;
	document.getElementById('naProxyConfigTab').value = selectTab;
	
	form.submit();
}