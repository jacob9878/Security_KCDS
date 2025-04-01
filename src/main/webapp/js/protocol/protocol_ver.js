//0: 등록, 1: 수정
var mode = 0;
var protocolChkValue = 0;

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});

	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("protocolVerForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	// L4 protocol 선택시 L7프로토콜 선택
	$(".l4Selectbox").change(function(){
		var id = $(this).attr("id");
		var l4Protocol = $("#"+id+" option:selected").text();
		var l7Protocol = $(this).closest('li, tr').find('.l7Selectbox').attr("id");
		if(l4Protocol != "전체"){
			getL7Protocol(l4Protocol, l7Protocol);
		}
		else{
			$("#"+l7Protocol).find("option").remove().end().append("<option value=''>전체</option>");
		}
	}); 
	
	//등록 버튼
	$("#protocolRegistBtn").click(function(){
		modalClear();
		
		$('#protocolVerModal').modal('show');
	});

	//수정 버튼
	$("#protocolModifyBtn").click(function(){
		var protocolVerIdx = $(":input:radio[name=selectProtocolVerIdx]:checked").val();
		
		var dataObj = {
				version_idx: Number(protocolVerIdx)
		}
		
		if(!protocolVerIdx){
			$(".modalWarnSubMsg").text("* 프로토콜 버전 수정 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#protocolVerWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/protocolVerModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("policyModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					$(".modal-title").text("프로토콜 버전 수정");
					$("#modalRegistBtn").text("수정");
					$(".modalPolicyNoDiv").css("display","block");
					
					var protocol = data[0].protocol.split("_");
					$('#modalL4Protocol').val(protocol[0]).prop("selected", true);
					getL7Protocol(protocol[0], "modalL7Protocol", protocol[1]);
					
					$('#modalProtocolVer').val(data[0].version);
					
					if(data[0].use_yn != 2) {
						$('#modalProtocolUse').prop("checked", true);
					} else {
						$('#modalProtocolUse').prop("checked", false);
					}
					
					$('#modalProtocolNote').val(data[0].note);
					$('#modalProtocolVerIdx').val(data[0].version_idx);
				},
				complete: function() {
					$(".modalWarnText").hide();
					$(".modalProtocolChkText").hide();
					protocolChkValue = 1;
					
					$('#protocolVerModal').modal('show');
				}
			});
		}
	});

	//삭제 버튼
	$("#protocolDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=selectProtocolVerIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* 프로토콜 버전 삭제 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#protocolVerWarnModal').modal('show');
		} else {
			$('#protocolVerDelModal').modal('show');
		}
	});
	
	//프로토콜 리스트
	$.ajax({
		url: "/protocolSelectList",
		contentType: "application/json",
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			//select box 초기화
			$("#selectProtocol").find("option").remove().end().append("<option value=''>전체</option>");
			$("#modalProtocol").find("option").remove().end().append("<option value=''>선택</option>");
			
			var protocolData = result.protocolSelectList;
			
			var selectVer = $("#selectProtocolVerValue").val();
			
			$.each(protocolData, function(i){
				if(selectVer == protocolData[i].grp_name){
					$("#selectProtocol").append("<option value='"+protocolData[i].grp_name+"'selected='selected'>"+protocolData[i].msg_code+"</option>")
				} else {
					$("#selectProtocol").append("<option value='"+protocolData[i].grp_name+"'>"+protocolData[i].msg_code+"</option>")
				}
			}); 
			$.each(protocolData, function(i){
				$("#modalProtocol").append("<option value='"+protocolData[i].grp_name+"'>"+protocolData[i].msg_code+"</option>")
			}); 
		}
	});
	
	//중복확인 버튼
	$(".modalChkBtn").click(function(){
		var version = $("#modalProtocolVer").val();
		var version_idx = $("#modalProtocolVerIdx").val();
		
		var dataObj = {
				version: version,
				version_idx : version_idx
		}
		
		if (version != ""){
			$.ajax({
				url: "/protocolVerChk",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("protocolVerChk err : "+e.responseText);
				},
				success: function(data){
					if(data > 0) {
						//중복된 ID 존재
						$(".modalWarnText").hide();
						$(".modalProtocolChkText").show();
						$(".modalProtocolChkText").css("color", "#e65454");
						$(".modalProtocolChkText").text("이미 사용 중인 프로토콜 버전입니다.");
						
						protocolChkValue = 0;
					} else {
						//사용 가능한 ID 입력 값 체크
						var key = /^[A-Za-z0-9ㄱ-ㅎ|ㅏ-ㅣ|가-힣@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\s]+$/;	
						var pattern = eval(key);
						if ( !pattern.test(version) ){
							$(".modalWarnText").show();
							$(".modalWarnText > span").text("프로토콜 버전의 입력값이 유효하지 않습니다.");
							
							$(".modalProtocolChkText").show();
							$(".modalProtocolChkText").css("color", "#e65454");
							$(".modalProtocolChkText").text("사용 불가능한 버전명입니다.");
				        } else {
				        	$(".modalWarnText").hide();
							$(".modalProtocolChkText").show();
							$(".modalProtocolChkText").css("color", "green");
							$(".modalProtocolChkText").text("사용 가능한 프로토콜 버전입니다.");
							
							protocolChkValue = 1;
				        }
					}
				}
			});
		} else {
			$(".modalProtocolChkText").hide();
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("프로토콜 버전을 입력하세요.");
		}
	});
	
	//ID 변경 시 중복확인 flag 초기화
	$("#modalProtocolVer").change(function(){
		$(".modalProtocolChkText").hide();
		protocolChkValue = 0;
	});
});

function search() {
	var form = document.getElementById("protocolVerForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("protocolVerForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("protocolVerForm");
	
	form.action = "/protocolVerExcel";
	
	form.submit();

	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var version_idx = $("#modalProtocolVerIdx").val(),
		l4Protocol = $("#modalL4Protocol option:selected").val(),
		l7Protocol = $("#modalL7Protocol option:selected").val(),
		protocol = (l7Protocol==""? "" : l4Protocol+"_"+l7Protocol),
		version = $("#modalProtocolVer").val(),
		use_yn = ($("input:checkbox[name=modalProtocolUse]").is(":checked") == true) ? 1 : 2,
		note = $("#modalProtocolNote").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (use_yn == 2) ? "미사용" : "사용",
		msg = "프로토콜 버전 "+mode_text+" : 프로토콜 = "+protocol+", 프로토콜 버전 = "+version+", 사용여부 = "+useyn_text+", 비고 = "+note;
	
	var dataObj = {
			version_idx: Number(version_idx),
			protocol: protocol,
			version: version,
			use_yn: Number(use_yn),
			note: note,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "TEXT_PATTERN", value : protocol.replace("_",""), min:1, max:32, text:"프로토콜" },
		{ key : "TEXT_PATTERN", value : version, min:3, max:32, text:"프로토콜 버전" },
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
	
	//ID 중복 확인 체크
	if((protocolChkValue < 1 && mode < 1) || protocolChkValue == 0) {
		event.stopPropagation();
        event.preventDefault();
        
        $(".modalWarnText").show();
		$(".modalWarnText > span").text("프로토콜 버전 중복 확인을 해주세요.");
		
		protocolChkValue = 0;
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
	
	if(protocolChkValue > 0) {
		//등록
		if(mode < 1) {
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/protocolVerRegist",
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
				   		window.location.reload();
				   	} else {
				   		alert("등록에 실패하였습니다.");
				   	}
				}
			});
		} else { //수정
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/protocolVerModify",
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
				   		window.location.reload();
				   	} else {
				   		alert("수정에 실패하였습니다.");
				   	}
				}
			});
		}
	}
}

//삭제 모달
function modalDeleteBtn(){
	var protocolVerIdx = $(":input:radio[name=selectProtocolVerIdx]:checked").val(),
		protocolVer = $(":input:radio[name=selectProtocolVerIdx]:checked").parent().parent().children().eq(3).text(),
		msg = "프로토콜 버전 삭제 : 프로토콜 버전 = "+protocolVer;
	
	var dataObj = {
			version_idx: Number(protocolVerIdx),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/protocolVerDelete",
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
		   		window.location.reload();
		   	} else {
		   		alert("삭제에 실패하였습니다.");
		   	}
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text("프로토콜 버전 등록");
	$("#modalRegistBtn").text("등록");
	$(".modalPolicyNoDiv").css("display","none");
	
	$('#modalL4Protocol').val("");
	$('#modalL7Protocol').find("option").remove().end().append("<option value=''>선택</option>");
	$('#modalProtocolVer').val("");
	
	$('#modalProtocolUse').prop("checked", true);
	
	$('#modalProtocolNote').val("");
	$('#modalProtocolVerIdx').val("");
	
	$(".modalWarnText").hide();
	$(".modalProtocolChkText").hide();
	$(".modalProtocolChkText").text("");
}

function getL7Protocol( l4Protocol, l7Protocol, selecteKey){
	var dataObj = {
		grp: "protocol",
		grp_name: l4Protocol
	}
	$.ajax({
		url: "/getCodeLists",
		contentType: "application/json",
		type: "POST",
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			//select box 초기화
			$("#"+l7Protocol).find("option").remove().end().append("<option value=''>선택</option>");
			var protocolData = result.codeList;
			$.each(protocolData, function(i){
				$("#"+l7Protocol).append("<option value='"+protocolData[i].msg_code+"' "+(protocolData[i].msg_code == selecteKey? "selected" : "")+">"+protocolData[i].msg_code+"</option>")
			});
		}
	});
}