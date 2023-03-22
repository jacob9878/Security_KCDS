//0: 등록, 1: 수정
var mode = 0;
var demandMode = 0; //0: 정지, 1: 기동

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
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
	
	$(".colorTd").parent().css("background-color", "#E7E2DD");
	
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
//				$("#modalPolicySrcOptions").find("option").remove().end().append("<option value='0'>기본값</option>");
				$("#modalPolicyDstProtocol").find("option").remove().end().append("<option value=''>선택</option>");
//				$("#modalPolicyDstOptions").find("option").remove().end().append("<option value='0'>기본값</option>");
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
					//$("#modalPolicySrcOptions").append("<option value='"+srcOptionsData[i].key_code+"'>"+srcOptionsData[i].msg_code+"</option>");
					$("#modalPolicySrcOptions").append("<div class='modalPolicySrcOptionsDiv'><input type='checkbox' id='srcOptions' name='srcOptions"+srcOptionsData[i].note+"' value='"+srcOptionsData[i].key_code+"'>"+srcOptionsData[i].msg_code+"</input></div>");
				});
				
				$.each(dstProtocolData, function(i){
					$("#modalPolicyDstProtocol").append("<option value='"+dstProtocolData[i].key_code+"'>"+dstProtocolData[i].msg_code+"</option>");
				});
				
				$.each(dstOptionslData, function(i){
					//$("#modalPolicyDstOptions").append("<option value='"+dstOptionslData[i].key_code+"'>"+dstOptionslData[i].msg_code+"</option>");
					$("#modalPolicyDstOptions").append("<div class='modalPolicyDstOptionsDiv'><input type='checkbox' id='dstOptions' name='dstOptions"+dstOptionslData[i].note+"' value='"+dstOptionslData[i].key_code+"'>"+dstOptionslData[i].msg_code+"</input></div>");
				});
				
				$.each(logMaskData, function(i){
					/*$("#modalPolicyLogMask").append("<option value='"+logMaskData[i].key_code+"'>"+logMaskData[i].msg_code+"</option>");*/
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
//					$("#modalPolicySrcOptions").find("option").remove().end().append("<option value='0'>기본값</option>");
					$("#modalPolicyDstProtocol").find("option").remove().end().append("<option value=''>선택</option>");
//					$("#modalPolicyDstOptions").find("option").remove().end().append("<option value='0'>기본값</option>");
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
						//$("#modalPolicySrcOptions").append("<option value='"+srcOptionsData[i].key_code+"'>"+srcOptionsData[i].msg_code+"</option>");
						$("#modalPolicySrcOptions").append("<div class='modalPolicySrcOptionsDiv'><input type='checkbox' id='srcOptions' name='srcOptions"+srcOptionsData[i].note+"' value='"+srcOptionsData[i].key_code+"'>"+srcOptionsData[i].msg_code+"</input></div>");
					});
					
//					$.each(dstProtocolData, function(i){
//						$("#modalPolicyDstProtocol").append("<option value='"+dstProtocolData[i].key_code+"'>"+dstProtocolData[i].msg_code+"</option>");
//					});
					
					$.each(dstOptionslData, function(i){
						//$("#modalPolicyDstOptions").append("<option value='"+dstOptionslData[i].key_code+"'>"+dstOptionslData[i].msg_code+"</option>");
						$("#modalPolicyDstOptions").append("<div class='modalPolicyDstOptionsDiv'><input type='checkbox' id='dstOptions' name='dstOptions"+dstOptionslData[i].note+"' value='"+dstOptionslData[i].key_code+"'>"+dstOptionslData[i].msg_code+"</input></div>");
					});
					
					$.each(logMaskData, function(i){
						/*$("#modalPolicyLogMask").append("<option value='"+logMaskData[i].key_code+"'>"+logMaskData[i].msg_code+"</option>");*/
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
							
							//$('#modalPolicyPermission').val(cdsPolicyData[0].permission).prop("selected", true);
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

							//$('#modalPolicySrcOptions').val(cdsPolicyData[0].src_options).prop("selected", true);
							switch(cdsPolicyData[0].src_options){
								case 1: case "1":  //MAX 검증
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									break;
								case 2: case "2": //악성코드 검사
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									break;
								case 3: case "3":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									break;
								case 4: case "4": //KCDS 헤더
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									break;
								case 5: case "5":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									break;
								case 6: case "6":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									break;
								case 7: case "7":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									break;
								case 8: case "8": //TLS
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									break;
								case 9: case "9": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									break;
								case 10: case "10": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									break;
								case 11: case "11": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									break;
								case 12: case "12":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									break;
								case 13: case "13": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									break;
								case 14: case "14": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									break;
								case 15: case "15": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									break;
								case 16: case "16": //TLS Legacy
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 17: case "17": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 18: case "18": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 19: case "19": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 20: case "20": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 21: case "21": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 22: case "22": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 23: case "23": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 24: case "24": //TLS Legacy
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 25: case "25": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 26: case "26": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 27: case "27": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 28: case "28": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 29: case "29": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 30: case "30": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 31: case "31": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									break;
								case 32: case "32":  //(D)TLS Legacy
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;	
								case 33: case "33":  //MAX 검증
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 34: case "34": //악성코드 검사
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 35: case "35":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 36: case "36": //KCDS 헤더
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 37: case "37":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 38: case "38":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 39: case "39":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 40: case "40": //TLS
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 41: case "41": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 42: case "42": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 43: case "43": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 44: case "44":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 45: case "45": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 46: case "46": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 47: case "47": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 48: case "48": //TLS Legacy
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 49: case "49": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 50: case "50": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 51: case "51": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 52: case "52": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 53: case "53": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 54: case "54": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 55: case "55": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 56: case "56": //TLS Legacy
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 57: case "57": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 58: case "58": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 59: case "59": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 60: case "60": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 61: case "61": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 62: case "62": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 63: case "63": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 256: case "256": //L7 검출
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 257: case "257":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 258: case "258":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 259: case "259":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 260: case "260":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 261: case "261":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 262: case "262":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 263: case "263":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 264: case "264":
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 265: case "265":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 266: case "266":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 267: case "267":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 268: case "268":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 269: case "269":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 270: case "270":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 271: case "271":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 272: case "272":
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 273: case "273":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 274: case "274":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 275: case "275":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 276: case "276":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 277: case "277":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 278: case "278":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 279: case "279":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 280: case "280":
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 281: case "281":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 282: case "282":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 283: case "283":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 284: case "284":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 285: case "285":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 286: case "286":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 287: case "287":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 288: case "288":  //(D)TLS Legacy
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;	
								case 289: case "289":  //MAX 검증
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 290: case "290": //악성코드 검사
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 291: case "291":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 292: case "292": //KCDS 헤더
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 293: case "293":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 294: case "294":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 295: case "295":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 296: case "296": //TLS
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 297: case "297": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 298: case "298": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 299: case "299": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 300: case "300":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 301: case "301": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 302: case "302": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 303: case "303": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 304: case "304": //TLS Legacy
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 305: case "305": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 306: case "306": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 307: case "307": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 308: case "308": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 309: case "309": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 310: case "310": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 311: case "311": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 312: case "312": //TLS Legacy
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 313: case "313": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 314: case "314": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 315: case "315": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 316: case "316": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 317: case "317": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 318: case "318": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 319: case "319": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									break;
								case 32768: case "32768": //포트 예외
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32769: case "32769":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32770: case "32770":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32771: case "32771":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32772: case "32772":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32773: case "32773":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32774: case "32774":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32775: case "32775":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32776: case "32776":
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32777: case "32777":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32778: case "32778":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32779: case "32779":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32780: case "32780":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32781: case "32781":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32782: case "32782":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32783: case "32783":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32784: case "32784":
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 32800: case "32800":  //(D)TLS Legacy
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;	
								case 32801: case "32801":  //MAX 검증
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32802: case "32802": //악성코드 검사
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32803: case "32803":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32804: case "32804": //KCDS 헤더
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32805: case "32805":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32806: case "32806":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32807: case "32807":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32808: case "32808": //TLS
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32809: case "32809": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32810: case "32810": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32811: case "32811": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32812: case "32812":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32813: case "32813": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32814: case "32814": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32815: case "32815": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32816: case "32816": //TLS Legacy
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32817: case "32817": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32818: case "32818": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32819: case "32819": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32820: case "32820": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32821: case "32821": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32822: case "32822": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32823: case "32823": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32824: case "32824": //TLS Legacy
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32825: case "32825": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32826: case "32826": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32827: case "32827": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32828: case "32828": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32829: case "32829": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32830: case "32830": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 32831: case "32831": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true)
									break;
								case 33024: case "33024":
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33025: case "33025":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33026: case "33026":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33027: case "33027":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33028: case "33028":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33029: case "33029":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33030: case "33030":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33031: case "33031":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33032: case "33032":
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33033: case "33033":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33034: case "33034":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33035: case "33035":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33036: case "33036":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33037: case "33037":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33038: case "33038":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33039: case "33039":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33040: case "33040":
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33041: case "33041":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33042: case "33042":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33043: case "33043":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33044: case "33044":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33045: case "33045":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33046: case "33046":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33047: case "33047":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33048: case "33048":
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33049: case "33049":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33050: case "33050":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33051: case "33051":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33052: case "33052":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33053: case "33053":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33054: case "33054":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33055: case "33055":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33056: case "33056":  //(D)TLS Legacy
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;	
								case 33057: case "33057":  //MAX 검증
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33058: case "33058": //악성코드 검사
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33059: case "33059":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33060: case "33060": //KCDS 헤더
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33061: case "33061":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33062: case "33062":
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33063: case "33063":
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33064: case "33064": //TLS
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33065: case "33065": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33066: case "33066": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33067: case "33067": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33068: case "33068":
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33069: case "33069": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33070: case "33070": 
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33071: case "33071": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33072: case "33072": //TLS Legacy
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33073: case "33073": 
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33074: case "33074": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33075: case "33075": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33076: case "33076": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33077: case "33077": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33078: case "33078": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33079: case "33079": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33080: case "33080": //TLS Legacy
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33081: case "33081": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33082: case "33082": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33083: case "33083": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33084: case "33084": //TLS Legacy
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true); 
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33085: case "33085": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33086: case "33086": //TLS Legacy
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
								case 33087: case "33087": //TLS Legacy
									$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
									$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
									break;
							}
							
							$('#modalPolicyProxyPort').val(cdsPolicyData[0].proxy_port);

							var valueArray = [];
							var typeArray = [];
							switch (cdsPolicyData[0].src_protocol) {
								case 1: case "1": 
									valueArray = [1];
									typeArray = ["TCP"];
									break;
								case 2: case "2": //UDP
									valueArray = [2, 151];
									typeArray = ["UDP", "UDP over TCP"];
									break;
								case 151: case "151": //UDP over TCP
									valueArray = [1, 2];
									typeArray = ["TCP", "UDP"];
									break;
								case 241: case "241": 
									valueArray = [241];
									typeArray = ["STUN UDP 서버"];
									break;
							}
							for (var i = 0; i < typeArray.length; i++) {
								$("#modalPolicyDstProtocol").append("<option value='"+valueArray[i]+"'>"+typeArray[i]+"</option>");
							}
							$('#modalPolicyDstProtocol').val(cdsPolicyData[0].dst_protocol).prop("selected", true);
									
							$('#modalPolicyDstIp').val(cdsPolicyData[0].dst_ip);
							$('#modalPolicyDstPort').val(cdsPolicyData[0].dst_port);
							
							//$('#modalPolicyDstOptions').val(cdsPolicyData[0].dst_options).prop("selected", true);
							switch(cdsPolicyData[0].dst_options){
								case 1: case "1":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									break;
								case 2: case "2": 
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									break;
								case 3: case "3":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									break;
								case 4: case "4":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									break;
								case 5: case "5":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									break;
								case 6: case "6":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									break;
								case 7: case "7":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									break;
								case 8: case "8":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									break;
								case 9: case "9":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									break;
								case 10: case "10":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									break;
								case 11: case "11":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									break;
								case 12: case "12":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									break;
								case 13: case "13":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									break;
								case 14: case "14":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									break;
								case 15: case "15":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									break;
								case 16: case "16":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 17: case "17":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 18: case "18":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 19: case "19":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 20: case "20":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 21: case "21":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 22: case "22":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 23: case "23":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 24: case "24":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 25: case "25":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 26: case "26":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 27: case "27":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 28: case "28":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 29: case "29":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 30: case "30":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 31: case "31":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									break;
								case 32: case "32":
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 33: case "33":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 34: case "34": 
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 35: case "35":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 36: case "36":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 37: case "37":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 38: case "38":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 39: case "39":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 40: case "40":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 41: case "41":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 42: case "42":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 43: case "43":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 44: case "44":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 45: case "45":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 46: case "46":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 47: case "47":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 48: case "48":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 49: case "49":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 50: case "50":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 51: case "51":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 52: case "52":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 53: case "53":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 54: case "54":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 55: case "55":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 56: case "56":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 57: case "57":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 58: case "58":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 59: case "59":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 60: case "60":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 61: case "61":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 62: case "62":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 63: case "63":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									break;
								case 256: case "256":
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 257: case "257":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 258: case "258": 
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 259: case "259":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 260: case "260":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 261: case "261":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 262: case "262":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 263: case "263":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 264: case "264":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 265: case "265":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 266: case "266":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 267: case "267":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 268: case "268":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 269: case "269":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 270: case "270":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 271: case "271":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 272: case "272":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 273: case "273":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 274: case "274":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 275: case "275":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 276: case "276":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 277: case "277":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 278: case "278":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 279: case "279":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 280: case "280":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 281: case "281":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 282: case "282":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 283: case "283":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 284: case "284":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 285: case "285":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 286: case "286":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 287: case "287":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 288: case "288":
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 289: case "289":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 290: case "290": 
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 291: case "291":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 292: case "292":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 293: case "293":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 294: case "294":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 295: case "295":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 296: case "296":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 297: case "297":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 298: case "298":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 299: case "299":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 300: case "300":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 301: case "301":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 302: case "302":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 303: case "303":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 304: case "304":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 305: case "305":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 306: case "306":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 307: case "307":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 308: case "308":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 309: case "309":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 310: case "310":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 311: case "311":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 312: case "312":
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 313: case "313":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 314: case "314":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 315: case "315":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 316: case "316":
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 317: case "317":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 318: case "318":
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
								case 319: case "319":
									$("input:checkbox[name='dstOptionsMAC']").prop("checked", true);
									$("input:checkbox[name='dstOptionsAntivirus']").prop("checked", true);
									$("input:checkbox[name='dstOptionsKCDS']").prop("checked", true);
									$("input:checkbox[name='dstOptionsLabeling']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS']").prop("checked", true);
									$("input:checkbox[name='dstOptions(D)TLS-Legacy']").prop("checked", true);
									$("input:checkbox[name='dstOptionsSRCPORT']").prop("checked", true);
									break;
							}
							
							//$('#modalPolicyLogMask').val(cdsPolicyData[0].log_mask).prop("selected", true);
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
				valueArray = [1];
				typeArray = ["TCP"];
				break;
			case 2: case "2": //UDP
				valueArray = [2, 151];
				typeArray = ["UDP", "UDP over TCP"];
				break;
			case 151: case "151": //UDP over TCP
				valueArray = [1, 2];
				typeArray = ["TCP", "UDP"];
				break;
			case 241: case "241": 
				valueArray = [241];
				typeArray = ["STUN UDP 서버"];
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
		//permission = $("#modalPolicyPermission option:selected").val(),
		permission = 0,
		src_protocol = $("#modalPolicySrcProtocol option:selected").val(),
		src_ip = $("#modalPolicySrcIp").val(),
		//src_options = $("#modalPolicySrcOptions option:selected").val(),
		src_options = 0,
		proxy_port = $("#modalPolicyProxyPort").val(),
		dst_protocol = $("#modalPolicyDstProtocol option:selected").val(),
		dst_ip = $("#modalPolicyDstIp").val(),
		dst_port = $("#modalPolicyDstPort").val(),
		//dst_options = $("#modalPolicyDstOptions option:selected").val(),
		dst_options = 0,
		log_mask = 0;
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (enabled == 0) ? "미사용" : "사용",
		direct_text = $("#modalPolicyDirect option:selected").text(),
		//permission_text = $("#modalPolicyPermission option:selected").text(),
		permission_text = "",
		srcProtocol_text = $("#modalPolicySrcProtocol option:selected").text(),
		//srcOptions_text = $("#modalPolicySrcProtocol option:selected").text(),
		srcOptions_text = "",
		dstProtocol_text = $("#modalPolicyDstProtocol option:selected").text(),
		//dstOptions_text = $("#modalPolicyDstOptions option:selected").text(),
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
		if($('input[name="srcOptionsPORT"]').is(":checked")) {
			chkValue_srcO += Number($('input:checkbox[name="srcOptionsPORT"]').val());
			srcOptions_text += " 포트 예외";
		}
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
	
	var msg = "정책 "+mode_text+" : 접속 방향 = "+direct_text+", 정책명 = "+label+", 권한 = "+permission_text+", 출발지 프로토콜 = "+srcProtocol_text+", 출발지 IP = "+src_ip+", 출발지 옵션 = "+srcOptions_text
			+", 중계 PORT = "+proxy_port+", 목적지 프로토콜 = "+dstProtocol_text+", 목적지 IP = "+dst_ip+", 목적지 PORT = "+dst_port+", 목적지 옵션 = "+dstOptions_text+", 로그 Mask ="+logMask_text;
	 
	var dataObj = {
			idx: Number(idx),
			connection_dir: Number(connection_dir),
			label: label,
			enabled: Number(enabled),
			permission: Number(permission),
			src_protocol: Number(src_protocol),
			src_ip: src_ip,
			src_options: Number(src_options),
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
		{ key : "IPTEXT_PATTERN", value : src_ip, min:1, max:32, text:"출발지 IP" },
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
	var cdsPolicyIdx = $(":input:radio[name=selectCdsPolicyIdx]:checked").val(),
		name = $(":input:radio[name=selectCdsPolicyIdx]:checked").parent().parent().children().eq(3).text(),
		msg = "정책 삭제 : 정책명 = "+name;
	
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

//동기화 모달
function modalSyncBtn(){
	var msg = "Policy 동기화 요청";
	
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

function srcProtocolSwitch(src_options){
	switch(src_options){
		case 1: case "1":  //MAX 검증
			$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
			break;
		case 2: case "2": //악성코드 검사
			$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
			break;
		case 3: case "3":
			$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
			$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
			break;
		case 4: case "4": //KCDS 헤더
			$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
			break;
		case 5: case "5":
			$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
			$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
			break;
		case 6: case "6":
			$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
			$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
			break;
		case 7: case "7":
			$("input:checkbox[name='srcOptionsMAC']").prop("checked", true);
			$("input:checkbox[name='srcOptionsAntivirus']").prop("checked", true);
			$("input:checkbox[name='srcOptionsKCDS']").prop("checked", true);
			break;
		case 8: case "8": //TLS
			$("input:checkbox[name='srcOptionsLabeling']").prop("checked", true);
			break;
		case 16: case "16": //TLS Legacy
			$("input:checkbox[name='srcOptions(D)TLS']").prop("checked", true);
			break;
		case 32: case "32": //TLS Legacy
			$("input:checkbox[name='srcOptions(D)TLS-Legacy']").prop("checked", true);
			break;
		case 256: case "256": //L7 검출
			$("input:checkbox[name='srcOptionsL7']").prop("checked", true);
			break;
		case 32768: case "32768": //포트 예외
			$("input:checkbox[name='srcOptionsPORT']").prop("checked", true);
			break;
	}
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text("정책 등록");
	$("#modalRegistBtn").text("등록");
	$(".modalPolicyNoDiv").css("display","none");
	
	$('#modalPolicyDirect').val("");
	$('#modalPolicyName').val("");
	
	$('#modalPolicycUse').prop("checked", true);
	
	$('#modalPolicyPermission').val("");
	$('#modalPolicySrcProtocol').val("");
	$('#modalPolicySrcIp').val("");
	$('#modalPolicySrcOptions').val("");
	$('#modalPolicyProxyPort').val("");
	$('#modalPolicyDstProtocol').val("");
	$('#modalPolicyDstIp').val("");
	$('#modalPolicyDstPort').val("");
	$('#modalPolicyDstOptions').val("");
	$('#modalPolicyLogMask').val("");
	
	$(".modalWarnText").hide();
	
	//$("#modalPolicyLogMask").children().remove();
}