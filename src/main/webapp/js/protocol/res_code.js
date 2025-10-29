//0: 등록, 1: 수정
var mode = 0;
$(function() {
	//리스트 색상 초기화
	$(".colorTdGray").parent().css("background-color", "#e8e8e8");
	
	//전체 체크
	$("#codeAllOptions").change(function(){
		$("input[name=codeOptions]").prop("checked", $(this).prop("checked"));
	});
	
	//옵션 수정 시
	$("input[name=codeOptions]").change(function(){
		$("#codeAllOptions").prop("checked", false);
	});
	
	// 수정 버튼
	$("#resCodeModifyBtn").click(function(){
		resCodeModalClear(1);
		$('#resCodeModal').modal('show');
	});
	
	//모달 등록/수정 버튼 클릭 시
	$("#modalResCodegistBtn").click(function(){
		var idx = $("input[name=resCodeIdx]").val(),
			version_idx = $("#version_idx").val(),
			division = 0,
			verifie_type = 0,
			code = 0,
			modeText = $(this).text(),
			resCodeUrl = "/resCodeModify";
		$("input[name='codeOptions']:checked").each(function() {
	        code +=Number($(this).val());
	    });
	
		var msg = msgs.PT004+" "+modeText+":"+"["+ msgs.TX145 + "= "+code+"]";  
		var dataObj={
			idx: Number(idx),
			version_idx: Number(version_idx),
			division: Number(division), 
			verifie_type: Number(verifie_type),
			code: String(code),
			msg: msg
		}
		
		if ( code > 0 ){
			//필수 값 체크
			var objArr = [
				{ key : "NUM_0_31", value : code, range:true, min:1, max:2, text:msgs.TX145}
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
	    }
	    //ajax 호출
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: resCodeUrl,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(modeText + msgs.AL002)
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(modeText + msgs.AL001);
			   		$('#resCodeModal').modal('hide');
			   		$("#syncTag").val("false");
			   		search_resCode();
			   	} else {
			   		alert(modeText + msgs.AL002);
			   	}
			}
		});
	});
	
});

function search_resCode(){
	var searchObj = {"version_idx" : $("#version_idx").val()};
	$(".bodyContent").load("/protocol/res_code", searchObj);
}

//모달 초기화
function resCodeModalClear( getMode ){
	mode = getMode;
	var modeText = (mode == 0? msgs.TX008:msgs.TX009);
	$(".modal-title").text(msgs.PT004+" "+modeText);
	$("#codeAllOptions").prop("checked", false);
	$("input[name=codeOptions]").prop("checked", false);
	$('input[name="codeOptions"]').each(function() {
		if ( $(this).attr("class") == "isChecked" ){
			$(this).prop('checked', true);
		}
    });
    if ($('input[name="codeOptions"]').length === $('input[name="codeOptions"]:checked').length){
		$("#codeAllOptions").prop("checked", true);
	}
	$('#modalResCodegistBtn').text(modeText);
	$('.modalWarnText').hide();
}