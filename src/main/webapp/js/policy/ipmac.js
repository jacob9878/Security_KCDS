$(document).ready(function (){
	var ipmacTabName = "#cdsipmac";
	var mTab = $(".nav.menu-tab > .nav-item");
	
	if($("#ipmacTab").val()==ipmacTabName){
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		
		$(mTab.eq(2)).addClass("active");
		$(mTab.eq(2)).children().addClass("active");
		
		$("#cdspolicy").removeClass("show active in");
		$("#cdspolicy").hide();
		$("#cdsproxy").removeClass("show active in");
		$("#cdsproxy").hide();
		
		$(ipmacTabName).addClass("show active in");
		$(ipmacTabName).show();
		$('#tabId').val(ipmacTabName);
	} 
});

$(function() {
	$("#ipmacPageNumList").change(function(){
		var ipmacPage = $("#ipmacPage").val();
		var ipmacListCount = $("#ipmacPageNumList option:selected").val();
		var selectTab = $('#tabId').val();
		
		var form = document.getElementById("ipmacForm");
		
		document.getElementById("ipmacPage").value = ipmacPage;
		document.getElementById("ipmacTab").value = selectTab;
		
		form.submit();
	});
	
	//등록 버튼
	$("#ipmacRegistBtn").click(function(){
		modalClear();
		
		$(".modal-title").text("IP·MAC 등록");
		$("#ipmacModal #modalRegistBtn").text("등록");
		$('#ipmacModal').modal('show');
	});

	//수정 버튼
	$("#ipmacModifyBtn").click(function(){
		var ipmacIdx = $(":input:radio[name=selectIpmacIdx]:checked").val();
		
		var dataObj = {
				idx: Number(ipmacIdx)
		}
		
		if(!ipmacIdx){
			$(".modalWarnSubMsg").text("* IP·MAC 수정 시 IP·MAC이 선택되어야 합니다.");
			
			$('#cdsPolicyWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/ipmacModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("ipmacModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					
					$(".modal-title").text("IP·MAC 수정");
					$("#ipmacModal #modalRegistBtn").text("수정");
					
					$('#modalIpmacLocation').val(data[0].location).prop("selected", true);
					
					if(data[0].enabled != 0) {
						$('#modalIpmacUse').prop("checked", true);
					} else {
						$('#modalIpmacUse').prop("checked", false);
					}
					
					$('#modalIpmacLabel').val(data[0].label);
					$('#modalIpmacIp').val(data[0].ip);
					$('#modalIpmacMac').val(data[0].mac);
					
					$('#modalIpmacIdx').val(data[0].idx);
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$('#ipmacModal').modal('show');
				}
			});
		}
	});

	//삭제 버튼
	$("#ipmacDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectIpmacIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* IP·MAC 삭제 시 IP·MAC이 선택되어야 합니다.");
			
			$('#cdsPolicyWarnModal').modal('show');
		} else {
			$('#cdsPolicyDelModal').modal('show');
		}
	});
	
	//키 검색 버튼
	$("#modalMenuSearchBtn").click(function(){
		//도메인 필수 값
		var location = $("#modalIpmacLocation option:selected").val();
		
		if(!location){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("도메인을 선택하세요.");
			
			$(".modal-svrPolicy-dialog").css({"width": "500px"});
			$(".modalIpmacDiv").hide();
		} else {
			var dataObj = {
				location: location
			}
			
			//ipmac 리스트
			$.ajax({
				url: "/ipmacNetList",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("ipmacNetList err : "+e.responseText);
				},
				success: function(data){
					var netListData = data.netList;
					
					$(".modalIpmacTable > tbody").find("tr").remove();
					
					$.each(netListData, function(i){
						$(".modalIpmacTable > tbody").append("<tr><td><input type=radio id='selectIpmacNetListIdx' name='selectIpmacNetListIdx' value='"+i+"'/></td><td>"+netListData[i].ip+"</td><td>"+netListData[i].mac+"</td></tr>");
					});
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$(".modalWarnText > span").text("");
					
					$(".modal-svrPolicy-dialog").css({"width": "804px"});
					$(".modalIpmacDiv").show();
				}
			});
		}
	});
	
	//동기화 버튼
	$("#cdsPolicySynctBtn").click(function(){
		$('#cdsPolicySyncModal').modal('show');
	});
	
	// 도메인 변경시 IP MAC 검색 리스트 숨김 처리
	$("#modalIpMacDomain").click(function(){
		$(".modal-svrPolicy-dialog").css({"width": "500px"});
		$(".modalIpmacDiv").hide();
	});
});

function ipmacSearch() {
	var form = document.getElementById("ipmacForm");
	var selectTab = $('#tabId').val();
		
	document.getElementById("ipmacTab").value = selectTab;

	form.submit();

	return false;
}

function ipmacGoPage(page) {
	var form = document.getElementById("ipmacForm");
	var selectTab = $('#tabId').val();
		
	document.getElementById("ipmacPage").value = page;
	document.getElementById("ipmacTab").value = selectTab;
	
	form.submit();
}

//등록/수정 모달
function ipmacModalRegistBtn(){
	var idx = $("#modalIpmacIdx").val(), 
		location = $("#modalIpmacLocation option:selected").val(),
		enabled = ($("input:checkbox[name=modalIpmacUse]").is(":checked") == true) ? 1 : 0,
		label = $("#modalIpmacLabel").val(),
		ip = $("#modalIpmacIp").val(),
		mac = $("#modalIpmacMac").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		useyn_text = (enabled == 0) ? "미사용" : "사용",
		direct_text = (location == 2) ? "N" : "H",
		msg = "범용보안통제서버 IP·MAC  "+mode_text+" : 도메인 = "+direct_text+", 사용여부 = "+useyn_text+", IP = "+ip+", MAC = "+mac;
	
	var dataObj = {
			idx: Number(idx),
			location: Number(location),
			enabled: Number(enabled),
			label: label,
			ip: ip,
			mac: mac,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : location, min:1, max:2, text:"도메인" },
		{ key : "TEXT", value : label, required:false, min:0, max:63, text:"이름" },
		{ key : "IPV46_PATTERN", value : ip, min:7, max:45, text:"IP" },
		{ key : "MAC_PATTERN", value : mac, min:7, max:17, text:"MAC" }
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
			url: "/ipmacRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert("등록에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("등록에 성공하였습니다.");
			   		ipmacSearch();
			   		//window.location.reload();
			   		//var selectTab = $('#tabId').val();
					//document.getElementById("ipmacTab").value = selectTab;
			   	} else {
			   		alert("등록에 실패하였습니다.");
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/ipmacModify",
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
			   		//window.location.reload();
			   		ipmacSearch();
			   	} else {
			   		alert("수정에 실패하였습니다.");
			   	}
			}
		});
	}
}

//NetList 선택
function modalIpmacSelectBtn(){
	var idx = $(":input:radio[name=selectIpmacNetListIdx]:checked")
		ip = idx.parent().parent().children().eq(1).text(),
		mac = idx.parent().parent().children().eq(2).text();
	
	$('#modalIpmacIp').val(ip);
	$('#modalIpmacMac').val(mac);
	
	$(".modalIpmacDiv").hide();
	$(".modal-svrPolicy-dialog").css({"width": "500px"});
}