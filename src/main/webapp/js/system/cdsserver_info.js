var maxServers = 6;
var policyCount = 0;
	
$(document).ready(function (){
	/*$("#cdsserver").removeClass("show active in");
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
	});*/
	
		/*var mode = $("#selectMode").val();
		// localStorage에서 선택된 select 값 가져오기
        var selectedOption = localStorage.getItem('selectedOption');

        if (selectedOption) {
           // 저장된 값이 있으면 해당 값을 select 박스에 설정
          mode = $('#selectMode').val(selectedOption);
        }

		var currentValue = 0;
        // select 박스에서 선택할 때 이벤트 리스너 추가
        $('#selectMode').on('change', function () {
             // 선택된 값을 localStorage에 저장
        	 currentValue = $(this).val();
             localStorage.setItem('selectedOption', currentValue);
        });*/
	
	
	/*if(currentValue == 0){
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
	*/
	
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
});

$(function() {
	var mode = $("#selectMode").val();
	var previousValue;
	// high security 등록 버튼
	$("#cdsHighSinlgeServerInfoRegistBtn").click(function(){
		modalClear();
		$('#cdsHighServerPolicyModal').modal('show');
	});
	
	// normal security 등록 버튼
	$("#cdsNormalServerInfoRegistBtn").click(function(){
		modalClear();
		$('#cdsNormalServerPolicyModal').modal('show');
	});
	
	
	$("#cdsHighPairServerInfoRegistBtn").click(function(){
		modalClear();
		$('#cdsHighPairServerPolicyModal').modal('show');
	});
	
	$("#cdsNormalPairServerInfoRegistBtn").click(function(){
		modalClear();
		$('#cdsNormalPiarServerPolicyModal').modal('show');
	});
	
	// cds high single Server 삭제 
	$("#cdsHighSingleServerInfoDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=cdsHighPairServerIdx]:checked").val();
		if (!selectChk){
			$('#serverPolicyWarnModal').modal('show');
		}else{
			$('#serverPolicyDelModal').modal('show');
		}
		
	});
	
	// cds Normal single Server 삭제 
	$("#cdsNormalSingleserverInfoDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=cdsNormalServerIdx]:checked").val();
		if (!selectChk){
			$('#serverPolicyWarnModal').modal('show');
		}else{
			$('#serverPolicyDelModal').modal('show');
		}
		
	});
	
	$("#cdsNormalPairServerPairInfoDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=cdsPairNormalServerIdx]:checked").val();
		if (!selectChk){
			$('#serverPolicyWarnModal').modal('show');
		}else{
			$('#serverPolicyDelModal').modal('show');
		}
	});
	
	$("#cdsHighPairServerInfoDeleteBtn").click(function(){
		var selectChk = $(":input:radio[name=cdsPairHighServerIdx]:checked").val();
		if (!selectChk){
			$('#serverPolicyWarnModal').modal('show');
		}else{
			$('#serverPolicyDelModal').modal('show');
		}
	});
	
	//적용 버튼
	$("#cdsHighSinlgeServerInfoSynctBtn").click(function(){
		// 테이블 내 데이터가 존재하는지 체크해야함.

		if($('#cdsSingleHighselectTable tbody tr').length > 0){
			$('#cdsHighSinlgeServerPolicySyncModal').modal('show');
		}else{
			$('#serverPolicySyncWarnModal').modal('show');
		}
	
	});
	
	//적용 버튼
	$("#cdsNormalSingleServerInfoSynctBtn").click(function(){
		// 테이블 내 데이터가 존재하는지 체크해야함.
		if($('#cdsSingleNormalselectTable tbody tr').length > 0){
			$('#cdsNormalSinlgeServerPolicySyncModal').modal('show');
		}else{
			$('#serverPolicySyncWarnModal').modal('show');
		}
		
	});
	
	
	
	$("#cdsHighPairServerInfoSynctBtn").click(function(){
		// 테이블 내 데이터가 존재하는지 체크해야함.
		if($('#cdsPairHighselectTable tbody tr').length > 0){
			$('#cdsHighPairServerPolicySyncModal').modal('show');
		}else{
			$('#serverPolicySyncWarnModal').modal('show');
		}
		
	});
	
	// cdsNormalPair적용
	$("#cdsNormalPairServerInfoSynctBtn").click(function(){
		// 테이블 내 데이터가 존재하는지 체크해야함.
		if($('#cdsPairNormalselectTable tbody tr').length > 0){
			$('#cdsNormalPairServerPolicySyncModal').modal('show');
		}else{
			$('#serverPolicySyncWarnModal').modal('show');
		}
	});
	
	
	 // select box에 포커스가 될 때 현재 값을 저장
    $('#selectMode').on('focus', function () {
        previousValue = $(this).val();
        console.log('previousValue focus : ' + previousValue);
    });
	
	// mode 변경 시
	 $('#selectMode').on('change', function() {	
		$("#serverModeChangeModal").modal('show');
	});

	$("#modeChangeCancle").click(function(){
		console.log('previousValue : ' + previousValue);
		$("#selectMode").val(previousValue);
	});
});


// 적용 전 등록(db 저장 x)
function cdsHighSingleserverPolicyModalRegistBtn(){
	var serverName = $('#modalCdsServerPolicyName').val(), 
		serverIp = $('#modalCdsServerPolicyIp').val();
	//필수 값 체크
	var objArr = [
		{ key : "IPV46_PATTERN", value : serverIp, min:1, max:44, text:"cdsHighServer IP" },
		{ key : "TEXT02_PATTERN", value : serverName, min:1, max:32, text:"cdsHighServer 이름" }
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
		console.log("policyCount : "+ policyCount);
		policyCount++;
		var serverHighPolicy = "<tr class='cdsHighServerInfoPolicy'>" +
   						   "<td><input type='radio' name='cdsHighPairServerIdx' id='cdsHighServerPolicy_" + policyCount + "'/></td>" +
    					   "<td id='cdsHIp" + policyCount + "' data-name='cdsHip'>" + serverIp + "</td>" +
    					   "<td id='cdsHname" + policyCount + "' data-name='cdsHName'>" + serverName + "</td></tr>";
				
		$("#cdsSingleHighselectTable > tbody").append(serverHighPolicy);

	}else{
		
		alert("정책은 최대 6개까지만 등록 가능합니다.");
	}

}

// 적용 전 등록(db 저장 x)
function cdsNormalSingleserverPolicyModalRegistBtn(){

	var serverName = $('#modalCdsNormalServerPolicyName').val(),
		serverIp =$('#modalCdsNormalServerPolicyIp').val();
	
	//필수 값 체크
	var objArr = [
		{ key : "IPV46_PATTERN", value : serverIp, min:1, max:44, text:"cdsNormalServer IP" },
		{ key : "TEXT02_PATTERN", value : serverName, min:1, max:32, text:"cdsNormalServer 이름" }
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
    	var serverNormalPolicy = "<tr class='cdsNormalServerInfoPolicy'>" +
   						   "<td><input type='radio' name='cdsNormalServerIdx' id='cdsNormalServerPolicy_" + policyCount + "'/></td>" +
    					   "<td id='cdsNormalIp" + policyCount + "' data-name='cdsNip'>" + serverIp + "</td>" +
    					   "<td id='cdsNname" + policyCount + "' data-name='cdsNName'>" + serverName + "</td></tr>";				   
							
		$("#cdsSingleNormalselectTable > tbody").append(serverNormalPolicy);
		
	}else{
		
		alert("정책은 최대 6개까지만 등록 가능합니다.");
	}

}

function cdsHighPairserverPolicyModalRegistBtn(){
	
	var serverName = $('#modalCdsHighPairServerPolicyName').val(),
		serverIp =$('#modalCdsHighPairServerPolicyIp').val();
	
	//필수 값 체크
	var objArr = [
		{ key : "IPV46_PATTERN", value : serverIp, min:1, max:44, text:"cdsHighServer IP" },
		{ key : "TEXT02_PATTERN", value : serverName, min:1, max:32, text:"cdsHighServer 이름" }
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
    	var serverHighPolicy = "<tr class='cdsPairHighServerInfoPolicy'>" +
   						   "<td><input type='radio' name='cdsPairHighServerIdx' id='cdsPairHighServerPolicy_" + policyCount + "'/></td>" +
    					   "<td id='cdsPairHIp" + policyCount + "' data-name='cdsPairHip'>" + serverIp + "</td>" +
    					   "<td id='cdsPairHname" + policyCount + "' data-name='cdsPairHName'>" + serverName + "</td></tr>";				   
							
		$("#cdsPairHighselectTable > tbody").append(serverHighPolicy);
		
	}else{
		
		alert("정책은 최대 6개까지만 등록 가능합니다.");
	}
}

function cdsNormalPairserverPolicyModalRegistBtn(){
	
	var serverName = $('#modalCdsNormalPairServerPolicyName').val(),
		serverIp =$('#modalCdsNormalPairServerPolicyIp').val();
	
	//필수 값 체크
	var objArr = [
		{ key : "IPV46_PATTERN", value : serverIp, min:1, max:44, text:"cdsNormalServer IP" },
		{ key : "TEXT02_PATTERN", value : serverName, min:1, max:32, text:"cdsNormalServer 이름" }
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
    	var serverHighPolicy = "<tr class='cdsPairNormalServerInfoPolicy'>" +
   						   "<td><input type='radio' name='cdsPairNormalServerIdx' id='cdsPairHighServerPolicy_" + policyCount + "'/></td>" +
    					   "<td id='cdsPairNIp" + policyCount + "' data-name='cdsPairNip'>" + serverIp + "</td>" +
    					   "<td id='cdsPairNname" + policyCount + "' data-name='cdsPairNName'>" + serverName + "</td></tr>";				   
							
		$("#cdsPairNormalselectTable > tbody").append(serverHighPolicy);
		
	}else{
		
		alert("정책은 최대 6개까지만 등록 가능합니다.");
	}
}
function cdsHighSingleGetServerIp(){
	let cdsHIpArray = [];

	console.log("ipdata :" + $('td[data-name="cdsHip"]').val());
	// 'naHServerIp' name을 가진 모든 input 요소들의 값을 배열로 수집
     $('td[data-name="cdsHip"]').each(function() {
   		 cdsHIpArray.push($(this).text());
	 });
  
       return {cdsHIpArray}
}

function cdsNormalSingleGetServerIp(){
	let cdsNIpArray = [];

	console.log("ipdata :" + $('td[data-name="cdsNip"]').val());
	// 'naHServerIp' name을 가진 모든 input 요소들의 값을 배열로 수집
     $('td[data-name="cdsNip"]').each(function() {
   		 cdsNIpArray.push($(this).text());
	 });
  
       return {cdsNIpArray}
}

function cdsHighPairGetServerIp(){
	let cdsPairHIpArray = [];

	console.log("ipdata :" + $('td[data-name="cdsPairHip"]').val());
	// 'naHServerIp' name을 가진 모든 input 요소들의 값을 배열로 수집
     $('td[data-name="cdsPairHip"]').each(function() {
   		 cdsPairHIpArray.push($(this).text());
	 });
  
       return {cdsPairHIpArray}
}

function cdsNormalPairGetServerIp(){
	let cdsPairNIpArray = [];

	console.log("ipdata :" + $('td[data-name="cdsPairNip"]').val());
	// 'naHServerIp' name을 가진 모든 input 요소들의 값을 배열로 수집
     $('td[data-name="cdsPairNip"]').each(function() {
   		 cdsPairNIpArray.push($(this).text());
	 });
  
       return {cdsPairNIpArray}
}


function cdsHighSingleGetServerName(){
	
		let cdsHNameArray =[];
		
	 $('td[data-name="cdsHName"]').each(function() {
    		cdsHNameArray.push($(this).text());  // 또는 $(this).html();로 변경 가능
	 });
	   
	   return {cdsHNameArray}
}

function cdsNormalSingleGetServerName(){
	
		let cdsNNameArray =[];
		
	 $('td[data-name="cdsNName"]').each(function() {
    		cdsNNameArray.push($(this).text());  // 또는 $(this).html();로 변경 가능
	 });
	   
	   return {cdsNNameArray}
}

function cdsHighPairGetServerName(){
	
		let cdsPairHNameArray =[];
		
	 $('td[data-name="cdsPairHName"]').each(function() {
    		cdsPairHNameArray.push($(this).text());  // 또는 $(this).html();로 변경 가능
	 });
	   
	   return {cdsPairHNameArray}
}

function cdsNormalPairGetServerName(){
	
		let cdsPairNNameArray =[];
		
	 $('td[data-name="cdsPairNName"]').each(function() {
    		cdsPairNNameArray.push($(this).text());  // 또는 $(this).html();로 변경 가능
	 });
	   
	   return {cdsPairNNameArray}
}

//적용 모달
function cdsHighSinglemodalSyncBtn(){
	
	let msg = "cds High 서버 정보 정책 적용 요청",
		mode = $('#selectMode').val(),
	    ipData = cdsHighSingleGetServerIp(),
		nameData = cdsHighSingleGetServerName(),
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
		url: "/cdsHighSingleServerPolicySync",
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
			
			if(result == "success"){
				alert('동기화 성공');
			} else {
				alert("적용 요청에 실패하였습니다. Result >> "+result);
			}
		}
	});
}

//적용 모달
function cdsNormalSinglemodalSyncBtn(){
	
	let msg = "cds Normal 서버 정보 정책 적용 요청",
		mode = $('#selectMode').val(),
	    ipData = cdsNormalSingleGetServerIp(),
		nameData = cdsNormalSingleGetServerName(),
		direct ='2';
	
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
		url: "/cdsNormalSingleServerPolicySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("Cds nomal single server policySync err : "+e.responseText);
			alert("적용 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert("동기화 성공");
				
			} else {
				alert("적용에 실패하였습니다. Result >> "+result);
			}
		}
	});
}

//적용 모달
function cdsHighPairServerPolicySync(){
	
	let msg = "cds High Pair 서버 정보 정책 적용 요청",
		mode = $('#selectMode').val(),
	    ipData = cdsHighPairGetServerIp(),
		nameData = cdsHighPairGetServerName(),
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
		url: "/cdsHighPairServerPolicySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("Cds high pair server policySync err : "+e.responseText);
			alert("적용 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert("적용 성공");
				
			} else {
				alert("적용에 실패하였습니다. Result >> "+result);
			}
		}
	});
}

//적용 모달
function cdsNormalPairemodalSyncBtn(){
	
	let msg = "cds Normal 서버 정보 정책 적용 요청",
		mode = $('#selectMode').val(),
	    ipData = cdsNormalPairGetServerIp(),
		nameData = cdsNormalPairGetServerName(),
		direct = "2";
	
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
		url: "/cdsNormalPairServerPolicySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("Cds nomal single server policySync err : "+e.responseText);
			alert("적용 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				// 적용 커맨드 성공 시 데이터 추가
				alert("적용 성공");
				
			} else {
				alert("적용에 실패하였습니다. Result >> "+result);
			}
		}
	});
}
//모달 초기화
function modalClear(){
	$(".modalWarnText").val("");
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