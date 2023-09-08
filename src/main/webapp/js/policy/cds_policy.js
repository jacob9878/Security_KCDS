 //0: 등록, 1: 수정
var mode = 0;
var demandMode = 0; //0: 정지, 1: 기동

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
		if(tabId=="#cdspolicy"){
			$("#cdsproxy").removeClass("show active in");
			$("#cdsproxy").hide();
			$("#cdsipmac").removeClass("show active in");
			$("#cdsipmac").hide();
		} else if(tabId=="#cdsproxy"){
			$("#cdspolicy").removeClass("show active in");
			$("#cdspolicy").hide();
			$("#cdsipmac").removeClass("show active in");
			$("#cdsipmac").hide();
		} else {
			$("#cdspolicy").removeClass("show active in");
			$("#cdspolicy").hide();
			$("#cdsproxy").removeClass("show active in");
			$("#cdsproxy").hide();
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
	var errCode = $("#errCode").val();
	
	if(errCode == 500){
		$(".modalWarnMsg").text("범용보안통제서버 Database의 상태를 확인하세요.");
		$(".modalWarnSubMsg").text("* Database와 연결이 실패하였습니다.");
		$('#cdsPolicyWarnModal').modal('show');
	}
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("cdsPolicyForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	//등록 버튼
	$("#cdsPolicyRegistBtn").click(function(){
		$.ajax({
			url: "/cdsPolicyCodeList",
			contentType: "application/json",
			type: "POST",
			dataType: "json",
			error: function(e){
				console.log("search err : "+e.responseText);
			},
			success: function(result){
				//select box 초기화
				$("#modalPolicySrcProtocol").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalPolicyDstProtocol").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalPolicySrcOptions").empty();
				$("#modalPolicyDstOptions").empty();
				$("#modalPolicyLogMask").empty();
				
				var srcProtocolData = result.srcProtocolList,
					srcOptionsData = result.srcOptionsList,
					dstProtocolData = result.dstProtocolList,
					dstOptionslData = result.dstOptionsList,
					logMaskData = result.logMaskList;
					
				$.each(srcProtocolData, function(i){
					$("#modalPolicySrcProtocol").append("<option value='"+srcProtocolData[i].key_code+"'>"+srcProtocolData[i].msg_code+"</option>");
				});
				
				$.each(srcOptionsData, function(i){
					$("#modalPolicySrcOptions").append("<div class='modalPolicySrcOptionsDiv'><input type='checkbox' id='srcOptions' name='srcOptions"+srcOptionsData[i].note+"' value='"+srcOptionsData[i].key_code+"'>"+srcOptionsData[i].msg_code+"</input></div>");
				});
				
				$.each(dstProtocolData, function(i){
					$("#modalPolicyDstProtocol").append("<option value='"+dstProtocolData[i].key_code+"'>"+dstProtocolData[i].msg_code+"</option>");
				});
				
				$.each(dstOptionslData, function(i){
					$("#modalPolicyDstOptions").append("<div class='modalPolicyDstOptionsDiv'><input type='checkbox' id='dstOptions' name='dstOptions"+dstOptionslData[i].note+"' value='"+dstOptionslData[i].key_code+"'>"+dstOptionslData[i].msg_code+"</input></div>");
				});
				
				$.each(logMaskData, function(i){
					$("#modalPolicyLogMask").append("<div class='modalPolicyLogMaskDiv'><input type='checkbox' id='logMask' name='logMask"+logMaskData[i].msg_code+"' value='"+logMaskData[i].key_code+"'>"+logMaskData[i].msg_code+"</input></div>");
				});
			},
			complete: function(response, textStatus) {
				modalClear();
				$("input:checkbox[name='logMaskINFO']").prop("checked", true);
				$("input:checkbox[name='logMaskERROR']").prop("checked", true);
				$("input:checkbox[name='permissionSend']").prop("checked", true);
				$("input:checkbox[name='permissionReceive']").prop("checked", true);
				$("input:checkbox[name='srcOptionsDefault']").prop("checked", true);
				$("input:checkbox[name='dstOptionsDefault']").prop("checked", true);
				
				$(".modal-title").text("정책 등록");
				$("#modalRegistBtn").text("등록");
				$('#cdsPolicyModal').modal('show');
			}
		});
	});

	//수정 버튼
	$("#cdsPolicyModifyBtn").click(function(){
		var cdsPolicyIdx = $(":input:radio[name=selectCdsPolicyIdx]:checked").val();
		
		var dataObj = {
				idx: Number(cdsPolicyIdx)
		}
		
		if(!cdsPolicyIdx){
			$(".modalWarnMsg").text("정책을 선택하세요.");
			$(".modalWarnSubMsg").text("* 정책 수정 시 정책이 선택되어야 합니다.");
			
			$('#cdsPolicyWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/cdsPolicyCodeList",
				contentType: "application/json",
				type: "POST",
				dataType: "json",
				error: function(e){
					console.log("search err : "+e.responseText);
				},
				success: function(result){
					//select box 초기화
					$("#modalPolicySrcProtocol").find("option").remove().end().append("<option value=''>선택</option>");
					$("#modalPolicyDstProtocol").find("option").remove().end().append("<option value=''>선택</option>");
					$("#modalPolicySrcOptions").empty();
					$("#modalPolicyDstOptions").empty();
					$("#modalPolicyLogMask").empty();
					
					var srcProtocolData = result.srcProtocolList,
						srcOptionsData = result.srcOptionsList,
						dstProtocolData = result.dstProtocolList,
						dstOptionslData = result.dstOptionsList,
						logMaskData = result.logMaskList;
						
					$.each(srcProtocolData, function(i){
						$("#modalPolicySrcProtocol").append("<option value='"+srcProtocolData[i].key_code+"'>"+srcProtocolData[i].msg_code+"</option>");
					});
					
					$.each(srcOptionsData, function(i){
						$("#modalPolicySrcOptions").append("<div class='modalPolicySrcOptionsDiv'><input type='checkbox' id='srcOptions' name='srcOptions"+srcOptionsData[i].note+"' value='"+srcOptionsData[i].key_code+"'>"+srcOptionsData[i].msg_code+"</input></div>");
					});
					
					$.each(dstOptionslData, function(i){
						$("#modalPolicyDstOptions").append("<div class='modalPolicyDstOptionsDiv'><input type='checkbox' id='dstOptions' name='dstOptions"+dstOptionslData[i].note+"' value='"+dstOptionslData[i].key_code+"'>"+dstOptionslData[i].msg_code+"</input></div>");
					});
					
					$.each(logMaskData, function(i){
						$("#modalPolicyLogMask").append("<div class='modalPolicyLogMaskDiv'><input type='checkbox' id='logMask' name='logMask"+logMaskData[i].msg_code+"' value='"+logMaskData[i].key_code+"'>"+logMaskData[i].msg_code+"</input></div>");
					});
				
					$.ajax({
						url: "/cdsPolicyModifyView",
						contentType: "application/json; charset=utf-8",
						data: JSON.stringify(dataObj),
						type: "POST",
						error: function(e){
							console.log("cdsPolicyModifyView err : "+e.responseText);
						},
						success: function(data){
							var cdsPolicyData = data.cdsPolicyList;
							
							mode = 1;
							
							$(".modal-title").text("정책 수정");
							$("#modalRegistBtn").text("수정");
							$(".modalPolicyNoDiv").css("display","block");
							
							$('#modalPolicyDirect').val(cdsPolicyData[0].connection_dir).prop("selected", true);
							$('#modalPolicyName').val(cdsPolicyData[0].label);
							
							if(cdsPolicyData[0].enabled != 0) {
								$('#modalPolicycUse').prop("checked", true);
							} else {
								$('#modalPolicycUse').prop("checked", false);
							}
							
							switch(cdsPolicyData[0].permission){
								case 0: case "0": 
									break;
								case 1: case "1": 
									$("input:checkbox[name='permissionSend']").prop("checked", true);
									break;
								case 2: case "2": 
									$("input:checkbox[name='permissionReceive']").prop("checked", true);
									break;
								case 3: case "3":
									$("input:checkbox[name='permissionSend']").prop("checked", true);
									$("input:checkbox[name='permissionReceive']").prop("checked", true);
									break;
								default: 
									$("input:checkbox[name='permissionSend']").prop("checked", true);
									$("input:checkbox[name='permissionReceive']").prop("checked", true);
									break;
							}
							
							$('#modalPolicySrcProtocol').val(cdsPolicyData[0].src_protocol).prop("selected", true);
							$('#modalPolicySrcIp').val(cdsPolicyData[0].src_ip);

							let srcOptionsResult = cdsPolicyData[0].src_options.toString(2).padStart(16, '0');
							let srcOptionsArr = new Array();
							
							for(let i = 0; i < srcOptionsResult.length; i++) {
								srcOptionsArr[i] = srcOptionsResult.substr(i, 1);
								
								if(srcOptionsArr[i] > 0) {
									switch(i){ //역순
										case 15: case "15":  //MAX 검증
											$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
											break;
										case 14: case "14": //악성코드 검사
											$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
											break;
										case 13: case "13": //KCDS 헤더
											$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
											break;
										case 12: case "12": //TLS
											$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
											break;
										case 11: case "11": //TLS Legacy
											$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
											break;
										case 10: case "10":  //(D)TLS Legacy
											$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
											break;	
										case 7: case "7": //L7 검출
											$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
											break;
										/* case 0: case "0": //포트 예외
											$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
											break; */
									}
								}
							}
														
							$('#modalPolicyMulticastIp').val(cdsPolicyData[0].multicast_ip);
							$('#modalPolicyProxyIp').val(cdsPolicyData[0].proxy_ip);
							$('#modalPolicyProxyPort').val(cdsPolicyData[0].proxy_port);

							var valueArray = [];
							var typeArray = [];
							switch (cdsPolicyData[0].src_protocol) {
								case 1: case "1": 
									valueArray = [1, 2, 3, 151];
									typeArray = ["TCP", "UDP", "SCTP", "UDP over TCP"];
									
									$("#modalPolicyMulticastIpDiv").hide();
									break;
								case 2: case "2": //UDP
									valueArray = [1, 2, 3, 151];
									typeArray = ["TCP", "UDP", "SCTP", "UDP over TCP"];
									
									$("#modalPolicyMulticastIpDiv").show();
									break;
								case 3: case "3": //SCTP
									valueArray = [1, 2, 3, 151];
									typeArray = ["TCP", "UDP", "SCTP", "UDP over TCP"];
									
									$("#modalPolicyMulticastIpDiv").show();
									break;
								case 151: case "151": //UDP over TCP
									valueArray = [1, 2, 3];
									typeArray = ["TCP", "UDP", "SCTP"];
									
									$("#modalPolicyMulticastIpDiv").hide();
									break;
								case 241: case "241": 
									valueArray = [241];
									typeArray = ["STUN UDP 서버"];
									
									$("#modalPolicyMulticastIpDiv").hide();
									break;
							}
							for (var i = 0; i < typeArray.length; i++) {
								$("#modalPolicyDstProtocol").append("<option value='"+valueArray[i]+"'>"+typeArray[i]+"</option>");
							}
							
							$('#modalPolicyDstProtocol').val(cdsPolicyData[0].dst_protocol).prop("selected", true);
							$('#modalPolicyDstIp').val(cdsPolicyData[0].dst_ip);
							$('#modalPolicyDstPort').val(cdsPolicyData[0].dst_port);
							
							
							let dstOptionsResult = cdsPolicyData[0].dst_options.toString(2).padStart(9, '0');
							let dstOptionsArr = new Array();
							
							for(let i = 0; i < dstOptionsResult.length; i++) {
								dstOptionsArr[i] = dstOptionsResult.substr(i, 1);
								
								if(dstOptionsArr[i] > 0) {
									switch(i){ //역순
										case 8: case "8":
											$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
											break;
										case 7: case "7": 
											$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
											break;
										case 6: case "6":
											$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
											break;
										case 5: case "5":
											$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
											break;
										case 4: case "4":
											$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
											break;
										case 3: case "3":
											$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
											break;
										case 0: case "0":
											$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
											break;
									}
								}
							}
							
							logMaskCheckBox(cdsPolicyData[0].log_mask);
						},
						complete: function(response, textStatus) {
							$(".modalWarnText").hide();
							$('#cdsPolicyModal').modal('show');
						}
					});
				}
			});
		}
	});
	
	//삭제 버튼
	$("#cdsPolicyDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectCdsPolicyIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnMsg").text("정책을 선택하세요.");
			$(".modalWarnSubMsg").text("* 정책 삭제 시 정책이 선택되어야 합니다.");
			
			$('#cdsPolicyWarnModal').modal('show');
		} else {
			$('#cdsPolicyDelModal').modal('show');
		}
	});
	
	//동기화 버튼
	$("#cdsPolicySynctBtn").click(function(){
		$('#cdsPolicySyncModal').modal('show');
	});
	
	$("#modalPolicySrcProtocol").change(function(){
		var srcProtocol = $("#modalPolicySrcProtocol option:selected").val();
		var valueArray = [];
		var typeArray = [];
		
		switch (srcProtocol) { //TCP, CDE
			case 1: case "1": 
				valueArray = [1, 2, 3, 151];
				typeArray = ["TCP", "UDP", "SCTP", "UDP over TCP"];
				
				$("#modalPolicyMulticastIpDiv").hide();
				break;
			case 2: case "2": //UDP
				valueArray = [1, 2, 3, 151];
				typeArray = ["TCP", "UDP", "SCTP", "UDP over TCP"];
				
				$("#modalPolicyMulticastIpDiv").show();
				break;
			case 3: case "3": //SCTP
				valueArray = [1, 2, 3, 151];
				typeArray = ["TCP", "UDP", "SCTP", "UDP over TCP"];
				
				$("#modalPolicyMulticastIpDiv").show();
				break;
			case 151: case "151": //UDP over TCP
				valueArray = [1, 2, 3];
				typeArray = ["TCP", "UDP", "SCTP"];
				
				$("#modalPolicyMulticastIpDiv").hide();
				break;
			case 241: case "241": 
				valueArray = [241];
				typeArray = ["STUN UDP 서버"];
				
				$("#modalPolicyMulticastIpDiv").hide();
				break;
		}
		
		$("#modalPolicyDstProtocol").find("option").remove().end().append("<option value=''>선택</option>");
		
		for (var i = 0; i < typeArray.length; i++) {
			$("#modalPolicyDstProtocol").append("<option value='"+valueArray[i]+"'>"+typeArray[i]+"</option>");
		}
	});
});

function search() {
	var form = document.getElementById("cdsPolicyForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("cdsPolicyForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("cdsPolicyForm");
	
	form.action = "/cdsPolicyExcel";
	
	form.submit();

	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var idx = $(":input:radio[name=selectCdsPolicyIdx]:checked").val(),
		connection_dir = $("#modalPolicyDirect option:selected").val(),
		label = $("#modalPolicyName").val(),
		enabled = ($("input:checkbox[name=modalPolicycUse]").is(":checked") == true) ? 1 : 0,
		permission = 0,
		src_protocol = $("#modalPolicySrcProtocol option:selected").val(),
		src_ip = $("#modalPolicySrcIp").val(),
		src_options = 0,
		multicast_ip = $("#modalPolicyMulticastIp").val(),
		proxy_ip = $("#modalPolicyProxyIp").val(),
		proxy_port = $("#modalPolicyProxyPort").val(),
		dst_protocol = $("#modalPolicyDstProtocol option:selected").val(),
		dst_ip = $("#modalPolicyDstIp").val(),
		dst_port = $("#modalPolicyDstPort").val(),
		dst_options = 0,
		log_mask = 0;
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (enabled == 0) ? "미사용" : "사용",
		direct_text = $("#modalPolicyDirect option:selected").text(),
		permission_text = "",
		srcProtocol_text = $("#modalPolicySrcProtocol option:selected").text(),
		srcOptions_text = "",
		dstProtocol_text = $("#modalPolicyDstProtocol option:selected").text(),
		dstOptions_text = "",
		logMask_text = "";
	
	var chkValue = 0;
	
	if($('input:checkbox[id="logMask"]:checked').length > 0){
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
		if($('input[name="logMaskPACKET"]').is(":checked")) {
			chkValue += Number($('input:checkbox[name="logMaskPACKET"]').val());
			logMask_text += " PACKET";
		}
		
		log_mask = chkValue;
	} else {
		logMask_text = " 없음"
	}
	
	var chkValue_per = 0;
	
	if($('input:checkbox[id="permission"]:checked').length > 0){
		if($('input[name="permissionSend"]').is(":checked")) {
			chkValue_per += Number($('input:checkbox[name="permissionSend"]').val());
			permission_text += " 송신";
		}
		if($('input[name="permissionReceive"]').is(":checked")) {
			chkValue_per += Number($('input:checkbox[name="permissionReceive"]').val());
			permission_text += " 수신";
		}
		
		permission = chkValue_per;
	} else {
		permission_text += " 권한없음";
	}
	
	var chkValue_srcO = 0;
	
	if($('input:checkbox[id="srcOptions"]:checked').length > 0){
		if($('input[name="srcOptionsMAC"]').is(":checked")) {
			chkValue_srcO += Number($('input:checkbox[name="srcOptionsMAC"]').val());
			srcOptions_text += " MAC검증";
		}
		if($('input[name="srcOptionsAntivirus"]').is(":checked")) {
			chkValue_srcO += Number($('input:checkbox[name="srcOptionsAntivirus"]').val());
			srcOptions_text += " 악성코드검사";
		}
		if($('input[name="srcOptionsL7"]').is(":checked")) {
			chkValue_srcO += Number($('input:checkbox[name="srcOptionsL7"]').val());
			srcOptions_text += " L7검출";
		}
		 /* if($('input[name="srcOptionsPORT"]').is(":checked")) {
			chkValue_srcO += Number($('input:checkbox[name="srcOptionsPORT"]').val());
			srcOptions_text += " 포트 예외";
		} */
		if($('input[name="srcOptionsKCDS"]').is(":checked")) {
			chkValue_srcO += Number($('input:checkbox[name="srcOptionsKCDS"]').val());
			srcOptions_text += " KCDS헤더";
		}
		if($('input[name="srcOptionsLabeling"]').is(":checked")) {
			chkValue_srcO += Number($('input:checkbox[name="srcOptionsLabeling"]').val());
			srcOptions_text += " Labeling";
		}
		if($('input[name="srcOptions(D)TLS"]').is(":checked")) {
			chkValue_srcO += Number($('input:checkbox[name="srcOptions(D)TLS"]').val());
			srcOptions_text += " (D)TLS";
		}
		if($('input[name="srcOptions(D)TLS-Legacy"]').is(":checked")) {
			chkValue_srcO += Number($('input:checkbox[name="srcOptions(D)TLS-Legacy"]').val());
			srcOptions_text += " (D)TLS-Legacy";
		}
		
		src_options = chkValue_srcO;
	}
	
	var chkValue_dstO = 0;
	
	if($('input:checkbox[id="dstOptions"]:checked').length > 0){
		if($('input[name="dstOptionsMAC"]').is(":checked")) {
			chkValue_dstO += Number($('input:checkbox[name="dstOptionsMAC"]').val());
			dstOptions_text += " MAC검증";
		}
		if($('input[name="dstOptionsAntivirus"]').is(":checked")) {
			chkValue_dstO += Number($('input:checkbox[name="dstOptionsAntivirus"]').val());
			dstOptions_text += " 악성코드검사";
		}
		if($('input[name="dstOptionsKCDS"]').is(":checked")) {
			chkValue_dstO += Number($('input:checkbox[name="dstOptionsKCDS"]').val());
			dstOptions_text += " KCDS헤더";
		}
		if($('input[name="dstOptionsLabeling"]').is(":checked")) {
			chkValue_dstO += Number($('input:checkbox[name="dstOptionsLabeling"]').val());
			dstOptions_text += " Labeling";
		}
		if($('input[name="dstOptions(D)TLS"]').is(":checked")) {
			chkValue_dstO += Number($('input:checkbox[name="dstOptions(D)TLS"]').val());
			dstOptions_text += " (D)TLS";
		}
		if($('input[name="dstOptions(D)TLS-Legacy"]').is(":checked")) {
			chkValue_dstO += Number($('input:checkbox[name="dstOptions(D)TLS-Legacy"]').val());
			dstOptions_text += " (D)TLS-Legacy";
		}
		if($('input[name="dstOptionsSRCPORT"]').is(":checked")) {
			chkValue_dstO += Number($('input:checkbox[name="dstOptionsSRCPORT"]').val());
			dstOptions_text += " 출발지포트유지";
		}
		
		dst_options = chkValue_dstO;
	}
	
	var msg = "범용보안통제서버 정책 "+mode_text+" : 접속 방향 = "+direct_text+", 정책명 = "+label+", 권한 = "+permission_text+", 출발지 프로토콜 = "+srcProtocol_text+", 출발지 IP = "+src_ip+", 출발지 옵션 = "+srcOptions_text
			+", 멀티캐스트 IP = "+multicast_ip+",중계 IP = "+proxy_ip+", 중계 PORT = "+proxy_port+", 목적지 프로토콜 = "+dstProtocol_text+", 목적지 IP = "+dst_ip+", 목적지 PORT = "+dst_port+", 목적지 옵션 = "+dstOptions_text+", 로그 Mask ="+logMask_text;
	 
	var dataObj = {
			idx: Number(idx),
			connection_dir: Number(connection_dir),
			label: label,
			enabled: Number(enabled),
			permission: Number(permission),
			src_protocol: Number(src_protocol),
			src_ip: src_ip,
			src_options: Number(src_options),
			multicast_ip: multicast_ip,
			proxy_ip: proxy_ip,
			proxy_port: proxy_port,
			dst_protocol: Number(dst_protocol),
			dst_ip: dst_ip,
			dst_port: Number(dst_port),
			dst_options: Number(dst_options),
			log_mask: Number(log_mask),
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : connection_dir, min:1, max:32, text:"접속 방향" },
		{ key : "TEXT02_PATTERN", value : label, min:1, max:32, text:"정책명" },
		{ key : "NUM", value : permission, required:false, min:1, max:32, text:"권한" },
		{ key : "NUM", value : src_protocol, min:1, max:32, text:"출발지 프로토콜" },
		{ key : "IPTEXT_PATTERN", value : src_ip, min:1, max:511, text:"출발지 IP" },
		{ key : "IPV46_PATTERN", value : multicast_ip, required:false, min:1, max:44, text:"멀티캐스트 IP" },
		{ key : "IPV46_PATTERN", value : proxy_ip, required:false, min:1, max:44, text:"중계 IP" },
		{ key : "PROXYPORT_PATTERN", value : proxy_port, min:1, max:32, text:"중계 PORT" }, // 1 ~ 1019, 1036 ~
		{ key : "NUM", value : dst_protocol, min:1, max:32, text:"목적지 프로토콜" },
		{ key : "IPV46DOMAINDST_PATTERN", value : dst_ip, min:1, max:256, text:"목적지 IP" },
		{ key : "DSTPORT_PATTERN", value : dst_port, min:1, max:32, text:"목적지 PORT" }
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
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cdsPolicyRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert("등록에 실패하였습니다.")
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("등록에 성공하였습니다.");
			   		window.location.reload();
			   	} else {
			   		alert("등록에 실패하였습니다.");
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cdsPolicyModify",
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
}

//삭제 모달
function modalDeleteBtn(){
	var selectTab = $('#tabId').val();
	var msg = "범용보안통제서버 "
	
	if(selectTab == "#cdsipmac"){
		var idx = $(":input:radio[name=selectIpmacIdx]:checked").val(),
			ip = $(":input:radio[name=selectIpmacIdx]:checked").parent().parent().children().eq(5).text(),
			mac = $(":input:radio[name=selectIpmacIdx]:checked").parent().parent().children().eq(6).text();
		
		msg += "IP·MAC 삭제 : IP = "+ip+", MAC = "+mac;
		
		var dataObj = {
				idx: Number(idx),
				msg: msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/ipmacDelete",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("delete err : "+e.responseText);
				alert("삭제에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("삭제에 성공하였습니다.");
			   		window.location.reload();
			   	} else {
			   		alert("삭제에 실패하였습니다.");
			   	}
			}
		});
	} else {
		var cdsPolicyIdx = $(":input:radio[name=selectCdsPolicyIdx]:checked").val(),
			name = $(":input:radio[name=selectCdsPolicyIdx]:checked").parent().parent().children().eq(3).text();
		
		msg += "정책 삭제 : 정책명 = "+name;
		
		var dataObj = {
				idx: Number(cdsPolicyIdx),
				msg: msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cdsPolicyDelete",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("delete err : "+e.responseText);
				alert("삭제에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("삭제에 성공하였습니다.");
			   		window.location.reload();
			   	} else {
			   		alert("삭제에 실패하였습니다.");
			   	}
			}
		});
	}
}

//동기화 모달
function modalSyncBtn(){
	var selectTab = $('#tabId').val();
	var msg = "범용보안통제서버";
	
	if(selectTab == "#cdsipmac"){
		msg += " IP·MAC 동기화 요청";
		
		var dataObj = {
			msg: msg
		}
	
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/ipmacSync",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("ipmacSync err : "+e.responseText);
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
		
	} else if(selectTab == "#cdsproxy"){
		msg += " Proxy 동기화 요청";
		
		var dataObj = {
			msg: msg
		}

		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/proxySync",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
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
		msg += " Policy 동기화 요청";
		
		var dataObj = {
			msg: msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cdsPolicySync",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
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

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modalPolicyNoDiv").css("display","none");
	
	$('#modalPolicyDirect').val("");
	$('#modalPolicyName').val("");
	
	$('#modalPolicycUse').prop("checked", true);
	
	$('#modalPolicyPermission').val("");
	$('#modalPolicySrcProtocol').val("");
	$('#modalPolicySrcIp').val("");
	$('#modalPolicySrcOptions').val("");
	$('#modalPolicyProxyIp').val("");
	$('#modalPolicyProxyPort').val("");
	$('#modalPolicyDstProtocol').val("");
	$('#modalPolicyDstIp').val("");
	$('#modalPolicyDstPort').val("");
	$('#modalPolicyDstOptions').val("");
	$('#modalPolicyLogMask').val("");
	
	$(".modalWarnText").hide();
	
	
	$("#modalPolicyMulticastIpDiv").hide();
	
	//proxy
	$('#modalProxyLocation').val("");
	$('#modalProxyName').val("");
	$('#modalProxyValue').val("");
	$('#modalproxyIdx').val("");
	$('#modalProxyLogMask').hide();
	$('#modalProxyValue').show();
	
	//ipmac
	$('#modalIpmacLocation').val("");
	
	$('#modalIpmacUse').prop("checked", true);
	
	$('#modalIpmacLabel').val("");
	$('#modalIpmacIp').val("");
	$('#modalIpmacMac').val("");
	$('#modalIpmacIdx').val("");
}