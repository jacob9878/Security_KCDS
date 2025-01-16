 //0: 등록, 1: 수정
var mode = 0;
$(function() {
	
	//등록 버튼
	$("#ipPoolRegistBtn").click(function(){
		modalClear();
		$(".modal-title").text(msgs.MN040+" "+msgs.TX008);
		$("#ipPoolModal #modalRegistBtn").text(msgs.TX008);
		$('#ipPoolModal').modal('show');
	});

	//수정 버튼
	$("#ipPoolModifyBtn").click(function(){
		var idx = $(":input:radio[name=selectIpPoolIdx]:checked").val();
		var dataObj = {
				idx: Number(idx)
		}
		
		if(!idx){
			$(".modalWarnMsg").text("* "+msgs.TX009+" "+msgs.DI007);
			$(".modalWarnSubMsg").text("* "+msgs.TX009+" "+msgs.DI008);
			
			$('#IpPoolWarnModal').modal('show');
		} else {
			$.ajax({
				url: "/ipPoolModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("ipmacModifyView err : "+e.responseText);
				},
				success: function(data){
					mode = 1;
					console.log(data);
					$(".modal-title").text(msgs.MN040+" "+msgs.TX009);
					$("#ipPoolModal #modalRegistBtn").text(msgs.TX009);
					$('#modalDstIp').val(data[0].dst_ip);
					$('#modalIp1').val(data[0].ip_1);
					$('#modalIp2').val(data[0].ip_2);
					$('#modalIp3').val(data[0].ip_3);
					$('#modalIp4').val(data[0].ip_4);
					$('#modalIpPoolNote').val(data[0].note);
					$('#modalIpPoolIdx').val(data[0].idx);
				},
				complete: function() {
					$(".modalWarnText").hide();
					$('#ipPoolModal').modal('show');
				}
			});
		}
	});

	//삭제 버튼
	$("#ipPoolDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectIpPoolIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnMsg").text("* "+msgs.TX010+" "+msgs.DI007);
			$(".modalWarnSubMsg").text("* "+msgs.TX010+" "+msgs.DI008);
			$('#IpPoolWarnModal').modal('show');
		} else {
			$('#IpPoolDelModal').modal('show');
		}
	});
});

//검색 버튼
function search() {
	var form = document.getElementById("ipPoolForm");
	form.submit();
	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var idx = $("#modalIpPoolIdx").val(), 
		dst_ip = $("#modalDstIp").val(),
		ip_1 = $("#modalIp1").val(),
		ip_2 = $("#modalIp2").val(),
		ip_3 = $("#modalIp3").val(),
		ip_4 = $("#modalIp4").val(),
		note = $("#modalIpPoolNote").val(),
		mode_text = (mode < 1) ? msgs.TX008 : msgs.TX009,
		msg = msgs.MN040+" "+mode_text+", "+msgs.TX025+" :"+dst_ip+", "+msgs.TX026+"1 :"+ip_1+
			  ", "+msgs.TX026+"2 :"+ip_2+", "+msgs.TX026+"3 :"+ip_3+", "+msgs.TX026+"4 :"+ip_4
			  +", "+msgs.TX024+" = "+note;
	
	var dataObj = {
			idx: Number(idx),
			dst_ip: dst_ip,
			ip_1: ip_1,
			ip_2: ip_2,
			ip_3: ip_3,
			ip_4: ip_4,
			note: note,
			msg: msg
	}
	//필수 값 체크
	var objArr = [
		{ key : "IPV46DOMAINDST_PATTERN", value : dst_ip, min:1, max:256, text:msgs.TX025 },
		{ key : "IPV46_PATTERN", value : ip_1, min:7, max:256, text:msgs.TX026+"1" },
		{ key : "IPV46_PATTERN", value : ip_2, min:7, max:256, text:msgs.TX026+"2" },
		{ key : "IPV46_PATTERN", value : ip_3, min:7, max:256, text:msgs.TX026+"3" },
		{ key : "IPV46_PATTERN", value : ip_4, min:7, max:256, text:msgs.TX026+"4" },
		{ key : "TEXT_PATTERN", value : note, required:false, min:0, max:128, text:msgs.TX024 },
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
    
    //IP 대역 중복 검사
    retObj = checkIpList(dataObj);
    if (!retObj.ret){
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		return;
	}
    
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/ipPoolRegist",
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
			   		$('#ipPoolModal').modal('hide');
			   		search();
			   	} else {
			   		alert(msgs.TX008+msgs.AL002);
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/ipPoolModify",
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
			   		$('#ipPoolModal').modal('hide');
			   		search();
			   	} else {
			   		alert(msgs.TX009+msgs.AL002);
			   	}
			   	$('#ipPoolModal').modal('hide');
			}
		});
	}
}
//삭제 모달
function modalDeleteBtn(){
	var idx = $(":input:radio[name=selectIpPoolIdx]:checked").val();
	$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/ipPoolDelete",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify({idx: Number(idx)}),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(msgs.TX010+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(msgs.TX010+msgs.AL001);
			   		$('#IpPoolDelModal').modal('hide');
			   		search();
			   	} else {
			   		alert(msgs.TX010+msgs.AL002);
			   	}
			}
		});
}

//IP 대역 중복 확인
function checkIpList(dataObj){
	var retObj = {ret:true, msg:""};
	var ipArr = [dataObj.ip_1,dataObj.ip_2,dataObj.ip_3,dataObj.ip_4];
	
	//대역 확인
	for(let i = 0; i<ipArr.length; i++){
		for(let j = 0; j<ipArr.length; j++){
			if ( i != j ){
				if ( ipArr[i] == ipArr[j] ){
					retObj.ret=false;
					retObj.msg = "동일한 IP 대역이 존재합니다."
				}
			}
		}
	}
	return retObj;
}

//modal clear
function modalClear(){
	$(".modalInput").val("");
}