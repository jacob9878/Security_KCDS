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
$(function() {
	// var scrollTopBefore = $(window).scrollTop();
	 var checkedDomainIdx = $(":input:radio[name=selectDomainIdx]:checked");
     if (checkedDomainIdx.length) {
         checkedDomainIdx.focus(); // 포커스 주기
     }
    // $(window).scrollTop(scrollTopBefore); // 스크롤 위치 복원
     
     
    //검색조건
    $("#selectDomain").change(function(){
		search_domain();
	});
	
	//검색조건
    $("#selectUri").change(function(){
		search_domain();
	});
	
	// 도메인 클릭 시 URI 조회
	$("input[type=radio][name=selectDomainIdx]").change(function(){
		search_domain();
	});
	
	// 도메인 등록 버튼
	$("#domainRegistBtn").click(function(){
		domainModalClear(0, msgs.TX038);
		$("#domainRegistModal").modal('show');
	});
	
	// 도메인 수정 버튼
	$("#domainModifyBtn").click(function(){
		domainModalClear(1, msgs.TX038);
		var idx = $("input[type=radio][name=selectDomainIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			const tr = idx.closest('tr');
			$("#modalDivision").val(tr.find('td').eq(2).attr('class'));
			$("#modalVerifieType").val(tr.find('td').eq(3).attr('class'));
			$("#modalDomain").val(tr.find('td').eq(4).text());
			//차단이 아닌 경우 허용
			if ( tr.find('td').eq(5).attr('class') < 2 ){
				$("#modalBlocked").prop("checked", true);
			}
			else{
				$('#modalBlocked').prop("checked", false);
			}
		$("#domainRegistModal").modal('show');
		}
	});
	
	// 도메인 삭제 버튼
	$("#domainDeleteBtn").click(function(){
		// 필수 값 체크
		var idx = $(":input:radio[name=selectDomainIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "domainDelete");
		}
	});
	
	//도메인 모달 등록/수정 버튼 클릭 시
	$("#modalDomainRegistBtn").click(function(){
		var idx = $("input[type=radio][name=selectDomainIdx]:checked").val(),
			version_idx = $("#selectProtocolVer").val(),
			division = $("#modalDivision option:selected").val(),
			verifie_type = $("#modalVerifieType option:selected").val(),
			domain = $("#modalDomain").val(),
			blocked = ($("input:checkbox[name=modalBlocked]").is(":checked") == true) ? 1 : 2,
			domainUrl = (mode == 0? "/domainRegist":"/domainModify"),
			blocked_text = (blocked == 2) ? msgs.TX126 : msgs.TX125,
			modeText = $(this).text(),
			filterDomain="";
			
		var msg = msgs.PT001+" "+msgs.TX038+modeText+" : "+msgs.DI009+" = "+division+", "+msgs.TX131+" = "+verifie_type
			  +", "+msgs.TX038+" = "+domain+", "+msgs.TX123+" = "+blocked_text;	
			  
		var dataObj = {
			idx : Number(idx),
			version_idx : Number(version_idx),
			division : Number(division),
			verifie_type : Number(verifie_type),
			domain : domain,
			blocked : Number(blocked),
			msg : msg
		}
		
		switch(Number(division)){
			case 1: filterDomain="DOMAIN"; break;
			case 2: filterDomain="MAIL"; break;
			case 3: filterDomain="IPV46"; break;
			case 4: filterDomain="PHONE"; break;
		}
		switch(Number(verifie_type)){
			case 2: filterDomain+="_ASTAR"; break;
		}
		filterDomain+="_PATTERN";
	
		//필수 값 체크
		var objArr = [	
			{ key : "NUM", value : division, min:1, max:2, text:msgs.DI009},
			{ key : "NUM", value : verifie_type, min:1, max:2, text:msgs.TX131},
			{ key : filterDomain, value : domain, min:3, max:511, text:msgs.TX038},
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
				console.log(e);
				alert(modeText + msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(modeText + msgs.AL001);
			   		$('#domainRegistModal').modal('hide');
			   		$("#syncTag").val("false");
			   		search_domain();
			   	} else {
			   		alert(modeText + msgs.AL002);
			   	}
			}	
		
		});
	});
	
	// URI 등록 버튼
	$("#uriRegistBtn").click(function(){
		var domainIdx = $("input[type=radio][name=selectDomainIdx]:checked");
		if ( domainIdx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX038+msgs.DI019);
			$("#warnModal").modal("show");
		}else{
			domainModalClear(0, msgs.TX140);
			$("#uriRegistModal").modal('show');
		}
	});
	
	// URI 수정 버튼
	$("#uriModifyBtn").click(function(){
		domainModalClear(1, msgs.TX140);
		var domainIdx = $("input[type=radio][name=selectDomainIdx]:checked");
		if ( domainIdx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX038+msgs.DI019);
			$("#warnModal").modal("show");
			return;
		}
		var idx = $("input[type=radio][name=selectUriIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			const tr = idx.closest('tr');
			$("#modalUriVerifieType").val(tr.find('td').eq(2).attr('class'));
			$("#modalUri").val(tr.find('td').eq(3).text());
			//차단이 아닌 경우 허용
			if ( tr.find('td').eq(4).attr('class') < 2 ){
				$("#modalUriBlocked").prop("checked", true);
			}
			else{
				$('#modalUriBlocked').prop("checked", false);
			}
		$("#uriRegistModal").modal('show');
		}
	});
	
	// URI 삭제 버튼
	$("#uriDeleteBtn").click(function(){
		// 필수 값 체크
		var idx = $(":input:radio[name=selectUriIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "uriDelete");
		}
	});
	
	//URI 모달 등록/수정 버튼 클릭 시
	$("#modalUriRegistBtn").click(function(){
		var idx = $("input[type=radio][name=selectUriIdx]:checked").val(),
			domain_idx = $("input[type=radio][name=selectDomainIdx]:checked").val()
			division = 0,
			verifie_type = $("#modalUriVerifieType option:selected").val(),
			uri = $("#modalUri").val(),
			blocked = ($("input:checkbox[name=modalUriBlocked]").is(":checked") == true) ? 1 : 2,
			uriUrl = (mode == 0? "/uriRegist":"/uriModify"),
			blocked_text = (blocked == 2) ? msgs.TX126 : msgs.TX125,
			modeText = $(this).text(),
			filterUri="URI_PATTERN";
			
		var msg = msgs.PT001+" "+msgs.TX140+modeText+" : domain_idx = "+domain_idx+", "+msgs.TX131+" = "+verifie_type
			  +", "+msgs.TX038+" = "+uri+", "+msgs.TX123+" = "+blocked_text;	
			  
		var dataObj = {
			idx : Number(idx),
			domain_idx : Number(domain_idx),
			division : Number(division),
			verifie_type : Number(verifie_type),
			uri : uri,
			blocked : Number(blocked),
			msg : msg
		}
	
		//필수 값 체크
		var objArr = [	
			{ key : "NUM", value : verifie_type, min:1, max:1, text:msgs.TX131},
			{ key : filterUri, value : uri, min:1, max:511, text:msgs.TX140},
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
			url: uriUrl,
			type:"POST",
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log(e);
				alert(modeText + msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(modeText + msgs.AL001);
			   		$('#uriRegistModal').modal('hide');
			   		$("#syncTag").val("false");
			   		search_domain();
			   	} else {
			   		alert(modeText + msgs.AL002);
			   	}
			}	
		
		});
			  
	});
});
//도메인 삭제
$(document).on('click', '#domainDelete', function(e) {
	e.stopImmediatePropagation();
	var idx = $(":input:radio[name=selectDomainIdx]:checked").val()
		msg =  msgs.PT001+" "+msgs.TX038+msgs.TX010+" "+msgs.TX112+" = "+idx;
	
	var dataObj = {
			idx: Number(idx),
			msg: msg
	}
	deleteAjax("/domainDelete", dataObj);
});

//Uri 삭제
$(document).on('click', '#uriDelete', function(e) {
	e.stopImmediatePropagation();
	var idx = $(":input:radio[name=selectUriIdx]:checked").val()
		msg =  msgs.PT001+" "+msgs.TX140+msgs.TX010+" "+msgs.TX112+" = "+idx;
	
	var dataObj = {
			idx: Number(idx),
			msg: msg
	}
	deleteAjax("/uriDelete", dataObj);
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
		   		alert(msgs.TX010+msgs.AL001);
		   		$("#deleteModal").modal("hide");
		   		$("#syncTag").val("false");
		   		search_domain();
		   	} else {
		   		alert(msgs.TX010+msgs.AL002);
		   	}
		}
	});
}

//조회
function search_domain(){
	var searchObj = {"version_idx" : $("#selectProtocolVer").val(), 
					"selectDomain" : $("#selectDomain").val(),
					"selectUri" : $("#selectUri").val(),
					"selectDomainIdx" : $(":input:radio[name=selectDomainIdx]:checked").val()};
					console.log(searchObj);
	$(".bodyContent").load("/protocol/domain", searchObj);
}

//모달 초기화
function domainModalClear( getMode, title ){
	mode = getMode;
	var modeText = (mode == 0? msgs.TX008:msgs.TX009);
	$(".modal-title").text(msgs.PT001+" "+title+modeText);
	$('#modalDivision').val("");
	$('#modalVerifieType').val("");
	$('#modalDomain').val("");
	$('#modalBlocked').prop("checked", false);
	$('#modalDomainRegistBtn').text(modeText);
	
	$('#modalUriVerifieType').val("");
	$('#modalUri').val("");
	$('#modalUriBlocked').prop("checked", false);
	$('#modalUriRegistBtn').text(modeText);
	
	$('.modalWarnText').hide();
}
	