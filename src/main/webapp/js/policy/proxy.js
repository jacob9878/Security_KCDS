$(document).ready(function (){
	var proxyTabName = "#cdsproxy";
	var mTab = $(".nav.menu-tab > .nav-item");
	
	if($("#proxyTab").val()==proxyTabName){
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		
		$(mTab.eq(1)).addClass("active");
		$(mTab.eq(1)).children().addClass("active");
		
		$("#cdspolicy").removeClass("show active in");
		$("#cdspolicy").hide();
		$("#cdsipmac").removeClass("show active in");
		$("#cdsipmac").hide();
		
		$(proxyTabName).addClass("show active in");
		$(proxyTabName).show();
		$('#tabId').val(proxyTabName);
	} 
});

$(function() {
	$("#proxyPageNumList").change(function(){
		var proxyPage = $("#proxyPage").val();
		var proxyListCount = $("#proxyPageNumList option:selected").val();
		var selectTab = $('#tabId').val();
		
		var form = document.getElementById("proxyForm");
		
		document.getElementById("proxyPage").value = proxyPage;
		document.getElementById("proxyTab").value = selectTab;
		
		form.submit();
	});
	
	//수정 버튼
	$("#proxyModifyBtn").click(function(){
		var proxyIdx = $(":input:radio[name=selectProxyIdx]:checked").val();
		
		var dataObj = {
				idx: Number(proxyIdx)
		}
		
		if(!proxyIdx){
			$(".modalWarnMsg").text("* Proxy를 선택하세요.");
			$(".modalWarnSubMsg").text("* Proxy 수정 시 Proxy가 선택되어야 합니다.");
			
			$('#cdsPolicyWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/proxyCodeList",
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
						url: "/proxyModifyView",
						contentType: "application/json; charset=utf-8",
						data: JSON.stringify(dataObj),
						type: "POST",
						error: function(e){
							console.log("proxyModifyView err : "+e.responseText);
						},
						success: function(data){
							mode = 1;
							
							$(".modal-title").text("Proxy 수정");
							$("#proxyModal #modalRegistBtn").text("수정");
							
							$('#modalProxyLocation').val(data[0].location).prop("selected", true);
							
							$('#modalProxyName').val(data[0].name);
							
							if(data[0].name == "log_mask"){
								$('#modalProxyValue').hide();
								$('#modalProxyLogMask').show();
								
								logMaskCheckBox(data[0].value);
							} else {
								$('#modalProxyLogMask').hide();
								$('#modalProxyValue').show();
								$('#modalProxyValue').val(data[0].value);
							}
							
							$('#modalProxyDescription').val(data[0].description);
							$('#modalProxyIdx').val(data[0].idx);
						},
						complete: function(response, textStatus) {
							$(".modalWarnText").hide();
							$('#proxyModal').modal('show');
						}
					});
				}
			});
		}
	});

	//동기화 버튼
	$("#cdsPolicySynctBtn").click(function(){
		$('#cdsPolicySyncModal').modal('show');
	});
});

function proxySearch() {
	var form = document.getElementById("proxyForm");
	var selectTab = $('#tabId').val();
		
	document.getElementById("proxyTab").value = selectTab;

	form.submit();

	return false;
}

function proxyGoPage(page) {
	var form = document.getElementById("proxyForm");
	var selectTab = $('#tabId').val();
		
	document.getElementById("proxyPage").value = page;
	document.getElementById("proxyTab").value = selectTab;
	
	form.submit();
}

//수정 모달
function proxyModalRegistBtn(){
	var idx = $("#modalProxyIdx").val(), 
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
			{ key : "NUM_10_1440", value : value, range:true, min:2, max:4, text:"value" }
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
		   		window.location.reload();
		   	} else {
		   		alert("수정에 실패하였습니다.");
		   	}
		}
	});
}