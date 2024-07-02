//0: 등록, 1: 수정
var mode = 0;
//1: header, 2: body
var modalMode = 0;

// 1. document.ready 
$(document).ready(function (){
	var jsonSchemaTabName = "#jsonsetting";
	var mTab = $(".nav.menu-tab > .nav-item");
	if ($("#jsonSchemaTab").val() == jsonSchemaTabName) {
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		
		$(mTab.eq(1)).addClass("active");
		$(mTab.eq(1)).children().addClass("active");
		
			
		$("#jsonurisetting").removeClass("show active in");
		$("#jsonurisetting").hide();
		$("#jsontest").removeClass("show active in");
		$("#jsontest").hide();
		
		$(jsonSchemaTabName).addClass("show active in");
		$(jsonSchemaTabName).show();
		$('#tabId').val(jsonSchemaTabName);
		$("#tabJsonSchemaTextarea").text("");
		console.log($('#tabId').val());
		
	}
	var jsonProtocolvn = $("#selectedVersion").val();
	// 프로토콜 변경 시 이벤트
	$.ajax({
		url: "/jsonScehmaProtocolVerSelectList",
		contentType: "application/json",
		data: JSON.stringify({protocol: 'json'}),
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			
			//select box 초기화
			$("#selectJsonSettingProtocolVer").find("option").remove().end().append("<option value='-1'>선택</option>");
			
			var protocolData = result.protocolVerSelectList;
			
			var selectVer = $("#selectJsonSettingProtocolVer").val();
		
			$.each(protocolData, function(i){
				console.log("protocol",protocolData[i].version_idx);	
				console.log("protocol",protocolData[i].version);	
				if(selectVer == protocolData[i].version){
					$("#selectJsonSettingProtocolVer").append("<option value='" + protocolData[i].version_idx + "' selected='selected'>" + protocolData[i].version + "</option>");
				} else {
					$("#selectJsonSettingProtocolVer").append("<option value='"+protocolData[i].version_idx + "'>"+protocolData[i].version+"</option>");
				}
				
				$("#selectJsonSettingProtocolVer").val(jsonProtocolvn);
			
			});
		}
	});
});	

$(function(){
	//var selectTab = $('#tabId').val();
	//document.getElementById("jsonSchemaTab").value = selectTab;
	
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	// 2. json 관리 탭 
	// 2. json 관리 탭 내에서 등록 버튼 클릭시 팝업 호출
	$("#jsonSettingRegistBtn").click(function(){
		modalClear();
		$(".modal-uriList-dialog").css({"width" : "900px"});
		$(".modalJsonSchemaDiv").show();
		$(".modalJsonSchemaTextarea1").text();
		$(".modalJsonUriDiv").hide();
		var version_idx = $("#selectJsonSettingProtocolVer").val();
		
		if(version_idx == -1 || version_idx == null){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON Schmea 등록 시 프로토콜 버전이 선택되어야 합니다.");
			$('#jsonUriWarnModal').modal('show');
			return;
		}
		$("#jsonSettingModal .modal-title").text("JSON Schema 등록");
		$("#modalJsonSettingRegistBtn").text("등록");
		$('#jsonSettingModal').modal('show');
	}); 
	
	// 2. json 관리 탭 내에서 수정 버튼 클릭 시 : 수정 모달창 실행
	$("#jsonSettingModifyBtn").click(function(){
		modalClear();
		$(".modal-uriList-dialog").css({"width" : "900px"});
		$(".modalJsonSchemaDiv").show();
		$(".modalJsonUriDiv").hide();
		//$(".modalJsonSchemaDiv").show();
		//필수 값 체크
		var schema_idx = $(":input:radio[name=selectjsonSchemaIdx]:checked").val();
		var schema_version_idx = $("#schema_version_idx").val();
		var dataObj = {
				idx: Number(schema_idx),
				schema_version_idx: Number(schema_version_idx)
		}
		
		if(version_idx == -1 || version_idx == null){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON Schmea 등록 시 프로토콜 버전이 선택되어야 합니다.");
			$('#jsonUriWarnModal').modal('show');
			return;
		}
		if(!schema_idx){
			$(".modalWarnMsg").text("* JSON Schema를 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON Schema 수정 시 JSON Schema가 선택되어야 합니다.");
				
			$('#jsonSettingWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/jsonTypeSchemaModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("jsonTypeSchemaModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					$(".modal-title").text("JSON Schema 수정");
					$("#modalJsonSettingRegistBtn").text("수정");
					$('#modalJsonSettingIdx').val(data.schemaList[0].idx);
					$('#modalJsonURLPath').val(data.schemaList[0].uri);
					$('#modalJsonSchemaKeyPath').val(data.schemaList[0].json_path);
					$('#modalJsonSchemaValue').val(data.schemaList[0].match_value);
					$('#modalJsonSchemaTextarea1').val(data.schema);
					$('#modalJsonSchemaUse').val(data.schemaList[0].use_yn);
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$('#jsonSettingModal').modal('show');
				}
			});
		}
	
	});
	
	// 2. json 관리 탭 내에서 삭제 버튼 클릭 시 : 
	$("#jsonSettingDeleteBtn").click(function(){
		//필수 값 체크
		var schema_idx = $(":input:radio[name=selectjsonSchemaIdx]:checked").val();
		//var version_idx = $("#version_idx").val();
		
		/*if(!version_idx || version_idx < 0){
			$(".modalWarnMsg").text("프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON Schema 삭제 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#jsonSettingWarnModal').modal('show');
		} else {*/
		if(!schema_idx) {
			$(".modalWarnMsg").text("JSON Schema를 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON Schema 삭제 시 JSON Schema가 선택되어야 합니다.");
				
			$('#jsonSettingWarnModal').modal('show');
		} else {
			//modalMode = 0;
			$(".modalDelSubMsg").text("* 삭제한 JSON Schema(은/는) 복구하실 수 없습니다.");
			$('#jsonSettingDelModal').modal('show');
		}
		//}
	});
	
	
	// uri 목록 보여주는 모달창
	$("#modalURLPathSearchBtn").click(function(){
		$(".modal-uriList-dialog").css({"width" : "800px"});
		$(".modalJsonUriDiv").show();
		$(".modalJsonSchemaDiv").hide();
		
		var version_idx = $("#selectJsonSettingProtocolVer option:selected").val();
		
		console.log("version_idx : " + version_idx);
		
		const foward_data = {
			version_idx : version_idx
		}
		
				
		$.ajax({
			url: "/jsonTypeUriList",
			contentType: "application/json; charset=utf-8",
			type: "POST",
			data: JSON.stringify(foward_data),
			cache: false,
			dataType: "json",
			error: function(e){
					console.log("uriList err : "+e.responseText);
			},
			success: function(data){
				var jsonUrlListData = data.uriList;
				
				$(".modalJsonUriListTable > tbody").find("tr").remove();
				$.each(jsonUrlListData, function(i){
					$(".modalJsonUriListTable > tbody").append("<tr class='getJsonUriKeyData'><td><input type=hidden class='selectJsonUriKey' name='selectJsonUriKey' value='" + jsonUrlListData[i].uri_key + "'/><input type=radio class='selectJsonUri' name='selectJsonUri' value='" + jsonUrlListData[i].uri + "'/></td><td>" + (i + 1) + "</td><td>" + jsonUrlListData[i].uri + "</td></tr>");
					$(".modalJsonUriListTable").on("click", ".getJsonUriKeyData", function() {
    						var uri = $(this).find('.selectJsonUri').val(); // uri를 가져옴
    						console.log("uri_key : "+ uri);
    						getJsonUrlKey(this,uri,'selectJsonUri');
					});
				i++;
				});
			}
				
		});

	});
	
	$("#selectJsonSettingProtocolVer").change(function(){
		var form = document.getElementById("jsonSettingForm");
		
		var version_idx = $("#selectJsonSettingProtocolVer option:selected").val();
		
		var selectTab = $('#tabId').val();

		var flag = $("#flag").val();
		
		flag++;
		
		$("#flag").val(flag);

		//search();
		document.getElementById("schema_version_idx").value = version_idx;
		
		document.getElementById("jsonSchemaTab").value = selectTab;
		
		document.getElementById("selectedVersion").value = version_idx;
		
		console.log("selectTab : "+ selectTab);
		
		form.submit();
		
	});
	
	$("#pageNumList").change(function(){
		var page = $("#schemaPage").val();
			//listCount = $("#pageNumList option:selected").val();
		var version_idx = $("#selectJsonSettingProtocolVer option:selected").val();
		
		var selectTab = $('#tabId').val();
		
		document.getElementById("schema_version_idx").value = version_idx;
		
		document.getElementById("jsonSchemaTab").value = selectTab;
		
		document.getElementById("selectedVersion").value = version_idx;
		
		var form = document.getElementById("jsonSettingForm");
		
		document.getElementById("schemaPage").value = page;
		
		form.submit();
	});
	
	// schema 생성 시 발생하는 이벤트 처리
	$("#modalJsonSchemaCreateBtn").click(function(event){
		var json_data = $("#modalJsonSchemaTextarea").val();
	 	if(json_data == ""){
			alert("json 데이터를 입력해주세요.");
			event.preventDefault();
        	return false; // 이벤트 전파를 중단
		}
			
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
            	console.log('result : ' + result);
				 if(result == "success"){
					$(".modal-uriList-dialog").css({"width" : "900px"});
					$(".modalJsonSchemaDiv").show();
					$(".modalJsonUriDiv").hide();
					alert("success!!");
					 // JSON 스키마 문자열을 객체로 변환하려면 JSON.parse를 사용할 수 있습니다.
                	//var schema = JSON.parse(responseData.schema_data);
					var schema = responseData.schema_data;
					$(".modalJsonSchemaTextarea1").val('');
					$(".modalJsonSchemaTextarea1").val(schema);
					
				 } else{
					alert("데이터가 올바르지 않습니다."); 
				 }
			},
			error: function(e){
				console.log("error content : " + e.responseText);
			}			
		});
	
	});
	
	 $('input[type="radio"][name="selectjsonSchemaIdx"]').change(function() {
    	// Get the value of the selected radio button
    	var idx = $('input[type="radio"][name="selectjsonSchemaIdx"]:checked').val();
    
    	// Construct the data object with the correct variable
    	const dataObj = {
        	idx: idx
    	};

    	$.ajax({
        	contentType: "application/json; charset=utf-8",
       	 	url: "/getJsonSchema",
        	type: "POST",
        	dataType: "json",
        	data: JSON.stringify(dataObj), // Use dataObj here, not foward_json_data
        	success: function(responseData) {
            	var result = responseData.result;
            	var schema_data = responseData.jsonSchemaData;
            	console.log('result : ' + result);
            	if (result == "success") {
                	$("#jsonSchemaTextarea").text(schema_data);
            	} else {
               	 alert("데이터가 올바르지 않습니다.");
           	 	}
        	},
        	error: function(e) {
            	console.log("error content : " + e.responseText);
        	}           
    	});    
	});
	
	$('#modalJsonSettingRegistBtn').click(function(event){
		var uri_key = $('#uriInsertKey').val();
		console.log("uri_key : " + uri_key);
		var url_path = $('#modalJsonURLPath').val();
		var json_path = $("#modalJsonSchemaKeyPath").val();
		var match_value = $("#modalJsonSchemaValue").val();
		var schema = $("#modalJsonSchemaTextarea1").val();
		var schema_version_idx = $("#schema_version_idx").val();
		var idx = $("#modalJsonSettingIdx").val();
		var use_yn = ($("input:checkbox[name=modalJsonSchemaUse]").is(":checked") == true) ? 1 : 0;
		var json_schema_data = $("#modalJsonSchemaTextarea1").val();
		
		//$(".modalJsonUriDiv").hide();
		if(url_path == ""){
			alert("URL Path를 입력해주세요.");
			event.preventDefault();
        	return false; // 이벤트 전파를 중단
		}else if (json_path == ""){
			alert("Key Path를 입력해주세요.");
			event.preventDefault();
        	return false; // 이벤트 전파를 중단
		}else if(match_value == ""){
			alert("value를 입력해주세요.");
			event.preventDefault();
        	return false; // 이벤트 전파를 중단
		}else if(json_schema_data == "" ){
			alert("json 데이터를 입력해주세요.");
			event.preventDefault();
        	return false; // 이벤트 전파를 중단
		}
	
		/*var objArr = [];
		objArr = [{key : "JSON_PATH_PATTERN", value : json_path, min:1, max:32, text:"KeyPath" }];
		
		var retObj = validChk(objArr);
		
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }*/
		
		//let version_idx = "1";
		console.log("urlPath,keyPath, value, jsonSchemaData, version_idx, idx");
		const dataObj = {
			uri_key : Number(uri_key),	// json_type_uri 테이블에서 uri로 uri_key를 구해야함.
			json_path : json_path,
			match_value : match_value,
			schema : schema,
			schema_version_idx : schema_version_idx,
			idx : idx,
			use_yn : Number(use_yn),
		}
	
		console.log(dataObj);
	
		//등록
		if(mode < 1) {
			$.ajax({
				url: "/insertJsonTypeSchema",
				contentType: "application/json",
				data: JSON.stringify(dataObj),
				type: "POST",
				dataType: "json",
				error: function(e){
					// 서버로부터의 응답을 JSON 객체로 파싱
    				var response = JSON.parse(e.responseText);
    				// 에러 메시지를 alert 창으로 표시
    				alert("에러: " + response.message);
				},
				success: function(response){
			 		// 서버로부터 반환된 JSON 스키마를 화면에 표시
            		if(response.result === "success") {
						alert("등록되었습니다!!");
						location.reload();
					}else if(response.result === "fail") {
						alert("등록 실패 : " + response.report);
						$("#validate_result").text(response.report);
					}else{
						alert("에러 : " + response.message);
						$("#validate_result").text(response.report);
					}	
				}
			});
		} else {// 수정
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/jsonSchemaModify",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					// 서버로부터의 응답을 JSON 객체로 파싱
    				var response = JSON.parse(e.responseText);
    				// 에러 메시지를 alert 창으로 표시
    				alert("에러: " + response.message);
    				//$("#validate_result").text(response.message);
				},
				success: function(responseData) {
					var myJObject = eval(responseData);
			    	var result = myJObject.result;
			    	console.log(responseData);
			   		if(result == "success"){
			   			alert("수정에 성공하였습니다.");
			   			schemaSearch();
			   		} else {
    				 	$("#validate_result").text(responseData.message);
    				 	
    					return false; 
			   		}
				}
			});
		
		}
	});
	
	//페이징처리
	$(".form-control").change(function(){
		var flag = $("#flag").val();
		flag++;
		$("#flag").val(flag);
	});
	
	$("#modal-x-close").click(function(){
		modalClear();		
	});
	
	$("#modal-cancle").click(function(){
		modalClear();
	})
	
});
function modalJsonUriSelectBtn(){
	let uri = $(":input:radio[name=selectJsonUri]:checked").val();
	let uri_key = $(":input:radio[name=selectJsonUri]:checked").closest('td').find('input[type="hidden"]').val();
	console.log(uri_key);
	$("#modalJsonURLPath").val(uri);
	$("#uriInsertKey").val(uri_key);
	$(".modalJsonUriDiv").hide();
	$(".modalJsonSchemaDiv").show();
	$(".modal-uriList-dialog").css({"width" : "900px"});
}

function modalDeleteBtn(){
	//필수 값 체크
	var schema_idx = $(":input:radio[name=selectjsonSchemaIdx]:checked").val();
	var dataObj = {
			idx: schema_idx,
			//version_idx: Number(version_idx),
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
			alert("삭제에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
		   		alert("삭제에 성공하였습니다.");
		   		location.reload();
		   	} else {
		   		alert("삭제에 실패하였습니다.");
		   	}
		}
	});
	
}

function schemaSearch(){
	var form = document.getElementById("jsonSettingForm");
		
	var version_idx = $("#selectJsonSettingProtocolVer option:selected").val();
		
	var selectTab = $('#tabId').val();

	var flag = $("#flag").val();
		
	flag++;
		
	$("#flag").val(flag);

	document.getElementById("schema_version_idx").value = version_idx;
		
	document.getElementById("jsonSchemaTab").value = selectTab;
		
	document.getElementById("selectedVersion").value = version_idx;
		
	console.log("selectTab : "+ selectTab);
		
	form.submit();
}


function getjsonSchema(obj, id){
	var idx = obj.firstChild.nextSibling.firstChild.value;
	for (var i = 0; i < obj.parentNode.children.length; i++) {
		obj.parentNode.children[i].style.backgroundColor = 'transparent';
	}
	
    const dataObj = {
        	idx: idx
    };
    $("input:radio[name="+id+"]:radio[value='"+idx+"']").prop('checked', true);
    obj.style.backgroundColor = '#F0F0D0';

    $.ajax({
        contentType: "application/json; charset=utf-8",
       	url: "/getJsonSchema",
        type: "POST",
        dataType: "json",
        data: JSON.stringify(dataObj), // Use dataObj here, not foward_json_data
        success: function(responseData) {
            var result = responseData.result;
            var schema_data = responseData.jsonSchemaData;
            console.log('result : ' + result);
            if (result == "success") {
                $("#jsonSchemaTextarea").text(schema_data);
            }else {
               alert("데이터가 올바르지 않습니다.");
           	}
        },error: function(e) {
            console.log("error content : " + e.responseText);
        }           
    });  
}

function schemaGoPage(page) {
	var form = document.getElementById("jsonSettingForm");
	
	document.getElementById("schemaPage").value = page;
	
	form.submit();
}

function getJsonUrlKey(obj, uri, id){
	
	for (var i = 0; i < obj.parentNode.children.length; i++) {
		obj.parentNode.children[i].style.backgroundColor = 'transparent';
	}
	$("input:radio[name="+id+"]:radio[value='"+uri+"']").prop('checked', true);
    obj.style.backgroundColor = '#F0F0D0';
}


// 모달 초기화 : URI 관리, JSON 관리, JSON 테스트 탭 내 모달 창에 관한 전반적인 초기화 작업 
function modalClear(){
	mode = 0;
	
	// 2. JSON 관리
	//$(".modalJsonUriDiv").hide();
	$(".modal-uriList-dialog").css({"width": "500px"});
	$(".modalJsonSchemaDiv").hide();
	$("#modalJsonURLPath").val("");
	$("#modalJsonSchemaKeyPath").val("");
	$("#modalJsonSchemaValue").val("");
	$("#modalJsonSchemaTextarea").val("");
	$("#modalJsonSchemaTextarea").css({"width": "285px", "height": "250px"});
	$(".modalJsonUriListTable > tbody").find("tr").remove();
	$("#modalJsonSchemaTextarea1").val("");
	$(".modalJsonUriDiv").hide();
	$("#validate_result").val("");
	//$(".modal-content").css({"width": "498px", "height": "577px"});
	
}
