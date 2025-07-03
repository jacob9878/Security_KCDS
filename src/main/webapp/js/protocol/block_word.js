//0: 등록, 1: 수정
var mode = 0;
$(function() {
	//검색조건
    $("#selectBlockWord").change(function(){
		search_blockWord();
	});
	
	// 등록 버튼
	$("#blockWordRegistBtn").click(function(){
		blockWordModalClear(0);
		$('#blockWordModal').modal('show');
	});
	
	// 수정 버튼
	$("#blockWordModifyBtn").click(function(){
		var idx = $(":input:radio[name=selectBlockWordIdx]:checked");
		if ( idx.length === 0 ){
			$(".modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}else{
			blockWordModalClear(1);
			const tr = idx.closest('tr');
			$("#modalBlockWordDivision").val(tr.find('td').eq(2).attr('class'));
			$("#modalBlockWord").val(tr.find('td').eq(3).text());
			$('#blockWordModal').modal('show');
		}
	});
	
	// 삭제 버튼
	$("#blockWordDeleteBtn").click(function(){
		// 필수 값 체크
		var idx = $(":input:radio[name=selectBlockWordIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "blockWordDelete");
		}
	});
	
	//모달 등록/수정 버튼 클릭 시
	$("#modalBlockWordRegistBtn").click(function(){
		var idx = $(":input:radio[name=selectBlockWordIdx]:checked").val(),
			version_idx = $("#version_idx").val(),
			division = $("#modalBlockWordDivision").val(),
			verifie_type = 0,
			word = $("#modalBlockWord").val(),
			modeText = $(this).text(),
			blockWordUrl = (mode == 0? "/blockWordRegist":"/blockWordModify");
	
		var msg = msgs.PT003+" "+modeText+":"+"[" + msgs.DI009+ "= " + division + ","+ msgs.TX143 + "= "+word+"]";  
		var dataObj={
			idx: Number(idx),
			version_idx: Number(version_idx),
			division: Number(division), 
			verifie_type: Number(verifie_type),
			word: word,
			msg: msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "NUM", value : division, min:1, max:2, text:msgs.DI009},
			{ key : "BLOCK_WORD_PATTERN", value : word, min:1, max:256, text:msgs.TX143}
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
			url: blockWordUrl,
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
			   		$('#blockWordModal').modal('hide');
			   		$("#syncTag").val("false");
			   		search_blockWord();
			   	} else {
			   		alert(modeText + msgs.AL002);
			   	}
			}
		});
	});
	
});

//삭제 확인 버튼 클릭 시
$(document).on('click', '#blockWordDelete', function( e ) {
	e.stopImmediatePropagation();
  	var idx = $(":input:radio[name=selectBlockWordIdx]:checked").val();
	var msg = msgs.PT003+" "+msgs.TX010+" : " + idx;
	var dataObj = {
		idx : Number(idx),
		msg : msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/blockWordDelete",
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
		   		$("#syncTag").val("false");
		   		search_blockWord();
		   	} else {
		   		alert(msgs.TX010 + msgs.AL002);
		   	}
			$("#deleteModal").modal("hide");
		}
	});
});

function search_blockWord(){
	var searchObj = {"version_idx" : $("#version_idx").val(), "selectBlockWord" : $("#selectBlockWord").val()};
	$(".bodyContent").load("/protocol/block_word", searchObj);
}

//모달 초기화
function blockWordModalClear( getMode ){
	mode = getMode;
	var modeText = (mode == 0? msgs.TX008:msgs.TX009);
	$(".modal-title").text(msgs.PT003+" "+modeText);
	$("#modalBlockWordRegistBtn").text(modeText);
	//$('#modalBlockWordDivision').val("");
	$('#modalBlockWord').val("");
	$('.modalWarnText').hide();
}