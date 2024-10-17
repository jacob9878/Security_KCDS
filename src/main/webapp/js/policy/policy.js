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
		if(tabId=="#napolicy"){
			$("#naproxy").removeClass("show active in");
			$("#naproxy").hide();
		} else {
			$("#napolicy").removeClass("show active in");
			$("#napolicy").hide();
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
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("policyForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	//프로토콜 리스트 불러오기
	var i = 0;
	$.ajax({
		url: "/policyProtocolList",
		contentType: "application/json",
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			//select box 초기화
			$("#modalPolicyFlowProtocol").find("option").remove().end().append("<option value=''>전체</option>");
			
			var protocolData = result.policyProtocolList;
			
			$.each(protocolData, function(i){
				$("#modalPolicyFlowProtocol").append("<option value='"+protocolData[i].grp_name+"_"+protocolData[i].key_code+"'>"+protocolData[i].msg_code+"</option>")
			});   
		}
	});
	//checkbox 전체 선택
	$("#checkAll").click(function(){ 
		if($(this).is(":checked") == true){
			$("input[name=checkIpMacIdx]:checkbox").prop("checked", true);
		}
		else{
			$("input[name=checkIpMacIdx]:checkbox").prop("checked", false);
		}
	});
	
	//SIP&MAC 추가 버튼
	$("#modalSIpReg").click(function(){
		var contents = "<tr class='modalSubTitle2'>"+
				   "<td><input type=checkbox name='checkIpMacIdx' id='idx"+i+"'/></td>"+
				   "<td><input type='text' class='form-control modalInput modalInput9'></td>"+
				   "<td><input type='text' class='form-control modalInput modalInput9'></td>"+
				   "</tr>";
		$(".modalSourceIpWarnText").hide();
		$("input[name=checkIpMacIdx]:checkbox").prop("checked", false);
		$("input[name=checkAll]:checkbox").prop("checked", false);
		$(".modalSourceIpTable > tbody").append(contents);
	});
	
	//SIP&MAC 삭제 버튼
	$("#modalSIpDel").click(function(){
		if ($("input:checkbox[name=checkIpMacIdx]").is(":checked") == false){
			$(".modalSourceIpWarnText").show();
			$(".modalSourceIpWarnText > span").text("삭제하실 IP&MAC을 선택하세요.");
		}
		else{
			$(".modalSourceIpWarnText").hide();
		}
		
		$("input:checkbox[name=checkIpMacIdx]").each(function() {
			if($(this).is(":checked") == true){
				$(this).parents("tr").remove();
			}
		});
		$("input[name=checkIpMacIdx]:checkbox").prop("checked", false);
		$("input[name=checkAll]:checkbox").prop("checked", false);
	});
	
	//등록 버튼
	$("#policyRegistBtn").click(function(){
		modalClear();
		$('#policyModal').modal('show');
	});

	//수정 버튼
	$("#policyModifyBtn").click(function(){
		var policyNo = $(":input:radio[name=selectPolicyNo]:checked").val();
			protocol = $(":input:radio[name=selectPolicyNo]:checked").parent().parent().children().eq(7).text();
			
		var dataObj = {
				policy_no: Number(policyNo),
				protocol: protocol
		}
		
		if(!policyNo){
			$(".modalWarnMsg").text("정책을 선택하세요.");
			$(".modalWarnSubMsg").text("* 정책 수정 시 정책이 선택되어야 합니다.");
			
			$('#policyWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/policyProtocolVerList",
				contentType: "application/json",
				data: JSON.stringify(dataObj),
				type: "POST",
				dataType: "json",
				error: function(e){
					console.log("search err : "+e.responseText);
				},
				success: function(result){
					$("#modalPolicyFlowProtocol").find("option").remove().end().append("<option value=''>선택</option>");
					//$("#modalPolicyFlowOutProtocol").find("option").remove().end().append("<option value=''>전체</option>");
					
					$("#modalPolicyFlowInProtocolVer").find("option").remove().end().append("<option value=''>선택</option>");
					$("#modalPolicyFlowOutProtocolVer").find("option").remove().end().append("<option value=''>선택</option>");
					
					var protocolVerData = result.protocolVerList;
					var protocolData = result.policyProtocolList;
					
					$.each(protocolVerData, function(i){
						$("#modalPolicyFlowInProtocolVer").append("<option value='"+protocolVerData[i].version_idx+"'>"+protocolVerData[i].version+"</option>")
						$("#modalPolicyFlowOutProtocolVer").append("<option value='"+protocolVerData[i].version_idx+"'>"+protocolVerData[i].version+"</option>")
					});
					
					$.each(protocolData, function(i){
						$("#modalPolicyFlowProtocol").append("<option value='"+protocolData[i].grp_name+"_"+protocolData[i].key_code+"'>"+protocolData[i].msg_code+"</option>")
						//$("#modalPolicyFlowOutProtocol").append("<option value='"+protocolData[i].key_code+"'>"+protocolData[i].msg_code+"</option>")
					});
				
					$.ajax({
						url: "/policyModifyView",
						contentType: "application/json; charset=utf-8",
						data: JSON.stringify(dataObj),
						type: "POST",
						error: function(e){
							console.log("policyModifyView err : "+e.responseText);
						},
						success: function(data){
							var policyData = data.policyList;
							var policyIpDate = data.policyIpList;
							
							mode = 1;
							
							$(".modalSourceIpTable > tbody").find("tr").remove();
							$(".modalPolicyIpTable > tbody").find("tr").remove();
							
							$(".modal-title").text("정책 수정");
							$("#modalRegistBtn").text("수정");
							$(".modalPolicyNoDiv").css("display","block");
							
							$(".modalPolicyNo").text(policyData[0].policy_no);
							
							$('#modalPolicyDirect').val(policyData[0].direct).prop("selected", true);
							
							if(policyData[0].use_yn != 2) {
								$('#modalPolicyUse').prop("checked", true);
							} else {
								$('#modalPolicyUse').prop("checked", false);
							}
							
							$('#modalPolicyName').val(policyData[0].name);
							$('#modalPolicyFlowProtocol').val(policyData[0].protocol+"_"+policyData[0].process).prop("selected", true);
							
							if(policyData[0].flow_in > 2){
								$('#modalPolicyFlowIn').val(3).trigger("change");
//								$('#modalPolicyFlowInProtocol').val(flow_in_protocol).prop("selected", true);
								$("#modalPolicyFlowInProtocolVerDiv").show();
								$('#modalPolicyFlowInProtocolVer').val(policyData[0].flow_in).prop("selected", true);
							} else {
								$('#modalPolicyFlowIn').val(policyData[0].flow_in).trigger("change");
								//$("#modalPolicyFlowInProtocolDiv").hide();
								$("#modalPolicyFlowInProtocolVerDiv").hide();
							}
							
							if(policyData[0].flow_out > 2){
								$('#modalPolicyFlowOut').val(3).trigger("change");
								$("#modalPolicyFlowOutProtocolVerDiv").show();
								$('#modalPolicyFlowOutProtocolVer').val(policyData[0].flow_out).prop("selected", true);
							} else {
								$('#modalPolicyFlowOut').val(policyData[0].flow_out).trigger("change");
								//$("#modalPolicyFlowOutProtocolDiv").hide();
								$("#modalPolicyFlowOutProtocolVerDiv").hide();
							}
							
							$('#modalPolicyBindIp').val(policyData[0].b_ip);
							$('#modalPolicyBindPort').val(policyData[0].b_port);
							$('#modalPolicyProxyIp').val(policyData[0].proxy_ip);
							$('#modalPolicyProxyPort').val(policyData[0].proxy_port);
							$('#modalPolicyDIp').val(policyData[0].d_ip);
							$('#modalPolicyDport').val(policyData[0].d_port);
							
							$('#modalPolicyProtocol').val(policyData[0].process);
							$("input[type=radio][name='logMask'][value='"+policyData[0].log_mode+"']").prop("checked", true);
							$('#modalPolicyDemand').val(policyData[0].demand);
							$('#modalPolicyState').val(policyData[0].status);
							
							$.each(policyIpDate, function(i){
								$(".modalSourceIpTable > tbody").append(
										"<tr class='modalSubTitle2'>"+
										   "<td><input type=checkbox name='checkIpMacIdx' id='idx"+i+"' value='"+policyIpDate[i].idx+"'/></td>"+
										   "<td><input type='text' class='form-control modalInput modalInput9' value='"+policyIpDate[i].s_ip+"'></td>"+
										   "<td><input type='text' class='form-control modalInput modalInput9' value='"+policyIpDate[i].s_mac+"'></td>"+
										"</tr>");
							});
							
//							$('#modalPolicyFlowInProtocol2').val(flow_in_protocol);
//							$('#modalPolicyFlowOutProtocol2').val(flow_out_protocol);
						},
						complete: function(response, textStatus) {
							$(".modalWarnText").hide();
							$('#policyModal').modal('show');
						}
					});
				}
			});
		}
	});
	
	//삭제 버튼
	$("#policyDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectPolicyNo]:checked").val(),
			status = $(":input:radio[name=selectPolicyNo]:checked").parent().parent().children().eq(5).text();
		
		if(status == "기동"){
			$(".modalWarnMsg").text("정책을 정지하세요.");
			$(".modalWarnSubMsg").text("* 기동중인 정책은 삭제할 수 없습니다.");
			
			$('#policyWarnModal').modal('show');
			
			return;
		}
		
		if(!selectChk){
			$(".modalWarnMsg").text("정책을 선택하세요.");
			$(".modalWarnSubMsg").text("* 정책 삭제 시 정책이 선택되어야 합니다.");
			
			$('#policyWarnModal').modal('show');
		} else {
			$('#policyDelModal').modal('show');
		}
	});
	
	//동기화 버튼
	$("#policySynctBtn").click(function(){
		$('#policySyncModal').modal('show');
	});
	
	//SRC 자동등록 버튼
	$("#modalGetSrc").click(function(){
		$.ajax({
			url: "/getSrcList",
			contentType: "application/json; charset=utf-8",
			type: "POST",
			error: function(e){
				console.log("policySourceIpList err : "+e.responseText);
			},
			success: function(data){
				var srcData = data.srcList;
				$(".modalSourceIpTable > tbody").html("");
				$.each(srcData, function(i){
					var contents = "<tr class='modalSubTitle2'>"+
					   "<td><input type=checkbox name='checkIpMacIdx' id='idx"+i+"'/></td>"+
					   "<td><input type='text' class='form-control modalInput modalInput9' value='"+srcData[i].s_ip+"'></td>"+
					   "<td><input type='text' class='form-control modalInput modalInput9' value='"+srcData[i].s_mac+"'></td>"+
					   "</tr>";
					$(".modalSourceIpTable > tbody").append(contents);
				});
			}
		});
	});
	
	//기동 버튼
	$("#policyStartBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectPolicyNo]:checked").val(),
			demand = $(":input:radio[name=selectPolicyNo]:checked").parent().parent().children().eq(4).text();
		
		if(demand == "기동요청"){
			$(".modalWarnMsg").text("기동 요청 중인 정책입니다.");
			$(".modalWarnSubMsg").text("* 정책 기동 요청 중입니다. 잠시만 기다려주세요.");
			
			$('#policyWarnModal').modal('show');
			
			return;
		}
		
		if(!selectChk){
			$(".modalWarnMsg").text("정책을 선택하세요.");
			$(".modalWarnSubMsg").text("* 정책 기동 시 정책이 선택되어야 합니다.");
			
			$('#policyWarnModal').modal('show');
		} else {
			demandMode = 1;
			$(".modalDemandMsg").text("기동 요청하시겠습니까?");
			$(".modalDemandSubMsg").text("* 동기화 전에는 정책이 기동되지 않습니다.");
			
			$('#policyDemandModal').modal('show');
		}
	});
	
	//정지 버튼
	$("#policyStopBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectPolicyNo]:checked").val(),
			demand = $(":input:radio[name=selectPolicyNo]:checked").parent().parent().children().eq(4).text();
		
		if(demand == "정지요청"){
			$(".modalWarnMsg").text("정지 요청 중인 정책입니다.");
			$(".modalWarnSubMsg").text("* 정책 정지 요청 중입니다. 잠시만 기다려주세요.");
			
			$('#policyWarnModal').modal('show');
			
			return;
		}
		
		if(!selectChk){
			$(".modalWarnMsg").text("정책을 선택하세요.");
			$(".modalWarnSubMsg").text("* 정책 정지 시 정책이 선택되어야 합니다.");
			
			$('#policyWarnModal').modal('show');
		} else {
			demandMode = 0;
			$(".modalDemandMsg").text("정지 요청하시겠습니까?");
			$(".modalDemandSubMsg").text("* 동기화 전에는 정책이 정지되지 않습니다.");
			
			$('#policyDemandModal').modal('show');
		}
	});
	
	//상세정책 버튼
	$("#policyDetailsBtn").click(function(){
		
		modalClear();
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectPolicyNo]:checked").val(),
			process = $(":input:radio[name=selectPolicyNo]:checked").parent().parent().children().eq(7).text();
		
		if(!selectChk){
			$(".modalWarnMsg").text("정책을 선택하세요.");
			$(".modalWarnSubMsg").text("* 상세정책 등록 시 정책이 선택되어야 합니다.");
			
			$('#policyWarnModal').modal('show');
		} else {
			var dataObj = {
					policy_no: Number(selectChk),
					process: process
			}
			
			//Key 리스트
			$.ajax({
				url: "/svrPolicyCodeKeyList",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("svrPolicyCodeKeyList err : "+e.responseText);
				},
				success: function(data){
					var keyListData = data.keyList,
						detailsListData = data.detailsList;
						
					$(".modalSvrKeyTable > tbody").find("tr").remove();
					
					$.each(keyListData, function(i){
						let chk = 0;
						
						$.each(detailsListData, function(j){
								if(keyListData[i].key_code == detailsListData[j].conf_key){
									chk = 1;
									$(".modalSvrKeyTable > tbody").append("<tr><td>"+keyListData[i].msg_code+"</td><td><input class='form-control modalInput modalInput7' type='text' id='"+keyListData[i].msg_code+"' value='"+detailsListData[j].conf_value+"' /></td></tr>");
								}
						});
						
						if(chk < 1){
							$(".modalSvrKeyTable > tbody").append("<tr><td>"+keyListData[i].msg_code+"</td><td><input class='form-control modalInput modalInput7' type='text' id='"+keyListData[i].msg_code+"' value='' /></td></tr>");	
						}
					});
				},
				complete: function(response, textStatus) {
					$(".modal-svrPolicy-dialog").css({"width": "500px"});
					$(".modalSvrKeyDiv").show();
				}
			});
			
			$("#modalSvrPolicyNo").val(selectChk);
			$('#policyDetailsModal').modal('show');
		}
	});
	
	$("#modalPolicyFlowProtocol").change(function(){
		var process = $("#modalPolicyFlowProtocol option:selected").val(),
			protocol = (process!="" ?process.substr(0, process.indexOf("_")).toLowerCase():process);

		var dataObj = {
				protocol: protocol
		}
		
		$.ajax({
			url: "/policyProtocolVerList",
			contentType: "application/json",
			type: "POST",
			data: JSON.stringify(dataObj),
			dataType: "json",
			error: function(e){
				console.log("search err : "+e.responseText);
			},
			success: function(result){
				//select box 초기화
				$("#modalPolicyFlowInProtocolVer").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalPolicyFlowOutProtocolVer").find("option").remove().end().append("<option value=''>선택</option>");
				
				var protocolData = result.protocolVerList;

				$.each(protocolData, function(i){
					$("#modalPolicyFlowInProtocolVer").append("<option value='"+protocolData[i].version_idx+"'>"+protocolData[i].version+"</option>");
					$("#modalPolicyFlowOutProtocolVer").append("<option value='"+protocolData[i].version_idx+"'>"+protocolData[i].version+"</option>");
				});
			}
		});
	});
	
	//반입 선택 시 modal 사이즈 조정
	$("#modalPolicyFlowIn").change(function(){
		var flowInType = $("#modalPolicyFlowIn option:selected").val();
		var flowOutType = $("#modalPolicyFlowOut option:selected").val();
		var protocolType = $("#modalPolicyFlowProtocol option:selected").val();
		console.log("in : "+flowInType + flowOutType + mode);
		//프로토콜 선택시
		if(flowInType > 2){
			if(protocolType == ""){
				$(".modalWarnText").show();
				$(".modalWarnText > span").text("프로토콜을 먼저 선택해주세요.");
				$('#modalPolicyFlowIn').val("");
				return;
			}
			else{
				$(".modalWarnText").hide();
				$(".modalWarnText > span").text("");
			}
			if(flowOutType > 2 && mode == 1){ // 반출 프로토콜 / 수정
                $(".modalTableSubDiv").css("height","537px"); 
                $("#modalPolicyFlowInProtocolVerDiv").show();
            } else if(flowOutType > 2 && mode == 0){ // 반출 프로토콜 / 등록
                $(".modalTableSubDiv").css("height","500px");
                $("#modalPolicyFlowInProtocolVerDiv").show();
            } else if(flowOutType <= 2 && mode == 0){ // 반출 bypass / 등록
                $(".modalTableSubDiv").css("height","463px"); 
                $("#modalPolicyFlowInProtocolVerDiv").show();
            } else {								// 반출 bypass / 수정
                $(".modalTableSubDiv").css("height","500px");  
                $("#modalPolicyFlowInProtocolVerDiv").show();
            }
        } else { // 프로토콜 bypass
            if(flowOutType > 2 && mode == 1){ // 반출 프로토콜 / 수정
                $(".modalTableSubDiv").css("height","500px"); 
                $("#modalPolicyFlowInProtocolVerDiv").hide();
            } else if(flowOutType > 2 && mode == 0) { // 반출 프로토콜 / 등록
                $(".modalTableSubDiv").css("height","463px"); 
                $("#modalPolicyFlowInProtocolVerDiv").hide();
            } else if(flowOutType <= 2 && mode == 0){ // 반출 bypass / 등록
                $(".modalTableSubDiv").css("height","427px"); 
                $("#modalPolicyFlowInProtocolVerDiv").hide();
            } else {								// 반출 bypass / 수정
                $(".modalTableSubDiv").css("height","460px"); 
                $("#modalPolicyFlowInProtocolVerDiv").hide();
            }
		}
	});
	
	//반출 선택 시 modal 사이즈 조정
	$("#modalPolicyFlowOut").change(function(){
		var flowOutType = $("#modalPolicyFlowOut option:selected").val();
		var flowInType = $("#modalPolicyFlowIn option:selected").val();
		var protocolType = $("#modalPolicyFlowProtocol option:selected").val();
		console.log("OUT : "+flowInType + flowOutType + mode);
		//프로토콜 선택시
		if(flowOutType > 2){
			if(protocolType == ""){
				$(".modalWarnText").show();
				$(".modalWarnText > span").text("프로토콜을 먼저 선택해주세요.");
				$('#modalPolicyFlowOut').val("");
				return;
			}
			else{
				$(".modalWarnText").hide();
				$(".modalWarnText > span").text("");
			}
			
			if(flowInType > 2 && mode == 1){ //반입 프로토콜 / 수정
                $(".modalTableSubDiv").css("height","537px");
                $("#modalPolicyFlowOutProtocolVerDiv").show();
            } else if(flowInType > 2 && mode == 0) { //반입 프로토콜 / 등록
                $(".modalTableSubDiv").css("height","500px");
                $("#modalPolicyFlowOutProtocolVerDiv").show();
            } else if(flowInType <= 2 && mode == 0){ //반입 bypass / 등록
                $(".modalTableSubDiv").css("height","460px"); 
                $("#modalPolicyFlowOutProtocolVerDiv").show();
            } else if(flowInType <= 2 && mode == 1){ //반입 bypass / 수정
                $(".modalTableSubDiv").css("height","500px"); 
                $("#modalPolicyFlowOutProtocolVerDiv").show();
            }  else {								//기타
                $(".modalTableSubDiv").css("height","386px");
				$("#modalPolicyFlowOutProtocolVerDiv").show();
			}
		} else { // 프로토콜 미선택 시
			if(flowInType > 2 && mode == 1){ //수정
                $(".modalTableSubDiv").css("height","428px"); 
                $("#modalPolicyFlowOutProtocolVerDiv").hide();
            } else if(flowInType > 2 && mode == 0) { //등록
                $(".modalTableSubDiv").css("height","463px"); 
                $("#modalPolicyFlowOutProtocolVerDiv").hide();
            } else if(flowInType <= 2 && mode == 0) { //등록
                $(".modalTableSubDiv").css("height","425px"); 
                $("#modalPolicyFlowOutProtocolVerDiv").hide();
            } else {
                $(".modalTableSubDiv").css("height","460px"); 
				$("#modalPolicyFlowOutProtocolVerDiv").hide();
			}
		}
	});
});

function search() {
	var form = document.getElementById("policyForm");

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("policyForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("policyForm");
	
	form.action = "/policyExcel";
	
	form.submit();

	return false;
}

//정책 등록/수정 모달
function modalRegistBtn(){
	event.stopPropagation();
    event.preventDefault();
	
	var policy_no = $(".modalPolicyNo").text(),
		direct = $("#modalPolicyDirect option:selected").val(),
		use_yn = ($("input:checkbox[name=modalPolicyUse]").is(":checked") == true) ? 1 : 2,
		name = $("#modalPolicyName").val(),
        flow_in = (Number($("#modalPolicyFlowIn option:selected").val()) > 2) ? $("#modalPolicyFlowInProtocolVer option:selected").val() : $("#modalPolicyFlowIn option:selected").val(),
		flow_out = (Number($("#modalPolicyFlowOut option:selected").val()) > 2) ? $("#modalPolicyFlowOutProtocolVer option:selected").val() : $("#modalPolicyFlowOut option:selected").val(),
		b_ip = ($("#modalPolicyBindIp").val() != "" ? $("#modalPolicyBindIp").val(): "any"),
		b_port = $("#modalPolicyBindPort").val(),
		//d_ip = "dst",
		//d_port = "dst",
		proxy_ip = ($("#modalPolicyProxyIp").val() != "" ? $("#modalPolicyProxyIp").val(): "any"),
		proxy_port = $("#modalPolicyProxyPort").val(),
		d_ip = ($("#modalPolicyDIp").val() != "") ? $("#modalPolicyDIp").val() : "",
		d_port = ($("#modalPolicyDport").val() != "") ? $("#modalPolicyDport").val() : "",
		log_mode = $("input:radio[name='logMask']:checked").val(),
		demand = $("#modalPolicyDemand").val(),
		status = $("#modalPolicyState").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		direct_text = (direct == 2) ? "N->H" : "H->N",
		useyn_text = (use_yn == 2) ? "미사용" : "사용";
		
	var process = $("#modalPolicyFlowProtocol option:selected").val(),
		protocol = '';
	if ( process !='' ){
		protocol = process.substr(0, process.indexOf("_")).toLowerCase();
		process = process.substr(process.indexOf("_")+1);
	}

	var policyIpTable = $(".modalSourceIpTable > tbody > tr"),
		sourceIpList = [];
		
	if (policyIpTable.length > 0) {
        for (var i=0; i < policyIpTable.length; i++ ) {
        	var tr = policyIpTable.eq(i).children();
        	var sourceIpObj = {};
        	sourceIpObj.sip = tr.eq(1).children().val();
        	sourceIpObj.smac = tr.eq(2).children().val();
        	
        	//필수 값 체크
        	var objArr = [
        		{ key : "IPTEXT_PATTERN", value : sourceIpObj.sip, min:1, max:32, text:"정책 IP("+(i+1)+") " },
        		{ key : "MAC_PATTERN", value : sourceIpObj.smac, min:1, max:32, text:"정책 MAC("+(i+1)+") " }
        	 ];

        	var retObj = nullChk(objArr);
        	if (!retObj.ret){
        		$(".modalWarnText").show();
        		$(".modalWarnText > span").text(retObj.msg);
        		return;
        	}
        	
        	//유효성 검사
        	retObj = validChk(objArr);
        	if (!retObj.ret){
        		$(".modalWarnText").show();
        		$(".modalWarnText > span").text(retObj.msg);
        		return;
            }
        	sourceIpList.push(sourceIpObj);
        }
    } 

	var msg = "체계연동통제서버 정책 "+mode_text+" : 방향 = "+direct_text+", 사용여부 = "+useyn_text
			  +", 정책명 = "+name+", 반입 = "+flow_in+", 반출 = "+flow_out+", Bind IP = "+b_ip+", Bind PORT = "+b_port
			  +", Proxy IP = "+proxy_ip+", Proxy PORT = "+proxy_port+", 목적지 IP = "+d_ip+", 목적지 PORT = "+d_port;
	
	var dataObj = {
			policy_no: Number(policy_no),
			direct: Number(direct),
			use_yn: Number(use_yn),
			name: name,
			process: process,
			protocol: protocol,
			flow_in: Number(flow_in),
			flow_out: Number(flow_out),
			b_ip: b_ip,
			b_port: b_port,
			proxy_ip : proxy_ip,
			proxy_port:proxy_port,
			d_ip: d_ip,
			d_port: d_port,
			log_mode: Number(log_mode),
			demand: Number(demand),
			status: Number(status),
			msg: msg,
			sourceIpList: sourceIpList
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : direct, min:1, max:32, text:"방향" },
		{ key : "TEXT02_PATTERN", value : name, min:1, max:32, text:"정책명" },
		{ key : "ID_PATTERN", value : process, min:1, max:32, text:"프로세스" },
		{ key : "NUM", value : flow_in, min:1, max:32, text:"반입" },
		{ key : "NUM", value : flow_out, min:1, max:32, text:"반출" },
		{ key : "BINDIPSP_PATTERN", value : b_ip, min:1, max:256, text:"Bind IP" },
		{ key : "PORT_PATTERN", value : b_port, min:1, max:32, text:"Bind PORT" },
		{ key : "BINDIPSP_PATTERN", value : proxy_ip, min:1, max:32, required:false, text:"Proxy IP" },
		{ key : "PORT_PATTERN", value : proxy_port, min:1, max:32, required:false, text:"Proxy PORT" },
		{ key : "IPV46DOMAINDST_PATTERN", value : d_ip, min:1, max:32, text:"목적지 IP" },
		{ key : "PORT_PATTERN", value : d_port, min:1, max:32, text:"목적지 PORT" },
		{ key : "NUM", value : log_mode, min:1, max:2, text:"로그 모드" }
	 ];
	
	//필수 값 체크 (cvip)
	var objArr2 = [
		{ key : "NUM", value : direct, min:1, max:32, text:"방향" },
		{ key : "TEXT02_PATTERN", value : name, min:1, max:32, text:"정책명" },
		{ key : "ID_PATTERN", value : process, min:1, max:32, text:"프로세스" },
		{ key : "NUM", value : flow_in, min:1, max:32, text:"반입" },
		{ key : "NUM", value : flow_out, min:1, max:32, text:"반출" },
		{ key : "BINDIPSP_PATTERN", value : b_ip, min:1, max:256, text:"Bind IP" },
		{ key : "PORT_PATTERN", value : b_port, min:1, max:32, text:"Bind PORT" },
		{ key : "BINDIPSP_PATTERN", value : proxy_ip, min:1, max:32, required:false, text:"Proxy IP" },
		{ key : "PORT_PATTERN", value : proxy_port, min:1, max:32, required:false, text:"Proxy PORT" },
		{ key : "IPV46DOMAINDST_PATTERN", value : d_ip, min:1, max:32, text:"목적지 IP" },
		{ key : "PORT_PATTERN", value : d_port, min:1, max:32, text:"목적지 PORT" },
		{ key : "NUM", value : log_mode, min:1, max:2, text:"로그 모드" }
		];

	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	if(process == 'cvip' || process == 'tudp'){
		//유효성 검사
		retObj = validChk(objArr2);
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
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/policyRegist",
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
			url: "/policyModify",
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
	var policyNo = $(":input:radio[name=selectPolicyNo]:checked").val(),
		name = $(":input:radio[name=selectPolicyNo]:checked").parent().parent().children().eq(8).text(),
		msg = "체계연동통제서버 정책 삭제 : 정책명 = "+name;
	
	var dataObj = {
			policy_no: Number(policyNo),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policyDelete",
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

//기동/정지 모달
function modalDemandBtn(){
	var policyNo = $(":input:radio[name=selectPolicyNo]:checked").val(),
		name = $(":input:radio[name=selectPolicyNo]:checked").parent().parent().children().eq(8).text(),
		demandMode_text = (demandMode > 0) ? "기동" : "정지",
		msg = "정책 "+demandMode_text+" 요청 : 정책명 = "+name;
	
	var dataObj = {
			policy_no: Number(policyNo),
			demand: Number(demandMode),
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policyDemand",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("policyDemand err : "+e.responseText);
			alert(demandMode_text+" 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert(demandMode_text+" 요청에 성공하였습니다.");
				window.location.reload();
			} else {
				alert(demandMode_text+" 요청에 실패하였습니다.");
			}
		}
	});
}

//동기화 모달
function modalSyncBtn(){
	var msg = "체계연동통제서버 정책 동기화 요청";
	
	var dataObj = {
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("policySync err : "+e.responseText);
			alert("동기화 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert("동기화 요청에 성공하였습니다.");
				window.location.reload();
			} else {
				alert("동기화 요청에 실패하였습니다. Result >> "+result);
			}
		}
	});
}

//상세정책 등록
function policyDetailsModalRegistBtn() {
	var policyNo = $("#modalSvrPolicyNo").val();
	var tdArr = new Array();
	var valueArr = new Array();
	var tr = $(".modalSvrKeyTable > tbody > tr");
	var td = $(".modalSvrKeyTable > tbody > tr > td");
	
	tr.each(function(i){
		if(td.eq(i).text() != ""){
			tdArr.push(td.eq(i).text());	
		} else {
			valueArr.push(td.eq(i).children().val());
		}
    });
    
    //값이 있는 것만 배열에 넣기
    var jsonArray = new Array();
    for(var i=0; i<valueArr.length; i++){
		var jsonObj = new Object();
		
		if(valueArr[i] != ""){
			jsonObj.policy_no = policyNo;
			jsonObj.conf_key = tdArr[i];
			jsonObj.conf_value = valueArr[i];
			jsonObj.conf_name = tdArr[i];
			//필수 값 체크
        	var objArr = [
        		{ key : "TEXT_PATTERN", value : jsonObj.conf_value, required:false, min:1, max:32, text:jsonObj.conf_key+" : Value" }
        	 ];
        	
        	//유효성 검사
        	var retObj = validChk(objArr);
        	if (!retObj.ret){
        		$("#policyDetailsModal .modalWarnText").show();
        		$("#policyDetailsModal .modalWarnText > span").text(retObj.msg);
        		return;
            }
			jsonObj = JSON.stringify(jsonObj);
			jsonArray.push(JSON.parse(jsonObj));
		}
	}
	
	var dataObj = {
			jsonArray: jsonArray
	}
    if(jsonArray.length > 0){
	    $.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/svrPolicyInsert",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("svrPolicyInsert err : "+e.responseText);
				alert("상세 정책 등록에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if(result == "success"){
					alert("상세 정책 등록에 성공하였습니다.");
					window.location.reload();
				}
			}
		});
	}
	else{
		alert("상세정책 변경사항이 없습니다.");
		window.location.reload();
	}
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text("정책 등록");
	$("#modalRegistBtn").text("등록");
	$(".modalPolicyNoDiv").css("display","none");
	
	$(".modalPolicyNo").text("");
	
	$('#modalPolicyDirect').val("");
	
	$('#modalPolicyUse').prop("checked", true); 
	
	$('#modalPolicyName').val("");

	$('#modalPolicyFlowIn').val("");
	//$("#modalPolicyFlowInProtocolDiv").hide();
	$("#modalPolicyFlowInProtocolVerDiv").hide();
	$('#modalPolicyFlowInProtocolVer').val("");
	
	$('#modalPolicyFlowOut').val("");
	//$("#modalPolicyFlowOutProtocolDiv").hide();
	$("#modalPolicyFlowOutProtocolVerDiv").hide();
	$('#modalPolicyFlowOutProtocolVer').val("");
	$(".modalSourceIpTable > tbody").html("");
	$(".modalTableSubDiv").css("height","425px");
	
	$('#modalPolicyBindIp').val("");
	$('#modalPolicyBindPort').val("");
	$('#modalPolicyProxyIp').val("");
	$('#modalPolicyProxyPort').val("");
	$('#modalPolicyDIp').val("");
	$('#modalPolicyDport').val("");
	$('#modalPolicyLogMode').val("");
	$('#modalPolicyDemand').val("");
	$('#modalPolicyState').val("");
	
	$('#modalSvrPolicyNo').val("");
	$('#modalSvrPolicyNo').attr('disabled', false);
	$('#modalSvrPolicyKey').val("");
	$('#modalSvrPolicyValue').val("");
	$('#modalSvrPolicyName').val("");
	$('#modalSvrPolicyUse').prop("checked", true);
	$('#modalSvrPolicyNote').val("");
	
	$('.modalWarnText').hide();
	$('.modalWarnText').val("");
	$('.modalWarnText > span').text("");
	
	$('#modalSvrPolicyIdx').val("");
	$("input:radio[name='logMask'][value='31']").attr('checked', true);
	
	$(".modalSvrKeyDiv").hide();
	$(".modal-svrPolicy-dialog").css({"width": "500px"});
}