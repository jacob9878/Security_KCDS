
//0: 등록, 1: 수정
var mode = 0;
$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		 if (options['type'].toLowerCase() === "post") {
			 jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		 }
	});
	
	
});

//검색
function search() {
	var form = document.getElementById("mimeTypeForm");
	form.submit();
}