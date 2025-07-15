$(document).ready(function (){
	//메뉴 클릭 이벤트
	var sBtn = $(".sidebar-menu > .treeview");
	sBtn.find("a").click(function(){
		sBtn.removeClass("focus");
		$(this).parent().addClass("focus");
	});
	
	var mTab = $(".nav.menu-tab > .nav-item");
	mTab.find("a").click(function(){
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		$(this).parent().addClass("active");
		$(this).addClass("active");
		
		var tabId = $(this).attr("href");
		if(tabId=="#commonproxy"){
			$("#naproxy").removeClass("show active in");
			$("#naproxy").hide();
			$("#cdsproxy").removeClass("show active in");
			$("#cdsproxy").hide();
		} else if(tabId=="#naproxy"){
			$("#cdsproxy").removeClass("show active in");
			$("#cdsproxy").hide();
			$("#commonproxy").removeClass("show active in");
			$("#commonproxy").hide();
		} else {
			$("#commonproxy").removeClass("show active in");
			$("#commonproxy").hide();
			$("#naproxy").removeClass("show active in");
			$("#naproxy").hide();
		}
		
		$(tabId).addClass("show active in");
		$(tabId).show();
		$("input[name='tabId']").val(tabId);
	});
	
	
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	var tabId = $("#tabId").val().replace("#","");
	$("#tab"+tabId).click();
});


$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	var syncTag = $("#syncTag").val();
	// 메뉴 클릭시 동기화 여부 확인 절차 추가
	$('.sidebar-menu a').on('click', function (e) {
		if( syncTag == "false" ){
			e.preventDefault(); // (선택) 링크 이동 막기
			alert("정책 변경 후 동기화가 이루어지지 않았습니다.\n동기화 요청 후 이동해주시기 바랍니다.");
		}
	});	
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("commonProxyForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//수정 버튼
	$("#proxyConfigModifyBtn").click(function(){
		//필수 값 체크
		var proxyConfigKey = $(":input:radio[name=selectCommonProxyConfigKey]:checked").val();
		
		var dataObj = {
				idx: Number(proxyConfigKey)

		}
		console.log("test");
		if(!proxyConfigKey){
			$('#proxyConfigWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/naCodeList",
				contentType: "application/json",
				type: "POST",
				dataType: "json",
				error: function(e){
					console.log("search err : "+e.responseText);
				},
				success: function(result){
					$("#modalProxyConfigLogMask").empty();
					
					var logMaskData = result.logMaskList;
					
					$.each(logMaskData, function(i){
						$("#modalProxyConfigLogMask").append("<div class='modalProxyLogMaskDiv'>"+
																"<label><input type='checkbox' name='logMask' value='"+logMaskData[i].key_code+"'>"
																+logMaskData[i].msg_code+"</input></label></div>");
					});
			
					$.ajax({
						url: "/proxyConfigModifyView",
						contentType: "application/json; charset=utf-8",
						data: JSON.stringify(dataObj),
						type: "POST",
						error: function(e){
							console.log("proxyConfigModifyView err : "+e.responseText);
						},
						success: function(data){
							
							if(data[0].location == 1){
								$('#modalNaProxyLocation').val("H");
							}else{
								$('#modalNaProxyLocation').val("N");
							}
							$('#modalProxyConfigKey').val(data[0].pkey);
							$('#valueFilter').val(data[0].filter);
							
							if(data[0].filter == "CODE-proxy-G_LOG_MASK-chk"){
								$('#modalProxyConfigValue').hide();
								$('#naUseYNPattern').hide();
								$('#modalProxyConfigLogMask').show();
								setBitOptions("logMask", data[0].value);
							}else if(data[0].filter == "YN_PATTERN"){	
								if(data[0].value == 1){
									$("input:checkbox[name=naUseYNPatternValue]").prop("checked", true);
									$('#modalProxyConfigLogMask').hide();
									$('#modalProxyConfigValue').hide();
									$('#naUseYNPattern').show();
									$('#naUseYNPatternValue').val(data[0].value);
								}else{
									$("input:checkbox[name=naUseYNPatternValue]").prop("checked", false);
									$('#modalProxyConfigValue').hide();;
									$('#modalProxyLogMask').hide();
									$('#naUseYNPattern').show();
									$('#naUseYNPatternValue').val(data[0].value);
								}
								
							}else {
								$('#naUseYNPattern').hide();
								$('#modalProxyConfigLogMask').hide();
								$('#modalProxyConfigValue').show();
								$('#modalProxyConfigValue').val(data[0].value);
							}
							$('#modalNaProxyIdx').val(proxyConfigKey);
							$('#modalProxyConfigNote').val(data[0].note);
						},
						complete: function(response, textStatus) {
							$(".modalWarnText").hide();
							$('#proxyConfigModal').modal('show');
						}
					});
				}
			});
		}
	});
	
	$("#proxyConfigSyncBtn").click(function(){
		$('#proxySyncModal').modal('show');
	});
});

function search() {
	var form = document.getElementById(getFormId());
	if ($(form).find('input[name="syncTag"]').length === 0) {
		var syncTag = $("#syncTag").val();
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
	var form = document.getElementById(getFormId());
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
	
	$("#page").val(page);
	
	form.submit();
}

function cdsGoPage(page) {
var form = document.getElementById(getFormId());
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
	$("#proxyPage").val(page);
	form.submit();
}

//수정 모달
function naModalRegistBtn(){
	
	var pkey = $("#modalProxyConfigKey").val(),
		value,
		filter = $("#valueFilter").val(),
		note = $('#modalProxyConfigNote').val(),
		location = $('#modalNaProxyLocation').val(),
		msg = "Proxy 수정 : 도메인 : "+location+", key 이름 : "+pkey+", Notes : "+note,
		tabId = $("#tabId").val(),
		locationValue;
		
		if(location  == 'H'){
			locationValue = 1;
		}else{
			locationValue = 2;
		}
		
		if ( filter.includes('chk')){
			value=0;
			$("input[name='logMask']:checked").each(function() {
		        value +=Number($(this).val());
		    });
		    value = String(value);
		}
		else if ( filter.includes('YN_PATTERN')){
			value = ($("input:checkbox[name=naUseYNPatternValue]").is(":checked") == true) ? 1 : 2;
		}
		else{
			value = $("#modalProxyConfigValue").val();
			var objArr = [
				{ key : filter, value : value, range:true, min:1, max:32, text:pkey }
		 	];
		 	var retObj = nullChk(objArr);
			if (!retObj.ret){
				$(".modalWarnText").show();
				$(".modalWarnText > span").text(retObj.msg);
				return;
			}
			retObj = validChk(objArr);
			if (!retObj.ret){
				$(".modalWarnText").show();
				$(".modalWarnText > span").text(retObj.msg);
				return;
		    }
		}
		
		var dataObj = {
			location: Number(locationValue),
			pkey: pkey,
			value: value,
			tabId: tabId,
			msg: msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
				url: "/proxyConfigModify",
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
					   alert(msgs.TX009+msgs.AL001);
					   $("#syncTag").val(false);
					   search();
					} else {
					   	alert(msgs.TX009+msgs.AL002);
					}
				}
		});	
}

//동기화 모달
function modalSyncBtn(){
	var tabId = $('#tabId').val();
	var msg = msgs.MN016+" "+msgs.TX011+msgs.TX054+"/"+tabId;
	$("#syncTag").val(true);
		var dataObj = {
			tabId : tabId,
			msg: msg
		}
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/proxyConfigSync",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("proxySync err : "+e.responseText);
				alert(msgs.TX011+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if(result == "success"){
					alert(msgs.TX011+msgs.AL001);
					search();
				} else {
					alert(msgs.TX011+msgs.AL002+ " " +result);
				}
			}
		});
}

function getFormId(){
	var activeTab = $("#tabId").val(), retStr="commonProxyForm";
	
	if(activeTab=="#cdsproxy"){
		retStr = "cdsProxyForm";
	} 
	else if (activeTab=="#naproxy"){
		retStr = "naProxyForm";
	}
	return retStr;
}



//get bitMask data
function setBitOptions( name, value ){
	$("input[name='"+name+"']").each(function() {
        if ( Number($(this).val()) & Number(value) ){
			$(this).prop("checked", true);
		}
    });
}