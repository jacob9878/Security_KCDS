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
			
			<div class="content-wrapper">
				<section class="content-header">
					<ol>
						<li><a href="#"><img src="/img/icon-home.png"/></a></li>
					    <li><a href="#"><span>/ ${msgs.MN025}</span></a></li>
					</ol>
					
					<div class="watermark_left"><img src="/img/img_info_kcds.png"></div>
				</section>
				
				<section class="content">
					<div class="box-header">
						<h3 class="box-title">${msgs.MN025}</h3>
						<p class="dashboard_error"></p>
					</div>
					
					<div class="box-body">
                       	<div class="content">
                        	<div class="systemStatus">
                        		<div class="dashboardDiv">
									<div class="title">
									     <span class="dashboard_title">${msgs.DS001}</span>
									</div>
									
									<ul>
										<li class="dashboardSubdiv">
											<div>
												<div class="chartBack"></div>
												<div class="pie-chart cpuChart"><span class="chartText"></span></div>
												
												<div class="chartTextDiv">
													<p class="cpuTitle">${msgs.DS005}</p>
													<p class="cpuData"></p>
													<p class="dashboard_cpu_error"></p>
												</div>
											</div>
										</li>
										
										<li class="dashboardSubdiv">
											<div>
												<div class="chartBack"></div>
												<div class="pie-chart memoryChart"><span class="chartText"></span></div>
												
												<div class="chartTextDiv">
													<p class="memoryTitle">${msgs.DS006}</p>
													<p class="memoryData"></p>
													<p class="dashboard_memory_error"></p>
												</div>
											</div>
										</li>
										
								    	<li class="dashboardSubdiv">
								    		<div>
								        		<div class="chartBack"></div>
												<div class="pie-chart diskChart"><span class="chartText"></span></div>
												
												<div class="chartTextDiv">
													<p class="diskTitle">${msgs.DS007}</p>
													<p class="diskData"></p>
													<p class="dashboard_disk_error"></p>
												</div>
								    		</div>
										</li>
									</ul>
								</div>
                        	</div>
                        	
	                     	<div>
	                   			<div class="totalStatus">
	                   				<div class="dashboardSystemDiv">
										<div class="dashboardSystemSubDiv">
											<div class="title">
												<span class="dashboard_title">${msgs.DS002}</span>
												
												<ul>
													<li><p class=top_blue></p>${msgs.TX006}</li>
													<li><p class="top_red"></p>${msgs.TX007}</li>
												</ul>
												
												<%-- <p class="processChkBtn">${msgs.TX013}</p> --%>
											</div>
											
											<ul class="lealtime_state processStatus">
												<li class="state_li">
													<div class="states"></div>
												</li>
											</ul>
										</div>
										
										<div class="dashboardSystemSubDiv">
											<div class="title">
												<span class="dashboard_title">${msgs.DS003}</span>
												
												<ul>
													<li><p class=top_blue></p>${msgs.TX004}</li>
													<li><p class="top_red"></p>${msgs.TX005}</li>
													<li><p class="top_yellow"></p>${msgs.TX014}</li>
												</ul>
											</div>
											
											<ul class="lealtime_state integrityStatus">
												<li class="state_li">
													<div class="states"></div>
												</li>
											</ul>
										</div>
										
										<div class="dashboardSystemSubDiv">
											<div class="title">
												<span class="dashboard_title">${msgs.DS004}</span>
											</div>
											
											<ul>
												<li class="dashboardElasticSubdiv">
													<div>
														<div class="chartBack2"></div>
														<div class="pie-chart logChart"><span class="chartText"></span></div>
														
														<div class="chartTextDiv chartTextDiv2">
															<p class="logTitle">LOG</p>
															<p class="logData"></p>
															<p class="logData2"></p>
															<p class="dashboard_log_error"></p>
														</div>
													</div>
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
			        <h4 class="modal-title3">${msgs.DI001}</h4>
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
			        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
			        <button type="button" class="btn btn-default" data-dismiss="modal" onclick="modalChkBtn()">${msgs.DI002}</button>
			      </div>
			    </div>
			  </div>
			</div>
			
			<%@include file="/WEB-INF/includes/footer.jsp"%>
		</div>
	</body>
</html>