package com.secrab.na.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.secrab.na.vo.MessagesVO;

public class MsgUtil {

	private static Logger logger = LoggerFactory.getLogger(MsgUtil.class);
	public static Map<String, MessagesVO> msgMap = new HashMap<String, MessagesVO>();
	private static int LANGUAGE = 0;

	public static void setMsg(Map<String, MessagesVO> msgs) {
		msgMap = msgs;
	}
	
	public static void setLanguage(int language) {
		LANGUAGE = language;
	}


	/**
	 * 
	 * @param code
	 * @return
	 */
	public static String getCodeMsg(String code) {
		return getMsg(code);
	}

	/**
	 * @param code   ( msgcode )
	 * @param flag   ( 0: code, 1: text)
	 * @param msgArr
	 * @return
	 */
	public static String getCodeMsg(String code, int flag, Object... msgArr) {
		List<String> msgList = new ArrayList<String>();
		for (Object msg : msgArr) {
			msgList.add(msg.toString());
		}
		return getCodeMsg(code, flag, msgList);
	}

	/**
	 * 
	 * @param code
	 * @param msgList
	 * @return
	 */
	public static String getCodeMsg(String code, int flag, List<String> msgList) {
		String msg = getMsg(code);
		for (int i = 0; i < msgList.size(); i++) {
			if (flag == 1) {
				logger.info(getMsg(msgList.get(i)));
				msg = msg.replace("[" + i + "]", getMsg(msgList.get(i)));
			} else {
				msg = msg.replace("[" + i + "]", msgList.get(i));
			}
		}
		return msg;
	}

	/**
	 * 
	 * @param code
	 * @param msgList
	 * @return
	 */
	public static String getCodeMsg(String code, int num1, String value1, int num2, String value2) {
		String msg = getMsg(code);

		msg = msg.replace("[" + num1 + "]", value1);
		msg = msg.replace("[" + num2 + "]", value2);

		return msg;
	}

	/**
	 * javascript에서 사용할 메시지 형식 지정
	 * 
	 * @return
	 */
	public static Map<String, String> getMsgMap() {
		Map<String, String> getMsgMap = new HashMap<String, String>();
		for (String key : msgMap.keySet()) {
			getMsgMap.put(key, getMsg(key));
		}
		return getMsgMap;
	}

	private static String getMsg(String code) {
		String retMsg = "";
		switch (LANGUAGE) {
		case ConstUtil.KOR:
			retMsg = msgMap.get(code).getKor();
			break;
		case ConstUtil.CN:
			retMsg = msgMap.get(code).getCn();
			break;
		case ConstUtil.JP:
			retMsg = msgMap.get(code).getJp();
			break;
		case ConstUtil.ENG:
			retMsg = msgMap.get(code).getEng();
			break;
		default:
			break;
		}
		return retMsg;
	}
}
