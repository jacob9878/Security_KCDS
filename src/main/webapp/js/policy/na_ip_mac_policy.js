//0: 등록, 1: 수정
var mode = 0;

$(function() {
	$("#naIpMacPageNumList").change(function(){
		var form = document.getElementById("naIpMacForm");
		form.submit();
	});
	
	//등록 버튼
	$("#naIpMacRegistBtn").click(function(){
		modalClear();
		$(".modal-title").text("IP·MAC 등록");
		$("#naIpMacModal #modalRegistBtn").text("등록");
		$('#naIpMacModal').modal('show');
	});

	//수정 버튼
	$("#naIpMacModifyBtn").click(function(){
		modalClear();
		var idx = $(":input:radio[name=selectNaIpMacIndex]:checked").val();
		var dataObj = {
				idx: Number(idx)
		}
		
		if(!idx){
			$(".modalWarnMsg").text("IP·MAC을 선택하세요.");
			$(".modalWarnSubMsg").text("* 수정 시 리스트에서 수정 할 항목이 선택되어야 합니다.");
			$('#policyWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/naIpMacModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("svrPolicyModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					$("#naIpMacModal .modal-title").text("IP·MAC 수정");
					$("#naIpMacModal #modalRegistBtn").text("수정");
					
					$('#modalIpMacDirect').val(data[0].direct);
					$('#modalIpMacSIp').val(data[0].s_ip);
					$('#modalIpMacSMac').val(data[0].s_mac);
					
					if(data[0].use_yn != 2) {
						$('#modalIpMacUse').prop("checked", true);
					} else {
						$('#modalIpMacUse').prop("checked", false);
					}
					
					$('#modalIpMacMemo').val(data[0].memo);
					
					$('#modalIpMacIdx').val(data[0].idx);
				},
				complete: function(response, textStatus) {
					$("#naIpMacModal .modalWarnText").hide();
					$('#naIpMacModal').modal('show');
				}
			});
		}
	});

	//삭제 버튼
	$("#naIpMacDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=selectNaIpMacIndex]:checked").val();
		if(!selectChk){
			$(".modalWarnMsg").text("IP·MAC을 선택하세요.");
			$(".modalWarnSubMsg").text("* 삭제 시 리스트에서 삭제 할 항목이 선택되어야 합니다.");
			$('#policyWarnModal').modal('show');
		} else {
			$(".modalDelSubMsg").text("* 삭제한 IP·MAC(은/는) 복구하실 수 없습니다.");
			$('#policyDelModal .btn-default').removeAttr("onclick");
			$('#policyDelModal .btn-default').attr("onclick", "modalIpMacDeleteBtn()");
			$('#policyDelModal').modal('show');
		}
	});
	
	//키 검색 버튼
	$("#modalMenuSearchBtn").click(function(){
		var policy_no = 0;
		
		var dataObj = {
				policy_no: Number(policy_no),
				process: "all"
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
					$(".modalSvrKeyTable > tbody").append("<tr>"+
															"<td>"+
															"<input type=radio id='selectSvrPolicyKeyCode' name='selectSvrPolicyKeyCode' value='"+keyListData[i].key_code+"'/>"+
															"</td>"+
															"<td>"+keyListData[i].msg_code+"</td>"+
														"</tr>");
				});
			},
			complete: function(response, textStatus) {
				$(".modal-svrPolicy-dialog").css({"width": "740px"});
				$(".modalSvrKeyDiv").show();
			}
		});
	});
});

function naIpMacSearch() {
	var form = document.getElementById("naIpMacForm");
	form.submit();
	return false;
}

function naIpMacGoPage(page) {
	var form = document.getElementById("naIpMacForm");
	document.getElementById("naIpMacPage").value = page;
	form.submit();
}

//등록/수정 모달
function naIpMacModalBtn(){
	var idx = $("#modalIpMacIdx").val(),
		direct = $("#modalIpMacDirect").val(),
		memo = $("#modalIpMacMemo").val(),
		s_ip = $("#modalIpMacSIp").val(),
		s_mac = $("#modalIpMacSMac").val(),
		use_yn = ($("input:checkbox[name=modalIpMacUse]").is(":checked") == true) ? 1 : 2,
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = ((use_yn == 2) ? "미사용" : "사용");
	
	var msg = "체계연동통제서버 IP·MAC "+mode_text+" : , 도메인 = "+direct+
			  ", 이름 = "+memo+", IP = "+s_ip+", MAC = "+s_mac+", 사용여부 = "+useyn_text;
	
	var dataObj = {
			direct: Number(direct),
			memo: memo,
			s_ip: s_ip,
			s_mac: s_mac,
			use_yn: Number(use_yn),
			msg: msg,
			idx: Number(idx)
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : direct, min:1, max:2, text:"도메인" },
		{ key : "TEXT02_PATTERN", value : memo, min:1, max:32, text:"이름" },
		{ key : "IPV46_PATTERN", value : s_ip, min:1, max:48, text:"IP" },
		{ key : "MAC_PATTERN", value : s_mac, min:1, max:24, text:"MAC" },
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
    }

	//중복 확인
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/naIpMacDuplicateChk",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("regist err : "+e.responseText);
			alert("중복 확인에 실패하였습니다.");
		},
		success: function(responseData) {
		   	if(responseData > 0){
		   		alert("동일한 IP 혹은 MAC이 존재합니다.");
		   	} else {
		   		//등록
				if(mode < 1) {
					$.ajax({
						contentType: "application/json; charset=utf-8",
						url: "/naIpMacRegist",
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
						   		$("#naIpMacModal").modal("hide");
						   		naIpMacSearch();
						   	} else {
						   		alert("등록에 실패하였습니다.");
						   	}
						}
					});
				} else { //수정
					$.ajax({
						contentType: "application/json; charset=utf-8",
						url: "/naIpMacModify",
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
						   		$("#naIpMacModal").modal("hide");
						   		naIpMacSearch();
						   	} else {
						   		alert("수정에 실패하였습니다.");
						   	}
						}
					});
				}
		   	}
		}
	});
}

//삭제 모달
function modalIpMacDeleteBtn(){
	var idx = $(":input:radio[name=selectNaIpMacIndex]:checked").val(),
		msg = "체계연동통제서버 IP·MAC 삭제 : idx = "+idx;
	
	var dataObj = {
			idx: Number(idx),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/naIpMacDel",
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
				naIpMacSearch();
		   	} else {
		   		alert("삭제에 실패하였습니다.");
		   	}
		}
	});
}

//Key 선택
function modalSvrKeySelectBtn(){
	var selKey = $(":input:radio[name=selectNaIpMacIndex]:checked").val();
	
	$('#modalSvrPolicyKey').val(selKey);
	
	$(".modalSvrKeyDiv").hide();
	$(".modal-svrPolicy-dialog").css({"width": "500px"});
}