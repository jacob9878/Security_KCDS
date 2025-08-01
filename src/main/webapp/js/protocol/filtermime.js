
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

//filter_mime 삭제
$(document).on('click', '#filterDeleteBtn', function(e) {
	  const idx_checked = $("input[type=checkbox][name=selectfilterMimeIdx]:checked");
	    
	    if (idx_checked.length === 0) {
	        $("#warnModal .modalWarnSubMsg").text(msgs.TX008 + msgs.DI008);
	        $("#warnModal").modal("show");
	        return;
	    }
	    
	// 선택된 MIME 인덱스 리스트
	    const filtermimeIdxList = idx_checked.map(function () {
	        return Number($(this).val());
	    }).get(); // => [1, 2, 3, ...] 
	
	e.stopImmediatePropagation();
	var msg =  msgs.PT001+" "+msgs.TX140+msgs.TX010+" "+msgs.TX112+" = "+idx_checked;
	
	var dataObj = {
			filtermimeIdxList: filtermimeIdxList,
			msg: msg
	}
	deleteAjax("/filterMimeDelete", dataObj);
});

$(function() {
	
	$("input[name=selectMimeIdx]").click(function(event) {
	    event.stopPropagation();
		$("#mimeCheckbox").find("span").text($("input[name=selectMimeIdx]:checked").length);
	});
	
	$("input[name=selectfilterMimeIdx]").click(function(event) {
	    event.stopPropagation();
		$("#filterMimeCheckbox").find("span").text($("input[name=selectfilterMimeIdx]:checked").length);
	});
	
	$("tr.selectMimeTr").click(function(){
		checkboxClickListEvent(this, 'mimeCheckbox');
	});
	
	$("tr.selectFilterMimeTr").click(function(){
		checkboxClickListEvent(this, 'filterMimeCheckbox');
	});
	
	mergetables("mimeTable");
	mergetables("filterMimeTable");
	//동록 마임 타입 전체 선택기능
	$("#selectMimeIdxAll").change(function(){
		var checked = $(this).prop("checked");
		$("#mimeTable > tbody > tr").each(function() {
			if ( $(this).is(':visible') ){
				$(this).find("input[name=selectMimeIdx]").prop("checked", checked);
			}
	    });
		$("#mimeCheckbox").find("span").text($("input[name=selectMimeIdx]:checked").length);
	});
	//동록 마임 타입 전체 선택기능
	$("#selectfilterMimeAll").change(function(){
		var checked = $(this).prop("checked");
		$("#filterMimeTable > tbody > tr").each(function() {
			if ( $(this).is(':visible') ){
				$(this).find("input[name=selectfilterMimeIdx]").prop("checked", checked);
			}
	    });
		$("#filterMimeCheckbox").find("span").text($("input[name=selectfilterMimeIdx]:checked").length);
	});
	
	// mime 검색
	$("#selectMime").on("keyup", function() {
	    var value = $(this).val().toLowerCase();
	    $("#mimeTable > tbody > tr").filter(function() {
	        // 두 번째 <td> (index 2) 안의 텍스트만 검사
	        var mime_Text = $(this).find("td").eq(2).text().toLowerCase();
	        return $(this).toggle(mime_Text.indexOf(value) > -1);
	    });
	    $("#selectMimeIdxAll").prop("checked", false);
		mergetables("mimeTable");
	});
	
	// filter_mime 검색
	$("#selectFilterMime").on("keyup", function() {
	    var value = $(this).val().toLowerCase();
	    $("#filterMimeTable > tbody > tr").filter(function() {
	       // 두 번째 <td> (index 3) 안의 텍스트만 검사
	        var filter_mime_Text = $(this).find("td").eq(3).text().toLowerCase();
	        return $(this).toggle(filter_mime_Text.indexOf(value) > -1);
	    });
	    $("#selectfilterMimeAll").prop("checked", false);
		mergetables("filterMimeTable");
	});
	
	// filtermime 등록 버튼
	$("#filterMimeRegistBtn").click(function () {
	    const checked = $("input[type=checkbox][name=selectMimeIdx]:checked");
	    
	    if (checked.length === 0) {
	        $("#warnModal .modalWarnSubMsg").text(msgs.TX008 + msgs.DI008);
	        $("#warnModal").modal("show");
	        return;
	    }
	
	    const version_idx = $("#selectProtocolVer").val();
	    const division = 1;
	    const blocked = 1;
	
	    // 선택된 MIME 인덱스 리스트
	    const mime_idx_list = checked.map(function () {
	        return Number($(this).val());
	    }).get(); // => [1, 2, 3, ...]
	
	    const dataObj = {
	        mime_idx_list: mime_idx_list,
	        version_idx: Number(version_idx),
	        division: division,
	        blocked: blocked,
	        msg: msgs.PT001 + " " + msgs.TX038 + msgs.TX008 + " : " + msgs.DI009 + " = " + division
	    };
	
	    // AJAX 호출
	    $.ajax({
	        contentType: "application/json; charset=utf-8",
	        url: "/filterMimeRegist",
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
	                search_mime();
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
		   		search_mime();
		   	} else {
		   		alert(msgs.TX010+msgs.AL002);
		   	}
		}
	});
}

//조회
function search_mime(){
	var searchObj = {"version_idx" : $("#selectProtocolVer").val(), 
					"selectMime" : $("#selectMime").val(),
					"selectFilterMime" : $("#selectFilterMime").val()};
	$(".bodyContent").load("/protocol/mime_type", searchObj);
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