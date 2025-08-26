
//0: 등록, 1: 수정
var mode = 0;

window.onload = function(){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
};

//filter_command 삭제
$(document).on('click', '#filterCommandDeleteBtn', function(e) {
	  const idx_checked = $("input[type=checkbox][name=selectfilterCommandIdx]:checked");
	    
	    if (idx_checked.length === 0) {
	        $("#warnModal .modalWarnSubMsg").text(msgs.TX008 + msgs.DI008);
	        $("#warnModal").modal("show");
	        return;
	    }
	    
	// 선택된 Command 인덱스 리스트
	    const filtercomandIdxList = idx_checked.map(function () {
	        return Number($(this).val());
	    }).get(); // => [1, 2, 3, ...] 
	
	e.stopImmediatePropagation();
	var msg =  msgs.PT010+" "+msgs.TX140+msgs.TX010+" "+msgs.TX112+" = "+idx_checked;
	
	var dataObj = {
			filtercomandIdxList: filtercomandIdxList,
			msg: msg
	}
	deleteAjax("/filterCommandDelete", dataObj);
});

$(function() {
	
	$("input[name=selectCommandIdx]").click(function(event) {
	    event.stopPropagation();
		$("#commandCheckbox").find("span").text($("input[name=selectCommandIdx]:checked").length);
	});
	
	$("input[name=selectfilterCommandIdx]").click(function(event) {
	    event.stopPropagation();
		$("#filterCommandCheckbox").find("span").text($("input[name=selectfilterCommandIdx]:checked").length);
	});
	
	$("tr.selectCommandTr").click(function(){
		checkboxClickListEvent(this, 'commandCheckbox');
	});
	
	$("tr.selectFilterCommandTr").click(function(){
		checkboxClickListEvent(this, 'filterCommandCheckbox');
	});
	
	mergetables("commandTable");
	mergetables("filterCommandTable");
	//동록 마임 타입 전체 선택기능
	$("#selectCommandIdxAll").change(function(){
		var checked = $(this).prop("checked");
		$("#commandTable > tbody > tr").each(function() {
			if ( $(this).is(':visible') ){
				$(this).find("input[name=selectCommandIdx]").prop("checked", checked);
			}
	    });
		$("#commandCheckbox").find("span").text($("input[name=selectCommandIdx]:checked").length);
	});
	//동록 커맨드 타입 전체 선택기능
	$("#selectfilterCommandAll").change(function(){
		var checked = $(this).prop("checked");
		$("#filterCommandTable > tbody > tr").each(function() {
			if ( $(this).is(':visible') ){
				$(this).find("input[name=selectfilterCommandIdx]").prop("checked", checked);
			}
	    });
		$("#filterCommandCheckbox").find("span").text($("input[name=selectfilterCommandIdx]:checked").length);
	});
	
	// command 검색
	$("#selectCommand").on("keyup", function() {
	    var value = $(this).val().toLowerCase();
	    $("#commandTable > tbody > tr").filter(function() {
	        // 두 번째 <td> (index 1) 안의 텍스트만 검사
	        var command_Text = $(this).find("td").eq(1).text().toLowerCase();
	        return $(this).toggle(command_Text.indexOf(value) > -1);
	    });
	    $("#selectCommandIdxAll").prop("checked", false);
		mergetables("commandTable");
	});
	
	// filter_command 검색
	$("#selectFilterCommand").on("keyup", function() {
	    var value = $(this).val().toLowerCase();
	    $("#filterCommandTable > tbody > tr").filter(function() {
	       // 두 번째 <td> (index 1) 안의 텍스트만 검사
	        var filter_mime_Text = $(this).find("td").eq(1).text().toLowerCase();
	        return $(this).toggle(filter_mime_Text.indexOf(value) > -1);
	    });
	    $("#selectfilterCommandIdx").prop("checked", false);
		mergetables("filterCommandTable");
	});
	
	// filtercommand 등록 버튼
	$("#filterCommandRegistBtn").click(function () {
	    const checked = $("input[type=checkbox][name=selectCommandIdx]:checked");
	    
	    if (checked.length === 0) {
	        $("#warnModal .modalWarnSubMsg").text(msgs.TX008 + msgs.DI008);
	        $("#warnModal").modal("show");
	        return;
	    }
	
	    const version_idx = $("#selectProtocolVer").val();
	    console.log('version_idx : ' + version_idx);
	    const division = 1;
	    const blocked = 1;
	
	    // 선택된 command_list 인덱스 리스트
	    const command_idx_list = checked.map(function () {
	        return Number($(this).val());
	    }).get(); // => [1, 2, 3, ...]
	
	    const dataObj = {
	        command_idx_list: command_idx_list,
	        version_idx: Number(version_idx),
	        division: division,
	        blocked: blocked,
	        msg: msgs.PT010 + " " + msgs.TX038 + msgs.TX008 + " : " + msgs.DI009 + " = " + division
	    };
	
	    // AJAX 호출
	    $.ajax({
	        contentType: "application/json; charset=utf-8",
	        url: "/filterCommandRegist",
	        type: "POST",
	        dataType: "json",
	        data: JSON.stringify(dataObj),
	        error: function (e) {
	            console.log(e);
	            alert(msgs.TX008 + msgs.AL002);
	        },
	        success: function (responseData) {
	            const result = responseData.result;
	            if (result === "success") {
	                search_command();
	            } else {
	                alert(msgs.TX008 + msgs.AL002);
	            }
	        }
   	 });
});

	
});
//삭제 ajax 호출
function deleteAjax(url, dataObj){
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: url,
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
		   		$("#deleteModal").modal("hide");
		   		 search_command();
		   	} else {
		   		alert(msgs.TX010+msgs.AL002);
		   	}
		}
	});
}

//조회
function search_command(){
	var searchObj = {"version_idx" : $("#selectProtocolVer").val(), 
					"selectCommand" : $("#selectCommand").val(),
					"selectFilterCommand" : $("#selectFilterCommand").val()};
	$(".bodyContent").load("/protocol/command", searchObj);
}


function mergetables( id ){
	const columnIndex =1; // 병합할 열 인덱스 (0: 첫 번째 열)
	let prevCell = null;
	let rowspan = 1;
	$("#"+id+" tr:visible").each(function () {
		const cell = $(this).find("td").eq(columnIndex);
		if (prevCell && cell.text() === prevCell.text()) {
			rowspan++;
			prevCell.attr("rowspan", rowspan);
			cell.hide(); // 현재 셀은 숨김
		} else {
			prevCell = cell;
			cell.show(); // 현재 셀은 열림
			rowspan = 1;
		}
	});
}