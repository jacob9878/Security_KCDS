//0: 등록, 1: 수정
var mode = 0;
var protocolChkValue = 0;

$(function() {
	// 메뉴 클릭시 동기화 여부 확인 절차 추가
	$('.sidebar-menu a').on('click', function (e) {
		var syncTag = $("#syncTag").val();
		if( syncTag != "true" ){
			e.preventDefault(); // (선택) 링크 이동 막기
			alert(msgs.DI026 + "\n" + msgs.DI027);
		}
	});	

	//변경시 즉시 조회
	$("#pageNumList, #selectL7Protocol, #selectProtocolVer").change(function(){
		search();
	});
	
	$('#protocolVerSyncBtn').click(function(){
		$("#syncModal").modal("show");
		$("#syncModal  .btn-default").attr("id", "protocolVerSync");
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
		modalClear(0);
		$('#protocolVerModal').modal('show');
	});

	//수정 버튼
	$("#protocolModifyBtn").click(function(){
		modalClear(1);
		var protocolVerIdx = $(":input:radio[name=selectProtocolVerIdx]:checked");
		$("#modalProtocolVerIdx").val(protocolVerIdx.val());
		if ( protocolVerIdx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			const tr = protocolVerIdx.closest('tr');
			$("#modalL4Protocol").val(tr.find('td').eq(3).text().split("_")[0]);
			var l7Protocol = tr.find('td').eq(3).text().split("_")[1];
			getL7Protocol($("#modalL4Protocol").val(), "modalL7Protocol", l7Protocol);
			$("#modalProtocolVer").val(tr.find('td').eq(4).text());
			getOptionsProtocol(l7Protocol);
			//common
			var common = tr.find('td').eq(5).text();
			if ( common != ""){
				$('input[name=commonOptions]').each(function() {
					var text = $(this).siblings('span').text().trim();
					if (common.includes(text)) {
					  	$(this).prop("checked", true);
					}
				});
			}
			
			//detail
			var detail = tr.find('td').eq(6).text();
			if ( detail != "" ){
				$('input[name=detailOptions]').each(function() {
					var text = $(this).siblings('span').text().trim();
					if (detail.includes(text)) {
					  	$(this).prop("checked", true);
					}
				});
			}
			$("#protocolVerModal").modal("show");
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
			$("#selectProtocol").find("option").remove().end().append("<option value=''>"+msgs.TX036+"</option>");
			$("#modalProtocol").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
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
						$(".modalProtocolChkText").text(getMsg(msgs.DI020, [msgs.TX040]));
						
						protocolChkValue = 0;
					} else {
						var objArr = [
							{ key : "TEXT_PATTERN", value : version, min:1, max:32, text:msgs.TX040 }
						 ];
						var retObj = validChk(objArr);
						if (!retObj.ret){
							$(".modalWarnText").show();
							$(".modalWarnText > span").text(retObj.msg);
							return;
					    }
					    else{
							$(".modalWarnText").hide();
							$(".modalProtocolChkText").show();
							$(".modalProtocolChkText").css("color", "green");
							$(".modalProtocolChkText").text(getMsg(msgs.DI021, [msgs.TX040]));
							protocolChkValue = 1;
						}
					}
				}
			});
		} else {
			$(".modalProtocolChkText").hide();
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(getMsg(msgs.LO007, [msgs.TX040]));
		}
	});
	
	//ID 변경 시 중복확인 flag 초기화
	$("#modalProtocolVer").change(function(){
		$(".modalProtocolChkText").hide();
		protocolChkValue = 0;
	});
	
	//L7변경 시 옵션 불러오기
	$("#modalL7Protocol").change(function(){
		getOptionsProtocol($(this).val());
	});
	
	//등록/ 수정 모달 확인 버튼
	$("#modalRegistBtn").click(function(){
		var version_idx = $("#modalProtocolVerIdx").val(),
		l4Protocol = $("#modalL4Protocol option:selected").val(),
		l7Protocol = $("#modalL7Protocol option:selected").val(),
		protocol = (l7Protocol==""? "" : l4Protocol+"_"+l7Protocol),
		version = $("#modalProtocolVer").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		commonOptions=0, detailOptions=0, commonOptionsName="", detailOptionsName="",
		url = (mode == 0 ? "/protocolVerRegist" : "/protocolVerModify");
		
		$('input[name=commonOptions]:checked').each(function() {
		  	commonOptions += parseInt($(this).val(), 16);
		  	commonOptionsName+=$(this).siblings('span').text().trim()+",";
		});
		
		$('input[name=detailOptions]:checked').each(function() {
		  	detailOptions += parseInt($(this).val(), 16);
		  	detailOptionsName+=$(this).siblings('span').text().trim()+",";
		});
		
		var optionCnt = $('.detailOptionsLabel').filter(':visible').length+$('.commonOptionsLabel').filter(':visible').length;
		//옵션은 최소 1개 이상 선택되어야 함.
		if ( commonOptions == 0 && detailOptions == 0 && optionCnt > 0 ){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.TX139+msgs.DI023);
			return;
		}
		var msg = msgs.TX040+mode_text+" : "+msgs.TX107+" = "+protocol+", "+msgs.TX040+" = "+version+", "+msgs.TX108+" = "+commonOptionsName+" "+msgs.TX109+" = "+detailOptionsName;
		var dataObj = {
			version_idx: Number(version_idx),
			protocol: protocol,
			version: version,
			common_options: Number(commonOptions),
			detail_options: Number(detailOptions),
			msg: msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "TEXT_PATTERN", value : protocol.replace("_",""), min:1, max:32, text:msgs.TX107 },
			{ key : "TEXT_PATTERN", value : version, min:2, max:32, text:msgs.TX040 },
		 ];
		var retObj = nullChk(objArr);
		if (!retObj.ret){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
		}
		
		//프로토콜 버전 중복 확인 체크
		if((protocolChkValue < 1 && mode < 1) || protocolChkValue == 0) {
		    $(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI022);
			protocolChkValue = 0;
			return;
		}
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			return;
	    }
	    
	    $.ajax({
			contentType: "application/json; charset=utf-8",
			url: url,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(mode_text+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(mode_text+msgs.AL001);
			   		$("#syncTag").val(false);
			   		search();
			   	} else {
			   		alert(mode_text+msgs.AL002);
			   	}
			}
		});
	});
	
	//삭제 버튼 클릭 시
	$("#protocolDeleteBtn").click(function(){
		var idx = $(":input:radio[name=selectProtocolVerIdx]:checked"),
		policyUsed = idx.parent().parent().children().eq(7).text();
		if ( policyUsed.trim() == msgs.TX099 ){
			$("#warnModal2 .modalWarnMsg").text(msgs.DI030);
			$("#warnModal2 .modalWarnSubMsg").text(msgs.DI031);
			$("#warnModal2").modal("show");
			return;
		}
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "protocolVerDelete");
		}
	});
});//end

//삭제 확인 버튼 클릭 시
$(document).on('click', '#protocolVerDelete', function() {
  	var protocolVerIdx = $(":input:radio[name=selectProtocolVerIdx]:checked").val(),
  		protocol = $(":input:radio[name=selectProtocolVerIdx]:checked").parent().parent().children().eq(3).text(),
		protocolVer = $(":input:radio[name=selectProtocolVerIdx]:checked").parent().parent().children().eq(4).text(),
		msg =  msgs.TX040+" "+msgs.TX010+": "+msgs.TX040+" = "+protocolVer;
	
	//사용일때
	var dataObj = {
			version_idx: Number(protocolVerIdx),
			protocol : protocol,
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
			alert(msgs.TX010+msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    if(result == "success"){
		   		alert(msgs.TX010+msgs.AL001);
		   		search();
		   	} else {
		   		alert(msgs.TX010+msgs.AL002);
		   	}
		}
	});
});

//프로토콜상세 동기화
$(document).on('click', '#protocolVerSync', function(e) {
	e.stopImmediatePropagation();
	var	msg =  msgs.MN013+" "+msgs.TX011;
	
	$("#syncTag").val(true);
	$("#syncModal").modal("hide");
	var dataObj = {
			msg : msg,
			tabId : "#na",
			cmd : "policy"
	}
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policySyncCmd",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("protocolVerSync err : "+e.responseText);
		   	alert(msgs.TX011+msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		   	if(result == "success"){
		   		alert(msgs.TX011+msgs.AL001);
		   	} else {
		   		alert(msgs.TX011+msgs.AL002);
		   	}
		}
	});
});

function search() {
	var form = document.getElementById("protocolVerForm");
	form.action = "/protocolVer";
	var syncTag = $("#syncTag").val();
	if ($(form).find('input[name="syncTag"]').length === 0) {
		const newInput = $('<input>', {
			type: 'hidden',
			name: 'syncTag',
			value: syncTag
		});
		$(form).append(newInput);
	}else{
		$('input[name="syncTag"]').val(syncTag);
	}
	form.submit();
	return false;
}

function goPage(page) {
	$("#page").val(page);
	search();
}

function doExcel() {
	var form = document.getElementById("protocolVerForm");
	form.action = "/protocolVerExcel";
	form.submit();
	return false;
}

//모달 초기화
function modalClear( getMode ){
	mode = getMode;
	protocolChkValue = getMode;
	var modeText = (mode == 0? msgs.TX008:msgs.TX009);
	$(".modal-title").text(msgs.TX040+modeText);
	$("#modalRegistBtn").text(modeText);
	$(".modalPolicyNoDiv").css("display","block");
	$("#modalL4Protocol").attr("disabled", (getMode > 0));
	$("#modalL7Protocol").attr("disabled", (getMode > 0));
	$(".options").hide();
	$('#modalL4Protocol').val("");
	$('#modalL7Protocol').find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
	$('#modalProtocolVer').val("");
	$(':input:checkbox[name=commonOptions]').prop("checked", false);
	$(':input:checkbox[name=detailOptions]').prop("checked", false);
	$('#modalProtocolVerIdx').val("");
	$(".modalWarnText").hide();
	$(".modalProtocolChkText").hide();
	$(".modalProtocolChkText").text("");
}
// L7옵션 선택 시 L4 옵션 가져오기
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
			$("#"+l7Protocol).find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
			var protocolData = result.codeList;
			$.each(protocolData, function(i){
				if ( protocolData[i].msg_code != 'DSCMS'){ // DSCMS의 경우 Accept만 등록할수 있도록 하기 위해 추가
					$("#"+l7Protocol).append("<option value='"+protocolData[i].msg_code+"' "+(protocolData[i].msg_code == selecteKey? "selected" : "")+">"+protocolData[i].msg_code+"</option>")
				}
			});
		}
	});
}
// 공통 옵션 및 상세 옵션 프로토콜 별로 가져오기
function getOptionsProtocol( l4Protocol ){
	$("#commonOptions").hide();
	$('input[name=commonOptions]').prop('checked', false);
	$("#detailOptions").hide();
	$('input[name=detailOptions]').prop('checked', false);
	var dataObj = {grp : "protocol_options", grp_name : l4Protocol.toLowerCase()};
	$.ajax({
		url: "/getCodeLists",
		contentType: "application/json; charset=utf-8",
		data: JSON.stringify(dataObj),
		type: "POST",
		error: function(e){
			console.log("protocolVerChk err : "+e.responseText);
		},
		success: function(data){
			var code = data.codeList[0];
			if ( data.codeList.length > 0 ){
				//keyCode = Common, msg_code = Detail
				//common
				if ( code.key_code > 0){
					$('input[name=commonOptions]').each(function() {
						let hexValue = $(this).val();
						let intValue = parseInt(hexValue, 16);
						if ((code.key_code & intValue) != intValue) {
							$(this).closest('label').hide();
						}else{
							$(this).closest('label').show();
						}
					});
					$("#commonOptions").show();
				}
				
				//detail
				if ( code.msg_code > 0){
					$('input[name=detailOptions]').each(function() {
						let hexValue = $(this).val();
						let intValue = parseInt(hexValue, 16);
						if ((code.msg_code & intValue) != intValue) {
							$(this).closest('label').hide();
						}else{
							if ( code.key_code < 1 ){
								$(this).prop("checked",true);
							}
							$(this).closest('label').show();
						}
					});
					$("#detailOptions").show();
				}
			}
		}
	});
}