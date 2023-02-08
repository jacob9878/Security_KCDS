//0: 등록, 1: 수정
var mode = 0;
//1: header, 2: body
var modalMode = 0;

$(function() {
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	var type_idx = document.getElementById("type_idx").value;
		selectRow("selectProtocolTypeIdx", type_idx);
	
	$.ajax({
		url: "/protocolVerSelectList",
		contentType: "application/json",
		type: "POST",
		dataType: "json",
		error: function(e){
			console.log("search err : "+e.responseText);
		},
		success: function(result){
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
	
	//Raws Type List
	$("#selectProtocolVer").change(function(){
		searchType("protocolForm", "type", null);
	});

	//RAWS Header/Body List
	$("#rawsTypeTable > tbody > tr").click(function(){
		searchType("protocolForm", "headerbody", this.children[0].children[0].value);
	});

	//Type 등록 버튼
	$("#typeRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectProtocolVer option:selected").val();
		
		if(!selectChk || selectChk < 0){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* RAWS TYPE 등록 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			modalClear();
			$(".modal-title").text("Type 등록");
			
			$('#protocolTypeModal').modal('show');
		}
	});

	//Header 등록 버튼
	$("#headerRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectProtocolTypeIdx]:checked").val(); 
		
		if(!selectChk){
			$(".modalWarnMsg").text("RAWS TYPE을 선택하세요.");
			$(".modalWarnSubMsg").text("* Header 등록 시 RAWS TYPE이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			modalClear();
			modalMode = 1;
			$('#modalProtocolTypeIdx2').val(selectChk);
			$(".modal-title").text("Header 등록");
			
			$('#protocolHeaderBodyModal').modal('show');
		}
	});

	//Body 등록 버튼
	$("#bodyRegistBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectProtocolTypeIdx]:checked").val(); 
		
		if(!selectChk){
			$(".modalWarnMsg").text("RAWS TYPE을 선택하세요.");
			$(".modalWarnSubMsg").text("* Body 등록 시 RAWS TYPE이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			modalClear();
			modalMode = 2;
			$(".modal-title").text("Body 등록");
			$('#modalProtocolTypeIdx2').val(selectChk);
			
			$('#protocolHeaderBodyModal').modal('show');
		}
	});

	//Type 수정 버튼
	$("#typeModifyBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectProtocolVer option:selected").val(),
			rawsTypeIdx = $(":input:radio[name=selectProtocolTypeIdx]:checked").val(),
			version_idx = $("#selectProtocolVer option:selected").val();
		
		var dataObj = {
				type_idx: Number(rawsTypeIdx),
				version_idx: Number(version_idx)
		}
		
		if(!selectChk){
			$(".modalWarnMsg").text("* 프로토콜 버전을 선택하세요.");
			$(".modalWarnSubMsg").text("* RAWS TYPE 수정 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			if(!rawsTypeIdx){
				$(".modalWarnMsg").text("* RAWS TYPE을 선택하세요.");
				$(".modalWarnSubMsg").text("* RAWS TYPE 수정 시 RAWS TYPE이 선택되어야 합니다.");
				
				$('#protocolWarnModal').modal('show');
			} else {
				$.ajax({
					url: "/protocolModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("protocolModifyView err : "+e.responseText);
					},
					success: function(data){
						mode = 1;
						
						$(".modal-title").text("Type 수정");
						$("#modalTypeRegistBtn").text("수정");
						
						$('#modalProtocolTypeHeaderSize').val(data[0].header_size);
						$('#modalProtocolTypeLenColNo').val(data[0].len_col_no);
						$('#modalProtocolTypeColNo').val(data[0].type_col_no);
						$('#modalProtocolTypeValue').val(data[0].type_value);
						
						$('#modalProtocolTypeBodySize').val(data[0].body_size);
						$('#modalProtocolTypeIdx').val(data[0].type_idx);
					},
					complete: function(response, textStatus) {
						$(".modalWarnText").hide();
						$('#protocolTypeModal').modal('show');
					}
				});
			}
		}
	});

	//Header 수정 버튼
	$("#headerModifyBtn").click(function(){
		//필수 값 체크
		var rawsTypeIdx = $("input:radio[name=selectProtocolTypeIdx]:checked").val(),
			member_idx = $("input:radio[name=selectProtocolMemberIdx]:checked").val();
		
		var dataObj = {
				type_idx: Number(rawsTypeIdx),
				member_idx: Number(member_idx)
		}
		
		if(!rawsTypeIdx){
			$(".modalWarnMsg").text("RAWS TYPE을 선택하세요.");
			$(".modalWarnSubMsg").text("* Header 수정 시 RAWS TYPE이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			if(!member_idx){
				$(".modalWarnMsg").text("Header를 선택하세요.");
				$(".modalWarnSubMsg").text("* Header 수정 시 Header가 선택되어야 합니다.");
				
				$('#protocolWarnModal').modal('show');
			} else {
				$.ajax({
					url: "/protocolHeaderBodyModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("protocolHeaderBodyModifyView err : "+e.responseText);
					},
					success: function(data){
						mode = 1;
						modalMode = 1;
						
						$(".modal-title").text("Header 수정");
						$("#modalRegistBtn").text("수정");
						
						$('#modalProtocolHeaderBodyType').val(data[0].col_type).prop("selected", true);
						
						switch (data[0].col_type) {
							case 1: case 2: case 3:
								$('#modalProtocolHeaderBodyLen').show();
								$('#modalProtocolHeaderBodyLen').val(data[0].col_len).prop("selected", true);
								$('#modalProtocolHeaderBodyLenInput').hide();
								break;
						
							case 4: case 5:
								$('#modalProtocolHeaderBodyLen').hide();
								$('#modalProtocolHeaderBodyLenInput').show();
								$('#modalProtocolHeaderBodyLenInput').val(data[0].col_len);
								break;
						}
						
						$('#modalProtocolHeaderBodyName').val(data[0].col_name);
						$('#modalProtocolHeaderBodyValidType').val(data[0].valid_type).prop("selected", true);
						
						switch (data[0].valid_type) {
							case 0:
								$(".modalProtocolFilterGrp").hide();
								$("#modalProtocolHeaderBodyGrpKey").hide();
								$("#modalProtocolHeaderBodyValue").hide();
								$('#modalProtocolHeaderBodyValue').val("");
								break;
								
							case 1:
								$(".modalProtocolFilterGrp").show();
								$("#modalProtocolHeaderBodyGrpKey").hide();
								$("#modalProtocolHeaderBodyValue").show();
								
								$('#modalProtocolHeaderBodyValue').val(data[0].valid_value);
								
								break;
								
							case 2:
								$(".modalProtocolFilterGrp").show();
								$("#modalProtocolHeaderBodyGrpKey").show();
								$("#modalProtocolHeaderBodyValue").hide();
								$('#modalProtocolHeaderBodyValue').val("");
								
								$.ajax({
									url: "/protocolFilterSelectList",
									contentType: "application/json",
									type: "POST",
									dataType: "json",
									error: function(e){
										console.log("search err : "+e.responseText);
									},
									success: function(result){
										//select box 초기화
										$("#modalProtocolHeaderBodyGrpKey").find("option").remove().end().append("<option value=''>선택</option>");
										
										var filterData = result.protocolFilterSelectList;

										var selectVer = data[0].regx_grp_key;
										
										$.each(filterData, function(i){
											if(selectVer == filterData[i].grp_key){
												$("#modalProtocolHeaderBodyGrpKey").append("<option value='"+filterData[i].grp_key+"'selected='selected'>"+filterData[i].grp_name+"</option>");
											} else {
												$("#modalProtocolHeaderBodyGrpKey").append("<option value='"+filterData[i].grp_key+"'>"+filterData[i].grp_name+"</option>");
											}
										});
									}
								});
								
								break;
						}
						
						if(data[0].allow != 2) {
							$('#modalProtocolHeaderBodyAllow').prop("checked", true);
						} else {
							$('#modalProtocolHeaderBodyAllow').prop("checked", false);
						}
						
						$('#modalProtocolTypeIdx2').val(data[0].type_idx);
						$('#modalProtocolHeaderBodyMemberIdx').val(data[0].member_idx);
					},
					complete: function(response, textStatus) {
						$(".modalHeaderBodyWarnText").hide();
						$('#protocolHeaderBodyModal').modal('show');
					}
				});
			}
		}
	});

	//Body 수정 버튼
	$("#bodyModifyBtn").click(function(){
		//필수 값 체크
		var rawsTypeIdx = $("input:radio[name=selectProtocolTypeIdx]:checked").val(),
			member_idx = $("input:radio[name=selectProtocolMemberIdx]:checked").val();
		
		var dataObj = {
				type_idx: Number(rawsTypeIdx),
				member_idx: Number(member_idx)
		}
		
		if(!rawsTypeIdx){
			$(".modalWarnMsg").text("RAWS TYPE을 선택하세요.");
			$(".modalWarnSubMsg").text("* Body 수정 시 RAWS TYPE이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			if(!member_idx){
				$(".modalWarnMsg").text("Body를 선택하세요.");
				$(".modalWarnSubMsg").text("* Body 수정 시 Body가 선택되어야 합니다.");
				
				$('#protocolWarnModal').modal('show');
			} else {
				$.ajax({
					url: "/protocolHeaderBodyModifyView",
					contentType: "application/json; charset=utf-8",
					data: JSON.stringify(dataObj),
					type: "POST",
					error: function(e){
						console.log("protocolHeaderBodyModifyView err : "+e.responseText);
					},
					success: function(data){
						mode = 1;
						modalMode = 2;
						
						$(".modal-title").text("Body 수정");
						$("#modalRegistBtn").text("수정");
						
						$('#modalProtocolHeaderBodyType').val(data[0].col_type).prop("selected", true);
						
						switch (data[0].col_type) {
							case 1: case 2: case 3:
								$('#modalProtocolHeaderBodyLen').show();
								$('#modalProtocolHeaderBodyLen').val(data[0].col_len).prop("selected", true);
								$('#modalProtocolHeaderBodyLenInput').hide();
								break;
						
							case 4: case 5:
								$('#modalProtocolHeaderBodyLen').hide();
								$('#modalProtocolHeaderBodyLenInput').show();
								$('#modalProtocolHeaderBodyLenInput').val(data[0].col_len);
								break;
						}
						
						$('#modalProtocolHeaderBodyLenInput').val(data[0].col_len);
						$('#modalProtocolHeaderBodyName').val(data[0].col_name);
						$('#modalProtocolHeaderBodyValidType').val(data[0].valid_type).prop("selected", true);
						
						switch (data[0].valid_type) {
						case 0:
							$(".modalProtocolFilterGrp").hide();
							$("#modalProtocolHeaderBodyGrpKey").hide();
							$("#modalProtocolHeaderBodyValue").hide();
							$('#modalProtocolHeaderBodyValue').val("");
							break;
							
						case 1:
							$(".modalProtocolFilterGrp").show();
							$("#modalProtocolHeaderBodyGrpKey").hide();
							$("#modalProtocolHeaderBodyValue").show();
							
							$('#modalProtocolHeaderBodyValue').val(data[0].valid_value);
							
							break;
							
						case 2:
							$(".modalProtocolFilterGrp").show();
							$("#modalProtocolHeaderBodyGrpKey").show();
							$("#modalProtocolHeaderBodyValue").hide();
							$('#modalProtocolHeaderBodyValue').val("");
							
							$.ajax({
								url: "/protocolFilterSelectList",
								contentType: "application/json",
								type: "POST",
								dataType: "json",
								error: function(e){
									console.log("search err : "+e.responseText);
								},
								success: function(result){
									//select box 초기화
									$("#modalProtocolHeaderBodyGrpKey").find("option").remove().end().append("<option value=''>선택</option>");
									
									var filterData = result.protocolFilterSelectList;

									var selectVer = data[0].regx_grp_key;
									
									$.each(filterData, function(i){
										if(selectVer == filterData[i].grp_key){
											$("#modalProtocolHeaderBodyGrpKey").append("<option value='"+filterData[i].grp_key+"'selected='selected'>"+filterData[i].grp_name+"</option>");
										} else {
											$("#modalProtocolHeaderBodyGrpKey").append("<option value='"+filterData[i].grp_key+"'>"+filterData[i].grp_name+"</option>");
										}
									});
								}
							});
							
							break;
						}
						
						if(data[0].allow != 2) {
							$('#modalProtocolHeaderBodyAllow').prop("checked", true);
						} else {
							$('#modalProtocolHeaderBodyAllow').prop("checked", false);
						}
						
						$('#modalProtocolTypeIdx2').val(data[0].type_idx);
						$('#modalProtocolHeaderBodyMemberIdx').val(data[0].member_idx);
					},
					complete: function(response, textStatus) {
						$(".modalHeaderBodyWarnText").hide();
						$('#protocolHeaderBodyModal').modal('show');
					}
				});
			}
		}
	});

	//Type 삭제 버튼
	$("#typeDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $("#selectProtocolVer option:selected").val(),
			selectRawsChk = $(":input:radio[name=selectProtocolTypeIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnMsg").text("RAWS TYPE을 선택하세요.");
			$(".modalWarnSubMsg").text("* RAWS TYPE 삭제 시 프로토콜 버전이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			if(!selectRawsChk){
				$(".modalWarnMsg").text("RAWS TYPE을 선택하세요.");
				$(".modalWarnSubMsg").text("* RAWS TYPE 삭제 시 RAWS TYPE이 선택되어야 합니다.");
				
				$('#protocolWarnModal').modal('show');
			} else {
				$(".modalDelSubMsg").text("* 삭제한 RAWS TYPE(은/는) 복구하실 수 없습니다.");
				
				$('#protocolDelModal').modal('show');
			}
		}
	});

	//Header 삭제 버튼
	$("#headerDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectProtocolTypeIdx]:checked").val(),
			selectHeaderChk = $("input:radio[name=selectProtocolMemberIdx]:checked").val();;
		
		if(!selectChk){
			$(".modalWarnMsg").text("RAWS TYPE을 선택하세요.");
			$(".modalWarnSubMsg").text("* Header 삭제 시 RAWS TYPE이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			if(!selectHeaderChk) {
				$(".modalWarnMsg").text("Header를 선택하세요.");
				$(".modalWarnSubMsg").text("* Header 삭제 시 Header가 선택되어야 합니다.");
				
				$('#protocolWarnModal').modal('show');
			} else {
				modalMode = 1;
				$(".modalDelSubMsg").text("* 삭제한 Header(은/는) 복구하실 수 없습니다.");
				
				$('#protocolDelModal').modal('show');
			}
		}
	});

	//Body 삭제 버튼
	$("#bodyDeleteBtn").click(function(){
		//필수 값 체크
		var selectChk = $("input:radio[name=selectProtocolTypeIdx]:checked").val(),
			selectBodyChk = member_idx = $("input:radio[name=selectProtocolMemberIdx]:checked").val();
		
		if(!selectChk){
			$(".modalWarnMsg").text("RAWS TYPE을 선택하세요.");
			$(".modalWarnSubMsg").text("* Body 삭제 시 RAWS TYPE이 선택되어야 합니다.");
			
			$('#protocolWarnModal').modal('show');
		} else {
			if(!selectBodyChk) {
				$(".modalWarnMsg").text("Body를 선택하세요.");
				$(".modalWarnSubMsg").text("* Body 삭제 시 Body가 선택되어야 합니다.");
				
				$('#protocolWarnModal').modal('show');
			} else {
				modalMode = 2;
				$(".modalDelSubMsg").text("* 삭제한 Body(은/는) 복구하실 수 없습니다.");
				
				$('#protocolDelModal').modal('show');
			}
		}
	});

	$("#modalProtocolHeaderBodyType").change(function(){
		var headerBodyType = $("#modalProtocolHeaderBodyType option:selected").val();
		var lenArray = [];
		var typeArray = [];
		
		switch (headerBodyType) {
		case "1":
			lenArray = [1,2,4,8];
			typeArray = ["None", "List"];
			
			$("#modalProtocolHeaderBodyLen").show();
			$("#modalProtocolHeaderBodyLenInput").hide();
			$("#modalProtocolHeaderBodyLen").find("option").remove().end().append("<option value=''>선택</option>");
			$("#modalProtocolHeaderBodyValidType").find("option").remove().end().append("<option value=''>선택</option>");
			
			for (var i = 0; i < lenArray.length; i++) {
				$("#modalProtocolHeaderBodyLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
			}
			
			for (var j = 0; j < typeArray.length; j++) {
				$("#modalProtocolHeaderBodyValidType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
			}
			break;
			
		case "2":
			lenArray = [4];
			typeArray = ["None", "List"];
			
			$("#modalProtocolHeaderBodyLen").show();
			$("#modalProtocolHeaderBodyLenInput").hide();
			$("#modalProtocolHeaderBodyLen").find("option").remove().end().append("<option value=''>선택</option>");
			$("#modalProtocolHeaderBodyValidType").find("option").remove().end().append("<option value=''>선택</option>");
			
			for (var i = 0; i < lenArray.length; i++) {
				$("#modalProtocolHeaderBodyLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
			}
			
			for (var j = 0; j < typeArray.length; j++) {
				$("#modalProtocolHeaderBodyValidType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
			}
			break;
			
		case "3":
			lenArray = [8];
			typeArray = ["None", "List"];
			
			$("#modalProtocolHeaderBodyLen").show();
			$("#modalProtocolHeaderBodyLenInput").hide();
			$("#modalProtocolHeaderBodyLen").find("option").remove().end().append("<option value=''>선택</option>");
			$("#modalProtocolHeaderBodyValidType").find("option").remove().end().append("<option value=''>선택</option>");
			
			for (var i = 0; i < lenArray.length; i++) {
				$("#modalProtocolHeaderBodyLen").append("<option value='"+lenArray[i]+"'>"+lenArray[i]+"</option>");
			}
			
			for (var j = 0; j < typeArray.length; j++) {
				$("#modalProtocolHeaderBodyValidType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
			}
			break;
			
		case "4":
			typeArray = ["None", "List", "Regx"];
			
			$("#modalProtocolHeaderBodyLen").hide();
			$("#modalProtocolHeaderBodyLenInput").show();
			$("#modalProtocolHeaderBodyValidType").find("option").remove().end().append("<option value=''>선택</option>");
			
			for (var j = 0; j < typeArray.length; j++) {
				$("#modalProtocolHeaderBodyValidType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
			}
			break;
			
		case "5":
			typeArray = ["None", "List"];
			
			$("#modalProtocolHeaderBodyLen").hide();
			$("#modalProtocolHeaderBodyLenInput").show();
			$("#modalProtocolHeaderBodyValidType").find("option").remove().end().append("<option value=''>선택</option>");
			
			for (var j = 0; j < typeArray.length; j++) {
				$("#modalProtocolHeaderBodyValidType").append("<option value='"+j+"'>"+typeArray[j]+"</option>");
			}
			break;
		}
	});

	$("#modalProtocolHeaderBodyValidType").change(function(){
		var headerFilterType = $("#modalProtocolHeaderBodyValidType option:selected").val();
		
		switch (headerFilterType) {
		case "0":
			$(".modalProtocolFilterGrp").hide();
			$("#modalProtocolHeaderBodyGrpKey").hide();
			$("#modalProtocolHeaderBodyValue").hide();
			$('#modalProtocolHeaderBodyValue').val("");
			break;
			
		case "1":
			$(".modalProtocolFilterGrp").show();
			$("#modalProtocolHeaderBodyGrpKey").hide();
			$("#modalProtocolHeaderBodyValue").show();
			break;
			
		case "2":
			$(".modalProtocolFilterGrp").show();
			$("#modalProtocolHeaderBodyGrpKey").show();
			$("#modalProtocolHeaderBodyValue").hide();
			$('#modalProtocolHeaderBodyValue').val("");
			
			$.ajax({
				url: "/protocolFilterSelectList",
				contentType: "application/json",
				type: "POST",
				dataType: "json",  
				error: function(e){
					console.log("search err : "+e.responseText);
				},
				success: function(result){
					//select box 초기화
					$("#modalProtocolHeaderBodyGrpKey").find("option").remove().end().append("<option value=''>선택</option>");
					
					var filterData = result.protocolFilterSelectList;

					var selectVer = $("#modalProtocolHeaderBodyGrpKey").val();
					
					$.each(filterData, function(i){
						if(selectVer == filterData[i].version){
							$("#modalProtocolHeaderBodyGrpKey").append("<option value='"+filterData[i].grp_key+"'selected='selected'>"+filterData[i].grp_name+"</option>");
						} else {
							$("#modalProtocolHeaderBodyGrpKey").append("<option value='"+filterData[i].grp_key+"'>"+filterData[i].grp_name+"</option>");
						}
					});
				}
			});
			
			break;
		}
	});
	
	//동기화 버튼
	$("#protocolSynctBtn").click(function(){
		$('#protocolSyncModal').modal('show');
	});
});

function search() {
	var form = document.getElementById("protocolForm");

	form.submit();

	return false;
}

function doExcel() {
	var form = document.getElementById("protocolForm");
	
	form.action = "/protocolExcel";
	
	form.submit();

	return false;
}

//Type 등록/수정 모달
function modalTypeRegistBtn(){
	var version_idx = $("#selectProtocolVer option:selected").val(),
		type_idx = $('#modalProtocolTypeIdx').val(),
		len_col_no = $("#modalProtocolTypeLenColNo").val(),
		type_col_no = $("#modalProtocolTypeColNo").val(),
		type_value = $("#modalProtocolTypeValue").val(),
		header_size = $("#modalProtocolTypeHeaderSize").val(),
		body_size = ($("#modalProtocolTypeBodySize").val() != "") ? $("#modalProtocolTypeBodySize").val() : 0,
		mode_text = (mode < 1) ? "등록" : "수정",
		msg = "프로토콜 관리 RAWS TYPE "+mode_text+" : Header 길이 = "+header_size+", Body 길이 No = "+len_col_no+", Body Type No = "+type_col_no+", Body Type Value = "+type_value;
	
	var dataObj = {
			version_idx: Number(version_idx),
			type_idx: Number(type_idx),
			len_col_no: Number(len_col_no),
			type_col_no: Number(type_col_no),
			type_value: type_value,
			header_size: Number(header_size),
			body_size: Number(body_size),
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : header_size, min:1, max:2, text:"Header 길이" },
		{ key : "NUM", value : len_col_no, min:1, max:2, text:"Body 길이 No" },
		{ key : "NUM", value : type_col_no, min:1, max:2, text:"Body Type No" },
		{ key : "ENGNUM", value : type_value, min:1, max:32, text:"Body Type Value" }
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
			url: "/protocolRegist",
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
			   		searchType("protocolForm", "type", null);
			   	} else {
			   		alert("등록에 실패하였습니다.");
			   	}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/protocolModify",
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
			   		window.location.reload();
			   	} else {
			   		alert("수정에 실패하였습니다.");
			   	}
			}
		});
	}
}

//Header/Body 등록/수정 모달
function modalHeaderBodyRegistBtn(){
	var type_idx = $("#modalProtocolTypeIdx2").val(), //raws type 
		//col_no = $("#modalProtocolHeaderBodyType option:selected").val(),
		col_kind = modalMode, //member 구분 1:header, 2:body
		col_name = $("#modalProtocolHeaderBodyName").val(), //member 명
		col_type = $("#modalProtocolHeaderBodyType option:selected").val(), 
		col_len = (Number(col_type) < 4) ? $("#modalProtocolHeaderBodyLen option:selected").val() : $("#modalProtocolHeaderBodyLenInput").val(),
		valid_type = $("#modalProtocolHeaderBodyValidType option:selected").val(),
		valid_value = $("#modalProtocolHeaderBodyValue").val(),
		regx_grp_key = $("#modalProtocolHeaderBodyGrpKey option:selected").val(),
		allow = ($("input:checkbox[name=modalProtocolHeaderBodyAllow]").is(":checked") == true) ? 1 : 2,
		member_idx = $("#modalProtocolHeaderBodyMemberIdx").val(),
		mode_text = (mode < 1) ? "등록" : "수정",
		type_text  = (modalMode < 1) ? "Body" : "Header",
		allow_text = (allow == 2) ? "차단" : "허용",
		msg = "프로토콜 RAWS "+type_text+" "+mode_text+" : 형식 = "+col_type+", 길이 = "+col_len+", Member명 = "+col_name+", 필터 Type = "+valid_type+", 필터 범위 = "+valid_value+", 허용여부 ="+allow_text;
	
	var dataObj = {
			member_idx: Number(member_idx),
			type_idx: Number(type_idx),
			//col_no: Number(col_no),
			col_kind: Number(col_kind),
			col_name: col_name,
			col_type: Number(col_type),
			col_len: Number(col_len),
			valid_type: Number(valid_type),
			valid_value: valid_value,
			regx_grp_key: Number(regx_grp_key),
			allow: Number(allow),
			msg: msg
	}
	
	//필수 값 체크
	var objArr = [
		{ key : "NUM", value : col_type, min:1, max:2, text:"형식" },
		{ key : "NUM", value : col_len, min:1, max:32, text:"길이" },
		{ key : "TEXT_PATTERN", value : col_name, min:2, max:32, text:"Member명" },
		{ key : "NUM", value : valid_type, min:1, max:2, text:"필터 Type" },
		{ key : "NUM", value : allow, min:3, max:32, text:"허용여부" }
	 ];
	
	//list 방식
	var objArr2 = [
		{ key : "NUM", value : col_type, min:1, max:2, text:"형식" },
		{ key : "NUM", value : col_len, min:1, max:32, text:"길이" },
		{ key : "TEXT_PATTERN", value : col_name, min:2, max:32, text:"Member명" },
		{ key : "NUM", value : valid_type, min:1, max:2, text:"필터 Type" },
		{ key : "FILTER", value : valid_value, min:1, max:32, text:"필터 범위" },
		{ key : "NUM", value : allow, min:3, max:32, text:"허용여부" }
	 ];
	
	//regx 방식
	var objArr3 = [
		{ key : "NUM", value : col_type, min:1, max:2, text:"형식" },
		{ key : "NUM", value : col_len, min:1, max:32, text:"길이" },
		{ key : "TEXT_PATTERN", value : col_name, min:2, max:32, text:"Member명" },
		{ key : "NUM", value : valid_type, min:1, max:2, text:"필터 Type" },
		{ key : "NUM", value : regx_grp_key, min:1, max:32, text:"필터 범위" },
		{ key : "NUM", value : allow, min:3, max:32, text:"허용여부" }
	 ];
	
	var retObj;
	
	if(valid_type > 1) { 
		retObj = nullChk(objArr3)
	} else if(valid_type < 1) {
		retObj = nullChk(objArr);
	} else {
		retObj = nullChk(objArr2);
	}
	
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
		
		$(".modalHeaderBodyWarnText").show();
		$(".modalHeaderBodyWarnText > span").text(retObj.msg);
		
		return;
	}
	
	//유효성 검사
	//0: none, 1: list, 2: regx
	if(valid_type > 1) { 
		retObj = validChk(objArr3)
	} else if(valid_type < 1) {
		retObj = validChk(objArr);
	} else {
		retObj = validChk(objArr2);
	}
	
	if (!retObj.ret){
		event.stopPropagation();
        event.preventDefault();
        
		$(".modalHeaderBodyWarnText").show();
		$(".modalHeaderBodyWarnText > span").text(retObj.msg);
		
		return;
    }
	
	//등록
	if(mode < 1) {
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/protocolHeaderBodyRegist",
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
					searchType("protocolForm", "headerbody", type_idx);
				} else {
					alert("등록에 실패하였습니다.");
				}
			}
		});
	} else { //수정
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/protocolHeaderBodyModify",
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
					searchType("protocolForm", "headerbody", type_idx);
				} else {
					alert("수정에 실패하였습니다.");
				}
			}
		});
	}
}

//Type 삭제 모달
function modalDeleteBtn(){
	var rawsTypeIdx = $(":input:radio[name=selectProtocolTypeIdx]:checked").val();
	
	if(modalMode < 1){
		//Raws Type 삭제
		var version_idx = $("#selectProtocolVer option:selected").val(),
			idx = $(":input:radio[name=selectProtocolTypeIdx]:checked").parent().parent().children().eq(1).text(),
			msg = "프로토콜 RAWS TYPE 삭제 : No = "+idx;
		
		var dataObj = {
				type_idx: Number(rawsTypeIdx),
				version_idx: Number(version_idx),
				msg: msg
		}
			
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/protocolDelete",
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
			   		searchType("protocolForm", "type", null);
			   	} else {
			   		alert("삭제에 실패하였습니다.");
			   	}
			}
		});
	} else {
		var member_idx = $("input:radio[name=selectProtocolMemberIdx]:checked").val(),
			name = $(":input:radio[name=selectProtocolMemberIdx]:checked").parent().parent().children().eq(4).text(),
			type_text  = (modalMode < 1) ? "Body" : "Header",
			msg = "프로토콜 RAWS "+type_text+" 삭제 : Member명 = "+name;

		var dataObj = {
				type_idx: Number(rawsTypeIdx),
				member_idx: Number(member_idx),
				col_kind: Number(modalMode),
				msg: msg
		}
			
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/protocolHeaderBodyDelete",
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
			   		searchType("protocolForm", "type", null);
			   	} else {
			   		alert("삭제에 실패하였습니다.");
			   	}
			}
		});
	} 
}

//기동/정지 모달
function modalSyncBtn(){
	var msg = "프로토콜 동기화 요청";
	
	var dataObj = {
			msg: msg
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/protocolSync",
		type: "POST",
		cache: false,
		dataType: "json",
		data: JSON.stringify(dataObj),
		error: function(e){
			console.log("protocolSync err : "+e.responseText);
			alert("동기화 요청에 실패하였습니다.");
		},
		success: function(responseData) {
			var myJObject = eval(responseData);
			var result = myJObject.result;
			
			if(result == "success"){
				alert("동기화 요청에 성공하였습니다.");
				searchType("protocolForm", "type", null);
			} else {
				alert("동기화 요청에 실패하였습니다.");
			}
		}
	});
}

function searchType( formName, type, type_idx){
	var version_idx = $("#selectProtocolVer option:selected").val();
	var form = document.getElementById(formName);
	document.getElementById("version_idx").value = version_idx;
	document.getElementById("type").value = type;
	if ( type_idx != null){
		document.getElementById("type_idx").value = type_idx;
	}
	form.submit();
}


//모달 초기화
function modalClear(){
	mode = 0;
	
	$("#modalTypeRegistBtn").text("등록");
	
	$('#modalProtocolTypeHeaderSize').val("");
	$('#modalProtocolTypeLenColNo').val("");
	$('#modalProtocolTypeColNo').val("");
	$('#modalProtocolTypeValue').val("");
	$('#modalProtocolTypeBodySize').val("");
	$('#modalProtocolTypeIdx').val("");
	
	$("#modalRegistBtn").text("등록");
	
	$('#modalProtocolHeaderBodyType').val("");
	$('#modalProtocolHeaderBodyLen').val("");
	$('#modalProtocolHeaderBodyLenInput').val("");
	$('#modalProtocolHeaderBodyName').val("");
	$('#modalProtocolHeaderBodyValidType').val("");
	
	$(".modalProtocolFilterGrp").hide();
	$("#modalProtocolHeaderBodyGrpKey").hide();
	$("#modalProtocolHeaderBodyValue").hide();
	
	$('#modalProtocolHeaderBodyValue').val("");
	$('#modalProtocolHeaderBodyGrpKey').val("");
	
	$('#modalProtocolHeaderBodyAllow').prop("checked", true);
	
	$('#modalProtocolTypeIdx2').val("");
	$('#modalProtocolHeaderBodyMemberIdx').val("");
}