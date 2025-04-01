//0: 등록, 1: 수정
var mode = 0;

window.onload = function(){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	setProtocolVerBox();
	setHttpConfKeyBox();
};

$(function() {
	//프로토콜 버전 변경시 이벤트
	$("#selectProtocolVer").change(function(){
		setProtocolVerBox();
		search();
	});
	

	//Config 등록 버튼 클릭시 팝업 호출
	$("#httpConfRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectProtocolVer option:selected").val();
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* Config 등록 시 프로토콜 버전이 선택되어야 합니다.");
			$('#httpWarnModal').modal('show');
		} else {
			modalClear();
			$("#httpConfModal .modal-title").text("HTTP Config 등록");
			$('#httpConfModal').modal('show');
		}
	});

	//Http Mime 등록 버튼
	$("#httpMimeRegistBtn").click(function(){
		//필수 값 체크
		var version_idx = $("#selectProtocolVer option:selected").val();
		if(!version_idx || version_idx < 0){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* 확장자 유형(MIME TYPE) 등록 시 프로토콜 버전이 선택되어야 합니다.");
			$('#httpWarnModal').modal('show');
		} else {
			modalClear();
			var dataObj = {
					version_idx : Number(version_idx)
			}
			
			//Key 리스트
			$.ajax({
				url: "/httpMimeList",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("selectHttpMimeList err : "+e.responseText);
				},
				success: function(data){
					var mimeListData = data.httpMimeList;
						
					$(".modalSvrKeyTable > tbody").find("tr").remove();
					
					$.each(mimeListData, function(i){
						$(".modalSvrKeyTable > tbody").append(
							"<tr>"
							+"<td><input type='checkbox' name='modalHttpMimeChk'></td>"
							//+"<td>"
							//	+"<select class='form-control modalInput11' name='modalHttpMimeType'>"
							//		+"<option value='0'>선택</option>"
							//		+"<option value='1'>Black</option>"
							//		+"<option value='2'>White</option>"
							//	+"</select>"
							//+"</td>"
							+"<td>"+mimeListData[i].filter_extension+"</td>"
							+"<td>"+mimeListData[i].filter_value+"</td>"
							+"<td><input class='form-control modalInput11' type='text' /></td>"
							+"</tr>");
					});
					$("#httpMimeModal .modal-title").text("확장자 유형(MIME TYPE) 등록");
					$('#httpMimeModal').modal('show');
				}
			});
		}
	});
	
	//Uri 등록 버튼
	$("#uriRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectProtocolVer option:selected").val();
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* URI 등록 시 프로토콜 버전이 선택되어야 합니다.");
			$('#httpWarnModal').modal('show');
		} else {
			modalClear();
			$("#httpUriModal .modal-title").text("HTTP URI 등록");
			$('#httpUriModal').modal('show');
		}
	});

	//Config 수정 버튼
	$("#httpConfModifyBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectProtocolVer option:selected").val(),
			conf_idx = $(":input:radio[name=selectHttpConfigIdx]:checked").val();
		
		var dataObj = {
				idx: Number(conf_idx),
				version_idx: Number(selectChk)
		}
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* HTTP Config 수정 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#httpWarnModal').modal('show');
		} else {
			if(!conf_idx){
				$(".modalWarnMsg").text("* HTTP Config을 선택하세요.");
				$(".modalWarnSubMsg").text("* HTTP Config 수정 시 Config이 선택되어야 합니다.");
				
				$('#httpWarnModal').modal('show');
			} else {
				$.ajax({
					url: "/httpConfigModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("httpConfigModifyView err : "+e.responseText);
					},
					success: function(data){
						mode = 1;
						$(".modal-title").text("HTTP Config 수정");
						$("#modalConfRegistBtn").text("수정");
						$('#modalHttpConfIdx').val(data[0].idx);
						$('#modalHttpConfKey').attr('disabled', true);
						$('#modalHttpConfKey').val(data[0].conf_key).prop("selected", true);
						$('#modalHttpConfValue').val(data[0].conf_value);
						$('#modalHttpConfUse').prop("checked", data[0].use_yn != 2? true : false);
						$('#modalHttpConfNote').val(data[0].note);
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#httpConfModal').modal('show');
					}
				});
			}
		}
	});
	
	//URI 수정 버튼
	$("#uriModifyBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectProtocolVer option:selected").val(),
			uri_idx = $(":input:radio[name=selectHttpUriIdx]:checked").val();
		
		var dataObj = {
				idx: Number(uri_idx),
				version_idx: Number(selectChk)
		}
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* HTTP URI 수정 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#httpWarnModal').modal('show');
		} else {
			if(!uri_idx){
				$(".modalWarnMsg").text("* HTTP URI을 선택하세요.");
				$(".modalWarnSubMsg").text("* HTTP URI 수정 시 URI이 선택되어야 합니다.");
				
				$('#httpWarnModal').modal('show');
			} else {
				$.ajax({
					url: "/httpUriModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("httpUriModifyView err : "+e.responseText);
					},
					success: function(data){
						mode = 1;
						$("#httpUriModal .modal-title").text("HTTP URI 수정");
						$("#modalUrRegistBtn").text("수정");
						$('#modalHttpUriIdx').val(uri_idx);
						//$('#modalHttpUriType').val(data[0].filter_type).prop("selected", true);
						$('#modalHttpUriValue').val(data[0].filter_value);
						$('#modalHttpUriNote').val(data[0].note);
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#httpUriModal').modal('show');
					}
				});
			}
		}
	});
	
	//Config 삭제 버튼
	$("#httpConfDeleteBtn").click(function(){
		//필수 값 체크
		var version_idx = $("#selectProtocolVer option:selected").val(),
			conf_idx = $(":input:radio[name=selectHttpConfigIdx]:checked").val();
		
		if(!version_idx || version_idx < 0){
			$(".modalWarnMsg").text("프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* HTTP Config 삭제 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#httpWarnModal').modal('show');
		} else {
			if(!conf_idx) {
				$(".modalWarnMsg").text("HTTP Config을 선택하세요.");
				$(".modalWarnSubMsg").text("* HTTP Config 삭제 시 HTTP Config이 선택되어야 합니다.");
				
				$('#httpWarnModal').modal('show');
			} else {
				modalMode = 0;
				$(".modalDelSubMsg").text("* 삭제한 HTTP Config(은/는) 복구하실 수 없습니다.");
				$('#httpDelModal').modal('show');
			}
		}
	});
	
	//Mime 삭제 버튼
	$("#httpMimeDeleteBtn").click(function(){
		//필수 값 체크
		var version_idx = $("#selectProtocolVer option:selected").val(),
			mime_idx = $(":input:radio[name=selectHttpMimeIdx]:checked").val();
		
		if(!version_idx || version_idx < 0){
			$(".modalWarnMsg").text("프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* HTTP 확장자(Mime TYPE) 삭제 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#httpWarnModal').modal('show');
		} else {
			if(!mime_idx) {
				$(".modalWarnMsg").text("HTTP 확장자(MIME TYPE)를 선택하세요.");
				$(".modalWarnSubMsg").text("* HTTP 확장자(MIME TYPE) 삭제 시 확장자(MIME TYPE)가 선택되어야 합니다.");
				$('#httpWarnModal').modal('show');
			} else {
				modalMode = 1;
				$(".modalDelSubMsg").text("* 삭제한 HTTP 확장자(MIME TYPE)은/는) 복구하실 수 없습니다.");
				$('#httpDelModal').modal('show');
			}
		}
	});
	
	//Uri 삭제 버튼
	$("#uriDeleteBtn").click(function(){
		//필수 값 체크
		var version_idx = $("#selectProtocolVer option:selected").val(),
			uri_idx = $(":input:radio[name=selectHttpUriIdx]:checked").val();
		
		if(!version_idx || version_idx < 0){
			$(".modalWarnMsg").text("프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* HTTP URI 삭제 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#httpWarnModal').modal('show');
		} else {
			if(!uri_idx) {
				$(".modalWarnMsg").text("HTTP URI를 선택하세요.");
				$(".modalWarnSubMsg").text("* HTTP URI 삭제 시 URI가 선택되어야 합니다.");
				$('#httpWarnModal').modal('show');
			} else {
				modalMode = 2;
				$(".modalDelSubMsg").text("* 삭제한 HTTP URI은/는) 복구하실 수 없습니다.");
				$('#httpDelModal').modal('show');
			}
		}
	});

	//동기화 버튼
	$("#httpSynctBtn").click(function(){
		$('#httpSyncModal').modal('show');
	});
	
	//excel다운로드
	$("#httpExportBtn").click(function(){
		var form = document.getElementById("httpForm");
		form.action = "/httpExcel";
		form.submit();
	
		return false;
	});
	
	//확장자 Mime 전체 체크
	$("#modalHttpMimeChkAll").click(function(){
		if($(this).is(":checked")){
			$("input[name=modalHttpMimeChk]").prop("checked", true);
		}
		else{
			$("input[name=modalHttpMimeChk]").prop("checked", false);
		}
	});
	
	$("input[name=modalHttpMimeChk]").click(function(){
		var total = $(this).length;
		var checked = $("input[name=modalHttpMimeChk]:checked").length;
		console.log("test");
		console.log(total+"/"+checked);
		if ( total == checked ){
			$("#modalHttpMimeChkAll").prop("checked", true);
		}
		else{
			$("#modalHttpMimeChkAll").prop("checked", false);
		}
	});
});


//프로토콜 버전 선택시 수행되는 작업.
function search(){
	var version_idx = $("#selectProtocolVer option:selected").val();
	var form = document.getElementById("httpForm");
	document.getElementById("version_idx").value = version_idx;
	form.submit();
}

//Config 등록/수정 모달
function modalConfRegistBtn(){
	var version_idx = $("#selectProtocolVer option:selected").val(),
		idx = $('#modalHttpConfIdx').val(),
		conf_key = $("#modalHttpConfKey").val(),
		conf_value = $("#modalHttpConfValue").val(),
		use_yn = $("input:checkbox[name=modalHttpConfUse]").is(":checked") ? 1 : 2,
		note = $("#modalHttpConfNote").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (use_yn == 2) ? "미사용" : "사용",
		msg = "HTTP Config "+mode_text+" : KEY = "+conf_key+", VALUE = "+conf_value+", 사용여부 = "+useyn_text+", 비고 = "+note;
	
	var dataObj = {
			version_idx: Number(version_idx),
			idx: Number(idx),
			conf_key: conf_key,
			conf_value : conf_value,
			use_yn: Number(use_yn),
			note: note,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "TEXT_PATTERN", value : conf_key, min:1, max:32, text:"KEY" },
		{ key : "TEXT_PATTERN", value : conf_value, min:1, max:32, text:"Value" },
		{ key : "TEXT_PATTERN", value : note, required:false, min:0, max:256, text:"비고" }
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
    }
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/httpConfigRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert("등록에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("등록에 성공하였습니다.");
			   		search();
			   	} else {
			   		alert("등록에 실패하였습니다.");
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/httpConfigModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("modify err : "+e.responseText);
				alert("수정에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("수정에 성공하였습니다.");
			   		search();
			   	} else {
			   		alert("수정에 실패하였습니다.");
			   	}
			}
		});
	}
}

//Mime 등록 모달
function modalHttpMimeRegistBtn(){

	var version_idx = $("#selectProtocolVer option:selected").val();
	var version_name = $("#selectProtocolVer option:selected").text();
		
	var	msg = "Http 확장자 유형 (Mime Type) 등록 - ["+version_name+" ] ";
	var dataArr=[];
	$('input:checkbox[name="modalHttpMimeChk"]').each(function() {
		
		if(this.checked){
			var tr = $(this).parent().parent().children();
			var dataObj = {
				version_idx : Number(version_idx),
				filter_type : "0",//tr.eq(1).children().val(),
				filter_extension : tr.eq(1).text(),
				filter_value : tr.eq(2).text(),
				note : tr.eq(3).children().val()
			}
			msg += 
				  //"[ 정책 : "+ tr.eq(1).children().children("option:selected").text()+
			      ", 확장자 : "+dataObj.filter_extension+", Value : "+dataObj.filter_value +
			      ", 비고 : "+ dataObj.note+"]";
			      
			//필수 값 체크
			var filterArr = [
				//{ key : "NUM", value : dataObj.filter_type, min:1, max:10, text:dataObj.filter_extension+"의 정책" },
				{ key : "TEXT_PATTERN", value : dataObj.note, required:false, min:0, max:256, text:"비고" }
			 ];
			
			var retObj = nullChk(filterArr);
			if (!retObj.ret){
				event.stopPropagation();
		        event.preventDefault();
				
				$(".modalHttpMimeWarnText").show();
				$(".modalHttpMimeWarnText > span").text(retObj.msg);
				return;
			}
		
			//유효성 검사
			retObj = validChk(filterArr);
			if (!retObj.ret){
				event.stopPropagation();
			    event.preventDefault();
			    
				$(".modalHttpMimeWarnText").show();
				$(".modalHttpMimeWarnText > span").text(retObj.msg);
				
				return;
			}
			dataArr.push(dataObj);
		}
	});
	
	var dataObj = {
		version_idx : Number(version_idx),
		msg : msg,
		"mimeList": dataArr
		}; 
		
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/httpMimeRegist",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("regist err : "+e.responseText);
			alert("등록에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert("등록에 성공하였습니다.");
				search();
			} else {
				alert("등록에 실패하였습니다.");
			}
		}
	});
}

//Uri 등록/수정 모달
function modalUrRegistBtn(){
	var version_idx = $("#selectProtocolVer option:selected").val(),
		uri_idx = $('#modalHttpUriIdx').val(),
		filter_type = "0", //$("#modalHttpUriType option:selected").val(),
		//filter_type_name = $("#modalHttpUriType option:selected").text(),
		filter_value = $("#modalHttpUriValue").val(),
		note = $("#modalHttpUriNote").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		msg = "HTTP URI "+mode_text+", URI : "+filter_value+", 비고 : "+note;
		//msg = "HTTP URI "+mode_text+" :  정책 : "+filter_type_name+", URI : "+filter_value+", 비고 : "+note;
	
	var dataObj = {
			version_idx: Number(version_idx),
			idx: Number(uri_idx),
			filter_type: filter_type,
			filter_value: filter_value,
			note: note,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		//{ key : "NUM", value : filter_type, min:1, max:10, text:"정책" },
		{ key : "URI_PATTERN", value : filter_value, min:1, max: 256, text:"URI" },
		{ key : "TEXT_PATTERN", value : note, required:false, min:0, max:256, text:"비고" }
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalTypeWarnText").show();
		$(".modalTypeWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalTypeWarnText").show();
		$(".modalTypeWarnText > span").text(retObj.msg);
		
		return;
    }
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/httpUriRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert("등록에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("등록에 성공하였습니다.");
			   		search();
			   	} else {
			   		alert("등록에 실패하였습니다.");
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/httpUriModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("modify err : "+e.responseText);
				alert("수정에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("수정에 성공하였습니다.");
			   		search();
			   	} else {
			   		alert("수정에 실패하였습니다.");
			   	}
			}
		});
	}
}

//삭제 모달
function modalDeleteBtn(){
	
	var version_idx = $("#selectProtocolVer option:selected").val();
	var version_name = $("#selectProtocolVer option:selected").text();
	var url, idx, msg = "HTTP 관리 >"+version_name+" / ";
	switch (modalMode) {
	case 0: case "0":
		//Config 삭제
		idx = $(":input:radio[name=selectHttpConfigIdx]:checked").val();
		msg += "Config 삭제 : ";
		url = "/httpConfigDelete";
		break;
	case 1: case "1":
		//Mime 삭제
		idx = $(":input:radio[name=selectHttpMimeIdx]:checked").val();
		msg += "확장자(MIME TYPE) 삭제 : ";
		url = "/httpMimeDelete";
		break;
	case 2: case "2":
		//Uri 삭제
		idx = $(":input:radio[name=selectHttpUriIdx]:checked").val();
		msg += "URI 삭제 : ";
		url = "/httpUriDelete";
		break;
	}
	
	msg += "NO = "+idx;
	var dataObj = {
				idx: Number(idx),
				version_idx: Number(version_idx),
				msg: msg
		}
		
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: url,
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
		   		search();
		   	} else {
		   		alert("삭제에 실패하였습니다.");
		   	}
		}
	});
}

//동기화 모달
function modalSyncBtn(){
	var msg = "HTTP 동기화 요청";
	
	var dataObj = {
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/httpSync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("httpSync err : "+e.responseText);
			alert("동기화 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert("동기화 요청에 성공하였습니다.");
				search();
			} else {
				alert("동기화 요청에 실패하였습니다. Result >> "+result);
			}
		}
	});
}

//Http Config Key Selectbox 조회
function setHttpConfKeyBox(){
	
	var dataObj = {
		grp:"httpConfig", 
		grp_name: "KEY"
	}
	
	$.ajax({
		url: "/httpConfigKeySelectList",
		contentType: "application/json; charset=utf-8",
		type: "POST",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("httpConfigKeyList err : "+e.responseText);
		},
		success: function(codeData){
			codeData = codeData.confKeySelectList;
			$.each(codeData, function(i){
				$("#modalHttpConfKey").append("<option value='"+codeData[i].key_code+"'>"+codeData[i].msg_code+"</option>");
			});
		}
	});
	
}
//프로토콜 버전 SelectBox
function setProtocolVerBox() {
	var dataObj = {
			protocol: 'TCP_HTTP'
	}
	
	$.ajax({
		url: "/httpProtocolVerSelectList",
		contentType: "application/json",
		data: JSON.stringify(dataObj),
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			
			//select box 초기화
			$("#selectProtocolVer").find("option").remove().end().append("<option value='-1'>선택</option>");
			
			var protocolData = result.protocolVerSelectList;
			
			var selectVer = $("#selectProtocolVerValue").val();
			
			$.each(protocolData, function(i){
				if(selectVer == protocolData[i].version){
					$("#selectProtocolVer").append("<option value='"+protocolData[i].version_idx+"'selected='selected'>"+protocolData[i].version+"</option>");
				} else {
					$("#selectProtocolVer").append("<option value='"+protocolData[i].version_idx+"'>"+protocolData[i].version+"</option>");
				}
			});
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	$("#modalConfRegistBtn").text("등록");
	$('#modalHttpConfKey').attr('disabled', false);
	$('#modalHttpConfKey').val("");
	$('#modalHttpConfValue').val("");
	$('#modalHttpConfUse').prop("checked", true);
	$('#modalHttpConfNote').val("");
	
	$("#modalUrRegistBtn").text("등록");
	//$('#modalHttpUriType').val("");
	$('#modalHttpUriValue').val("");
	$('#modalHttpUriNote').val("");
}