<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<style>
		#chart {
	      max-width: 600px;
	      max-height: 400px;
	    }
	</style>
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
		<script src="/js/include/d3.v4.min.js"></script>
		<script src="/js/main/dashboard.js"></script>
	</head>
	<body>
		<div class="wrapper">
			<aside class="main-sidebar">
				<jsp:include page="/WEB-INF/includes/header.jsp" flush="false">
					<jsp:param name="page" value="dashboard"/>
				</jsp:include>
			</aside>
			
			<%@ include file="/WEB-INF/includes/info.jsp" %>
			
			<div class="content-wrapper" style="overflow: hidden;">
				<section class="left-content">
					<div class="dashboardMargin">
						<h3 class="box-title box-title2">${msgs.TX225}<img src="/img/icon-high.png"/></h3>
						<hr class="dashboard-hr"/>
						<div>
							<p class="dashboard_subTitle2">${msgs.DS009}</p>
							<div class="dashboardSectionDiv">
								<ul class="dashboardConnDiv">
									<li>
										<p class="connTitle">${msgs.TX033}</p>
										<p class="connCount connTotal"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.TX175}${msgs.TX126}</p>
										<p class="connCount connIp"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.TX091}${msgs.TX126}</p>
										<p class="connCount connMac"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.DS010}${msgs.TX126}</p>
										<p class="connCount connVirus"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.TX107}${msgs.TX126}</p>
										<p class="connCount connProtocol"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.DS011}</p>
										<p class="connCount connSocket"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.DS012}</p>
										<p class="connCount connEtc"></p>
									</li>
								</ul>								
							</div>
						</div>
						
						<div>
							<p class="dashboard_subTitle2">${msgs.DS013}</p>
							<div class="dashboardSectionDiv">							
								<div id="chart"></div>
							</div>
						</div>
						
						<div>
							<p class="dashboard_subTitle2">${msgs.DS014}</p>
							<ul id="chartUl">
								<li><p class=top_cds></p>${msgs.MN034}</li>
								<li><p class="top_na"></p>${msgs.MN035}</li>
							</ul>
							
							<div class="dashboardSectionDiv dashboardSectionDiv2">
								<!-- 상태 -->
								<!-- <ul class="dashboardStatusUl">
									<li><p class=top_green></p>성공</li>
									<li><p class="top_yellow"></p>연결오류</li>
									<li><p class="top_red"></p>실패</li>
								</ul> -->
								
								<ul class="dashboardStatusDiv">
									<li>
										<div class="dashboardStatus">
											<ul>
												<li>${msgs.DS015}<span id="dashboardRestart" class="iconBtn restartBtn" onclick="serviceRestartBtn('0')"></span></li>
												<li class="cdsInResult"><div class="states"></div></li>
												<li class="naInResult"><div class="states"></div></li>
											</ul>
										</div>
									</li>
									<li>
										<div class="dashboardStatus">
											<ul>
												<li>${msgs.DS016}</li>
												<li class="cdsInIntegrityStatus"><div class="states"></div></li>
												<li class="naInIntegrityStatus"><div class="states"></div></li>
											</ul>
										</div>
									</li>
								</ul>
							
								<div class="chartDiv">
									<ul>
										<li id="chartFirstDiv">
											<!-- CPU -->
											<div class="dashboardStatus">
												<p class="chartBackText">${msgs.DS005}</p>
												<div id="cpuChart"></div>
												
												<p class="dashboard_in_cpu_error"></p>
											</div>
										</li>
										<!-- DISK -->
										<li class="dashboardDiskDiv inDiskDiv">
											<div class="dashboardStatus">
												<p class="dashboardChartTitle">${msgs.DS007}</p>
												<div id="diskChart"></div>
												<div id="diskChart2"></div>
												<div class="dashboardDiskTextDiv inDiskTextDiv">
													<p class="cdsDisk"></p>
													<p class="naDisk"></p>
												</div>
												
												<p class="dashboard_in_disk_error"></p>
											</div>
										</li>
									</ul>
									
									<ul>
										<li id="chartFirstDiv">
											<!-- MEMORY -->
											<div class="dashboardStatus">
												<p class="chartBackText">${msgs.DS006}</p>
												<div id="memChart"></div>
												
												<p class="dashboard_in_memory_error"></p>
											</div>
										</li>
										<!-- LOG -->
										<li class="dashboardDiskDiv logDiv">
											<div class="dashboardStatus">
												<p class="dashboardChartTitle">${msgs.DS008}</p>
												<div id="logChart"></div>
												<div id="logChart2"></div>
												<div class="dashboardDiskTextDiv logTextDiv">
													<p class="cdsLog"></p>
													<p class="naLog"></p>
												</div>
												
												<p class="dashboard_log_error"></p>
											</div>
										</li>
									</ul>
								</div>
							</div>
						</div>
					</div>
				</section>
				
				<!-- 외부 -->
				<section class="right-content">
					<div class="dashboardMargin">
						<h3 class="box-title box-title2">${msgs.TX226}<img src="/img/icon-normal.png"/></h3>
						<hr class="dashboard-hr"/>
						<div>
							<p class="dashboard_subTitle2">${msgs.DS009}</p>
							<div class="dashboardSectionDiv">
								<ul class="dashboardConnDiv">
									<li>
										<p class="connTitle">${msgs.TX033}</p>
										<p class="connCount outConnTotal"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.TX175}${msgs.TX126}</p>
										<p class="connCount outConnIp"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.TX091}${msgs.TX126}</p>
										<p class="connCount outConnMac"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.DS010}${msgs.TX126}</p>
										<p class="connCount outConnVirus"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.TX107}${msgs.TX126}</p>
										<p class="connCount outConnProtocol"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.DS011}</p>
										<p class="connCount outConnSocket"></p>
									</li>
									<li>
										<p class="connTitle">${msgs.DS012}</p>
										<p class="connCount outConnEtc"></p>
									</li>
								</ul>								
							</div>
						</div>
						
						<div>
							<p class="dashboard_subTitle2">${msgs.DS013}</p>
							<div class="dashboardSectionDiv">
								<div id="outChart"></div>
							</div>
						</div>
						
						<div>
							<p class="dashboard_subTitle2">${msgs.DS014}</p>
							<ul id="chartUl">
								<li><p class=top_cds></p>범용보안통제서버</li>
								<li><p class="top_na"></p>체계연동통제서버</li>
							</ul>
						
						
							<div class="dashboardSectionDiv dashboardSectionDiv2">
								<!-- 상태 -->
								<!-- <ul class="dashboardStatusUl">
									<li><p class=top_green></p>성공</li>
									<li><p class="top_yellow"></p>연결오류</li>
									<li><p class="top_red"></p>실패</li>
								</ul> -->
								
								<ul class="dashboardStatusDiv">
									<li>
										<div class="dashboardStatus">
											<ul>
												<li>${msgs.DS015}<span id="dashboardRestart" class="iconBtn restartBtn2" onclick="serviceRestartBtn('3')"></span></li>
												<li class="cdsOutResult"><div class="states"></div></li>
												<li class="naOutResult"><div class="states"></div></li>
											</ul>
										</div>
									</li>
									<li>
										<div class="dashboardStatus">
											<ul>
												<li>${msgs.DS016}</li>
												<li class="cdsOutIntegrityStatus"><div class="states"></div></li>
												<li class="naOutIntegrityStatus"><div class="states"></div></li>
											</ul>
										</div>
									</li>
								</ul>
								
								<div class="chartDiv outChartDiv">
									<ul>
										<li id="chartFirstDiv">
											<!-- CPU -->
											<div class="dashboardStatus">
												<p class="chartBackText">${msgs.DS005}</p>
												<div id="outCpuChart"></div>
												
												<p class="dashboard_out_cpu_error"></p>
											</div>
										</li>
										<!-- DISK -->
										<li class="dashboardDiskDiv inDiskDiv">
											<div class="dashboardStatus">
												<p class="dashboardChartTitle2">${msgs.DS007}</p>
												<div id="outDiskChart"></div>
												<div id="outDiskChart2"></div>
												<div class="dashboardDiskTextDiv outDiskTextDiv">
													<p class="cdsDisk"></p>
													<p class="naDisk"></p>
												</div>
												
												<p class="dashboard_out_disk_error"></p>
											</div>
										</li>
									</ul>
									
									<ul>
										<li id="chartFirstDiv">
											<!-- MEMORY -->
											<div class="dashboardStatus">
												<p class="chartBackText">${msgs.DS006}</p>
												<div id="outMemChart"></div>
												
												<p class="dashboard_out_memory_error"></p>
											</div>
										</li>
										
										<li class="dashboardDiskDiv inDiskDiv"></li>
									</ul>
								</div>
							</div>
						</div>
					</div>
				</section>
			</div>
			
			<!-- 재기동 Modal -->
			<div class="modal fade" id="serviceRestartModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">${msgs.DI001}</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice_help.png" />
			      	<p class="modalSyncMsg">${msgs.DI069}</p>
			      	<ul class="modalSyncSubMsgDiv">
			      		<li class="modalSyncSubMsg">* ${msgs.DI070}</li>
			      	</ul>
			      	<div class="selectRestoreDiv">
			      		<input type="checkbox" id="selectRestartCds" name="selectDashboardRestart" value="1"><label for="selectRestartCds">${msgs.MN034}</label>
     					<input type="checkbox" id="selectRestartNa" name="selectDashboardRestart" value="2"><label for="selectRestartNa" style="display: none;">${msgs.MN035}</label>
			      	</div>
			      	<hr class="modal-hr2"/>
			      	<input class="form-control modalInput" type="hidden" id="modalServiceRestartType" name="modalServiceRestartType" />
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" onclick="modalRestartBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
	<script type= "text/javascript">
		var lineArr = [], cpuArr = [], memArr = [], diskArr = [], logArr = [];
		var outLineArr = [], outCpuArr = [], outMemArr = [], outDiskArr = [];
	    var MAX_LENGTH = 60*5; //시간 조정
	    var MAX_LENGTH2 = 150;
	    var duration = 1000;
	    var chart = realTimeLineChart(), cpuChart = realTimeLineChart2(), memChart = realTimeLineChart3(), diskChart = realTimePieChart(), logChart = realTimePieChart2();
	    var outChart = realTimeLineOutChart(), outCpuChart = realTimeLineOutChart2(naPairmode), outMemChart = realTimeLineOutChart3(naPairmode), outDiskChart = realTimePieOutChart(naPairmode);

	    function randomNumberBounds(min, max) {
			return Math.floor(Math.random() * max) + min;
	    }

	    function seedData() {
			var now = new Date();
			for (var i = 0; i < MAX_LENGTH2; ++i) {
				cpuArr.push({
					time: new Date(now.getTime() - ((MAX_LENGTH2 - i) * duration)),
					cdsCpu: 0,
					naCpu: 0
				});
				
				memArr.push({
					time: new Date(now.getTime() - ((MAX_LENGTH2 - i) * duration)),
					cdsMemory: 0,
					naMemory: 0
				});
				
				outCpuArr.push({
					time: new Date(now.getTime() - ((MAX_LENGTH2 - i) * duration)),
					outCdsCpu: 0,
					outNaCpu: 0
				});
				
				outMemArr.push({
					time: new Date(now.getTime() - ((MAX_LENGTH2 - i) * duration)),
					outCdsMemory: 0,
					outNaMemory: 0
				});
			}
			
			for (var i = 0; i < MAX_LENGTH; ++i) {
				lineArr.push({
					time: new Date(now.getTime() - ((MAX_LENGTH - i) * duration)),
					tcp: 0,
					udp: 0
				});
				
				outLineArr.push({
					time: new Date(now.getTime() - ((MAX_LENGTH - i) * duration)),
					tcp: 0,
					udp: 0
				});
			}
			
			diskArr.push({
				cdsDisk: 0,
				naDisk: 0
			});
			
			outDiskArr.push({
				outCdsDisk: 0,
				outNaDisk: 0
			});
			
			logArr.push({
				cdsElastic: 0,
				naElastic: 0
			});
			
			//pie chart 최초 호출. 데이터 로딩 전 차트 생성.
			d3.select("#diskChart").datum(diskArr).call(diskChart);
			d3.select("#logChart").datum(logArr).call(logChart);
			d3.select("#outDiskChart").datum(outDiskArr).call(outDiskChart);
	    }

	    function updateData() {
	    	var dataObj = {
	    		naPairmode: naPairmode
			}
	    	
	    	$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/getSessionCount",
				data: JSON.stringify(dataObj),
				type: "POST",
				cache: false,
				dataType: "json",
				error: function(e){
					console.log("getSessionCount err : "+e.responseText);
				},
				success: function(responseData) {
					//console.log(responseData);
					
					var inTcp = responseData.inTcp, inUdp = responseData.inUdp;
					var outTcp = responseData.outTcp, outUdp = responseData.outUdp;
					
					var cpu = responseData.cdsInCpu.split("/");
					var memory = responseData.cdsInMemory.split("/");
					var disk = responseData.cdsInDisk.split("/");
					var cdsElastic = responseData.cdsElastic;
					var cpuData = cpu[0];
					var memoryUseData = memory[1], memoryAllData = memory[0];
					var diskUseData = disk[1], diskAllData = disk[0];
					
					var memoryResult = Math.floor((memoryUseData / memoryAllData) * 100);
					var diskResult = Math.floor((diskUseData / diskAllData) * 100);
					
					//na
					var naCpu = responseData.inCpu.split("/");
					var naMemory = responseData.inMemory.split("/");
					var naDisk = responseData.inDisk.split("/");
					var naElastic = responseData.elastic;
					var naCpuData = naCpu[0];
					var naMemoryUseData = naMemory[1], naMemoryAllData = naMemory[0];
					var naDiskUseData = naDisk[1], naDiskAllData = naDisk[0];
					
					var naMemoryResult = Math.floor((naMemoryUseData / naMemoryAllData) * 100);
					var naDiskResult = Math.floor((naDiskUseData / naDiskAllData) * 100);
					
					//out
					var outCpu = responseData.outCpu.split("/");
					var outMemory = responseData.outMemory.split("/");
					var outDisk = responseData.outDisk.split("/");
					var outCpuData = outCpu[0];
					var outMemoryUseData = outMemory[1], outMemoryAllData = outMemory[0];
					var outDiskUseData = outDisk[1], outDiskAllData = outDisk[0];
					
					var outMemoryResult = Math.floor((outMemoryUseData / outMemoryAllData) * 100);
					var outDiskResult = Math.floor((outDiskUseData / outDiskAllData) * 100);
					
					//out na
					var outNaCpu = responseData.naOutCpu.split("/");
					var outNaMemory = responseData.naOutMemory.split("/");
					var outNaDisk = responseData.naOutDisk.split("/");
					var outNaCpuData = outNaCpu[0];
					var outNaMemoryUseData = outNaMemory[1], outNaMemoryAllData = outNaMemory[0];
					var outNaDiskUseData = outNaDisk[1], outNaDiskAllData = outNaDisk[0];
					
					var outNaMemoryResult = Math.floor((outNaMemoryUseData / outNaMemoryAllData) * 100);
					var outNaDiskResult = Math.floor((outNaDiskUseData / outNaDiskAllData) * 100);
					
					var logPercentData = responseData.logPercent;
					var logMaxPercentData = responseData.logMaxPercent;
					
					//난수 체크
					memoryResult = isNaN(memoryResult) ? 0 : memoryResult;
					diskResult = isNaN(diskResult) ? 0 : diskResult;
					naMemoryResult = isNaN(naMemoryResult) ? 0 : naMemoryResult;
					naDiskResult = isNaN(naDiskResult) ? 0 : naDiskResult;
					outMemoryResult = isNaN(outMemoryResult) ? 0 : outMemoryResult;
					outDiskResult = isNaN(outDiskResult) ? 0 : outDiskResult;
					outNaMemoryResult = isNaN(outNaMemoryResult) ? 0 : outNaMemoryResult;
					outNaDiskResult = isNaN(outNaDiskResult) ? 0 : outNaDiskResult;
					
					tcp = inTcp;
					udp = inUdp;
					cdsCpu = cpuData;
					naCpu = naCpuData;
					cdsMemory = memoryResult;
					naMemory = naMemoryResult;
					cdsDisk = diskResult;
					naDisk = naDiskResult;
					
					opTcp = outTcp;
					opUdp = outUdp;
					outCdsCpu = outCpuData;
					outNaCpu = outNaCpuData;
					outCdsMemory = outMemoryResult;
					outNaMemory = outNaMemoryResult;
					outCdsDisk = outDiskResult;
					outNaDisk = outNaDiskResult;
					
					var now = new Date();
					var lineData = {
						time: now,
						//tcp: randomNumberBounds(0, 5000),
						//udp: randomNumberBounds(0, 1000)
						tcp: tcp,
						udp: udp
					};
					var cpuData = {
						time: now,
						cdsCpu: cdsCpu,
						naCpu: naCpu
					};
					var memData = {
						time: now,
						cdsMemory: cdsMemory,
						naMemory: naMemory
					};
					var diskData = {
						cdsDisk: cdsDisk,
						naDisk: naDisk
					};
					var logData = {
						cdsElastic: cdsElastic,
						naElastic: naElastic
					};
					
					var outLineData = {
						time: now,
						//tcp: randomNumberBounds(0, 100),
						//udp: randomNumberBounds(0, 1500)
						tcp: opTcp,
						udp: opUdp
					};
					var outCpuData = {
						time: now,
						outCdsCpu: outCdsCpu,
						outNaCpu: outNaCpu
					};
					var outMemData = {
						time: now,
						outCdsMemory: outCdsMemory,
						outNaMemory: outNaMemory
					};
					var outDiskData = {
						outCdsDisk: outCdsDisk,
						outNaDisk: outNaDisk
					};
					
					lineArr.push(lineData);
					cpuArr.push(cpuData);
					memArr.push(memData);
					diskArr.push(diskData);
					logArr.push(logData);
					
					outLineArr.push(outLineData);
					outCpuArr.push(outCpuData);
					outMemArr.push(outMemData);
					outDiskArr.push(outDiskData);
					
					if (lineArr.length > 30) {
						lineArr.shift();
					}
					if (cpuArr.length > 30) {
						cpuArr.shift();
					}
					if (memArr.length > 30) {
						memArr.shift();
					}
					if (diskArr.length == 2) {
						diskArr.shift();
					}
					if (logArr.length == 2) {
						logArr.shift();
					}
					
					if (outLineArr.length > 30) {
						outLineArr.shift();
					}
					if (outCpuArr.length > 30) {
						outCpuArr.shift();
					}
					if (outMemArr.length > 30) {
						outMemArr.shift();
					}
					if (outDiskArr.length == 2) {
						outDiskArr.shift();
					}
					
					d3.select("#chart").datum(lineArr).call(chart);
					d3.select("#cpuChart").datum(cpuArr).call(cpuChart);
					d3.select("#memChart").datum(memArr).call(memChart);
					d3.select("#diskChart").datum(diskArr).call(diskChart);
					d3.select("#logChart").datum(logArr).call(logChart);
					
					d3.select("#outChart").datum(outLineArr).call(outChart);
					d3.select("#outCpuChart").datum(outCpuArr).call(outCpuChart);
					d3.select("#outMemChart").datum(outMemArr).call(outMemChart);
					d3.select("#outDiskChart").datum(outDiskArr).call(outDiskChart);
					
					//로그 임계, 포화 이상
					if(Number(cdsElastic) >= Number(logMaxPercentData) || Number(naElastic) >= Number(logMaxPercentData)){
						$(".dashboard_log_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
						
						if(Number(cdsElastic) >= Number(logMaxPercentData) && Number(naElastic) >= Number(logMaxPercentData)) {
							$(".cdsLog").css({"color":"#cb3e4b"});
							$(".naLog").css({"color":"#cb3e4b"});
						} else if (Number(cdsElastic) >= Number(logMaxPercentData)){
							$(".cdsLog").css({"color":"#cb3e4b"});
						} else {
							$(".naLog").css({"color":"#cb3e4b"});
						}
					} else if(Number(cdsElastic) >= Number(logPercentData) || Number(naElastic) >= Number(logPercentData)){
						$(".dashboard_log_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
						
						if(Number(cdsElastic) >= Number(logPercentData) && Number(naElastic) >= Number(logPercentData)) {
							$(".cdsLog").css({"color":"#cb3e4b"});	
							$(".naLog").css({"color":"#cb3e4b"});
						} else if (Number(cdsElastic) >= Number(logPercentData)){
							$(".cdsLog").css({"color":"#cb3e4b"});
						} else {
							$(".naLog").css({"color":"#cb3e4b"});
						}
					} else {
						$(".dashboard_log_error").text("");
					}
					
					//디스크 임계, 포화 이상 H
					if(Number(cdsDisk) >= Number(logMaxPercentData) || Number(naDisk) >= Number(logMaxPercentData)){
						$(".dashboard_in_disk_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
						
						if(Number(cdsDisk) >= Number(logMaxPercentData) && Number(naDisk) >= Number(logMaxPercentData)) {
							$(".inDiskTextDiv > .cdsDisk").css({"color":"#cb3e4b"});
							$(".inDiskTextDiv > .naDisk").css({"color":"#cb3e4b"});
						} else if (Number(cdsDisk) >= Number(logMaxPercentData)){
							$(".inDiskTextDiv > .cdsDisk").css({"color":"#cb3e4b"});
						} else {
							$(".inDiskTextDiv > .naDisk").css({"color":"#cb3e4b"});
						}
					} else if(Number(cdsDisk) >= Number(logPercentData) || Number(naDisk) >= Number(logPercentData)){
						$(".dashboard_in_disk_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
						
						if(Number(cdsDisk) >= Number(logPercentData) && Number(naDisk) >= Number(logPercentData)) {
							$(".inDiskTextDiv > .cdsDisk").css({"color":"#cb3e4b"});	
							$(".inDiskTextDiv > .naDisk").css({"color":"#cb3e4b"});
						} else if (Number(cdsDisk) >= Number(logPercentData)){
							$(".inDiskTextDiv > .cdsDisk").css({"color":"#cb3e4b"});
						} else {
							$(".inDiskTextDiv > .naDisk").css({"color":"#cb3e4b"});
						}
					} else {
						$(".dashboard_in_disk_error").text("");
					}
					
					//디스크 임계, 포화 이상 N
					if(Number(cdsDisk) >= Number(logMaxPercentData) || Number(naDisk) >= Number(logMaxPercentData)){
						$(".dashboard_out_disk_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
						
						if(Number(cdsDisk) >= Number(logMaxPercentData) && Number(naDisk) >= Number(logMaxPercentData)) {
							$(".outDiskTextDiv > .cdsDisk").css({"color":"#cb3e4b"});
							$(".outDiskTextDiv > .naDisk").css({"color":"#cb3e4b"});
						} else if (Number(cdsDisk) >= Number(logMaxPercentData)){
							$(".outDiskTextDiv > .cdsDisk").css({"color":"#cb3e4b"});
						} else {
							$(".outDiskTextDiv > .naDisk").css({"color":"#cb3e4b"});
						}
					} else if(Number(cdsDisk) >= Number(logPercentData) || Number(naDisk) >= Number(logPercentData)){
						$(".dashboard_out_disk_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
						
						if(Number(cdsDisk) >= Number(logPercentData) && Number(naDisk) >= Number(logPercentData)) {
							$(".outDiskTextDiv > .cdsDisk").css({"color":"#cb3e4b"});
							$(".outDiskTextDiv > .naDisk").css({"color":"#cb3e4b"});
						} else if (Number(cdsDisk) >= Number(logPercentData)){
							$(".outDiskTextDiv > .cdsDisk").css({"color":"#cb3e4b"});
						} else {
							$(".outDiskTextDiv > .naDisk").css({"color":"#cb3e4b"});
						}
					} else {
						$(".dashboard_out_disk_error").text("");
					}
					
					//cpu 임계, 포화 이상 H
					if(Number(cdsCpu) >= Number(logMaxPercentData) || Number(naCpu) >= Number(logMaxPercentData)){
						$(".dashboard_in_cpu_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
					} else if(Number(cdsCpu) >= Number(logPercentData) || Number(naCpu) >= Number(logPercentData)){
						$(".dashboard_in_cpu_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
					} else {
						$(".dashboard_in_cpu_error").text("");
					}
					
					//cpu 임계, 포화 이상 N
					if(Number(outCdsCpu) >= Number(logMaxPercentData) || Number(outNaCpu) >= Number(logMaxPercentData)){
						$(".dashboard_out_cpu_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
					} else if(Number(outCdsCpu) >= Number(logPercentData) || Number(outNaCpu) >= Number(logPercentData)){
						$(".dashboard_out_cpu_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
					} else {
						$(".dashboard_out_cpu_error").text("");
					}
					
					//memory 임계, 포화 이상 H
					if(Number(cdsMemory) >= Number(logMaxPercentData) || Number(naMemory) >= Number(logMaxPercentData)){
						$(".dashboard_in_memory_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
					} else if(Number(cdsMemory) >= Number(logPercentData) || Number(naMemory) >= Number(logPercentData)){
						$(".dashboard_in_memory_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
					} else {
						$(".dashboard_in_memory_error").text("");
					}
					
					//memory 임계, 포화 이상 N
					if(Number(outCdsMemory) >= Number(logMaxPercentData) || Number(outNaMemory) >= Number(logMaxPercentData)){
						$(".dashboard_out_memory_error").text("게이지가 포화 기준 "+logMaxPercentData+"% 이상입니다.");
					} else if(Number(outCdsMemory) >= Number(logPercentData) || Number(outNaMemory) >= Number(logPercentData)){
						$(".dashboard_out_memory_error").text("게이지가 임계 기준 "+logPercentData+"% 이상입니다.");
					} else {
						$(".dashboard_out_memory_error").text("");
					}
				}
			});
	    }

	    function resize() {
			if (d3.select("#chart svg").empty()) {
				return;
			}
			chart.width(+d3.select("#chart").style("width").replace(/(px)/g, ""));
			d3.select("#chart").call(chart);
			
			if (d3.select("#outChart svg").empty()) {
				return;
			}
			outChart.width(+d3.select("#outChart").style("width").replace(/(px)/g, ""));
			d3.select("#outChart").call(outChart);
			
			if (d3.select("#cpuChart svg").empty()) {
				return;
			}
			cpuChart.width(+d3.select("#cpuChart").style("width").replace(/(px)/g, ""));
			d3.select("#cpuChart").call(cpuChart);
			
			if (d3.select("#memChart svg").empty()) {
				return;
			}
			memChart.width(+d3.select("#memChart").style("width").replace(/(px)/g, ""));
			d3.select("#memChart").call(memChart);
			
			if (d3.select("#outCpuChart svg").empty()) {
				return;
			}
			outCpuChart.width(+d3.select("#outCpuChart").style("width").replace(/(px)/g, ""));
			d3.select("#outCpuChart").call(outCpuChart);
			
			if (d3.select("#outMemChart svg").empty()) {
				return;
			}
			outMemChart.width(+d3.select("#outMemChart").style("width").replace(/(px)/g, ""));
			d3.select("#outMemChart").call(outMemChart);
		}

		document.addEventListener("DOMContentLoaded", function() {
			seedData();
			window.setInterval(updateData, 1000);
			d3.select("#chart").datum(lineArr).call(chart);
			d3.select("#cpuChart").datum(cpuArr).call(cpuChart);
			d3.select("#memChart").datum(memArr).call(memChart);
			
			d3.select("#outChart").datum(outLineArr).call(outChart);
			d3.select("#outCpuChart").datum(outCpuArr).call(outCpuChart);
			d3.select("#outMemChart").datum(outMemArr).call(outMemChart);
			
			d3.select(window).on('resize', resize);
	    });
	</script>
</html>