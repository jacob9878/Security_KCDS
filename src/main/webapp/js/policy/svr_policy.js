//0: 등록, 1: 수정
var mode = 0;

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
		
		var form = document.getElementById("svrPolicyForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//등록 버튼
	$("#svrPolicyRegistBtn").click(function(){
		modalClear();
		
		$('#svrPolicyModal').modal('show');
	});

	//수정 버튼
	$("#svrPolicyModifyBtn").click(function(){
		modalClear();
		var idx = $(":input:radio[name=selectSvrPolicyIdx]:checked").val();
		
		var dataObj = {
				idx: Number(idx)
		}
		
		if(!idx){
			$(".modalWarnSubMsg").text("* 상세 정책 수정 시 정책이 선택되어야 합니다.");
			
			$('#svrPolicyWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/svrPolicyModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("svrPolicyModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					
					$(".modal-title").text("상세 정책 수정");
					$("#modalRegistBtn").text("수정");
					
					$('#modalSvrPolicyNo').val(data[0].policy_no);
					$('#modalSvrPolicyNo').attr('disabled', true);
					
					$('#modalSvrPolicyKey').val(data[0].conf_key);
					$('#modalSvrPolicyValue').val(data[0].conf_value);
					$('#modalSvrPolicyName').val(data[0].conf_name);
					
					if(data[0].use_yn != 2) {
						$('#modalSvrPolicyUse').prop("checked", true);
					} else {
						$('#modalSvrPolicyUse').prop("checked", false);
					}
					
					$('#modalSvrPolicyNote').val(data[0].note);
					
					$('#modalSvrPolicyIdx').val(data[0].idx);
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$('#svrPolicyModal').modal('show');
				}
			});
		}
	});

	//삭제 버튼
	$("#svrPolicyDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=selectSvrPolicyIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* 상세 정책 삭제 시 정책이 선택되어야 합니다.");
			
			$('#svrPolicyWarnModal').modal('show');
		} else {
			$('#svrPolicyDelModal').modal('show');
		}
	});
	
	//키 검색 버튼
	$("#modalMenuSearchBtn").click(function(){
		var policy_no = $("#modalSvrPolicyNo").val();
		
		if(!policy_no){
			$(".modal-svrPolicy-dialog").css({"width": "500px"});
			$(".modalSvrKeyDiv").hide();
			
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("정책 번호를 입력하세요.");
			
			return;
		} else {
			var dataObj = {
					policy_no: Number(policy_no)
			}
			
			//Key 리스트
			$.ajax({
				url: "/svrPolicyCodeKeyList",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("svrPolicyCodeKeyList err : "+e.responseText);
				},
				success: function(data){
					var keyListData = data.keyList;
					
					$(".modalSvrKeyTable > tbody").find("tr").remove();
					
					$.each(keyListData, function(i){
						$(".modalSvrKeyTable > tbody").append("<tr><td><input type=radio id='selectSvrPolicyKeyCode' name='selectSvrPolicyKeyCode' value='"+keyListData[i].key_code+"'/></td><td>"+keyListData[i].msg_code+"</td></tr>");
					});
				},
				complete: function(response, textStatus) {
					$(".modal-svrPolicy-dialog").css({"width": "700px"});
					$(".modalSvrKeyDiv").show();
				}
			});
		}
	});
	
	//동기화 버튼
	$("#svrPolicySynctBtn").click(function(){
		$('#svrPolicySyncModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("svrPolicyForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("svrPolicyForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

//등록/수정 모달
function modalRegistBtn(){
	var idx = $("#modalSvrPolicyIdx").val(),
		policy_no = $("#modalSvrPolicyNo").val(), 
		conf_key = $("#modalSvrPolicyKey").val(),
		conf_value = $("#modalSvrPolicyValue").val(),
		conf_name = $("#modalSvrPolicyName").val(),
		use_yn = ($("input:checkbox[name=modalSvrPolicyUse]").is(":checked") == true) ? 1 : 2,
		note = $("#modalSvrPolicyNote").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (use_yn == 2) ? "미사용" : "사용";
	
	var msg = "상세 정책 "+mode_text+" : 서비스 번호 = "+policy_no+", Key = "+conf_key+", Value = "+conf_value+", Name = "+conf_name+", 사용여부 = "+useyn_text+", 비고 = "+note;
	
	var dataObj = {
			policy_no: Number(policy_no),
			conf_key: conf_key,
			conf_value: conf_value,
			conf_name: conf_name,
			use_yn: Number(use_yn),
			note: note,
			msg: msg,
			idx: Number(idx)
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : policy_no, min:1, max:32, text:"서비스 번호" },
		{ key : "TEXT02_PATTERN", value : conf_key, min:1, max:32, text:"Key" },
		{ key : "TEXT02_PATTERN", value : conf_value, min:1, max:32, text:"Value" },
		{ key : "TEXT02_PATTERN", value : conf_name, min:1, max:32, text:"Name" },
		{ key : "TEXT_PATTERN", value : note, required:false, min:2, max:256, text:"비고" }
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
			url: "/svrPolicyRegist",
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
			url: "/svrPolicyModify",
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

//삭제 모달
function modalDeleteBtn(){
	var idx = $(":input:radio[name=selectSvrPolicyIdx]:checked").val(),
		msg = "상세 정책 삭제 : idx = "+idx;
	
	var dataObj = {
			idx: Number(idx),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/svrPolicyDelete",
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

//기동/정지 모달
function modalSyncBtn(){
	var msg = "상세 정책 동기화 요청";
	
	var dataObj = {
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/svrPolicySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("policySync err : "+e.responseText);
			alert("동기화 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert("동기화 요청에 성공하였습니다.");
				window.location.reload();
			} else {
				alert("동기화 요청에 실패하였습니다. Result >> "+result);
			}
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text("상세 정책 등록");
	$("#modalRegistBtn").text("등록");
	
	$('#modalSvrPolicyNo').val("");
	$('#modalSvrPolicyNo').attr('disabled', false);
	
	$('#modalSvrPolicyKey').val("");
	
	$('#modalSvrPolicyValue').val("");
	$('#modalSvrPolicyName').val("");
	$('#modalSvrPolicyUse').prop("checked", true);
	
	$('#modalSvrPolicyNote').val("");
	
	$('.modalWarnText').hide();
	$('.modalWarnText').val("");
	
	$('#modalSvrPolicyIdx').val("");
	
	$(".modalSvrKeyDiv").hide();
	$(".modal-svrPolicy-dialog").css({"width": "500px"});
}

//Key 선택
function modalSvrKeySelectBtn(){
	var selKey = $(":input:radio[name=selectSvrPolicyKeyCode]:checked").val();
	
	$('#modalSvrPolicyKey').val(selKey);
	
	$(".modalSvrKeyDiv").hide();
	$(".modal-svrPolicy-dialog").css({"width": "500px"});
}