$(function() {
	//검색조건 보이는것 초기화
	if ( $("#selectHideBtn").val() > 0 ){
		$(".searchHideText").trigger("click");
	}
	
	var errCode = $("#errCode").val();
	if(errCode == 400){
		$(".modalWarnMsg").text(msgs.DI092);
		$(".modalWarnSubMsg").text(msgs.DI093);
		$('#selfTestLogWarnModal').modal('show');
	}
	else if(errCode == 500){
		$(".modalWarnMsg").text(msgs.LO023);
		$(".modalWarnSubMsg").text(msgs.LO024);
		$('#selfTestLogWarnModal').modal('show');
	} 
	$("#pageNumList").change(function(){
		search();
	});
	
	$("#processChkBtn").click(function(){
		$('#dashboardProcessChkModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("selfTestLogForm");
	form.action = "/selfTestLog";
	$("#selfTestLogForm").attr("onsubmit", "return true");
	form.submit();
	return false;
}

function goPage(page) {
	$("#page").val(page);
	search();
}

function doExcel() {
	var form = document.getElementById("selfTestLogForm");
	var act = form.action;
	form.action = "/selfTestLogExcel";
	form.submit();
	form.action = act;
}

function modalProcessChkBtn(){
	var server = $("#selectSelfTestLogServer option:selected").val();
	
	var dataObj = {
		server: Number(server),
		naPairmode: naPairmode
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/getProcessStatus",
		type: "POST",
		cache: false,
		data: JSON.stringify(dataObj),
		dataType: "json",
		error: function(e){
			alert(msgs.DI018);
			console.log("getProcessStatus err : "+e.responseText);
		},
		success: function(responseData) {
			if (server < 2) { //cds
				var inResult = responseData.inResult,
					outResult = responseData.outResult;
				
				if ( inResult==outResult && inResult == "success" ){
					alert(msgs.TX096+msgs.AL001);
				} else {
					//alert("프로세스 수동검사 실패.\n ※ 프로세스를 확인해주세요."+"Reason > H : "+inResult+" / N : "+outResult);
					alert(msgs.TX096+msgs.AL001 + "\n" + msgs.DI016+"Reason > H : "+inResult+" / N : "+outResult);
				}
			} else{
				var inResult = responseData.inResult;
				
				if(Number(naPairmode) > 0) {
					var outResult = responseData.outResult;
					
					if ( inResult==outResult && inResult == "success" ){
						alert(msgs.TX096+msgs.AL001);
					} else {
						alert(msgs.TX096+msgs.AL001 + "\n" + msgs.DI016+"Reason > H : "+inResult+" / N : "+outResult);
					}
				} else {
					if ( inResult == "success" ){
						alert(msgs.TX096+msgs.AL001);
					} else {
						alert(msgs.TX096+msgs.AL001 + "\n" + msgs.DI016+"Reason > H : "+inResult);
					}
				}
			}
			search();
		}
	});
}