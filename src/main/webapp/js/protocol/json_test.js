//0: 등록, 1: 수정
var mode = 0;
//1: header, 2: body
var modalMode = 0;

// 1. document.ready 
$(document).ready(function (){
	var jsonSchemaTabName = "#jsontest";
	var mTab = $(".nav.menu-tab > .nav-item");
	if ($("#jsontest").val() == jsonSchemaTabName) {
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		
		$(mTab.eq(1)).addClass("active");
		$(mTab.eq(1)).children().addClass("active");
		
			
		$("#jsonurisetting").removeClass("show active in");
		$("#jsonurisetting").hide();
		$("#jsonSchemaTab").removeClass("show active in");
		$("#jsonSchemaTab").hide();
		
		$(jsonSchemaTabName).addClass("show active in");
		$(jsonSchemaTabName).show();
		$("#selectJsonTestProtocolVer").val(-1);
		$('#tabId').val(jsonSchemaTabName);
		console.log($('#tabId').val());
		
	}
	
	var jsonProtocolvn = $("#selectedJsonTestVersion").val();
	// 프로토콜 변경 시 이벤트
	$.ajax({
		url: "/jsonScehmaProtocolVerSelectList",
		contentType: "application/json",
		data: JSON.stringify({protocol: 'TCP_JSON'}),
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			
			//select box 초기화
			$("#selectJsonTestProtocolVer").find("option").remove().end().append("<option value='-1'>선택</option>");
			
			var protocolData = result.protocolVerSelectList;
			
			var selectVer = $("#selectJsonTestProtocolVer").val();
		
			$.each(protocolData, function(i){
				console.log("protocol",protocolData[i].version_idx);	
				console.log("protocol",protocolData[i].version);	
				if(selectVer == protocolData[i].version){
					$("#selectJsonTestProtocolVer").append("<option value='" + protocolData[i].version_idx + "' selected='selected'>" + protocolData[i].version + "</option>");
				} else {
					$("#selectJsonTestProtocolVer").append("<option value='"+protocolData[i].version_idx + "'>"+protocolData[i].version+"</option>");
				}
				
				$("#selectJsonTestProtocolVer").val(jsonProtocolvn);
			
			});
		}
	});
});


$(function(){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$("#jsonTestBtn").click(function(){
		$("#jsonDataValidTextarea").text("");
		// 검증 방식 전체로 초기화 시킴.(안시키면 기존에 있는 일부값으로 쿼리 조회해서 에러남.)
		$("#selectVerificataion").val(-1);
		var schema_version_idx = $("#selectJsonTestProtocolVer").val();
		var verificataion = $("#selectVerificataion").val();
		var jsonData = $("#jsonDataTextarea").val();
		if(schema_version_idx == -1 || schema_version_idx == null){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON Schmea 검증을 위해 프로토콜 버전이 선택되어야 합니다.");
			$('#jsonUriWarnModal').modal('show');
			return;
		}
		
		if(jsonData == null || jsonData == ""){
				$(".modalWarnMsg").text("* JSON Data를 입력해주세요.");
				$(".modalWarnSubMsg").text("* JSON Schmea 검증을 위해 JSON Data가 입력되어야 합니다.");
				$('#jsonUriWarnModal').modal('show');
				return;	
			
		}
		if(isValidJSON(jsonData) == false){
			$(".modalWarnMsg").text("* JSON Data 형식에 맞게 입력해주세요.");
			$(".modalWarnSubMsg").text("* JSON Schmea 검증을 위해 올바른 형식의 JSON Data가 입력되어야 합니다.");
			$('#jsonUriWarnModal').modal('show');
			return;	
		}
		
		
		// 모달창 실행
		$("#jsonTestModal").modal();
		$(".modal-jsonTest-dialog").css({"width" : "790px"});
		$("#modalJsonSchemaListTable > tbody").find("tr").remove();
		$("#modalJsonSchemaTestTextarea1").text("");
		var dataObj = {
						schema_version_idx:Number(schema_version_idx),
						verificataion:Number(verificataion)
					  };
		
		$.ajax({
			url: "/jsonTypeSchemaList",
			contentType: "application/json; charset=utf-8",
			type: "POST",
			data: JSON.stringify(dataObj),
			error: function(e){
					console.log("schemaList err : "+e.responseText);
			},
			success: function(data){
				var jsonSchemaListData = data.schemaList;
				
				if(verificataion == 1){
					$("#modalJsonSchemaListTable > tbody").find("tr").remove();
					$.each(jsonSchemaListData, function(i){
						$("#modalJsonSchemaListTable > tbody").append("<tr class='getJsonSchemaDataContent'><td><input type=radio class='selectJsonSchemaKey' name='selectJsonSchemaKey' value='" + jsonSchemaListData[i].idx + "'/></td><td>"+ (i + 1) + "</td><td>" + jsonSchemaListData[i].json_path + "</td><td>" + jsonSchemaListData[i].match_value + "</td></tr>");
						$("#modalJsonSchemaListTable").on("click", ".getJsonSchemaDataContent", function() {
    						var idx = $(this).find('.selectJsonSchemaKey').val(); // idx를 가져옴
    						console.log("idx : "+ idx);
    						getjsonSchema1(this,idx,'selectJsonSchemaKey');
						});
						i++;					
					});
				}else{
					$("#modalJsonSchemaListTable > tbody").append("<tr><td colspan='4' class='nosearch_row' style='text-align: center' class='nosearch_row'>" +"전체 스키마 검증을 진행합니다."+ "</td></tr>");
				}
			}
				
		});
		
	});
	
	$("#selectVerificataion").change(function(){
		var schema_version_idx = $("#selectJsonTestProtocolVer").val();
		console.log("schema_version_idx : " + schema_version_idx);
		var verificataion = $("#selectVerificataion").val();
		var dataObj = {
						schema_version_idx:schema_version_idx,
						verificataion:verificataion
					  };
		console.log("version_idx : " + version_idx);
		$.ajax({
			url: "/jsonTypeSchemaList2",
			contentType: "application/json; charset=utf-8",
			type: "POST",
			data: JSON.stringify(dataObj),
			error: function(e){
					console.log("schemaList err : "+e.responseText);
			},
			success: function(data){
				var jsonSchemaListData = data.schemaList;
				
				$("#modalJsonSchemaListTable > tbody").find("tr").remove();
				$("#modalJsonSchemaTestTextarea1").text("");
				if(verificataion == 1){
					$.each(jsonSchemaListData, function(i){
			 			$("#modalJsonSchemaListTable > tbody").append("<tr class='getJsonSchemaDataContent'><td><input type=radio class='selectJsonSchemaKey' name='selectJsonSchemaKey' value='" + jsonSchemaListData[i].idx + "'/></td><td>"+ (i + 1) + "</td><td>" + jsonSchemaListData[i].json_path + "</td><td>" + jsonSchemaListData[i].match_value + "</td></tr>");
						$("#modalJsonSchemaListTable").on("click", ".getJsonSchemaDataContent", function() {
    						var idx = $(this).find('.selectJsonSchemaKey').val(); // idx를 가져옴
    						console.log("idx : "+ idx);
    						getjsonSchema1(this,idx,'selectJsonSchemaKey');
						});
						i++;
					});
				}else{
					$("#modalJsonSchemaListTable > tbody").append("<tr><td colspan='4' class='nosearch_row' style='text-align: center' class='nosearch_row'>" +"전체 스키마 검증을 진행합니다."+ "</td></tr>");
				}
			},
		});		
	});
});
	
function getjsonSchema1(obj, idx, id){
	//var idx = obj.firstChild.nextSibling.firstChild.value;
	for (var i = 0; i < obj.parentNode.children.length; i++) {
		obj.parentNode.children[i].style.backgroundColor = 'transparent';
	}
	
    const dataObj = {
        	idx:idx
    };
    $("input:radio[name="+id+"]:radio[value='"+idx+"']").prop('checked', true);
    obj.style.backgroundColor = '#F0F0D0';

    $.ajax({
        contentType: "application/json; charset=utf-8",
       	url: "/getJsonSchemaTest",
        type: "POST",
        dataType: "json",
        data: JSON.stringify(dataObj), // Use dataObj here, not foward_json_data
        success: function(responseData) {
            var result = responseData.result;
            var schema_data = responseData.jsonSchemaData;
            //console.log('result : ' + result);
            //console.log('schema_data : ' + schema_data);
            if (result == "success") {
                $("#modalJsonSchemaTestTextarea1").text(schema_data);
            }else {
               alert("데이터가 올바르지 않습니다.");
           	}
        },error: function(e) {
            console.log("error content : " + e.responseText);
        }           
    }); 
}

function isValidJSON(text) {
    try {
        JSON.parse(text);
        return true;
    } catch (e) {
        return false;
    }
}

function modalJsonFmtSchema(){
	$("#jsonDataValidTextarea").text("");
	var schema_version_idx = $("#selectJsonTestProtocolVer").val();
	var json_data = $("#jsonDataTextarea").val();
	var json_schema_data = $("#modalJsonSchemaTestTextarea1").val();
	//console.log("version_idx : " + version_idx);
	
	
	var dataObj ={
		schema_version_idx:schema_version_idx,
		json_data:json_data,
		json_schema_data:json_schema_data
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
       	url: "/jsonFmtSchemaCheck",
       	type:"POST",
       	dataType: "json",
       	data: JSON.stringify(dataObj),
       	success: function(responseData) {
			 var result = responseData.result;
			 console.log("result : "+ result);
			 if(result == "success"){
				 alert("검증 성공했습니다!!");
				 $("#jsonDataValidTextarea").text("검증결과 : 성공");
				 
			 }else {
				alert("검증 실패하였습니다!!");
				$("#jsonDataValidTextarea").text("검증결과 : 실패\n이유: "+responseData.failReson);
				 
			 } 
		},error:function(e){
			   alert("검증 실패하였습니다!!");
			   console.log("error content : " + e.responseText);
			   $("#jsonDataValidTextarea").text("검증결과 : 서버 에러");
		   },
	});
}


	