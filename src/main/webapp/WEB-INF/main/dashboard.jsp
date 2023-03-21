<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<html>
	<meta http-equiv="Content-Type" content="text/html; charset=UTF-8" />
	<head>
		<meta name="_csrf" content="${_csrf.token}"/>
		<%@include file="/WEB-INF/includes/common.jsp"%>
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
				<section class="content">
					<div class="box-body">
                       	<div class="content">
                       		<h3 class="box-title box-title2">범용보안통제장비</h3>
                       		<p class="dashboard_error"></p>
                       		<br/>
                        	<div class="systemStatus1 systemStatus">
                        		<div class="dashboardDiv">
									<div class="title">
									     <span class="dashboard_title">내부시스템</span>
									     <span class="dashboard_subTitle">in system</span>
									</div>
									
									<div class="dashboardCpuDiv">
										<p class="dashboardDivSubTitle">CPU<span class="dashboard_in_cpu_error"></span></p>
										<div class="cpuSubDiv">
											<div class="cpuDiv">
												<div class="cpuChartBack"></div>
												<div class="pie-chart cpuChart inCpuChart">
													<div class="dashboardText">
														<p class='dashboardData inCpuData'></p>
													</div>
												</div>
												<p class="cpuSubTitle">사용량</p>
											</div>
											
											<div class="cpuDiv">
												<div class="cpuTemperatureChartBack"></div>
												<div class="pie-chart cpuChart inCpuTemperatureChart">
													<div class="dashboardText">
														<p class='dashboardData inCpuTemperature'></p>
													</div>
												</div>
												<p class="cpuSubTitle">온도</p>
											</div>
										</div>
									</div>
									
									
									<div class="dashboardSubdiv">
										<div class="dashboardMemoryDiv">
											<p class="memoryTitle">MEMORY<span class="dashboard_in_memory_error"></span></p>
											<progress value="0" max="100" id="inMemory"></progress>
											<p class="dashboardData inMemory"></p>
											
											<div class="chartTextDiv">
												<p class="memoryData inMemoryData"></p>
											</div>
										</div>
										
							    		<div class="dashboardSubdiv dashboardDiskDiv">
							    			<p class="diskTitle">DISK<span class="dashboard_in_disk_error"></span></p>
											<progress value="0" max="100" id="inDisk"></progress>
											<p class="dashboardData inDisk"></p>
											
											<div class="chartTextDiv">
												<p class="diskData inDiskData"></p>
											</div>
						    			</div>
									</div>
								</div>
                        	</div>

                        	<div class="systemStatus2 systemStatus">
                        		<div class="dashboardDiv">
									<div class="title">
									     <span class="dashboard_title">외부시스템</span>
									     <span class="dashboard_subTitle">out system</span>
									</div>

									<div class="dashboardCpuDiv">
										<p class="dashboardDivSubTitle">CPU<span class="dashboard_out_cpu_error"></span></p>
										<div class="cpuSubDiv">
											<div class="cpuDiv">
												<div class="cpuChartBack"></div>
												<div class="pie-chart cpuChart outCpuChart">
													<div class="dashboardText">
														<p class='dashboardData outCpuData'></p>
													</div>
												</div>
												<p class="cpuSubTitle">사용량</p>
											</div>
											
											<div class="cpuDiv">
												<div class="cpuTemperatureChartBack"></div>
												<div class="pie-chart cpuChart outCpuTemperatureChart">
													<div class="dashboardText">
														<p class='dashboardData outCpuTemperature'></p>
													</div>
												</div>
												<p class="cpuSubTitle">온도</p>
											</div>
										</div>
									</div>
									
									<div class="dashboardSubdiv">
										<div class="dashboardMemoryDiv">
											<p class="memoryTitle">MEMORY<span class="dashboard_out_memory_error"></span></p>
											<progress value="0" max="100" id="outMemory"></progress>
											<p class="dashboardData outMemory"></p>
											
											<div class="chartTextDiv">
												<p class="memoryData outMemoryData"></p>
											</div>
										</div>
										
							    		<div class="dashboardSubdiv dashboardDiskDiv">
							    			<p class="diskTitle">DISK<span class="dashboard_out_disk_error"></span></p>
												<progress value="0" max="100" id="outDisk"></progress>
												<p class="dashboardData outDisk"></p>
											
											<div class="outchartTextDiv">
												<p class="diskData outDiskData"></p>
											</div>
						    			</div>
									</div>
								</div>
                        	</div>

                   			<div class="totalStatus">
								<div class="dashboardSystemDiv">
									<div class="dashboard_title">
										<p class="dashboard_title"><c:out value="${systemList.systemName}" /></p>
									</div>
									
									<div class="dashboardSystemSubDiv dashboardSubFirstDiv">
										<div class="title">
											<span class="dashboard_title">동작상태</span>
											
											<ul>
												<li><p class="top_green"></p>on</li>
												<li><p class="top_red"></p>off</li>
											</ul>
											
											<!-- <p class="processChkBtn">수동검사</p> -->
										</div>
										
										<ul class="lealtime_state resultDiv">
											<li class="state_li inResult">
												<div class="states"></div>
											</li>
											
											<li class="state_li outResult">
												<div class="states"></div>
											</li>
										</ul>
									</div>
									
									<div class="dashboardSystemSubDiv">
										<div class="title">
											<span class="dashboard_title">보안저장매체 상태</span>
											
											<ul>
												<li><p class="top_green"></p>on</li>
												<li><p class="top_red"></p>off</li>
											</ul>
										</div>
										
										<ul class="lealtime_state gcmStatusDiv">
											<li class="state_li inSudStatus">
												<div class="states"></div>
											</li>
											
											<li class="state_li outSudStatus">
												<div class="states"></div>
											</li>
										</ul>
									</div>
									
									<div class="dashboardSystemSubDiv">
										<div class="title">
											<span class="dashboard_title">무결성 검증 결과</span>
											
											<ul>
												<li><p class=top_blue></p>성공</li>
												<li style="margin-right: 15px;"><p class="top_yellow"></p>연결오류</li>
												<li><p class="top_red"></p>실패</li>
											</ul>
										</div>
										
										<ul class="lealtime_state integrityStatus">
											<li class="state_li inIntegrityStatus">
												<div class="states"></div>
											</li>
											
											<li class="state_li outIntegrityStatus">
												<div class="states"></div>
											</li>
										</ul>
									</div>
									
									<div class="dashboardSystemSubDiv">
										<div class="title">
											<span class="dashboard_title">로그 포화도</span>
											<p class="dashboard_log_error"></p>
										</div>
										
										<ul>
											<li class="dashboardElasticSubdiv dashboardCdsElasticSubdiv">
												<div style="margin-left: 0px;">
													<div class="chartBack"></div>
													<div class="pie-chart logChart"><span class="chartText"></span></div>
													
													<div class="chartTextDiv chartTextDiv2" style="width: 60%;">
														<p class="logTitle">LOG</p>
														<p class="logData"></p>
														<p class="logData2"></p>
													</div>
												</div>
											</li>
										</ul>
									</div>
								</div>
                   			</div>
                   			
                   			<!-- na -->
                        	<div class="systemStatus naSystemStatus">
                        		<div class="dashboardDiv">
                        			<div class="dashboardNaTitleDiv">
	                        			<h3 class="box-title box-title2 box-title3">체계연동통제모듈</h3>
	                        			<p class="dashboard_na_error"></p>
                        			</div>
									
									<div class="dashboardCpuDiv dashboardNaCpuDiv">
										<p class="dashboardDivSubTitle">CPU<span class="dashboard_na_cpu_error"></span></p>
										<div class="cpuSubDiv">
											<div class="cpuDiv">
												<div class="cpuChartBack"></div>
												<div class="pie-chart cpuChart naCpuChart">
													<div class="dashboardText">
														<p class='dashboardData naCpuData'></p>
													</div>
												</div>
												<p class="cpuSubTitle">사용량</p>
											</div>
										</div>
									</div>
									
									
									<div class="dashboardSubdiv dashboardNaSubdiv">
										<div class="dashboardMemoryDiv">
											<p class="memoryTitle">MEMORY<span class="dashboard_na_memory_error"></span></p>
											<progress value="0" max="100" id="naMemory"></progress>
											<p class="dashboardData naMemory"></p>
											
											<div class="chartTextDiv">
												<p class="memoryData naMemoryData"></p>
											</div>
										</div>
										
							    		<div class="dashboardSubdiv dashboardDiskDiv dashboardNaSubdiv">
							    			<p class="diskTitle">DISK<span class="dashboard_na_disk_error"></span></p>
											<progress value="0" max="100" id="naDisk"></progress>
											<p class="dashboardData naDisk"></p>
											
											<div class="chartTextDiv">
												<p class="diskData naDiskData"></p>
											</div>
						    			</div>
						    		</div>
									
									<div class="dashboardCpuDiv dashboardNaLogDiv dashboardNaCpuDiv">
										<div class="dashboardNaLogTitleDiv">
											<p class="dashboardDivSubTitle">로그포화도</p>
											<p class="dashboard_na_log_error"></p>
										</div>
										<ul>
											<li class="dashboardElasticSubdiv dashboardNaElasticSubdiv">
												<div>
													<div class="chartBack"></div>
													<div class="pie-chart naLogChart"><span class="chartText"></span></div>
												</div>
											</li>
											<li>
												<div class="chartTextDiv chartTextDiv2">
													<p class="logTitle">LOG</p>
													<p class="naLogData"></p>
													<p class="naLogData2"></p>
												</div>
											</li>
										</ul>
									</div>
									
									<div class="dashboardSubdiv dashboardNaSubdiv">
										<div class="dashboardMemoryDiv">
											<div class="title">
												<span class="memoryTitle">${msgs.DS002}</span>
												<ul>
													<li style="margin-right: 15px;"><p class=top_blue></p>${msgs.TX006}</li>
													<li><p class="top_red"></p>${msgs.TX007}</li>
												</ul>
											</div>
											
											<ul class="lealtime_state naProcessStatus">
												<li class="state_li">
													<div class="states"></div>
												</li>
											</ul>
										</div>
										
							    		<div class="dashboardSubdiv dashboardDiskDiv">
											<div class="title">
												<span class="diskTitle">${msgs.DS003}</span>
												<ul>
													<li style="margin-right: 15px;"><p class=top_blue></p>${msgs.TX004}</li>
													<li style="margin-right: 15px;"><p class="top_yellow"></p>${msgs.TX014}</li>
													<li><p class="top_red"></p>${msgs.TX005}</li>
												</ul>
											</div>
											
											<ul class="lealtime_state naIntegrityStatus">
												<li class="state_li">
													<div class="states"></div>
												</li>
											</ul>
						    			</div>
									</div>
								</div>
                        	</div>
		                </div>
		          	</div>
				</section>
			</div>
			
			<!-- 수동검사 Modal -->
			<div class="modal fade" id="dashboardProcessChkModal" role="dialog" data-keyboard="false" data-backdrop="static">
			  <div class="modal-dialog2">
			    <div class="modal-content">
			      <div class="modal-header">
			        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
			        <h4 class="modal-title3">알림</h4>
			        <hr class="modal-hr"/>
			      </div>
			      <div class="modal-body">
			      	<img class="modalImg" src="/img/img-notice.png" />
			      	<p class="modalInitMsg">프로세스 수동 검사를 진행하시겠습니까?</p>
			      	<ul class="modalInitSubMsgDiv">
			      		<li class="modalDelSubMsg">* 현재 프로세스의 상태를 검사합니다.</li>
			      	</ul>
			      	<hr class="modal-hr2"/>
			      </div>
			      <div class="modal-footer2">
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">취소</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalChkBtn()">확인</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>