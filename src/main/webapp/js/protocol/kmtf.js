//0: 등록, 1: 수정
var reg_mode = 0;

window.onload = function(){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
};

$(document).ready(function () {
    // 두 개의 input 값 업데이트 함수
    function updateCombinedValue() {
        var sendValue = $("#modalKmtfSendid").val(); // 첫 번째 input 값
        var recvValue = $("#modalKmtfRecvid").val(); // 두 번째 input 값

        // 각 값의 앞 두 글자 추출
        var firstTwoSend = sendValue ? sendValue.substring(0, 2) : '';
        var firstTwoRecv = recvValue ? recvValue.substring(0, 2) : '';

        // 합쳐서 다른 input에 값 설정
        var combinedValue = firstTwoSend + firstTwoRecv;
        $("#modalKmtfSendRecvCombined").val(combinedValue);
    }

    // 첫 번째 input의 입력 이벤트
    $("#modalKmtfSendid").on("input", function () {
        updateCombinedValue();
    });

    // 두 번째 input의 입력 이벤트
    $("#modalKmtfRecvid").on("input", function () {
        updateCombinedValue();
    });
    //검색조건
    $("#selectMid").change(function(){
		search_kmtf();
	});
    
    // 체크박스 클릭 이벤트
    $(document).on("change", "#modalKmtfCurd input[type='checkbox']", function () {
        var selectedValue = $(this).val(); // 클릭된 체크박스의 value
        var cCheckbox = $("#modalKmtfCurd input[type='checkbox'][value='C']"); // C 체크박스
        var uCheckbox = $("#modalKmtfCurd input[type='checkbox'][value='U']"); // U 체크박스

        // C 또는 U 클릭 시 처리
        if (selectedValue === 'C' || selectedValue === 'U') {
            // 기존 선택된 다른 체크박스가 있다면 초기화
            $("#modalKmtfCurd input[type='checkbox']").not("[value='C'], [value='U']").prop("checked", false);

            // C와 U 동시 선택 처리
            if (cCheckbox.is(":checked") && uCheckbox.is(":checked")) {
                // C와 U가 모두 선택된 경우 유지
                return;
            } else {
                // 하나만 선택되었다면 해당 값만 유지
                if (selectedValue === 'C') {
                    cCheckbox.prop("checked", true);
                    uCheckbox.prop("checked", false);
                } else if (selectedValue === 'U') {
                    uCheckbox.prop("checked", true);
                    cCheckbox.prop("checked", false);
                }
            }
        } else {
            // C와 U 외의 체크박스 선택 시
            cCheckbox.prop("checked", false);
            uCheckbox.prop("checked", false);

            // 현재 클릭된 체크박스만 유지
            $("#modalKmtfCurd input[type='checkbox']").not(this).prop("checked", false);
            $(this).prop("checked", true);
        }
    });
});

$(function() {
	// 등록 버튼
	$("#kmtfRegistBtn").click(function(){
		$.ajax({
			url:"/kmtfCodeList",
			contentType:"application/json",
			type:"POST",
			dataType:"json",
			error: function(e){
					console.log("search err : "+e.responseText);
				},
				success: function(result){
					// select box 및 check box 초기화
					$("#modalKmtfCurd").empty();
					$("#modalSelectKmtfMode").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					$("#modalSelectKmtfVersion").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					$("#modalSelectKmtfSendTime").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					
					var kmtfModeData = result.modeList,
						kmtfVersionData = result.versionList,
						kmtfCurdData = result.curdList,
						kmtfSendTimeData = result.sendTimeList;
					
					$.each(kmtfModeData, function(i){
						$("#modalSelectKmtfMode").append("<option value='"+kmtfModeData[i].key_code+"'>"+kmtfModeData[i].msg_code+"</option");
					});
					
					$.each(kmtfVersionData, function(i){
						$("#modalSelectKmtfVersion").append("<option value='"+kmtfVersionData[i].key_code+"'>"+kmtfVersionData[i].msg_code+"</option");
					});
					
					$.each(kmtfSendTimeData, function(i){
						$("#modalSelectKmtfSendTime").append("<option value='"+kmtfSendTimeData[i].key_code+"'>"+kmtfSendTimeData[i].msg_code+"</option");
					});
					
					$.each(kmtfCurdData, function(i){
						$("#modalKmtfCurd").append("<div class='modalKmtfCurdDiv'>"
													+"<input type='checkbox' id='curd_"+kmtfCurdData[i].key_code+"' name='curd' value='"+kmtfCurdData[i].key_code+"'>"+kmtfCurdData[i].msg_code+"</input>"
													+"</div>");
					});
	
				},
				complete: function() {
					kmtfModalClear(0);
					$("input:checkbox[name='curdDefault']").prop("checked", true);
					$('#kmtfModal').modal('show');
				}
		})
	});
	
	// 수정 버튼
	$("#kmtfModifyBtn").click(function(){
		var kmtfIdx = $(":input:radio[name=selectKmtfIdx]:checked").val();
		var dataObj = {
			idx : Number(kmtfIdx)
		}
		if(!kmtfIdx){
			$(".modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}else{
			$.ajax({
				url: "/kmtfCodeList",
				contentType: "application/json",
				type: "POST",
				dataType: "json",
				error: function(e){
					console.log("search err : "+e.responseText);
				},
				success: function(result) {
					// select box 및 check box 초기화
					$("#modalKmtfCurd").empty();
					$("#modalSelectKmtfMode").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					$("#modalSelectKmtfVersion").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					$("#modalSelectKmtfSendTime").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					
					var kmtfModeData = result.modeList,
						kmtfVersionData = result.versionList,
						kmtfCurdData = result.curdList,
						kmtfSendTimeData = result.sendTimeList;
					
					$.each(kmtfModeData, function(i){
						$("#modalSelectKmtfMode").append("<option value='"+kmtfModeData[i].key_code+"'>"+kmtfModeData[i].msg_code+"</option");
					});
					
					$.each(kmtfVersionData, function(i){
						$("#modalSelectKmtfVersion").append("<option value='"+kmtfVersionData[i].key_code+"'>"+kmtfVersionData[i].msg_code+"</option");
					});
					
					$.each(kmtfSendTimeData, function(i){
						$("#modalSelectKmtfSendTime").append("<option value='"+kmtfSendTimeData[i].key_code+"'>"+kmtfSendTimeData[i].msg_code+"</option");
					});
					
					$.each(kmtfCurdData, function(i){
						$("#modalKmtfCurd").append("<div class='modalKmtfCurdDiv'><input type='checkbox' id='curd_"+kmtfCurdData[i].key_code+"' name='curd' value='"+kmtfCurdData[i].key_code+"'>"+kmtfCurdData[i].msg_code+"</input></div>");
					});
					
					$.ajax({
						url: "/kmtfModifyView",
						contentType: "application/json; charset=utf-8",
						data: JSON.stringify(dataObj),
						type: "POST",
						error: function(e){
							console.log("kmtfModify View err : "+e.responseText);
						},	
						success: function(data) {
							var kmtfData = data.kmtfData;
							kmtfModalClear(1);
							$("#modalSelectKmtfMode").val(kmtfData[0].mode).prop("selected", true);
							$("#modalSelectKmtfVersion").val(kmtfData[0].version).prop("selected", true);
							let curdResult = kmtfData[0].curd;
							if(curdResult == 'CU'){
								$("#modalKmtfCurd input[type='checkbox'][value='C']").prop("checked", true);
								$("#modalKmtfCurd input[type='checkbox'][value='U']").prop("checked", true);
							}else{
								switch(curdResult) {
									case "C" : $("#modalKmtfCurd input[type='checkbox'][value='C']").prop("checked", true);
												break;
									case "U" :	$("#modalKmtfCurd input[type='checkbox'][value='U']").prop("checked", true);
												break;
									case "D" :	$("#modalKmtfCurd input[type='checkbox'][value='D']").prop("checked", true);
												break;	
									case "M" :	$("#modalKmtfCurd input[type='checkbox'][value='M']").prop("checked", true);
												break;				
								}
							}
							
							$("#modalKmtfSendid").val(kmtfData[0].send_id);
							$("#modalKmtfRecvid").val(kmtfData[0].recv_id);
							let sendrecvComine = kmtfData[0].mid.substring(0, 4);
							$("#modalKmtfSendRecvCombined").val(sendrecvComine);
							
							let serialNum = kmtfData[0].mid.substring(4);
							$("#modalKmtfUserSerial").val(serialNum);
							$("#modalSelectKmtfSendTime").val(kmtfData[0].send_time).prop("selected", true);
						},
						complete: function(response, textStatus) {
							$(".modalWarnText").hide();
							$("#modalKmtfIdx").val(kmtfIdx);
							$('#kmtfModal').modal('show');
						}
					});
				}
				
			});
		}
		
	});
	
	// 삭제 버튼
	$("#kmtfDeleteBtn").click(function(){
		// 필수 값 체크
		var idx = $(":input:radio[name=selectKmtfIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "kmtfDelete");
		}
	});
	
	// 동기화 버튼
	$("#kmtfPolicySynctBtn").click(function(){
		$("#kmtfSyncModal").modal("show");
	});
	
	//모달 등록/수정 버튼 클릭 시
	$("#modalKmtfRegistBtn").click(function(){
		var idx = $("#modalKmtfIdx").val(),
			version_idx = $("#selectKmtfProtocolVer").val(),
			mode = $("#modalSelectKmtfMode option:selected").val(),
			version = $("#modalSelectKmtfVersion option:selected").val(),
			curd = "",
			send_id = $("#modalKmtfSendid").val(),
			recv_id = $("#modalKmtfRecvid").val(),
			mid = $("#modalKmtfSendRecvCombined").val() + $("#modalKmtfUserSerial").val(),
			send_time = $("#modalSelectKmtfSendTime option:selected").val(),
			regModeText = (reg_mode == 0? msgs.TX008:msgs.TX009),
			kmtfUrl = (reg_mode == 0? "/kmtfRegist":"/kmtfModify");
			 
		if($('input:checkbox[name="curd"]:checked').length > 0){
			 curd = $('input:checkbox[name="curd"]:checked')  // 체크된 체크박스 선택
	            .map(function() { return $(this).val(); })  // 값만 추출
	            .get()  // jQuery 객체를 일반 배열로 변환
	            .join("");  // 배열을 ,로 결합
		}	
	
		var msg = msgs.MN043+" "+regModeText+":"+ msgs.TX044+ "= " +mode+"," + msgs.TX045+ "= " + version + ","+ msgs.TX043 + "= "+mid+"," +msgs.TX049 + "= "+send_time;  
		var dataObj={
			idx: Number(idx),
			version_idx: Number(version_idx),
			mode: mode, 
			version: Number(version),
			curd: curd,
			send_id: send_id,
			recv_id: recv_id,
			mid: mid,
			send_time: send_time,
			msg: msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "ENGNUM", value : send_id, min:1, max:32, text:msgs.TX048},
			{ key : "ENGNUM", value : recv_id, min:1, max:32, text:msgs.TX047},
			{ key : "KMTFENGNUM", value : mid, max:8, text:msgs.TX043},
			{ key : "NUM", value : version, min:1, max:9, text:msgs.TX045},
			{ key : "ENG", value : mode, min:1, max:32, text:msgs.TX044},
			{ key : "ENG", value : curd, min:1, max:32, text:msgs.TX046},
			{ key : "ENG", value : send_time, min:1, max:32, text:msgs.TX049}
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
	    //ajax 호출
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: kmtfUrl,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(regModeText + msgs.AL002)
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(regModeText + msgs.AL001);
			   		$('#kmtfModal').modal('hide');
			   		search_kmtf();
			   	} else {
			   		alert(regModeText + msgs.AL002);
			   	}
			}
		});
	});
	
});

//삭제 확인 버튼 클릭 시
$(document).on('click', '#kmtfDelete', function(e) {
	e.stopImmediatePropagation();
  	var version_idx = $("#selectKmtfProtocolVer").val(),
  		idx = $(":input:radio[name=selectKmtfIdx]:checked").val();
	var msg = msgs.PT006+" "+msgs.TX010+" : " + idx;
	var dataObj = {
		version_idx : Number(version_idx),
		idx : Number(idx),
		msg : msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/kmtfDelete",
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
		   		search_kmtf();
		   	} else {
		   		alert(msgs.TX010 + msgs.AL002);
		   	}
			$("#deleteModal").modal("hide");
		}
	});
});

function search_kmtf(){
	var searchObj = {"version_idx" : $("#selectKmtfProtocolVer").val(), "selectMid" : $("#selectMid").val()};
	$(".bodyContent").load("/protocol/kmtf", searchObj);
}

//모달 초기화
function kmtfModalClear( getMode ){
	reg_mode = getMode;
	var regModeText = (reg_mode == 0? msgs.TX008:msgs.TX009);
	$(".modal-title").text(msgs.PT006+" "+regModeText);
	$("#modalKmtfRegistBtn").text(regModeText);
	$('#modalSelectKmtfMode').val("");
	$('#modalSelectKmtfVersion').val("");
	$('#modalKmtfCurd').val("");
	$('#modalSelectKmtfSendTime').val("");
	$('#modalKmtfSendid').val("");
	$('#modalKmtfRecvid').val("");
	$('#modalKmtfSendRecvCombined').val("");
	$('#modalKmtfUserSerial').val("");
	$('.modalWarnText').hide();
}