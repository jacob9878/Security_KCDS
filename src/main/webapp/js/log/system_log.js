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
   if(errCode == 400){
      $(".modalWarnMsg").text(msgs.DI092);
      $(".modalWarnSubMsg").text(msgs.DI093);
      $('#systemLogWarnModal').modal('show');
   }
   else if(errCode == 500){
      $(".modalWarnMsg").text(msgs.LO023);
      $(".modalWarnSubMsg").text(msgs.LO024);
      $('#systemLogWarnModal').modal('show');
   }
   
   $(".colorTdH").parent().css("background-color", "#f1f0e8");
   $(".colorTdN").parent().css("background-color", "#e9eff1");
   
   $("#pageNumList").change(function(){
      search();
   });

   //개별 선택용 이벤트
   $('input:checkbox[name="selectSystemLogType"]').click(function(){
      checkboxAll($(this), "Type");
   });
   
   //개별 선택용 이벤트
   $('input:checkbox[name="selectSystemLogLevel"]').click(function(){
      checkboxAll($(this), "Level");
   });
});

function search() {
	$("#systemLogForm").attr("onsubmit", "return true");
	$("#systemLogForm").attr('action', '/systemLog');
	$("#systemLogForm").submit();
	return false;
}

function goPage(page) {
   document.getElementById("page").value = page;
   search();
}

function doExcel() {
	$("#systemLogForm").attr("onsubmit", "return true");
	$("#systemLogForm").attr('action', '/systemLogExcel');
	$("#systemLogForm").submit();
}
//전체 체크박스 선택 이벤트 처리
function checkboxAll( $this,  name ){
	var allId = "all"+name;
	var selectName = "selectSystemLog"+name;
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