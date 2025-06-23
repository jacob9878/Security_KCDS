package com.secrab.na.controller.protocol;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.BlockWordMapper;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.BlockWordListVO;
import com.secrab.na.vo.BlockWordVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class BlockWordController {
	private static Logger logger = LoggerFactory.getLogger(BlockWordController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;

	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.BlockWordMapper")
	BlockWordMapper blockWordMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	@RequestMapping(value={"/protocol/block_word"}, method = {RequestMethod.GET})
	public @ResponseBody ModelAndView blockWordListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("blockWordListInfo")BlockWordListVO vo, HttpSession httpSession){
		ModelAndView mav = new ModelAndView();
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		try {
			logger.info("BlockWordList Start");
			String sessionId = userMapper.selAdmSessionIp(userVO.getIp()).get(0).getAdm_session_id();
			int errCode = CommonUtil.checkSecurity(req, res, userVO, sessionId, 0);
			if (  errCode > 200 ) {
				mav.setViewName(CommonUtil.errorPage(errCode));
			}else {
				if(sessionChk.equals("OK")) {
					logger.info("blockWordList Session Id Check End");
					if(sessionChk.equals("OK")) {
						logger.info("blockWordList Start");
						mav.setViewName("protocol/block_word_list");
						Map<String, Object> codeMap = new HashMap<>();
						codeMap.put("grp_name", "blockWord");
						codeMap.put("grp", "division_options");
						vo.setDivisionOptions(codeMapper.selectCodeLists(codeMap));
						
						List<BlockWordVO> blockWordList = blockWordMapper.selectBlockWordList(vo);
						vo.setBlockWordList(blockWordList);
						vo.setCount(blockWordList.size());
						mav.addObject("blockWordListInfo", vo);
						logger.info("blockWordList END !!");
					}
				}else {
					if(sessionChk.equals("duplicate")) {
						//사용자 세션 삭제
				    	userMapper.delAdmSession(userVO.getId());
				    	ReturnVO retVO = new ReturnVO();
						SessionConfig.removeSession(req.getSession().getId());
		    			retVO.setError(MsgUtil.getCodeMsg("LO021"));
		    			req.getSession().setAttribute("ret", retVO);
		    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), userVO.getIp(), ConstUtil.ADM_LOGOUT, MsgUtil.getCodeMsg("LO021")));
						req.getSession().removeAttribute("user");
						mav.setViewName("login/duplicate");
					} else {
						mav.setViewName(sessionChk);
					}
				}
			}
		}catch(Exception e) {
			e.printStackTrace();
			logger.error("blockWordList select Error : " + e.getMessage());
		}
		return mav;
	}
	
	@RequestMapping(value={"/protocol/block_word"}, method= {RequestMethod.POST})
	public String blockWordListView(HttpServletRequest req, HttpServletResponse res, @ModelAttribute("blockWordListInfo") BlockWordListVO vo, RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("blockWordList Redirect Start");
		redirectAttributes.addFlashAttribute("blockWordListInfo", vo);
		String encdeSessionID = "";
		try {
			encdeSessionID = Pbkdf2PasswordEncoderUtil.encode(httpSession.getId());
		} catch (Exception e) {
			try {
				elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
				         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
			} catch (IOException ioe) {
				logger.error(ioe.getMessage());
			}
		}
		logger.info("blockWordList Redirect End");
		return "redirect:/protocol/block_word?"+encdeSessionID;
	}
	
	@RequestMapping(value= {"/blockWordRegist"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, String> blockWordRegist (HttpServletRequest req, @RequestBody Map<String, Object> word, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) word.get("msg");
		String strResult = "fail";
		try {
			logger.info("blockWord Insert Start");
			blockWordMapper.insBlockWord(word);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, ConstUtil.ADM_INS, msg));
			strResult = "success";
		}catch (Exception e) {
			msg = e.getMessage();
			logger.error("blockWord Insert Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("blockWord Insert End");
		return retMap;
	}
	
	@RequestMapping(value= {"/blockWordModify"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, String> blockWordModify (HttpServletRequest req, @RequestBody Map<String, Object> word, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) word.get("msg");
		String strResult = "fail";
		try {
			logger.info("blockWord Update Start");
			blockWordMapper.uptBlockWord(word);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, ConstUtil.ADM_UPD, msg));
			strResult = "success";
		}catch (Exception e) {
			msg = e.getMessage();
			logger.error("blockWord Update Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("blockWord Update End");
		return retMap;
	}
	
	@RequestMapping(value= {"/blockWordDelete"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, String> blockWordDelete (HttpServletRequest req, @RequestBody Map<String, Object> word, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) word.get("msg");
		String strResult = "fail";
		try {
			logger.info("blockWord Delete Start");
			blockWordMapper.delBlockWord(word);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, ConstUtil.ADM_DEL, msg));
			strResult = "success";
		}catch (Exception e) {
			msg = e.getMessage();
			logger.error("blockWord Delete Err " + e);
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("blockWord Delete End");
		return retMap;
	}
}
