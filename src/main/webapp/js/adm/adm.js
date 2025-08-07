//0: 등록, 1: 수정
var mode = 0;
//ID 중복체크 여부
var idChkValue = 0;
//유효성 체크
var vaildChk = 1;
//패스워드 최대 길이
var pswdLen = 0;

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$("#pageNumList").change(function(){
		var page = $("#page").val(),
			listCount = $("#pageNumList option:selected").val();
		
		var form = document.getElementById("admForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	$('[data-toggle="tooltip"]').tooltip();
	
	//등록 버튼
	$("#admRegistBtn").click(function(){
		modalClear();
		
		$('#admModal').modal('show');
	});

	$("#modalAdmMail03").click(function(){
		var selectValue = $(this).val();
		
		if (selectValue == 0) {
			$("#modalAdmMail02").show();
			$(".modalInput6").css("width", "88px");
		} else {
			$("#modalAdmMail02").hide();
			$(".modalInput6").css("width", "135px");
		}
	});

	//수정 버튼
	$("#admModifyBtn").click(function(){
		modalClear();
		
		//필수 값 체크
		var admIdx = $(":input:radio[name=selectAdmIdx]:checked").val();
		
		var dataObj = {
				idx: Number(admIdx)
		}
		
		if(!admIdx){
			$(".modalWarnSubMsg").text("* "+ msgs.DI037);
			
			$('#admWarnModal').modal('show');
		} else {
			$('#admPswdChk').val("");
			$(".admPswdChkModalWarnText").hide();
			$(".admPswdChkModalWarnText > span").text("");
			
			$('#admPswdChkModal').modal('show');
		}
	});

	//삭제 버튼
	$("#admDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectAdmIdx]:checked").val(),
			id = $(":input:radio[name=selectAdmIdx]:checked").parent().parent().children().eq(2).text(),
			level = $(":input:radio[name=selectAdmIdx]:checked").parent().parent().children().eq(5).text();
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* "+ msgs.DI038);
			
			$('#admWarnModal').modal('show');
		} else {
			if(level != "Lv1"){
				$('#admDelModal').modal('show');
			} else {
				var dataObj = {
					id: id
				}
				
				//Lv1 관리자 최소 1명 존재해야함
				$.ajax({
					url: "/admLvNumChk",
					contentType: "application/json; charset=utf-8",
					type: "POST",
					cache: false,
					dataType: "json",
					data: JSON.stringify(dataObj),
					error: function(e){
						console.log("admLvNumChk err : "+e.responseText);
						alert(msgs.TX010 + msgs.AL002);
					},
					success: function(data){
						if(data > 0) {
							$('#admDelModal').modal('show');
						} else {
							alert(msgs.AL005);
						}
					}
				});
			}
		}
	});
	
	//중복확인 버튼
	$(".modalChkBtn").click(function(){
		var id = $("#modalAdmId").val();
		
		var dataObj = {
				id: id
		}
		
		if (id != ""){
			$.ajax({
				url: "/admIdChk",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("admIdChk err : "+e.responseText);
				},
				success: function(data){
					if(data > 0) {
						//중복된 ID 존재
						$(".modalWarnText").hide();
						$(".modalIdChkText").show();
						$(".modalIdChkText").css("color", "#e65454");
						$(".modalIdChkText").text(getMsg(msgs.DI020, [msgs.TX001]));
						
						idChkValue = 0;
					} else {
						//사용 가능한 ID 입력 값 체크
						var key = /^[a-zA-Z0-9_]+$/;	
						var pattern = eval(key);
						if ( !pattern.test(id) ){
							$(".modalWarnText").show();
							$(".modalWarnText > span").text(msgs.DI039);
							
							$(".modalIdChkText").show();
							$(".modalIdChkText").css("color", "#e65454");
							$(".modalIdChkText").text(getMsg(msgs.DI021, [msgs.TX001]));
				        } else {
				        	$(".modalWarnText").hide();
							$(".modalIdChkText").show();
							$(".modalIdChkText").css("color", "green");
							$(".modalIdChkText").text(getMsg(msgs.DI021, [msgs.TX001]));
							
							idChkValue = 1;
				        }
					}
				}
			});
		} else {
			$(".modalIdChkText").hide();
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI040);
		}
	});
	
	//ID 변경 시 중복확인 flag 초기화
	$("#modalAdmId").change(function(){
		$(".modalIdChkText").hide();
		idChkValue = 0;
	});
	
	
	//Password Fail Count 초기화 
	$("#admPasswordInittBtn").click(function(){
		//필수 값 체크
		var selectChk = $(":input:radio[name=selectAdmIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* "+msgs.DI041);
			
			$('#admWarnModal').modal('show');
		} else {
			$('#admInitModal').modal('show');
		}
	});
	
	//IP 검색 버튼
	$("#modalIpSearchBtn").click(function(){
		var level = $("#modalAdmLevel option:selected").val();
		
		if(!level){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.TX082 + msgs.DI019);
		} else {
			var dataObj = {
				level: level
			}
			
			//IP 리스트
			$.ajax({
				url: "/admIpList",
				contentType: "application/json; charset=utf-8",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("admIpList err : "+e.responseText);
				},
				success: function(data){
					var ipListData = data.ipList;
					
					$(".modalAdmIpTable > tbody").find("tr").remove();
					
					$.each(ipListData, function(i){
						$(".modalAdmIpTable > tbody").append("<tr><td><input type=radio id='selectAdmIp' name='selectAdmIp' value='"+ipListData[i].ip+"'/></td><td>"+ipListData[i].ip+"</td></tr>");
					});
				},
				complete: function(response, textStatus) {
					$(".modal-adm-dialog").css({"width": "720px"});
					$(".modalAdmIpDiv").show();
					
					$(".modalWarnText").hide();
					$(".modalWarnText > span").text("");
				}
			});
		}
	});
	
	//권한 변경 시 IP 선택 초기화
	$("#modalAdmLevel").change(function(){
		$("#modalAdmIp").val("");
		$(".modalAdmIpTable > tbody").find("tr").remove();
		$(".modal-adm-dialog").css({"width": "500px"});
		$(".modalAdmIpDiv").hide();
		
	});
});

function search() {
	var form = document.getElementById("admForm");
                
	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("admForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

function doExcel() {
	var form = document.getElementById("admForm");
	
	form.action = "/admExcel";
	
	form.submit();

	return false;
}

//등록/수정 모달
function modalRegistBtn(){
	var idx = $("#modalAdmIdx").val(),
		id = $("#modalAdmId").val(),
		pswd = $("#modalAdmPswd").val(),
		pswd_chk = $("#modalAdmPswdChk").val(),
		name = $("#modalAdmName").val(),
		level = $("#modalAdmLevel option:selected").val(),
		use_yn = ($("input:checkbox[name=modalAdmUse]").is(":checked") == true) ? 1 : 2,
		ip = $("#modalAdmIp").val(),
		dept = $("#modalAdmDept").val()
		ip2 = $(".modalIpChkText").text();
	
	//비밀번호 암호화
	var encPswd = CryptoJS.SHA512(pswd);
	
	var hp = ($("#modalAdmHp01").val() != "") ? $("#modalAdmHp01").val() + "-" + $("#modalAdmHp02").val() + "-" + $("#modalAdmHp03").val() : ""; 
	var tel = ($("#modalAdmTel01").val() != "") ? $("#modalAdmTel01").val() + "-" + $("#modalAdmTel02").val() + "-" + $("#modalAdmTel03").val() : ""; 
	var mail_url = ($("#modalAdmMail03 option:selected").val() != 0) ? $("#modalAdmMail03 option:selected").val() : $("#modalAdmMail02").val(); 
	var mail = ($("#modalAdmMail01").val() != "") ? $("#modalAdmMail01").val() + "@" + mail_url : "";
	var mode_text = (mode < 1) ? msgs.TX008 : msgs.TX009;
	var useyn_text = (use_yn == 2) ? msgs.TX100 : msgs.TX099;
	var msg = msgs.MN010 +" " +mode_text+" : "+ msgs.TX001 +" = " +id+", "+ msgs.TX018+ " = "+name+", "+ msgs.TX082+" = "+level+ ", "+ msgs.TX098 + " = "+useyn_text+", "+ msgs.TX175 + " = " +ip+", "+ msgs.TX186+" = "+dept;
	
	pswdLen = $("#modalPswdLen").val();
	
	var dataObj = {
			idx: Number(idx),
			id: id,
			pswd: encPswd.toString(),
			name: name,
			level: Number(level),
			use_yn: Number(use_yn),
			ip: ip,
			dept: dept,
			hp: hp,
			tel: tel,
			mail: mail,
			ip2: ip2,
			msg: msg
	}
	
	var dataObj2 = {
			idx: Number(idx),
			id: id,
			name: name,
			level: Number(level),
			use_yn: Number(use_yn),
			ip: ip,
			dept: dept,
			hp: hp,
			tel: tel,
			mail: mail,
			ip2: ip2,
			msg: msg
	}
	
	var dataObj3 = {
			adm_id: id,
			ip: ip,
			ip2: ip2
	}
	
	//등록
	if(mode < 1) {
		//필수 값 체크
		var objArr = [
			{ key : "ID_PATTERN", value : id, min:4, max:32, text:msgs.TX001 },
			{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002 },
			{ key : "PASSWORD01_PATTERN", value : pswd_chk, min:9, max:pswdLen, text:msgs.TX003 },
			{ key : "NAME_PATTERN", value : name, min:2, max:32, text:msgs.TX018 },
			{ key : "NUM", value : level, min:1, max:32, text:msgs.TX082 },
			{ key : "IP_PATTERN", value : ip, min:7, max:32, text:msgs.TX175 },
			{ key : "TEL_PATTERN", value : hp, required:false, min:11, max:13, text:msgs.TX188 },
			{ key : "TEL_PATTERN", value : tel, required:false, min:9, max:13, text:msgs.TX192 },
			{ key : "MAIL_PATTERN", value : mail, required:false, min:10, max:50, text:msgs.TX132 }
		 ];
		
		admVaild(objArr, id, pswd, pswd_chk, pswdLen);
		
		if(vaildChk > 0){
			//관리자 IP 중복체크
			$.ajax({
				url: "/admIpIdChk",
				contentType: "application/json; charset=utf-8",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj3),
				error: function(e){
					console.log("admIpIdChk err : "+e.responseText);
					alert(msgs.TX175 +msgs.TX110 +msgs.AL002);
				},
				success: function(data){
					if(data > 0) {
						alert("이미 등록된 IP가 존재합니다.");
					} else {
						if(level == 1) {
							//Lv1 ID 수 체크 (최대 2명)
							$.ajax({
								url: "/admLvNumChk",
								contentType: "application/json; charset=utf-8",
								type: "POST",
								cache: false,
								dataType: "json",
								data: JSON.stringify(dataObj),
								error: function(e){
									console.log("admLvNumChk err : "+e.responseText);
									alert(msgs.TX008+ msgs.AL002);
								},
								success: function(data){
									if(data < 2) {
										$.ajax({
											contentType: "application/json; charset=utf-8",
											url: "/admRegist",
											type: "POST",
											cache: false,
											dataType: "json",
											data: JSON.stringify(dataObj),
											error: function(e){
												console.log("regist err : "+e.responseText);
												alert(msgs.TX008+ msgs.AL002);
											},
											success: function(responseData) {
												var myJObject = eval(responseData);
											    var result = myJObject.result;
											    
											   	if(result == "success"){
											   		alert(msgs.TX008+ msgs.AL001);
											   		window.location.reload();
											   	} else {
											   		alert(msgs.TX008+ msgs.AL002);
											   	}
											}
										});
									} else {
										alert(msgs.AL006);
									}
								}
							});
						} else {
							$.ajax({
								contentType: "application/json; charset=utf-8",
								url: "/admRegist",
								type: "POST",
								cache: false,
								dataType: "json",
								data: JSON.stringify(dataObj),
								error: function(e){
									console.log("regist err : "+e.responseText);
									alert(msgs.TX008+ msgs.AL002);
								},
								success: function(responseData) {
									var myJObject = eval(responseData);
								    var result = myJObject.result;
								    
								   	if(result == "success"){
								   		alert(msgs.TX008+ msgs.AL001);
								   		window.location.reload();
								   	} else {
								   		alert(msgs.TX008+ msgs.AL002);
								   	}
								}
							});
						}
					}
				}
			});
		}
	} else { //수정
		if(pswd != ""){
			//필수 값 체크
			var objArr = [
				{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:msgs.TX002 },
				{ key : "NAME_PATTERN", value : name, min:2, max:32, text:msgs.TX018},
				{ key : "NUM", value : level, min:1, max:32, text:msgs.TX082 },
				{ key : "IP_PATTERN", value : ip, min:7, max:32, text:msgs.TX175 },
				{ key : "TEL_PATTERN", value : hp, required:false, min:11, max:13, text:msgs.TX188 },
				{ key : "TEL_PATTERN", value : tel, required:false, min:9, max:13, text:msgs.TX192 },
				{ key : "MAIL_PATTERN", value : mail, required:false, min:10, max:50, text:msgs.TX132}
			 ];
			 
			admVaild(objArr, id, pswd, pswd_chk, pswdLen);
			
			if(vaildChk > 0){
				//관리자 IP 중복체크
				$.ajax({
					url: "/admIpIdModifyChk",
					contentType: "application/json; charset=utf-8",
					type: "POST",
					cache: false,
					dataType: "json",
					data: JSON.stringify(dataObj3),
					error: function(e){
						console.log("admIpIdModifyChk err : "+e.responseText);
						alert(msgs.AL007);
					},
					success: function(data){
						if(data > 0) {
							alert(msgs.AL004);
						} else {
							//Lv1 ID 수 체크 (최대 2명)
							if(level == 1){
								$.ajax({
									url: "/admLvNumChk",
									contentType: "application/json; charset=utf-8",
									type: "POST",
									cache: false,
									dataType: "json",
									data: JSON.stringify(dataObj),
									error: function(e){
										console.log("admLvNumChk err : "+e.responseText);
									},
									success: function(data){
										if(data < 2) {
											$.ajax({
												contentType: "application/json; charset=utf-8",
												url: "/admModify",
												type: "POST",
												cache: false,
												dataType: "json",
												data: JSON.stringify(dataObj),
												error: function(e){
													console.log("modify err : "+e.responseText);
													alert(msgs.TX009 +msgs.AL002);
												},
												success: function(responseData) {
													var myJObject = eval(responseData);
												    var result = myJObject.result;
												    var msg = myJObject.msg;
												    
												   	if(result == "success"){
												   		alert(TX009 +AL001);
												   		window.location.reload();
												   	}else if(result == "-2"){
												   		alert(msgs.AL008);
												   	} else {
												   		alert(msgs.TX009 +msgs.AL002);
												   	}
												}
											});
										} else {
											alert(msgs.AL006);
										}
									}
								});
							} else {
								$.ajax({
									contentType: "application/json; charset=utf-8",
									url: "/admModify",
									type: "POST",
									cache: false,
									dataType: "json",
									data: JSON.stringify(dataObj),
									error: function(e){
										console.log("modify err : "+e.responseText);
										alert(msgs.TX009 +msgs.AL002);
									},
									success: function(responseData) {
										var myJObject = eval(responseData);
									    var result = myJObject.result;
									    var msg = myJObject.msg;
									    
									   	if(result == "success"){
									   		alert(msgs.TX009 +msgs.AL001);
									   		window.location.reload();
									   	}else if(result == "-2"){
									   		alert(msgs.AL008);
									   	} else {
									   		alert(msgs.TX009 +msgs.AL002);
									   	}
									}
								});		
							}
						}
					}
				});
			}
		} else {
			//필수 값 체크
			var objArr = [
				{ key : "NAME_PATTERN", value : name, min:2, max:32, text:msgs.TX018 },
				{ key : "NUM", value : level, min:1, max:32, text:msgs.TX082 },
				{ key : "IP_PATTERN", value : ip, min:7, max:32, text:msgs.TX175 },
				{ key : "TEL_PATTERN", value : hp, required:false, min:11, max:13, text:msgs.TX188 },
				{ key : "TEL_PATTERN", value : tel, required:false, min:9, max:13, text:msgs.TX192 },
				{ key : "MAIL_PATTERN", value : mail, required:false, min:10, max:50, text:msgs.TX132 }
			 ];
			
			var retObj = nullChk(objArr);
			if (!retObj.ret){
				$(".modalWarnText").show();
				$(".modalWarnText > span").text(retObj.msg);
				
				return;
			}
			
			//유효성 검사
			retObj = validChk(objArr);
			if (!retObj.ret){
				$(".modalWarnText").show();
				$(".modalWarnText > span").text(retObj.msg);
				return;
		    }
			
			//관리자 IP 중복체크
			$.ajax({
				url: "/admIpIdModifyChk",
				contentType: "application/json; charset=utf-8",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj3),
				error: function(e){
					console.log("admIpIdModifyChk err : "+e.responseText);
					alert(msgs.AL007);
				},
				success: function(data){
					if(data > 0) {
						alert(msgs.AL004);
					} else {
						//Lv1 ID 수 체크 (최대 2명)
						if(level == 1){
							$.ajax({
								url: "/admLvNumChk",
								contentType: "application/json; charset=utf-8",
								type: "POST",
								cache: false,
								dataType: "json",
								data: JSON.stringify(dataObj2),
								error: function(e){
									console.log("admLvNumChk err : "+e.responseText);
								},
								success: function(data){
									if(data < 2) {
										$.ajax({
											contentType: "application/json; charset=utf-8",
											url: "/admModify2",
											type: "POST",
											cache: false,
											dataType: "json",
											data: JSON.stringify(dataObj2),
											error: function(e){
												console.log("modify err : "+e.responseText);
												alert(msgs.TX009 +msgs.AL002);
											},
											success: function(responseData) {
												var myJObject = eval(responseData);
											    var result = myJObject.result;
											    
											   	if(result == "success"){
											   		alert(msgs.TX009 +msgs.AL001);
											   		window.location.reload();
											   	} else {
											   		alert(msgs.TX009 +msgs.AL002);
											   	}
											}
										});		
									} else {
										alert(msgs.AL006);
									}
								}
							});
						} else {
							$.ajax({
								contentType: "application/json; charset=utf-8",
								url: "/admModify2",
								type: "POST",
								cache: false,
								dataType: "json",
								data: JSON.stringify(dataObj2),
								error: function(e){
									console.log("modify err : "+e.responseText);
									alert(msgs.TX009 +msgs.AL002);
								},
								success: function(responseData) {
									var myJObject = eval(responseData);
								    var result = myJObject.result;
								    
								   	if(result == "success"){
								   		alert(msgs.TX009 +msgs.AL001);
								   		window.location.reload();
								   	} else {
								   		alert(msgs.TX009 +msgs.AL002);
								   	}
								}
							});
						}
					}
				}
			});
		}
	}
}

//삭제 모달
function modalDeleteBtn(){
	var admIdx = $(":input:radio[name=selectAdmIdx]:checked").val(),
		id = $(":input:radio[name=selectAdmIdx]:checked").parent().parent().children().eq(2).text(),
		ip = $(":input:radio[name=selectAdmIdx]:checked").parent().parent().children().eq(9).text(),
		msg = "관리자 삭제 : ID = "+id;
	
	var dataObj = {
			idx: Number(admIdx),
			id: id,
			ip: ip,
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/admDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert(msgs.TX005 +msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
		   		alert(msgs.TX005 +msgs.AL001);
		   		window.location.reload();
		   	} else {
		   		alert(msgs.TX005 +msgs.AL002);
		   	}
		}
	});
}

function admVaild(objArr, id, pswd, pswd_chk, pswdLen){
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		vaildChk = 0;
		return;
	}
	
	//ID 중복 확인 체크
	if(idChkValue < 1 && mode < 1) {
		event.stopPropagation();
        event.preventDefault();
        
        $(".modalWarnText").show();
		$(".modalWarnText > span").text(msgs.DI042);
		
		vaildChk = 0;
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		vaildChk = 0;
		return;
    }
	
	//Password 일치 여부 체크
	if(pswd != pswd_chk) {  
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(msgs.DI043);
		
		vaildChk = 0;
		return;
	} else {
		//Password 유효성 검사
		$(".modalWarnText").hide();
		event.stopPropagation();
        event.preventDefault();
		//var key = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^*+=-])(?=.*[0-9])/;
		
		//Password 길이 체크
		if(pswd.length < 9 || pswd.length > pswdLen) {
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("Password는 9~"+pswdLen+"자를 사용하세요.");
			
			vaildChk = 0;
			return;
		}
		
		//Password 형식 체크
//		var pattern = eval(key);
//		if (!pattern.test(pswd)){
//			event.stopPropagation();
//	        event.preventDefault();
//	        
//			$(".modalWarnText").show();
//			$(".modalWarnText > span").text("Password에 영문대/소문자,숫자,특수문자를 사용하세요.");
//			
//			vaildChk = 0;
//			return;
//        }
		
		//Password ID 포함여부 체크
		if (pswd.search(id) > -1 ){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI044);
			
			vaildChk = 0;
			return ;
		}
		
		//Password 키보드 연속문자 포함여부 체크
		if(!vaildKeyBoard(pswd)) {
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI045);
			
			vaildChk = 0;
			return ;
		}
		
		//Password 동일문자 포함여부 체크
//		if(samePswdChk(pswd)) {
//			event.stopPropagation();
//			event.preventDefault();
//			
//			$(".modalWarnText").show();
//			$(".modalWarnText > span").text("Password에 반복되는 문자가 포함되어 있습니다.");
//			
//			vaildChk = 0;
//			return ;
//		}
	}
	
	vaildChk = 1;
}

//관리자 패스워드 초기화 
function modalInitBtn(){
	var admIdx = $(":input:radio[name=selectAdmIdx]:checked").val(),
		id = $(":input:radio[name=selectAdmIdx]:checked").parent().parent().children().eq(2).text(),
		msg = msgs.MN010+ msgs.TX189+ msgs.TX187 + " : "+ msgs.TX001 +" = "+id;

	var dataObj = {
			idx: Number(admIdx),
			id: id,
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/admInit",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("init err : "+e.responseText);
			alert(msgs.TX187+ msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
		   		alert(msgs.TX187+ msgs.AL001);
		   		window.location.reload();
		   	} else {
		   		alert(msgs.TX187+ msgs.AL002);
		   	}
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text(msgs.MN010+msgs.TX008);
	$("#modalRegistBtn").text(msgs.TX008);
	
	$('#modalAdmId').val("");
	$('#modalAdmId').attr('disabled', false);
	$('.modalChkBtn').attr('disabled', false);
	
	$('#modalAdmPswd').val("");
	$('#modalAdmPswdChk').val("");
	
	$('#modalAdmName').val("");
	$('#modalAdmLevel').val("");
	
	$('#modalAdmUse').prop("checked", true);

	$('#modalAdmIp').val("");
	$('#modalAdmDept').val("");
	$('#modalAdmHp01').val("");
	$('#modalAdmHp02').val("");
	$('#modalAdmHp03').val("");
	$('#modalAdmTel01').val("");
	$('#modalAdmTel02').val("");
	$('#modalAdmTel03').val("");
	$('#modalAdmMail01').val("");
	$('#modalAdmMail02').val("");
	$('#modalAdmIdx').val("");
	
	$('.modalIdChkText').hide();
	$('.modalIdChkText').val("");
	$('.modalWarnText').hide();
	$('.modalWarnText').val("");
	
	$(".modalIpChkText").text("");
	
	$(".modalAdmIpDiv").hide();
	$(".modal-adm-dialog").css({"width": "500px"});
	$("#modalSvrKeySearch").val("");
}

function admPswdChkModalBtn(){
	var id = $(".hidden-xs").text(),
		pswd = $("#admPswdChk").val();
	
	//비밀번호 암호화
	var encPswd = CryptoJS.SHA512(pswd);
	
	var dataObj = {
		id: id,
		pswd: encPswd.toString()
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:100, text:msgs.TX002}
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
	    event.preventDefault();
		
		$(".admPswdChkModalWarnText").show();
		$(".admPswdChkModalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/admPswdChk",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("admPswdChk err : "+e.responseText);
			alert(msgs.DI043);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
				var admIdx = $(":input:radio[name=selectAdmIdx]:checked").val();
				
				var dataObj = {
						idx: Number(admIdx)
				}
		   		
		   		$.ajax({
					url: "/admModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("admModifyView err : "+e.responseText);
					},
					success: function(data){
						mode = 1;
						
						$(".modal-title").text(msgs.MN010+msgs.TX009);
						$("#modalRegistBtn").text(msgs.TX009);
						
						$('#modalAdmId').val(data[0].id);
						$('#modalAdmId').attr('disabled', true);
						$('.modalChkBtn').attr('disabled', true);
						
						$('#modalAdmName').val(data[0].name);
						$('#modalAdmLevel').val(data[0].level).prop("selected", true);
						
						if(data[0].use_yn != 2) {
							$('#modalAdmUse').prop("checked", true);
						} else {
							$('#modalAdmUse').prop("checked", false);
						}

						$('#modalAdmIp').val(data[0].ip);
						$(".modalIpChkText").text(data[0].ip);
						$('#modalAdmDept').val(data[0].dept);
						
						if (data[0].hp !=null){
							var hpArr = data[0].hp.split("-");
							$('#modalAdmHp01').val(hpArr[0]);
							$('#modalAdmHp02').val(hpArr[1]);
							$('#modalAdmHp03').val(hpArr[2]);
						}
						if ( data[0].tel !=null){
							var telArr = data[0].tel.split("-");
							$('#modalAdmTel01').val(telArr[0]);
							$('#modalAdmTel02').val(telArr[1]);
							$('#modalAdmTel03').val(telArr[2]);
						}
						if ( data[0].mail !=null){
							var mailArr = data[0].mail.split("@");
							$('#modalAdmMail01').val(mailArr[0]);
							$('#modalAdmMail02').val(mailArr[1]);
						}
						
						$('#modalAdmIdx').val(data[0].idx);
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#admModal').modal('show');
					}
				});
		   	} else {
		   		alert(msgs.DI043);
		   	}
		}
	});
	
	$('#admPswdChkModal').modal('hide');
}

//Key 선택
function modalAdmIpSelectBtn(){
	var selKey = $(":input:radio[name=selectAdmIp]:checked").val();
	
	$('#modalAdmIp').val(selKey);
	
	$(".modalAdmIpDiv").hide();
	$(".modal-adm-dialog").css({"width": "500px"});
	$("#modalSvrKeySearch").val("");
}

function admIpList() {
	var level = $("#modalAdmLevel option:selected").val(),
		search = $("#modalSvrKeySearch").val();
	
	if(!level){
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(msgs.TX082+msgs.AL009);
	} else {
		var dataObj = {
			level: level,
			ip: search
		}
		
		//IP 리스트
		$.ajax({
			url: "/admIpList",
			contentType: "application/json; charset=utf-8",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("admIpList err : "+e.responseText);
			},
			success: function(data){
				var ipListData = data.ipList;
				
				$(".modalAdmIpTable > tbody").find("tr").remove();
				
				$.each(ipListData, function(i){
					$(".modalAdmIpTable > tbody").append("<tr><td><input type=radio id='selectAdmIp' name='selectAdmIp' value='"+ipListData[i].ip+"'/></td><td>"+ipListData[i].ip+"</td></tr>");
				});
			},
			complete: function(response, textStatus) {
				$(".modal-adm-dialog").css({"width": "720px"});
				$(".modalAdmIpDiv").show();
				
				$(".modalWarnText").hide();
				$(".modalWarnText > span").text("");
			}
		});
	}
}