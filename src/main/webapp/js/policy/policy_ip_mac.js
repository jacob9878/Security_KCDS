//0: 등록, 1: 수정
var mode = 0;

$(document).ready(function (){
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
		if(tabId=="#commonIpMac"){
			$("#naIpMac").removeClass("show active in");
			$("#naIpMac").hide();
			$("#cdsIpMac").removeClass("show active in");
			$("#cdsIpMac").hide();
		} 
		else if (tabId=="#naIpMac"){
			$("#commonIpMac").removeClass("show active in");
			$("#commonIpMac").hide();
			$("#cdsIpMac").removeClass("show active in");
			$("#cdsIpMac").hide();
		}else {
			$("#commonIpMac").removeClass("show active in");
			$("#commonIpMac").hide();
			$("#naIpMac").removeClass("show active in");
			$("#naIpMac").hide();
		}
		
		$(tabId).addClass("show active in");
		$(tabId).show();
		$("input[name='ipMacTabId']").val(tabId);
	});
	
	//리스트 색상 초기화
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	var tabIds = $("#tabId").val().replace("#","");
	$("#tab"+tabIds).click();
	
	$(".page_box, .tableDiv .form-control").change(function(){
		search();
	});
	
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
});
//tr 선택
$(document).on("click", "#selectIpMacTable tbody tr", function(e) {
    const radio = $(this).find("input[type='radio']");
    if (radio.length) {
        radio.prop("checked", true);
    }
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
	
	// IP 검색
	$("#searchIpMacTable").on("keyup", function() {
	    var value = $(this).val().toLowerCase();
        $('#selectIpMacTable tbody tr').filter(function() {
            $(this).toggle($(this).text().toLowerCase().indexOf(value) > -1)
        });
	});
	
	//도메인 변경시 화면에서 사라짐
	$("#modalIpMacDomain").change(function(){
		$(".modal-ipmac-dialog").css({"width": "500px"});
		$(".modalIpmacDiv").hide();
		$(".modal-footer").show();
	});
	
	//arp정보 불러오기
	$("#modalIpMacMacBtn").click(function(){
		//도메인 필수 값
		var location = $("#modalIpMacDomain option:selected").val();
		if(!location){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.TX038+msgs.DI019);
			
			$(".modal-ipmac-dialog").css({"width": "500px"});
			$(".modalIpmacDiv").hide();
		} else {
			var dataObj = {
				location: location
			}
			
			//ipmac 리스트
			$.ajax({
				url: "/netneighList",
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
				complete: function() {
					$(".modalWarnText").hide();
					$(".modalWarnText > span").text("");
					$(".modal-ipmac-dialog").css({"width": "804px"});
					$(".modalIpmacDiv").show();
					$(".modal-footer").hide();
				}
			});
		}
	});
	
	//list ip mac 
	$("#modalIpMacSelectBtn").click(function(){
		var idx = $(":input:radio[name='selectIpmacNetListIdx']:checked"),
			ip = idx.parent().parent().children().eq(1).text(),
			mac = idx.parent().parent().children().eq(2).text();
		
		$('#modalIpMacIp').val(ip);
		$('#modalIpMacMac').val(mac);
		
		$(".modalIpmacDiv").hide();
		$(".modal-ipmac-dialog").css({"width": "500px"});
		$(".modal-footer").show();
	});
	
	// cancle ip mac
	$("#modalIpMacCancleBtn").click(function(){	
		$(".modalIpmacDiv").hide();
		$(".modal-ipmac-dialog").css({"width": "500px"});
		$(".modal-footer").show();
	});
	
	
	//등록 버튼
	$(".registBtn").click(function(){
		modalClear();
		$('#policyIpMacModal').modal('show');
		// 🚀 모달이 열린 후 드래그 가능하게 적용
   		$(".modal-dialog").draggable();
		
	});

	//수정 버튼
	$(".modifybtn").click(function(){
		var idx = $(":input:radio[name="+getIdxId()+"]:checked").val(),
		    tabId = $("#tabId").val();
		var dataObj = {
				idx: Number(idx),
				tabId : tabId
		}
		
		if(!idx){
			$(".modalWarnMsg").text(msgs.TX009+msgs.DI007);
			$(".modalWarnSubMsg").text("* "+ msgs.TX009+" " +msgs.DI008);
			$('#warnModal').modal('show');
			// 🚀 모달이 열린 후 드래그 가능하게 적용
   			$(".modal-dialog2").draggable();
		} else {
			modalClear();
			$.ajax({
				url: "/policyIpMacModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("policyIpModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					var vo = data.IpmacVO[0];
					$(".modal-title").text(msgs.MN016+" "+msgs.TX009);
					$("#modalRegistBtn").text(msgs.TX009);
					$('#modalIpMacDomain').val(vo.location).prop("selected", true);
					$('#modalIpMacIp').val(vo.ip);
					$('#modalIpMacMac').val(vo.mac);
					$('#modalIpMacLabel').val(vo.label);
					
					if(vo.enabled != 0) {
						$('#modalIpMacUse').prop("checked", true);
					} else {
						$('#modalIpMacUse').prop("checked", false);
					}
					
					$('#modalIpMacIdx').val(vo.idx);
				},
				complete: function() {
					$(".modalWarnText").hide();
					$('#policyIpMacModal').modal('show');
					// 🚀 모달이 열린 후 드래그 가능하게 적용
   					$(".modal-dialog").draggable();
				}
			});
		}
	});

	//삭제 버튼
	$(".delBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name="+getIdxId()+"]:checked").val();
		if(!selectChk){
			$(".modalWarnMsg").text("* "+msgs.TX010+msgs.DI007);
			$(".modalWarnSubMsg").text("* "+msgs.TX010+msgs.DI008);
			$('#warnModal').modal('show');
			// 🚀 모달이 열린 후 드래그 가능하게 적용
   			$(".modal-dialog2").draggable();
		} else {
			$('#deleteModal').modal('show');
			// 🚀 모달이 열린 후 드래그 가능하게 적용
   			$(".modal-dialog2").draggable();
			$("#deleteModal .btn-default").attr("id", "delIpMacBtn");
		}
	});
	
	//등록/수정 모달
	$("#modalRegistBtn").click(function(){
		var idx = $("#modalIpMacIdx").val(), 
			location = $("#modalIpMacDomain option:selected").val(),
			enabled = ($("input:checkbox[name=modalIpMacUse]").is(":checked") == true) ? 1 : 0,
			ip = $("#modalIpMacIp").val(),
			mac = $("#modalIpMacMac").val(),
			label = $("#modalIpMacLabel").val(),
			tabId = $("#tabId").val(),
			mode_text = (mode < 1) ? msgs.TX008 : msgs.TX009,
			loc_text = $("#modalIpMacDomain option:selected").text(),
			useyn_text = (enabled == 0) ? msgs.TX100 : msgs.TX099,
			msg = msgs.MN016+" /"+tabId+" ["+mode_text+" : "+msgs.TX038+" : "+loc_text+", "+msgs.TX098+" : "+useyn_text+", "
				  +msgs.TX034+" : "+ip+", "+msgs.TX091+" : "+mac+", "+msgs.TX101+" : "+label;
		
		var dataObj = {
				idx: Number(idx),
				location: Number(location),
				enabled: Number(enabled),
				ip: ip,
				mac:mac,
				label:label,
				tabId : tabId,
				msg: msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "NUM", value : location, min:1, max:2, text:msgs.TX038 },
			{ key : "IPVSP6_PATTERN", value : ip, min:7, max:64, text:msgs.TX034 },
			{ key : "MAC_PATTERN", value : mac, required:false, min:17, max:32, text:msgs.TX091 },
			{ key : "TEXT_PATTERN", value : label, required:false, min:1, max:32, text:msgs.TX101 }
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
		
		//등록
		if(mode < 1) {
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/policyIpMacRegist",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("regist err : "+e.responseText);
					alert(msgs.TX008+msgs.AL002);
				},
				success: function(responseData) {
					var myJObject = eval(responseData);
				    var result = myJObject.result;
				    
				   	if(result == "success"){
				   		alert(msgs.TX008+msgs.AL001);
				   		$("#syncTag").val("false");
				   		search();
				   	} else {
				   		alert(msgs.TX008+msgs.AL002);
				   	}
				}
			});
		} else { //수정
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/policyIpMacModify",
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
				   		$("#syncTag").val("false");
				   		search();
				   	} else {
				   		alert(msgs.TX009+msgs.AL002);
				   	}
				}
			});
		}
	});
	
	//동기화 버튼
	$("#policySynctBtn").click(function(){
		$("#syncModal").modal('show');
		// 🚀 모달이 열린 후 드래그 가능하게 적용
   		$(".modal-dialog2").draggable();
   		$("#syncModal .btn-default").attr("id", "modalSyncOkBtn");
	});
	
});

//삭제 확인 버튼 클릭 시
$(document).on('click', '#delIpMacBtn', function(e) {
	e.stopImmediatePropagation();
	var idx = $(":input:radio[name="+getIdxId()+"]:checked").val(),
		ip = $(":input:radio[name="+getIdxId()+"]:checked").parent().parent().children().eq(4).text(),
		mac = $(":input:radio[name="+getIdxId()+"]:checked").parent().parent().children().eq(5).text(),
		tabId = $("#tabId").val(),
		msg = msgs.MN016+" /"+tabId+" ["+msgs.TX034+":"+ip+"]";
	
		var dataObj = {
				idx: Number(idx),
				mac : mac,
				tabId : tabId,
				msg: msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/policyIpMacDelete",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("delete err : "+e.responseText);
				alert(msgs.TX010+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(msgs.TX010+msgs.AL001);
				   	$("#syncTag").val("false");
			   		search();
			   	} else {
			   		alert(msgs.TX010+msgs.AL002);
			   	}
			}
		});
});


//동기화 확인 클릭
$(document).on('click', '#modalSyncOkBtn', function(e) {
	e.stopImmediatePropagation();
	$("#syncModal").modal('hide');
	var tabId = $("#tabId").val();
	$("#syncTag").val(true);
	var msg = msgs.MN016+" "+msgs.TX011+msgs.TX054+"/"+tabId;
	var dataObj = {
			tabId : tabId,
			msg: msg
	}
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policIpMacSync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("policySync err : "+e.responseText);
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
	var syncTag = $("#syncTag").val();
	if ($(form).find('input[name="syncTag"]').length === 0) {
		const newInput = $('<input>', {
			type: 'hidden',
			name: 'syncTag',
			value: syncTag
		});
		$(form).append(newInput);
	}
	else{
		$('input[name="syncTag"]').val(syncTag);
	}
	form.submit();
	return false;
}

function goPage(page) {
	$("#page").val(page);
	$("#naPage").val(page);
	$("#ipmacPage").val(page);
	search();
}

function doExcel() {
	var form = document.getElementById(getFormId());
	form.action = "/policyIpExcel";
	form.submit();
	return false;
}
//모달 초기화
function modalClear(){
	mode = 0;
	$(".modal-title").text(msgs.MN016+msgs.TX008);
	$("#modalRegistBtn").text(msgs.TX008);
	$(".modalIpMacDiv").css("display","none");
	$(".modal-ipmac-dialog").css({"width": "500px"});
	$(".modalIpmacDiv").hide();
	$(".modal-footer").show();
	
	$('#modalIpMacDomain').val("");
	$('#modalIpMacIp').val("");
	$('#modalIpMacMac').val("");
	$('#modalIpMacUse').prop("checked", true);
	$('#modalIpMacLabel').val("");
	$('#modalIpMacIdx').val("");
}

function getFormId(){
	var activeTab = $("#tabId").val(), retStr="commonIpMacForm";
	if(activeTab=="#cdsIpMac"){
		retStr = "cdsIpMacForm";
	} 
	else if (activeTab=="#naIpMac"){
		retStr = "naIpMacForm";
	}
	
	return retStr;
}

function getIdxId(){
	var activeTab = $("#tabId").val(), retStr="selectCoomonIdx";
	if(activeTab=="#cdsIpMac"){
		retStr = "selectCdsIdx";
	} 
	else if (activeTab=="#naIpMac"){
		retStr = "selectNaIdx";
	}
	return retStr;
}