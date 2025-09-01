//0: 등록, 1: 수정
var mode = 0;
$(function() {
	
//리스트 색상 초기화
$(".colorTdGray").parent().css("background-color", "#e8e8e8");
	
// 시작일, 종료일 달력으로 지정하기 위함!!
const DISP_FMT = 'YYYY-MM-DD';   // 화면 표시용
const start = $('[name="modalStartDate"]');
const end   = $('[name="modalEndDate"]');

// 픽커는 "시작일" 인풋 하나에만 붙인다 (중복 초기화 방지)
start.daterangepicker({
  timePicker: false,
  timePicker24Hour: false,
  timePickerSeconds: false,
  timePickerIncrement: 1,
  autoUpdateInput: false,          // 입력칸 자동 채우기 끔 (우리가 수동으로 두 칸 채움)
  locale: {
    format: DISP_FMT,
    separator: ' - ',
    applyLabel: '적용',
    cancelLabel: '지움'
  }
});

// "종료일" 인풋을 눌러도 같은 픽커 열리게
end.on('focus click', function () {
  start.data('daterangepicker').show();
});

// 적용 시 두 칸 채우기
start.on('apply.daterangepicker', function (ev, picker) {
  // 화면에 보일 값
  start.val(picker.startDate.format(DISP_FMT));
  end.val(picker.endDate.format(DISP_FMT));

});

// 취소 시 칸 비우기
start.on('cancel.daterangepicker', function () {
  start.val('');
  end.val('');
});

	// 등록 버튼
	$("#filterUserRegBtn").click(function(){
		filterUserModalClear(0);
		$('#filterUserModal').modal('show');
	});
	
	// 수정 버튼
	$("#filterUserModifyBtn").click(function(){
		var idx = $(":input:radio[name=filterUserIdx]:checked").val();
		var dataObj = {
			idx : Number(idx)
		}
		if(!idx){
			$(".modalWarnSubMsg").text(msgs.TX009+msgs.DI008);
			$("#warnModal").modal("show");
		}else{
			$.ajax({
				url: "/filterUserModifyView",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("filterUserModify View err : "+e.responseText);
				},
				success: function(data) {
					var userData = data.userData;
					filterUserModalClear(1);
					$("#modalUser").val(userData[0].user);
					$("input[name=modalStartDate]").val(userData[0].start_date);			
					$("input[name=modalEndDate]").val(userData[0].end_date);
					$("#modalfilterUserfIdx").val(idx);
					$('#filterUserModal').modal('show');
				}
			});
		
		}
	});
	
	// 삭제 버튼
	$("#filterUserDelBtn").click(function(){
		// 필수 값 체크
		var idx = $(":input:radio[name=filterUserIdx]:checked");
		if ( idx.length === 0 ){
			$("#warnModal .modalWarnSubMsg").text(msgs.TX010+msgs.DI008);
			$("#warnModal").modal("show");
		}
		else{
			$("#deleteModal").modal("show");
			$("#deleteModal  .btn-default").attr("id", "filterUserDelete");
		}
	});

//모달 등록/수정 버튼 클릭 시
	$("#modalFilterUserRegistBtn").click(function(){
		var idx = $(":input:radio[name=filterUserIdx]:checked").val(),
			version_idx = $("#version_idx").val(),
			division = 0,
			user = $("#modalUser").val(),
			start_date = $("input[name=modalStartDate").val(),
			end_date = $("input[name=modalEndDate").val(),
			blocked = blocked = ($("input:checkbox[name=modalBlocked]").is(":checked") == true) ? 1 : 2,
			regModeText = (reg_mode == 0? msgs.TX008:msgs.TX009),
			filterUserUrl = (reg_mode == 0? "/filterUserIns":"/filterUserModify");
			
		var msg = msgs.PT011+" "+regModeText+":"+"["+ msgs.TX210 + "= "+user+"]";  
		var dataObj={
			idx: Number(idx),
			division: Number(division),
			version_idx: Number(version_idx),
			user: user, 
			start_date: start_date,
			end_date: end_date,
			blocked: Number(blocked),
			msg: msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "ID_PATTERN", value : user, min:2, max:15, text:msgs.TX210 + msgs.TX001},
			{ key : "DATE_PATTERN", value : start_date, min:2, max:15, text:msgs.TX211},
			{ key : "DATE_PATTERN", value : end_date, min:2, max:15, text:msgs.TX212}
		];
		
		var retObj = nullChk(objArr);
		if (!retObj.ret){
			$(".modalWarnText").show();
			$(".modalWarnText > span").text(retObj.msg);
			return;
		}
		
	    //ajax 호출
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: filterUserUrl,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(regModeText + msgs.AL002)
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			   	if(result == "success"){
			   		alert(regModeText + msgs.AL001);
			   		$('#filterUserModal').modal('hide');
			   		search_filterUser();
			   	} else {
			   		alert(regModeText + msgs.AL002);
			   	}
			}
		});
	});
	
});


//삭제 확인 버튼 클릭 시
$(document).on('click', '#filterUserDelete', function(e) {
	e.stopImmediatePropagation();
  	var version_idx = $("#selectKmtfProtocolVer").val(),
  		idx = $(":input:radio[name=filterUserIdx]:checked").val();
	var msg = msgs.PT011+" "+msgs.TX010+" : " + idx;
	var dataObj = {
		version_idx : Number(version_idx),
		idx : Number(idx),
		msg : msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/filterUserDelete",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("delete err : "+e.responseText);
			alert(msgs.TX010 +  msgs.AL002);
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
		    var result = myJObject.result;
	    	if(result == "success"){
		   		alert(msgs.TX010 + msgs.AL001);
		   		search_filterUser();
		   	} else {
		   		alert(msgs.TX010 + msgs.AL002);
		   	}
			$("#deleteModal").modal("hide");
		}
	});
});

function search_filterUser(){
	var searchObj = {"version_idx" : $("#version_idx").val()};
	$(".bodyContent").load("/protocol/user", searchObj);
}

//모달 초기화
function filterUserModalClear( getMode ){
	reg_mode = getMode;
	var regModeText = (reg_mode == 0? msgs.TX008:msgs.TX009);
	$(".modal-title").text(msgs.PT011+" "+regModeText);
	$("#modalFilterUserRegistBtn").text(regModeText);
	$('#modalUser').val("");
	$("input[name=modalStartDate]").val("");
	$("input[name=modalEndDate]").val("");
	$('.modalWarnText').hide();
}