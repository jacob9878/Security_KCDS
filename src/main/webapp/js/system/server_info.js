
var maxServers = 6;
var policyCount = 0;
/*
$(document).keydown(function (e) {
	// F5, ctrl + F5, ctrl + r 새로고침 막기
	var allowPageList 	= new Array('/a.php', '/b.php');
	var bBlockF5Key		= true;
	for (number in allowPageList) {
		var regExp = new RegExp('^' + allowPageList[number] + '.*', 'i');
		if (regExp.test(document.location.pathname)) {
			bBlockF5Key = false;
			break;
		}
	}
	
	if (bBlockF5Key) {
		alert("새로고침 안되영");
		if (e.which === 116) {
			if (typeof event == "object") {
				event.keyCode = 0;
			}
			return false;
		} else if (e.which === 82 && e.ctrlKey) {
			return false;
		}
	}
});*/

$(document).ready(function (){
	$("#cdsserver").removeClass("show active in");
	$("#cdsserver").hide();

	//메뉴 클릭 이벤트
	var sBtn = $(".sidebar-menu > .treeview");
	sBtn.find("a").click(function(){
		sBtn.removeClass("focus");
		$(this).parent().addClass("focus");
	});
	
	var mTab = $(".nav.menu-tab > .nav-item");
	mTab.find("a").click(function(){
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		$(this).parent().addClass("active");
		$(this).addClass("active");
		
		var tabId = $(this).attr("href");
		if(tabId=="#naserver"){
			$("#cdsserver").removeClass("show active in");
			$("#cdsserver").hide();
		} else {
			$("#naserver").removeClass("show active in");
			$("#naserver").hide();
		}
		
		$(tabId).addClass("show active in");
		$(tabId).show();
		$('#tabId').val(tabId);
		
	});


	var mode = $("#selectMode").val();
	console.log("mode : "+mode);
	if(mode == 0){
		$("#naPairMode").hide();
		$("#naSingleMode").show();
		$("#cdsPairMode").hide();
		$("#cdsSingleMode").show();
	}else{
		$("#naPairMode").show();
		$("#naSingleMode").hide();
		$("#cdsSingleMode").hide();
		$("#cdsPairMode").show();
	}
	
	
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
});

$(function() {
	var policyCount = 0;
	var mode = $("#selectMode").val();
	var previousValue;
	//등록 버튼
	$("#serverInfoRegistBtn").click(function(){
		var maxServers = 6;
		modalClear();
		$('#serverPolicyModal').modal('show');
	});
	
	$("#naPairHighServerInfoRegistBtn").click(function(){
		modalClear();
		$('#naPairHighServerRegModal').modal('show');
	});
	
	$("#naNormalpairServerInfoRegistBtn").click(function(){
		modalClear();
		$('#naPairNormalServerRegModal').modal('show');
	});
	
	// 삭제 버튼
	$("#serverInfoDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=naServerIdx]:checked").val();
		console.log("selectChk : " + selectChk);
		
		if (!selectChk){
			$('#serverPolicyWarnModal').modal('show');
		}else{
			$('#serverPolicyDelModal').modal('show');
		}
	});
	
	$("#naPairHighServerInfoDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=naPairHighServerIdx]:checked").val();
		
		if(!selectChk){
			$('#serverPolicyWarnModal').modal('show');
		}else{
			$('#serverPolicyDelModal').modal('show');
		}
	});
	
	$("#naNormalpairServerInfoDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=naPairNormalServerIdx]:checked").val();
		
		if(!selectChk){
			$('#serverPolicyWarnModal').modal('show');
		}else{
			$('#serverPolicyDelModal').modal('show');
		}
		
	});
	
	//동기화 버튼
	$("#naSinglepolicySynctBtn").click(function(){
		
		// 테이블 내 데이터가 존재하는지 체크해야함.

		if($('#naSingleselectTable tbody tr').length > 0){
			$('#naSinlgeServerPolicySyncModal').modal('show');
		}else{
			$('#serverPolicySyncWarnModal').modal('show');
		}
	});
	
	$("#naPairHighServerInfoSynctBtn").click(function(){
		if($('#naPairHighselectTable tbody tr').length > 0){
			$('#naPairHighServerPolicySyncModal').modal('show');
		}else{
			$('#serverPolicySyncWarnModal').modal('show');
		}
	})
	
	$("#naNormalpairServerInfoSynctBtn").click(function(){
		if($('#naPairNormalselectTable tbody tr').length > 0){
			$('#naPairNormalServerPolicySyncModal').modal('show');
		}else{
			$('#serverPolicySyncWarnModal').modal('show');
		}
	})
	
	 // select box에 포커스가 될 때 현재 값을 저장
    $('#selectMode').on('focus', function () {
        previousValue = $(this).val();
        console.log('previousValue focus : ' + previousValue);
    });
	
	// mode 변경 시
	 $('#selectMode').on('change', function() {	
		 
		var mode = $("#selectMode").val();
		
		$("#selectModeData").val(mode);
		
		if(mode == 0){
			var naSingleCount = $("#naSingleCount").val();
			var cdsHighSingleCount = $("#cdsHighSingleCount").val();
			var cdsNormalSingleCount = $("#cdsNormalSingleCount").val();
			
			var totalCount = naSingleCount + cdsHighSingleCount + cdsNormalSingleCount
			
			if(totalCount != 0){
				$("#serverModeChangeModal").modal('show');
			}
			
		}else{
			$("#serverModeChangeModal").modal('show');
		}		 
	});

	$("#modeChangeCancle").click(function(){
		console.log('previousValue : ' + previousValue);
		$("#selectMode").val(previousValue);
	});
	
	
	$("#modeChangeOk").click(function(){
		var msg = "모드 변경으로 인한 서버 정책 전체 삭제";
		
		var dataObj = {
			mode : Number(previousValue),
			msg : msg
		}
		
		$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/modeChangeDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert("삭제에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    var message = myJObject.message;
		    
		   	if(result == "success"){
				var realMode = $("#selectMode").val();    
		   		alert("삭제에 성공하였습니다.");
		   		console.log("mode : "+ realMode);
				if(realMode == 0){
					//window.location.reload();
					$("#naPairMode").hide();
					$("#naSingleMode").show();
					$("#cdsPairMode").hide();
					$("#cdsSingleMode").show();
				}else{
					//window.location.reload();
					$("#naSingleMode").hide();
					$("#naPairMode").show();
					$("#cdsPairMode").show();
					$("#cdsSingleMode").hide();
				}
		   	} else {
				var realMode = $("#selectMode").val();    
		   		alert(message);
		   		console.log("mode : "+ realMode);
				if(realMode == 0){
					//window.location.reload();
					$("#naPairMode").hide();
					$("#naSingleMode").show();
					$("#cdsPairMode").hide();
					$("#cdsSingleMode").show();
				}else{
					//window.location.reload();
					$("#naSingleMode").hide();
					$("#naPairMode").show();
					$("#cdsPairMode").show();
					$("#cdsSingleMode").hide();
				}   
		   	}
		}
		
	})
});

});


// 동기화 전 등록(db 저장 x)
function naSingleserverPolicyModalRegistBtn(){
	
	var serverName = $('#modalServerPolicyName').val(), 
		serverIp = $('#modalServerPolicyIp').val();
	
	//필수 값 체크
	var objArr = [
		{ key : "IPV46_PATTERN", value : serverIp, min:1, max:44, text:"naHighServer IP" },
		{ key : "TEXT02_PATTERN", value : serverName, min:1, max:32, text:"이름" },
	];
	
	// null check
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
    }
	
	
	if(policyCount < maxServers){
		policyCount++;
		var serverPolicy = "<tr class='naServerInfoPolicy'>" +
   						   "<td><input type='radio' name='naServerIdx' id='naServerPolicy_" + policyCount + "'/></td>" +
    					   "<td id='naHIp" + policyCount + "' data-name='naHip'>" + serverIp + "</td>" +
    					   "<td id='naHname" + policyCount + "' data-name='naHName'>" + serverName + "</td></tr>";
							
		/*$("#naSingleselectTable > tbody").text("");	*/				
		$("#naSingleselectTable > tbody").append(serverPolicy);
		
	}else{
		
		alert("정책은 최대 6개까지만 등록 가능합니다.");
	}
	
	
	
}

function naPairHighServerPolicyModalRegistBtn(){
	var serverName = $('#modalNaPairHighServerPolicyName').val(), 
		serverIp = $('#modalNaPairHighServerPolicyIp').val();
	
	//필수 값 체크
	var objArr = [
		{ key : "IPV46_PATTERN", value : serverIp, min:1, max:44, text:"naHighServer IP" },
		{ key : "TEXT02_PATTERN", value : serverName, min:1, max:32, text:"이름" },
	];
	
	// null check
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
    }
    
    if(policyCount < maxServers){
		policyCount++;
		var serverPolicy = "<tr class='naServerInfoPolicy'>" +
   						   "<td><input type='radio' name='naPairHighServerIdx' id='naPairHighServerPolicy_" + policyCount + "'/></td>" +
    					   "<td id='naPairHIp" + policyCount + "' data-name='naPairHip'>" + serverIp + "</td>" +
    					   "<td id='naPairHname" + policyCount + "' data-name='naPairHName'>" + serverName + "</td></tr>";
    					   
		$("#naPairHighselectTable > tbody").append(serverPolicy);
		
	}else{
		
		alert("정책은 최대 6개까지만 등록 가능합니다.");
	}
    
}

function naPairNormalServerPolicyModalRegistBtn(){
	var maxServers = 6;
	var policyCount = 0;
	var serverName = $('#modalNaPairNormalServerPolicyName').val(), 
		serverIp = $('#modalNaPairNormalServerPolicyIp').val();
	
	//필수 값 체크
	var objArr = [
		{ key : "IPV46_PATTERN", value : serverIp, min:1, max:44, text:"naNormalServer IP" },
		{ key : "TEXT02_PATTERN", value : serverName, min:1, max:32, text:"이름" },
	];
	
	// null check
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
    }
    
    if(policyCount < maxServers){
		policyCount++;
		var serverPolicy = "<tr class='naServerInfoPolicy'>" +
   						   "<td><input type='radio' name='naPairNormalServerIdx' id='naPairNormalServerPolicy_" + policyCount + "'/></td>" +
    					   "<td id='naPairNIp" + policyCount + "' data-name='naPairNip'>" + serverIp + "</td>" +
    					   "<td id='naPairNname" + policyCount + "' data-name='naPairNname'>" + serverName + "</td></tr>";
										
		$("#naPairNormalselectTable > tbody").append(serverPolicy);
		
	}else{
		
		alert("정책은 최대 6개까지만 등록 가능합니다.");
	}
    
}

// 행 삭제 진행
function modalDeleteBtn(){
	// na single mode
    var selectedRadio = $("input[name='naServerIdx']:checked");
    
    // 행 삭제
    selectedRadio.closest("tr").remove();
    
    // na high pair mode
    var selectedNaPairHighRadio = $("input[name='naPairHighServerIdx']:checked");
    
    selectedNaPairHighRadio.closest("tr").remove();
    
    // na Normal pair mode
    var selectNaPairNormalRadio = $("input[name='naPairNormalServerIdx']:checked");
    
    selectNaPairNormalRadio.closest("tr").remove();
    
    // cds single mode
    var selectedCdsHighRadio = $("input[name='cdsHighServerIdx']:checked");
    
    // cds single normal 
    var selectedCdsNormalRadio = $("input[name='cdsNormalServerIdx']:checked");
    
    
    // cds pair High mode
    var selectedCdsHighPairRadio = $("input[name='cdsPairHighServerIdx']:checked");
    
    selectedCdsHighPairRadio.closest("tr").remove();
    
      // cds pair High mode
    var selectedCdsNormalPairRadio = $("input[name='cdsPairNormalServerIdx']:checked");
    
    selectedCdsNormalPairRadio.closest("tr").remove();
    
    selectedCdsHighPairRadio.closest("tr").remove();
    
    // 행 삭제
    selectedCdsHighRadio.closest("tr").remove();
    
    // 행 삭제
    selectedCdsNormalRadio.closest("tr").remove();
    
}

function naSingleGetServerIp(){
	let naHIpArray = [];

	console.log("ipdata :" + $('td[data-name="naHip"]').val());
	// 'naHServerIp' name을 가진 모든 input 요소들의 값을 배열로 수집
     $('td[data-name="naHip"]').each(function() {
   		 naHIpArray.push($(this).text());
	 });
  
       return {naHIpArray}
}

function naHighPairGetServerIp(){
	let naHIpArray = [];
	
	// 'naHServerIp' name을 가진 모든 input 요소들의 값을 배열로 수집
     $('td[data-name="naPairHip"]').each(function() {
   		 naHIpArray.push($(this).text());
	 });
  
       return {naHIpArray}
}

function naNormalPairGetServerIp(){
	let naNIpArray = [];
	
	$('td[data-name="naPairNip"]').each(function() {
   		naNIpArray.push($(this).text());
	 });
  
       return {naNIpArray}
}



function naSingleGetServerName(){
	
		let naHNameArray =[];
		
	 $('td[data-name="naHName"]').each(function() {
    		naHNameArray.push($(this).text());  // 또는 $(this).html();로 변경 가능
	 });
	   
	   return {naHNameArray}
}

function naHighPairGetServerName(){
	
	let naHNameArray =[];
				
	$('td[data-name="naPairHName"]').each(function() {
    	naHNameArray.push($(this).text());  // 또는 $(this).html();로 변경 가능
	});
	 
	return {naHNameArray}
}

function naNormalPairGetServerName(){
	
	let naNNameArray =[];
				
	$('td[data-name="naPairNname"]').each(function() {
    	naNNameArray.push($(this).text());  // 또는 $(this).html();로 변경 가능
	});
	   
	return {naNNameArray}
}

//naSingle동기화 모달
function naSinglemodalSyncBtn(){
	
	let msg = "서버 정보 정책 동기화 요청",
		mode = $('#selectMode').val(),
	    ipData = naSingleGetServerIp(),
		nameData = naSingleGetServerName(),
		direct = '1';
		
		
	console.log("direct : "+ direct);
	console.log('ipData : '+ ipData);
	
	var dataObj = {
			msg: msg,
			mode: Number(mode),
			ipData: ipData,
			nameData : nameData,
			direct : Number(direct)
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/naServerPolicySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("policySync err : "+e.responseText);
			alert("동기화 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			//var message = myJObject.message;
			
			if(result == "ok"){
				// 동기화 커맨드 성공 시 데이터 추가
				alert("동기화 성공");
				
			} else {
				if(result =="fail"){
					alert("동기화 요청에 실패하였습니다. Result >> CDS 서버 연결 실패(CDS ip 정보를 확인해주세요.)");
				}else{
					alert("동기화 요청에 실패하였습니다. Result >> "+result);
				}
			}
		}
	});
}


//naSingle동기화 모달
function naHighPairModalSyncBtn(){
	
	let msg = "서버 정보 정책 동기화 요청",
		mode = $('#selectMode').val(),
	    ipData = naHighPairGetServerIp(),
		nameData = naHighPairGetServerName(),
		direct = '1';
	
	console.log('ipData : '+ ipData);
	
	var dataObj = {
			msg: msg,
			mode: Number(mode),
			ipData: ipData,
			nameData : nameData,
			direct : Number(direct)
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/naHighPairServerPolicySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("policySync err : "+e.responseText);
			alert("동기화 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "ok"){
				alert("동기화 성공");
				
			} else {
				alert("동기화 요청에 실패하였습니다. Result >> "+result);
			}
		}
		});
	}
	
	function naNormalPairModalSyncBtn(){
	
	let msg = "서버 정보 정책 동기화 요청",
		mode = $('#selectMode').val(),
	    ipData = naNormalPairGetServerIp(),
		nameData = naNormalPairGetServerName(),
		direct = '2';
	
	console.log('ipData : '+ ipData);
	
	var dataObj = {
			msg: msg,
			mode: Number(mode),
			ipData: ipData,
			nameData : nameData,
			dierct : Number(direct)
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/naNormalPairServerPolicySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("policySync err : "+e.responseText);
			alert("적용 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "ok"){
				alert("적용 성공");
				
			} else {
				alert("적용 요청에 실패하였습니다. Result >> "+result);
			}
		}
	});
}

//모달 초기화
function modalClear(){
	$(".modalWarnText").val("");
	$("#modalNaPairHighServerPolicyIp").val("");
	$("#modalNaPairHighServerPolicyName").val("");
	$("#modalNaPairNormalServerPolicyIp").val("");
	$("#modalNaPairNormalServerPolicyName").val("");
	$("#modalServerPolicyName").val("");
	$("#modalServerPolicyIp").val("");
	$("#modalCdsServerPolicyIp").val("");
	$("#modalCdsServerPolicyName").val("");
	$("#modalCdsNormalServerPolicyIp").val("");
	$("#modalCdsNormalServerPolicyName").val("");
	$("#modalCdsHighPairServerPolicyIp").val("");
	$("#modalCdsHighPairServerPolicyName").val("");
	$("#modalCdsNormalPairServerPolicyIp").val("");
	$("#modalCdsNormalPairServerPolicyName").val("");
	
}