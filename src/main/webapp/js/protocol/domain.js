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
});	

$(function() {
	// 등록 버튼
	$("#domainRegistBtn").click(function(){
		domainModalClear(0);
		$("#domainRegistModal").modal('show');
	});
	
	//모달 등록/수정 버튼 클릭 시
	$("#modalDomainRegistBtn").click(function(){
		var idx = $("#modalDomainIdx").val(),
			version_idx = $("#selectHttpProtocolVer").val(),
			division = $("#modalDivision option:selected").val(),
			verifie_type = $("#modalVerifieType option:selected").val(),
			domain = $("#modalDomain").val(),
			blocked = ($("input:checkbox[name=modalBlocked]").is(":checked") == true) ? 1 : 2,
			regModeText = (reg_mode == 0? msgs.TX008:msgs.TX009),
			domainUrl = (reg_mode == 0? "/domainRegist":"/domainModify"),
			blocked_text = (blocked == 2) ? "차단" : "허용",
			mode_text = (mode < 1) ? "등록" : "수정";
			
		var msg = "도메인 관리 "+mode_text+" : 구분자 = "+division+", 검증 방식 = "+verifie_type
			  +", 도메인 = "+domain+", 차단 여부 = "+blocked_text;	
			  
		var dataObj = {
			idx : Number(idx),
			version_idx : Number(version_idx),
			division : Number(division),
			verifie_type : Number(verifie_type),
			domain : domain,
			blocked : Number(blocked),
			msg : msg
		}
	
		//필수 값 체크
		var objArr = [	
			{ key : "NUM", value : division, min:1, max:1, text:msgs.TX114},
			{ key : "NUM", value : verifie_type, min:1, max:1, text:msgs.TX131},
			{ key : "IPTEXT_PATTERN", value : domain, min:1, max:511, text:msgs.TX038},
			{ key : "NUM", value : blocked, min:1, max:1, required:false, text:msgs.TX123},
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
			url: domainUrl,
			type:"POST",
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
			
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(regModeText + msgs.AL001);
			   		$('#domainRegistModal').modal('hide');
			   		search_domain();
			   	} else {
			   		alert(regModeText + msgs.AL002);
			   	}
			}	
		
		});
			  
	});
});

function search_domain(){
	var searchObj = {"version_idx" : $("#selectHttpProtocolVer").val(), "selectDomain" : $("#selectDomain").val()};
	$(".bodyContent").load("/protocol/domain", searchObj);
}
//모달 초기화
function domainModalClear( getMode ){
	reg_mode = getMode;
	var regModeText = (reg_mode == 0? msgs.TX008:msgs.TX009);
	$(".modal-title").text(msgs.PT006+" "+regModeText);
	$('#modalDomainRegistBtn').text(regModeText);
	$('#modalDivision').val("");
	$('#modalVerifieType').val("");
	$('#modalDomain').val("");
	$('#modalBlocked').val("");
	$('.modalDomainWarnText').hide();
}
	