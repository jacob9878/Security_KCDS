$(document).ready(function (){
	var cdsSnatIpTabName = "#cdssnatip";
	var mTab = $(".nav.menu-tab > .nav-item");
	
	if($("#cdsSnatIpTab").val()==cdsSnatIpTabName){
		mTab.removeClass("active");
		mTab.children().removeClass("active");
		
		$(mTab.eq(2)).addClass("active");
		$(mTab.eq(2)).children().addClass("active");
		
		$("#snatip").removeClass("show active in");
		$("#snatip").hide();
		$("#nasnatip").removeClass("show active in");
		$("#nasnatip").hide();
		
		$(cdsSnatIpTabName).addClass("show active in");
		$(cdsSnatIpTabName).show();
		$('#tabId').val(cdsSnatIpTabName);
	} 
});

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$("#cdsPageNumList").change(function(){
		var page = $("#cdsPage").val(),
			listCount = $("#cdsPageNumList option:selected").val();
		
		var form = document.getElementById("cdsSnatIpForm");
		
		document.getElementById("cdsPage").value = page;
		
		form.submit();
	});
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	$("#cdsSnatIpRegistBtn").click(function(){
		modalClear();
		$('#cdsSnatModal').modal('show');	
	});
	
	$("#cdsSnatIpModifyBtn").click(function(){
		var idx = $(":input:radio[name=selectCdsSnatIpIdx]:checked").val();
		
		var dataObj = {
			idx : Number(idx)
		}
		
		if(!idx) {
			$(".modalWarnMsg").text("snat-ip를 선택하세요.");
			$(".modalWarnSubMsg").text("* snat-ip 수정 시 snat-ip가 선택되어야 합니다.");
			
			$('#snatIpWarnModal').modal('show');	
		}else{
			$.ajax({
				url: "/cdsSnatModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("snatModify View err : "+e.responseText);
				},
				success: function(data) {
					reg_mode = 1;
					$(".modal-title").text("snat-ip 수정");
					$("#modalRegistBtn").text("수정");
					
					$("#modalSelectCdsLocation").val(data[0].location);
					$("#modalSelectCdsEnable").val(data[0].enabled);
					$("#modalCdsLabel").val(data[0].label);
					$("#modalCdsSourceIp").val(data[0].org_ip);
					$("#modalCdsNatIp").val(data[0].nat_ip);						
				},
				complete: function(response, textStatus) {
					$(".modalWarnText").hide();
					$("#cdsSnatModal").modal('show');
				}
			});	
		}
		
	});
	
	$("#cdsSnatIpDeleteBtn").click(function(){
		//필수 값 체크
		var idx = $(":input:radio[name=selectCdsSnatIpIdx]:checked").val();
		if(!idx){
			$(".modalWarnMsg").text("snat-ip 정보를 선택하세요.");
			$(".modalWarnSubMsg").text("* snat-ip 정보 삭제 시 정책이 선택되어야 합니다.");
			$("#snatIpWarnModal").modal('show');
		} else{
			$('#snatDelModal .btn-default').removeAttr("onclick");
			$('#snatDelModal .btn-default').attr("onclick", "cdsModalDeleteBtn()");
			$('#snatDelModal').modal('show');
		}
		
	});
	
});

function cdssearch() {
	var form = document.getElementById("cdsSnatIpForm");
	
	var selectTab = $('#tabId').val();
		
	document.getElementById('cdsSnatIpTab').value = selectTab;

	form.submit();

	return false;
}

function cdsGoPage(page) {
	var form = document.getElementById("cdsSnatIpForm");
	
	var selectTab = $('#tabId').val();
	
	document.getElementById("cdsPage").value = page;
	document.getElementById("cdsSnatIpTab").value = selectTab;
	
	form.submit();
}
function cdsModalRegistBtn(){
	var idx = $(":input:radio[name=selectCdsSnatIpIdx]:checked").val(),
		location = $("#modalSelectCdsLocation option:selected").val(),
		enabled = ($("input:checkbox[name=modalSelectCdsEnable]").is(":checked") == true) ? 1 : 0,
		label = $("#modalCdsLabel").val(),
		org_ip = $("#modalCdsSourceIp").val(),
		nat_ip = $("#modalCdsNatIp").val(),
		tabId = $("#tabId").val();
		
	var dataObj={
		idx: Number(idx),
		location: Number(location),
		enabled: Number(enabled),
		label: label,
		org_ip: org_ip,
		nat_ip: nat_ip,
		tabId: tabId	
	}
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : location, min:1, max:2, text:"도메인"},
		{ key : "TEXT", value : label, max:8, text:"이름"},
		{ key : "IPV46_PATTERN", value : org_ip, min:1, max:32, text:"source-ip"},
		{ key : "IPV46_PATTERN", value : nat_ip, min:1, max:32, text:"nat-ip"}
	 ];
	 
	 var retObj = nullChk(objArr);
	 if (!retObj.ret){
		
		event.stopPropagation();
	    event.preventDefault();
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
    }
	//등록
	if(reg_mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/snatIpRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("CDS regist err : "+e.responseText);
				alert(msgs.TX008 + msgs.AL002)
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("등록 성공 하였습니다.");
			   		$('#cdsSnatModal').modal('hide');
			   		cdssearch();
			   	} else {
			   		alert("등록 실패");
			   	}
			}
		});
		
	} else{ // 수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cdsSnatModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("CDS snatModify err : "+e.responseText);
				alert(msgs.TX008 + msgs.AL002);
			},
			success: function(responseData) {
				alert("수정 성공했습니다.");
				cdssearch();
			}
		});	
	}
}
	function cdsModalDeleteBtn(){
		var idx =$(":input:radio[name=selectCdsSnatIpIdx]:checked").val();
	
	var dataObj = {
		idx : Number(idx)
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/cdsSnatDelete",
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
		    
		   	if(result == "success"){
		   		alert("삭제 성공하였습니다.");
		   		cdssearch();
		   	} else {
		   		alert("삭제 실패하였습니다.");
		   	}
		}
	});
}

function cdsModalDeleteBtn(){
	var idx =$(":input:radio[name=selectCdsSnatIpIdx]:checked").val();
		
		var dataObj = {
			idx : Number(idx)
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cdsSnatDelete",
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
			    
			   	if(result == "success"){
			   		alert("삭제 성공하였습니다.");
			   		cdssearch();
			   	} else {
			   		alert("삭제 실패하였습니다.");
			   	}
			}
		});
}