<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!-- 삭제 Modal -->
<div class="modal fade" id="deleteModal" role="dialog" data-keyboard="false" data-backdrop="static">
  <div class="modal-dialog2">
    <div class="modal-content">
      <div class="modal-header">
        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
        <h4 class="modal-title3">${msgs.DI001}</h4>
        <hr class="modal-hr"/>
      </div>
      <div class="modal-body">
      	<img class="modalImg" src="/img/img-notice.png" />
      	<p class="modalDelMsg">${msgs.DI005}</p>
      	<ul class="modalDelSubMsgDiv">
      		<li class="modalDelSubMsg">${msgs.DI006}</li>
      	</ul>
      	<hr class="modal-hr2"/>
      </div>
      <div class="modal-footer2">
        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
        <button type="button" class="btn btn-default">${msgs.DI002}</button>
      </div>
    </div>
  </div>
</div>

<!-- 경고 Modal -->
<div class="modal fade" id="warnModal" role="dialog" data-keyboard="false" data-backdrop="static">
  <div class="modal-dialog2">
    <div class="modal-content">
      <div class="modal-header">
        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
        <h4 class="modal-title3">${msgs.DI001}</h4>
        <hr class="modal-hr"/>
      </div>
      <div class="modal-body">
      	<img class="modalImg" src="/img/img-notice_err.png" />
      	<p class="modalWarnMsg">${msgs.DI007}</p>
      	<ul class="modalWarnSubMsgDiv">
      		<li class=modalWarnSubMsg></li>
      	</ul>
      	<hr class="modal-hr2"/>
      </div>
      <div class="modal-footer2">
        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
      </div>
    </div>
  </div>
</div>

<!-- 알림 Modal -->
<div class="modal fade" id="warnModal2" role="dialog" data-keyboard="false" data-backdrop="static">
  <div class="modal-dialog2">
    <div class="modal-content">
      <div class="modal-header">
        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
        <h4 class="modal-title3">${msgs.DI001}</h4>
        <hr class="modal-hr"/>
      </div>
      <div class="modal-body">
      	<img class="modalImg" src="/img/img-notice_err.png" />
      	<p class="modalWarnMsg"></p>
      	<ul class="modalWarnSubMsgDiv">
      		<li class="modalWarnSubMsg"></li>
      	</ul>
      	<hr class="modal-hr2"/>
      </div>
      <div class="modal-footer2">
        <button type="button" class="btn btn-warn-modal" data-dismiss="modal">${msgs.DI002}</button>
      </div>
    </div>
  </div>
</div>

<!-- 동기화 Modal -->
<div class="modal fade" id="syncModal" role="dialog" data-keyboard="false" data-backdrop="static">
	<div class="modal-dialog2">
		<div class="modal-content">
	      <div class="modal-header">
	        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
	        <h4 class="modal-title3">${msgs.DI001}</h4>
	        <hr class="modal-hr"/>
	      </div>
	      <div class="modal-body">
	      	<img class="modalImg" src="/img/img-notice_help.png" />
	      	<p class="modalSyncMsg">${msgs.TX052}</p>
	      	<ul class="modalSyncSubMsgDiv">
	      		<li class="modalSyncSubMsg">* ${msgs.TX053}</li>
	      	</ul>
	      	<hr class="modal-hr2"/>
	      </div>
	      <div class="modal-footer2">
	        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
	        <button type="button" class="btn btn-default">${msgs.DI002}</button>
	      </div>
	    </div>
  	</div>
</div>

<!-- 복사 Modal -->
<div class="modal fade" id="copyModal" role="dialog" data-keyboard="false" data-backdrop="static">
	<div class="modal-dialog2">
		<div class="modal-content">
	      <div class="modal-header">
	        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
	        <h4 class="modal-title3">${msgs.DI001}</h4>
	        <hr class="modal-hr"/>
	      </div>
	      <div class="modal-body">
	      	<img class="modalImg" src="/img/img-notice_help.png" />
	      	<p class="modalCopyMsg">${msgs.DI077}</p>
	      	<ul class="modalCopySubMsgDiv">
	      		<li class="modalCopySubMsg">* ${msgs.DI078}</li>
	      	</ul>
	      	<hr class="modal-hr2"/>
	      </div>
	      <div class="modal-footer2">
	        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
	        <button type="button" class="btn btn-default">${msgs.DI002}</button>
	      </div>
	    </div>
  	</div>
</div>

<!-- 사용여부 변경 Modal -->
<div class="modal fade" id="useYNModal" role="dialog" data-keyboard="false" data-backdrop="static">
	<div class="modal-dialog2">
		<div class="modal-content">
	      <div class="modal-header">
	        <button type="button" class="close" data-dismiss="modal"><img src="/img/close.png"/></button>
	        <h4 class="modal-title3">${msgs.DI001}</h4>
	        <hr class="modal-hr"/>
	      </div>
	      <div class="modal-body">
	      	<img class="modalImg" src="/img/img-notice_help.png" />
	      	<p class="modalUseYnMsg">${msgs.DI084}</p>
	      	<ul class="modalUseYnSubMsgDiv">
	      		<li class="modalUseYnSubMsg">* ${msgs.DI085}</li>
		      	<li>
	        		<label class="switch modalInput modalInput10">
						<input class="switch-input" type="checkbox" id="modalChangeEnabled" name="modalChangeEnabled" checked="checked"/>
						<span class="switch-label"></span> 
						<span class="switch-handle"></span> 
					</label>
	        	</li>
	      	</ul>
	      	<hr class="modal-hr2"/>
	      </div>
	      <div class="modal-footer2">
	        <button type="button" class="btn btn-cancle" data-dismiss="modal">${msgs.DI003}</button>
	        <button type="button" class="btn btn-default" id="modalChangeEnableBtn">${msgs.DI002}</button>
	      </div>
	    </div>
  	</div>
</div>