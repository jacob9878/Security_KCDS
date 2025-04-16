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
					$("#modalCdsProxyLogMask").empty();
					
					var logMaskData = result.logMaskList;
					
					$.each(logMaskData, function(i){
						$("#modalCdsProxyLogMask").append("<div class='modalProxyLogMaskDiv'><input type='checkbox' id='logMask' name='logMask"+logMaskData[i].msg_code+"' value='"+logMaskData[i].key_code+"'>"+logMaskData[i].msg_code+"</input></div>");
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
								$('#modalCdsProxyLocation').val("H");
							}else{
								$('#modalCdsProxyLocation').val("N");
							}
							
							console.log("filter : "+data[0].filter);
							$('#modalProxyName').val(data[0].name);
							$('#cdsValueFilter').val(data[0].filter);
							
							if(data[0].filter == "CODE-proxy-G_LOG_MASK-chk"){
								$('#modalCdsProxyValue').hide();
								$('#cdsUseYNPattern').hide();
								$('#modalCdsProxyLogMask').show();
								logMaskCheckBox(data[0].value);
								
								}else if(data[0].filter == "YN_PATTERN"){
									
									if(data[0].value == 1){
										$("input:checkbox[name=cdsUseYNPatternValue]").prop("checked", true);
										$('#modalCdsProxyValue').hide();
										$('#modalCdsProxyLogMask').hide();
										$('#cdsUseYNPattern').show();
										$('#cdsUseYNPatternValue').val(data[0].value);
									}else{
										$("input:checkbox[name=cdsUseYNPatternValue]").prop("checked", false);
										$('#modalCdsProxyValue').hide();
										$('#modalCdsProxyLogMask').hide();
										$('#cdsUseYNPattern').show();
										$('#cdsUseYNPatternValue').val(data[0].value);
									}
									
								}else {
									$('#cdsUseYNPattern').hide();
									$('#modalCdsProxyLogMask').hide();
									$('#modalCdsProxyValue').show();
									$('#modalCdsProxyValue').val(data[0].value);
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
	var name = $("#modalProxyName").val(),
		value,
		filter = $("#cdsValueFilter").val(),
		description = $('#modalProxyDescription').val(),
		location = $('#modalCdsProxyLocation').val(),
		msg = "범용 보안 통제서버 Proxy 수정 : 도메인 = "+location+", key 이름 : "+name+", Description = "+description,
		tabId = $("#tabId").val(),
		locationValue;
		
		if(location == 'H'){
			locationValue = 1;
		}else{
			locationValue = 2;
		}
		
		if ( filter.includes('chk')){
			value=0;
			$("input[id='logMask']:checked").each(function() {
		        value +=Number($(this).val());
		    });
		    value = String(value);
		}
		else if ( filter.includes('YN_PATTERN')){
			value = ($("input:checkbox[name=cdsUseYNPatternValue]").is(":checked") == true) ? '1' : '2';
		}
		else{
			value = $("#modalCdsProxyValue").val();
			var objArr = [
				{ key : filter, value : value, range:true, min:1, max:32, text:value }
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
			location : locationValue,
			name : name,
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
					   cdsProxysearch();
					} else {
					   	alert(msgs.TX009+msgs.AL002);
					}
				}
		});	
}