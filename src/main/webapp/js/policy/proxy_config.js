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
	
	$(".page_box, .tableDiv .form-control").change(function(){
		search();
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
			alert(msgs.AL010);
		}
	});	
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$(".page_box").change(function(){
		search();
	});
	
	//수정 버튼
	$(".modifybtn").click(function(){
		//필수 값 체크
		var proxyConfigKey = $(":input:radio[name="+$(this).attr("id")+"]:checked").val(),
			tabId = $("#tabId").val();
		
		var dataObj = {
			idx: Number(proxyConfigKey),
			tabId: tabId
		}

		if(!proxyConfigKey){
			$(".modalWarnMsg").text(msgs.TX009+msgs.DI007);
			$(".modalWarnSubMsg").text("* "+ msgs.TX009+" " +msgs.DI008);
			$('#warnModal').modal('show');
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
							$('#modalProxyConfigKey').val(data[0].name);
							$('#valueFilter').val(data[0].filter);
							
							if(data[0].filter == "CODE-proxy-G_LOG_MASK-chk"){
								$('#modalProxyConfigValue').hide();
								$('#naUseYNPattern').hide();
								$('#modalProxyConfigNtp').hide();
								$('#modalProxyConfigLogMask').show();
								setBitOptions("logMask", data[0].value);
							}else if(data[0].filter == "YN_PATTERN"){	
								if(data[0].value == 1){
									$("input:checkbox[name=naUseYNPatternValue]").prop("checked", true);
									$('#modalProxyConfigLogMask').hide();
									$('#modalProxyConfigValue').hide();
									$('#modalProxyConfigNtp').hide();
									$('#naUseYNPattern').show();
									$('#naUseYNPatternValue').val(data[0].value);
								}else{
									$("input:checkbox[name=naUseYNPatternValue]").prop("checked", false);
									$('#modalProxyConfigValue').hide();;
									$('#modalProxyConfigLogMask').hide();
									$('#modalProxyConfigNtp').hide();
									$('#naUseYNPattern').show();
									$('#naUseYNPatternValue').val(data[0].value);
								}
							}
							else if (data[0].filter == "SERVER_IP_PATTERN"){
								$('#naUseYNPattern').hide();
								$('#modalProxyConfigLogMask').hide();
								$('#modalProxyConfigValue').hide();
								$('#modalProxyConfigNtp').show();
								$("#modalNtpTable > tbody").find("tr").remove();
								if ( data[0].value != '' ){
									let ntps = data[0].value.split(",");
									ntps.forEach(function(item, index) {
										var type = item.split(" ");
									    $("#modalNtpTable > tbody").append("<tr>"
									    									+"<td><input type='checkbox' name='ntpServerCheckBox'/></td>"
									    									+"<td><select class='form-control modalInput4' name='modalNtpServerType'>"
									    										+"<option value='server'"+(type[0] == "server"? "selected":"")+">server</option>"
									    										+"<option value='pool' "+(type[0] == "pool"? "selected":"")+">pool</option>"
									    									+"</select></td>"
									    									+"<td><input class='form-control modalInput9' type='text' name='modalNtpServer' value='"+type[1]+"' /></td>"
									    									+"</tr>");
									});
								}
								else{
									$("#modalNtpTableAdd").trigger("click");
								}
							}
							else {
								$('#naUseYNPattern').hide();
								$('#modalProxyConfigLogMask').hide();
								$('#modalProxyConfigValue').show();
								$('#modalProxyConfigNtp').hide();
								$('#modalProxyConfigValue').val(data[0].value);
							}
							$('#modalNaProxyIdx').val(proxyConfigKey);
							$('#modalProxyConfigNote').val(data[0].description);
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
		$('#syncModal').modal('show');
   		$("#syncModal .btn-default").attr("id", "proxySyncBtn");
	});
	
	//Ntp list add
	$("#modalNtpTableAdd").click(function(){
		if ( $("#modalNtpTable > tbody > tr").length < 2 ){
		$("#modalNtpTable > tbody").append("<tr>"
	    									+"<td><input type='checkbox' name='ntpServerCheckBox'/></td>"
	    									+"<td><select class='form-control modalInput4' name='modalNtpServerType'>"
	    										+"<option value='server'>server</option>"
	    										+"<option value='pool'>pool</option>"
	    									+"</select></td>"
	    									+"<td><input class='form-control modalInput9' type='text' name='modalNtpServer' value='' /></td>"
	    									+"</tr>");
		}
		else{
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(getMsg(msgs.DI066, [msgs.TX224, "2"]));
		}
	});
	
	//Ntp list delete
	$("#modalNtpTableDel").click(function(){
		$("input[name=ntpServerCheckBox]:checked").each(function(){
			$(this).closest("tr").remove();
		});
	});
	
	//모달 수정버튼 클릭 시
	$("#modalConfigProxyUpdtBtn").click(function(){
		var pkey = $("#modalProxyConfigKey").val(),
		value="",
		filter = $("#valueFilter").val(),
		location = $('#modalNaProxyLocation').val(),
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
			value = ($("input:checkbox[name=naUseYNPatternValue]").is(":checked") == true) ? '1' : '0';
		}
		else if (filter == "SERVER_IP_PATTERN"){
			$("#modalNtpTable > tbody > tr").each(function(index){
				let ntpServer = $(this).find("input[name=modalNtpServer]").val();
				let ntpServerType = $(this).find("select[name=modalNtpServerType]").val();
				if (  ntpServer != "" ){
					value += ntpServerType+" "+ntpServer+(index < $("#modalNtpTable > tbody > tr").length-1 ? "," : "");
				}
			});
		}
		else if (pkey == "inet_udp_lifetime" && tabId == "#cdsproxy"){
			value = $("#modalProxyConfigValue").val();
			var objArr = [
				{ key : filter, value : (value/1000), range:true, min:1, max:32, text:pkey }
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

		var msg = msgs.MN044+" "+msgs.TX009+"[ "+msgs.TX038+" : "+location+", "+msgs.TX195+" : "+pkey+", "+msgs.TX122+" : "+value+"]";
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
					alert(msgs.TX009+msgs.AL002);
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
	});
});
//동기화 확인 클릭
$(document).on('click', '#proxySyncBtn', function(e) {
	e.stopImmediatePropagation();
	$('#syncModal').modal('hide');
	var tabId = $('#tabId').val();
	var msg = msgs.MN044+" "+msgs.TX011+msgs.TX054;
	$("#syncTag").val(true);
		var dataObj = {
			tabId : tabId,
			msg: msg,
			cmd : "config_proxy"
		}
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/policySyncCmd",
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
					alert(msgs.TX011+msgs.AL002+result);
				}
			}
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
	if ( $("#tabId").val() == "#naproxy" ){
		$("#naPage").val(page);
	}
	else if ( $("#tabId").val() == "#cdsproxy" ){
		$("#proxyPage").val(page);
	}
	else{
		$("#page").val(page);
	}
	search();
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