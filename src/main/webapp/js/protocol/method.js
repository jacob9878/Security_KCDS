//0: 등록, 1: 수정
var mode = 0;
$(function() {
	
	//리스트 색상 초기화
	$(".colorTdGray").parent().css("background-color", "#e8e8e8");
	
	//전체 체크
	$("#methodAllOptions").change(function(){
		$("input[name=methodOptions]").prop("checked", $(this).prop("checked"));
	});
	
	//옵션 수정 시
	$("input[name=methodOptions]").change(function(){
		$("#methodAllOptions").prop("checked", false);
	});
	
	// 수정 버튼
	$("#resMethodModifyBtn").click(function(){
		methodModalClear(1);
		$('#methodModal').modal('show');
	});
	
	//모달 등록/수정 버튼 클릭 시
	$("#modalMethodregistBtn").click(function(){
		var idx = $("input[name=methodIdx]").val(),
			version_idx = $("#version_idx").val(),
			division = 0,
			method = 0,
			modeText = $(this).text(),
			resCodeUrl = "/methodModify";
		$("input[name='methodOptions']:checked").each(function() {
	        method +=Number($(this).val());
	    });
	
		var msg = msgs.PT008+" "+modeText+":"+"["+ msgs.TX146 + "= "+method+"]";  
		var dataObj={
			idx: Number(idx),
			version_idx: Number(version_idx),
			division: Number(division), 
			method: Number(method),
			msg: msg
		}
		
		if ( method > 0 ){
			//필수 값 체크
			var objArr = [
				{ key : "NUM", value : method, min:1, max:2, text:msgs.TX146}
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
			   		$('#methodModal').modal('hide');
			   		$("#syncTag").val("false");
			   		search_method();
			   	} else {
			   		alert(modeText + msgs.AL002);
			   	}
			}
		});
	});
});

function search_method(){
	var searchObj = {"version_idx" : $("#version_idx").val()};
	$(".bodyContent").load("/protocol/method", searchObj);
}

//모달 초기화
function methodModalClear( getMode ){
	mode = getMode;
	var modeText = (mode == 0? msgs.TX008:msgs.TX009);
	$(".modal-title").text(msgs.PT008+" "+modeText);
	$("input[name=methodOptions]").prop("checked", false);
	$("#methodAllOptions").prop("checked", false);
	$('input[name="methodOptions"]').each(function() {
		if ( $(this).attr("class") == "isChecked" ){
			$(this).prop('checked', true);
		}
    });
    if ($('input[name="methodOptions"]').length === $('input[name="methodOptions"]:checked').length){
		$("#methodAllOptions").prop("checked", true);
	}
	$('#modalMethodregistBtn').text(modeText);
	$('.modalWarnText').hide();
}