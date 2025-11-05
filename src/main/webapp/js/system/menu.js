//0: 등록, 1: 수정
var mode = 0;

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
		
		var form = document.getElementById("menuForm");
		
		document.getElementById("page").value = page;
		
		form.submit();
	});
	
	//등록 버튼
	$("#menuRegistBtn").click(function(){
		modalClear();
		
		$('#menuModal').modal('show');
	});

	//수정 버튼
	$("#menuModifyBtn").click(function(){    
		var menuIdx = $(":input:radio[name=selectMenuIdx]:checked").val();
		
		var dataObj = {
				menu_idx: Number(menuIdx)
		}
		
		$.ajax({
			url: "/menuModifyView",
			contentType: "application/json; charset=utf-8",
			data: JSON.stringify(dataObj),
			type: "POST",
			error: function(e){
				console.log("menuModifyView err : "+e.responseText);
			},
			success: function(data){
				mode = 1;
				
				$(".modal-title").text(msgs.TX237+" "+msgs.TX009);
				$("#modalRegistBtn").text(msgs.TX009);
				
				$('#modalMenuDiv').val(data[0].menu_div).prop("selected", true);
				$('#modalMenuTop').val(data[0].menu_top); // 상위 메뉴 추가 
				$('#modalMenuCode').val(data[0].menu_code);
				$('#modalMenuMsgCode').val(data[0].msg_code);
				
				$(".modalMenuNameDiv").css("display","block");
				$(".modalMenuName").text(data[0].menu_name);
				
				if(data[0].use_yn != 2) {
					$('#modalMenuUse').prop("checked", true);
				} else {
					$('#modalMenuUse').prop("checked", false);
				}
				
				$('#modalMenuUrl').val(data[0].url);
				$('#modalMenuLevel').val(data[0].level).prop("selected", true);
				$('#modalMenuSort').val(data[0].sort);
				$('#modalMenuNote').val(data[0].note);
				$('#modalMenuIdx').val(data[0].menu_idx);
			},
			complete: function(response, textStatus) {
				$(".modalWarnText").hide();
				$('#menuModal').modal('show');
			}
		});
	});

	//삭제 버튼
	$("#menuDeleteBtn").click(function(){
		$('#menuDelModal').modal('show');
	});
	
	/*//메뉴 코드 검색 버튼
	$("#modalMenuSearchBtn").click(function(){
		var menu_code = $("#modalMenuCode").val();
		
		var dataObj = {
				menu_code: menu_code
		}
	});*/
	
	//메시지 코드 검색 버튼
	$("#modalMsgSearchBtn").click(function(){
		
		var menu_div = $("#modalMenuDiv option:selected").val(); 
		//var msg_code = $("#modalMenuMsgCode").val();	// 메시지 코드 값 input은 어차피 안 넣으니 생략
		
		var dataObj = {
			menu_div: menu_div
		} 
		
		if(!menu_div){ 				// '상위메뉴' : '1', '메뉴' : '2'
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI089);
		} else if(menu_div == "1"){	// '상위메뉴(1)'인 경우, 하단에 위치한 '상위 메뉴' 영역 hide				
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI090);
		} else if(menu_div == "2"){	// '하위메뉴(2)'인 경우, 우측에 '메시지 코드' 목록 영역 show 
			//메시지 코드 리스트
			$.ajax({
				url: "/messageCodeList",
				contentType: "application/json; charset=utf-8",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("messageCodeList err : "+e.responseText);
				},
				success: function(data){
					var messageCodeListData = data.messageCodeList;
					
					console.log(messageCodeListData);
					
					$(".modalMessageCodeTable > tbody").find("tr").remove();
					
					$.each(messageCodeListData, function(i){
						$(".modalMessageCodeTable > tbody").append("<tr><td><input type=radio name='selectMessageCode' value='"+messageCodeListData[i].code+"'/></td><td>"+messageCodeListData[i].code+"</td></tr>");
					});
				},
				complete: function(response, textStatus) {
					$(".modal-dialog").css({"width": "720px"});
					$(".modalMenuTopDiv").hide();
					$(".modalMessageCodeDiv").show();
					
					$(".modalWarnText").hide();
					$(".modalWarnText > span").text("");
				}
			});
		} 
				
		
	});
	
	
	// 상위메뉴 검색 버튼
	$("#modalMenuTopSearchBtn").click(function(){
		//debugger;
		var menu_div = $("#modalMenuDiv option:selected").val();
		
		if(!menu_div){ 				// '상위메뉴' 선택 시에는 '1', '메뉴' 선택 시에는 '2'
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI089);
		} 
		else{
			var dataObj = {			
				menu_div: Number(1)	// 메뉴구분 값이 '메뉴'일 때도, 최상위메뉴만 보이게 할 거니까 menu_div 값을 '1'로 하드코딩 (select * from menu where menu_div = 1; 결과와 같게 하기 위함)
			}
			
			//상위 메뉴 리스트
			$.ajax({
				url: "/menuTopList",
				contentType: "application/json; charset=utf-8",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("menuTopList err : "+e.responseText);
				},
				success: function(data){
					var menuTopListData = data.menuTopList;
					//console.log(menuTopListData);
					
					$(".modalMenuTopTable > tbody").find("tr").remove();
					
					$.each(menuTopListData, function(i){ 
						$(".modalMenuTopTable > tbody").append("<tr><td><input type=radio name='selectMenuTop' value='"+menuTopListData[i].menu_code+"'/></td><td>"+menuTopListData[i].menu_name+"</td></tr>");
					});
				},
				complete: function(response, textStatus) {
					$(".modal-dialog").css({"width": "720px"});
					$(".modalMessageCodeDiv").hide();
					$(".modalMenuTopDiv").show();
					
					$(".modalWarnText").hide();
					$(".modalWarnText > span").text("");
				}
			});
		}
	});
	
	//메뉴구분 변경 시 상위 메뉴 선택 초기화
	$("#modalMenuDiv").change(function(){	
		$("#modalMenutop").val("");	// 메뉴구분 값이 바뀔 때마다 상위메뉴 영역 값 초기화 
		
		var menu_div = $("#modalMenuDiv option:selected").val(); // #modalMenuDiv 값을 저장하는 var 변수 선언 
		
		if(!menu_div){ 				// 메뉴구분 값이 선택이 안 된 경우, 
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI089);
			
			$(".liMenuTop").hide();
			$(".modalMenuTopDiv").hide();
			$(".modalMessageCodeDiv").hide(); // 메시지 코드 div 추가
			$(".modal-dialog").css({"width": "500px"});
			$("#modalSvrKeySearch").val("");
			
		}else if(menu_div == "1"){	// 메뉴구분 값이 '상위메뉴(1)'인 경우, 'liMenuTop' hide
			$(".liMenuTop").hide();
			$(".modalMenuTopDiv").hide();
			$(".modalMessageCodeDiv").hide(); // 메시지 코드 div 추가
			$(".modal-dialog").css({"width": "500px"});
			$("#modalSvrKeySearch").val("");
		}else if(menu_div == "2"){	// 메뉴구분 값이 '메뉴(2)'인 경우, 'liMenuTop' show 해주고 
			$(".liMenuTop").show();
		}
		
		$(".modalMenuTopTable > tbody").find("tr").remove();
	});
	
});

function search() {
	debugger;
	var form = document.getElementById("menuForm"),
	menuDiv = $("#selectMenuDiv option:selected").val(),
	menuCode = $("#selectMenuCode").val(),
	selectMenuName = $("#selectMenuName").val(),
	selectMenuUse = $("#selectMenuUse option:selected").val(),
	selectMenuLevel = $("#selectMenuLevel option:selected").val(); 
	

	form.submit();

	return false;
}

function goPage(page) {
	var form = document.getElementById("menuForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}

//등록/수정 모달
function modalRegistBtn(){
	var menu_idx = $("#modalMenuIdx").val(), 
		menu_div = $("#modalMenuDiv option:selected").val(),
		menu_top = $("#modalMenuTop").val(),
		menu_code = $("#modalMenuCode").val(),
		msg_code = $("#modalMenuMsgCode").val(),
		use_yn = ($("input:checkbox[name=modalMenuUse]").is(":checked") == true) ? 1 : 2,
		url = $("#modalMenuUrl").val(),
		level = $("#modalMenuLevel").val(),
		sort = $("#modalMenuSort").val(),
		note = $("#modalMenuNote").val();
	
	var dataObj = {
			menu_idx: Number(menu_idx),
			menu_div: Number(menu_div),
			menu_top: menu_top,
			menu_code: menu_code,
			msg_code: msg_code,
			use_yn: Number(use_yn),
			url: url,
			level: Number(level),
			sort: Number(sort),
			note: note
	}
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/menuRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(msgs.TX008+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(msgs.TX008+msgs.AL001);
			   		window.location.reload();
			   	} else {
			   		alert(msgs.TX008+msgs.AL002);
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/menuModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("modify err : "+e.responseText);
				alert(msgs.TX009+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(msgs.TX009+msgs.AL001);
			   		window.location.reload();
			   	} else {
			   		alert(msgs.TX009+msgs.AL002);
			   	}
			}
		});
	}
}

//삭제 모달
function modalDeleteBtn(){
	var menuIdx = $(":input:radio[name=selectMenuIdx]:checked").val();
	
	var dataObj = {
			menu_idx: Number(menuIdx)
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/menuDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert(msgs.TX010+msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		    
		   	if(result == "success"){
		   		alert(msgs.TX010+msgs.AL001);
		   		window.location.reload();
		   	} else {
		   		alert(msgs.TX010+msgs.AL002);
		   	}
		}
	});
}

//모달 초기화
function modalClear(){
	mode = 0;
	
	$(".modal-title").text("메뉴 등록");
	$("#modalRegistBtn").text("등록");
	
	$('#modalMenuDiv').val("");
	$('#modalMenuTop').val("");
	$('#modalMenuCode').val("");
	$('#modalMenuMsgCode').val("");
	
	$(".modalMenuNameDiv").css("display","none");
	$(".modalMenuName").text("");
	
	$('#modalMenuUse').prop("checked", true);
	
	$('#modalMenuUrl').val("");
	$('#modalMenuLevel').val("");
	$('#modalMenuSort').val("");
	$('#modalMenuNote').val("");
	$('#modalMenuIdx').val("");
	
	$(".modalMenuTopDiv").hide();
	$(".modalMessageCodeDiv").hide(); // 메시지 코드 div 추가
	$(".modal-dialog").css({"width": "500px"});
	$("#menuTopModalSvrKeySearch").val("");	// 상위메뉴 div 영역 최상단 검색 창
	$("#msgCodeModalSvrKeySearch").val("");	// 메시지코드 div 영역 최상단 검색 창 
}

//Key 선택
function modalMenuTopSelectBtn(){
	var selKey = $(":input:radio[name=selectMenuTop]:checked").val();
	
	$('#modalMenuTop').val(selKey);
	
	$(".modalMenuTopDiv").hide();
	$(".modal-dialog").css({"width": "500px"});
	$("#menuTopModalSvrKeySearch").val("");	// 상위메뉴 div 영역 최상단 검색 창
}

// enterKeyEvent 수행 시 실행되는 콜백 함수 
function menuTopList(){
	debugger;
	var menu_div = $("#modalMenuDiv option:selected").val(),
		search = $("#menuTopModalSvrKeySearch").val();
		
		if(!menu_div){ 				// '상위메뉴' 선택 시에는 '1', '메뉴' 선택 시에는 '2'
			$(".modalWarnText").show();
			$(".modalWarnText > span").text("메뉴 구분을 선택하세요.");
		} else {	// start of else : menu_div 값이 있는 경우
			var dataObj = {			
				menu_div: Number(1),
				menu_name: search	
			}
			
			//상위 메뉴 리스트
			$.ajax({	// start of ajax
				url: "/menuTopList",
				contentType: "application/json; charset=utf-8",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("menuTopList err : "+e.responseText);
				},
				success: function(data){
					var menuTopListData = data.menuTopList;
					
					console.log(menuTopListData);
					
					$(".modalMenuTopTable > tbody").find("tr").remove();
					
					$.each(menuTopListData, function(i){
						$(".modalMenuTopTable > tbody").append("<tr><td><input type=radio name='selectMenuTop' value='"+menuTopListData[i].menu_code+"'/></td><td>"+menuTopListData[i].menu_name+"</td></tr>");
					});
				},
				complete: function(response, textStatus) {
					$(".modal-dialog").css({"width": "720px"});
					$(".modalMenuTopDiv").show();
					
					$(".modalWarnText").hide();
					$(".modalWarnText > span").text("");
				}
			});		// end of ajax
		}			// end of else
}

// enterKeyEvent 수행 시 실행되는 콜백 함수 
function messageCodeList(){
	var menu_div = $("#modalMenuDiv option:selected").val(),
		search = $("#msgCodeModalSvrKeySearch").val();
		
		if(!msg_code){ 				
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(msgs.DI091);
		} else {
			var dataObj = {
				menu_div: menu_div,			
				msg_code: search	
			}
			
			// 메시지 코드 리스트
			$.ajax({
				url: "/messageCodeList",
				contentType: "application/json; charset=utf-8",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("messageCodeList err : "+e.responseText);
				},
				success: function(data){
					var messageCodeListData = data.messageCodeList;
					
					console.log(messageCodeListData);
					
					$(".modalMessageCodeTable > tbody").find("tr").remove();
					
					$.each(messageCodeListData, function(i){
						$(".modalMessageCodeTable > tbody").append("<tr><td><input type=radio name='selectMessageCode' value='"+messageCodeListData[i].msg_code+"'/></td><td>"+messageCodeListData[i].msg_code+"</td></tr>");
					});
				},
				complete: function(response, textStatus) {
					$(".modal-dialog").css({"width": "720px"});
					$(".modalMessageCodeDiv").show();
					
					$(".modalWarnText").hide();
					$(".modalWarnText > span").text("");
				}
			});
		}
}

//Key 선택
function modalMessageCodeSelectBtn(){
	var selKey = $(":input:radio[name=selectMessageCode]:checked").val();
	
	$('#modalMenuMsgCode').val(selKey);
	
	$(".modalMessageCodeDiv").hide();
	$(".modal-dialog").css({"width": "500px"});
	$("#msgCodeModalSvrKeySearch").val("");	// 메시지코드 div 영역 최상단 검색 창
}