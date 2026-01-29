$(function(){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	 $.ajaxPrefilter(function(options, originalOptions, jqXHR){
		 if (options['type'].toLowerCase() === "post") {
			 jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		 }
	 });
	 
	 var outerWidth = window.outerWidth;
	 if(outerWidth < "1790") {
		 $(".menuInfoDiv").css({"display":"block", "margin-left":"30px", "margin-top":"-3px"});
		 $(".loginInfoDiv").css({"left":"50px"});
		 $(".menuIcon").css({"vertical-align":"top"});
		 
	 } else {
		 $(".menuInfoDiv").css({"display":"inline-block", "margin-left":"0px", "margin-top":"0px"});
		 $(".loginInfoDiv").css({"left":"171px"});
		 $(".menuIcon").css({"vertical-align":"middle"});
	 }
	
	$('[data-toggle="tooltip"]').tooltip();
	
	// 🚀 모달이 열린 후 드래그 가능하게 적용
   	$(".modal-dialog").draggable();
   	$(".modal-dialog2").draggable();
	
	//검색조건 숨기기
     $(".searchHideText").click(function(){
		 var searchTable = $(this).closest(".tableDiv").find(".table");
		 var searchListTable = $(this).closest(".content").find(".tableSubDiv");
		 if (searchTable.hasClass("hide")){
			 $(this).text("⇲");
			 $(".searchHideBtn").css("margin-top", "-46px");
			 searchListTable.css("max-height", "52%");
			 searchTable.removeClass("hide");
			 $("input[name=selectHideBtn]").val(0);
		 }
		 else{
			 $(this).text("⇱");
			 $(".searchHideBtn").css("margin-top", "-21px");
			 searchListTable.css("max-height", "62%");
			 searchTable.addClass("hide");
			 $("input[name=selectHideBtn]").val(1);
		 }
	 });
	
	//페이징 마우스 hover
	$('.paging').find('img').hover(function() {
		$(this).attr("src",$(this).attr("src").replace(/on\.png$/, 'off.png')); 
	}, function() { 
		$(this).attr("src",$(this).attr("src").replace(/off\.png$/, 'on.png')); 
	});
	
	//한글
	moment.locale('ko');
	
	//Date range picker
	$('#reservation').daterangepicker({
		timePicker: true, format: 'YYYYMMDD HH:mm:ss', timePicker24Hour: true, timePickerSeconds: true, timePickerIncrement: 1
	});
	//Date range regx
	$('#reservation').on('blur', function() {
	    var inputDate = $(this).val();
	    var formattedDate = formatToUnifiedDate(inputDate);
	    
	    if ( formattedDate) {
	        console.log(formattedDate + ' 형식으로 변환되었습니다.');
	        $(this).val(formattedDate);
	    } else if( formattedDate!="" ) {
	        alert(inputDate + '는 유효하지 않은 날짜 형식입니다.');
	        $(this).val("");
	    }
	});
	
	//Date range picker with time picker
	//$('#reservationtime').daterangepicker({timePicker: true, timePickerIncrement: 30, format: 'MM/DD/YYYY h:mm A'});

	//Date range as a button
	$('#daterange-btn').daterangepicker({
       ranges: {
         'Today': [moment(), moment()],
         'Yesterday': [moment().subtract(1, 'days'), moment().subtract(1, 'days')],
         'Last 7 Days': [moment().subtract(6, 'days'), moment()],
         'Last 30 Days': [moment().subtract(29, 'days'), moment()],
         'This Month': [moment().startOf('month'), moment().endOf('month')],
         'Last Month': [moment().subtract(1, 'month').startOf('month'), moment().subtract(1, 'month').endOf('month')]
       },
       startDate: moment().subtract(29, 'days'),
       endDate: moment()
    },function (start, end) {
	     $('#reportrange span').html(start.format('MMMM D, YYYY') + ' - ' + end.format('MMMM D, YYYY'));
	});
 
	 //iCheck for checkbox and radio inputs
	 $('input[type="checkbox"].minimal, input[type="radio"].minimal').iCheck({
	   checkboxClass: 'icheckbox_minimal-blue',
	   radioClass: 'iradio_minimal-blue'
	 });

	 //Red color scheme for iCheck
	 $('input[type="checkbox"].minimal-red, input[type="radio"].minimal-red').iCheck({
	   checkboxClass: 'icheckbox_minimal-red',
	   radioClass: 'iradio_minimal-red'
	 });
	 
	 //Flat red color scheme for iCheck
	 $('input[type="checkbox"].flat-red, input[type="radio"].flat-red').iCheck({
	   checkboxClass: 'icheckbox_flat-green',
	   radioClass: 'iradio_flat-green'
	 });

	 window.addEventListener('resize', e => {
		 //$(".menuInfoDiv").css({"display":"block"});
		 var outerWidth = window.outerWidth;
		 if(outerWidth < "1790") {
			 $(".menuInfoDiv").css({"display":"block", "margin-left":"30px", "margin-top":"-3px"});
			 $(".loginInfoDiv").css({"left":"50px"});
			 $(".menuIcon").css({"vertical-align":"top"});
			 
		 } else {
			 $(".menuInfoDiv").css({"display":"inline-block", "margin-left":"0px", "margin-top":"0px"});
			 $(".loginInfoDiv").css({"left":"171px"});
			 $(".menuIcon").css({"vertical-align":"middle"});
		 }
     });
     
     
	//리스트 색상 초기화
	$(".colorTdGray").parent().css("background-color", "#e8e8e8");
	
	//리스트 색상 초기화
	$(".colorTdALL").parent().css("background-color", "#eef6ea");
	$(".colorTdH").parent().css("background-color", "#f1f0e8");
	$(".colorTdN").parent().css("background-color", "#e9eff1");
	
	//검색조건 검색
	$("#pageNumList, .tableDiv .form-control").change(function(){
		if (typeof search === 'function') {
		    search();
		}
	});
});

/**
 * Description : mouseOverListRow 
 * param1      : obj
 */
function mouseOverListRowHN(obj) {
	if(obj != null){
		if(obj.getElementsByClassName("colorTdH").length > 0) {
			obj.style.backgroundColor = '#ede7d7';
		} else {
			obj.style.backgroundColor = '#e0e8ea';
		} 
		obj.style.cursor = 'pointer';
	}
}

/**
 * Description : mouseOverListRow all, cds, na (3 colors)
 * param1      : obj (tr)
 */
function mouseOverListRowThreeColor(obj) {
    if (!obj) return;

    if (obj.getElementsByClassName("colorTdALL").length > 0) {
        obj.style.backgroundColor = "#e2f0dc";   // ALL hover (민트 진한 톤)
    } else if (obj.getElementsByClassName("colorTdN").length > 0) {
        obj.style.backgroundColor = "#e0e8ea";   // NA hover (기존값 유지)
    } else if (obj.getElementsByClassName("colorTdH").length > 0) {
        obj.style.backgroundColor = "#ede7d7";   // CDS hover (기존값 유지)
    }

    obj.style.cursor = "pointer";
}

function mouseOverListRow(obj) {
    if(obj != null){
		if(obj.getElementsByClassName("colorTdGray").length > 0) {
			obj.style.backgroundColor = '#e8e8e8';
		} else {
        	obj.style.backgroundColor = '#F0F0D0';
		} 
        obj.style.cursor = 'pointer';
    }
}

/**
 * Description : mouseOutListRow 
 * param1      : obj
 */
function mouseOutListRowHN(obj) {
	var objChk = obj.firstChild.nextSibling.firstChild.checked;
	
	if(obj != null && objChk != true) {
		if(obj.getElementsByClassName("colorTdH").length > 0) {
			obj.style.backgroundColor = '#f1f0e8';
		} else {
			obj.style.backgroundColor = '#e9eff1';
		} 
	}
}

/**
 * Description : mouseOutListRow all, cds, na (3 colors)
 * param1      : obj (tr)
 */
function mouseOutListRowThreeColor(obj) {
    if (!obj) return;

    // 첫 td에 라디오가 있다고 가정 (현재 구조 유지)
    var radio = obj.querySelector('input[type="radio"][name="selectDbBackupNo"]');
    var checked = radio ? radio.checked : false;

    // 선택된 행은 색 유지(선택색을 따로 쓰고 있다면 여기서 return)
    if (checked) return;

    if (obj.getElementsByClassName("colorTdALL").length > 0) {
        obj.style.backgroundColor = "#eef6ea";   // ALL 추천색(연한 민트)
    } else if (obj.getElementsByClassName("colorTdN").length > 0) {
        obj.style.backgroundColor = "#e9eff1";   // NA
    } else if (obj.getElementsByClassName("colorTdH").length > 0) {
        obj.style.backgroundColor = "#f1f0e8";   // CDS
    } else {
        obj.style.backgroundColor = "";          // 혹시 모를 예외
    }
}

function mouseOutListRow(obj) {
	var objChk = obj.firstChild.nextSibling.firstChild.checked;
	
	if(obj != null && objChk != true) {
		if(obj.getElementsByClassName("colorTdGray").length > 0) {
			obj.style.backgroundColor = '#e8e8e8';
		} else {
			obj.style.backgroundColor = 'transparent';
		} 
    }
}

function clickListEventHN(obj, name){
	var objValue = obj.firstChild.nextSibling.firstChild.value;
	
	for (var i = 0; i < obj.parentNode.children.length; i++) {
		if(obj.parentNode.children[i].getElementsByClassName("colorTdH").length > 0) {
			obj.parentNode.children[i].style.backgroundColor = '#f1f0e8';
		} else {
			obj.style.backgroundColor = '#e9eff1';
		} 
	}
	
	$("input:radio[name="+name+"]:radio[value='"+objValue+"']").prop('checked', true).trigger('change');

	if(obj.getElementsByClassName("colorTdH").length > 0) {
		obj.style.backgroundColor = '#ede7d7';
	} else {
		obj.style.backgroundColor = '#e0e8ea';
	} 
}

function clickListEventThreeColor(obj, name){
    var objValue = obj.firstChild.nextSibling.firstChild.value;

    // 1) 전체 row 기본색으로 초기화
    for (var i = 0; i < obj.parentNode.children.length; i++) {
        var row = obj.parentNode.children[i];

        if (row.getElementsByClassName("colorTdALL").length > 0) {
            row.style.backgroundColor = '#eef6ea';   // ALL base
        } else if (row.getElementsByClassName("colorTdH").length > 0) {
            row.style.backgroundColor = '#f1f0e8';   // CDS base
        } else {
            row.style.backgroundColor = '#e9eff1';   // NA base (기본)
        }
    }

    // 2) 라디오 체크
    $("input:radio[name="+name+"]:radio[value='"+objValue+"']").prop('checked', true).trigger('change');

    // 3) 클릭한 row 진하게(선택색)
    if (obj.getElementsByClassName("colorTdALL").length > 0) {
        obj.style.backgroundColor = '#e2f0dc';       // ALL selected
    } else if (obj.getElementsByClassName("colorTdH").length > 0) {
        obj.style.backgroundColor = '#ede7d7';       // CDS selected
    } else {
        obj.style.backgroundColor = '#e0e8ea';       // NA selected
    }
}

function clickListCheckboxEventHN(obj, name) {
    var objValue = obj.firstChild.nextSibling.firstChild.value;
    var $checkbox = $("input:checkbox[name=" + name + "][value='" + objValue + "']");
    var isChecked = $checkbox.prop('checked');

	// 체크박스를 직접 클릭한 경우는 무시 (중복처리 방지)
    if (event && ($(event.target).is("input[type='checkbox']") || $(event.target).is(".dbclick"))) {
        return;
    }

    // 이미 체크되어 있다면 해제
    if (isChecked) {
        $checkbox.prop('checked', false).trigger('change');
        obj.style.backgroundColor = ''; // 기본 배경색으로 되돌림
        return; // 더 이상 아래 로직 실행 안 함
    }

    // 다른 행 색상 초기화
    for (var i = 0; i < obj.parentNode.children.length; i++) {
        var child = obj.parentNode.children[i];
        if (child.getElementsByClassName("colorTdH").length > 0) {
            child.style.backgroundColor = '#f1f0e8';
        } else {
            child.style.backgroundColor = '#e9eff1';
        }
    }

    // 체크박스 체크
    $checkbox.prop('checked', true).trigger('change');

    // 클릭된 행 색상 변경
    if (obj.getElementsByClassName("colorTdH").length > 0) {
        obj.style.backgroundColor = '#ede7d7';
    } else {
        obj.style.backgroundColor = '#e0e8ea';
    }
}

function clickListEvent(obj, name){
	var objValue = obj.firstChild.nextSibling.firstChild.value;
	if ( objValue == undefined ){
		$(obj).find('input[type="radio"]').prop('checked', true);
	}
	else{
		$("input:radio[name="+name+"]:radio[value='"+objValue+"']").prop('checked', true).trigger('change');
	}
	for (var i = 0; i < obj.parentNode.children.length; i++) {
		if(obj.parentNode.children[i].getElementsByClassName("colorTdGray").length > 0) {
			obj.parentNode.children[i].style.backgroundColor = '#e8e8e8';
		} else {
			obj.parentNode.children[i].style.backgroundColor = 'transparent';
		}
	}
	obj.style.backgroundColor = '#F0F0D0';
}

function checkboxClickListEvent(obj, count){
    var $checkbox = $(obj).find('input[type="checkbox"]');
    var isChecked = $checkbox.prop('checked');
    var name = $(obj).find('input[type="checkbox"]').attr("name");

    // 토글 체크 상태
    $checkbox.prop('checked', !isChecked).trigger('change');
	$("#"+count).find("span").text($("input[name="+name+"]:checked").length);
}

/**
 * 메시지 값 변경 후 가져오기
 * @returns
 */
function getMsg( text, replcaeArr ){
	replcaeArr.forEach(function(item, idx){
		text = text.replace("["+idx+"]", item);
	});
	return text;
}

function logout( value ){
	var form = $('<form></form>');
    form.attr('action', "/login/logout");
    form.attr('method', 'post');
    form.appendTo('body');
    var idx = $("<input type='hidden' value='"+value+"' name='key'>");
    var csrf = $("<input type='hidden' name='${_csrf.parameterName}' value='${_csrf.token}'>");
    form.append(idx);
    form.append(csrf);
    form.submit();
}

function selectRow(selName, idx){
	//click 유지
	$("input:radio[name='"+selName+"']:radio[value='"+idx+"']").prop('checked', true);
	$('#'+selName).css("background-color", "#F0F0D0");
}

function showdropdown() {
	if($(".loginInfoDiv").css("display") == "none"){
		$(".loginInfoDiv").slideDown("fast");
		$(".loginInfoDiv").css("top",$(".my_info").offset().top+35);
	} else{
		$(".loginInfoDiv").slideUp("fast");
	}
}

function changePswd(){
	pswdModalClear();
	$('#pswdModal').modal('show');
}

function pswdModalClear(){
	$("#pswdModalBefore").val("");
	$("#pswdModalAfter").val("");
	$("#pswdModalAfterChk").val("");
	$(".pswdModalWarnText").hide();
}

function pswdModalBtn(){
	var id = $(".hidden-xs").text(),
		pswd_before = $("#pswdModalBefore").val(),
		pswd = $("#pswdModalAfter").val(),
		pswd_chk = $("#pswdModalAfterChk").val();
	
	var msg = "관리자 Password 변경 : id = "+id;
	
	//패스워드 최대 길이
	var pswdLen = $("#modalPswdLen").val();

	//비밀번호 암호화
	var encPswd = CryptoJS.SHA512(pswd);
	var encBeforePswd = CryptoJS.SHA512(pswd_before);
	
	var dataObj = {
		id: id,
		pswd_before : encBeforePswd.toString(),
		pswd: encPswd.toString(),
		msg: msg
	}

	//필수 값 체크
	var pswdObjArr = [
		{ key : "ALLTEXT", value : pswd_before, min:9, max:100, text:"이전 Password" },
		{ key : "PASSWORD01_PATTERN", value : pswd, min:9, max:pswdLen, text:"변경 Password" },
		{ key : "PASSWORD01_PATTERN", value : pswd_chk, min:9, max:pswdLen, text:"Password 확인" },
	 ];
	
	var retObj = nullChk(pswdObjArr);
	if (!retObj.ret){
		$(".pswdModalWarnText").show();
		$(".pswdModalWarnText > span").text(retObj.msg);
		return;
	}
	
	//유효성 검사
	retObj = validChk(pswdObjArr);
	if (!retObj.ret){
		$(".pswdModalWarnText").show();
		$(".pswdModalWarnText > span").text(retObj.msg);
		return;
    }
	
	//Password 일치 여부 체크
	if(pswd != pswd_chk) {
		$(".pswdModalWarnText").show();
		$(".pswdModalWarnText > span").text("Password가 일치하지 않습니다.");
	} else {
		//Password 유효성 검사
		$(".pswdModalWarnText").hide();
		
		//Password 길이 체크
		if(pswd.length < 9 || pswd.length > pswdLen) {
			$(".pswdModalWarnText").show();
			$(".pswdModalWarnText > span").text("Password는 9~"+pswdLen+"자를 사용하세요.");
			return;
		}
		
		//Password ID 포함여부 체크
		if (pswd.search(id) > -1 ){
			$(".pswdModalWarnText").show();
			$(".pswdModalWarnText > span").text("Password에 ID가 포함되어 있습니다.");
			return ;
		}
		
		//Password 키보드 연속문자 포함여부 체크
		if(!vaildKeyBoard(pswd)) {
			$(".pswdModalWarnText").show();
			$(".pswdModalWarnText > span").text("Password에 연속되는 문자가 포함되어 있습니다.");
			
			vaildChk = 0;
			return ;
		}
	}
	$(".pswdModalWarnText").hide();
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/admPswdChange",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("admPswdChange err : "+e.responseText);
			alert("변경에 실패하였습니다.");
		},
		success: function(result) {
		   	if(result > 0){
		   		alert("변경에 성공하였습니다.");
		   		$("#pswdModal").modal("hide");
		   	} else if(result > -2) {
		   		alert("이전 Password가 일치하지 않습니다.");
		   	} else if (result < -1){
		   		alert("이전에 사용하신 Password(은/는) 사용이 불가합니다.");
		   	} else {
		   		alert("변경에 실패하였습니다.");
		   	}
		}
	});
}

function StringBuilder(value){
    this.strings = new Array("");
    this.append(value);
}

// Appends the given value to the end of this instance.
StringBuilder.prototype.append = function (value){
    if (value){
        this.strings.push(value);
    }
}

// Clears the string buffer
StringBuilder.prototype.clear = function (){
    this.strings.length = 1;
}

// Converts this instance to a String.
StringBuilder.prototype.toString = function (){
    return this.strings.join("");
}

function reverselt(source) {
	var i, len = source.length;
	var dest = new StringBuilder();
	
	for (i=(len-1); i>=0; i--) {
		dest.append(source.charAt(i));
	}
	
	return dest.toString();
}

function vaildKeyBoard(pswd) {
	var returnCode = true;
	var val_con = "~!@#$%^&*()_+`1234567890-=QWERTYUIOP{}ASDFGHJKL:\"ZXCVBNM<>?qwertyuiop[]asdfghjkl;'zxcvbnm,./";
	
	var pwArr = new Array();
	pwArr.push(val_con);
	pwArr.push(reverselt(val_con));
	
	var checkItem = "";
	
	for (var i=0; i<pswd.length-3; i++) {
		checkItem = pswd.charAt(i)+""+pswd.charAt(i+1)+""+pswd.charAt(i+2)+"";
		
		for(var j=0; j<pwArr.length; j++) {
			if(pwArr[j].indexOf(checkItem) != -1 ) {
				returnCode = false;
			}
		}
	}
	
	return returnCode;
}

//비밀번호 동일문자 체크 (3회까지)
function samePswdChk(pswd) {
	var returnCode = false;
	var cnt = 0;
	
	for(var i=0; i<pswd.length-1; i++) {
		if(pswd.charAt(i) == pswd.charAt(i+1)) {
			cnt = cnt+1;
		}
	}
	
	if(cnt > 2) {
		returnCode = true;
	}
	
	return returnCode;
}

//Enter keyboard event
function enterKeyEvent(key) {
	if (window.event.keyCode == 13) {
		if (key == "infoPswd") {
			pswdModalBtn();
		} else if(key == 'admIp') {
			admIpList();
		} else if (key == "admPswd") {
			admPswdChkModalBtn();
		} else if (key == "pswd") {
			dataMgmtPswdChkModalBtn();
		}
	}
}

//천단위 , 추가
function addComma(value){
	value = String(value);
	value = value.replace(/\B(?=(\d{3})+(?!\d))/g, ",");
	
	return value; 
}

function logMaskCheckBox(value){
	switch(value){
		case 0: case "0": 
			break;
		case 1: case "1": 
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			break;
		case 2: case "2": 
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			break;
		case 4: case "4":
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			break;
		case 8: case "8": 
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			break;
		case 9: case "9": 
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			break;
		case 10: case "10":  
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			break;
		case 11: case "11":  
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			break;
		case 12: case "12":  
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			break;
		case 13: case "13":
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			break;
		case 14: case "14":  
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			break;
		case 15: case "15":  
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			break;
		case 16	: case "16":  
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 17	: case "17":  
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 18	: case "18":  
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 19	: case "19":
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 20	: case "20":
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 21	: case "21":
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 22	: case "22":
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 23	: case "23":
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 24	: case "24":
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 25	: case "25":
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 26	: case "26":
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 27	: case "27":
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 28	: case "28":
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 29	: case "29":
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 30	: case "30":
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		case 31	: case "31":
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskDEBUG']").prop("checked", true);
			$("input:checkbox[name='logMaskWARNING']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			$("input:checkbox[name='logMaskPACKET']").prop("checked", true);
			break;
		default: 
			$("input:checkbox[name='logMaskINFO']").prop("checked", true);
			$("input:checkbox[name='logMaskERROR']").prop("checked", true);
			break;
	}
}

function roundToTwo(num) {
    return +(Math.round(num + "e+2")  + "e-2");
}

// RGB 값 -> HEX 값으로 변환하는 함수
function rgbToHex(rgb) {
    var result = rgb.match(/\d+/g);  // rgb() 값에서 숫자만 추출
    return "#" + ("0" + parseInt(result[0]).toString(16)).slice(-2) + 
                 ("0" + parseInt(result[1]).toString(16)).slice(-2) + 
                 ("0" + parseInt(result[2]).toString(16)).slice(-2);
}

//Date형식 수정
function formatToUnifiedDate(dateString) {
    // moment.js를 사용하여 날짜와 시간을 파싱
    var formats = [
		"YYYYMMDD",     
        "YYYYMMDD HH",
        "YYYYMMDD HH:mm",
        "YYYYMMDD HH:mm:ss",     
        "YYYYMMDD HH:mm:ss.S",
        "YYYYMMDD HH:mm:ss.SS",
        "YYYYMMDD HH:mm:ss.SSS",
        "YYYYMMDD HH:mm:ss - YYYYMMDD HH:mm:ss",
        "YYYY-MM-DD",
        "YYYY-MM-DD HH", 
        "YYYY-MM-DD HH:mm",  
        "YYYY-MM-DD HH:mm:ss",  
        "YYYY-MM-DD HH:mm:ss.S",         
        "YYYY-MM-DD HH:mm:ss.SS",
        "YYYY-MM-DD HH:mm:ss.SSS", 
        "YYYY-MM-DD HH:mm:ss - YYYY-MM-DD HH:mm:ss"
    ];

	if ( dateString != undefined && dateString !=""){
		console.log("Date!!!");
	    for (let format of formats) {
	        var parsedDate = moment(dateString, format, true);
	
	        // 날짜가 유효하다면
	        if (parsedDate.isValid()) {
	            // 단일 날짜만 입력된 경우
	            if (format === "YYYY-MM-DD" || format === "YYYYMMDD") {
	                // 해당 날짜의 0시부터 24시까지로 설정
	                var startDate = parsedDate.startOf('day').format('YYYYMMDD HH:mm:ss');
	                var endDate = parsedDate.endOf('day').format('YYYYMMDD HH:mm:ss');
	                return startDate + " - " + endDate;
	            }
	            
	            // 단일 날짜+시간만 입력된 경우
	            if (format === "YYYY-MM-DD HH" || format === "YYYYMMDD HH") {
	                // 해당 날짜의 0시부터 24시까지로 설정
	                var startDate = parsedDate.startOf('hour').format('YYYYMMDD HH:mm:ss');
	                var endDate = parsedDate.endOf('hour').format('YYYYMMDD HH:mm:ss');
	                return startDate + " - " + endDate;
	            }
	            
	            // 단일 날짜+시간+분만 입력된 경우
	            if (format === "YYYY-MM-DD HH:mm" || format === "YYYYMMDD HH:mm") {
	                // 해당 날짜의 0시부터 24시까지로 설정
	                var startDate = parsedDate.startOf('minute').format('YYYYMMDD HH:mm:ss');
	                var endDate = parsedDate.endOf('minute').format('YYYYMMDD HH:mm:ss');
	                return startDate + " - " + endDate;
	            }
	
	            // 다른 형식의 날짜 시간 값이 있을 경우
	            var startFormatted = parsedDate.format('YYYYMMDD HH:mm:ss');
	            var endFormatted = parsedDate.format('YYYYMMDD HH:mm:ss');
	
	            return startFormatted + " - " + endFormatted;
	        }
	    }
    }
    else{
		return dateString;
	}
    // 유효하지 않은 날짜 형식일 경우
    return null;
}

function getNowYYYYMMDD(){
	var now = new Date();
	var date = now.getFullYear()+"-"+ (now.getMonth() + 1).toString().padStart(2, '0')+"-"+now.getDate().toString().padStart(2, '0');
	return date;
}