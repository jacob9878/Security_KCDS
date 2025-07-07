//0: 등록, 1: 수정
var mode = 0;
var protocolChkValue = 0;
const visibleCount = 4;
let startIndex = 0;
let syncTag = true;
//새로고침 대비
$(document).on('keydown', function(e) {
    if (e.key === 'F5' || (e.ctrlKey && e.key === 'r')) {
        e.preventDefault();
        search();
    }
});

$(function() {
	
	// 메뉴 클릭시 동기화 여부 확인 절차 추가
	$('.sidebar-menu a').on('click', function (e) {
		syncTag = $("#syncTag").val();
		console.log("syncTag : " + syncTag);
		if( syncTag != "true" ){
			e.preventDefault(); // (선택) 링크 이동 막기
			alert(msgs.DI026 + "\n" + msgs.DI027);
		}
	});	

	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	// Protocol Version 선택시 재 조회
	$("#selectProtocolVer").change(function(){
		 // 버전 인덱스 변경 시 탭 초기화
		 $("#selectTabIdx").val("0");
		search();
	}); 
	
	// L4 protocol 선택시 L7프로토콜 선택
	$(".l4Selectbox").change(function(){
		var id = $(this).attr("id");
		var l4Protocol = $("#"+id+" option:selected").text();
		var l7Protocol = $(this).closest('li, tr').find('.l7Selectbox').attr("id");
		if(l4Protocol != msgs.TX036){
			getL7Protocol(l4Protocol, l7Protocol);
		}
		else{
			$("#"+l7Protocol).find("option").remove().end().append("<option value=''>"+msgs.TX036+"</option>");
		}
		search();
	}); 
		
	//프로토콜 리스트
	$.ajax({
		url: "/protocolSelectList",
		contentType: "application/json",
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			//select box 초기화
			$("#selectProtocol").find("option").remove().end().append("<option value=''>"+msgs.TX036+"</option>");
			$("#modalProtocol").find("option").remove().end().append("<option value=''>"+msgs.TX041+"</option>");
			var protocolData = result.protocolSelectList;
			var selectVer = $("#selectProtocolVerValue").val();
			$.each(protocolData, function(i){
				if(selectVer == protocolData[i].grp_name){
					$("#selectProtocol").append("<option value='"+protocolData[i].grp_name+"'selected='selected'>"+protocolData[i].msg_code+"</option>")
				} else {
					$("#selectProtocol").append("<option value='"+protocolData[i].grp_name+"'>"+protocolData[i].msg_code+"</option>")
				}
			}); 
			$.each(protocolData, function(i){
				$("#modalProtocol").append("<option value='"+protocolData[i].grp_name+"'>"+protocolData[i].msg_code+"</option>")
			}); 
		}
	});
	
	//L7변경 시 옵션 불러오기
	$("#selectL7Protocol").change(function(){
		if ( $(this).val() != "" ){
			$("#selectProtocolVer").val("");
		}
		search();
	});
	
	$('#protocolSynctBtn').click(function(){
		$("#syncModal").modal("show");
		$("#syncModal  .btn-default").attr("id", "protocolSync");
	});
	
	//이전 탭 버튼
    $('#prevBtn').on('click', function () {
        if (startIndex > 0) {
            startIndex--;
            updateTabs();
        }
    });

	// 이후 탭 버튼
    $('#nextBtn').on('click', function () {
        if (startIndex + visibleCount < $tabs.length) {
            startIndex++;
            updateTabs();
        }
    });
    
	const $tabs = $('#tabWrapper .tab');
    // 탭 클릭 시 이동
    $tabs.on('click', function () {
        const url = $(this).data('url');
        $tabs.removeClass('active');
        $(this).addClass('active');
        $("#selectTabIdx").val($tabs.index(this));
        var searchObj = {"version_idx" : $("#selectProtocolVer").val()};
        $(".bodyContent").load(url, searchObj);
    });

    // 초기 렌더링
    updateTabs();
    let savedIndex = $("#selectTabIdx").val();
    if (!isNaN(savedIndex) && savedIndex >= 0 && savedIndex < $tabs.length) {
        $tabs.removeClass('active');
        $tabs.eq(savedIndex).addClass('active');
		
        // 해당 탭이 보이도록 startIndex 조정
        if (savedIndex >= startIndex + visibleCount) {
            startIndex = savedIndex - visibleCount + 1;
            console.log("savedIndex : " + savedIndex);
        }
      
        $(".bodyContent").load($tabs.eq(savedIndex).data('url'), {"version_idx" : $("#selectProtocolVer").val()});
    }
    
	function updateTabs() {
	    $tabs.hide();
	    $tabs.slice(startIndex, startIndex + visibleCount).show();
	}
});//end

//프로토콜상세 동기화
$(document).on('click', '#protocolSync', function(e) {
	e.stopImmediatePropagation();

	var	msg =  msgs.MN048+" "+msgs.TX011,
		tabId = "#naPolicy";
	
	$("#syncTag").val("true");
		
	var dataObj = {
			msg : msg,
			tabId : tabId
	}
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/policySync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("protocolSync err : "+e.responseText);
		   	alert(msgs.TX011+msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
		   	if(result == "success"){
		   		alert(msgs.TX011+msgs.AL001);
		   	} else {
		   		alert(msgs.TX011+msgs.AL002);
		   	}
		   	$("#syncModal").modal("hide");
		}
	});
});

function search() {
	var form = document.getElementById("protocolDetailForm");
	syncTag = $("#syncTag").val();
	if ($(form).find('input[name="syncTag"]').length === 0) {
		const newInput = $('<input>', {
			type: 'hidden',
			name: 'syncTag',
			value: syncTag
		});
		$(form).append(newInput);
	}else{
		$('input[name="syncTag"]').val(syncTag);
	}
	
	form.action = "/protocolDetail";
	form.submit();
	return false;
}

// L7옵션 선택 시 L4 옵션 가져오기
function getL7Protocol( l4Protocol, l7Protocol, selecteKey){
	var dataObj = {
		grp: "protocol",
		grp_name: l4Protocol
	}
	$.ajax({
		url: "/getCodeLists",
		contentType: "application/json",
		type: "POST",
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			//select box 초기화
			$("#"+l7Protocol).find("option").remove().end().append("<option value=''>"+msgs.TX036+"</option>");
			var protocolData = result.codeList;
			$.each(protocolData, function(i){
				$("#"+l7Protocol).append("<option value='"+protocolData[i].msg_code+"' "+(protocolData[i].msg_code == selecteKey? "selected" : "")+">"+protocolData[i].msg_code+"</option>")
			});
		}
	});
}