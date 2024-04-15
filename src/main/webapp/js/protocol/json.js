//0: 등록, 1: 수정
var mode = 0;
var demandMode = 0; //0: 정지, 1: 기동

// 1. document.ready 
$(document).ready(function (){
	// 첫 json 관리 실행 시 uri관리 탭에 있는 것을 제외하고 전부 안보이게한다.
	$("#jsonsetting").removeClass("show active in");	
	$("#jsonsetting").hide();
	$("#jsontest").removeClass("show active in");		
	$("#jsontest").hide();
	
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
		if(tabId=="#jsonurisetting"){
			$("#jsonsetting").removeClass("show active in");	
			$("#jsonsetting").hide();
			
			// json관리에서 선택된 라디오 옵션 값 및 jsonSchema 데이터를 초기화 시킨다.
			$('input[name="selectjsonSchemaIdx"]').prop('checked', false);
			$("#jsonSchemaTextarea").text("");
			
			$("#jsontest").removeClass("show active in");		
			$("#jsontest").hide();
			
			$("#selectJsonUriProtocolVer").val(-1);				// 1. URI 관리 탭에서 '프로토콜 버전' select box 초깃값 셋팅
		} else if(tabId=="#jsonsetting"){
			$("#jsonurisetting").removeClass("show active in");
			$("#jsonurisetting").hide();
			$("#jsontest").removeClass("show active in");
			$("#jsontest").hide();
			$("#selectJsonSettingProtocolVer").val(-1);
			$("#jsonTypeSchemaList > tbody").find("tr").remove();
			$("#jsonSchemaTextarea").text("");
			$("#pageNumList").val(10);
			$("#jsonTypeSchemaList > tbody").append("<tr><td colspan='8' class='nosearch_row' style='text-align: center' class='nosearch_row'>" +"검색 결과가 없습니다."+ "</td></tr>");
			$(".total_box2").text("Total 0");
		} else {
			$("#jsonsetting").removeClass("show active in");
			$("#jsonsetting").hide();
			$("#jsonurisetting").removeClass("show active in");
			$("#jsonurisetting").hide();
			$("#jsonDataTextarea").val("");
			$("#jsonDataValidTextarea").val("");
			$("#selectJsonTestProtocolVer").val(-1);
		}
		
		$(tabId).addClass("show active in");
		$(tabId).show();
		$('#tabId').val(tabId);
	
	});
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	setJsonProtocolVerBox();
}); /////////////////// 1. document.ready 끝 ///////////////////

$(function() {
	$("#pageNumList").change(function(){
	var page = $("#page").val(),
	listCount = $("#pageNumList option:selected").val();
		
	var form = document.getElementById("jsonUriSettingForm");
		
	document.getElementById("page").value = page;
		
	form.submit();
});
	
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
// ========================================================== 1. URI 관리 탭 시작 ==========================================================   
	// 1. URI 관리 : 프로토콜 버전 selectbox change 
	$("#selectJsonUriProtocolVer").change(function(){
		search();
	});
	
	//1. URI 관리 탭 내에서 리스트 영역 내 등록 버튼 클릭시 팝업 호출
	$("#jsonUriRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectJsonUriProtocolVer option:selected").val();
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON URI 등록 시 프로토콜 버전이 선택되어야 합니다.");
			$('#jsonUriWarnModal').modal('show');
		} else {
			modalClear();
			$("#jsonUriModal .modal-title").text("JSON URI 등록");
			$("#selectJsonUri").val("0");	// 전체
			$('#jsonUriModal').modal('show');
		}
	});
	
	$("#selectJsonUri").change(function(){
		var jsonUri = $("#selectJsonUri option:selected").val();
		
		if(jsonUri == 1){	// '사용자 입력' 선택한 경우 : 직접 URI 입력 가능하게 show 
			$(".modalJsonUriInputDiv").show();
			$("#modalJsonUriInput").val("");
		}else{				// '전체' 선택한 경우 : 'ALL' 입력
			$(".modalJsonUriInputDiv").hide();
			$("#modalJsonUriInput").val("ALL");
		}
	});
	
	
	// 1. URI 관리 : JSON URI 모달 창에서 '등록/수정' 버튼 클릭 시
	$("#modalJsonUriRegistBtn").click(function(){
		var version_idx = $("#selectJsonUriProtocolVer option:selected").val(),		// 프로토콜 버전 
				uri_key = $("input[name='selectJsonUriIdx']:checked").val(), 		// uri_key
					uri = $("#modalJsonUriInput").val(),							// URI 입력 						
					note = $("#modalJsonUriNote").val(),							// 비고 
				mode_text = (mode < 1) ? "등록" : "수정",								// 모드
					msg = "JSON URI "+mode_text+" : URI = "+uri+", 비고 = "+note;	// 메시지 
		
		var dataObj = {
				version_idx: Number(version_idx),	// 프로토콜 버전 
				uri_key: Number(uri_key),			// idx(uri_key)
				uri: uri,							// * URI (사용자 입력)
				note: note,							// 비고 
				msg: msg							// 메시지 
		}
		
		//필수 값 체크 : URI가 전체일 때랑 사용자 구분일 때 구분해서 (URI 전체일 때는 '비고'만, URI 사용자 입력일 때는 'URI'와 '비고' 둘 다 입력 되게)
		var objArr = [];	
		var selectJsonUri = $("#selectJsonUri option:selected").val();
		
		if (selectJsonUri == 1){	// 사용자 입력(1)
			objArr = [
				{ key : "URI_PATTERN", value : uri, min:1, max:32, text:"URI" },
				{ key : "TEXT_PATTERN", value : note, required:false, min:0, max:256, text:"비고" }
		 	];
		}else{						// 전체(0)
			objArr = [
				{ key : "TEXT_PATTERN", value : note, required:false, min:0, max:256, text:"비고" }
		 	];
		 	dataObj.uri = "ALL";	
		}
		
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
	    
	    if(mode < 1) {	//등록(0)
			$.ajax({
				url: "/jsonUriRegist",
				contentType: "application/json; charset=utf-8",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("jsonUriRegist err : "+e.responseText);
					alert("JSON URI 등록에 실패하였습니다.");
				},
				success: function(responseData) {
					var myJObject = eval(responseData);
				    var result = myJObject.result;
				    
				   	if(result == "success"){
				   		alert("JSON URI 등록에 성공하였습니다.");
				   		
	      				search();
				   	}else if(result == "all"){
						alert("JSON URI 전체 등록은 한 개만 가능합니다.");
						
						search();
				   	}else {
						alert("JSON URI 등록에 실패하였습니다.");
						   
						search();
				   	}
				}
			});
		} else { // 수정(1)
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/jsonUriModify",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(dataObj),
				error: function(e){
					console.log("Json URI modify err : "+e.responseText);
					alert("JSON URI 수정에 실패하였습니다.");
				},
				success: function(responseData) {
					var myJObject = eval(responseData);
				    var result = myJObject.result;
				    
				   	if(result == "success"){
				   		alert("JSON URI 수정에 성공하였습니다.");
				   		
				   		search();
				   	}else if(result == "all"){ 
						alert("JSON URI 전체 수정은 한 개만 가능합니다.");
						
						search();
				   	}else {
						alert("JSON URI 수정에 실패하였습니다.");
						
						search();
					}
				}
			});
		}
	});
	 
	// 1. URI 관리 탭 내에서 수정 버튼 클릭시 팝업 호출
	$("#jsonUriModifyBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectJsonUriProtocolVer option:selected").val(),
			uri_key = $(":input:radio[name=selectJsonUriIdx]:checked").val(); 
		
		var dataObj = {
			uri_key: Number(uri_key),
			version_idx: Number(selectChk) 
		}
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON URI 수정 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#jsonUriWarnModal').modal('show');
		} else {
			if(!uri_key){  
				$(".modalWarnMsg").text("JSON URI를 선택하세요.");
				$(".modalWarnSubMsg").text("* JSON URI 수정 시 JSON URI가 선택되어야 합니다.");
				
				$('#jsonUriWarnModal').modal('show');
			} else {
				$.ajax({
					url: "/jsonUriModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){ 
						console.log("jsonUriModifyView err : "+e.responseText);
					},
					success: function(data){
						modalClear();
						$(".modal-title").text("JSON URI 수정");
						$("#modalJsonUriRegistBtn").text("수정");
						
						var jsonUri = data[0].uri;

						if(jsonUri == "ALL"){	// '전체' 선택한 경우 : 'ALL' 입력
							$("select[name=selectJsonUri] option:contains('전체')").prop("selected", true);
							$(".modalJsonUriInputDiv").hide();
							$("#modalJsonUriNote").val(data[0].note);
						} else{					// '사용자 입력' 선택한 경우 : 직접 URI 입력 가능하게 show 
							$("select[name=selectJsonUri] option:contains('사용자 입력')").prop("selected", true);
							$(".modalJsonUriInputDiv").show();
							$("#modalJsonUriInput").val(data[0].uri); 
							$("#modalJsonUriNote").val(data[0].note);
						}
						
					},
					complete: function(response, textStatus) {
						mode = 1;
						$(".modalWarnText").hide();
						$('#jsonUriModal').modal('show'); 
					}
				});
			}
		}
	});
	
	// 1. URI 관리 탭 내에서 삭제 버튼 클릭 시 
	$("#jsonUriDeleteBtn").click(function(){
		//필수 값 체크
		var version_idx = $("#selectJsonUriProtocolVer option:selected").val(),
			uri_idx = $(":input:radio[name=selectJsonUriIdx]:checked").val();
			
		if(!version_idx || version_idx < 0){
			$(".modalWarnMsg").text("프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON URI 삭제 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#jsonUriWarnModal').modal('show');
		} else {
			if(!uri_idx) {
				$(".modalWarnMsg").text("JSON URI를 선택하세요.");
				$(".modalWarnSubMsg").text("* JSON URI 삭제 시 JSON URI가 선택되어야 합니다.");
				
				$('#jsonUriWarnModal').modal('show');
			} else {
				$(".modalDelSubMsg").text("삭제한 JSON URI(은/는) 복구하실 수 없습니다.");
				$('#jsonUriDelModal').modal('show');
			}
		}
	});
	
	
// ========================================================== 1. URI 관리 탭 끝 ==========================================================  	
	

// ========================================================== 1. json 관리 탭 시작 ==========================================================  		
	//프로토콜 버전 변경시 이벤트
	$("#selectJsonUriProtocolVer").change(function(){
		setJsonUriProtocolVerBox();
		search();
	});
	
	//1. URI 관리 탭 내에서 등록 버튼 클릭시 팝업 호출
	$("#jsonUriRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectJsonUriProtocolVer option:selected").val();
		
		/*
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON URI 등록 시 프로토콜 버전이 선택되어야 합니다.");
			$('#jsonUriWarnModal').modal('show');
		} else {
			modalClear();
			$("#jsonUriModal .modal-title").text("JSON URI 등록");
			$('#jsonUriModal').modal('show');
		}
		*/
		
		// 테스트용
		modalClear();
		$("#jsonUriModal .modal-title").text("JSON URI 등록");
		$('#jsonUriModal').modal('show');
	});
	
	// 1. URI 관리 탭 내에서 수정 버튼 클릭시 팝업 호출
	$("#jsonUriModifyBtn").click(function(){
		
		//필수 값 체크
		var selectChk = $("#selectJsonUriProtocolVer option:selected").val(),
			uri_idx = $(":input:radio[name=selectJsonUriIdx]:checked").val();
		
		var dataObj = {
			idx: Number(uri_idx),
			version_idx: Number(selectChk)
		}
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON URI 수정 시 프로토콜 버전이 선택되어야 합니다.");
			$('#jsonUriWarnModal').modal('show');
		} else {
			if(!uri_idx){
				$(".modalWarnMsg").text("* JSON URI를 선택하세요.");
				$(".modalWarnSubMsg").text("* JSON URI 수정 시 JSON URI가 선택되어야 합니다.");
				
				$('#jsonUriWarnModal').modal('show');
			} else {
				$.ajax({
					url: "/httpConfigModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("httpConfigModifyView err : "+e.responseText);
					},
					success: function(data){
						mode = 1;
						$(".modal-title").text("JSON URI 수정");
						$("#modalJsonUriRegistBtn").text("수정");
						$('#modalJsonUriIdx').val(data[0].idx);
						$('#modalJsonUri').attr('disabled', true);
						$('#modalJsonUri').val(data[0].uri_key).prop("selected", true);
						$('#modalJsonUriNote').val(data[0].note);
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#jsonUriWarnModal').modal('show');
					}
				});
			}
		}
		
		// 테스트용 
		//$("#jsonUriModal .modal-title").text("JSON URI 수정");
		//$("#modalJsonUriRegistBtn").text("수정");
		//$('#modalJsonUri').val(data[0].uri);
		//$('#modalJsonUriNote').val(data[0].note);
		//$("#jsonUriModal").modal('show');
		
	});
	
	// 1. URI 관리 탭 내에서 삭제 버튼 클릭 시 
	$("#jsonUriDeleteBtn").click(function(){
		//필수 값 체크
		var version_idx = $("#selectJsonUriProtocolVer option:selected").val(),
			uri_idx = $(":input:radio[name=selectJsonUriIdx]:checked").val();
			
		if(!version_idx || version_idx < 0){
			$(".modalWarnMsg").text("프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* JSON URI 삭제 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#jsonUriWarnModal').modal('show');
		} else {
			if(!uri_idx) {
				$(".modalWarnMsg").text("JSON URI를 선택하세요.");
				$(".modalWarnSubMsg").text("* JSON URI 삭제 시 JSON URI가 선택되어야 합니다.");
				
				$('#jsonUriWarnModal').modal('show');
			} else {
				modalMode = 0;
				$(".modalDelSubMsg").text("* 삭제한 JSON URI(은/는) 복구하실 수 없습니다.");
				$('#jsonUriDelModal').modal('show');
			}
		}
		
		// 테스트 
		//modalMode = 0;
		//$(".modalDelSubMsg").text("* 삭제한 JSON URI(은/는) 복구하실 수 없습니다.");
		//$('#jsonUriDelModal').modal('show');
		
		
	});
	
	// Schema 생성 버튼 클릭 시 
	$("#modalJsonSchemaCreateBtn").click(function(){
		//var url_path = $("#modalJsonSchemaURLPath").val(),
		//   key_path = $("#modalJsonSchemaKeyPath").val(),
		//	value = $("#modalJsonSchemaValue").val();
		
		/*$(".modal-jsonSchema-dialog").css({"width" : "820px"});
		$(".modalJsonSchemaDiv").show();*/

			// Json Schema 영역 ajax 는 나중에 ^.^ 
			/*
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
			*/
	});
	
	// 3. Json 테스트 : 불러오기 버튼 클릭 시 
	$("#jsonLoadBtn").click(function(){
		$(".modal-jsonTest-dialog").css({"width" : "820px"});
		$("#jsonTestModal").modal('show');
	});
	
});
	
// onClick 이벤트 선언부 시작
// 프로토콜 버전 변경 시 이벤트 
function setJsonProtocolVerBox(){
	
	var protocolVer_json = $("#selected_version_idx").val(); 	// 기존에 선택한 프로토콜 버전 유지 위함
	
	$.ajax({
		url: "/jsonProtocolVerSelectList",
		contentType: "application/json",
		data: JSON.stringify({protocol: 'json'}),
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("setJsonProtocolVerBox");
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			$(".selectJsonProtocolVer").find("option").remove().end().append("<option value='-1'>선택</option>");	//select box 초기화
			
			var protocolData = result.protocolVerSelectList; 	// 프로토콜 버전 리스트 
			var selectVer = $("#selectJsonProtocolVer").val();	// selectbox에서 선택한 프로토콜 버전 
			
			$.each(protocolData, function(i){	// List<ProtocolVersionVO> 형식의 protocolVerSelectList를 protocolData에 넣어줬으니, protocolData에 있는 애들을 i번째까지 반복문 돌려준다. 
				if(selectVer == protocolData[i].version_idx){	
					$(".selectJsonProtocolVer").append("<option value='"+protocolData[i].version_idx+"'selected='selected'>"+protocolData[i].version+"</option>");
				} else {
					$(".selectJsonProtocolVer").append("<option value='"+protocolData[i].version_idx+"'>"+protocolData[i].version+"</option>");
				}
				
				$(".selectJsonProtocolVer").val(protocolVer_json);
			});
		}  
	});
}

function search(){
	var version_idx = $("#selectJsonUriProtocolVer option:selected").val();	// 프로토콜 버전 selectbox 
	var form = document.getElementById("jsonUriSettingForm");				
	document.getElementById("version_idx").value = version_idx;				// 현재 프로토콜 버전을 저장
	document.getElementById("selected_version_idx").value = version_idx;			// 내가 선택한 프로토콜 버전을 유지해주기 위한 selectedVersion
		
	form.submit();
}

function modalClear(){	// 모달 초기화 : URI 관리, JSON 관리, JSON 테스트 탭 내 모달 창에 관한 전반적인 초기화 작업 
	// 1. URI  관리
	$("#selectJsonUri").val("");
	$(".modalJsonUriInputDiv").hide();
	$("#modalJsonUriInput").val("");
	$("#modalJsonUriNote").val("");
	
	// 2. JSON 관리
/*	$("#modalJsonSchemaURLPath").val("");
	$("#modalJsonSchemaKeyPath").val("");
	$("#modalJsonSchemaValue").val("");
	$("#modalJsonSchemaData").val("");
	$("#modalJsonSchemaTextarea").css({"width": "285px", "height": "250px"});
	
	// 3. JSON 테스트
	$("#modal-jsonTest-dialog").css({"width": "820px"});*/
	
}	

function modalJsonUriDeleteBtn(){	// 1. URI 목록에서 '(-) 삭제' 버튼 클릭 시 호출되는 모달에서 '확인' 버튼 클릭 시 발생하는 이벤트 

	//필수 값 체크
	var selectChk = $("#selectJsonUriProtocolVer option:selected").val(),	// 프로토콜 버전 
		uri_key = $(":input:radio[name=selectJsonUriIdx]:checked").val(); 	// URI List radio 
		
	var dataObj = {
		uri_key: Number(uri_key),
		version_idx: Number(selectChk) 
	}
		
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/jsonUriDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert("JSON URI 삭제에 실패하였습니다.");
		},
			success: function(responseData) {
				var myJObject = eval(responseData);
		   		 var result = myJObject.result;
		    
		   	if(result == "success"){ 
		   		alert("JSON URI 삭제에 성공하였습니다.");
		   		
				search();
		   	} else {	// fail
		   		$(".modalWarnMsg").text("JSON URI 삭제 실패");
				$(".modalWarnSubMsg").text("* JSON URI 삭제 실패하였습니다.");
						
				$("#jsonUriWarnModal").modal('show');
				
				search();
		   	}
		}
	});
}

function goPage(page) {
	var form = document.getElementById("jsonUriSettingForm");
	
	document.getElementById("page").value = page;
	
	form.submit();
}
 
// onClick 이벤트 선언 끝 