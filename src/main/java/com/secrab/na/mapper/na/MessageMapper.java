package com.secrab.na.mapper.na;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.secrab.na.vo.MessagesVO;
import com.secrab.na.vo.MsgListVO;


@Repository("com.secrab.na.mapper.na.MessageMapper")
public interface MessageMapper {
	public List<MessagesVO> getMessageAll() throws Exception;
	
	public List<MessagesVO> selectMsg(MsgListVO vo) throws Exception;
	public int selectMsgCnt(MsgListVO vo) throws Exception;
	public void insMsg(Map<String, Object> msg) throws Exception;
	public List<MessagesVO> selectMsgModifyView(Map<String, Object> msg) throws Exception;
	public void uptMsg(Map<String, Object> msg) throws Exception;
	public void delMsg(Map<String, Object> msg) throws Exception;
	public int chkMsgCode(Map<String, Object> msg) throws Exception;
	public List<MessagesVO> selectMessageCodeList(MsgListVO vo) throws Exception;
}
