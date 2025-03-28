$(document).ready(function (){
	var proxyTabName = "#cdsproxy";
	var mTab = $(".nav.menu-tab > .nav-item");
	
	console.log("tabId : " +$("#proxyTab").val());
	if($("#proxyTab").val()==proxyTabName){
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		
		$(mTab.eq(2)).addClass("active");
		$(mTab.eq(2)).children().addClass("active");
		
		$("#commonproxy").removeClass("show active in");
		$("#commonproxy").hide();
		$("#naproxy").removeClass("show active in");
		$("#naproxy").hide();
		
		$(proxyTabName).addClass("show active in");
		$(proxyTabName).show();
		$('#tabId').val(proxyTabName);
	} 
});

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$("#cdsPageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#cdsPageNumList option:selected").val();
		
		var form = document.getElementById("cdsProxyForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#cdsPageNumList").change(function(){
		var page = $("#proxyPage").val(),
			listCount = $("#cdsPageNumList option:selected").val();
		
		var form = document.getElementById("cdsProxyForm");
		
		document.getElementById("proxyPage").value = page;
		
		form.submit();
	});
	
	//수정 버튼
	$("#cdsProxyConfigModifyBtn").click(function(){
		//필수 값 체크
		var proxyConfigKey = $(":input:radio[name=selectCdsProxyConfigKey]:checked").val();
		
		var dataObj = {
				idx : Number(proxyConfigKey)
		}
		
		if(!proxyConfigKey){
			$('#proxyConfigWarnModal').modal('show');
		} else {
			
			$.ajax({
				url: "/proxyCdsCodeList",
				contentType: "application/json",
				type: "POST",
				dataType: "json",
				error: function(e){
					console.log("search err : "+e.responseText);
				},
				success: function(result){
					$("#modalProxyLogMask").empty();
					
					var logMaskData = result.logMaskList;
					
					$.each(logMaskData, function(i){
						$("#modalProxyLogMask").append("<div class='modalProxyLogMaskDiv'><input type='checkbox' id='logMask' name='logMask"+logMaskData[i].msg_code+"' value='"+logMaskData[i].key_code+"'>"+logMaskData[i].msg_code+"</input></div>");
					});
					
					$.ajax({
						url: "/cdsProxyConfigModifyView",
						contentType: "application/json; charset=utf-8",
						data: JSON.stringify(dataObj),
						type: "POST",
						error: function(e){
							console.log("proxyConfigModifyView err : "+e.responseText);
						},
						success: function(data){
							
							$(".modal-title").text("Proxy 수정");
							$("#cdsProxyConfigModal #modalRegistBtn").text("수정");
							
							if(data[0].location == 1){
								$('#modalProxyLocation').val("H");
							}else{
								$('#modalProxyLocation').val("N");
							}
							
							$('#modalProxyName').val(data[0].name);
							
							console.log("filter : "+data[0].filter);
							
							if(data[0].filter == "CODE-proxy-G_LOG_MASK-chk"){
								$('#modalProxyValue').hide();
								$('#cdsUseYNPattern').hide();
								$('#modalProxyLogMask').show();
								logMaskCheckBox(data[0].value);
								
								}else if(data[0].filter == "YN_PATTERN"){
									
									if(data[0].value == 1){
										$("input:checkbox[name=cdsUseYNPatternValue]").prop("checked", true);
										$('#modalProxyValue').hide();
										$('#modalProxyLogMask').hide();
										$('#cdsUseYNPattern').show();
										$('#cdsUseYNPatternValue').val(data[0].value);
									}else{
										$("input:checkbox[name=cdsUseYNPatternValue]").prop("checked", false);
										$('#modalProxyValue').hide();
										$('#modalProxyLogMask').hide();
										$('#cdsUseYNPattern').show();
										$('#cdsUseYNPatternValue').val(data[0].value);
									}
									
								}else {
									$('#cdsUseYNPattern').hide();
									$('#modalProxyLogMask').hide();
									$('#modalProxyValue').show();
									$('#modalProxyValue').val(data[0].value);
								}
							
							$('#modalProxyDescription').val(data[0].description);
							$('#modalCdsProxyIdx').val(proxyConfigKey);
						},
						complete: function(response, textStatus) {
							$(".modalWarnText").hide();
							$('#cdsProxyConfigModal').modal('show');
						}
				});
			}
		});
		}
	});
	
});

function cdsProxysearch() {
	var form = document.getElementById("cdsProxyForm");
	
	var selectTab = $('#tabId').val();
		
	console.log("tabId : " + selectTab);
		
	document.getElementById('proxyTab').value = selectTab;

	form.submit();

	return false;
}

function cdsGoPage(page) {
	var form = document.getElementById("cdsProxyForm");
	
	var selectTab = $('#tabId').val();
	
	document.getElementById("proxyPage").value = page;
	document.getElementById("proxyTab").value = selectTab;
	
	form.submit();
}

//수정 모달
function proxyModalRegistBtn(){
	var idx = $("#modalCdsProxyIdx").val(), 
		location = $("#modalProxyLocation option:selected").val(),
		name = $("#modalProxyName").val(),
		value = $("#modalProxyValue").val(),
		description = $("#modalProxyDescription").val(),
		log_mask = 9,
		direct_text = (location == 2) ? "N" : "H",
		logMask_text = "",
		msg = "범용보안통제서버 Proxy 수정 : 도메인 = "+direct_text+", 이름 = "+name+", value = "+value+", description = "+description;
	
	var chkValue = 0;
	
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
	
	if(name=="log_mask" && (value == "" || value == null)){
		value = String(log_mask)
	}
	
	var dataObj = {
			idx: Number(idx),
			location: Number(location),
			name: name,
			value: value,
			description: description,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
		{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
		{ key : "TEXT", value : value, min:1, max:255, text:"value" },
		{ key : "ALLTEXT", value : description, required:false, min:1, max:255, text:"Description" }
	 ];
	
	var objArr2 = [
		{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
		{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
		{ key : "ALLTEXT", value : description, required:false, min:1, max:255, text:"Description" }
	 ];
	
	var retObj = nullChk(objArr2);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	if(name == "log_mask"){
		//유효성 검사
		retObj = validChk(objArr2);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else if (name == "integrity_schedule"){
		var objArr = [
			{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
			{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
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
	} else if (name == "integrity_precision") {
		var objArr = [
			{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
			{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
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
	} else if (name == "na_address") {
		var objArr = [
			{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
			{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
			{ key : "IPV46_PATTERN", value : value, min:7, max:45, text:"value" }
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
	}else if (name == "inet_udp_lifetime") {
		var objArr = [
			{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
			{ key : "TEXT", value : name, min:2, max:31, text:"이름" },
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
		   		alert("수정에 성공하였습니다.");
		   		cdsProxysearch();
		   	} else {
		   		alert("수정에 실패하였습니다.");
		   	}
		}
	});
}