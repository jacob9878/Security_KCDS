var maxServers = 6;
var M_SINGLE = 0; //mode
var M_PAIR = 1; //mode
var D_H=1; // direct
var D_N=2; //direct
var ERR_COLOR='#e65454';
$(document).ready(function (){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	changeMode(mode, false);
});

//동기화 확인 클릭
$(document).on('click', '#modalSyncOkBtn', function(e) {
	var data = checkList();
		data.msg = msgs.MN042+" "+msgs.TX011 +" "+msgs.TX054;
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/syncKcdsIp",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(data),
			beforeSend: function () {
				$('#spinerModal').modal("show");
			},
			error: function(e){
				console.log("delete err : "+e.responseText);
				alert(msgs.TX011+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    var message = myJObject.msg;
			   	if(result == "success"){
			   		alert(msgs.TX011+msgs.AL002+msgs.AL013);
			   		//로그아웃
					var form = $('<form></form>');
				    form.attr('action', "/login/logout");
				    form.attr('method', 'post');
				    form.appendTo('body');
				    var idx = $("<input type='hidden' value='restart' name='key'>");
				    var csrf = $("<input type='hidden' name='${_csrf.parameterName}' value='${_csrf.token}'>");
				    form.append(idx);
				    form.append(csrf);
				    form.submit();
			   	} else {
			   		alert(msgs.TX011+msgs.AL002+ " \n"+message);
			   	}
			},
			complete: function () {
		    	$('#spinerModal').modal("hide");
			}
		});
});	

$(function() {
	
	var syncTag = $("#syncTag").val();
	// 메뉴 클릭시 동기화 여부 확인 절차 추가
	$('.sidebar-menu a').on('click', function (e) {
		var dataObj = {
			"naHData" : {},
			"cdsHData" : {},
			"cdsNData" : {},
			"naNData" : {}
		};
		getTableData('naHTable', D_H, mode, dataObj.naHData);
		getTableData('cdsHTable', D_H, mode, dataObj.cdsHData);
		getTableData('cdsNTable', D_N, mode, dataObj.cdsNData);
		getTableData('naNTable', D_N, mode, dataObj.naNData);
		
		if( syncTag == "false" ){
			e.preventDefault(); // (선택) 링크 이동 막기
			alert(msgs.AL010);
		}
		if ( dataObj.naHData.cnt == 0 || dataObj.cdsHData.cnt == 0 || dataObj.cdsNData.cnt == 0 
			|| (mode == M_PAIR ? dataObj.naNData.cnt == 0 : false)){
			e.preventDefault(); // (선택) 링크 이동 막기
			alert(msgs.AL012);
		}
	});	
	
	//서버 모드 변경시 알림창 띄우기
	$("#selectServerMode").change(function(){
		$("#modeChangeModal").modal("show");
	});
	
	//서버 모드 변경 팝업에서 취소 버튼 클릭시 이전 옵션 선택
	$("#modeChangeModal .btn-cancle").click(function(){
		var serverMode = $("#selectServerMode").val();
		 $('#selectServerMode option').each(function() {
	        if ($(this).val() !== serverMode) {
	            $(this).prop('selected', true); // 해당 옵션을 선택
	        }
	    });
	});
	
	//서버 모드 변경시 전체 삭제 및 화면 전환
	$("#modeChangeModal .btn-default").click(function(){
		var chMode = $("#selectServerMode").val();
		var serverMode = (chMode == M_SINGLE ? M_PAIR : M_SINGLE );
		var msg = (serverMode==M_SINGLE?"페어 > 싱글":"싱글 > 페어")+"모드 변경으로 인한 서버 정책 전체 삭제";
		var cdsInfo = {};
		getTableData('cdsHTable', D_H, mode, cdsInfo);
		var dataObj = {
			mode : Number(serverMode),
			cds_ip : cdsInfo.ip,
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
				alert(msgs.TX259+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    var message = myJObject.message;
			   	if(result == "success"){
			   		alert(msgs.TX259+msgs.AL001+" mode : "+chMode);
			   		changeMode(chMode, true);
			   	} else {
			   		alert(msgs.TX259+msgs.AL002 +" \n cause : "+message);
			   	}
			}
		});
	});
	
	//등록 버튼
	$(".registBtn").click(function(){
		var id = $(this).attr('id');
		if ( id.substr(0, 2) == "na" ){
			id = id.substr(0, 3);
		}
		else{
			id = id.substr(0, 4);
		}
		var trCnt = $("#"+id+"Table > tbody > tr").length;
		var tdCnt = $("#"+id+"Table > tbody > tr > td").length;
		var html = "";
		
		// 빈값인 경우
		if ( trCnt == 1 && tdCnt == 1 ){
			$("#"+id+"Table > tbody > tr:last").remove();
			html = html + '<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);"'
				 + 'onclick=\'clickListEvent(this, "select'+id+'ListIdx")\'>'
				 + '<td class="hiddenRadio">'
				 + '<input type=radio class="hiddenRadio" name="select'+id+'ListIdx" value="'+trCnt+'">'
				 + '</td>'	
				 + '<td>'+trCnt+'</td>'
				 +'<td><input type="text" class="table-input input-name" name="'+id+'Name"></td>'
				 +'<td><input type="text" class="table-input input-ip" name="'+id+'Ip"></td>'
				 +'</tr>';
			$("#"+id+"Table > tbody:last").append(html);
		}
		else{
			//최대 6개까지만 등록 가능함.
			if ( trCnt < maxServers){
				html = html + '<tr onMouseOver="mouseOverListRow(this);" onMouseOut="mouseOutListRow(this);"'
					 + 'onclick=\'clickListEvent(this, "select'+id+'ListIdx")\'>'
					 + '<td class="hiddenRadio">'
					 + '<input type=radio class="hiddenRadio" name="select'+id+'ListIdx" value="'+(trCnt+1)+'">'
					 + '</td>'	
					 + '<td>'+(trCnt+1)+'</td>'
					 +'<td><input type="text" class="table-input input-name" name="'+id+'Name"></td>'
					 +'<td><input type="text" class="table-input input-ip" name="'+id+'Ip"></td>'
					 +'</tr>';
				$("#"+id+"Table > tbody:last").append(html);
			}
			else{
				alert(msgs.AL014);
			}
		}
	});
	
	//삭제 버튼
	$(".delBtn").click(function(){
		var id = $(this).attr('id');
		if ( id.substr(0, 2) == "na" ){
			id = id.substr(0, 3);
		}
		else{
			id = id.substr(0, 4);
		}
		var selectedRadio = $('input[name="select'+id+'ListIdx"]:checked');
		if (selectedRadio.length > 0) {
            selectedRadio.closest('tr').remove();
        } else {
            alert(msgs.TX010+msgs.DI008);
        }
	});
	
	//저장 버튼 클릭시 알림창 호출
	$("#serverSaveBtn").click(function(){
		checkList();
		$("#serverSaveModal").modal("show");
	});
	
	//저장 알림 창 확인 버튼 클릭
	$("#serverSaveModal .btn-default").click(function(){
		var data = checkList();
		if (data.msg != "" ){
			alert(data.msg);
		}
		else{
			data.msg = msgs.TX256;
			$.ajax({
				contentType: "application/json; charset=utf-8",
				url: "/insertKcdsIp",
				type: "POST",
				cache: false,
				dataType: "json",
				data: JSON.stringify(data),
				error: function(e){
					console.log("delete err : "+e.responseText);
					alert(msgs.TX158 + msgs.AL002);
				},
				success: function(responseData) {
					var myJObject = eval(responseData);
				    var result = myJObject.result;
				    var message = myJObject.msg;
				   	if(result == "success"){
				   		alert(msgs.TX158 + msgs.AL001);
		   				$("#syncTag").val(false);
				   	} else {
				   		alert(msgs.TX158 + msgs.AL002 + "\n cause : "+message);
				   	}
				}
			});
		}
	});
	
	//동기화 버튼
	$(".syncBtn").click(function(){
		var data = checkList();
		if (data.msg != "" ){
			alert(data.msg);
		}
		else{
			$("#syncModal").modal("show");
			$("#syncModal .btn-default").attr("id","modalSyncOkBtn");
		}
	});
	
	//IP 형식체크
	$('.input-ip').on("blur", function () {
		var ip = $(this).val();
	    var parentP = $(this).closest(".mt-10").find('p.modalWarnText');
		if ( !isNull(ip)){
	        var obj = valideChkNotMinNotmax("IPVSP6_PATTERN",ip);
	        if ( obj.ret ){
				$(this).css('background', '#e8e8e8');
				parentP.css("display", "none");
	        }
	        else{
	        	$(this).css('background', ERR_COLOR);
	        	parentP.css("display", "inline-block");
	        	parentP.children('span').text(obj.msg.replace("[0]", msgs.TX175));
			}
		}
    });
    
    //Name 형식체크
    $('.input-name').on("blur", function () {
        var name = $(this).val();
        var parentP = $(this).closest(".mt-10").find('p.modalWarnText');
		if ( !isNull(name)){
	        var obj = valideChk("TEXT_PATTERN",name, true, undefined, 8);
	        if ( obj.ret ){
				$(this).css('background', '#e8e8e8');
				parentP.css("display", "none");
	        }
	        else{
	        	$(this).css('background', ERR_COLOR);
	        	parentP.css("display", "inline-block");
	        	parentP.children('span').text(obj.msg.replace("[0]", "이름"));
			}
		}
    });
});

//등록된 IP 관련 유효성 검증
function checkList(){
	var mode = $("#selectServerMode option:selected").val();
	var regxCheck = true;
	var dataObj = {
		"mode" : mode,
		"naHData" : {},
		"cdsHData" : {},
		"cdsNData" : {},
		"naNData" : {},
		"msg" : ""
	};
	//유효성 검증 확인
	$('.table-input').each(function() {
	    var bgColor = $(this).css('background-color');  // background-color 값 가져오기
	    if ( rgbToHex(bgColor) == ERR_COLOR){
			regxCheck=false;
		}
	});
	if ( regxCheck ){
		getTableData('naHTable', D_H, mode, dataObj.naHData);
		getTableData('cdsHTable', D_H, mode, dataObj.cdsHData);
		getTableData('cdsNTable', D_N, mode, dataObj.cdsNData);
		getTableData('naNTable', D_N, mode, dataObj.naNData);
		
		if ( dataObj.naHData.cnt < 1 || dataObj.cdsHData.cnt < 1 || dataObj.cdsNData.cnt < 1 ||
			(mode==1 && dataObj.naNData.cnt < 1)){
			dataObj.msg +="빈값이 존재합니다.\n";
		}
		//서버 별 IP 갯수 확인
		/*if( dataObj.naHData.cnt == dataObj.cdsHData.cnt && dataObj.cdsHData.cnt == dataObj.cdsNData.cnt 
			&& (mode == M_PAIR ? dataObj.cdsNData.cnt == dataObj.naNData.cnt : true)){
			//IP 입력여부 확인
			if ( dataObj.naHData.ip == ""){
				dataObj.msg +="NA-H IP가 입력되지 않았습니다.\n";
			}
			if ( dataObj.cdsHData.ip == ""){
				dataObj.msg +="CDS-H IP가 입력되지 않았습니다.\n";
			}
			if ( dataObj.cdsNData.ip == ""){
				dataObj.msg +="CDS-N IP가 입력되지 않았습니다.\n";
			}
			if ( dataObj.naNData.ip == "" && mode == M_PAIR){
				dataObj.msg +="NA-N IP가 입력되지 않았습니다.";
			}
		}
		else{
			dataObj.msg += "행 갯수가 동일하지 않습니다.\n서버 IP 등록시 행 갯수가 동일해야합니다.";
		}*/
	}
	else{
		dataObj.msg = "표시된 부분의 데이터 형식이 맞지 않습니다.\n수정 후 재요청 부탁드립니다.";
	}
	return dataObj;
}

function modalSyncOkBtn(){
	
}

/** Table 내 데이터 불러오기 */
function getTableData(id, direct, mode, dataObj){
	var row = $('#'+id+' > tbody > tr');
	var rowlen = row.length;
	var name="", ip="", cnt=0;
	row.each(function(index) {
		if ( $(this).find('.input-name').length > 0 && $(this).find('.input-ip').length > 0 ){
		   if ( $(this).find('.input-name').val() == "" || $(this).find('.input-ip').val() == ""){
			   if ( $(this).find('.input-ip').val() == "" ){
				   name = name.substr(0, name.lastIndexOf(","));
				   ip = ip.substr(0, ip.lastIndexOf(","));
			   }
			   else{
				   name += $(this).find('.input-name').val()+((index+1) ==  rowlen? "" : ",");
		   	 	   ip += $(this).find('.input-ip').val()+((index+1) == rowlen ? "" : ",");
		   		   cnt++;
			   }
		   }
		   else{
		  	 name += $(this).find('.input-name').val()+((index+1) ==  rowlen? "" : ",");
		   	 ip += $(this).find('.input-ip').val()+((index+1) == rowlen ? "" : ",");
		   	 cnt++;
		   }
	   }
	});
	dataObj.name = name;
	dataObj.ip = ip;
	dataObj.direct = direct;
	dataObj.cnt = cnt;
	dataObj.mode = mode;
	return dataObj;
}

//서버 모드 변경에 따른 화면 전환
function changeMode( mode, init){
	if ( mode == M_PAIR ){ // Pair Mode
		$(".mt-10").removeClass("div_divisions_3");
   		$(".mt-10").addClass("div_divisions_4");
   		$("#naN").show();
	}
	else{ // Single Mode
		$(".mt-10").removeClass("div_divisions_4");
   		$(".mt-10").addClass("div_divisions_3");
   		$("#naN").hide();
	}
	
	if ( init ){
		$("#naHTable > tbody > tr").remove();
		$("#naNTable > tbody > tr").remove();
		$("#cdsHTable > tbody > tr").remove();
		$("#cdsNTable > tbody > tr").remove();
	}
}