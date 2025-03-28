$(document).ready(function (){
	var proxyTabName = "#naproxy";
	var mTab = $(".nav.menu-tab > .nav-item");
	
	if($("#naProxyConfigTab").val()==proxyTabName){
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		
		$(mTab.eq(1)).addClass("active");
		$(mTab.eq(1)).children().addClass("active");
		
		$("#commonproxy").removeClass("show active in");
		$("#commonproxy").hide();
		$("#cdsproxy").removeClass("show active in");
		$("#cdsproxy").hide();
		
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
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#naPageNumList").change(function(){
		var page = $("#naPage").val(),
			listCount = $("#naPageNumList option:selected").val();
		
		var form = document.getElementById("naProxyForm");
		
		document.getElementById("naPage").value = page;
		
		form.submit();
	});
	
	//수정 버튼
	$("#proxyNaConfigModifyBtn").click(function(){
		//필수 값 체크
		var proxyConfigKey = $(":input:radio[name=selectProxyConfigKey]:checked").val();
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
});

function nasearch() {
	var form = document.getElementById("naProxyForm");

	var selectTab = $('#tabId').val();
		
	console.log("tabId : " + selectTab);
		
	document.getElementById('naProxyConfigTab').value = selectTab;
	
	form.submit();

	return false;
}

function naGoPage(page) {
	var form = document.getElementById("naProxyForm");
	
	var selectTab = $('#tabId').val();
	
	document.getElementById("naPage").value = page;
	document.getElementById('naProxyConfigTab').value = selectTab;
	
	form.submit();
}