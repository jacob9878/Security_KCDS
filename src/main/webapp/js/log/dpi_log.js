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
      $("#warnModal2 .modalWarnMsg").text(msgs.LO023);
      $("#warnModal2 .modalWarnSubMsg").text(msgs.LO024);
      $('#warnModal2').modal('show');
   }
   
   $(".colorTdH").parent().css("background-color", "#f1f0e8");
   $(".colorTdN").parent().css("background-color", "#e9eff1");
   
   $("#pageNumList").change(function(){
      search();
   });
   
   //log type
	$('input:checkbox[name="selectType"]').click(function(){
		checkboxAll( $(this), "Type");
	});
	//log level
	$('input:checkbox[name="selectLevel"]').click(function(){
		checkboxAll( $(this), "Level");
	});
	
	//log code
	$('input:checkbox[name="selectCode"]').click(function(){
		checkboxAll( $(this), "Code");
	});
	//excel download
	$("#dpiLogExportBtn").click(function(){
		$("#dpiLogForm").attr("onsubmit", "return true");
		$('input[name="exportTag"]').val(true);
		$("#dpiLogForm").submit();
	});
});
//전체 체크박스 선택 이벤트 처리
function checkboxAll( $this,  name ){
	var allId = "all"+name;
	var selectName = "select"+name;
	if ( $this.attr("id") == allId && $this.prop("checked")){
		$('input:checkbox[name="'+selectName+'"]:checked').prop("checked", false);
		$('#'+allId ).prop("checked", true);
	}
	if($('input:checkbox[name="'+selectName+'"]:checked').length > 1 && $('#'+allId).is(":checked") && $this.val() != ''){
		$('#'+allId).prop("checked", false);
	} else if($('input:checkbox[name="'+selectName+'"]:checked').length == ($('input:checkbox[name="'+selectName+'"]').length-1)){
		$('input:checkbox[name="'+selectName+'"]:checked').prop("checked", false);
		$('#'+allId).prop("checked", true);
	}
	if ( $('input:checkbox[name="'+selectName+'"]:checked').length == 0 ){
		$('#'+allId).prop("checked", true);
	}
}

function search() {
	$("#dpiLogForm").attr("onsubmit", "return true");
	$('input[name="exportTag"]').val(false);
	$("#dpiLogForm").submit();
	return false;
}

function goPage(page) {
   document.getElementById("page").value = page;
   search();
}