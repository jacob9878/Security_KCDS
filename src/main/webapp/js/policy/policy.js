//0: 등록, 1: 수정
var mode = 0;
var demandMode = 0; //0: 정지, 1: 기동
var originalPolicyData = null;  // 수정 전 데이터 저장용

$(document).ready(function (){
	$('.tooltip-col').each(function() {
        var tooltip = $(this).data('tooltip');
        $(this).attr('title', tooltip);
    });
       
    //검색조건 보이는것 초기화
	if ( $("#selectHideBtn").val() > 0 ){
		$(".searchHideText").trigger("click");
	}
    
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
		if(tabId=="#commonPolicy"){
			$("#naPolicy").removeClass("show active in");
			$("#naPolicy").hide();
			$("#cdsPolicy").removeClass("show active in");
			$("#cdsPolicy").hide();
		} 
		else if (tabId=="#naPolicy"){
			$("#commonPolicy").removeClass("show active in");
			$("#commonPolicy").hide();
			$("#cdsPolicy").removeClass("show active in");
			$("#cdsPolicy").hide();
		}else {
			$("#commonPolicy").removeClass("show active in");
			$("#commonPolicy").hide();
			$("#naPolicy").removeClass("show active in");
			$("#naPolicy").hide();
		}
		
		$(tabId).addClass("show active in");
		$(tabId).show();
		$("input[name='tabId']").val(tabId);
	});
	
	var tabId = $("#tabId").val().replace("#","");
	$("#tab"+tabId).click();
	
	//정책 이름 클릭 시 수정 팝업 호출
	$(".dbclick").dblclick(function(){
		var tabId = $("#tabId").val().replace("#","");
		$("input:checkbox[name=select"+tabId+"No]").prop("checked", false);
		$(this).closest("tr").find("input[name='select"+tabId+"No']").prop("checked", true);
		$(".modifybtn").trigger("click");
	});
});

//filter_mime 삭제
$(document).on('click', 'tr.srcIpTr', function() {
	checkboxClickListEvent(this, 'srcIpCheckbox');
});
//filter_mime 삭제
$(document).on('click', 'input[name=modalSrcIpData]', function(e) {
    e.stopPropagation();
	$("#srcIpCheckbox").find("span").text($("input[name=modalSrcIpData]:checked").length);
});

$(function() {
	// 메뉴 클릭시 동기화 여부 확인 절차 추가
	$('.sidebar-menu a').on('click', function (e) {
		var syncTag = $("#syncTag").val();
		if( syncTag == "false" ){
			e.preventDefault(); // (선택) 링크 이동 막기
			alert(msgs.AL010);
		}
	});
	//전체 체크
	$("input[name=checkAll]").click(function(){
		var id = $(this).attr("id");
		if( $(this).is(":checked") ){
			$("input[name="+id+"]:checkbox").prop("checked", true);
		}
		else{
			$("input[name="+id+"]:checkbox").prop("checked", false);
		}
	});
	// 전체 체크 여부 확인
	$("input:checkbox").change(function(){
		let name = $(this).attr("name");
		let checked = $("input[name="+name+"]:checked").length;
		let total = $("input[name="+name+"]").length;
		$("#"+name).prop("checked", checked == total);
	});
	
	//변경 시 즉시 조회
	$(".page_box, .tableDiv .form-control").change(function(){
		search();
	});
	
	//중계 PORT가 단일인 경우에만 내부 중계 PORT 설정 가능
	$("#modalPolicyBindPort").change(function(){
		var ips = $(this).val();
		if (/[,-]/.test(ips)) {
		    $("#naProxyPortLi").hide();
		} else {
		    $("#naProxyPortLi").show();
		}
	});
	
	// L4 protocol 선택시 L7프로토콜 선택
	$(".l4Selectbox").change(function(){
		var id = $(this).attr("id");
		var l7Check = $("#l7Protocol").val();
		var l4Protocol = $("#"+id+" option:selected").text().replace(/\n|\r|\s*/g, '');
		var l7Protocol = $(this).closest('li, tr').find('.l7Selectbox').attr("id");
		
		if(l4Protocol != "전체"){
			var dataObj = {
				grp: "protocol",
				grp_name: l4Protocol
			}
			$.ajax({
				url: "/getCodeLists",
				contentType: "application/json",
				type: "POST",
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("search err : "+e.responseText);
				},
				success: function(result){
					//select box 초기화
					$("#"+l7Protocol).find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					var protocolData = result.codeList;
					$.each(protocolData, function(i){
						if ( l7Check != null && l7Check != undefined && l7Check == protocolData[i].key_code){
							$("#"+l7Protocol).append("<option value='"+protocolData[i].key_code+"' selected>"+protocolData[i].msg_code+"</option>");
						}
						else{
							$("#"+l7Protocol).append("<option value='"+protocolData[i].key_code+"'>"+protocolData[i].msg_code+"</option>");
						}
					});
					if ( id.includes('modal') && l4Protocol == "UDP"){
						$("#modalMultiCastIpLi").show();
					}
					else{
						$("#modalMultiCastIpLi").hide();
					}
					if ( id.includes('modal')){
						$("#modalPolicyFlowOut").val("");
						$("#modalPolicyFlowIn").val("");
					}
				}
			});
		}
		else{
			$("#"+l7Protocol).find("option").remove().end().append("<option value=''>"+msgs.TX033+"</option>");
		}
	}); 
	
	//등록 버튼
	$(".registBtn").click(function(){
		modalClear();
		$('#policyModal').modal('show');
	});
	
	//수정 버튼
	$(".modifybtn").click(function(){
		modalClear();
		var tabId = $("#tabId").val().replace("#","");
		
		var checkedLength = $(":input:checkbox[name=select"+tabId+"No]:checked");
		var idx = $(":input:checkbox[name=select"+tabId+"No]:checked").val();
			protocol = $(":input:checkbox[name=select"+tabId+"No]:checked").parent().parent().children().eq(7).text();

		var dataObj = {
				idx: Number(idx),
				tabId : $("#tabId").val()
		}
		
		if(!idx){
			$(".modalWarnMsg").text(msgs.TX170 + msgs.AL009);
			$(".modalWarnSubMsg").text(msgs.DI046);
			$('#warnModal').modal('show');
		}
	
		if(checkedLength.length > 1){
			$(".modalWarnMsg").text(msgs.TX170 + msgs.AL009);
			$(".modalWarnSubMsg").text(msgs.DI073);
			$('#warnModal').modal('show');
		} 
		
		else {
			var l4Protocol = protocol.split("_")[0];
			//프로토콜 버튼 클릭
			$('#modalL4Protocol option').each(function() {
		      if ($(this).text() == l4Protocol) {
		        $(this).prop('selected', true);
		      }
		    });
		    if ( l4Protocol == "UDP"){
				$("#modalMultiCastIpLi").show();
			}
			else{
				$("#modalMultiCastIpLi").hide();
			}
		    
		    //정보 불러오기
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
					var protocolData = data.protocolVerList;
					var l7Data = data.l7List;
					
					// 수정 원본 데이터 저장
					originalPolicyData = JSON.parse(JSON.stringify(policyData));
					mode = 1;
					$(".modal-title").text(msgs.TX170+msgs.TX009);
					$("#modalRegistBtn").text(msgs.TX009);
					$("#modalPolicyIdx").val(policyData.idx);
					$('#modalPolicyDirect').val(policyData.connection_dir).prop("selected", true);
					$('#modalPolicyLabel').val(policyData.label);
					
					if(policyData.enabled != 0) {
						$('#modalPolicyEnabled').prop("checked", true);
					} else {
						$('#modalPolicyEnabled').prop("checked", false);
					}
					if(policyData.flow_in != 2 ) {
						$('#permissionReceive').prop("checked", true);
						$("#modalRecvProtocolLi").show();
					}
					else{
						$('#permissionReceive').prop("checked", false);
						$("#modalRecvProtocolLi").hide();						
					}
					if(policyData.flow_out != 2 ) {
						$('#permissionSend').prop("checked", true);
						$("#modalSendProtocolLi").show();
					}else{
						$('#permissionSend').prop("checked", false);
						$("#modalSendProtocolLi").hide();
					}
					
					$("#modalL7Protocol").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					$.each(l7Data, function(i){
						$("#modalL7Protocol").append("<option value='"+l7Data[i].key_code+"'>"+l7Data[i].msg_code+"</option>");
					});
					$('#modalL7Protocol').val(policyData.protocol);
					
					$("#modalPolicyFlowIn").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					$("#modalPolicyFlowOut").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
					$.each(protocolData, function(i){
						$("#modalPolicyFlowIn").append("<option value='"+protocolData[i].version_idx+"'>"+protocolData[i].version+"</option>");
						$("#modalPolicyFlowOut").append("<option value='"+protocolData[i].version_idx+"'>"+protocolData[i].version+"</option>");
					});
					$('#modalPolicyFlowOut').val(policyData.flow_out);
					$('#modalPolicyFlowIn').val(policyData.flow_in);
					
					$('#modalPolicyMulticastIp').val(policyData.multicast_ip);
					$('#modalPolicySrcIp').val(policyData.src_ip);
					$('#modalPolicyBindPort').val(policyData.b_port);
					if (/[,-]/.test(policyData.b_port)) {
					    $("#naProxyPortLi").hide();
					} else {
					    $("#naProxyPortLi").show();
					}
					var srcOptions = policyData.src_options_text.split("/");
					$('input[name="srcOptions"]').each(function() {
						for (var i = 0; i < srcOptions.length; i++) {
							if ( $(this).val() == srcOptions[i]){
								$(this).prop('checked', true);
							}
					    }
				    });
					$('#modalPolicyDstIp').val(policyData.dst_ip);
					if ( Number(policyData.proxy_port) != 0 || (policyData.dst_port !=  policyData.b_port && Number(policyData.dst_port) != 0)){
						$('#modalPolicyDstport').val(policyData.dst_port);
						$("#dstPortCheckbox").prop("checked", false);
						$('#modalPolicyDstport').prop("disabled", false);
					}
					else{
						$("#dstPortCheckbox").prop("checked", true);
					}
					var dstOptions = policyData.dst_options_text.split("/");
					$('input[name="dstOptions"]').each(function() {
						for (var i = 0; i < dstOptions.length; i++) {
							if ( $(this).val() == dstOptions[i]){
								$(this).prop('checked', true);
								/*if ($(this).val() == "1024"){
									$("#modalPolicyDstIp").val("");
									$("#modalPolicyDstIp").prop('disabled', true);
								}
								else{
									$("#modalPolicyDstIp").prop('disabled', false);
								}*/
							}
					    }
				    });
				    
					$('input[name="logOptions"]').prop('checked', false);
				    var logOptions = policyData.log_mask_text.split("/");
					$('input[name="logOptions"]').each(function() {
						for (var i = 0; i < logOptions.length; i++) {
							if ( $(this).val() == logOptions[i]){
								$(this).prop('checked', true);
							}
					    }
				    });
				    
					$('#modalPolicyBindIp').val(policyData.b_ip);
					// H :1 N:2
					if ((Number(policyData.direct) == 1 && policyData.proxy_port != policyData.b_port ||
						(Number(policyData.direct) == 2 && policyData.proxy_port != policyData.b_port))
						&& Number(policyData.proxy_port) != 0){
						$('#modalPolicyProxyPort').val(policyData.proxy_port);
						$("#proxyPortCheckbox").prop("checked", false);
						$('#modalPolicyProxyPort').prop("disabled", false);
					}
					else{
						$("#proxyPortCheckbox").prop("checked", true);
					}
					
					$('input[name="proxyOptions"]').prop('checked', false);
					 var proxyOptions = policyData.proxy_options_text.split("/");
					$('input[name="proxyOptions"]').each(function() {
						for (var i = 0; i < proxyOptions.length; i++) {
							if ( $(this).val() == proxyOptions[i]){
								$(this).prop('checked', true);
							}
					    }
				    });
				    
				    //CDS일 경우 처리.
				    if ( tabId == "cdsPolicy"){
						$('#modalSrcProtocol').val(policyData.src_protocol);
						$('#modalDstProtocol').val(policyData.dst_protocol);
						$('#modalPolicyBindIp').val(policyData.proxy_ip);
						$('#modalPolicyBindPort').val(policyData.proxy_port);
						$('#modalPolicyProxyPort').val("");
						$("#modalSendProtocolLi").hide();
						$("#modalRecvProtocolLi").hide();
					}
				    
				    //상세정책 보기 열기
				    if (policyData.b_ip != "" || policyData.log_mask != 9 || policyData.proxy_port > 0
				    	|| $('input[name="proxyOptions"]:checked').length != 3){
						if ( policyData.proxy_port > 0 && tabId == "cdsPolicy"){
							//	no trigger
						}
						else{
							$("#modalDetailShowBtn").trigger('click');
						}	
					}
					
				},
				complete: function() {
					$(".modalWarnText").hide();
					$('#policyModal').modal('show');
				}
			});
		}
	});
	
	//삭제 버튼
	$(".delBtn").click(function(){
		var tabId = $("#tabId").val().replace("#", "");
		
		// 체크한 체크 박스 갯수
		var checkedLength = $(":input:checkbox[name=select"+tabId+"No]:checked").length;
		
		//필수 값 체크
		var selectChk = $(":input:checkbox[name=select"+tabId+"No]:checked").val();
		if(!selectChk){
			$(".modalWarnMsg").text("*" +msgs.TX170 + msgs.AL009);
			$(".modalWarnSubMsg").text("*"+msgs.DI071);
			$('#warnModal').modal('show');
		}
		
		else if(checkedLength === 1){
			$('#deleteModal .btn-default').removeAttr("onclick");
			$(".modalDelSubMsg").text(msgs.DI006);
			$('#deleteModal .btn-default').attr("onclick", "modalDeleteBtn()");
			$('#deleteModal').modal('show');
		}
		else{
			$(".modalDelSubMsg").text("*"+getMsg(msgs.DI074,[checkedLength]));
			$('#deleteModal .btn-default').attr("onclick", "modalDeleteBtn()");
			$('#deleteModal').modal('show');
		} 
	});
	
	// 복사 버튼
	$(".copyBtn").click(function() {
		
		// 현재 탭 상태
		var tabId = $("#tabId").val().replace("#", "");
		
		//필수 값 체크
		var selectChk = $(":input:checkbox[name=select"+tabId+"No]:checked").val();
		
		// 체크한 체크 박스 갯수
		var checkedLength = $(":input:checkbox[name=select"+tabId+"No]:checked").length;
		
		if(!selectChk){
			$(".modalWarnMsg").text("*" +msgs.TX170 + msgs.AL009);
			$(".modalWarnSubMsg").text("*"+msgs.DI076);
			$('#warnModal').modal('show');
		}
		
		$(":input:checkbox[name=select"+tabId+"No]:checked").each(function() {
			// 같은 행(tr) 안에서 name='is_copied' input을 찾아서 value 확인
    		var isCopiedVal = $(this).closest("tr").find("input[name='is_copied']").val();
   
			if(isCopiedVal === "1") {
				$(".modalWarnMsg").text("*" +msgs.DI080);
				$(".modalWarnSubMsg").text("*"+msgs.DI081);
				$('#warnModal').modal('show');
				return false;
			}
			else if(checkedLength === 1){
				$('#copyModal .btn-default').removeAttr("onclick");
				$(".modalCopySubMsg").text(msgs.DI078);
				$('#copyModal .btn-default').attr("onclick", "modalCopyBtn()");
				$('#copyModal').modal('show');
			}else{
				$(".modalCopySubMsg").text("*"+getMsg(msgs.DI079,[checkedLength]));
				$('#copyModal .btn-default').attr("onclick", "modalCopyBtn()");
				$('#copyModal').modal('show');
			}
    
		});
	
	});
	
	//사용여부 버튼
	$(".useYNBtn").click(function(){
		// 현재 탭 상태
		var tabId = $("#tabId").val().replace("#", "");
		
		//필수 값 체크
		var selectChk = $(":input:checkbox[name=select"+tabId+"No]:checked").val();
		
		// 체크한 체크 박스 갯수
		var checkedLength = $(":input:checkbox[name=select"+tabId+"No]:checked").length;
		
		if(!selectChk){
			$(".modalWarnMsg").text("*" +msgs.TX170 + msgs.AL009);
			$(".modalWarnSubMsg").text("*"+msgs.DI083);
			$('#warnModal').modal('show');
		}
		
		$(":input:checkbox[name=select"+tabId+"No]:checked").each(function() {
			// 같은 행(tr) 안에서 name='is_copied' input을 찾아서 value 확인
    		var isCopiedVal = $(this).closest("tr").find("input[name='is_copied']").val();
    	
    		if(isCopiedVal === "1") {
				$(".modalWarnMsg").text("*" +msgs.DI080);
				$(".modalWarnSubMsg").text("*"+msgs.DI082);
				$('#warnModal').modal('show');
				return false;
			}
			else if(checkedLength > 0){
				$(".modalUseYnSubMsg").text("*"+getMsg(msgs.DI086,[checkedLength]));
				$('#modalChangeEnabled').prop("checked", true);
				//$('#useYNModal .btn-default').attr("onclick", "modalUseYNCnBtn()");
				$('#useYNModal').modal('show');
			}else{
				$(".modalWarnMsg").text("*" +msgs.DI088);
				$(".modalWarnSubMsg").text("*"+msgs.DI087);
				$('#warnModal').modal('show');
				return false;
			}
		});
	});
	// 사용여부 변경 버튼
	$("#modalChangeEnableBtn").click(function(){
		var tabId = $("#tabId").val().replace("#", "");
		
		// 체크 박스 선택된 것들
		var checked = $(":input:checkbox[name=select" + tabId + "No]:checked"),
			enabled = $("#modalChangeEnabled").is(":checked");
			idxArr = [],
			msgArr =[];
		checked.each(function() {
			let idx = Number($(this).val());
			let name = $(this).closest("tr").children().eq(5).text().trim();	
			let msgVal = idx + ":"+ name;
			msgArr.push(msgVal);
			idxArr.push(idx);
		});
		
		let msg = msgs.TX170 + msgs.TX098 + msgs.TX230 + " : " + "[" + msgArr +"]";
	
		let dataObj = {
			tabId: tabId,
			idx: idxArr,
			enabled : Number(enabled),
			msg: msg
		};
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/policyUseYnModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e) {
				console.log("UseYn Modify err: " + e.responseText);
			},
			complete: function(jqXHR) {
				var responseJSON = jqXHR.responseJSON;
				if (!responseJSON) {
					// 수동 파싱(result값을 complete에서 불러오기위함.)
					responseJSON = JSON.parse(jqXHR.responseText);
				}
				var result = responseJSON.result;
				if (result === "success") {
					alert(msgs.TX098 + msgs.AL001);
					$("#syncTag").val("false");
					search();
				} else {
					alert(msgs.TX098 + msgs.AL002);
				}
			}
		});
	});
	
	//동기화 버튼
	$(".syncBtn").click(function(){
		$('#syncModal').modal('show');
   		$("#syncModal .btn-default").attr("id","modalSyncOkBtn");
	});
	
	//송/수신 권한 체크시 이벤트
	$("input[name='permission']").change(function(){
		var id = $(this).attr("id");
		var tabId = $("#tabId").val();
		var isChecked = $(this).is(":checked");
		if ( isChecked && tabId !="#cdsPolicy"){
			if ( id == "permissionSend"){
				$("#modalSendProtocolLi").css("display", "block");
			}
			else{
				$("#modalRecvProtocolLi").css("display", "block");
			}
		}
		else{
			if ( id == "permissionSend"){
				$("#modalSendProtocolLi").css("display", "none");
			}
			else{
				$("#modalRecvProtocolLi").css("display", "none");
			}
		}
	});
	
	//프로토콜 선택 시 반입 반출 리스트 조회
	$("#modalL7Protocol").change(function(){
		var id = $(this).attr("id");
		var l4Pprotocol = $("#modalL4Protocol option:selected").text()
			l7Protocol = $("#"+id+" option:selected").text();

		var dataObj = {
				protocol: l4Pprotocol+"_"+l7Protocol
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
				$("#modalPolicyFlowIn").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
				$("#modalPolicyFlowOut").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
				var protocolData = result.protocolVerList;
				$.each(protocolData, function(i){
					$("#modalPolicyFlowIn").append("<option value='"+protocolData[i].version_idx+"'>"+protocolData[i].version+"</option>");
					$("#modalPolicyFlowOut").append("<option value='"+protocolData[i].version_idx+"'>"+protocolData[i].version+"</option>");
				});
			}
		});
	});
	
	//상세 정책 보기 버튼
	$("#modalDetailShowBtn").click(function(){
		$(".modal-cdsPolicy-dialog").css({"width": "970px"});
		$(".modalDetailDiv").show();
		$(this).hide();
	});
	
	//상세 정책 닫기 버튼
	$("#modalDetailHideBtn").click(function(){
		$("#modalDetailShowBtn").show();
		$(".modal-cdsPolicy-dialog").css({"width": "545px"});
		$(".modalDetailDiv").hide();
	});
	
	//CDS 출발지 프로토콜 변경시
	$("#modalSrcProtocol").change(function(){
		var srcProtocol = $("#modalSrcProtocol option:selected").val();
		
		switch (srcProtocol) { //TCP, CDE
			case 2: case "2": //UDP
				$("#modalMultiCastIpLi").show();
				break;
			case 241: case "241": 
				valueArray = [241];
				typeArray = ["STUN UDP 서버"];
				$('#modalDstProtocol option[value="1"]').hide();
				$('#modalDstProtocol option[value="2"]').hide();
				$('#modalDstProtocol option[value="3"]').hide();
				$('#modalDstProtocol option[value="151"]').hide();
				$("#modalMultiCastIpLi").hide();
				break;
			default :
				$('#modalDstProtocol option').show();
				$('#modalDstProtocol option[value="241"]').hide();
				$("#modalMultiCastIpLi").hide();
				break;
		}
		$('#modalDstProtocol').val(srcProtocol);
	});
	//sIP 입력시 검색 창 닫기
	$("#modalPolicySrcIp").change(function(){
		if ( $('.modalIpDiv').is(':visible') ){
			$(".modal-cdsPolicy-dialog").css({"width": "545px"});
			$(".modalIpDiv").hide();
			$("#modalDetailShowBtn").show();
			$(".modal-footer").show();
		}
	});
	
	//접속 방향 변경시 출발지 IP 화면 안보이도록 수정
	$("#modalPolicyDirect").change(function(){
		if ( $('.modalIpDiv').is(':visible') ){
			$(".modal-cdsPolicy-dialog").css({"width": "545px"});
			$(".modalIpDiv").hide();
			$("#modalDetailShowBtn").show();
			$(".modal-footer").show();
		}
	});
	
	//출발지 IP 검색버튼 클릭시
	$("#modalSrcIpBtn").click(function(){
		var location = $("#modalPolicyDirect option:selected").val();

		if ( location == "" ){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI059);
			$(".modal-cdsPolicy-dialog").css({"width": "545px"});
			$("#modalDetailShowBtn").show();
			$(".modalIpDiv").hide();
			return;
		}
		else{
			$(".modalWarnText").hide();
			$('.modalDetailDiv').hide();
			$("#modalDetailShowBtn").hide();
		}
		
		var dataObj = {
				location: location
		}
		$.ajax({
			url: "/getSrcIpList",
			contentType: "application/json",
			type: "POST",
			data: JSON.stringify(dataObj),
			dataType: "json",
			error: function(e){
				console.log("search err : "+e.responseText);
			},
			success: function(result){
				var arr = result.getSrcIpList;
				var selected = $("#modalPolicySrcIp").val();
				if (!selected) {
				    selected = [];
				} else {
				    selected = selected.split(",");
				}
				$(".modal-cdsPolicy-dialog").css({"width": "850px"});
				$("#selectSrcTable > tbody").find("tr").remove();
				
				$.each(arr, function(i){
					var isChecked = selected.includes(arr[i].ip) ? "checked" : "";
					$("#selectSrcTable > tbody").append("<tr class='srcIpTr'>"+
														"<td>"+
														"<input type='checkbox' id='"+i+"' name='modalSrcIpData' "+
														"value='"+ arr[i].ip + "' " + isChecked + "/>"+"</td>"+
														 "<td>"+arr[i].label+"</td>"+
														 "<td>"+arr[i].ip+"</td>"+
														 "</tr>");
				});
				$(".modalIpDiv").show();
				$(".modal-footer").hide();
			}
		});
	});
	
	// IP 검색
	$("#searchSrcIpTable").on("keyup", function() {
	    var value = $(this).val().toLowerCase();
	    $("#selectSrcTable > tbody > tr").filter(function() {
	        $(this).toggle($(this).text().toLowerCase().indexOf(value) > -1);
	    });
	});
	
	// 선택 버튼 클릭시 이벤트
	$("#modalSrcSelectBtn").click(function() {
	    var checkboxes = document.querySelectorAll('input[name="myCheckbox"]:checked');
	    if ( checkboxes > 12 ){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI060);
			return;
		}
	    var selected = $('input[name="modalSrcIpData"]:checked');
	    values = selected.map(function() {
		    return $(this).val();
		}).get();
		$(".modal-cdsPolicy-dialog").css({"width": "545px"});
		$(".modalIpDiv").hide();
	    $("#modalPolicySrcIp").val(values.join(','));
	    $("#modalDetailShowBtn").show();
		$(".modal-footer").show();
	});
	
	//src ip 취소 버튼 추가
	$("#modalSrcCloseBtn").click(function(){
		$(".modal-cdsPolicy-dialog").css({"width": "545px"});
		$(".modalIpDiv").hide();
		$("#modalDetailShowBtn").show();
		$(".modal-footer").show();
	});+
	
	//목적지 포트 체크 박스
	$("#dstPortCheckbox").change(function(){
		var isChecked = $(this).prop("checked");
		if ( isChecked ){
			if ( $("#proxyPortCheckbox").prop("checked")){
				$("#modalPolicyDstport").val("");
				$("#modalPolicyDstport").prop("disabled", true);
			}else{
				$(".modalWarnText").show();
				$(".modalWarnText > span").text(msgs.DI061);
				$(this).prop("checked", false);
			}
		}
		else{
			$("#modalPolicyDstport").prop("disabled", false);
			$(".modalWarnText").hide();
		}
	});
	
	//내부 중계 포트 체크 박스
	$("#proxyPortCheckbox").change(function(){
		var isChecked = $(this).prop("checked");
		if ( isChecked ){
			$("#modalPolicyProxyPort").val("");
			$("#modalPolicyProxyPort").prop("disabled", true);
		}
		else{
			$("#dstPortCheckbox").prop("checked", false).trigger('change');
			$("#modalPolicyProxyPort").prop("disabled", false);
		}
	});
	//엑셀 다운로드
	$("#policyExcelBtn").click(function(){
		var form = document.getElementById(getFormId());
		if ($(form).find('input[name="exportTag"]').length === 0) {
			const newInput = $('<input>', {
				type: 'hidden',
				name: 'exportTag',
				value: true
			});
			$(form).append(newInput);
		}else{
			$('input[name="exportTag"]').val(true);
		}
		form.submit();
		return false;
	});
	
	//SNI 설정 시 목적지 정보 입력 불가 상태로 변경 // NA 버그로 임시 주석처리
	/*$("input[name='dstOptions'][value=1024]").change(function(){
		if ( $(this).prop('checked') ){
			$("#modalPolicyDstIp").val("");
			$("#modalPolicyDstIp").prop('disabled', true);
		}
		else{
			$("#modalPolicyDstIp").prop('disabled', false);
		}
	});*/
});


//동기화 확인 클릭
$(document).on('click', '#modalSyncOkBtn', function(e) {
	e.stopImmediatePropagation();
	var tabId = $("#tabId").val();
	var msg = msgs.MN011+msgs.TX011+msgs.TX054;
	$('#syncModal').modal('hide');
	$("#syncTag").val("true");
	var dataObj = {
			tabId : tabId,
			msg: msg,
			cmd : "policy"
	}
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policySyncCmd",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("policySync err : "+e.responseText);
			alert(msgs.TX011 + msgs.TX054 + msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert(msgs.TX011 + msgs.TX054 + msgs.AL001);
				search();
				
			} else {
				alert(msgs.TX011 + msgs.TX054 + msgs.AL002+ "Result >> "+result);
			}
		}
	});
});


function search() {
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
	if ($(form).find('input[name="exportTag"]').length !== 0) {
		$('input[name="exportTag"]').val(false);
	}
	var selectHideBtn = $("#selectHideBtn").val();
	if ($(form).find('input[name="selectHideBtn"]').length === 0) {
		const newInput = $('<input>', {
			type: 'hidden',
			name: 'selectHideBtn',
			value: selectHideBtn
		});
		$(form).append(newInput);
	}else{
		$('input[name="selectHideBtn"]').val(selectHideBtn);
	}
	if ($(form).find('input[name="exportTag"]').length !== 0) {
		$('input[name="exportTag"]').val(false);
	}
	form.submit();
	return false;
}

function goPage(page) {
	$("#page").val(page);
	search();
}

function cdsGoPage(page) {
	$("#cdsPage").val(page);
	search();
}
//정책 등록/수정 모달
function modalRegistBtn(){
	var tabId = $("#tabId").val(),
		idx = $("#modalPolicyIdx").val(),
		process = "na_proxy2",
		l4Protocol =$("#modalL4Protocol option:selected").val(),
		protocol =$("#modalL7Protocol option:selected").val(),
		proxy_options = getOptions("proxyOptions"),
		direct = $("#modalPolicyDirect option:selected").val(),
		enabled = ($("input:checkbox[name=modalPolicyEnabled]").is(":checked") == true) ? 1 : 0,
		label = $("#modalPolicyLabel").val(),
		permission = getOptions("permission"),
		//송/수신 미 체크시 2 : Block 설정
        flow_in = ($("#permissionReceive").is(":checked")?$("#modalPolicyFlowIn").val() : 2),
		flow_out = ($("#permissionSend").is(":checked")?$("#modalPolicyFlowOut").val() : 2),
		multicast_ip = $("#modalPolicyMulticastIp").val(),
		src_ip = $("#modalPolicySrcIp").val(),
		b_ip = $("#modalPolicyBindIp").val(),
		b_port = $("#modalPolicyBindPort").val(),
		src_options = getOptions("srcOptions"),
		src_protocol = $("#modalSrcProtocol").val(),
		proxy_ip = "",
		proxy_port = ($("#proxyPortCheckbox").prop("checked")? '0' :$("#modalPolicyProxyPort").val()),
		dst_protocol = $("#modalDstProtocol").val(),
		dst_ip = $("#modalPolicyDstIp").val(),
		dst_port = ($("#dstPortCheckbox").prop("checked")? '0' :$("#modalPolicyDstport").val()),
		dst_options = getOptions("dstOptions"),
		log_mask = getOptions("logOptions"),
		mode_text = (mode < 1) ? msgs.TX008 : msgs.TX009,
		direct_text = (direct == 2) ? "N > H" : "H > N",
		enabled_text = (enabled == 0) ? msgs.TX100 : msgs.TX099;
		
	//labeling이 켜져 있으면 kcdsHeader가 필수이다.
	var labeling = $("input[name='proxyOptions'][value='8']");
	var kcds = $("input[name='proxyOptions'][value='4']");
	if ( labeling.prop('checked') && !kcds.prop('checked') ){
		$(".modalProxyWarnText").show();
		$(".modalProxyWarnText > span").text(msgs.DI062);
		kcds.prop('checked', true);
		return;
	}
	
	//S-NAT IP, 출발지 포트 유지, SNI목적지의 경우 KCDS가 필수 이다.
	var sNat = $("input[name='dstOptions'][value='256']").prop('checked');
	var keepSrc = $("input[name='dstOptions'][value='512']").prop('checked');
	var sni = $("input[name='dstOptions'][value='1024']").prop('checked');
	var src_tls = $("input[name='srcOptions'][value='16']").prop('checked');
	var dst_tls = $("input[name='dstOptions'][value='16']").prop('checked');
	// SNAT, 출발지 포트 유지, SNI 설정시 KCDS 옵션 필수임
	if ( (sNat || keepSrc || sni) && !kcds.prop('checked')){
		$(".modalProxyWarnText").show();
		$(".modalProxyWarnText > span").text(msgs.DI065);
		kcds.prop('checked', true);
		return;
	}
	// SNI 설정시 TLS 필수임.
	if ( sni && (!dst_tls || !src_tls)){
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(msgs.DI102);
		$("input[name='srcOptions'][value='16']").prop('checked', true);
		$("input[name='dstOptions'][value='16']").prop('checked', true);
		return;
	}
	
	var msg = msgs.MN011+mode_text+" : " + msgs.TX071 + "=" +direct_text+", "+ msgs.TX098 + " = "+enabled_text
			  +", " +msgs.TX213+ " = "+label+", "+ msgs.TX214 +" = "+flow_in+", "+ msgs.TX215+ " = "+flow_out+", "+ msgs.TX077+ " = "+src_ip+", " + msgs.TX216 + "= "+b_ip+", "+msgs.TX217 +" = "+b_port
			  +", " + msgs.TX218 + " = "+proxy_port+", "+ msgs.TX079 +" = "+dst_ip+", "+msgs.TX080+" = "+dst_port;
	var dataObj = {
			tabId : tabId,
			idx: Number(idx),
			connection_dir: Number(direct),
			enabled: Number(enabled),
			label: label,
			process: process,
			protocol: protocol,
			permission : Number(permission),
			cds_protocol: Number(l4Protocol),
			flow_in: Number(flow_in),
			flow_out: Number(flow_out),
			multicast_ip : multicast_ip,
			src_ip: src_ip,
			b_ip: b_ip,
			b_port: b_port,
			src_options : Number(src_options),
			proxy_ip:proxy_ip,
			proxy_port:proxy_port,
			dst_ip: dst_ip,
			dst_port: Number(dst_port),
			dst_options : Number(dst_options),
			proxy_options : Number(proxy_options),
			src_protocol : Number(src_protocol),
			dst_protocol : Number(dst_protocol),
			log_mask: Number(log_mask),
			msg: msg
	}
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : direct, min:1, max:32, text:msgs.TX071 },
		{ key : "TEXT02_PATTERN", value : label, min:1, max:25, text:msgs.TX213 },
		{ key : "IPTEXT_PATTERN", value : src_ip, min:1, max:511, text:msgs.TX077 },
		{ key : "TEXT02_PATTERN", value : label, min:1, max:32, text:msgs.TX213 },
		{ key : "IPV46_RANGE_PATTERN", value : src_ip, min:1, max:511, text:msgs.TX077 },
		{ key : "IPTEXT_PATTERN", value : b_ip, min:1, max:256, required:false, text:msgs.TX216},
		{ key : "PROXYPORT_PATTERN", value : b_port, min:1, max:32, text:msgs.TX217 },
		{ key : "PROXYPORT_PATTERN", value : b_port, min:1, max:32, text:msgs.TX078 },
		//{ key : "BINDIPSP_PATTERN", value : proxy_ip, min:1, max:32, required:false, text:"Proxy IP" },
		{ key : "NUM_0_65535", value : proxy_port, min:1, max:32, required:false, text:msgs.TX183+msgs.TX217},
		{ key : "NUM_0_65535", value : dst_port, min:1, max:32, text:msgs.TX080 },
	 ];

	if ( tabId != "#cdsPolicy"){
		objArr.push({ key : "TEXT02_PATTERN", value : protocol, min:1, max:32, text:msgs.TX107 });
		objArr.push({ key : "NUM", value : flow_out, min:1, max:32, text:msgs.TX095+msgs.TX121 });
		objArr.push({ key : "NUM", value : flow_in, min:1, max:32, text:msgs.TX094+msgs.TX121});
	}
	else{
		objArr.push({ key : "TEXT02_PATTERN", value : src_protocol, min:1, max:32, text:msgs.TX084 });
		objArr.push({ key : "TEXT02_PATTERN", value : dst_protocol, min:1, max:32, text:msgs.TX086 });
	}
	
	if ( !sni ){
		objArr.push({ key : "IPV46DOMAINDST_PATTERN", value : dst_ip, min:1, max:256, text:msgs.TX079 });
	}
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
    
    // 변경 여부 체크
    if (mode === 1 && originalPolicyData) {
		// 수정 프로세스 직전 칸에 적혀있는거 체크
	    var currentData = {
	        idx: Number(idx),
	        connection_dir: Number(direct),
	        enabled: Number(enabled),
	        label: label,
	        protocol: protocol,
			flow_in: Number(flow_in),
			flow_out: Number(flow_out),
			multicast_ip : multicast_ip,
			src_ip: src_ip,
			b_ip: b_ip,
			b_port: b_port,
			proxy_ip:proxy_ip,
			proxy_port:proxy_port,
			dst_ip: dst_ip,
			dst_port: Number(dst_port),
	        src_options : Number(src_options),
			dst_options : Number(dst_options),
			proxy_options : Number(proxy_options),
			log_mask: Number(log_mask)
    	};
    	
        let changed = false;
        for (let key in currentData) {
            if (String(currentData[key]) !== String(originalPolicyData[key] ?? "")) {
                changed = true;
                break;
            }
        }
        if (!changed) {
        	$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI094);
            return; // 수정 요청 중단
        }
    }
    
    
    // 출발지 ip, 중계port, 방향, 중계ip 완전 동일 여부 체크 
    $.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/checkPolicyInfo",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("checkPolicyInfo err : "+e.responseText);
			alert(msgs.TX240+msgs.AL002)
		},success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    var msg = myJObject.msg;
		    console.log(result);
			if (result === "fail") {
				if (msg === "proxy_port"){
					$("#modalDetailShowBtn").trigger('click');
					$("#proxyPortCheckbox").trigger('click');
					$(".modalWarnText").show();
					$(".modalWarnText > span").text(getMsg(msgs.LO009, [msgs.TX171+" "+msgs.TX174])+"\n"
					                                +getMsg(msgs.LO007, [msgs.TX183+" "+msgs.TX171+" "+msgs.TX174]));
				}
				else{
					$(".modalWarnText").show();
					$(".modalWarnText > span").text(msgs.DI095);
            	}
            	return; // 요청 중단
            }
            else{
				$.ajax({
					contentType: "application/json; charset=utf-8",
					url: "/policyRegist",
					type: "POST",
					cache: false,
					dataType: "json",
					data: JSON.stringify(dataObj),
					error: function(e){
						console.log("regist err : "+e.responseText);
						alert(mode_text+msgs.AL002)
					},
					success: function(responseData) {
						var myJObject = eval(responseData);
					    var result = myJObject.result;
					    
					   	if(result == "success"){
					   		alert(mode_text+msgs.AL001);
					   		$("#policyModal").modal('hide');
					   		$("#syncTag").val(false);
					   		search();
					   		
					   	} else {
					   		alert(mode_text+msgs.AL002);
					   	}
					}
				});
			}
		}
	});
}

//삭제 모달
function modalDeleteBtn() {
	var tabId = $("#tabId").val().replace("#", "");
	
	// 체크 박스 선택된 것들
	var checked = $(":input:checkbox[name=select" + tabId + "No]:checked"),
		idxArr = [],
		msgArr =[];

	checked.each(function(index) {
		let idx = Number($(this).val());
		let name = $(this).closest("tr").children().eq(5).text().trim();	
		let msgVal = idx + ":"+ name;
		
		msgArr.push(msgVal);
		
		idxArr.push(idx);
	});

	let msg = msgs.TX170 + msgs.TX010 + " : " + "[" + msgArr +"]";

	let dataObj = {
		tabId: tabId,
		idx: idxArr,
		msg: msg
	};	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policyDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e) {
			console.log("delete err: " + e.responseText);
		},
		complete: function(jqXHR, textStatus) {
			var responseJSON = jqXHR.responseJSON;
			if (!responseJSON) {
				// 수동 파싱(result값을 complete에서 불러오기위함.)
				responseJSON = JSON.parse(jqXHR.responseText);
			}
	
			var result = responseJSON.result;
			if (result === "success") {
				alert(msgs.TX010 + msgs.AL001);
				$("#syncTag").val("false");
				search();
			} else {
				alert(msgs.TX010 + msgs.AL002);
			}
		}
	});
}

function modalCopyBtn(){
	var tabId = $("#tabId").val().replace("#", "");
	
	// 체크 박스 선택된 것들
	var checked = $(":input:checkbox[name=select" + tabId + "No]:checked"),
		idxArr = [],
		msgArr =[];
		
	checked.each(function(index) {
		let idx = Number($(this).val()), 
		name = $(this).closest("tr").children().eq(5).text().trim(),
		msgVal = idx + ":"+ name;
		
		msgArr.push(msgVal);
		
		idxArr.push(idx);
	});
	
	let msg = msgs.TX170 + msgs.TX229 + " : " + "[" + msgArr +"]";

	let dataObj = {
		tabId: tabId,
		idx: idxArr,
		msg: msg
	};
	
	$('#copyModal').modal('hide');
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policyCopy",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e) {
			console.log("coppy err: " + e.responseText);
		},
		complete: function(jqXHR, textStatus) {
			var responseJSON = jqXHR.responseJSON;
			if (!responseJSON) {
				// 수동 파싱(result값을 complete에서 불러오기위함.)
				responseJSON = JSON.parse(jqXHR.responseText);
			}
	
			var result = responseJSON.result;
			if (result === "success") {
				alert(msgs.TX229 + msgs.AL001);
				$("#syncTag").val("false");
				search();
			} else {
				alert(msgs.TX229 + msgs.AL002);
			}
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	var tabId = $("#tabId").val();
	$("#modalPolicyIdx").val("");
	$(".modal-title").text("정책 등록");
	$("#modalRegistBtn").text("등록");
	$("#modalPolicyDirect").val("");
	$('#modalPolicyLabel').val("");
	$('#modalPolicyEnabled').prop("checked", true); 
	$("input[name='permission']").prop("checked", true); 
	$('#modalL4Protocol').val("");
	$('#modalL7Protocol').val("");
	
	if ( tabId == "#cdsPolicy"){
		$('#modalRecvProtocolLi').hide();
		$('#modalSendProtocolLi').hide();
		$('#modalPolicyProtocolDiv').hide();
		$('#modalSrcProtocolLi').show();
		$('#modalSrcProtocol').val("");
		$('#modalDstProtocolLi').show();
		$('#modalDstProtocol').val("");
		$('#naProxyPortLi').hide();
	}
	else{
		$('#modalPolicyProtocolDiv').show();
		$('#modalRecvProtocolLi').show();
		$('#modalPolicyFlowIn').val("");
		$('#modalSendProtocolLi').show();
		$('#modalPolicyFlowOut').val("");
		$('#modalSrcProtocolLi').hide();
		$('#modalDstProtocolLi').hide();
		$('#naProxyPortLi').show();
	}
	$(".modalIpDiv").hide();
	$('#modalPolicyMulticastIp').val("");
	$("#modalMultiCastIpLi").hide();
	$('#modalPolicySrcIp').val("");
	$('#modalPolicyBindIp').val("");
	$('#modalPolicyBindPort').val("");
	$("input[name='srcOptions']").prop("checked", false); 
	$('#modalPolicyProxyPort').val("");
	$('#modalPolicyDstIp').val("");
	$("#modalPolicyDstIp").prop('disabled', false);
	$('#modalPolicyDstport').val("");
	$("input[name='dstOptions']").prop("checked", false);
	$("#proxyPortCheckbox").prop("checked", true);
	$("#modalPolicyProxyPort").prop("disabled", true);
	$("#dstPortCheckbox").prop("checked", true);
	$("#modalPolicyDstport").prop("disabled", true);
	$("input[name='logOptions']").prop("checked", false);
	$("input[name='logOptions'][value='1']").prop("checked", true); //INFO LOG check
	$("input[name='logOptions'][value='8']").prop("checked", true); //ERROR LOG check
	$("input[name='proxyOptions']").prop("checked", true);
	$(".modal-footer").show();
	$("#modalDetailHideBtn").trigger('click');
	$(".modalWarnText").hide();
	$(".modalWarnText > span").text("");
}

//get bitMask data
function getOptions( name ){
	var data = 0;
	$("input[name='"+name+"']:checked").each(function() {
        data +=Number($(this).val());
    });
    return data;
}

function getFormId(){
	var activeTab = $("#tabId").val(), retStr="commonPolicyForm";
	if(activeTab=="#cdsPolicy"){
		retStr = "cdsPolicyForm";
	} 
	else if (activeTab=="#naPolicy"){
		retStr = "naPolicyForm";
	}
	return retStr;
}