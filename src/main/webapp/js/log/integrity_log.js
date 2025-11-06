$(function() {
	//검색조건 보이는것 초기화
	if ( $("#selectHideBtn").val() > 0 ){
		$(".searchHideText").trigger("click");
	}

	var errCode = $("#errCode").val();
	if(errCode == 400){
		$(".modalWarnMsg").text(msgs.DI092);
		$(".modalWarnSubMsg").text(msgs.DI093);
		$('#integrityLogWarnModal').modal('show');
	}
	else if(errCode == 500){
		$(".modalWarnMsg").text(msgs.LO023);
		$(".modalWarnSubMsg").text(msgs.LO024);
		$('#integrityLogWarnModal').modal('show');
	}
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#pageNumList").change(function(){
		search();
	});
	
	$("#integrityLogChkBtn").click(function(){
		$('#integrityChkModal').modal('show');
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
	$("#page").val(page);
	search();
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
					alert(msgs.TX069+" "+ msgs.TX004 + "\n" + msgs.DI014 + "\n" + msgs.DI015);
				} else{
					alert(msgs.TX069+" "+ msgs.TX005 + "\n" + msgs.DI016 + "Reason>"+result);
				}
			}
			search();
		}
	});
}