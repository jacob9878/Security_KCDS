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
      
      $('#systemLogWarnModal').modal('show');
   }/*else if(errCode == 404){
	  $(".modalWarnMsg").text("Elasticsearch의 index가 없습니다.");
      $(".modalWarnSubMsg").text("* na-proxy 상태를 확인해주세요.");
      
      $('#systemLogWarnModal').modal('show');
   }*/
   
   $(".colorTdH").parent().css("background-color", "#f1f0e8");
   $(".colorTdN").parent().css("background-color", "#e9eff1");
   
   $("#pageNumList").change(function(){
      var page = $("#page").val(),
         listCount = $("#pageNumList option:selected").val();
      
      var form = document.getElementById("systemLogForm");
      
      document.getElementById("page").value = page;
      
      form.submit();
   });
   
   // type checkbox 
   //전체 체크용 이벤트
   $('input:checkbox[id="all"]').click(function(){
	   
	  // 전체 체크 시 모든 type 요소의 체크박스에 체크 
      if($(this).is(':checked') ){
         $('input:checkbox[name="systemLogType"]').prop("checked", true);
      }
      // 전체 체크 해제 시 모든 type 요소의 체크박스에 체크 해제
      else{
         $('input:checkbox[name="systemLogType"]').prop("checked", false);
      }
   });
   
   //개별 선택용 이벤트
   $('input:checkbox[name="systemLogType"]').click(function(){
      var checkLen = $('input:checkbox[name="systemLogType"]:checked').length,
         maxLen = $('input:checkbox[name="systemLogType"]').length;

	  // 로그 타입의 요소들의 개수와 체크한 로그타입 요소 갯수가 동일할 때 자동으로 전체 체크
      if ( checkLen == maxLen){
         $('input:checkbox[id="all"]').prop("checked", true);
      }
      else{
         $('input:checkbox[id="all"]').prop("checked", false);
      }
   });
   
   // Level checkbox 
   // 전체 체크용 이벤트 
   // 전체 체크 시 모든 level 요소의 체크박스에 체크 
   $('input:checkbox[id="level_all"]').click(function(){
      if($(this).is(':checked') ){
         $('input:checkbox[name="systemLogLevel"]').prop("checked", true);
      }
      // 전체 체크 해제 시 모든 level 요소의 체크박스에 체크 해제
      else{
         $('input:checkbox[name="systemLogLevel"]').prop("checked", false);
      }
   });
   
   //개별 선택용 이벤트
   $('input:checkbox[name="systemLogLevel"]').click(function(){
      var checkLen = $('input:checkbox[name="systemLogLevel"]:checked').length,
         maxLen = $('input:checkbox[name="systemLogLevel"]').length;

      if ( checkLen == maxLen){
         $('input:checkbox[id="level_all"]').prop("checked", true);
      }
      else{
         $('input:checkbox[id="level_all"]').prop("checked", false);
      }
   });
});

function search() {
	var form = document.getElementById("systemLogForm");
	logTypeCheckboxValue();
	logLevelCheckboxValue();
	$("#systemLogForm").attr("onsubmit", "return true");
	form.submit();
	return false;
}

function goPage(page) {
   var form = document.getElementById("systemLogForm");
   
   document.getElementById("page").value = page;
   
   logTypeCheckboxValue();
   logLevelCheckboxValue();
   
   form.submit();
}

function doExcel() {
   var form = document.getElementById("systemLogForm");
   var act = form.action;
   
   form.action = "/systemLogExcel";
   
   form.submit();
   
   form.action = act;
}

function logTypeCheckboxValue() {
   var logTypeChkValue = "";
   if($('input[id="all"]').is(":checked")){
      document.getElementById("selectSystemLogType").value = $('input[id="all"]').val();
   } else {
      if($('input[id="general"]').is(":checked")) {
         logTypeChkValue += Number($('input:checkbox[id="general"]').val())+",";
      }
      if($('input[id="start"]').is(":checked")) {
         logTypeChkValue += Number($('input:checkbox[id="start"]').val())+",";
      }
      if($('input[id="stop"]').is(":checked")) {
         logTypeChkValue += Number($('input:checkbox[id="stop"]').val())+",";
      }
      
      document.getElementById("selectSystemLogType").value = logTypeChkValue;
   }
}

function logLevelCheckboxValue(){
   var logLevelChkValue = "";
   if($('input[id="level_all"]').is(":checked")){
      document.getElementById("selectSystemLogLevel").value = $('input[id="level_all"]').val();
      console.log(document.getElementById("selectSystemLogLevel").value);
   }else{
      if($('input[id="info"]').is(":checked")){
         logLevelChkValue += Number($('input:checkbox[id="info"]').val())+",";
      }
      if($('input[id="debug"]').is(":checked")){
         logLevelChkValue += Number($('input:checkbox[id="debug"]').val())+",";
      }
      if($('input[id="warning"]').is(":checked")){
         logLevelChkValue += Number($('input:checkbox[id="warning"]').val())+",";
      }
      if($('input[id="error"]').is(":checked")){
         logLevelChkValue += Number($('input:checkbox[id="error"]').val())+",";
      }
      if($('input[id="packet"]').is(":checked")){
         logLevelChkValue += Number($('input:checkbox[id="packet"]').val())+",";
      }
      document.getElementById("selectSystemLogLevel").value = logLevelChkValue;   
   }
}