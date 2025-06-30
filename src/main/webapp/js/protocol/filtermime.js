
//0: 등록, 1: 수정
var mode = 0;

window.onload = function(){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
};

//filter_mime 삭제
$(document).on('click', '#filterDeleteBtn', function(e) {
	
	var idx_checked = $(":input:radio[name=selectfilterMimeIdx]:checked");
	
	if(idx_checked === 0){
		$("#warnModal .modalWarnSubMsg").text(msgs.TX008+msgs.DI008);
		$("#warnModal").modal("show");
		return;
	}
	
	e.stopImmediatePropagation();
	var idx = $(":input:radio[name=selectfilterMimeIdx]:checked").val()
		msg =  msgs.PT001+" "+msgs.TX140+msgs.TX010+" "+msgs.TX112+" = "+idx;
	
	var dataObj = {
			idx: Number(idx),
			msg: msg
	}
	deleteAjax("/filterMimeDelete", dataObj);
});

$(function() {
	
	 //검색조건
    $("#selectMime").change(function(){
		search_mime();
	});
	
	//검색조건
    $("#selectFilterMime").change(function(){
		search_mime();
	});
	
	
	// filtermime 등록 버튼
	$("#filterMimeRegistBtn").click(function(){
		var mime_idx_check = $("input[type=radio][name=selectMimeIdx]:checked"),
			mime_idx = $("input[type=radio][name=selectMimeIdx]:checked").val(),
			version_idx = $("#selectProtocolVer").val(),
			division = 1,
			blocked = 1,
		  	msg = msgs.PT001+" "+msgs.TX038+msgs.TX008+" : "+msgs.DI009+" = "+division;

		
		var dataObj = {
			mime_idx : Number(mime_idx),
			version_idx : Number(version_idx),
			division : division,
			blocked : blocked,
			msg : msg
			
		}
		
				
		if(mime_idx_check.length === 0){
			if ( mime_idx.length === 0 ){
				$("#warnModal .modalWarnSubMsg").text(msgs.TX008+msgs.DI008);
				$("#warnModal").modal("show");
				return;
			}
		}
		
		
		//ajax 호출
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/filterMimeRegist",
			type:"POST",
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log(e);
				alert(msgs.TX008+ msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){	
			   		search_mime();
			   	} else {
			   		alert(msgs.TX008+ msgs.AL002);
			   	}
			}	
		});	

	});
	
});
//삭제 ajax 호출
function deleteAjax(url, dataObj){
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: url,
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
		   	alert(msgs.TX010+msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		   	if(result == "success"){
		   		$("#deleteModal").modal("hide");
		   		search_mime();
		   	} else {
		   		alert(msgs.TX010+msgs.AL002);
		   	}
		}
	});
}

//조회
function search_mime(){
	var searchObj = {"version_idx" : $("#selectProtocolVer").val(), 
					"selectMime" : $("#selectMime").val(),
					"selectFilterMime" : $("#selectFilterMime").val()};
	$(".bodyContent").load("/protocol/mime_type", searchObj);
}
