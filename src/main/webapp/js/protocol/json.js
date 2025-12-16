//0: 등록, 1: 수정
var mode = 0;
// 1. document.ready 
$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	//uri 리스트 선택시 json schema 조회
	$("input[name=selectUriIdx]").change(function(){
		search_json();
	}); 
	
	//schema 리스트 선택시 schema 조회
	$("input[name=selectSchemaIdx]").change(function(){
		var schema = $(this).closest('tr').find('td').eq(6).text();
		$("#jsonSchemaTextArea").val(schema);
	    // scrollHeight (스크롤바를 포함한 실제 콘텐츠 높이)를 textarea의 높이로 설정
	    $("#jsonSchemaTextArea").css('height', ($("#jsonSchemaTextArea")[0].scrollHeight+10) + 'px');
	}); 
	
	//uri selectbox 변경 시
	$("#modalJsonUri").change(function(){
		if($(this).val() == 1){	// '사용자 입력' 선택한 경우 : 직접 URI 입력 가능하게 show 
			$(".modalJsonUriInputDiv").show();
		}else{				// '전체' 선택한 경우 : 'ALL' 입력
			$(".modalJsonUriInputDiv").hide();
		}
	});
	
	//URI 관리 탭 내에서 리스트 영역 내 등록 버튼 클릭시 팝업 호출
	$("#jsonUriRegistBtn").click(function(){
		modalClearJson(0, msgs.TX140);
		$('#jsonUriModal').modal('show');
	});
	
	// uri 수정 버튼 클릭 시
	$("#jsonUriModifyBtn").click(function(){
		modalClearJson(1, msgs.TX140);
		//필수 값 체크
		var idx = $("input[name=selectUriIdx]:checked"); 
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			const tr = idx.closest('tr');
			var uriType = tr.find('td').eq(2).text();
			if ( uriType == "ALL" ){
				$("#modalJsonUri").val(0);
			}
			else{
				$("#modalJsonUri").val(1);
			}
			$("#modalJsonUriInput").val(uriType);
			$("#modalJsonUriNote").val(tr.find('td').eq(3).text());
			$("#jsonUriModal").modal('show');
		}
	});
	
	// uri 삭제버튼 클릭시
	$("#jsonUriDeleteBtn").click(function(){
		//필수 값 체크
		var uri_idx = $("input[name=selectUriIdx]:checked");
		if ( uri_idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "jsonUriDelete");
		}
	});
	
	// uri 등록/수정 확인버튼 클릭 시
	$("#modalJsonUriRegistBtn").click(function(){
		var version_idx = $("#version_idx").val(),
			uri_key = $("input[name='selectUriIdx']:checked").val(), 		
			uriType = $("#modalJsonUri option:selected").val(),
			uri = (uriType == 0 ? "ALL" : $("#modalJsonUriInput").val()),			
			note = $("#modalJsonUriNote").val(),							
			modeText = $(this).text(),
			jsonUriUrl = mode > 0 ? "/jsonUriModify" : "/jsonUriRegist",
			msg = msgs.PT007+" "+msgs.TX140+" "+modeText+" : "+msgs.TX140+" = "+uri+", "+msgs.TX024+" = "+note;	// 메시지 
		
		var dataObj = {
				version_idx: Number(version_idx),	// 프로토콜 버전 
				uri_key: Number(uri_key),			// idx(uri_key)
				uri: uri,							// * URI (사용자 입력)
				note: note,							// 비고 
				msg: msg							// 메시지 
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "TEXT_PATTERN", value : note, required:false, min:0, max:256, text:"비고" }
	 	];
	 	//전체가 아닌 경우 처리
		if (uriType >0 ){
			var obj = { key : "URI_PATTERN", value : uri, min:1, max:32, text:"URI" };
			objArr.push(obj);
		}
		var retObj = nullChk(objArr);
		if (!retObj.ret){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			return;
		}
		
		retObj = validChk(objArr);
		if (!retObj.ret){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			return;
	    }
	    
	    $.ajax({
			contentType: "application/json; charset=utf-8",
			url: jsonUriUrl,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("Json URI modify err : "+e.responseText);
		   		alert(modeText+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(modeText+msgs.AL001);
			   		$("#jsonUriModal").modal("hide");
			   		search_json();
			   	}else if(result == "all"){ 
					alert(msgs.TX140+" "+msgs.TX036+msgs.TX151+msgs.DI025);
			   	}else {
			   		alert(modeText+msgs.AL002);
				}
			}
		});
	});
	
	
	//schema 등록 버튼 클릭 시
	$("#jsonSchemaRegistBtn").click(function(){
		modalClearJson(0, msgs.TX148);
		var uriKey = $("input[name='selectUriIdx']:checked");
		if ( uriKey.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX140+msgs.DI024);
			$("#warnModal").modal("show");
		}
		else{
			$('#jsonSchemaModal').modal('show');
		}
	});
	
	// schema 수정 버튼 클릭 시,
	$("#jsonSchemaModifyBtn").click(function(){
		modalClearJson(1, msgs.TX148);
		var uriKey = $("input[name='selectUriIdx']:checked");
		if ( uriKey.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX140+msgs.DI024);
			$("#warnModal").modal("show");
		}
		else{
			//필수 값 체크
			var idx = $("input[name=selectSchemaIdx]:checked"); 
			if ( idx.length === 0 ){
				$("#warnModal .modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
				$("#warnModal").modal("show");
			}
			else{
				const tr = idx.closest('tr');
				$("#modalJsonSchemaKeyPath").val(tr.find('td').eq(2).text());
				$("#modalJsonSchemaValue").val(tr.find('td').eq(3).text());
				if ( tr.find('td').eq(3).text() == msgs.TX100 ){ // unused
					$("#modalJsonSchemaUse").prop("checked", false);
				}
				$("#modalJsonSchemaTextarea").val(tr.find('td').eq(6).text());
				$('#jsonSchemaModal').modal('show');
			}
		}
	});
	
	// schema 삭제버튼 클릭시
	$("#jsonSchemaDeleteBtn").click(function(){
		//필수 값 체크
		var uri_idx = $("input[name=selectSchemaIdx]:checked");
		if ( uri_idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "jsonSchemaDelete");
		}
	});
	
	// schema 등록/수정 확인버튼 클릭 시
	$("#modalJsonSchemaRegistBtn").click(function(){
		var uri_key = $("input[name=selectUriIdx]:checked").val();
		var version_idx = $("#version_idx").val();
		var idx = $("input[name=selectSchemaIdx]:checked").val();
		var json_path = $("#modalJsonSchemaKeyPath").val();
		var match_value = $("#modalJsonSchemaValue").val();
		var schema = $("#modalJsonSchemaTextarea").val();
		var use_yn = ($("input:checkbox[name=modalJsonSchemaUse]").is(":checked") == true) ? 1 : 0;
		var useText = (use_yn == 1) ? msgs.TX099 : msgs.TX100;
		var modeText = $(this).text();
		var schemaUrl = mode < 1 ? "/jsonSchemaRegist":"/jsonSchemaModify";
		var msg = msgs.PT007+" "+msgs.TX148+modeText+" [idx="+idx+", "+msgs.TX149+json_path+
				  ", "+msgs.TX122+useText+", "+msgs.TX098+match_value+", "+msgs.TX148+schema+"]";
		
		var objArr = [{key : "JSON_PATH_PATTERN", value : json_path, min:1, max:32, text:"KeyPath" }];
		var retObj = nullChk(objArr);
		if (!retObj.ret){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			return;
		}
		retObj = validChk(objArr);
		if (!retObj.ret){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			return;
	    }
		
		const dataObj = {
			idx : Number(idx),
			version_idx : Number(version_idx),
			uri_key : Number(uri_key),
			json_path : json_path,
			match_value : match_value,
			schema : schema,
			use_yn : Number(use_yn),
			msg : msg
		}
		
		console.log(dataObj);
		$.ajax({
			url: schemaUrl,
			contentType: "application/json",
			data: JSON.stringify(dataObj),
			type: "POST",
			dataType: "json",
			error: function(e){
				var response = JSON.parse(e.responseText);
				console.log("에러: " + response.message);
		   		alert(modeText+msgs.AL002);
			},
			success: function(response){
		 		// 서버로부터 반환된 JSON 스키마를 화면에 표시
        		if(response.result === "success") {
		   			alert(modeText+msgs.AL001);
					$("#jsonSettingModal").modal("hide");
					search_json();
				}else if(response.result === "fail") {
		   			alert(modeText+msgs.AL002);
					$("#validate_result").text(response.report);
				}else{
		   			alert(modeText+msgs.AL002);
					$("#validate_result").text(response.report);
				}	
			}
		});
	});
	
	// schema 생성 시 발생하는 이벤트 처리
	$("#modalJsonSchemaCreateBtn").click(function(){
		var json_data = $("#modalJsonTextarea").val();
	 	if(json_data == ""){
			alert("json 데이터를 입력해주세요.");
        	return false; // 이벤트 전파를 중단
		}
		else{
			const foward_json_data = {
				json_data : json_data 
				
			}
			$.ajax({
				contentType: "application/json; charset=utf-8",
	        	url: "/createJsonSchema",
	       	 	type: "POST",
				dataType: "json",
				data: JSON.stringify(foward_json_data),
				success: function(responseData) {
					var result = responseData.result;
					 if(result == "success"){
						var schema = responseData.schema_data;
						$("#modalJsonSchemaTextarea").val(schema);
					 } else{
						alert("데이터가 올바르지 않습니다."); 
					 }
				},
				error: function(e){
					console.log("error content : " + e.responseText);
				}			
			});
		}
	});
	
	//도움말
	$("#msgInfoBtn").click(function(){	
		 const link = document.createElement('a');
         link.href = '/css/download/KCDS-GUARD JSON관리 운용 메뉴얼.docx';
         link.download = 'KCDS-GUARD JSON관리 운용 메뉴얼.docx';
         link.click();
	});
	
	//테스트 버튼 클릭
	$("#jsonUriTestBtn").click(function(){	
		 var uriKey = $("input[name='selectUriIdx']:checked");
		if ( uriKey.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX140+msgs.DI024);
			$("#warnModal").modal("show");
		}
		else{
			$('#jsonSchemaTestModal').modal('show');
		}
	});
	
	//json 데이터 테스트
	$("#modalJsonSchemaTestBtn").click(function(){	
		$("#jsonDataValidTextarea").text("");
		var version_idx = $("#version_idx").val();
		var json = $("#modalJsonTest").val();
		var schema = "";
		
		var dataObj ={
			version_idx : version_idx,
			json : json,
			schema : schema
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
	       	url: "/jsonSchemaTest",
	       	type:"POST",
	       	dataType: "json",
	       	data: JSON.stringify(dataObj),
	       	success: function(responseData) {
				 var result = responseData.result;
				 if(result == "success"){
					 alert(msgs.TX153+msgs.AL001);
				 }else {
					 alert(msgs.TX153+msgs.AL002);
					$(".modalWarnText").text(msgs.TX030+responseData.failReson);
					 
				 } 
			},error:function(e){
				alert(msgs.TX153+msgs.AL002);
				console.log("error content : " + e.responseText);
				$(".modalWarnText").text(msgs.TX030+e.responseText);
			},
		});
	});
});

//삭제 확인 버튼 클릭 시
$(document).on('click', '#jsonUriDelete', function( e ) {
	e.stopImmediatePropagation();
	//필수 값 체크
	var version_idx = $("#version_idx").val(),	// 프로토콜 버전 
		uri_key = $(":input:radio[name=selectJsonUriIdx]:checked").val(); 	// URI List radio 
		
	var dataObj = {
		uri_key: Number(uri_key),
		version_idx: Number(version_idx) 
	}
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/jsonUriDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert(msgs.TX010 +  msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
	    	if(result == "success"){
		   		alert(msgs.TX010 + msgs.AL001);
		   		search_json();
		   	} else {
		   		alert(msgs.TX010 + msgs.AL002);
		   	}
			$("#deleteModal").modal("hide");
		}
	});
});

//삭제 확인 버튼 클릭 시
$(document).on('click', '#jsonSchemaDelete', function( e ) {
	e.stopImmediatePropagation();
	//필수 값 체크
	var idx = $("input[name=selectSchemaIdx]:checked").val(); 	// URI List radio 
		
	var dataObj = {
		idx: Number(idx)
	}
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/jsonSchemaDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert(msgs.TX010 +  msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
	    	if(result == "success"){
		   		alert(msgs.TX010 + msgs.AL001);
		   		search_json();
		   	} else {
		   		alert(msgs.TX010 + msgs.AL002);
		   	}
			$("#deleteModal").modal("hide");
		}
	});
});

// 검색
function search_json(){
	var searchObj = {
		"version_idx" : $("#version_idx").val(),
		"selectUriIdx" : $("input[name=selectUriIdx]:checked").val()
	};
	$(".bodyContent").load("/protocol/json", searchObj);
}

// 모달 초기화
function modalClearJson( getMode, text ){
	mode = getMode; 
	// URI  관리
	var modeText = (getMode > 0 ? msgs.TX009 : msgs.TX008);
	$(".modal-title").text(msgs.PT007+" "+text+" "+modeText);
	$("#modalJsonUriRegistBtn").text(modeText);
	$("#modalJsonSchemaRegistBtn").text(modeText);
	$("#modalJsonUri").val("0");
	$(".modalJsonUriInputDiv").hide();
	$("#modalJsonUriInput").val("");
	$("#modalJsonUriNote").val("");
	// schema관리
	$("#modalUriText").text($("input[name=selectUriIdx]:checked").closest('tr').find('td').eq(2).text());
	$("#modalUriKey").val($("input[name=selectUriIdx]:checked").val());
	$("#modalJsonSchemaKeyPath").val("");
	$("#modalJsonSchemaValue").val("");
	$("#modalJsonSchemaUse").prop("checked",true);
	$("#modalJsonTextarea").val("");
	$("#modalJsonSchemaTextarea").val("");
}
