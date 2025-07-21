//0: 등록, 1: 수정
var mode = 0;
var modeText = (mode == 0? msgs.TX008:msgs.TX009);
//1: header, 2: body
var modalMode = 0;
$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	$("input[name=selectCvipTypeIdx]:checked").focus();
	
	//TYPE 선택시 Member조회
	$("#cvipTypeTable > tbody > tr").click(function(){
		search_cvip();
	});
	
	//Frame 등록 버튼
	$("#frameRegistBtn").click(function(){
		cvipModalClear(0, msgs.TX111);
		$('#cvipFrameModal').modal('show');
	});

	//Frame Member 등록 버튼
	$("#frameMemRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectCvipFrameIdx]:checked").val(); 
		if(!selectChk){
			$(".modalWarnSubMsg").text("* "+msgs.TX111+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			cvipModalClear(0, msgs.TX111+msgs.TX119);
			$('#cvipFrameMemModal').modal('show');
		}
	});
	
	//Type 등록 버튼
	$("#typeRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectCvipFrameIdx]:checked").val(); 
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* "+msgs.TX111+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			cvipModalClear(0, msgs.TX114);
			$('#modalCvipTypeFrameIdx').val(selectChk);
			$('#cvipTypeModal').modal('show');
		}
	});
	
	//Type Member 등록 버튼
	$("#typeMemRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectCvipTypeIdx]:checked").val(); 
		
		if(!selectChk){
			$(".modalWarnSubMsg").text("* "+msgs.TX114+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			cvipModalClear(0, msgs.TX114+msgs.TX119);
			$('#modalCvipMemberTypeIdx').val(selectChk);
			$('#cvipTypeMemModal').modal('show');
		}
	});

	//Frame 수정 버튼
	$("#frameModifyBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectProtocolVer option:selected").val(),
			frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val();
		
		var dataObj = {
				frame_idx: Number(frame_idx),
				version_idx: Number(selectChk)
		}
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnSubMsg").text("* "+msgs.TX040+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			if(!frame_idx){
				$(".modalWarnSubMsg").text("* "+msgs.TX111+msgs.DI019);
				$('#warnModal').modal('show');
			} else {
				$.ajax({
					url: "/cvipFrameModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("cvipFrameModifyView err : "+e.responseText);
					},
					success: function(data){
						cvipModalClear(1, msgs.TX111);
						$('#modalCvipFrameLenColNo').val(data[0].len_col_no);
						$('#modalCvipFrameTypeColNo').val(data[0].type_col_no);
						$('#modalCvipFrameCntColNo').val(data[0].cnt_col_no);
						$('#modalCvipFrameHeadSize').val(data[0].frame_head_size);
						
						if(data[0].frame_memb_check != 0) {
							$('#modalCvipFrameMemberCheck').prop("checked", true);
						} else {
							$('#modalCvipFrameMemberCheck').prop("checked", false);
						}
						if(data[0].typeh_memb_check != 0) {
							$('#modalCvipFrameTypeHeaderMemberCheck').prop("checked", true);
						} else {
							$('#modalCvipFrameTypeHeaderMemberCheck').prop("checked", false);
						}
						if(data[0].typeb_memb_check != 0) {
							$('#modalCvipFrameTypeBodyMemberCheck').prop("checked", true);
						} else {
							$('#modalCvipFrameTypeBodyMemberCheck').prop("checked", false);
						}
						
						$('#modalCvipFrameIdx').val(data[0].frame_idx);
						$('#modalCvipMinusLen').val(data[0].minus_len);
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#cvipFrameModal').modal('show');
					}
				});
			}
		}
	});
	
	//Frame Member 수정 버튼
	$("#frameMemModifyBtn").click(function(){
		//필수 값 체크
		var frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val(),
			member_idx = $(":input:radio[name=selectCvipFrameMemberIdx]:checked").val();
		
		var dataObj = {
				frame_idx: Number(frame_idx),
				member_idx: Number(member_idx)
		}
		
		if(!frame_idx){
			$(".modalWarnSubMsg").text("* "+msgs.TX111+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			if(!member_idx){
				$(".modalWarnSubMsg").text("* "+msgs.TX111+msgs.TX119+msgs.DI019);
				$('#warnModal').modal('show');
			} else {
				$.ajax({
					url: "/cvipFrameMemberModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("cvipFrameMemberModifyView err : "+e.responseText);
					},
					success: function(data){
						cvipModalClear(1, msgs.TX111+msgs.TX119);
						$('#modalCvipFrameMemberColNo').val(data[0].col_no);
						$('#modalCvipFrameMemberColName').val(data[0].col_name);

						$('#modalCvipFrameMemberColType').val(data[0].col_type).prop("selected", true);
						
						switch (data[0].col_type) {
							case 1: case "1": case 2: case "2": case 3: case "3": case 11: case "11":
								$(".modalCvipFrameMemberEndianGrp").show();
								$('#modalCvipFrameMemberEndian').show();
								
								$('#modalCvipFrameMemberColLen').show();
								$('#modalCvipFrameMemberColLen').val(data[0].col_len).prop("selected", true);
								
								$('#modalCvipFrameMemberColLenInput').val("");
								$('#modalCvipFrameMemberColLenInput').hide();
								break;
							case 4: case "4": case 5: case "5": case 6: case "6":
								$(".modalCvipFrameMemberEndianGrp").hide();
								$('#modalCvipFrameMemberEndian').hide();
								
								$('#modalCvipFrameMemberColLenInput').val(data[0].col_len);
								$('#modalCvipFrameMemberColLenInput').show();
								
								$('#modalCvipFrameMemberColLen').val("").prop("selected", true);
								$('#modalCvipFrameMemberColLen').hide();
								break;
							default:
								$(".modalCvipFrameMemberEndianGrp").hide();
								$('#modalCvipFrameMemberEndian').hide();
								break;
						}
						
						$('#modalCvipFrameMemberVaildType').val(data[0].valid_type).prop("selected", true);
						
						switch (data[0].valid_type) {
							case 0: case "0":
								$(".modalCvipFrameMemberGrp").hide();
								$('#modalCvipFrameMemberVaildValue').hide();
								$('#modalCvipFrameMemberRegxGrpKey').hide();
								break;
							case 1: case "1": case 2: case "2":
								$(".modalCvipFrameMemberGrp").show();
								$('#modalCvipFrameMemberVaildValue').show();
								$('#modalCvipFrameMemberRegxGrpKey').hide();
								break;
							default:
								$(".modalCvipFrameMemberGrp").hide();
								$('#modalCvipFrameMemberVaildValue').hide();
								$('#modalCvipFrameMemberRegxGrpKey').hide();
								break;
						}
						
						$('#modalCvipFrameMemberVaildValue').val(data[0].valid_value);
						$('#modalCvipFrameMemberAllow').val(data[0].allow).prop("selected", true);
						$('#modalCvipFrameMemberEndian').val(data[0].endian).prop("selected", true);
						
						$('#modalCvipFrameMemberNote').val(data[0].note);

						$('#modalCvipFrameMemberFrameIdx').val(data[0].frame_idx);
						$('#modalCvipFrameMemberIdx').val(data[0].member_idx);
						$('#modalCvipMinusLen').val(data[0].minus_len);
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#cvipFrameMemModal').modal('show');
					}
				});
			}
		}
	});
	
	//Type 수정 버튼
	$("#typeModifyBtn").click(function(){
		//필수 값 체크
		var frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val(),
			type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val();
		
		var dataObj = {
				frame_idx: Number(frame_idx),
				type_idx: Number(type_idx)
		}
		
		if(!frame_idx){
			$(".modalWarnSubMsg").text("* "+msgs.TX111+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			if(!type_idx){
				$(".modalWarnSubMsg").text("* "+msgs.TX114+msgs.DI019);
				$('#warnModal').modal('show');
			} else {
                $.ajax({
					url: "/cvipTypeModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("cvipTypeModifyView err : "+e.responseText);
					},
					success: function(data){
						cvipModalClear(1, msgs.TX114);
						$('#modalCvipTypeLenColNo').val(data[0].len_col_no);
						$('#modalCvipTypeColNo').val(data[0].type_col_no);
						$('#modalCvipTypeValue').val(data[0].type_value);
						$('#modalCvipTypeHeadSize').val(data[0].head_size);

						$('#modalCvipTypeHeadRepeat').val(data[0].head_repeat).prop("selected", true);
						
						$('#modalCvipTypeBodySize').val(data[0].body_size);

						$('#modalCvipTypeBodyRepeat').val(data[0].body_repeat).prop("selected", true);

						$('#modalCvipTypeFrameIdx').val(data[0].frame_idx);
						$('#modalCvipTypeIdx').val(data[0].type_idx);
						$('#modalCvipTypeMinusLen').val(data[0].minus_len);
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#cvipTypeModal').modal('show');
					}
				});
			}
		}
	});
	
	//Type Member 수정 버튼
	$("#typeMemModifyBtn").click(function(){
		cvipModalClear(1, msgs.TX114+msgs.TX119);
		//필수 값 체크
		var type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
			member_idx = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").val();
		
		var dataObj = {
				type_idx: Number(type_idx),
				member_idx: Number(member_idx)
		}
		
		if(!type_idx){
			$(".modalWarnSubMsg").text("* "+msgs.TX114+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			if(!member_idx){
				$(".modalWarnSubMsg").text("* "+msgs.TX114+msgs.TX119+msgs.DI019);
				$('#warnModal').modal('show');
			} else {
				$.ajax({
					url: "/cvipTypeMemberModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("cvipTypeMemberModifyView err : "+e.responseText);
					},
					success: function(data){
						
						cvipModalClear(1, msgs.TX114+msgs.TX119);
						$('#modalCvipTypeMemberColKind').val(data[0].col_kind).prop("selected", true);
						
						$('#modalCvipTypeMemberColNo').val(data[0].col_no);
						$('#modalCvipTypeMemberColName').val(data[0].col_name);
						
						//Variable인 경우처리
						if(data[0].col_type > 20){
							$('#modalCvipTypeMemberColTypeFixed').val(2).prop("selected", true).change();
							data[0].col_type = data[0].col_type-20;
							$(".modalCvipTypeMemberColType").hide();
							$('#modalCvipTypeMemberColType2').show();
							$('#modalCvipTypeMemberColType2').val(data[0].col_type).prop("selected", true).change();
						}
						else{//fixed인경우 처리
							$('#modalCvipTypeMemberColType').val(data[0].col_type).prop("selected", true).change();
						}
						
						//len 값 설정이 select box인경우
						if( $('#modalCvipTypeMemberColLen').css('display') == "none"){
							$('#modalCvipTypeMemberColLenInput').val(data[0].col_len);
						}else{
							$('#modalCvipTypeMemberColLen').val(data[0].col_len).prop("selected", true);
						}
						$('#modalCvipTypeMemberVaildType').val(data[0].valid_type).prop("selected", true).change();
						
						$('#modalCvipTypeMemberVaildValue').val(data[0].valid_value);
						$('#modalCvipTypeMemberAllow').val(data[0].allow).prop("selected", true);
						$('#modalCvipTypeMemberEndian').val(data[0].endian).prop("selected", true);
						
						$('#modalCvipTypeMemberNote').val(data[0].note);

						$('#modalCvipMemberTypeIdx').val(data[0].type_idx);
						$('#modalCvipTypeMemberIdx').val(data[0].member_idx);
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#cvipTypeMemModal').modal('show');
					}
				});
			}
		}
	});
	
	//Frame Member삭제 버튼
	$("#frameMemDeleteBtn").click(function(){
		//필수 값 체크
		var member_idx = $(":input:radio[name=selectCvipFrameMemberIdx]:checked").val(),
			frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val();

		if(!frame_idx){
			$(".modalWarnSubMsg").text("* "+msgs.TX111+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			if(!member_idx) {
				$(".modalWarnSubMsg").text("* "+msgs.TX111+msgs.TX119+msgs.DI019);
				$('#warnModal').modal('show');
			} else {
				$('#deleteModal').modal('show');
				$("#deleteModal  .btn-default").attr("id", "cvipFrameMemberDelete");
			}
		}
	});
	
	//Type 삭제 버튼
	$("#typeDeleteBtn").click(function(){
		//필수 값 체크
		var type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
			frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val();
		
		if(!frame_idx){
			$(".modalWarnSubMsg").text("* "+msgs.TX111+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			if(!type_idx) {
				$(".modalWarnSubMsg").text("* "+msgs.TX114+msgs.DI019);
				$('#warnModal').modal('show');
			} else {
				$('#deleteModal').modal('show');
				$("#deleteModal  .btn-default").attr("id", "cvipTypeDelete");
			}
		}
	});
	
	//Type Member 삭제 버튼
	$("#typeMemDeleteBtn").click(function(){
		//필수 값 체크
		var type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
			member_idx = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").val();
		
		if(!type_idx){
			$(".modalWarnSubMsg").text("* "+msgs.TX114+msgs.DI019);
			$('#warnModal').modal('show');
		} else {
			if(!member_idx) {
				$(".modalWarnSubMsg").text("* "+msgs.TX114+msgs.TX119+msgs.DI019);
				$('#warnModal').modal('show');
			} else {
				$('#deleteModal').modal('show');
				$("#deleteModal  .btn-default").attr("id", "cvipTypeMemberDelete");
			}
		}
	});
	
	$("#modalCvipFrameMemberColType").change(function(){
		var CvipFrameMemberColType = $("#modalCvipFrameMemberColType option:selected").val();
		var lenArray = [];
		var typeArray = [];
		
		switch (CvipFrameMemberColType) {
			case 1: case "1":
				lenArray = [1,2,4,8];
				typeArray = ["None", "List"];
				
				$("#modalCvipFrameMemberColLen").show();
				$("#modalCvipFrameMemberColLenInput").hide();
				$("#modalCvipFrameMemberColLen").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalCvipFrameMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var i = 0; i < lenArray.length; i++) {
					$("#modalCvipFrameMemberColLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
				}
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipFrameMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipFrameMemberEndianGrp").show();
				$('#modalCvipFrameMemberEndian').show();
				break;
			case 2: case "2":
				lenArray = [4];
				typeArray = ["None", "List"];
				
				$("#modalCvipFrameMemberColLen").show();
				$("#modalCvipFrameMemberColLenInput").hide();
				$("#modalCvipFrameMemberColLen").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalCvipFrameMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var i = 0; i < lenArray.length; i++) {
					$("#modalCvipFrameMemberColLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
				}
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipFrameMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipFrameMemberEndianGrp").show();
				$('#modalCvipFrameMemberEndian').show();
				break;
			case 3: case "3":
				lenArray = [8];
				typeArray = ["None", "List"];
				
				$("#modalCvipFrameMemberColLen").show();
				$("#modalCvipFrameMemberColLenInput").hide();
				$("#modalCvipFrameMemberColLen").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalCvipFrameMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var i = 0; i < lenArray.length; i++) {
					$("#modalCvipFrameMemberColLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
				}
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipFrameMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipFrameMemberEndianGrp").show();
				$('#modalCvipFrameMemberEndian').show();
				break;
			case 4: case "4": case 7: case "7":
				typeArray = ["None", "List", "Regx"];
				
				$("#modalCvipFrameMemberColLen").val("");
				$("#modalCvipFrameMemberColLen").hide();
				$("#modalCvipFrameMemberColLenInput").show();
				$("#modalCvipFrameMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipFrameMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipFrameMemberEndianGrp").hide();
				$('#modalCvipFrameMemberEndian').hide();
				break;
			case 5: case "5":
				typeArray = ["None", "List"];
				
				$("#modalCvipFrameMemberColLen").val("");
				$("#modalCvipFrameMemberColLen").hide();
				$("#modalCvipFrameMemberColLenInput").show();
				$("#modalCvipFrameMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipFrameMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipFrameMemberEndianGrp").hide();
				$('#modalCvipFrameMemberEndian').hide();
				break;
			case 6: case "6":
				typeArray = ["None", "List"];
				
				$("#modalCvipFrameMemberColLen").val("");
				$("#modalCvipFrameMemberColLen").hide();
				$("#modalCvipFrameMemberColLenInput").show();
				$("#modalCvipFrameMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipFrameMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipFrameMemberEndianGrp").hide();
				$('#modalCvipFrameMemberEndian').hide();
				break;
			case 11: case "11":
				lenArray = [1,2,4,8];
				typeArray = ["None", "List"];
				
				$("#modalCvipFrameMemberColLen").show();
				$("#modalCvipFrameMemberColLenInput").hide();
				$("#modalCvipFrameMemberColLen").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalCvipFrameMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var i = 0; i < lenArray.length; i++) {
					$("#modalCvipFrameMemberColLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
				}
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipFrameMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipFrameMemberEndianGrp").show();
				$('#modalCvipFrameMemberEndian').show();
				break;
			default:
				$("#modalCvipFrameMemberColLenInput").hide();
				
				$(".modalCvipFrameMemberEndianGrp").hide();
				$('#modalCvipFrameMemberEndian').hide();
				break;
		}
	});

	// Type Member Modal > Type Fixable change event // add
	$("#modalCvipTypeMemberColTypeFixed").change(function(){
		console.log("modalCvipTypeMemberColTypeFixed change");
		switch ($(this).val()) {
			case 2 : case "2": //Variable 인 경우 type2 호출
				$(".modalCvipTypeMemberColType").hide();
				$("#modalCvipTypeMemberColType").hide();
				$(".modalCvipTypeMemberColType2").show();
				$("#modalCvipTypeMemberColType2").show();
				break;
			default: //fixed 혹은 기본적으로는 type 호출
				$(".modalCvipTypeMemberColType").show();
				$("#modalCvipTypeMemberColType").show();
				$(".modalCvipTypeMemberColType2").hide();
				$("#modalCvipTypeMemberColType2").hide();
				break;
		}
	});
	
	// Type Member Modal > Type2 change event // add
	$("#modalCvipTypeMemberColType2").change(function(){
		console.log("modalCvipTypeMemberColType2 change");
		switch ($(this).val()) {
			case 1 : case "1":case 2 : case "2": //Size Integer 인 경우 len select, endian설정
				$("#modalCvipTypeMemberColLenInput").hide();
				$("#modalCvipTypeMemberColLen").show();
				$(".modalCvipTypeMemberEndianGrp").show();
				$("#modalCvipTypeMemberEndian").show();
				break;
			default: //기본적으로는 input len 입력 받음.
				$("#modalCvipTypeMemberColLenInput").show();
				$("#modalCvipTypeMemberColLen").hide();
				$(".modalCvipTypeMemberEndianGrp").hide();
				$("#modalCvipTypeMemberEndian").hide();
				break;
		}
	});
	
	// Type Member Modal > Type change event
	$("#modalCvipTypeMemberColType").change(function(){
		$("#modalCvipTypeMemberColLen").children("option").show();
		$("#modalCvipTypeMemberVaildType").children("option").show();	
		$("#modalCvipTypeMemberColLen").val("");
		
		switch ($(this).val()) {
			case 1: case "1": case 11: case "11": //int,unint
				$("#modalCvipTypeMemberColLen").show();
				$("#modalCvipTypeMemberColLenInput").hide();
				$("#modalCvipTypeMemberVaildType").children("option[value='2']").hide();
				$(".modalCvipTypeMemberEndianGrp").show();
				$('#modalCvipTypeMemberEndian').show();
				break;
			case 2: case "2": //float
				$("#modalCvipTypeMemberColLen").show();
				$("#modalCvipTypeMemberColLenInput").hide();
				$("#modalCvipTypeMemberColLen").children("option[value='1']").hide();
				$("#modalCvipTypeMemberColLen").children("option[value='2']").hide();
				$("#modalCvipTypeMemberColLen").children("option[value='8']").hide();
				$("#modalCvipTypeMemberVaildType").children("option[value='2']").hide();
				
				$(".modalCvipTypeMemberEndianGrp").show();
				$('#modalCvipTypeMemberEndian').show();
				break;
			case 3: case "3": //double
				$("#modalCvipTypeMemberColLen").show();
				$("#modalCvipTypeMemberColLenInput").hide();
				$("#modalCvipTypeMemberColLen").children("option[value='1']").hide();
				$("#modalCvipTypeMemberColLen").children("option[value='2']").hide();
				$("#modalCvipTypeMemberColLen").children("option[value='4']").hide();
				$("#modalCvipTypeMemberVaildType").children("option[value='2']").hide();
				
				$(".modalCvipTypeMemberEndianGrp").show();
				$('#modalCvipTypeMemberEndian').show();
				break;
			case 4: case "4": //text
				$("#modalCvipTypeMemberColLen").hide();
				$("#modalCvipTypeMemberColLenInput").show();
				$(".modalCvipTypeMemberEndianGrp").hide();
				$('#modalCvipTypeMemberEndian').hide();
				break;
			case 5: case "5":case 6: case "6": //hexa, bit
				$("#modalCvipTypeMemberColLen").hide();
				$("#modalCvipTypeMemberColLenInput").show();
				$("#modalCvipTypeMemberVaildType").children("option[value='2']").hide();
				$(".modalCvipTypeMemberEndianGrp").hide();
				$('#modalCvipTypeMemberEndian').hide();
				break;
			default:
				break;
		}
	});
	
	//Type Member Modal > Filter Type change event
	$("#modalCvipTypeMemberVaildType").change(function(){
		var CvipTypeMember = $("#modalCvipTypeMemberVaildType option:selected").val();
		$("#modalCvipTypeMemberAllow").children("option").show();
		$("#modalCvipTypeMemberAllow").val("");
		
		switch (CvipTypeMember) {
		case 0: case "0": //none인경우 미사용처리
			$(".modalCvipTypeMemberGrp").hide();
			$('#modalCvipTypeMemberVaildValue').hide();
			$('#modalCvipTypeMemberRegxGrpKey').hide();
			$("#modalCvipTypeMemberAllow").val("0").prop("selected", true);
			$("#modalCvipTypeMemberAllow").children("option[value='1']").hide();
			$("#modalCvipTypeMemberAllow").children("option[value='2']").hide();
			break;
		case 1: case "1": case 2: case "2": //list,regx인 인경우 허용/차단 설정
			$(".modalCvipTypeMemberGrp").show();
			$('#modalCvipTypeMemberVaildValue').show();
			$('#modalCvipTypeMemberRegxGrpKey').hide();
			$("#modalCvipTypeMemberAllow").children("option[value='0']").hide();
			break;
		default:
			$(".modalCvipTypeMemberGrp").hide();
			$('#modalCvipTypeMemberVaildValue').hide();
			$('#modalCvipTypeMemberRegxGrpKey').hide();
		break;
		}
	});
	
	$("#modalCvipFrameMemberVaildType").change(function(){
		var CvipFrameMember = $("#modalCvipFrameMemberVaildType option:selected").val();
		
		switch (CvipFrameMember) {
			case 0: case "0":
				$(".modalCvipFrameMemberGrp").hide();
				$('#modalCvipFrameMemberVaildValue').hide();
				$('#modalCvipFrameMemberRegxGrpKey').hide();
				break;
			case 1: case "1": case 2: case "2":
				$(".modalCvipFrameMemberGrp").show();
				$('#modalCvipFrameMemberVaildValue').show();
				$('#modalCvipFrameMemberRegxGrpKey').hide();
				break;
			default:
				$(".modalCvipFrameMemberGrp").hide();
				$('#modalCvipFrameMemberVaildValue').hide();
				$('#modalCvipFrameMemberRegxGrpKey').hide();
				break;
		}
	});
	
	//프레임 등록 /수정
	$("#modalFrameRegistBtn").click(function(){
		var version_idx = $("#selectProtocolVer option:selected").val(),
			frame_idx = $('#modalCvipFrameIdx').val(),
			len_col_no = $("#modalCvipFrameLenColNo").val(),
			type_col_no = $("#modalCvipFrameTypeColNo").val(),
			cnt_col_no = $("#modalCvipFrameCntColNo").val(),
			frame_memb_check = ($("input:checkbox[name=modalCvipFrameMemberCheck]").is(":checked") == true) ? 1 : 0,
			typeh_memb_check = ($("input:checkbox[name=modalCvipFrameTypeHeaderMemberCheck]").is(":checked") == true) ? 1 : 0,
			typeb_memb_check = ($("input:checkbox[name=modalCvipFrameTypeBodyMemberCheck]").is(":checked") == true) ? 1 : 0,
			minus_len = $("#modalCvipMinusLen").val(),
			url =(mode < 1) ? "/cvipFrameRegist" : "/cvipFrameModify",
			msg = msgs.PT005+" "+msgs.TX111+" "+modeText+
				"[ "+msgs.TX113+msgs.TX116+" = "+len_col_no+", "+msgs.TX114+msgs.TX116+" = "+type_col_no+
				", "+msgs.TX115+msgs.TX116+" = "+cnt_col_no+", "+msgs.TX118+" = "+minus_len;
		
		var dataObj = {
				version_idx: Number(version_idx),
				frame_idx: Number(frame_idx),
				len_col_no: Number(len_col_no),
				type_col_no: Number(type_col_no),
				cnt_col_no: Number(cnt_col_no),
				frame_memb_check: Number(frame_memb_check),
				typeh_memb_check: Number(typeh_memb_check),
				typeb_memb_check: Number(typeb_memb_check),
				minus_len: Number(minus_len),
				msg: msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "NUM", value : len_col_no, min:1, max:10, text:"Len col no" },
			{ key : "NUM", value : type_col_no, min:1, max:10, text:"Type col no" },
			{ key : "NUM", value : cnt_col_no, min:1, max:10, text:"Cnt col no" },
			{ key : "NUM", value : minus_len, min:1, max:10, text:"Minus Len" }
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
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: url,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(modeText+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(modeText+msgs.AL001);
			   		$("#cvipFrameModal").modal("hide");
			   		$("#syncTag").val("false");
			   		search_cvip();
			   	} else {
			   		alert(modeText+msgs.AL002);
			   	}
			}
		});
	});
	
	//Frame Memeber 등록/수정
	$("#modalFrameMemberRegistBtn").click(function(){
		var allow_text;
		var frame_idx = $("input:radio[name=selectCvipFrameIdx]:checked").val(), 
			member_idx = $("input:radio[name=selectCvipFrameMemberIdx]:checked").val(),
			col_no = $("#modalCvipFrameMemberColNo").val(),
			col_name = $("#modalCvipFrameMemberColName").val(),
			col_type = $("#modalCvipFrameMemberColType option:selected").val(),
			col_len = ($("#modalCvipFrameMemberColLen").val() == "") ? $("#modalCvipFrameMemberColLenInput").val() : $("#modalCvipFrameMemberColLen option:selected").val(),
			valid_type = $("#modalCvipFrameMemberVaildType option:selected").val(),
			valid_value = ($("#modalCvipFrameMemberVaildType option:selected").val() == 0) ? "" : $("#modalCvipFrameMemberVaildValue").val(),
			allow = $("#modalCvipFrameMemberAllow option:selected").val(),
			endian = $("#modalCvipFrameMemberEndian option:selected").val(),
			note = $("#modalCvipFrameMemberNote").val(),
			url = (mode < 1) ? "/cvipFrameMemberRegist": "/cvipFrameMemberModify",
			allow_text = $("#modalCvipFrameMemberAllow option:selected").text();
		
		var	msg = msgs.PT005+" "+msgs.TX111+msgs.TX119+" "+modeText+
			" [ "+msgs.TX042+" = "+col_no+", "+msgs.TX101+" = "+col_name+", "+msgs.TX114+" = "+col_type+
			", "+msgs.TX041+" = "+col_len+", "+msgs.TX121+msgs.TX120+" = "+valid_type+
			", "+msgs.TX121+msgs.TX122+" ="+valid_value+", "+msgs.TX123+" ="+allow_text+
			", "+msgs.TX124+" ="+endian+", "+msgs.TX024+" ="+note;
		
		var dataObj = {
				member_idx: Number(member_idx),
				frame_idx: Number(frame_idx),
				col_no: Number(col_no),
				col_name: col_name,
				col_type: Number(col_type),
				col_len: Number(col_len),
				valid_type: Number(valid_type),
				valid_value: valid_value,
				allow: Number(allow),
				endian: Number(endian),
				note: note,
				msg: msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "NO_PATTERN", value : col_no, min:1, max:2, text:msgs.TX042 },
			{ key : "TEXT_PATTERN", value : col_name, min:2, max:32, text:msgs.TX101 },
			{ key : "NUM", value : col_type, min:1, max:2, text:msgs.TX114 },
			{ key : "NUM", value : col_len, min:1, max:10, text:msgs.TX041 },
			{ key : "NUM", value : valid_type, min:1, max:2, text:msgs.TX121+msgs.TX120 },
			{ key : "TEXT02_PATTERN", value : valid_value, required:false, min:1, max:64, text:msgs.TX121+msgs.TX122 },
			{ key : "NUM", value : allow, min:1, max:2, text:msgs.TX123 },
			{ key : "NUM", value : endian, required:false, min:1, max:2, text:msgs.TX124 },
			{ key : "TEXT_PATTERN", value : note, required:false, min:2, max:256, text:msgs.TX024 }
		 ];
		
		var retObj = nullChk(objArr);
		if (!retObj.ret){
			$(".modalFrameMemberWarnText").show();
			$(".modalFrameMemberWarnText > span").text(retObj.msg);
			return;
		}
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			$(".modalFrameMemberWarnText").show();
			$(".modalFrameMemberWarnText > span").text(retObj.msg);
			return;
	    }
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: url,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(modeText + msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if(result == "success"){
					alert(modeText + msgs.AL001);
					$("#cvipFrameMemModal").modal("hide");
					$("#syncTag").val("false");
					search_cvip();
				} else {
					alert(modeText + msgs.AL002);
				}
			}
		});
	});
	
	// 타입 등록/수정
	$("#modalTypeRegistBtn").click(function(){
		var type_idx = $("#modalCvipTypeIdx").val(),
			frame_idx = $('#modalCvipTypeFrameIdx').val(),
			len_col_no = $("#modalCvipTypeLenColNo").val(),
			type_col_no = $("#modalCvipTypeColNo").val(),
			type_value = $("#modalCvipTypeValue").val(),
			head_repeat = $("#modalCvipTypeHeadRepeat option:selected").val(),
			body_repeat = $("#modalCvipTypeBodyRepeat option:selected").val(),
			minus_len = $("#modalCvipTypeMinusLen").val(),
			url = (mode < 1) ? "/cvipTypeRegist":"/cvipTypeModify",
			msg = msgs.PT005+" "+msgs.TX114+" "+modeText+
				"["+msgs.TX113+msgs.TX116+" = "+len_col_no+", "+msgs.TX114+msgs.TX116+" = "+type_col_no+
				", "+msgs.TX114+msgs.TX122+" = "+type_value+", "+msgs.TX127+msgs.TX130+" = "+head_repeat+
				", "+msgs.TX128+msgs.TX130+" = "+body_repeat+", "+msgs.TX118+" = "+minus_len+"]";
	
		var dataObj = {
				type_idx: Number(type_idx),
				frame_idx: Number(frame_idx),
				len_col_no: Number(len_col_no),
				type_col_no: Number(type_col_no),
				type_value: type_value,
				head_repeat: Number(head_repeat),
				body_repeat: Number(body_repeat),
				minus_len: Number(minus_len),
				msg: msg
		}
		
		//필수 값 체크
		var objArr = [
			{ key : "NUM", value : len_col_no, min:1, max:10, text:msgs.TX113+msgs.TX116 },
			{ key : "NUM", value : type_col_no, min:1, max: 10, text:msgs.TX114+msgs.TX116 },
			{ key : "TYPE_PATTERN", value : type_value, min:1, max:32, text:msgs.TX114+msgs.TX122 },
			{ key : "NUM", value : head_repeat, min:1, max:10, text:msgs.TX127+msgs.TX130 },
			{ key : "NUM", value : body_repeat, min:1, max:10, text:msgs.TX128+msgs.TX130 },
			{ key : "NUM", value : minus_len, min:1, max:10, text:msgs.TX118 }
		 ];
		
		var retObj = nullChk(objArr);
		if (!retObj.ret){
			$(".modalTypeWarnText").show();
			$(".modalTypeWarnText > span").text(retObj.msg);
			return;
		}
		
		//유효성 검사
		retObj = validChk(objArr);
		if (!retObj.ret){
			$(".modalTypeWarnText").show();
			$(".modalTypeWarnText > span").text(retObj.msg);
			return;
	    }
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: url,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert(modeText+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert(modeText+msgs.AL001);
			   		$("cvipTypeModal").modal("hide");
			   		$("#syncTag").val("false");
			   		search_cvip();
			   	} else {
			   		alert(modeText+msgs.AL002);
			   	}
			}
		});
	});
	
	//타입 멤버 등록/ 수정
	$("#modalTypeMemRegistBtn").click(function(){
		var allow_text;
		var type_idx = $("#modalCvipMemberTypeIdx").val(), 
			member_idx = $("#modalCvipTypeMemberIdx").val(),
			col_kind = $("#modalCvipTypeMemberColKind option:selected").val(),
			col_no = $("#modalCvipTypeMemberColNo").val(),
			col_name = $("#modalCvipTypeMemberColName").val(),
			col_fixed = $("#modalCvipTypeMemberColTypeFixed option:selected").val(),
			col_type = ($("#modalCvipTypeMemberColType").val() == "" || $("#modalCvipTypeMemberColType").val() == null) ? $("#modalCvipTypeMemberColType2 option:selected").val() : $("#modalCvipTypeMemberColType option:selected").val(),
			col_len = ($("#modalCvipTypeMemberColLen").val() == "" || $("#modalCvipTypeMemberColLen").val() == null) ? $("#modalCvipTypeMemberColLenInput").val() : $("#modalCvipTypeMemberColLen option:selected").val(),
			valid_type = $("#modalCvipTypeMemberVaildType option:selected").val(),
			valid_value = ($("#modalCvipTypeMemberVaildType option:selected").val() == 0) ? "" : $("#modalCvipTypeMemberVaildValue").val(),
			allow = $("#modalCvipTypeMemberAllow option:selected").val(),
			endian = $("#modalCvipTypeMemberEndian option:selected").val(),
			note = $("#modalCvipTypeMemberNote").val(),
			kind_text = $("#modalCvipTypeMemberColKind option:selected").text(),
			col_type = Number(col_fixed)*10+Number(col_type),
			allow_text = $("#modalCvipTypeMemberAllow option:selected").text(),
			url = (mode < 1) ? "/cvipTypeMemberRegist":"/cvipTypeMemberModify",
			requireds = (valid_type > 0) ? true : false,
			msg = msgs.PT005+" "+msgs.TX114+" "+modeText+
				  "[ "+msgs.DI009+" = "+kind_text+
				  ", "+msgs.TX042+" = "+col_no+
				  ", "+msgs.TX101+" = "+col_name+
				  ", "+msgs.TX114+" = "+col_type+
				  ", "+msgs.TX113+" = "+col_len+
				  ", "+msgs.TX121+msgs.TX120+" = "+valid_type+
				  ", "+msgs.TX121+msgs.TX122+" = "+valid_value+
				  ", "+msgs.TX123+" = "+allow_text+
				  ", "+msgs.TX124+" = "+endian+
				  ", "+msgs.TX024+" = "+note+"]";
		
		var dataObj = {
				member_idx: Number(member_idx),
				type_idx: Number(type_idx),
				col_kind: Number(col_kind),
				col_no: Number(col_no),
				col_name: col_name,
				col_type: Number(col_type),
				col_len: Number(col_len),
				valid_type: Number(valid_type),
				valid_value: valid_value,
				allow: Number(allow),
				endian: Number(endian),
				note: note,
				msg: msg
		}

		//필수 값 체크
		var objArr = [
			{ key : "NUM", value : col_kind, min:1, max:32, text:msgs.DI009},
			{ key : "NO_PATTERN", value : col_no, min:1, max:10, text:msgs.TX042 },
			{ key : "TEXT_PATTERN", value : col_name, min:2, max:32, text:msgs.TX101 },
			{ key : "NUM", value : col_type, min:1, max:2, text:msgs.TX114},
			{ key : "NUM", value : col_len, min:1, max:10, text:msgs.TX113 },
			{ key : "NUM", value : valid_type, min:1, max:2, text:msgs.TX121+msgs.TX120 },
			{ key : "TEXT02_PATTERN", value : valid_value, required:requireds, min:1, max:64, text:msgs.TX121+msgs.TX122 },
			{ key : "NUM", value : allow, min:1, max:2, text:msgs.TX123 },
			{ key : "NUM", value : endian, required:false, min:1, max:2, text:msgs.TX124 },
			{ key : "TEXT_PATTERN", value : note, required:false, min:2, max:256, text:msgs.TX024 }
		 ];
		
		var retObj = nullChk(objArr);
		if (!retObj.ret){
			$(".modalTypeMemberWarnText").show();
			$(".modalTypeMemberWarnText > span").text(retObj.msg);
			return;
		}
		
		retObj = validChk(objArr);
		//유효성 검사
		if (!retObj.ret){
			$(".modalTypeMemberWarnText").show();
			$(".modalTypeMemberWarnText > span").text(retObj.msg);
			return;
	    }
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: url,
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
		   		alert(modeText+msgs.AL002);
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if(result == "success"){
		   			alert(modeText+msgs.AL001);
					$("#cvipTypeMemModal").modal("hide");
					$("#syncTag").val("false");
					search_cvip();
				} else {
		   			alert(modeText+msgs.AL002);
				}
			}
		});
	});
});

//프레임 멤버 삭제
$(document).on('click', '#cvipFrameMemberDelete', function(e) {
	e.stopImmediatePropagation();
  	//Frame Member 삭제
	var frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val(),
		member_idx = $(":input:radio[name=selectCvipFrameMemberIdx]:checked").val(),
		msg = msgs.TX111+msgs.TX119+" "+msgs.TX010+" "+msgs.TX112+" = "+member_idx;
	
	var dataObj = {
			frame_idx: Number(frame_idx),
			member_idx: Number(member_idx),
			msg: msg
	}
	deleteAjax("/cvipFrameMemberDelete", dataObj);
});

//타입 삭제
$(document).on('click', '#cvipTypeDelete', function(e) {
	e.stopImmediatePropagation();
  	//Type 삭제
	var frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val(),
		type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
		msg = msgs.TX114+" "+msgs.TX010+" "+msgs.TX112+" = "+type_idx;
	
	var dataObj = {
			frame_idx: Number(frame_idx),
			type_idx: Number(type_idx),
			msg: msg
	}
	deleteAjax("/cvipTypeDelete", dataObj);
});

//타입 멤버 삭제
$(document).on('click', '#cvipTypeMemberDelete', function(e) {
	e.stopImmediatePropagation();
  	//Type Member 삭제
	var type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
		member_idx = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").val(),
		col_kind = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").parent().parent().children().eq(1).text(),
		idx = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").parent().parent().children().eq(3).text(),
		msg =  msgs.TX114+msgs.TX119+" "+msgs.TX010+" "+msgs.TX112+" = "+idx;
	
	var dataObj = {
			type_idx: Number(type_idx),
			member_idx: Number(member_idx),
			col_kind: (col_kind == msgs.TX050) ? 1 : 2,
			msg: msg
	}
	deleteAjax("/cvipTypeMemberDelete", dataObj);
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
		   		alert(msgs.TX010+msgs.AL001);
		   		$("#deleteModal").modal("hide");
		   		$("#syncTag").val("false");
		   		search_cvip();
		   	} else {
		   		alert(msgs.TX010+msgs.AL002);
		   	}
		}
	});
}

// 검색
function search_cvip(){
	var frame_memb_idx = $("input[name='selectCvipFrameMemberIdx']:checked").val(),
	    type_idx = $("input[name='selectCvipTypeIdx']:checked").val(),
	    type_memeb_idx = $("input[name='selectCvipTypeMemberIdx']:checked").val();
	var searchObj = {
					"version_idx" : $("#selectCvipProtocolVer").val(),
					"frame_member_idx" : frame_memb_idx,
					"type_idx" : type_idx,
					"type_memeb_idx" : type_memeb_idx };
	$(".bodyContent").load("/protocol/cvip", searchObj);
}

//모달 초기화
function cvipModalClear(getMode, title){
	mode = getMode;
	modeText = (mode == 0? msgs.TX008:msgs.TX009);
	$(".modal-title").text(msgs.PT005+" "+title+" "+modeText);
	$("#modalFrameRegistBtn").text(modeText);
	$('#modalCvipFrameLenColNo').val("");
	$('#modalCvipFrameTypeColNo').val("");
	$('#modalCvipFrameCntColNo').val("");
	$('#modalCvipFrameHeadSize').val("");
	$('#modalCvipFrameIdx').val("");
	$('#modalCvipMinusLen').val("");
	$("#modalFrameMemberRegistBtn").text(modeText);
	
	$('#modalCvipFrameMemberColNo').val("");
	$('#modalCvipFrameMemberColName').val("");
	$('#modalCvipFrameMemberColType').val("");
	$('#modalCvipFrameMemberColLen').val("");
	$('#modalCvipFrameMemberVaildType').val("");
	$('#modalCvipFrameMemberVaildValue').val("");
	$('#modalCvipFrameMemberRegxGrpKey').val("");
	$('#modalCvipFrameMemberAllow').val("");
	$('#modalCvipFrameMemberEndian').val("");
	$('#modalCvipFrameMemberNote').val("");
	$('#modalCvipFrameMemberFrameIdx').val("");
	$('#modalCvipFrameMemberIdx').val("");
	$('#modalCvipMinusLen').val("");
	$("#modalTypeRegistBtn").text(modeText);
	
	$('#modalCvipTypeLenColNo').val("");
	$('#modalCvipTypeColNo').val("");
	$('#modalCvipTypeValue').val("");
	$('#modalCvipTypeHeadSize').val("");
	$('#modalCvipTypeHeadRepeat').val("");
	$('#modalCvipTypeBodySize').val("");
	$('#modalCvipTypeBodyRepeat').val("");
	$('#modalCvipTypeFrameIdx').val("");
	$('#modalCvipTypeIdx').val("");
	$('#modalCvipTypeMinusLen').val("");
	$("#modalTypeMemRegistBtn").text(modeText);
	
	$('#modalCvipTypeMemberColKind').val("");
	$('#modalCvipTypeMemberColNo').val("");
	$('#modalCvipTypeMemberColName').val("");
	$('#modalCvipTypeMemberColType').val("");
	$('#modalCvipTypeMemberColLen').val("");
	
	$('#modalCvipTypeMemberColTypeFixed').val("0").prop("selected", true); //ADD.LJH
	$('#modalCvipTypeMemberColType').show();
	$('.modalCvipTypeMemberColType').show();
	$('#modalCvipTypeMemberColType2').hide();
	$('.modalCvipTypeMemberColType2').hide();
	$('#modalCvipTypeMemberColType2').val("");
	
	$("#modalCvipTypeMemberColLen").show();
	$("#modalCvipTypeMemberColLen").children("option").show(); 
	$("#modalCvipTypeMemberVaildType").children("option").show();
	
	$('#modalCvipTypeMemberVaildType').val("");
	$('#modalCvipTypeMemberVaildValue').val("");
	$('#modalCvipTypeMemberRegxGrpKey').val("");
	$('#modalCvipTypeMemberAllow').val("");
	$('#modalCvipTypeMemberEndian').val("");
	$('#modalCvipTypeMemberNote').val("");
	$('#modalCvipMemberTypeIdx').val("");
	$('#modalCvipTypeMemberIdx').val("");
	
	$(".modalWarnText").hide();
	$(".modalFrameMemberWarnText").hide();
	$(".modalTypeWarnText").hide();
	$(".modalTypeMemberWarnText").hide();
	
	$(".modalCvipTypeMemberGrp").hide();
	$('#modalCvipTypeMemberVaildValue').hide();
	$('#modalCvipTypeMemberRegxGrpKey').hide();
	$(".modalCvipFrameMemberGrp").hide();
	$('#modalCvipFrameMemberVaildValue').hide();
	$('#modalCvipFrameMemberRegxGrpKey').hide();
	$(".modalCvipTypeMemberEndianGrp").hide();
	$('#modalCvipTypeMemberEndian').hide();
	$(".modalCvipFrameMemberEndianGrp").hide();
	$('#modalCvipFrameMemberEndian').hide();
	
	$("#modalCvipFrameMemberColLenInput").hide();
	$("#modalCvipTypeMemberColLenInput").val("");
	$("#modalCvipTypeMemberColLenInput").hide();
}