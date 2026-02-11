//언어
var KOR = "ㄱ-ㅎ|ㅏ-ㅣ|가-힣";
var NUM = "0-9";
var ENG = "A-Za-z";
var ENGUPPER = "A-Z";
var ENGLOWER = "a-z";
var ENGNUM = "A-Za-z0-9";
var KMTFENGNUM = "A-Za-z0-9";
var TEXT = /[A-Za-z0-9ㄱ-ㅎ|ㅏ-ㅣ|가-힣]/;
var FILTER = /^[A-Za-z0-9ㄱ-ㅎ|ㅏ-ㅣ|가-힣\+\_\,\.\~\s]+$/; //+-(숫자 앞에만) ~,.(숫자중간에만)
var ALLTEXT = /[A-Za-z0-9ㄱ-ㅎ|ㅏ-ㅣ|가-힣!@#$%^*+=\-\(\)\,\.]/;


//특수 문자
var SP001 = "\\-\\_"; // (-_)
var SP002 = "\\*\\.\\-\\,\\_"; // (-,_*.)
var SP003 = "!@#\\$%\\^&\\*\\(\\)_\\+-="; // (!@#$%^&*()_+-=)
var SP004 = "`~!@#$%^&\\|\\(\\)\\-\\_\\=+\\{\\}\\[\\];\\'\\,\\.\\*\\\\:\\\"\\<\\>\\/\\?"; // (`~!@#$%^&*()-_=+{}[]\|;:'",.<>/?)
var SP005 = "~@#\\$\\%\\^\\&\\*\\(\\)\\-\\_\\+\\{\\}\\[\\]\\|\\:\\'\"\\,\\.\\/"; //(~@#$%^&*()-_+{}[]|:'",./)
var SP006 = "`~!@\\#\\$\\%\\^\\&\\(\\)\\-\\_\\=\\+{}\\[\\]\\;\\'\\,\\."; // (`~!@#$%^&()-_=+{}[];',.)

//패턴
var PASSWORD_PATTERN = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^*+=-])(?=.*[0-9])/;
var PASSWORD01_PATTERN = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^*+=-])(?=.*[0-9])/;
var ID_PATTERN = /^[a-zA-Z0-9\_]+$/;	
var NAME_PATTERN = /^[A-Za-z가-힣]+$/;
var IP_PATTERN = /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/;
var NA_IP_PATTERN = /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$/;
var IPSP_PATTERN = /^([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])(\.([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5]|[*])){3}$/;
var TEXT_PATTERN = /^[A-Za-z0-9ㄱ-ㅎ|ㅏ-ㅣ|가-힣@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\s]+$/;
var IPTEXT_PATTERN = /^[A-Za-z0-9ㄱ-ㅎ|ㅏ-ㅣ|가-힣@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\s]+$/;
var PORT_PATTERN = /^(?!0+)((6553[0-5]|655[0-2]\d|65[0-4]\d{2}|6[0-4]\d{3}|5\d{4}|[0-5]\d{0,4}|[0-9]\d{0,3}))$/i;
var DSTPORT_PATTERN = /^((6553[0-5]|655[0-2]\d|65[0-4]\d{2}|6[0-4]\d{3}|5\d{4}|[0-5]\d{0,4}|[0-9]\d{0,3}))$/i;
var TEXT02_PATTERN = /^[A-Za-z0-9ㄱ-ㅎ|ㅏ-ㅣ|가-힣@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\>\<\s]+$/;
var BINDIPSP_PATTERN = /^(([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])(\.([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5]|[*])){3}|any)$/;
var DESTIPSP_PATTERN = /^([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])(\.([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5]|[*])){3}$/;
var DESTIPSPCVIP_PATTERN = /^([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])(\.([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5]|[*])){3}$/;
var DESTPORT_PATTERN = /^(?!0+)((6553[0-5]|655[0-2]\d|65[0-4]\d{2}|6[0-4]\d{3}|5\d{4}|[0-5]\d{0,4}|[0-9]\d{0,3}))$/i;
var PROXYPORT_PATTERN = /^(?!0+)((101[0-9]|100[0-9]|[0-9]{1,3})|(6553[0-5]|655[0-2]\d|65[0-4]\d{2}|6[0-4]\d{3}|5\d{4}|[0-5]\d{4}|103[4-9]|10[4-9]\d{1}|1[1-9]\d{2}|[2-9]\d{3}))$/i;
const IPV4 = '(?:25[0-5]|2[0-4]\d|1\\d{2}|[1-9]?\\d|0)(?:\\.(?:25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d|0)){3}';
const IPV6 = '(?:' +
  '(?:[A-Fa-f0-9]{1,4}:){7}[A-Fa-f0-9]{1,4}|' +
  '(?:[A-Fa-f0-9]{1,4}:){1,7}:|' +':(?::[A-Fa-f0-9]{1,4}){1,7}|' +'::' +')';
const IPV46 = `(?:${IPV4}|${IPV6})`;
const ANY = '(?:0\\.0\\.0\\.0|::0\\.0\\.0\\.0)';
const IPV4_NO_ANY =
  '(?:(?!0\\.0\\.0\\.0)(?:25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d|0)' +
  '(?:\\.(?:25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d|0)){3})';
const IPV6_NO_ANY =
  '(?:(?!::0\\.0\\.0\\.0)(?:' +'(?:[A-Fa-f0-9]{1,4}:){7}[A-Fa-f0-9]{1,4}|' +
    '(?:[A-Fa-f0-9]{1,7}:)|' +':(?::[A-Fa-f0-9]{1,7})' +'))';
const IPV46_NO_ANY = `(?:${IPV4_NO_ANY}|${IPV6_NO_ANY})`;
const IPV46_RANGE_PATTERN = new RegExp(
  `^(?:` +`${IPV46_NO_ANY}(?:-${IPV46_NO_ANY})*(?:,${IPV46_NO_ANY}(?:-${IPV46_NO_ANY})*)*` +`)$`
);
const ANY_IPV46_RANGE_PATTERN = new RegExp(
  `^(?:` +`${ANY}` +`|` +`${IPV46_NO_ANY}(?:-${IPV46_NO_ANY})*(?:,${IPV46_NO_ANY}(?:-${IPV46_NO_ANY})*)*)$`
);
var IPV46DOMAIN_PATTERN = /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$|(([0-9a-fA-F]{1,4}:){7,7}[0-9a-fA-F]{1,4}|([0-9a-fA-F]{1,4}:){1,7}:|([0-9a-fA-F]{1,4}:){1,6}:[0-9a-fA-F]{1,4}|([0-9a-fA-F]{1,4}:){1,5}(:[0-9a-fA-F]{1,4}){1,2}|([0-9a-fA-F]{1,4}:){1,4}(:[0-9a-fA-F]{1,4}){1,3}|([0-9a-fA-F]{1,4}:){1,3}(:[0-9a-fA-F]{1,4}){1,4}|([0-9a-fA-F]{1,4}:){1,2}(:[0-9a-fA-F]{1,4}){1,5}|[0-9a-fA-F]{1,4}:((:[0-9a-fA-F]{1,4}){1,6})|:((:[0-9a-fA-F]{1,4}){1,7}|:)|fe80:(:[0-9a-fA-F]{0,4}){0,4}%[0-9a-zA-Z]{1,}|::(ffff(:0{1,4}){0,1}:){0,1}((25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]).){3,3}(25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9])|([0-9a-fA-F]{1,4}:){1,4}:((25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]).){3,3}(25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]))$|(http(s)?:\/\/)([a-z0-9\w]+\.*)+[a-z0-9]{2,4}$/i;
var IPV46DOMAINDST_PATTERN = /^((?!-)[A-Za-z0-9-]{1,63}(?<!-)(\.(?!-)[A-Za-z0-9-]{1,63}(?<!-))*\.[A-Za-z]{2,63}|(25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})(\.(25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})){3}|\[?([A-Fa-f0-9]{1,4}:){7}[A-Fa-f0-9]{1,4}\]?|\[?::(25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})(\.(25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})){3}\]?)$/i;
var IPVSP6_PATTERN = /^(([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5])(\.([1-9]?[0-9]|1[0-9]{2}|2[0-4][0-9]|25[0-5]|[*])){3})$|(([0-9a-fA-F]{1,4}:){7,7}[0-9a-fA-F]{1,4}|([0-9a-fA-F]{1,4}:){1,7}:|([0-9a-fA-F]{1,4}:){1,6}:[0-9a-fA-F]{1,4}|([0-9a-fA-F]{1,4}:){1,5}(:[0-9a-fA-F]{1,4}){1,2}|([0-9a-fA-F]{1,4}:){1,4}(:[0-9a-fA-F]{1,4}){1,3}|([0-9a-fA-F]{1,4}:){1,3}(:[0-9a-fA-F]{1,4}){1,4}|([0-9a-fA-F]{1,4}:){1,2}(:[0-9a-fA-F]{1,4}){1,5}|[0-9a-fA-F]{1,4}:((:[0-9a-fA-F]{1,4}){1,6})|:((:[0-9a-fA-F]{1,4}){1,7}|:)|fe80:(:[0-9a-fA-F]{0,4}){0,4}%[0-9a-zA-Z]{1,}|::(ffff(:0{1,4}){0,1}:){0,1}((25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]).){3,3}(25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9])|([0-9a-fA-F]{1,4}:){1,4}:((25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]).){3,3}(25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]))$/i;
var URI_PATTERN = /^([a-zA-Z0-9@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\/\s]+$|[a-zA-Z0-9@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\/][a-zA-Z0-9-]+[a-zA-Z0-9]\.{1,}|[a-zA-Z0-9@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\/]+\.[^\s]{2,})/;
var JSON_PATH_PATTERN = /^([a-zA-Z0-9@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\/\s]+$|[a-zA-Z0-9@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\/][a-zA-Z0-9-]+[a-zA-Z0-9]\.{1,}|[a-zA-Z0-9@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\/]+\.[^\s]{2,})/;
var KeyPath = /^([a-zA-Z0-9@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\/\s]+$|[a-zA-Z0-9@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\/][a-zA-Z0-9-]+[a-zA-Z0-9]\.{1,}|[a-zA-Z0-9@#\$\%\&\*\(\)\-\_\+\[\:\,\.\]\!\/]+\.[^\s]{2,})/;
var MAC_PATTERN= /([0-9a-fA-F]{2}:){5}[0-9a-fA-F]{2}/;
var NO_PATTERN = /^([1-9]{1})+$|^([0-9]{1}[0-9]$|^[0-9]{1}[0-9]{1}[0-9]$|^[0-9]{1}[0-9]{1}[0-9]{1}[0-9])+$/;
var TYPE_PATTERN = /^[A-Za-z0-9\,\~\s\_]+$/;
var TEL_PATTERN = /^[0-9/-]+$/;
var PSWDLEN_PATTERN = /(9)|[1-9][0-9]/;
var YN_PATTERN = /^[0-1]{1}$/;
var YN_TEXT_PATTERN = /^[YN]{1}$/;
//-1,1~999,999,999
var NUM_PATTERN = /^(-1|[1-9])([0-9]{0,8})$/;

var IPV46_PATTERN = /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)|(([0-9a-fA-F]{1,4}:){7,7}[0-9a-fA-F]{1,4}|([0-9a-fA-F]{1,4}:){1,7}:|([0-9a-fA-F]{1,4}:){1,6}:[0-9a-fA-F]{1,4}|([0-9a-fA-F]{1,4}:){1,5}(:[0-9a-fA-F]{1,4}){1,2}|([0-9a-fA-F]{1,4}:){1,4}(:[0-9a-fA-F]{1,4}){1,3}|([0-9a-fA-F]{1,4}:){1,3}(:[0-9a-fA-F]{1,4}){1,4}|([0-9a-fA-F]{1,4}:){1,2}(:[0-9a-fA-F]{1,4}){1,5}|[0-9a-fA-F]{1,4}:((:[0-9a-fA-F]{1,4}){1,6})|:((:[0-9a-fA-F]{1,4}){1,7}|:)|fe80:(:[0-9a-fA-F]{0,4}){0,4}%[0-9a-zA-Z]{1,}|::(ffff(:0{1,4}){0,1}:){0,1}((25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]).){3,3}(25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9])|([0-9a-fA-F]{1,4}:){1,4}:((25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]).){3,3}(25[0-5]|(2[0-4]|1{0,1}[0-9]){0,1}[0-9]))$/i;
var IPV46_ASTAR_PATTERN = /^((\*|25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})(\.(\*|25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})){3}|\[?([A-Fa-f0-9*]{1,4}:){7}[A-Fa-f0-9*]{1,4}\]?|\[?::(\*|25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})(\.(\*|25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})){3}\]?)$/i;

var PHONE_PATTERN =/^0\d{1,2}\d{3,4}\d{4}$/;
var PHONE_ASTAR_PATTERN =/^(^0\d{1,2}|[0-9\*]{1,2})([0-9\*]{3,4}|[\*]{1})([0-9\*]{4}|[\*]{1})$/;

var DOMAIN_PATTERN = /^([a-zA-Z0-9-]{1,63}\.)+[a-zA-Z]{2,63}$/;
var DOMAIN_ASTAR_PATTERN = /^(\*|[a-zA-Z0-9-]{1,63})(\.(\*|[a-zA-Z0-9-]{1,63}))*\.(\*|[a-zA-Z]{2,63})$/;

var MAIL_PATTERN = /^[0-9a-zA-Z]([-_.]?[0-9a-zA-Z])*@[0-9a-zA-Z]([-_.]?[0-9a-zA-Z])*\.[a-zA-Z]{2,63}$/i;
var MAIL_ASTAR_PATTERN = /^[0-9a-zA-Z*]([-_.*]?[0-9a-zA-Z])*@[0-9a-zA-Z*]([-_.]?[0-9a-zA-Z*])*\.[a-zA-Z*]{1,63}$/;

var BLOCK_WORD_PATTERN = /^[A-Za-z가-힣0-9]+$/;

var URI_PATTERN=/^(\/|\/[A-Za-z0-9\-._~!$&'()*+,;=:@\/]*[A-Za-z0-9\-._~!$&'()*+,;=:@](\?[A-Za-z0-9\-._~!$&'()*+,;=:@\/?]*)?(#[A-Za-z0-9\-._~!$&'()*+,;=:@\/?]*)?)$/;

var MIME_PATTERN=/^[a-zA-Z0-9!#$&^_.+-]+\/[a-zA-Z0-9!#$&^_.+-]+$/;

//0~63
var USBKEYIDX_PATTERN = /^[0-9]{1}$|^[1-5]{1}[0-9]{1}$|^6[0-3]{1}$/;
var JSON_PATH_PATTERN = /^(\/[a-zA-Z0-9\-]{1,31}){1,3}\/[a-zA-Z0-9\-]{1,31}\/?$|^\/?$|^\/[a-zA-Z0-9\-]{1,31}\/?$|^\/?$|^\/[a-zA-Z0-9\-]{1,31}\/?$|^\/[a-zA-Z0-9\-]{1,31}$|^\/?$|^\/([a-zA-Z0-9\-]{1,31}\/){1,3}[a-zA-Z0-9\-]{1,31}\/?$|^\/?$/;

//command
var COMMAND_PATTERN = /^[A-Za-z0-9\.\/,~\$&\s]+$/;

//options
var OPTIONS_PATTERN = /^[A-Za-z0-9!"#$%&'()*+,\-\.\/:;<=>?@\[\\\]^_`{|}~가-힣ㄱ-ㅎㅏ-ㅣ\s]+$/;

// YYYY-MM-DD
var DATE_PATTERN = /^\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])$/;

/**
 * 빈값 체크
 * @param obj {value:, text:}
 * @returns
 */
function nullChk( objArr ){
	var ret = true;
	var retObj = {ret : true , msg: ""};
	objArr.some(function( obj ){
		if ( (obj.required == undefined || obj.required) && isNull(obj.value) ){
			retObj.msg = obj.text+"(을/를) 입력해주세요.";
			retObj.ret = false;
			return retObj;
		}
	});
	return retObj;
}

/**
 * 데이터 빈값 혹은 널 여부 체크
 * @param value
 * @returns
 */
function isNull( value ) {
	if ( value == null || value == undefined || value == ""){
		return true;
	}
	return false;
}

/**
 * 
 * @param objArr[{key, value, min, max},{...}]
 * @returns
 */
function validChk ( objArr ){
   var retObj = {ret:true, msg:""};
   objArr.some(function( obj ){
      var values = obj.key.split('_');
      //유효성 체크
      if ( obj.range == true && values[0] == "NUM"){
            retObj = valideChk2(values[0], obj.value, values[1], values[2]);
      }
      else if ( obj.min == undefined && obj.max == undefined ){
         retObj = valideChkNotMinNotmax(obj.key, obj.value);
      }
      else if (obj.key == "PROXYPORT_PATTERN"){
		  var commaChk = obj.value.split(',');
		  
		  for(var i=0; i<commaChk.length; i++){
			if(commaChk[i].includes('-')){
				var hyphenChk = commaChk[i].split('-');
				
				for(var j=0; j<hyphenChk.length; j++){
					retObj = valideChk(obj.key, hyphenChk[j]);
					
					if(!retObj.ret){
						break;
					}
				}
			} else {
				retObj = valideChk(obj.key, commaChk[i]);	
			}
			
			if(!retObj.ret){
				break;
			}
		  }
	  }
      else{
         if (obj.required == null || obj.required == undefined){
            retObj = valideChk(obj.key, obj.value, true, obj.min, obj.max);
         }
         else{
            retObj = valideChk(obj.key, obj.value, obj.required, obj.min, obj.max);
         }
      }
      retObj.msg = retObj.msg.replace("[0]", obj.text);
      if ( !retObj.ret ){
         return retObj;
      }
   });
   
   return retObj;
}


/**
 * 값이 동일한지 확인
 * @param pswd
 * @returns
 */
function sameValidChk ( val1, val2 ){
	if ( val1 != val2 ){
		return false;
	}
	return true;
}

/**
 * 길이 체크(최대값 체크)
 * @param value
 * @param max
 * @returns true, false
 */
function maxLengthChk( value, max ){
	return lengthChk( value, 0, max);
}

/**
 * 길이 체크
 * @param value (체크할 값)
 * @param min (n보다 작을 수 없다.)
 * @param max (0:체크안함, n : n보다 클수 없다.) 
 * @returns true, false
 */
function lengthChk( value, min, max, required){
	var retObj = {ret:true, msg:""};
	
	if (required == false && isNull(value)){
		return retObj;
	}
	
	//최소값 체크
	if ( min !=undefined && value.length < min ){
		retObj.ret=false;
		retObj.msg+="[0](은/는) 최소 "+min+"자릿수";
	}
	
	//최대값 체크
	if ( max !=0 && value.length > max ){
		retObj.ret=false;
		retObj.msg+="[0](은/는)  최대 "+max+"자릿수";
	}
	if(!retObj.ret){
		retObj.msg+="까지 입력해 주시기바랍니다.";
	}
	return retObj;
}

/**
 * 범위 체크
 * @param value (체크할 값)
 * @param min (n보다 작을 수 없다.)
 * @param max (0:체크안함, n : n보다 클수 없다.) 
 * @returns true, false
 */
function rangeChk( value, min, max){
	var retObj = {ret:true, msg:""};
	if (isNull(value)){
		return retObj;
	}
	
	//최소값 체크
	if ( min ==undefined && value < 0 ){
		retObj.ret=false;
		retObj.msg+="[0](은/는) 0보다 작게 설정할수 없습니다.";
	}
	else if ( Number(value) < Number(min) ){
		retObj.ret=false;
		retObj.msg+="[0](은/는) "+min+"보다 작게 설정할수 없습니다.";
	}
	
	//최대값 체크
	if ( Number(max) !=undefined && Number(max) != 0 &&  Number(value) > Number(max) ){
		retObj.ret=false;
		retObj.msg+="[0](은/는) "+max+"보다 크게 설정할수 없습니다.";
	}
	return retObj;
}

/**
 * 정규식 체크 / 글자수
 * @param key
 * @param value
 * @param required
 * @param min
 * @param max
 * @returns
 */
function valideChk( key, value, required, min, max ){
	
	var retObj = {ret:true, msg:""};
	retObj = lengthChk( value, min, max, required);
	if ( retObj.ret ){
		retObj = regxChk( key, value, required );
	}
	return retObj;
}

/**
 * 정규식 체크
 * @param key
 * @param value
 * @param required
 * @param min
 * @param max
 * @returns
 */
function valideChkNotMinNotmax( key, value ){
   
   var retObj = {ret:true, msg:""};
   retObj = regxChk( key, value, true );
   return retObj;
}


/**
 * 정규식 체크 / 범위
 * @param key
 * @param value
 * @param min
 * @param max
 * @returns
 */
function valideChk2( key, value, min, max ){
	
	var retObj = {ret:true, msg:""};
	retObj = regxChk( key, value );
	if ( retObj.ret ){
		retObj = rangeChk( value, min, max );
	}
	return retObj;
}

/**
 * 정규식 체크
 * @param key
 * @param value
 * @param required
 * @returns true, false
 */
function regxChk( key, value, required){
	var retObj = {ret:true, msg:""};
	var regx ="";
	
	if (required == false && isNull(value)){
		return retObj;
	}
	
	if ( key.indexOf("_PATTERN") > 0 ){
		var pattern = eval(key);
		switch (key) {
		case "PASSWORD_PATTERN":
			if ( !pattern.test(value) ){
				retObj.ret = false;
				retObj.msg="[0](은/는) 영문대/소문자,숫자,특수문자 조합으로만 입력 가능합니다.";
	        }
			else if ( value.search(/\s/) != -1 ){
				retObj.ret = false;
				retObj.msg="[0]에 공백 입력이 불가능합니다.";
	        }
			else if(/(\w)\1\1\1/.test(value)){
				retObj.ret = false;
				retObj.msg="[0]에 동일문자는 4회 이상 반복이 불가능합니다.";
			}
			
			//사전정의 패스워드 확인
			if (adm_policy.pswd_dictionry == "y"){
				$.ajax({
					url: "/pswdDictionary",
					contentType: "application/json; charset=utf-8",
					type: "POST",
					cache: false,
					error: function(e){
						console.log("pswdDictionary err : "+e.responseText);
					},
					success: function(data){
						if ( data == value ){
							retObj.ret = false;
							retObj.msg="사전에 정의된 [0]입니다. 다른 PASSWORD를 사용해주시기 바랍니다.";
						} 
					}
				});
			}
			break;
		case "PASSWORD01_PATTERN":
			if ( !pattern.test(value) ){
				retObj.ret = false;
				retObj.msg="[0](은/는) 영문대/소문자,숫자,특수문자를 사용하세요.";
	        }
			else if ( value.search(/\s/) != -1 ){
				retObj.ret = false;
				retObj.msg="[0]에 공백 입력이 불가능합니다.";
	        }
			else if(/(\w)\1\1\1/.test(value)){
				retObj.ret = false;
				retObj.msg="[0]에 동일문자는 4회 이상 반복이 불가능합니다.";
			}
			break;
		case "DESTIPSPCVIP_PATTERN": 
			var pattern = eval(key);
			var valueArr = value.split(",");
			
			if(valueArr.length > 4) {
				retObj.ret = false;
				retObj.msg="[0]은 최대 4개만 입력 가능합니다.";
			} else {
				for(var i=0; i<valueArr.length; i++){
					if ( !pattern.test(valueArr[i]) && valueArr[i] != "dst" || valueArr[i] == "0.0.0.0" ){
						retObj.ret = false;
						retObj.msg="[0]의 입력값이 유효하지 않습니다.";
					}
				}
			}
			break;
		case "DESTIPSP_PATTERN": case "DESTPORT_PATTERN":
			var pattern = eval(key);
			
			if ( !pattern.test(value) && value != "dst" || value == "0.0.0.0" || value == "::" ){
				retObj.ret = false;
				retObj.msg="[0]의 입력값이 유효하지 않습니다.";
	        }
			break;
		case "IPV46DOMAINDST_PATTERN":
			var pattern = eval(key);
			var valueArr = value.split(",");
			
			if(valueArr.length > 4) {
				retObj.ret = false;
				retObj.msg="[0]은 최대 4개만 입력 가능합니다.";
			} else {
				for(var i=0; i<valueArr.length; i++){
					if (!pattern.test(valueArr[i]) || valueArr[i] == "0.0.0.0" || value == "::"){
						retObj.ret = false;
						retObj.msg="[0]의 입력값이 유효하지 않습니다.";
					}
				}
			}
			break;	
		case "NO_PATTERN":
			var pattern = eval(key);
			
			if ( !pattern.test(value) || value == 0 ){
				retObj.ret = false;
				retObj.msg="[0]의 입력값이 유효하지 않습니다.";
			}
			break;
		case "IPTEXT_PATTERN":
			var pattern = eval(key);
			
			if ( !pattern.test(value) || value == "0.0.0.0" || value == "::" ){
				retObj.ret = false;
				retObj.msg="[0]의 입력값이 유효하지 않습니다.";
	        }
			break;
		case "IP_PATTERN":
			var pattern = eval(key);
			
			if ( !pattern.test(value) || value == "0.0.0.0" || value == "::" ){
				retObj.ret = false;
				retObj.msg="[0]의 입력값이 유효하지 않습니다.";
			}
			break;
		case "NA_IP_PATTERN":
			var pattern = eval(key);
			var valueArr = value.split(",");
			
			if(valueArr.length > 2) {
				retObj.ret = false;
				retObj.msg="[0]은 최대 2개만 입력 가능합니다.";
			} else {
				for(var i=0; i<valueArr.length; i++){
					if (!pattern.test(valueArr[i]) || valueArr[i] == "0.0.0.0" || value == "::"){
						retObj.ret = false;
						retObj.msg="[0]의 입력값이 유효하지 않습니다.";
					}
				}
			}
			break;	
		default:
			var pattern = eval(key);
		
			if ( !pattern.test(value) ){
				retObj.ret = false;
				retObj.msg="[0]의 입력값이 유효하지 않습니다.";
	        }
			break;
		}
	}
	else if ( key != "" ){
		var patternArr = key.split("_");
		var patternAll = "";
		patternArr.some(function( pattern ){
			patternAll+= eval(pattern);
		});
		regx = new RegExp("[^"+patternAll+"]");
		if ( regx.test(value) ){
			retObj.ret = false;
			retObj.msg="[0]의 입력값이 유효하지 않습니다.";
        }
	}
	return retObj;
}

/**
 * 정규식 오류 메시지
 * @returns
 */
function getRegxMsg ( key ){
	
}