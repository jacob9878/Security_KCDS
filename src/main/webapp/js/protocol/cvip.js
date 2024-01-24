//0: 등록, 1: 수정
var mode = 0;
//1: header, 2: body
var modalMode = 0;


window.onload = function(){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	//프로토콜 SelectBox
	$.ajax({
		url: "/protocolCvipSelectList",
		contentType: "application/json",
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			//select box 초기화
			$("#selectProtocol").find("option").remove().end().append("<option value=''>선택</option>");
			
			var protocolData = result.protocolCvipSelectList;
			
			var selectVer = $("#protocol").val();
			
			$.each(protocolData, function(i){
				if(selectVer == protocolData[i].key_code){
					$("#selectProtocol").append("<option value='"+protocolData[i].key_code+"'selected='selected'>"+protocolData[i].msg_code+"</option>")
				} else {
					$("#selectProtocol").append("<option value='"+protocolData[i].key_code+"'>"+protocolData[i].msg_code+"</option>")
				}
			}); 
		}
	});
	
	var selectChk = document.getElementById("protocol").value;
	setProtocolVerBox(selectChk);
};

$(function() {
	var frame_idx = document.getElementById("frame_idx").value,
		type_idx = document.getElementById("type_idx").value;
	
	selectRow("selectCvipFrameIdx", frame_idx);
	selectRow("selectCvipTypeIdx", type_idx);
	
	$("#selectProtocol").change(function(){
		var selectChk = $("#selectProtocol option:selected").val();
		setProtocolVerBox(selectChk);
	});
	
	$("#selectProtocolVer").click(function(){
		var selectChk = $("#selectProtocol option:selected").val();
		setProtocolVerBox(selectChk);
	});
	
	//Cvip frame List
	$("#selectProtocolVer").change(function(){
		searchType("cvipForm", "frame", null);
	});

	//Cvip Type / Frame Member List
	$("#cvipFrameTable > tbody > tr").click(function(){
		searchType("cvipForm", "frame", this.children[0].children[0].value);
	});
	
	//Cvip Type Member List
	$("#cvipTypeTable > tbody > tr").click(function(){
		searchType("cvipForm", "typeMember", $("input:radio[name=selectCvipFrameIdx]:checked").val(), this.children[0].children[0].value);
	});

	//Frame 등록 버튼
	$("#frameRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectProtocolVer option:selected").val();
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Frame 등록 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			var dataObj = {
					version_idx: selectChk
			}
			
			$.ajax({
				url: "/cvipFrameCnt",
				contentType: "application/json; charset=utf-8",
				data: JSON.stringify(dataObj),
				type: "POST",
				error: function(e){
					console.log("cvipFrameCnt err : "+e.responseText);
				},
				success: function(data){
					if(data > 0){
						$(".modalWarnMsg").text("* CVIP Frame이 존재합니다.");
						$(".modalWarnSubMsg").text("* CVIP Frame은 1개만 등록 가능합니다.");
						
						$('#cvipWarnModal').modal('show');
					} else {
						modalClear();
						$(".modal-title").text("CVIP Frame 등록");
						
						$('#cvipFrameModal').modal('show');
					}
				}
			});
		}
	});

	//Frame Member 등록 버튼
	$("#frameMemRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectCvipFrameIdx]:checked").val(); 
		
		if(!selectChk){
			$(".modalWarnMsg").text("CVIP Frame을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Frame Member 등록 시 CVIP Frame이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			modalClear();
			$('#modalCvipFrameMemberFrameIdx').val(selectChk);
			$(".modal-title").text("CVIP Frame Member 등록");
			
			$('#cvipFrameMemModal').modal('show');
		}
	});
	
	//Type 등록 버튼
	$("#typeRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectCvipFrameIdx]:checked").val(); 
		
		if(!selectChk){
			$(".modalWarnMsg").text("CVIP Frame을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Type 등록 시 CVIP Frame이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			modalClear();
			$('#modalCvipTypeFrameIdx').val(selectChk);
			$(".modal-title").text("CVIP Type 등록");
			
			$('#cvipTypeModal').modal('show');
		}
	});
	
	//Type Member 등록 버튼
	$("#typeMemRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectCvipTypeIdx]:checked").val(); 
		
		if(!selectChk){
			$(".modalWarnMsg").text("CVIP Type을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Type Member 등록 시 CVIP Type이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			modalClear();
			$('#modalCvipMemberTypeIdx').val(selectChk);
			$(".modal-title").text("CVIP Type Member 등록");
			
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
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Frame 수정 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			if(!frame_idx){
				$(".modalWarnMsg").text("* CVIP Frame을 선택하세요.");
				$(".modalWarnSubMsg").text("* CVIP Frame 수정 시 CVIP Frame이 선택되어야 합니다.");
				
				$('#cvipWarnModal').modal('show');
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
						mode = 1;
						
						$(".modal-title").text("CVIP Frame 수정");
						$("#modalFrameRegistBtn").text("수정");
						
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
			$(".modalWarnMsg").text("* CVIP Frame을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Frame Member 수정 시 CVIP Frame이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			if(!member_idx){
				$(".modalWarnMsg").text("* CVIP Frame Member를 선택하세요.");
				$(".modalWarnSubMsg").text("* CVIP Frame Member 수정 시 CVIP Frame Member가 선택되어야 합니다.");
				
				$('#cvipWarnModal').modal('show');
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
						mode = 1;
						
						$(".modal-title").text("CVIP Frame Member 수정");
						$("#modalFrameMemberRegistBtn").text("수정");
						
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
						
						//$('#modalCvipFrameMemberColLen').val(data[0].col_len);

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
							
//								$(".modalCvipFrameMemberGrp").show();
//								$('#modalCvipFrameMemberRegxGrpKey').show();
//								$('#modalCvipFrameMemberVaildValue').hide();
//								
//								$.ajax({
//									url: "/protocolFilterSelectList",
//									contentType: "application/json",
//									type: "POST",
//									dataType: "json",
//									error: function(e){
//										console.log("search err : "+e.responseText);
//									},
//									success: function(result){
//										//select box 초기화
//										$("#modalCvipFrameMemberRegxGrpKey").find("option").remove().end().append("<option value=''>선택</option>");
//										
//										var filterData = result.protocolFilterSelectList;
//	
//										var selectVer = data[0].regx_grp_key;
//										
//										$.each(filterData, function(i){
//											if(selectVer == filterData[i].grp_key){
//												$("#modalCvipFrameMemberRegxGrpKey").append("<option value='"+filterData[i].grp_key+"'selected='selected'>"+filterData[i].grp_name+"</option>");
//											} else {
//												$("#modalCvipFrameMemberRegxGrpKey").append("<option value='"+filterData[i].grp_key+"'>"+filterData[i].grp_name+"</option>");
//											}
//										});
//									}
//								});
//								break;
							default:
								$(".modalCvipFrameMemberGrp").hide();
								$('#modalCvipFrameMemberVaildValue').hide();
								$('#modalCvipFrameMemberRegxGrpKey').hide();
								break;
						}
						
						$('#modalCvipFrameMemberVaildValue').val(data[0].valid_value);
						//$('#modalCvipFrameMemberRegxGrpKey').val(data[0].regx_grp_key);
						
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
			$(".modalWarnMsg").text("* CVIP Frame을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Type 수정 시 CVIP Frame이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			if(!type_idx){
				$(".modalWarnMsg").text("* CVIP Type을 선택하세요.");
				$(".modalWarnSubMsg").text("* CVIP Type 수정 시 CVIP Type이 선택되어야 합니다.");
				
				$('#cvipWarnModal').modal('show');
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
						mode = 1;
						
						$(".modal-title").text("CVIP Type 수정");
						$("#modalTypeRegistBtn").text("수정");
						
						$('#modalCvipTypeLenColNo').val(data[0].len_col_no);
						$('#modalCvipTypeColNo').val(data[0].type_col_no);
						$('#modalCvipTypeValue').val(data[0].type_value);
						$('#modalCvipTypeHeadSize').val(data[0].head_size);

						$('#modalCvipTypeHeadRepeat').val(data[0].head_repeat).prop("selected", true);
						
						$('#modalCvipTypeBodySize').val(data[0].body_size);

						$('#modalCvipTypeBodyRepeat').val(data[0].body_repeat).prop("selected", true);

						$('#modalCvipTypeFrameIdx').val(data[0].frame_idx);
						$('#modalCvipTypeIdx2').val(data[0].type_idx);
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
		//필수 값 체크
		var type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
			member_idx = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").val();
		
		var dataObj = {
				type_idx: Number(type_idx),
				member_idx: Number(member_idx)
		}
		
		if(!type_idx){
			$(".modalWarnMsg").text("* CVIP Type을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Type Member 수정 시 CVIP Type이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			if(!member_idx){
				$(".modalWarnMsg").text("* CVIP Type Member를 선택하세요.");
				$(".modalWarnSubMsg").text("* CVIP Type Member 수정 시 CVIP Type Member가 선택되어야 합니다.");
				
				$('#cvipWarnModal').modal('show');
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
						mode = 1;
						
						$(".modal-title").text("Frame Type Member 수정");
						$("#modalTypeMemRegistBtn").text("수정");
						
						$('#modalCvipTypeMemberColKind').val(data[0].col_kind).prop("selected", true);
						
						$('#modalCvipTypeMemberColNo').val(data[0].col_no);
						$('#modalCvipTypeMemberColName').val(data[0].col_name);

						$('#modalCvipTypeMemberColType').val(data[0].col_type).prop("selected", true).change();
						
						switch (data[0].col_type) {
							case 1: case "1": case 2: case "2": case 3: case "3": case 7: case "7": case 11: case "11":
								$(".modalCvipTypeMemberEndianGrp").show();
								$('#modalCvipTypeMemberEndian').show();
								
								$('#modalCvipTypeMemberColLen').show();
								$('#modalCvipTypeMemberColLen').val(data[0].col_len).prop("selected", true);
								
								$('#modalCvipTypeMemberColLenInput').val("");
								$('#modalCvipTypeMemberColLenInput').hide();
								break;
							case 4: case "4": case 5: case "5": case 6: case "6":case 8: case "8":
								$(".modalCvipTypeMemberEndianGrp").hide();
								$('#modalCvipTypeMemberEndian').hide();
								
								$('#modalCvipTypeMemberColLenInput').show();
								$('#modalCvipTypeMemberColLenInput').val(data[0].col_len);
								
								$('#modalCvipTypeMemberColLen').val("").prop("selected", true);
								$('#modalCvipTypeMemberColLen').hide();
								break;
						}					
						
						$('#modalCvipTypeMemberColLen').val(data[0].col_len);

						$('#modalCvipTypeMemberVaildType').val(data[0].valid_type).prop("selected", true);
						
						switch (data[0].valid_type) {
							case 0: case "0":
								$(".modalCvipTypeMemberGrp").hide();
								$('#modalCvipTypeMemberVaildValue').hide();
								$('#modalCvipTypeMemberRegxGrpKey').hide();
								break;
							case 1: case "1": case 2: case "2":
								$(".modalCvipTypeMemberGrp").show();
								$('#modalCvipTypeMemberVaildValue').show();
								$('#modalCvipTypeMemberRegxGrpKey').hide();
								break;
//								$(".modalCvipTypeMemberGrp").show();
//								$('#modalCvipTypeMemberRegxGrpKey').show();
//								$('#modalCvipTypeMemberVaildValue').hide();
//								
//								$.ajax({
//									url: "/protocolFilterSelectList",
//									contentType: "application/json",
//									type: "POST",
//									dataType: "json",
//									error: function(e){
//										console.log("search err : "+e.responseText);
//									},
//									success: function(result){
//										//select box 초기화
//										$("#modalCvipTypeMemberRegxGrpKey").find("option").remove().end().append("<option value=''>선택</option>");
//										
//										var filterData = result.protocolFilterSelectList;
//	
//										var selectVer = data[0].regx_grp_key;
//										
//										$.each(filterData, function(i){
//											if(selectVer == filterData[i].grp_key){
//												$("#modalCvipTypeMemberRegxGrpKey").append("<option value='"+filterData[i].grp_key+"'selected='selected'>"+filterData[i].grp_name+"</option>");
//											} else {
//												$("#modalCvipTypeMemberRegxGrpKey").append("<option value='"+filterData[i].grp_key+"'>"+filterData[i].grp_name+"</option>");
//											}
//										});
//									}
//								});
//								break;
	
							default:
								$(".modalCvipTypeMemberGrp").hide();
								$('#modalCvipTypeMemberVaildValue').hide();
								$('#modalCvipTypeMemberRegxGrpKey').hide();
								break;
						}
						
						$('#modalCvipTypeMemberVaildValue').val(data[0].valid_value);
						//$('#modalCvipTypeMemberRegxGrpKey').val(data[0].regx_grp_key);
						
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
	
	//Frame 삭제 버튼
	$("#frameDeleteBtn").click(function(){
		//필수 값 체크
		var version_idx = $("#selectProtocolVer option:selected").val(),
			frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val();
		
		if(!version_idx || version_idx < 0){
			$(".modalWarnMsg").text("프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Frame 삭제 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			if(!frame_idx) {
				$(".modalWarnMsg").text("CVIP Frame을 선택하세요.");
				$(".modalWarnSubMsg").text("* CVIP Frame 삭제 시 CVIP Frame이 선택되어야 합니다.");
				
				$('#cvipWarnModal').modal('show');
			} else {
				modalMode = 0;
				$(".modalDelSubMsg").text("* 삭제한 CVIP Frame(은/는) 복구하실 수 없습니다.");
				
				$('#cvipDelModal').modal('show');
			}
		}
	});
	
	//Frame Member삭제 버튼
	$("#frameMemDeleteBtn").click(function(){
		//필수 값 체크
		var member_idx = $(":input:radio[name=selectCvipFrameMemberIdx]:checked").val(),
			frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val();

		if(!frame_idx){
			$(".modalWarnMsg").text("CVIP Frame을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Frame Member 삭제 시 CVIP Frame이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			if(!member_idx) {
				$(".modalWarnMsg").text("CVIP Frame Member를 선택하세요.");
				$(".modalWarnSubMsg").text("* CVIP Frame Member 삭제 시 CVIP Frame Member가 선택되어야 합니다.");
				
				$('#cvipWarnModal').modal('show');
			} else {
				modalMode = 1;
				$(".modalDelSubMsg").text("* 삭제한 CVIP Frame Member(은/는) 복구하실 수 없습니다.");
				
				$('#cvipDelModal').modal('show');
			}
		}
	});
	
	//Type 삭제 버튼
	$("#typeDeleteBtn").click(function(){
		//필수 값 체크
		var type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
			frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val();
		
		if(!frame_idx){
			$(".modalWarnMsg").text("CVIP Frame을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Type 삭제 시 CVIP Frame이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			if(!type_idx) {
				$(".modalWarnMsg").text("CVIP Type을 선택하세요.");
				$(".modalWarnSubMsg").text("* CVIP Type 삭제 시 CVIP Type이 선택되어야 합니다.");
				
				$('#cvipWarnModal').modal('show');
			} else {
				modalMode = 2;
				$(".modalDelSubMsg").text("* 삭제한 CVIP Type(은/는) 복구하실 수 없습니다.");
				
				$('#cvipDelModal').modal('show');
			}
		}
	});
	
	//Type Member 삭제 버튼
	$("#typeMemDeleteBtn").click(function(){
		//필수 값 체크
		var type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
			member_idx = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").val();
		
		if(!type_idx){
			$(".modalWarnMsg").text("CVIP Type을 선택하세요.");
			$(".modalWarnSubMsg").text("* CVIP Type Member 삭제 시 CVIP Type이 선택되어야 합니다.");
			
			$('#cvipWarnModal').modal('show');
		} else {
			if(!member_idx) {
				$(".modalWarnMsg").text("CVIP Type Member를 선택하세요.");
				$(".modalWarnSubMsg").text("* 삭제 시 CVIP Type Member가 선택되어야 합니다.");

				$('#cvipWarnModal').modal('show');
			} else {
				modalMode = 3;
				$(".modalDelSubMsg").text("* 삭제한 CVIP Type Member(은/는) 복구하실 수 없습니다.");
				
				$('#cvipDelModal').modal('show');
			}
		}
	});

	//동기화 버튼
	$("#cvipSynctBtn").click(function(){
		$('#cvipSyncModal').modal('show');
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

	// Type Member Modal > Type change event
	$("#modalCvipTypeMemberColType").change(function(){
		var CvipTypeMemberColType = $("#modalCvipTypeMemberColType option:selected").val();
		var lenArray = [];
		var typeArray = [];
		
		switch (CvipTypeMemberColType) {
			case 1: case "1": case 7: case "7":
				lenArray = [1,2,4,8];
				typeArray = ["None", "List"];
				
				$("#modalCvipTypeMemberColLen").show();
				$("#modalCvipTypeMemberColLenInput").hide();
				$("#modalCvipTypeMemberColLen").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalCvipTypeMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var i = 0; i < lenArray.length; i++) {
					$("#modalCvipTypeMemberColLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
				}
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipTypeMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipTypeMemberEndianGrp").show();
				$('#modalCvipTypeMemberEndian').show();
				break;
			case 2: case "2":
				lenArray = [4];
				typeArray = ["None", "List"];
				
				$("#modalCvipTypeMemberColLen").show();
				$("#modalCvipTypeMemberColLenInput").hide();
				$("#modalCvipTypeMemberColLen").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalCvipTypeMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var i = 0; i < lenArray.length; i++) {
					$("#modalCvipTypeMemberColLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
				}
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipTypeMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipTypeMemberEndianGrp").show();
				$('#modalCvipTypeMemberEndian').show();
				break;
			case 3: case "3":
				lenArray = [8];
				typeArray = ["None", "List"];
				
				$("#modalCvipTypeMemberColLen").show();
				$("#modalCvipTypeMemberColLenInput").hide();
				$("#modalCvipTypeMemberColLen").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalCvipTypeMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var i = 0; i < lenArray.length; i++) {
					$("#modalCvipTypeMemberColLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
				}
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipTypeMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipTypeMemberEndianGrp").show();
				$('#modalCvipTypeMemberEndian').show();
				break;
			case 4: case "4":
				typeArray = ["None", "List", "Regx"];
				
				$("#modalCvipTypeMemberColLen").val("");
				$("#modalCvipTypeMemberColLen").hide();
				$("#modalCvipTypeMemberColLenInput").show();
				$("#modalCvipTypeMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipTypeMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipTypeMemberEndianGrp").hide();
				$('#modalCvipTypeMemberEndian').hide();
				break;
			case 5: case "5":case 8: case "8":
				typeArray = ["None", "List"];
				
				$("#modalCvipTypeMemberColLen").val("");
				$("#modalCvipTypeMemberColLen").hide();
				$("#modalCvipTypeMemberColLenInput").show();
				$("#modalCvipTypeMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipTypeMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipTypeMemberEndianGrp").hide();
				$('#modalCvipTypeMemberEndian').hide();
				break;
			case 6: case "6":
				typeArray = ["None", "List"];
				
				$("#modalCvipTypeMemberColLen").val("");
				$("#modalCvipTypeMemberColLen").hide();
				$("#modalCvipTypeMemberColLenInput").show();
				$("#modalCvipTypeMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipTypeMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipTypeMemberEndianGrp").hide();
				$('#modalCvipTypeMemberEndian').hide();
				break;
			case 11: case "11":
				lenArray = [1,2,4,8];
				typeArray = ["None", "List"];
				
				$("#modalCvipTypeMemberColLen").show();
				$("#modalCvipTypeMemberColLenInput").hide();
				$("#modalCvipTypeMemberColLen").find("option").remove().end().append("<option value=''>선택</option>");
				$("#modalCvipTypeMemberVaildType").find("option").remove().end().append("<option value=''>선택</option>");
				
				for (var i = 0; i < lenArray.length; i++) {
					$("#modalCvipTypeMemberColLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
				}
				
				for (var j = 0; j < typeArray.length; j++) {
					$("#modalCvipTypeMemberVaildType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
				}
				
				$(".modalCvipTypeMemberEndianGrp").show();
				$('#modalCvipTypeMemberEndian').show();
				break;
		}
	});
	
	$("#modalCvipTypeMemberVaildType").change(function(){
		var CvipTypeMember = $("#modalCvipTypeMemberVaildType option:selected").val();
		
		switch (CvipTypeMember) {
		case 0: case "0":
			$(".modalCvipTypeMemberGrp").hide();
			$('#modalCvipTypeMemberVaildValue').hide();
			$('#modalCvipTypeMemberRegxGrpKey').hide();
			break;
		case 1: case "1": case 2: case "2":
			$(".modalCvipTypeMemberGrp").show();
			$('#modalCvipTypeMemberVaildValue').show();
			$('#modalCvipTypeMemberRegxGrpKey').hide();
			break;
//		case 2: case "2":
//			$(".modalCvipTypeMemberGrp").show();
//			$('#modalCvipTypeMemberRegxGrpKey').show();
//			$('#modalCvipTypeMemberVaildValue').hide();
//			
//			$.ajax({
//				url: "/protocolFilterSelectList",
//				contentType: "application/json",
//				type: "POST",
//				dataType: "json",
//				error: function(e){
//					console.log("search err : "+e.responseText);
//				},
//				success: function(result){
//					//select box 초기화
//					$("#modalCvipTypeMemberRegxGrpKey").find("option").remove().end().append("<option value=''>선택</option>");
//					
//					var filterData = result.protocolFilterSelectList;
//					
//					var selectVer = $("#modalCvipTypeMemberRegxGrpKey").val();
//					
//					$.each(filterData, function(i){
//						if(selectVer == filterData[i].grp_key){
//							$("#modalCvipTypeMemberRegxGrpKey").append("<option value='"+filterData[i].grp_key+"'selected='selected'>"+filterData[i].grp_name+"</option>");
//						} else {
//							$("#modalCvipTypeMemberRegxGrpKey").append("<option value='"+filterData[i].grp_key+"'>"+filterData[i].grp_name+"</option>");
//						}
//					});
//				}
//			});
//			break;
			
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
//			case 2: case "2":
//				$(".modalCvipFrameMemberGrp").show();
//				$('#modalCvipFrameMemberRegxGrpKey').show();
//				$('#modalCvipFrameMemberVaildValue').hide();
//				
//				$.ajax({
//					url: "/protocolFilterSelectList",
//					contentType: "application/json",
//					type: "POST",
//					dataType: "json",
//					error: function(e){
//						console.log("search err : "+e.responseText);
//					},
//					success: function(result){
//						//select box 초기화
//						$("#modalCvipFrameMemberRegxGrpKey").find("option").remove().end().append("<option value=''>선택</option>");
//						
//						var filterData = result.protocolFilterSelectList;
//	
//						var selectVer = $("#modalCvipFrameMemberRegxGrpKey").val();
//						
//						$.each(filterData, function(i){
//							if(selectVer == filterData[i].grp_key){
//								$("#modalCvipFrameMemberRegxGrpKey").append("<option value='"+filterData[i].grp_key+"'selected='selected'>"+filterData[i].grp_name+"</option>");
//							} else {
//								$("#modalCvipFrameMemberRegxGrpKey").append("<option value='"+filterData[i].grp_key+"'>"+filterData[i].grp_name+"</option>");
//							}
//						});
//					}
//				});
//				break;
			default:
				$(".modalCvipFrameMemberGrp").hide();
				$('#modalCvipFrameMemberVaildValue').hide();
				$('#modalCvipFrameMemberRegxGrpKey').hide();
				break;
		}
	});
});

function search() {
	var form = document.getElementById("cvipForm");

	form.submit();

	return false;
}

function doExcel() {
	var form = document.getElementById("cvipForm");
	
	form.action = "/cvipExcel";
	
	form.submit();

	return false;
}

//Frame 등록/수정 모달
function modalFrameRegistBtn(){
	var version_idx = $("#selectProtocolVer option:selected").val(),
		frame_idx = $('#modalCvipFrameIdx').val(),
		len_col_no = $("#modalCvipFrameLenColNo").val(),
		type_col_no = $("#modalCvipFrameTypeColNo").val(),
		cnt_col_no = $("#modalCvipFrameCntColNo").val(),
		frame_head_size = $("#modalCvipFrameHeadSize").val(),
		frame_memb_check = ($("input:checkbox[name=modalCvipFrameMemberCheck]").is(":checked") == true) ? 1 : 0,
		typeh_memb_check = ($("input:checkbox[name=modalCvipFrameTypeHeaderMemberCheck]").is(":checked") == true) ? 1 : 0,
		typeb_memb_check = ($("input:checkbox[name=modalCvipFrameTypeBodyMemberCheck]").is(":checked") == true) ? 1 : 0,
		minus_len = $("#modalCvipMinusLen").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		msg = "CVIP Frame "+mode_text+" : Len col no = "+len_col_no+", Type col no = "+type_col_no+", Cnt col no = "+cnt_col_no+", Minus Len = "+minus_len;
	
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
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalWarnText").show();
		$(".modalWarnText > span").text(retObj.msg);
		
		return;
    }
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipFrameRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert("등록에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("등록에 성공하였습니다.");
			   		searchType("cvipForm", "frame", Number(frame_idx));
			   	} else {
			   		alert("등록에 실패하였습니다.");
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipFrameModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("modify err : "+e.responseText);
				alert("수정에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("수정에 성공하였습니다.");
			   		searchType("cvipForm", "frame", Number(frame_idx));
			   	} else {
			   		alert("수정에 실패하였습니다.");
			   	}
			}
		});
	}
}

//Frame Member 등록/수정 모달
function modalFrameMemberRegistBtn(){
	var allow_text;
	var frame_idx = $("#modalCvipFrameMemberFrameIdx").val(), 
		member_idx = $("#modalCvipFrameMemberIdx").val(),
		col_no = $("#modalCvipFrameMemberColNo").val(),
		col_name = $("#modalCvipFrameMemberColName").val(),
		col_type = $("#modalCvipFrameMemberColType option:selected").val(),
		col_len = ($("#modalCvipFrameMemberColLen").val() == "") ? $("#modalCvipFrameMemberColLenInput").val() : $("#modalCvipFrameMemberColLen option:selected").val(),
		valid_type = $("#modalCvipFrameMemberVaildType option:selected").val(),
		valid_value = ($("#modalCvipFrameMemberVaildType option:selected").val() == 0) ? "" : $("#modalCvipFrameMemberVaildValue").val(),
		//regx_grp_key = $("#modalCvipFrameMemberRegxGrpKey option:selected").val(),
		allow = $("#modalCvipFrameMemberAllow option:selected").val(),
		endian = $("#modalCvipFrameMemberEndian option:selected").val(),
		note = $("#modalCvipFrameMemberNote").val(),
		mode_text = (mode < 1) ? "등록" : "수정";
	
	if(allow == 0){ allow_text = "미사용"; } else if (allow == 1){ allow_text = "허용"; } else { allow_text = "차단"; }
	
	var	msg = "CVIP Frame Member "+mode_text+" : No = "+col_no+", Name = "+col_name+", Type = "+col_type+", 길이 = "+col_len+", 필터 타입 = "+valid_type+", 필터 값 ="+valid_value+", 허용여부 ="+allow_text+", Endian ="+endian+", 비고 ="+note;
	
	var dataObj = {
			member_idx: Number(member_idx),
			type_idx: Number(type_idx),
			frame_idx: Number(frame_idx),
			col_no: Number(col_no),
			col_name: col_name,
			col_type: Number(col_type),
			col_len: Number(col_len),
			valid_type: Number(valid_type),
			valid_value: valid_value,
			//regx_grp_key: Number(regx_grp_key),
			allow: Number(allow),
			endian: Number(endian),
			note: note,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NO_PATTERN", value : col_no, min:1, max:2, text:"No" },
		{ key : "TEXT_PATTERN", value : col_name, min:2, max:32, text:"Name" },
		{ key : "NUM", value : col_type, min:1, max:2, text:"Type" },
		{ key : "NUM", value : col_len, min:1, max:10, text:"길이" },
		{ key : "NUM", value : valid_type, min:1, max:2, text:"필터 타입" },
		{ key : "TEXT02_PATTERN", value : valid_value, required:false, min:1, max:64, text:"필터 값" },
//		{ key : "NUM", value : regx_grp_key, required:false, min:1, max:256, text:"필터 값" },
		{ key : "NUM", value : allow, min:1, max:2, text:"허용여부" },
		{ key : "NUM", value : endian, required:false, min:1, max:2, text:"Endian" },
		{ key : "TEXT_PATTERN", value : note, required:false, min:2, max:256, text:"비고" }
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalFrameMemberWarnText").show();
		$(".modalFrameMemberWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalFrameMemberWarnText").show();
		$(".modalFrameMemberWarnText > span").text(retObj.msg);
		
		return;
    }
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipFrameMemberRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert("등록에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if(result == "success"){
					alert("등록에 성공하였습니다.");
					searchType("cvipForm", "frame", Number(frame_idx));
				} else {
					alert("등록에 실패하였습니다.");
				}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipFrameMemberModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("modify err : "+e.responseText);
				alert("수정에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if(result == "success"){
					alert("수정에 성공하였습니다.");
					searchType("cvipForm", "frame", Number(frame_idx));
				} else {
					alert("수정에 실패하였습니다.");
				}
			}
		});
	}
}

//Type 등록/수정 모달
function modalTypeRegistBtn(){
	var type_idx = $("#modalCvipTypeIdx2").val(),
		frame_idx = $('#modalCvipTypeFrameIdx').val(),
		len_col_no = $("#modalCvipTypeLenColNo").val(),
		type_col_no = $("#modalCvipTypeColNo").val(),
		type_value = $("#modalCvipTypeValue").val(),
		head_repeat = $("#modalCvipTypeHeadRepeat option:selected").val(),
		body_repeat = $("#modalCvipTypeBodyRepeat option:selected").val(),
		minus_len = $("#modalCvipTypeMinusLen").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		msg = "CVIP Type "+mode_text+" : Len col no = "+len_col_no+", Type col no = "+type_col_no+", Type value = "+type_value+", Head repeat = "+head_repeat+", Body repeat = "+body_repeat+", Minus Len = "+minus_len;
	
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
		{ key : "NUM", value : len_col_no, min:1, max:10, text:"Len col no" },
		{ key : "NUM", value : type_col_no, min:1, max: 10, text:"Type col no" },
		{ key : "TYPE_PATTERN", value : type_value, min:1, max:32, text:"Type value" },
		{ key : "NUM", value : head_repeat, min:1, max:10, text:"Head repeat" },
		{ key : "NUM", value : body_repeat, min:1, max:10, text:"Body repeat" },
		{ key : "NUM", value : minus_len, min:1, max:10, text:"Minus Len" }
	 ];
	
	var retObj = nullChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalTypeWarnText").show();
		$(".modalTypeWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	retObj = validChk(objArr);
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalTypeWarnText").show();
		$(".modalTypeWarnText > span").text(retObj.msg);
		
		return;
    }
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipTypeRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert("등록에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("등록에 성공하였습니다.");
			   		searchType("cvipForm", "frame", Number(frame_idx));
			   	} else {
			   		alert("등록에 실패하였습니다.");
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipTypeModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("modify err : "+e.responseText);
				alert("수정에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("수정에 성공하였습니다.");
			   		searchType("cvipForm", "frame", Number(frame_idx));
			   	} else {
			   		alert("수정에 실패하였습니다.");
			   	}
			}
		});
	}
}

//Type Member 등록/수정 모달
function modalTypeMemRegistBtn(){
	var allow_text;
	var frame_idx = $("#selectCvipFrameIdx").val();
	var type_idx = $("#modalCvipMemberTypeIdx").val(), 
		member_idx = $("#modalCvipTypeMemberIdx").val(),
		col_kind = $("#modalCvipTypeMemberColKind option:selected").val(),
		col_no = $("#modalCvipTypeMemberColNo").val(),
		col_name = $("#modalCvipTypeMemberColName").val(),
		col_type = $("#modalCvipTypeMemberColType option:selected").val(),
		col_len = ($("#modalCvipTypeMemberColLen").val() == "" || $("#modalCvipTypeMemberColLen").val() == null) ? $("#modalCvipTypeMemberColLenInput").val() : $("#modalCvipTypeMemberColLen option:selected").val(),
		valid_type = $("#modalCvipTypeMemberVaildType option:selected").val(),
		valid_value = ($("#modalCvipTypeMemberVaildType option:selected").val() == 0) ? "" : $("#modalCvipTypeMemberVaildValue").val(),
		//regx_grp_key = $("#modalCvipTypeMemberRegxGrpKey").val(),
		allow = $("#modalCvipTypeMemberAllow option:selected").val(),
		endian = $("#modalCvipTypeMemberEndian option:selected").val(),
		note = $("#modalCvipTypeMemberNote").val(),
		kind_text = (col_kind < 1) ? "body" : "header",
		mode_text = (mode < 1) ? "등록" : "수정";
	
	if(allow == 0){ allow_text = "미사용"; } else if (allow == 1){ allow_text = "허용"; } else { allow_text = "차단"; }
	
	var	msg = "CVIP Type Member "+mode_text+" : 구분 = "+kind_text+", No = "+col_no+", Name = "+col_name+", Type = "+col_type+", 길이 = "+col_len+", 필터 타입 = "+valid_type+", 필터 값 = "+valid_value+", 허용여부 = "+allow_text+", Endian = "+endian+", 비고 = "+note;
	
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
			//regx_grp_key: Number(regx_grp_key),
			allow: Number(allow),
			endian: Number(endian),
			note: note,
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : col_kind, min:1, max:32, text:"구분" },
		{ key : "NO_PATTERN", value : col_no, min:1, max:10, text:"No" },
		{ key : "TEXT_PATTERN", value : col_name, min:2, max:32, text:"Name" },
		{ key : "NUM", value : col_type, min:1, max:2, text:"Type" },
		{ key : "NUM", value : col_len, min:1, max:10, text:"길이" },
		{ key : "NUM", value : valid_type, min:1, max:2, text:"필터 타입" },
		{ key : "TEXT02_PATTERN", value : valid_value, required:false, min:1, max:64, text:"필터 값" },
//		{ key : "NUM", value : regx_grp_key, required:false, min:1, max:256, text:"필터 값" },
		{ key : "NUM", value : allow, min:1, max:2, text:"허용여부" },
		{ key : "NUM", value : endian, required:false, min:1, max:2, text:"Endian" },
		{ key : "TEXT_PATTERN", value : note, required:false, min:2, max:256, text:"비고" }
	 ];
	
	var objArr2 = [
		{ key : "NUM", value : col_kind, min:1, max:32, text:"구분" },
		{ key : "NO_PATTERN", value : col_no, min:1, max:10, text:"No" },
		{ key : "TEXT_PATTERN", value : col_name, min:2, max:32, text:"Name" },
		{ key : "NUM", value : col_type, min:1, max:2, text:"Type" },
		{ key : "NUM", value : col_len, min:1, max:10, text:"길이" },
		{ key : "NUM", value : valid_type, min:1, max:2, text:"필터 타입" },
		{ key : "TEXT02_PATTERN", value : valid_value, min:1, max:64, text:"필터 값" },
//		{ key : "NUM", value : regx_grp_key, required:false, min:1, max:256, text:"필터 값" },
		{ key : "NUM", value : allow, min:1, max:2, text:"허용여부" },
		{ key : "NUM", value : endian, required:false, min:1, max:2, text:"Endian" },
		{ key : "TEXT_PATTERN", value : note, required:false, min:2, max:256, text:"비고" }
		];
	
	
	if(valid_type > 0) {
		var retObj = nullChk(objArr2);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
			
			$(".modalTypeMemberWarnText").show();
			$(".modalTypeMemberWarnText > span").text(retObj.msg);
			
			return;
		}
		
		retObj = validChk(objArr2);
		//유효성 검사
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalTypeMemberWarnText").show();
			$(".modalTypeMemberWarnText > span").text(retObj.msg);
			
			return;
	    }
	} else {
		var retObj = nullChk(objArr);
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
			
			$(".modalTypeMemberWarnText").show();
			$(".modalTypeMemberWarnText > span").text(retObj.msg);
			
			return;
		}
		
		retObj = validChk(objArr);
		//유효성 검사
		if (!retObj.ret){
			event.stopPropagation();
	        event.preventDefault();
	        
			$(".modalTypeMemberWarnText").show();
			$(".modalTypeMemberWarnText > span").text(retObj.msg);
			
			return;
	    }
	}
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipTypeMemberRegist",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("regist err : "+e.responseText);
				alert("등록에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if(result == "success"){
					alert("등록에 성공하였습니다.");
					searchType("cvipForm", "typeMember", Number(frame_idx), Number(type_idx));
				} else {
					alert("등록에 실패하였습니다.");
				}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipTypeMemberModify",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("modify err : "+e.responseText);
				alert("수정에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
				var result = myJObject.result;
				
				if(result == "success"){
					alert("수정에 성공하였습니다.");
					searchType("cvipForm", "typeMember", Number(frame_idx), Number(type_idx));
				} else {
					alert("수정에 실패하였습니다.");
				}
			}
		});
	}
}

//삭제 모달
function modalDeleteBtn(){
	var frameIdx = $(":input:radio[name=selectCvipFrameIdx]:checked").val();
	
	switch (modalMode) {
	case 0: case "0":
		//Frame 삭제
		var version_idx = $("#selectProtocolVer option:selected").val(),
			idx = $(":input:radio[name=selectCvipFrameIdx]:checked").parent().parent().children().eq(1).text(),
			msg = "CVIP Frame 삭제 : No = "+idx;
		
		var dataObj = {
				frame_idx: Number(frameIdx),
				version_idx: Number(version_idx),
				msg: msg
		}
			
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipFrameDelete",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("delete err : "+e.responseText);
				alert("삭제에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("삭제에 성공하였습니다.");
			   		searchType("cvipForm", "frame", null);
			   	} else {
			   		alert("삭제에 실패하였습니다.");
			   	}
			}
		});
		break;
	case 1: case "1":
		//Frame Member 삭제
		var frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val(),
			member_idx = $(":input:radio[name=selectCvipFrameMemberIdx]:checked").val(),
			idx = $(":input:radio[name=selectCvipFrameMemberIdx]:checked").parent().parent().children().eq(2).text(),
			msg = "CVIP Frame Member 삭제 : No = "+idx;
		
		var dataObj = {
				frame_idx: Number(frameIdx),
				member_idx: Number(member_idx),
				msg: msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipFrameMemberDelete",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("delete err : "+e.responseText);
				alert("삭제에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("삭제에 성공하였습니다.");
			   		searchType("cvipForm", "frame", Number(frameIdx));
			   	} else {
			   		alert("삭제에 실패하였습니다.");
			   	}
			}
		});
		break;
	case 2: case "2":
		//Type 삭제
		var frame_idx = $(":input:radio[name=selectCvipFrameIdx]:checked").val(),
			type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
			idx = $(":input:radio[name=selectCvipTypeIdx]:checked").parent().parent().children().eq(1).text(),
			msg = "CVIP Type 삭제 : No = "+idx;
		
		var dataObj = {
				frame_idx: Number(frameIdx),
				type_idx: Number(type_idx),
				msg: msg
		}
			
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipTypeDelete",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("delete err : "+e.responseText);
				alert("삭제에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("삭제에 성공하였습니다.");
			   		searchType("cvipForm", "frame", Number(frameIdx));
			   	} else {
			   		alert("삭제에 실패하였습니다.");
			   	}
			}
		});
		break;
	case 3: case "3":
		//Type Member 삭제
		var type_idx = $(":input:radio[name=selectCvipTypeIdx]:checked").val(),
			member_idx = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").val(),
			col_kind = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").parent().parent().children().eq(1).text(),
			idx = $(":input:radio[name=selectCvipTypeMemberIdx]:checked").parent().parent().children().eq(3).text(),
			msg = "CVIP Type Member 삭제 : No = "+idx;
		
		var dataObj = {
				type_idx: Number(type_idx),
				member_idx: Number(member_idx),
				col_kind: (col_kind == "header") ? 1 : 2,
				msg: msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/cvipTypeMemberDelete",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("delete err : "+e.responseText);
				alert("삭제에 실패하였습니다.");
			},
			success: function(responseData) {
				var myJObject = eval(responseData);
			    var result = myJObject.result;
			    
			   	if(result == "success"){
			   		alert("삭제에 성공하였습니다.");
			   		searchType("cvipForm", "typeMember", Number(frameIdx), Number(type_idx));
			   	} else {
			   		alert("삭제에 실패하였습니다.");
			   	}
			}
		});
		break;
	}
}

//기동/정지 모달
function modalSyncBtn(){
	var msg = "CVIP 동기화 요청";
	
	var dataObj = {
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/cvipSync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("cvipSync err : "+e.responseText);
			alert("동기화 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert("동기화 요청에 성공하였습니다.");
				searchType("cvipForm", "type", null);
			} else {
				alert("동기화 요청에 실패하였습니다. Result >> "+result);
			}
		}
	});
}

//프로토콜 버전 SelectBox
function setProtocolVerBox(selectChk) {
	var dataObj = {
			protocol: selectChk
	}
	
	$.ajax({
		url: "/cvipProtocolVerSelectList",
		contentType: "application/json",
		data: JSON.stringify(dataObj),
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
			document.getElementById("protocol").value = $("#selectProtocol option:selected").val();
			
			//select box 초기화
			$("#selectProtocolVer").find("option").remove().end().append("<option value='-1'>선택</option>");
			
			var protocolData = result.protocolVerSelectList;
			
			var selectVer = $("#selectProtocolVerValue").val();
			
			$.each(protocolData, function(i){
				if(selectVer == protocolData[i].version){
					$("#selectProtocolVer").append("<option value='"+protocolData[i].version_idx+"'selected='selected'>"+protocolData[i].version+"</option>");
				} else {
					$("#selectProtocolVer").append("<option value='"+protocolData[i].version_idx+"'>"+protocolData[i].version+"</option>");
				}
			});
		}
	});
}

function searchType(formName, type, frame_idx, type_idx){
	var version_idx = $("#selectProtocolVer option:selected").val();
	
	var form = document.getElementById(formName);
	document.getElementById("version_idx").value = version_idx;
	document.getElementById("type").value = type;
	if ( frame_idx != null){
		document.getElementById("frame_idx").value = frame_idx;
	}
	if( type_idx > 0){
		document.getElementById("type_idx").value = type_idx;
	}
	
	form.submit();
}


//모달 초기화
function modalClear(){
	mode = 0;
	
	$("#modalFrameRegistBtn").text("등록");
	
	$('#modalCvipFrameLenColNo').val("");
	$('#modalCvipFrameTypeColNo').val("");
	$('#modalCvipFrameCntColNo').val("");
	$('#modalCvipFrameHeadSize').val("");
	$('#modalCvipFrameIdx').val("");
	$('#modalCvipMinusLen').val("");
	
	$("#modalFrameMemberRegistBtn").text("등록");
	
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
	
	$("#modalTypeRegistBtn").text("등록");
	
	$('#modalCvipTypeLenColNo').val("");
	$('#modalCvipTypeColNo').val("");
	$('#modalCvipTypeValue').val("");
	$('#modalCvipTypeHeadSize').val("");
	$('#modalCvipTypeHeadRepeat').val("");
	$('#modalCvipTypeBodySize').val("");
	$('#modalCvipTypeBodyRepeat').val("");
	$('#modalCvipTypeFrameIdx').val("");
	$('#modalCvipTypeIdx2').val("");
	$('#modalCvipTypeMinusLen').val("");
	
	$("#modalTypeMemRegistBtn").text("등록");
	
	$('#modalCvipTypeMemberColKind').val("");
	$('#modalCvipTypeMemberColNo').val("");
	$('#modalCvipTypeMemberColName').val("");
	$('#modalCvipTypeMemberColType').val("");
	$('#modalCvipTypeMemberColLen').val("");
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
	$("#modalCvipTypeMemberColLenInput").hide();
}