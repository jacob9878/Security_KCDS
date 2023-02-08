$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});

	dashboard_first();
	
	setInterval(function(){ 
		dashboard();
	}, 3000);
	
	
	$(".processChkBtn").click(function(){
		$('#dashboardProcessChkModal').modal('show');
	});
});

function dashboard_first(){
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/getServerState",
		type: "POST",
		cache: false,
		dataType: "json",
		error: function(e){
			console.log("getServerState err : "+e.responseText);
		},
		success: function(responseData) {
			$(".processStatus > .state_li > .states").empty();
			$(".integrityStatus > .state_li > .states").empty();
			
			var memory = responseData.memory.split("/");
			var disk = responseData.disk.split("/");
			var elastic = responseData.elastic.split("/");
			
			var cpuData = responseData.cpu;
			var statusData = responseData.status;
			var integrityData = responseData.integrity;
			var memoryUseData = memory[1];
			var memoryAllData = memory[0];
			var diskUseData = disk[1];
			var diskAllData = disk[0];
			var elasticUseDate = elastic[0];
			var elasticAvailDate = elastic[1];
			var elasticAllDate = elastic[2];
			var logPercentData = responseData.logPercent;
			var logMaxPercentData = responseData.logMaxPercent;
			
			$(".cpuData").text(cpuData+"%");
			if(Number(cpuData) >= Number(logMaxPercentData)){
				$(".dashboard_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".cpuData").css({"color":"#cb3e4b"});
				draw2(cpuData, ".cpuChart", "#cb3e4b");
			} else {
				$(".dashboard_log_error").text("");
				$(".cpuData").css({"color":"#3f3e3e"});
				draw2(cpuData, ".cpuChart", "#20a0d0");
			}
			

			var memoryResult = Math.floor((memoryUseData / memoryAllData) * 100);
			$(".memoryData").text(memoryUseData+"MB");
			if(Number(memoryResult) >= Number(logMaxPercentData)){
				$(".dashboard_memory_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".memoryData").css({"color":"#cb3e4b"});
				draw2(memoryResult, ".memoryChart", "#cb3e4b");
			} else {
				$(".dashboard_log_error").text("");
				$(".memoryData").css({"color":"#3f3e3e"});
				draw2(memoryResult, ".memoryChart", "#6ABC64");
			}

			var diskResult = Math.floor((diskUseData / diskAllData) * 100);
			$(".diskData").text(diskUseData+"GB");
			if(Number(diskResult) >= Number(logMaxPercentData)){
				$(".dashboard_disk_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".diskData").css({"color":"#cb3e4b"});
				draw2(diskResult, ".diskChart", "#cb3e4b");
			} else {
				$(".dashboard_disk_error").text("");
				$(".diskData").css({"color":"#3f3e3e"});
				draw2(diskResult, ".diskChart", "#ef8c22");
			}
			
			if(statusData > 0){ //정상
				$(".processStatus > .state_li > .states").append("<p class='state_blue'></p><span>정상</span>");
			} else { //오류
				$(".processStatus > .state_li > .states").append("<p class='state_red'></p><span>오류</span>");
			}
			
			if(integrityData > 2){ //연결 오류
				$(".integrityStatus > .state_li > .states").append("<p class='state_yellow'></p><span>연결 오류</span>");
			} else if (integrityData > 1){ //실패
				$(".integrityStatus > .state_li > .states").append("<p class='state_red'></p><span>실패</span>");
			} else { //성공
				$(".integrityStatus > .state_li > .states").append("<p class='state_blue'></p><span>성공</span>");
			}
			
			var strlogData = elasticUseDate+" / "+elasticAllDate;

			//테라바이트인 경우 처리
			if (elasticUseDate.indexOf("tb") != -1 || elasticUseDate.indexOf("TB") != -1){
				elasticUseDate = parseFloat(elasticUseDate) * 1000 + "TB";
			}
			if (elasticAllDate.indexOf("tb") != -1 || elasticAllDate.indexOf("TB") != -1){
				elasticAllDate = parseFloat(elasticAllDate) * 1000 + "TB";
			}
			
			elasticUseDate = elasticUseDate.substring(0,elasticUseDate.length-2);
			elasticAllDate = elasticAllDate.substring(0,elasticAllDate.length-2);
			
			var elasticResult = Math.floor((elasticUseDate / elasticAllDate) * 100);
			elasticResult = isNaN(parseInt(elasticResult)) ? 0 :elasticResult;
			$(".logData").text(elasticResult+"%");
			$(".logData2").text(strlogData);
			
			if(Number(elasticResult) >= Number(logMaxPercentData)){
				$(".dashboard_log_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
				$(".logData").css({"color":"#cb3e4b"});
				draw2(elasticResult, ".logChart", "#cb3e4b");
			}
			else if(Number(elasticResult) >= Number(logPercentData)){
				$(".dashboard_log_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
				$(".logData").css({"color":"#cb3e4b"});
				draw2(elasticResult, ".logChart", "#cb3e4b");
			} else {
				draw2(elasticResult, ".logChart", "#20a0d0");
				$(".dashboard_log_error").text("");
				$(".logData").css({"color":"#3f3e3e"});
			}
			
			if(Number(cpuData) >= Number(logMaxPercentData) || Number(diskResult) >= Number(logMaxPercentData) || Number(diskResult) >= Number(logMaxPercentData) || Number(elasticResult) >= Number(logMaxPercentData)){
				$(".dashboard_error").text("기준을 초과한 포화 게이지가 존재합니다. 시스템을 확인해주세요.");
			} else {
				$(".dashboard_error").text("");
			}
		}
	});
}

function dashboard(){
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/getServerState",
		type: "POST",
		cache: false,
		dataType: "json",
		error: function(e){
			console.log("getServerState err : "+e.responseText);
		},
		success: function(responseData) {
			$(".processStatus > .state_li > .states").empty();
			$(".integrityStatus > .state_li > .states").empty();
			
			var memory = responseData.memory.split("/");
			var disk = responseData.disk.split("/");
			var elastic = responseData.elastic.split("/");
			
			var cpuData = responseData.cpu;
			var statusData = responseData.status;
			var integrityData = responseData.integrity;
			var memoryUseData = memory[1];
			var memoryAllData = memory[0];
			var diskUseData = disk[1];
			var diskAllData = disk[0];
			var elasticUseDate = elastic[0];
			var elasticAvailDate = elastic[1];
			var elasticAllDate = elastic[2];
			var logPercentData = responseData.logPercent;
			var logMaxPercentData = responseData.logMaxPercent;
			
			$(".cpuData").text(cpuData+"%");
			if(Number(cpuData) >= Number(logMaxPercentData)){
				$(".dashboard_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".cpuData").css({"color":"#cb3e4b"});
				draw2(cpuData, ".cpuChart", "#cb3e4b");
			} else {
				$(".dashboard_log_error").text("");
				$(".cpuData").css({"color":"#3f3e3e"});
				draw2(cpuData, ".cpuChart", "#20a0d0");
			}
			

			var memoryResult = Math.floor((memoryUseData / memoryAllData) * 100);
			$(".memoryData").text(memoryUseData+"MB");
			if(Number(memoryResult) >= Number(logMaxPercentData)){
				$(".dashboard_memory_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".memoryData").css({"color":"#cb3e4b"});
				draw2(memoryResult, ".memoryChart", "#cb3e4b");
			} else {
				$(".dashboard_log_error").text("");
				$(".memoryData").css({"color":"#3f3e3e"});
				draw2(memoryResult, ".memoryChart", "#6ABC64");
			}

			var diskResult = Math.floor((diskUseData / diskAllData) * 100);
			$(".diskData").text(diskUseData+"GB");
			if(Number(diskResult) >= Number(logMaxPercentData)){
				$(".dashboard_disk_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".diskData").css({"color":"#cb3e4b"});
				draw2(diskResult, ".diskChart", "#cb3e4b");
			} else {
				$(".dashboard_disk_error").text("");
				$(".diskData").css({"color":"#3f3e3e"});
				draw2(diskResult, ".diskChart", "#ef8c22");
			}
			
			if(statusData > 0){ //정상
				$(".processStatus > .state_li > .states").append("<p class='state_blue'></p><span>정상</span>");
			} else { //오류
				$(".processStatus > .state_li > .states").append("<p class='state_red'></p><span>오류</span>");
			}
			
			if(integrityData > 2){ //연결 오류
				$(".integrityStatus > .state_li > .states").append("<p class='state_yellow'></p><span>연결 오류</span>");
			} else if (integrityData > 1){ //실패
				$(".integrityStatus > .state_li > .states").append("<p class='state_red'></p><span>실패</span>");
			} else { //성공
				$(".integrityStatus > .state_li > .states").append("<p class='state_blue'></p><span>성공</span>");
			}
			
			var strlogData = elasticUseDate+" / "+elasticAllDate;

			//테라바이트인 경우 처리
			if (elasticUseDate.indexOf("tb") != -1 || elasticUseDate.indexOf("TB") != -1){
				elasticUseDate = parseFloat(elasticUseDate) * 1000 + "TB";
			}
			if (elasticAllDate.indexOf("tb") != -1 || elasticAllDate.indexOf("TB") != -1){
				elasticAllDate = parseFloat(elasticAllDate) * 1000 + "TB";
			}
			
			elasticUseDate = elasticUseDate.substring(0,elasticUseDate.length-2);
			elasticAllDate = elasticAllDate.substring(0,elasticAllDate.length-2);
			
			var elasticResult = Math.floor((elasticUseDate / elasticAllDate) * 100);
			elasticResult = isNaN(parseInt(elasticResult)) ? 0 :elasticResult;
			$(".logData").text(elasticResult+"%");
			$(".logData2").text(strlogData);
			
			if(Number(elasticResult) >= Number(logMaxPercentData)){
				$(".dashboard_log_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
				$(".logData").css({"color":"#cb3e4b"});
				draw2(elasticResult, ".logChart", "#cb3e4b");
			}
			else if(Number(elasticResult) >= Number(logPercentData)){
				$(".dashboard_log_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
				$(".logData").css({"color":"#cb3e4b"});
				draw2(elasticResult, ".logChart", "#cb3e4b");
			} else {
				draw2(elasticResult, ".logChart", "#20a0d0");
				$(".dashboard_log_error").text("");
				$(".logData").css({"color":"#3f3e3e"});
			}
			
			if(Number(cpuData) >= Number(logMaxPercentData) || Number(diskResult) >= Number(logMaxPercentData) || Number(diskResult) >= Number(logMaxPercentData) || Number(elasticResult) >= Number(logMaxPercentData)){
				$(".dashboard_error").text("기준을 초과한 포화 게이지가 존재합니다. 시스템을 확인해주세요.");
			} else {
				$(".dashboard_error").text("");
			}
		}
	});
}

function draw(max, classname, colorname){
	$(classname).css({
        "background-image":"conic-gradient("+colorname+" 0% "+max+"%, rgba( 255, 255, 255, 0) "+max+"% 100%)",
	});
}

function draw2(max, classname, colorname){
	var i=1;
	
	var func1 = setInterval(function(){
		if(i < max){
			color1(i, classname, colorname);
			i++;
		}
	},10);
}

function color1(max, classname, colorname){
	$(classname).css({
		"background-image":"conic-gradient("+colorname+" 0% "+max+"%, rgba( 255, 255, 255, 0) "+max+"% 100%)",
	});
}

function modalChkBtn(){
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/getProcessStatus",
		type: "POST",
		cache: false,
		dataType: "json",
		error: function(e){
			alert("프로세스 수동 검사에 실패하였습니다.");
			console.log("getProcessStatus err : "+e.responseText);
		},
		success: function(responseData) {
			var statusData = responseData.status;
				result = (statusData > 0) ? "정상" : "오류";
			
			alert("프로세스 수동 검사에 성공하였습니다. Reason >> "+result);
			
			$(".processStatus > .state_li > .states").empty();
			
			if(statusData > 0){ //정상
				$(".processStatus > .state_li > .states").append("<p class='state_blue'></p><span>정상</span>");
			} else { //오류
				$(".processStatus > .state_li > .states").append("<p class='state_red'></p><span>오류</span>");
			}
		}
	});
}