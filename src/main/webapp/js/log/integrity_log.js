$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	//검색조건 보이는것 초기화
	if ( $("#selectHideBtn").val() > 0 ){
		$(".searchHideText").trigger("click");
	}

	var errCode = $("#errCode").val();
	if(errCode == 500){
		$(".modalWarnMsg").text(msgs.LO023);
		$(".modalWarnSubMsg").text(msgs.LO024);
		
		$('#integrityLogWarnModal').modal('show');
	}
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("integrityLogForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$("#integrityLogChkBtn").click(function(){
		$('#dashboardProcessChkModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("integrityLogForm");
	form.action = "/integrityLog";
	$("#integrityLogForm").attr("onsubmit", "return true");
	form.submit();
	return false;
}

function goPage(page) {
	var form = document.getElementById("integrityLogForm");
	form.action = "/integrityLog";
	$("#integrityLogForm").attr("onsubmit", "return true");
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("integrityLogForm");
	$("#integrityLogForm").attr("onsubmit", "return true");
	form.action = "/integrityLogExcel";
	
	form.submit();

	return false;
}


function modalProcessChkBtn(){
	$(".integrityLodingDiv").show();
	$("#integrityLogChkBtn").hide();
	
	var server = $('#selectIntegrityLogServer option:selected').val();
	
	var dataObj = {
		server: Number(server)
	}
	
	$.ajax({
		url: "/checkSum",
		contentType: "application/json; charset=utf-8",
		type: "POST",
		data: JSON.stringify(dataObj),
		dataType: "json",
		error: function(e){
			if (e.responseText !="") {
				alert("checkSumTest Error : "+e.responseText);
				
				$(".integrityLodingDiv").hide();
				$("#integrityLogChkBtn").show();
			}
		},
		success: function(responseData) {
			if(server < 2) { //cds
				var myJObject = eval(responseData);
				var result = myJObject.result,
					outResult = myJObject.outResult;
				
				if ( result==outResult && result == "ok" ){
					alert(msgs.TX069+" "+msgs.TX004);
				} else if ( result==outResult && result == "ng" ){
					//alert("무결성 검증 수동검사 성공.\n ※ 파일해시값이 다른파일이 검출되었습니다.\n ※ 로그를 확인해주세요.");
					alert(msgs.TX069+" "+ msgs.TX004 + "\n" + msgs.DI014 + "\n" + msgs.DI015);
				} else {
					alert(msgs.TX069+" "+msgs.TX005 + "\n" + msgs.DI016 + "Reason > H : "+ result +" / N : "+outResult);
				}
				
				$(".integrityLodingDiv").hide();
				$("#integrityLogChkBtn").show();
			} else {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if ( result == "ok" ){
					alert(msgs.TX069+" "+msgs.TX004);
				} else if ( result == "ng" ){
					//alert("무결성 검증 수동검사 성공.\n ※ 파일해시값이 다른파일이 검출되었습니다.\n ※ 로그를 확인해주세요.");
					alert(msgs.TX069+" "+ msgs.TX004 + "\n" + msgs.DI014 + "\n" + msgs.DI015);
				} else{
					alert(msgs.TX069+" "+ msgs.TX005 + "\n" + msgs.DI016 + "Reason>"+result);
				}
			}
			search();
		}
	});
}