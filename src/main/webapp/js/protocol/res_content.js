window.onload = function(){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
};

// 수정 버튼 클릭 시 → 수정 가능 상태로 전환만
$(document).on('click', '#resContentModifyBtn', function() {
  $('#resContentTextArea').removeAttr('readonly');

  // 버튼 변경: 저장 버튼으로 교체
  $(this)
    .attr('id', 'resContentSaveBtn')
    .attr('class', 'iconBtn savebtn')
    .attr('title', msgs.TX158)
    .attr('data-original-title', msgs.TX158);
});

// 저장 버튼 클릭 시 → 서버로 저장 요청
$(document).on('click', '#resContentSaveBtn', function() {
    console.log('resContentSaveBtn clicked');

    var content = $("#resContentTextArea").val(),
        msg = msgs.PT009 + " " + msgs.TX009 + " : " + msgs.TX157 + " = " + content;

    var dataObj = {
        content: content,
        msg: msg
    }

    var objArr = [
        { key: "TEXT", value: content, min: 1, max: 514, text: msgs.TX157 }
    ];

    retObj = validChk(objArr);
    if (!retObj.ret) {
        alert(retObj.msg);
        return;
    }

    $.ajax({
        contentType: "application/json; charset=utf-8",
        url: "/resContentModify",
        type: "POST",
        dataType: "json",
        data: JSON.stringify(dataObj),
        error: function(e) {
            console.log(e);
            alert(msgs.TX157+ " " +msgs.TX009 + msgs.AL002);
        },
        success: function(responseData) {
            var myJObject = eval(responseData);
            var result = myJObject.result;
            if (result == "success") {
                alert(msgs.TX157+ " " +msgs.TX009 + msgs.AL001);
                $("#syncTag").val("false");
                $("#resContentSaveBtn")
                    .attr('id', 'resContentModifyBtn')
                    .attr('class', 'iconBtn modifybtn')
                    .attr('title', msgs.TX009)
                    .attr('data-original-title', msgs.TX009);
                $('#resContentTextArea').attr('readonly', 'readonly');    
            } else {
                alert(msgs.TX157+ " " +msgs.TX009 + msgs.AL002);
            }
        }
    });
});
