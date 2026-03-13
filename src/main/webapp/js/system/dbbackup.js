//0: 등록, 1: 수정
var mode = 0;

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$("#pageNumList").change(function(){
		search();
	});
	
	$(".colorTd").parent().css("background-color", "#E7E2DD");
	
	//db 백업 버튼
	$("#DbBackupBtn").unbind("click").bind("click",function(){
		modalClear();
	
		$('#modalDbBackupMsg').val(msgs.TX271);
		$('#dbBackupPswdModal').modal('show');
	});
	
	//Password Fail Count 초기화 
	$("#DbBackupRestoreBtn").click(function(){
		$('#DbBackupRestoreModal').modal('show');
	});
	
	// db 백업 다음 버튼
	$("#dbBackupNextBtn").click(function(){
		var serverType = $('input:checkbox[name="selectServerType"]:checked');
		if (serverType.length < 1) {
	        alert(msgs.TX267+msgs.AL009);
	        return;
	    }

		// 비밀번호 유효성 검사
		var pswd = $("#dbBackupPswdChk").val();
		var pswdLen = $("#modalPswdLen").val();
		var objArr = [
			{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002}
		];
		var retObj = nullChk(objArr);
		if (!retObj.ret) {
			$("#dataInput .modalWarnText").show();
			$("#dataInput .modalWarnText > span").text(retObj.msg);
			return;
		}
		$("#dataInput .modalWarnText").hide();

		$("#naTableListUl").hide();
		$("#cdsTableListUl").hide();
		
	    if ( $("#selectCheckNa").is(":checked") ){
			if ( serverType.length == 1 ){
				$("#naTableListUl li:nth-child(2)").removeClass("modalKeyLiDiv");
				$("#naTableListUl li:nth-child(2)").addClass("modalKeyLiFullDiv");
				$("#naTableList tr").removeClass("modalListSubTitle");
				$("#naTableList tr").addClass("modalListSubFullTitle");
			}
			else{
				$("#naTableListUl li:nth-child(2)").removeClass("modalKeyLiFullDiv");
				$("#naTableListUl li:nth-child(2)").addClass("modalKeyLiDiv");
				$("#naTableList tr").removeClass("modalListSubFullTitle");
				$("#naTableList tr").addClass("modalListSubTitle");
			}
			getTableLists("naTableList",$("#selectCheckNa").val());
			//ajax 호출 function 호출
			$("#naTableListUl").show();
		}
		if ( $("#selectCheckCds").is(":checked") ){
			if ( serverType.length == 1 ){
				$("#cdsTableListUl li:nth-child(2)").removeClass("modalKeyLiDiv");
				$("#cdsTableListUl li:nth-child(2)").addClass("modalKeyLiFullDiv");
				$("#cdsTableList tr").removeClass("modalListSubTitle");
				$("#cdsTableList tr").addClass("modalListSubFullTitle");
			}
			else{
				$("#cdsTableListUl li:nth-child(2)").removeClass("modalKeyLiFullDiv");
				$("#cdsTableListUl li:nth-child(2)").addClass("modalKeyLiDiv");
				$("#cdsTableList tr").removeClass("modalListSubFullTitle");
				$("#cdsTableList tr").addClass("modalListSubTitle");
			}
			getTableLists("cdsTableList",$("#selectCheckCds").val());
			//ajax 호출 function 호출
			$("#cdsTableListUl").show();
		}
		$("#dbBackupNextBtn").hide();
		$("#dataInput").hide();
		$("#dbBackupBackBtn").show();
		$("#dbBackupBtn").show();
		$("#tableLists").show();
	});
	
	// db 백업 이전 버튼
	$("#dbBackupBackBtn").click(function(){
		$("#dbBackupNextBtn").show();
		$("#dataInput").show();
		$("#dbBackupBackBtn").hide();
		$("#dbBackupBtn").hide();
		$("#tableLists").hide();
		$("#naTableList tbody tr").remove();
		$("#cdsTableList tbody tr").remove();
	});
	
	// 체계연동서버 리스트 검색
	$("#modalNaSearch").on("keyup", function() {
	    var value = $(this).val().toLowerCase();
        $('#naTableList tbody tr').filter(function() {
            $(this).toggle($(this).text().toLowerCase().indexOf(value) > -1);
        });
	});
	
	// 범용보안 통제서버 리스트 검색
	$("#modalCdsSearch").on("keyup", function() {
	    var value = $(this).val().toLowerCase();
        $('#cdsTableList tbody tr').filter(function() {
            $(this).toggle($(this).text().toLowerCase().indexOf(value) > -1);
        });
	});
	
	// db 백업
	$("#dbBackupBtn").click(function(){
		var checkedServers = $('input:checkbox[name="selectServerType"]:checked');
		if (checkedServers.length < 1) {
	        alert(msgs.TX267+msgs.AL009);
	        return;
	    }
		// 두 서버 모두 선택 시 ALL(0), 단일 선택 시 해당 값
		var serverType = checkedServers.length === 2 ? "0" : checkedServers.val();

		var pswd = $("#dbBackupPswdChk").val(),
			msg = $("#modalDbBackupMsg").text();

		//패스워드 최대 길이
		var pswdLen = $("#modalPswdLen").val();

		// 선택된 테이블 목록 수집
		var naTables = [];
		var cdsTables = [];
		$('#naTableList tbody input[type=checkbox]:checked').each(function() {
			naTables.push($(this).val());
		});
		$('#cdsTableList tbody input[type=checkbox]:checked').each(function() {
			cdsTables.push($(this).val());
		});

		// 선택된 테이블 없을 경우 경고
		if ($("#selectCheckNa").is(":checked") && naTables.length === 0) {
			alert(msgs.MN035 + " 백업할 테이블을 1개 이상 선택해 주세요.");
			return;
		}
		if ($("#selectCheckCds").is(":checked") && cdsTables.length === 0) {
			alert(msgs.MN034 + " 백업할 테이블을 1개 이상 선택해 주세요.");
			return;
		}

		var dataObj = {
			server_type: serverType,
			pswd: pswd,
			msg: msg,
			naTables: naTables,
			cdsTables: cdsTables
		}
		//필수 값 체크
		var objArr = [
			{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002}
		 ];
		
		var retObj = nullChk(objArr);
		if (!retObj.ret){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			return;
		}
				
		//유효성 검사
		if (!retObj.ret){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			vaildChk = 0;
			return;
	    }		
		
		setTimeout(function(){
			$("#dataInput").show();
			$("#tableLists").hide();
			$(".keyProgressDiv").show();
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/dbBackupProcess",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				async : false,
				error: function(e){
					alert("dbBackupProcess err : "+e.responseText);
					window.location.reload();
				},
				success: function(responseData) {
					$(".keyProgressDiv").hide();
					
					var myJObject = eval(responseData);
					var result = myJObject.result;
					
					if ( result == "success" ){
						alert(msg+msgs.TX004);
						search();
					} else {
						alert(result+ " : "+myJObject.msg);
						return;
					}
					$("#dbBackupPswdModal").modal("hide");
					search();
				}
			});
		}, 1);  
	});
	
	
	// db 복구 버튼 클릭
	$("#DbRestoreBtn").click(function(){
		var idx = $(":input:radio[name=selectDbBackupNo]:checked").val();
		
		if(!idx) {
			$(".modalWarnMsg").text(msgs.DI116);
			$(".modalWarnSubMsg").text("* "+ msgs.DI117);
			
			$('#warnModal').modal('show');	
			
		}else{
			$(".modalWarnText").hide();
			$("#DbBackupRestoreModal").modal('show');
		}
	});
	
	$("#dbRestorePswdModalBtn").click(function(){
		var idx = $(":input:radio[name=selectDbBackupNo]:checked").val(),
		msg = msgs.TX274,
		pswd = $("#dbRestorePswdChk").val();

		// 비밀번호 유효성 검사
		var pswdLen = $("#modalPswdLen").val();
		var objArr = [
			{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002}
		];
		var retObj = nullChk(objArr);
		if (!retObj.ret) {
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			return;
		}
		$(".modalWarnText").hide();

		var dataObj = {
				idx: idx,
				msg: msg,
				pswd: pswd
		}

		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/dbRestoreProcess",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("dataRestore err : "+e.responseText);
				alert(msgs.TX274+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(msgs.TX274+msgs.AL001);
			   		window.location.reload();
			   	} else {
			   		// 서버가 준 메시지가 있으면 그걸 우선 표시
			        var serverMsg = responseData.msg;
			        if (serverMsg && serverMsg.length > 0) {
			            alert(serverMsg);
			        } else {
			            alert(msgs.TX274 + msgs.AL002);
			        }
			   	}
			}
		});
	});
	
	//tr 선택 (체크박스 직접 클릭 시 브라우저 기본 동작 유지, 행 클릭 시 토글)
	$(document).on("click", ".tableList tbody tr", function(e) {
	    if ($(e.target).is("input[type='checkbox']")) {
	        return;
	    }
	    const checkbox = $(this).find("input[type='checkbox']");
	    checkbox.prop("checked", !checkbox.is(":checked"));
	});
});

function search() {
	var form = document.getElementById("dbBackupForm");
	form.submit();
	return false;
}

function goPage(page) {
	$("#page").val(page);
	search();
}

function enterKeyEvent(key) {
	if (window.event.keyCode == 13) {
		if (key == "pswd") {
			admPswdChkModalBtn();
		}
	}
}

//Data 복구 비밀번호
function modalRestorePswdBtn(){
	modalClear();
	$("#dbRestorePswdModal").modal('show');
}
// 테이블 정보 불러오기
function getTableLists( id, serverType ){
	var chkTables = ["code", "config_proxy", "ipmac", "kcds_ip", "policy", "snat_ip", "cvip", "filter", "http", "json", "kmtf", "messages", "policy_ip", "res_content"]
	var dataObj = {
			serverType: serverType
	}
	$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/showTable",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("dataRestore err : "+e.responseText);
				alert(msgs.TX274+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
					var tables = myJObject.tables;
					$.each(tables, function(i){
						var isChecked = false;
						$.each(chkTables, function(j){
							if ( tables[i].includes(chkTables[j]) ){
								isChecked = true;
								return false;
							}						
						});
						$("#"+id+" > tbody").append("<tr>"+
													 "<td><input type=checkbox name='selectTable' value='"+tables[i]+"' "+(isChecked ? "checked" : "" )+"/></td>"+
													 "<td>"+tables[i]+"</td></tr>");
					});
			   	} else {
			   		// 서버가 준 메시지가 있으면 그걸 우선 표시
			       alert(msgs.TX274 + msgs.AL002+"/"+myJObject.msg);
			   	}
			}
		});
}

//모달 초기화
function modalClear(){
	$('#dbBackupPswdChk').val("");
	
	$(".madalSub").hide();
	
	$('.modalWarnText').hide();
	
	$(".keyProgressDiv").hide();
	$('.modal-footer').show();
	$('.close').show();
	$('#dbBackupPswdChk').attr('disabled', false);
	$('input[name="selectServerType"]').prop('checked', true);
	$("#dbBackupNextBtn").show();
	$("#dbBackupBackBtn").hide();
	$("#dbBackupBtn").hide();
	$("#dataInput").show();
	$("#tableLists").hide();
	
	$("#naTableListUl li:nth-child(2)").removeClass("modalKeyLiFullDiv");
	$("#naTableListUl li:nth-child(2)").addClass("modalKeyLiDiv");
	$("#naTableList > tr").removeClass("modalListSubFullTitle");
	$("#naTableList > tr").addClass("modalListSubTitle");
	
	$("#cdsTableListUl li:nth-child(2)").removeClass("modalKeyLiFullDiv");
	$("#cdsTableListUl li:nth-child(2)").addClass("modalKeyLiDiv");
	$("#cdsTableList > tr").removeClass("modalListSubFullTitle");
	$("#cdsTableList > tr").addClass("modalListSubTitle");
	
	$("#naTableList tbody tr").remove();
	$("#cdsTableList tbody tr").remove();
}