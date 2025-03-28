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
		$('#tabId').val(tabId);
	});
	
	
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
});


$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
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
		console.log("proxyConfigKey : " + proxyConfigKey);
		
		var dataObj = {
				idx: Number(proxyConfigKey)
		}
		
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
						$("#modalProxyConfigLogMask").append("<div class='modalProxyLogMaskDiv'><input type='checkbox' id='logMask' name='logMask"+logMaskData[i].msg_code+"' value='"+logMaskData[i].key_code+"'>"+logMaskData[i].msg_code+"</input></div>");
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
							console.log(data);
							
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
								logMaskCheckBox(data[0].value);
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
								$('#modalProxyValue').val(data[0].value);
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
	var form = document.getElementById("commonProxyForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("commonProxyForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

//수정 모달
function naModalRegistBtn(){
	
	var idx = $("#modalNaProxyIdx").val(), 
	 	pkey = $("#modalProxyConfigKey").val(),
		value = $("#modalProxyConfigValue").val(),
		logMask_text = "",
		chkValue = 0;
		
	var tabId = $(this).attr("href");
	if(tabId == "#naproxy"){
		if($('input:checkbox[id="logMask"]:checked').length > 0 ){
		if($('input[name="logMaskINFO"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskINFO"]').val());
			logMask_text += " INFO";
		}
		if($('input[name="logMaskDEBUG"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskDEBUG"]').val());
			logMask_text += " DEBUG";
		}
		if($('input[name="logMaskWARNING"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskWARNING"]').val());
			logMask_text += " WARNING";
		}
		if($('input[name="logMaskERROR"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskERROR"]').val());
			logMask_text += " ERROR";
		}
		if($('input[name="logMaskSYSLOG"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskSYSLOG"]').val());
			logMask_text += " SYSLOG";
		}
		
		log_mask = chkValue;
	}else if(value == "" && $('input:checkbox[id="logMask"]:checked').length == 0){
		event.stopPropagation();
        event.preventDefault();
		$(".modalWarnText").show();
		$(".modalWarnText > span").text("value를 " +msgs.DI007);
		
		return;
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
		{ key : "TEXT", value : pkey, min:2, max:31, text:"key" },
		{ key : "TEXT", value : value, min:1, max:255, text:"value" },
	 ];
	
	if(pkey=="log_mask" && (value == "" || value == null)){
		value = log_mask;
		
		//필수 값 체크
		if (value == null || value  == 0){
			event.stopPropagation();
	        event.preventDefault();
			
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
		}
	
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	}
		
		var dataObj = {
				idx: Number(idx),
				value: value,
		}
	
	if(pkey == "log_mask"){
	//필수 값 체크
	var objArr = [
		{ key : "TEXT", value : value, min:1, max:255, text:"value" },
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (pkey == "integrity_schedule"){
		var objArr = [
			{ key : "NUM", value : value, range:true, min:1, max:65535, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (pkey == "integrity_precision") {
		var objArr = [
			{ key : "NUM_0_1", value : value, range:true, min:1, max:1, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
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
		   		alert("수정에 성공하였습니다.");
		   		nasearch();
		   	} else {
		   		alert("수정에 실패하였습니다.");
		   	}
		}
		});	
	}
	
	// 공통 관리의 경우 cds config_proxy도 같이 수정되어야함. 
	else{
		if($('input:checkbox[id="logMask"]:checked').length > 0 ){
		if($('input[name="logMaskINFO"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskINFO"]').val());
			logMask_text += " INFO";
		}
		if($('input[name="logMaskDEBUG"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskDEBUG"]').val());
			logMask_text += " DEBUG";
		}
		if($('input[name="logMaskWARNING"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskWARNING"]').val());
			logMask_text += " WARNING";
		}
		if($('input[name="logMaskERROR"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskERROR"]').val());
			logMask_text += " ERROR";
		}
		if($('input[name="logMaskSYSLOG"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskSYSLOG"]').val());
			logMask_text += " SYSLOG";
		}
		
		log_mask = chkValue;
	}else if(value == "" && $('input:checkbox[id="logMask"]:checked').length == 0){
		event.stopPropagation();
        event.preventDefault();
		$(".modalWarnText").show();
		$(".modalWarnText > span").text("value를 " +msgs.DI007);
		
		return;
	}
	
	if(pkey=="log_mask" && (value == "" || value == null)){
		value = String(log_mask)
	}
	
	var dataObj = {
			idx: Number(idx),
			value: value
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "TEXT", value : value, min:1, max:255, text:"value" },
	 ];
	
	if(pkey == "log_mask"){
	} else if (pkey == "integrity_schedule"){
		var objArr = [
			{ key : "NUM", value : value, range:true, min:2, max:4, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (pkey == "integrity_precision") {
		var objArr = [
			{ key : "NUM_0_1", value : value, range:true, min:1, max:1, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (pkey == "inet_udp_lifetime") {
		var objArr = [
			{ key : "NUM", value : value, min:7, max:45, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else {
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	}
		
		var dataObj = {
				idx: Number(idx),
				value: value,
		}
	
	if(pkey == "log_mask"){
	//필수 값 체크
	var objArr = [
		{ key : "TEXT", value : value, min:1, max:255, text:"value" },
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (pkey == "integrity_schedule"){
		var objArr = [
			{ key : "NUM", value : value, range:true, min:1, max:65535, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (pkey == "integrity_precision") {
		var objArr = [
			{ key : "NUM_0_1", value : value, range:true, min:1, max:1, text:"value" }
		 ];
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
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
		   		alert("수정에 성공하였습니다.");
		   		nasearch();
		   	} else {
		   		alert("수정에 실패하였습니다.");
		   	}
		}
		});	
		
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/proxyModify",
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
		   		alert("cds 수정에 성공하였습니다.");
		   		nasearch();
		   	} else {
		   		alert("cds 수정에 실패하였습니다.");
		   	}
		}
		});	
	}
	
}

//동기화 모달
function modalSyncBtn(){
	var selectTab = $('#tabId').val();
	
	if(selectTab == "#cdsproxy"){
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cdsProxySync",
			type: "POST",
			cache: false,
			dataType: "json",
			error: function(e){
				console.log("cdsProxySyncd\ err : "+e.responseText);
				alert("동기화 요청에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result,
					outResult = myJObject.outResult;
				
				if ( result==outResult && result == "ok" ){
					alert("동기화 요청에 성공하였습니다.");
					window.location.reload();
				} else if ( result==outResult && result == "conn_fail" ){
					alert("동기화 요청 연결에 실패하였습니다.");
				} else {
					alert("동기화 요청에 실패하였습니다.\n Reason >> H : "+result+" / N : "+outResult);
				}
			}
		});
		
	} else if(selectTab == "#naproxy"){
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/naproxySync",
			type: "POST",
			cache: false,
			dataType: "json",
			error: function(e){
				console.log("proxySync err : "+e.responseText);
				alert("동기화 요청에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result,
					outResult = myJObject.outResult;
				
				if ( result==outResult && result == "ok" ){
					alert("동기화 요청에 성공하였습니다.");
					window.location.reload();
				} else if ( result==outResult && result == "conn_fail" ){
					alert("동기화 요청 연결에 실패하였습니다.");
				} else {
					alert("동기화 요청에 실패하였습니다.\n Reason >> H : "+result+" / N : "+outResult);
				}
			}
		});
	} else {

		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/naproxySync",
			type: "POST",
			cache: false,
			dataType: "json",
			error: function(e){
				console.log("proxySync err : "+e.responseText);
				alert("동기화 요청에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result,
					outResult = myJObject.outResult;
				
				if ( result==outResult && result == "ok" ){
					alert("동기화 요청에 성공하였습니다.");
					window.location.reload();
				} else if ( result==outResult && result == "conn_fail" ){
					alert("동기화 요청 연결에 실패하였습니다.");
				} else {
					alert("동기화 요청에 실패하였습니다.\n Reason >> H : "+result+" / N : "+outResult);
				}
			}
		});
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cdsProxySync",
			type: "POST",
			cache: false,
			dataType: "json",
			error: function(e){
				console.log("cdsPolicySync err : "+e.responseText);
				alert("동기화 요청에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result,
					outResult = myJObject.outResult;
				
				if ( result==outResult && result == "ok" ){
					alert("동기화 요청에 성공하였습니다.");
					window.location.reload();
				} else if ( result==outResult && result == "conn_fail" ){
					alert("동기화 요청 연결에 실패하였습니다.");
				} else {
					alert("동기화 요청에 실패하였습니다.\n Reason >> H->N : "+result+" / N->H : "+outResult);
				}
			}
		});
	}
}

