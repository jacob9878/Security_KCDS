$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});

	dashboard_first();
	
	/*setInterval(function(){ 
		dashboard();
	}, 3000);*/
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
			$(".resultDiv > .state_li > .states").empty();
			$(".gcmStatusDiv > .state_li > .states").empty();
			$(".integrityStatus > .state_li > .states").empty();
			$(".naProcessStatus > .state_li > .states").empty();
			$(".naIntegrityStatus > .state_li > .states").empty();
			
			var cpu = responseData.inCpu.split("/");
			var memory = responseData.inMemory.split("/");
			var disk = responseData.inDisk.split("/");
			var elastic = responseData.elastic.split("/");
			
			var cpuData = cpu[0];
			var cpuTemperatureData = cpu[1];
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
			var inResult = responseData.inResult;
			
			//out
			var outCpu = responseData.outCpu.split("/");
			var outMemory = responseData.outMemory.split("/");
			var outDisk = responseData.outDisk.split("/");
			
			var outIntegrityData = responseData.outIntegrity;
			var outResult = responseData.outResult;
			var outCpuData = outCpu[0];
			var outCpuTemperatureData = outCpu[1];
			var outMemoryUseData = outMemory[1];
			var outMemoryAllData = outMemory[0];
			var outDiskUseData = outDisk[1];
			var outDiskAllData = outDisk[0];
			var inSudStatus = responseData.inSud;
			var outSudStatus = responseData.outSud;
			
			//na
			var naMemory = responseData.naMemory.split("/");
			var naDisk = responseData.naDisk.split("/");
			var naElastic = responseData.naElastic.split("/");
			var naCpuData = responseData.naCpu;
			var naStatusData = responseData.naStatus;
			var naIntegrityData = responseData.naIntegrity;
			
			var naMemoryUseData = naMemory[1];
			var naMemoryAllData = naMemory[0];
			var naDiskUseData = naDisk[1];
			var naDiskAllData = naDisk[0];
			var naElasticUseDate = naElastic[0];
			var naElasticAvailDate = naElastic[1];
			var naElasticAllDate = naElastic[2];
			
			
			$(".inCpuData").text(cpuData+"%");
			if(Number(cpuData) >= Number(logMaxPercentData)){
				$(".dashboard_in_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".inCpuData").css({"color":"#cb3e4b"});
				draw(cpuData,".inCpuChart","#cb3e4b",".inCpuData");
			} else {
				$(".dashboard_in_cpu_error").text("");
				$(".inCpuData").css({"color":"#3f3e3e"});
				draw(cpuData,".inCpuChart","#20a0d0",".inCpuData");
			}
			
			if(cpuTemperatureData == "0.0"){
				$(".inCpuTemperature").text("연결오류");
			} else if (Number(cpuTemperatureData) >= Number(logMaxPercentData)) {
				$(".dashboard_in_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".inCpuTemperature").text(cpuTemperatureData+"℃");
				$(".inCpuTemperature").css({"color":"#cb3e4b"});
				draw(cpuTemperatureData,".inCpuTemperatureChart","#cb3e4b",".inCpuTemperature");
			} else {
				$(".inCpuTemperature").text(cpuTemperatureData+"℃");
				$(".inCpuTemperature").css({"color":"#3f3e3e"});
				draw(cpuTemperatureData,".inCpuTemperatureChart","#a614a9",".inCpuTemperature");
			}

			var memoryResult = Math.floor((memoryUseData / memoryAllData) * 100);
			$(".inMemory").text(memoryResult+"%");
			memoryResult = isNaN(memoryResult) ? 0 : memoryResult; //난수 체크
			document.getElementById("inMemory").value = memoryResult;
			
			$(".inMemoryData").text(memoryUseData+"MB / "+roundToTwo(memoryAllData)+"MB");
			if(Number(memoryResult) >= Number(logMaxPercentData)){
				$(".dashboard_in_memory_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".inMemoryData").css({"color":"#cb3e4b"});
				$(".inMemory").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_in_memory_error").text("");
				$(".inMemoryData").css({"color":"#3f3e3e"});
			}
			
			var diskResult = Math.floor((diskUseData / diskAllData) * 100);
			$(".inDisk").text(diskResult+"%");
			diskResult = isNaN(diskResult) ? 0 : diskResult; //난수 체크
			document.getElementById("inDisk").value = diskResult;

			$(".inDiskData").text(diskUseData+"GB / "+roundToTwo(diskAllData)+"GB");
			if(Number(diskResult) >= Number(logMaxPercentData)){
				$(".dashboard_in_disk_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".inDiskData").css({"color":"#cb3e4b"});
				$(".inDisk").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_in_disk_error").text("");
				$(".inDiskData").css({"color":"#3f3e3e"});
			}
			
			if(integrityData > 2){ //연결 오류
				$(".integrityStatus > .inIntegrityStatus > .states").append("<span>내부</span><p class='state_yellow'></p>");
			} else if (integrityData > 1){ //실패
				$(".integrityStatus > .inIntegrityStatus > .states").append("<span>내부</span><p class='state_red'></p>");
			} else { //성공
				$(".integrityStatus > .inIntegrityStatus > .states").append("<span>내부</span><p class='state_blue'></p>");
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
			
			//out
			$(".outCpuData").text(outCpuData+"%");
			if(Number(outCpuData) >= Number(logMaxPercentData)){
				$(".dashboard_out_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".outCpuData").css({"color":"#cb3e4b"});
				draw(outCpuData,".outCpuChart","#cb3e4b",".outCpuData");
			} else {
				$(".dashboard_out_cpu_error").text("");
				$(".outCpuData").css({"color":"#3f3e3e"});
				draw(outCpuData,".outCpuChart","#20a0d0",".outCpuData");
			}
			
			if(outCpuTemperatureData == "0.0"){
				$(".outCpuTemperature").text("연결오류");
			} else if (Number(cpuTemperatureData) >= Number(logMaxPercentData)) {
				$(".dashboard_out_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".outCpuTemperature").text(outCpuTemperatureData+"℃");
				$(".outCpuTemperature").css({"color":"#cb3e4b"});
				draw(outCpuTemperatureData,".outCpuTemperatureChart","#cb3e4b",".outCpuTemperature");
			} else {
				$(".outCpuTemperature").text(outCpuTemperatureData+"℃");
				$(".outCpuTemperature").css({"color":"#3f3e3e"});
				draw(outCpuTemperatureData,".outCpuTemperatureChart","#a614a9",".outCpuTemperature");
			}
			
			var outMemoryResult = Math.floor((outMemoryUseData / outMemoryAllData) * 100);
			$(".outMemory").text(outMemoryResult+"%");
			outMemoryResult = isNaN(outMemoryResult) ? 0 : outMemoryResult; //난수 체크
			document.getElementById("outMemory").value = outMemoryResult;
			
			$(".outMemoryData").text(outMemoryUseData+"MB / "+roundToTwo(outMemoryAllData)+"MB");
			if(Number(outMemoryResult) >= Number(logMaxPercentData)){
				$(".dashboard_out_memory_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".outMemoryData").css({"color":"#cb3e4b"});
				$(".outMemory").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_out_memory_error").text("");
				$(".outMemoryData").css({"color":"#3f3e3e"});
			}

			var outDiskResult = Math.floor((outDiskUseData / outDiskAllData) * 100);
			$(".outDisk").text(outDiskResult+"%");
			outDiskResult = isNaN(outDiskResult) ? 0 : outDiskResult; //난수 체크
			document.getElementById("outDisk").value = outDiskResult;
			
			$(".outDiskData").text(outDiskUseData+"GB / "+roundToTwo(outDiskAllData)+"GB");
			if(Number(outDiskResult) >= Number(logMaxPercentData)){
				$(".dashboard_out_disk_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".outDiskData").css({"color":"#cb3e4b"});
				$(".outDisk").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_out_disk_error").text("");
				$(".outDiskData").css({"color":"#3f3e3e"});
			}
			
			if(inResult == "ok"){
				$(".resultDiv>.inResult>.states").append("<span>내부</span><p class='state_green'></p>");
			} else {
				$(".resultDiv>.inResult>.states").append("<span>내부</span><p class='state_red'></p>");
			}
			if(outResult=="ok"){
				$(".resultDiv>.outResult>.states").append("<span>외부</span><p class='state_green'></p>");
			} else {
				$(".resultDiv>.outResult>.states").append("<span>외부</span><p class='state_red'></p>");
			}

			if(inSudStatus == "true"){
				$(".gcmStatusDiv>.inSudStatus>.states").append("<span>내부</span><p class='state_green'></p>");
			} else {
				$(".gcmStatusDiv>.inSudStatus>.states").append("<span>내부</span><p class='state_red'></p>");
			}
			if(outSudStatus == "true"){
				$(".gcmStatusDiv>.outSudStatus>.states").append("<span>외부</span><p class='state_green'></p>");
			} else {
				$(".gcmStatusDiv>.outSudStatus>.states").append("<span>외부</span><p class='state_red'></p>");
			}
			
			if(outIntegrityData > 2){ //연결 오류
				$(".integrityStatus > .outIntegrityStatus > .states").append("<span>외부</span><p class='state_yellow'></p>");
			} else if (outIntegrityData > 1){ //실패
				$(".integrityStatus > .outIntegrityStatus > .states").append("<span>외부</span><p class='state_red'></p>");
			} else { //성공
				$(".integrityStatus > .outIntegrityStatus > .states").append("<span>외부</span><p class='state_blue'></p>");
			}
			
			/* na */
			$(".naCpuData").text(cpuData+"%");
			if(Number(naCpuData) >= Number(logMaxPercentData)){
				$(".dashboard_na_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".naCpuData").css({"color":"#cb3e4b"});
				draw2(cpuData, ".cpuChart", "#cb3e4b");
			} else {
				$(".dashboard_na_cpu_error").text("");
				$(".naCpuData").css({"color":"#3f3e3e"});
				draw2(naCpuData, ".naCpuChart", "#20a0d0");
			}

			var naMemoryResult = Math.floor((naMemoryUseData / naMemoryAllData) * 100);
			$(".naMemory").text(naMemoryResult+"%");
			naMemoryResult = isNaN(naMemoryResult) ? 0 : naMemoryResult; //난수 체크
			document.getElementById("naMemory").value = naMemoryResult;
			
			$(".naMemoryData").text(naMemoryUseData+"MB / "+roundToTwo(naMemoryAllData)+"MB");
			if(Number(naMemoryResult) >= Number(logMaxPercentData)){
				$(".dashboard_na_memory_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".naMemoryData").css({"color":"#cb3e4b"});
				$(".naMemory").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_na_memory_error").text("");
				$(".naMemoryData").css({"color":"#3f3e3e"});
			}
			
			var naDiskResult = Math.floor((naDiskUseData / naDiskAllData) * 100);
			$(".naDisk").text(naDiskResult+"%");
			naDiskResult = isNaN(naDiskResult) ? 0 : naDiskResult; //난수 체크
			document.getElementById("naDisk").value = naDiskResult;

			$(".naDiskData").text(naDiskUseData+"GB / "+roundToTwo(naDiskAllData)+"GB");
			if(Number(naDiskResult) >= Number(logMaxPercentData)){
				$(".dashboard_na_disk_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".naDiskData").css({"color":"#cb3e4b"});
				$(".naDisk").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_na_disk_error").text("");
				$(".naDiskData").css({"color":"#3f3e3e"});
			}
			
			if(naStatusData > 0){ //정상
				$(".naProcessStatus > .state_li > .states").append("<p class='state_blue'></p><span>정상</span>");
			} else { //오류
				$(".naProcessStatus > .state_li > .states").append("<p class='state_red'></p><span>오류</span>");
			}
			
			if(naIntegrityData > 2){ //연결 오류
				$(".naIntegrityStatus > .state_li > .states").append("<p class='state_yellow'></p><span>연결 오류</span>");
			} else if (naIntegrityData > 1){ //실패
				$(".naIntegrityStatus > .state_li > .states").append("<p class='state_red'></p><span>실패</span>");
			} else { //성공
				$(".naIntegrityStatus > .state_li > .states").append("<p class='state_blue'></p><span>성공</span>");
			}
			
			var naStrlogData = naElasticUseDate+" / "+naElasticAvailDate;

			//테라바이트인 경우 처리
			if (naElasticUseDate.indexOf("tb") != -1 || naElasticUseDate.indexOf("TB") != -1){
				naElasticUseDate = parseFloat(naElasticUseDate) * 1000 + "TB";
			}
			if (naElasticAvailDate.indexOf("tb") != -1 || naElasticAvailDate.indexOf("TB") != -1){
				naElasticAvailDate = parseFloat(naElasticAvailDate) * 1000 + "TB";
			}
			
			naElasticUseDate = naElasticUseDate.substring(0,naElasticUseDate.length-2);
			naElasticAvailDate = naElasticAvailDate.substring(0,naElasticAvailDate.length-2);

			var naElasticResult = Math.floor((naElasticUseDate / naElasticAvailDate) * 100);
			naElasticResult = isNaN(parseInt(naElasticResult)) ? 0 :naElasticResult;
			$(".naLogData").text(naElasticResult+"%");
			$(".naLogData2").text(naStrlogData);
			
			if(Number(naElasticResult) >= Number(logMaxPercentData)){
				$(".dashboard_na_log_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
				$(".naLogData").css({"color":"#cb3e4b"});
				draw2(naElasticResult, ".naLogChart", "#cb3e4b");
			}
			else if(Number(naElasticResult) >= Number(logPercentData)){
				$(".dashboard_na_log_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
				$(".naLogData").css({"color":"#cb3e4b"});
				draw2(naElasticResult, ".naLogChart", "#cb3e4b");
			} else {
				draw2(naElasticResult, ".naLogChart", "#20a0d0");
				$(".dashboard_na_log_error").text("");
				$(".naLogData").css({"color":"#3f3e3e"});
			}
			
			if(Number(naCpuData) >= Number(logMaxPercentData) || Number(naDiskResult) >= Number(logMaxPercentData) || Number(naElasticResult) >= Number(logMaxPercentData)){
				$(".dashboard_na_error").text("기준을 초과한 포화 게이지가 존재합니다. 시스템을 확인해주세요.");
			} else {
				$(".dashboard_na_error").text("");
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
			$(".resultDiv > .state_li > .states").empty();
			$(".gcmStatusDiv > .state_li > .states").empty();
			$(".integrityStatus > .state_li > .states").empty();
			$(".naProcessStatus > .state_li > .states").empty();
			$(".naIntegrityStatus > .state_li > .states").empty();
			
			var cpu = responseData.inCpu.split("/");
			var memory = responseData.inMemory.split("/");
			var disk = responseData.inDisk.split("/");
			var elastic = responseData.elastic.split("/");
			
			var cpuData = cpu[0];
			var cpuTemperatureData = cpu[1];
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
			var inResult = responseData.inResult;
			
			//out
			var outCpu = responseData.outCpu.split("/");
			var outMemory = responseData.outMemory.split("/");
			var outDisk = responseData.outDisk.split("/");
			
			var outIntegrityData = responseData.outIntegrity;
			var outResult = responseData.outResult;
			var outCpuData = outCpu[0];
			var outCpuTemperatureData = outCpu[1];
			var outMemoryUseData = outMemory[1];
			var outMemoryAllData = outMemory[0];
			var outDiskUseData = outDisk[1];
			var outDiskAllData = outDisk[0];
			var inSudStatus = responseData.inSud;
			var outSudStatus = responseData.outSud;
			
			//na
			var naMemory = responseData.naMemory.split("/");
			var naDisk = responseData.naDisk.split("/");
			var naElastic = responseData.naElastic.split("/");
			var naCpuData = responseData.naCpu;
			var naStatusData = responseData.naStatus;
			var naIntegrityData = responseData.naIntegrity;
			
			var naMemoryUseData = naMemory[1];
			var naMemoryAllData = naMemory[0];
			var naDiskUseData = naDisk[1];
			var naDiskAllData = naDisk[0];
			var naElasticUseDate = naElastic[0];
			var naElasticAvailDate = naElastic[1];
			var naElasticAllDate = naElastic[2];
			
			
			$(".inCpuData").text(cpuData+"%");
			if(Number(cpuData) >= Number(logMaxPercentData)){
				$(".dashboard_in_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".inCpuData").css({"color":"#cb3e4b"});
				draw(cpuData,".inCpuChart","#cb3e4b",".inCpuData");
			} else {
				$(".dashboard_in_cpu_error").text("");
				$(".inCpuData").css({"color":"#3f3e3e"});
				draw(cpuData,".inCpuChart","#20a0d0",".inCpuData");
			}
			
			if(cpuTemperatureData == "0.0"){
				$(".inCpuTemperature").text("연결오류");
			} else if (Number(cpuTemperatureData) >= Number(logMaxPercentData)) {
				$(".dashboard_in_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".inCpuTemperature").text(cpuTemperatureData+"℃");
				$(".inCpuTemperature").css({"color":"#cb3e4b"});
				draw(cpuTemperatureData,".inCpuTemperatureChart","#cb3e4b",".inCpuTemperature");
			} else {
				$(".inCpuTemperature").text(cpuTemperatureData+"℃");
				$(".inCpuTemperature").css({"color":"#3f3e3e"});
				draw(cpuTemperatureData,".inCpuTemperatureChart","#a614a9",".inCpuTemperature");
			}

			var memoryResult = Math.floor((memoryUseData / memoryAllData) * 100);
			$(".inMemory").text(memoryResult+"%");
			memoryResult = isNaN(memoryResult) ? 0 : memoryResult; //난수 체크
			document.getElementById("inMemory").value = memoryResult;
			
			$(".inMemoryData").text(memoryUseData+"MB / "+roundToTwo(memoryAllData)+"MB");
			if(Number(memoryResult) >= Number(logMaxPercentData)){
				$(".dashboard_in_memory_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".inMemoryData").css({"color":"#cb3e4b"});
				$(".inMemory").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_in_memory_error").text("");
				$(".inMemoryData").css({"color":"#3f3e3e"});
			}
			
			var diskResult = Math.floor((diskUseData / diskAllData) * 100);
			$(".inDisk").text(diskResult+"%");
			diskResult = isNaN(diskResult) ? 0 : diskResult; //난수 체크
			document.getElementById("inDisk").value = diskResult;

			$(".inDiskData").text(diskUseData+"GB / "+roundToTwo(diskAllData)+"GB");
			if(Number(diskResult) >= Number(logMaxPercentData)){
				$(".dashboard_in_disk_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".inDiskData").css({"color":"#cb3e4b"});
				$(".inDisk").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_in_disk_error").text("");
				$(".inDiskData").css({"color":"#3f3e3e"});
			}
			
			if(integrityData > 2){ //연결 오류
				$(".integrityStatus > .inIntegrityStatus > .states").append("<span>내부</span><p class='state_yellow'></p>");
			} else if (integrityData > 1){ //실패
				$(".integrityStatus > .inIntegrityStatus > .states").append("<span>내부</span><p class='state_red'></p>");
			} else { //성공
				$(".integrityStatus > .inIntegrityStatus > .states").append("<span>내부</span><p class='state_blue'></p>");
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
			
			//out
			$(".outCpuData").text(outCpuData+"%");
			if(Number(outCpuData) >= Number(logMaxPercentData)){
				$(".dashboard_out_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".outCpuData").css({"color":"#cb3e4b"});
				draw(outCpuData,".outCpuChart","#cb3e4b",".outCpuData");
			} else {
				$(".dashboard_out_cpu_error").text("");
				$(".outCpuData").css({"color":"#3f3e3e"});
				draw(outCpuData,".outCpuChart","#20a0d0",".outCpuData");
			}
			
			if(outCpuTemperatureData == "0.0"){
				$(".outCpuTemperature").text("연결오류");
			} else if (Number(cpuTemperatureData) >= Number(logMaxPercentData)) {
				$(".dashboard_out_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".outCpuTemperature").text(outCpuTemperatureData+"℃");
				$(".outCpuTemperature").css({"color":"#cb3e4b"});
				draw(outCpuTemperatureData,".outCpuTemperatureChart","#cb3e4b",".outCpuTemperature");
			} else {
				$(".outCpuTemperature").text(outCpuTemperatureData+"℃");
				$(".outCpuTemperature").css({"color":"#3f3e3e"});
				draw(outCpuTemperatureData,".outCpuTemperatureChart","#a614a9",".outCpuTemperature");
			}
			
			var outMemoryResult = Math.floor((outMemoryUseData / outMemoryAllData) * 100);
			$(".outMemory").text(outMemoryResult+"%");
			outMemoryResult = isNaN(outMemoryResult) ? 0 : outMemoryResult; //난수 체크
			document.getElementById("outMemory").value = outMemoryResult;
			
			$(".outMemoryData").text(outMemoryUseData+"MB / "+roundToTwo(outMemoryAllData)+"MB");
			if(Number(outMemoryResult) >= Number(logMaxPercentData)){
				$(".dashboard_out_memory_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".outMemoryData").css({"color":"#cb3e4b"});
				$(".outMemory").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_out_memory_error").text("");
				$(".outMemoryData").css({"color":"#3f3e3e"});
			}

			var outDiskResult = Math.floor((outDiskUseData / outDiskAllData) * 100);
			$(".outDisk").text(outDiskResult+"%");
			outDiskResult = isNaN(outDiskResult) ? 0 : outDiskResult; //난수 체크
			document.getElementById("outDisk").value = outDiskResult;
			
			$(".outDiskData").text(outDiskUseData+"GB / "+roundToTwo(outDiskAllData)+"GB");
			if(Number(outDiskResult) >= Number(logMaxPercentData)){
				$(".dashboard_out_disk_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".outDiskData").css({"color":"#cb3e4b"});
				$(".outDisk").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_out_disk_error").text("");
				$(".outDiskData").css({"color":"#3f3e3e"});
			}
			
			if(inResult == "ok"){
				$(".resultDiv>.inResult>.states").append("<span>내부</span><p class='state_green'></p>");
			} else {
				$(".resultDiv>.inResult>.states").append("<span>내부</span><p class='state_red'></p>");
			}
			if(outResult=="ok"){
				$(".resultDiv>.outResult>.states").append("<span>외부</span><p class='state_green'></p>");
			} else {
				$(".resultDiv>.outResult>.states").append("<span>외부</span><p class='state_red'></p>");
			}

			if(inSudStatus == "true"){
				$(".gcmStatusDiv>.inSudStatus>.states").append("<span>내부</span><p class='state_green'></p>");
			} else {
				$(".gcmStatusDiv>.inSudStatus>.states").append("<span>내부</span><p class='state_red'></p>");
			}
			if(outSudStatus == "true"){
				$(".gcmStatusDiv>.outSudStatus>.states").append("<span>외부</span><p class='state_green'></p>");
			} else {
				$(".gcmStatusDiv>.outSudStatus>.states").append("<span>외부</span><p class='state_red'></p>");
			}
			
			if(outIntegrityData > 2){ //연결 오류
				$(".integrityStatus > .outIntegrityStatus > .states").append("<span>외부</span><p class='state_yellow'></p>");
			} else if (outIntegrityData > 1){ //실패
				$(".integrityStatus > .outIntegrityStatus > .states").append("<span>외부</span><p class='state_red'></p>");
			} else { //성공
				$(".integrityStatus > .outIntegrityStatus > .states").append("<span>외부</span><p class='state_blue'></p>");
			}
			
			/* na */
			$(".naCpuData").text(cpuData+"%");
			if(Number(naCpuData) >= Number(logMaxPercentData)){
				$(".dashboard_na_cpu_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".naCpuData").css({"color":"#cb3e4b"});
				draw2(cpuData, ".cpuChart", "#cb3e4b");
			} else {
				$(".dashboard_na_cpu_error").text("");
				$(".naCpuData").css({"color":"#3f3e3e"});
				draw2(naCpuData, ".naCpuChart", "#20a0d0");
			}

			var naMemoryResult = Math.floor((naMemoryUseData / naMemoryAllData) * 100);
			$(".naMemory").text(naMemoryResult+"%");
			naMemoryResult = isNaN(naMemoryResult) ? 0 : naMemoryResult; //난수 체크
			document.getElementById("naMemory").value = naMemoryResult;
			
			$(".naMemoryData").text(naMemoryUseData+"MB / "+roundToTwo(naMemoryAllData)+"MB");
			if(Number(naMemoryResult) >= Number(logMaxPercentData)){
				$(".dashboard_na_memory_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".naMemoryData").css({"color":"#cb3e4b"});
				$(".naMemory").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_na_memory_error").text("");
				$(".naMemoryData").css({"color":"#3f3e3e"});
			}
			
			var naDiskResult = Math.floor((naDiskUseData / naDiskAllData) * 100);
			$(".naDisk").text(naDiskResult+"%");
			naDiskResult = isNaN(naDiskResult) ? 0 : naDiskResult; //난수 체크
			document.getElementById("naDisk").value = naDiskResult;

			$(".naDiskData").text(naDiskUseData+"GB / "+roundToTwo(naDiskAllData)+"GB");
			if(Number(naDiskResult) >= Number(logMaxPercentData)){
				$(".dashboard_na_disk_error").text("게이지가 "+logMaxPercentData+"% 이상입니다.");
				$(".naDiskData").css({"color":"#cb3e4b"});
				$(".naDisk").css({"color":"#cb3e4b"});
			} else {
				$(".dashboard_na_disk_error").text("");
				$(".naDiskData").css({"color":"#3f3e3e"});
			}
			
			if(naStatusData > 0){ //정상
				$(".naProcessStatus > .state_li > .states").append("<p class='state_blue'></p><span>정상</span>");
			} else { //오류
				$(".naProcessStatus > .state_li > .states").append("<p class='state_red'></p><span>오류</span>");
			}
			
			if(naIntegrityData > 2){ //연결 오류
				$(".naIntegrityStatus > .state_li > .states").append("<p class='state_yellow'></p><span>연결 오류</span>");
			} else if (naIntegrityData > 1){ //실패
				$(".naIntegrityStatus > .state_li > .states").append("<p class='state_red'></p><span>실패</span>");
			} else { //성공
				$(".naIntegrityStatus > .state_li > .states").append("<p class='state_blue'></p><span>성공</span>");
			}
			
			var naStrlogData = naElasticUseDate+" / "+naElasticAvailDate;

			//테라바이트인 경우 처리
			if (naElasticUseDate.indexOf("tb") != -1 || naElasticUseDate.indexOf("TB") != -1){
				naElasticUseDate = parseFloat(naElasticUseDate) * 1000 + "TB";
			}
			if (naElasticAvailDate.indexOf("tb") != -1 || naElasticAvailDate.indexOf("TB") != -1){
				naElasticAvailDate = parseFloat(naElasticAvailDate) * 1000 + "TB";
			}
			
			naElasticUseDate = naElasticUseDate.substring(0,naElasticUseDate.length-2);
			naElasticAvailDate = naElasticAvailDate.substring(0,naElasticAvailDate.length-2);
			
			var naElasticResult = Math.floor((naElasticUseDate / naElasticAvailDate) * 100);
			naElasticResult = isNaN(parseInt(naElasticResult)) ? 0 :naElasticResult;
			$(".naLogData").text(naElasticResult+"%");
			$(".naLogData2").text(naStrlogData);
			
			if(Number(naElasticResult) >= Number(logMaxPercentData)){
				$(".dashboard_na_log_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
				$(".naLogData").css({"color":"#cb3e4b"});
				draw2(elasticResult, ".logChart", "#cb3e4b");
			}
			else if(Number(naElasticResult) >= Number(logPercentData)){
				$(".dashboard_na_log_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
				$(".naLogData").css({"color":"#cb3e4b"});
				draw2(naElasticResult, ".logChart", "#cb3e4b");
			} else {
				draw2(naElasticResult, ".logChart", "#20a0d0");
				$(".dashboard_na_log_error").text("");
				$(".naLogData").css({"color":"#3f3e3e"});
			}
			
			if(Number(naCpuData) >= Number(logMaxPercentData) || Number(naDiskResult) >= Number(logMaxPercentData) || Number(naElasticResult) >= Number(logMaxPercentData)){
				$(".dashboard_na_error").text("기준을 초과한 포화 게이지가 존재합니다. 시스템을 확인해주세요.");
			} else {
				$(".dashboard_na_error").text("");
			}
		}
	});
}

function draw(max, classname, colorname){
	$(classname).css({
        "background":"conic-gradient("+colorname+" 0% "+max+"%, rgba( 255, 255, 255, 0) "+max+"% 100%)",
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
        "background":"conic-gradient("+colorname+" 0% "+max+"%, rgba( 255, 255, 255, 0) "+max+"% 100%)",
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
			var inResult = responseData.inResult,
				outResult = responseData.outResult;
			
			alert("프로세스 수동 검사에 성공하였습니다. Reason >> 내부 : "+inResult+" \ 외부 : "+outResult);
			
			$(".resultDiv > .state_li > .states").empty();
			
			if(inResult == "success"){
				$(".resultDiv>.inResult>.states").append("<span>내부</span><p class='state_green'></p>");
			}else{
				$(".resultDiv>.inResult>.states").append("<span>내부</span><p class='state_red'></p>");
			}
			if(outResult=="success"){
				$(".resultDiv>.outResult>.states").append("<span>외부</span><p class='state_green'></p>");
			}else{
				$(".resultDiv>.outResult>.states").append("<span>외부</span><p class='state_red'></p>");
			}
		}
	});
}