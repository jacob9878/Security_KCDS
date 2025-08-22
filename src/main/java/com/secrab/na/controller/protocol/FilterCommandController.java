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
import com.secrab.na.mapper.na.CommandMapper;
import com.secrab.na.mapper.na.FilterCommandMapper;
import com.secrab.na.mapper.na.FilterMimeMapper;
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
import com.secrab.na.vo.CommandListVO;
import com.secrab.na.vo.CommandVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class FilterCommandController {
	private static Logger logger = LoggerFactory.getLogger(FilterCommandController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.FilterCommandMapper")
	FilterCommandMapper filterCommandMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CommandMapper")
	CommandMapper commandMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	/**
	 * filter_command setting get list
	 * @param req
	 * @param res
	 * @param vo
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/protocol/command"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView menuListView (HttpServletRequest req, HttpServletResponse res, 
													@ModelAttribute("commandListInfo") CommandListVO vo, HttpSession httpSession){
		ModelAndView mav = new ModelAndView();
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		
		try {
			logger.info("filterCommandList Start");
			String sessionId = userMapper.selAdmSessionIp(userVO.getIp()).get(0).getAdm_session_id();
			int errCode = CommonUtil.checkSecurity(req, res, userVO, sessionId, 0);
			if (  errCode > 200 ) {
				mav.setViewName(CommonUtil.errorPage(errCode));
			}else {
				if(sessionChk.equals("OK")) {
					mav.setViewName("protocol/filter_command_list");
					
					// filter_command_list 목록
					vo.setSelectCommand("");
					List<CommandVO> commandList = filterCommandMapper.selectCommand(vo);
					
					int nTotalCount = commandList.size();
					vo.setCommandList(commandList);
					vo.setCommandCount(nTotalCount);
					
					//filter_command list 목록
					List<CommandVO> filterCommandList = filterCommandMapper.selectFilterCommand(vo);
					
					if(filterCommandList == null) {
						vo.setFilterCommandList(null);
						vo.setFilterCommandCount(0);
					}else {
						int nFcTotalCount = filterCommandList.size();
						
						vo.setFilterCommandList(filterCommandList);
						vo.setFilterCommandCount(nFcTotalCount);
					}			
					mav.addObject("commandListInfo", vo);
				        
					
				}else {
					if(sessionChk.equals("duplicate")) {
						//사용자 세션 삭제
				    	userMapper.delAdmSession(userVO.getId());
				    	ReturnVO retVO = new ReturnVO();
						SessionConfig.removeSession(req.getSession().getId());
		    			retVO.setError(MsgUtil.getCodeMsg("LO021"));
		    			req.getSession().setAttribute("ret", retVO);
		    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), userVO.getIp(), "Logout", MsgUtil.getCodeMsg("LO021")));
						req.getSession().removeAttribute("user");
						mav.setViewName("login/duplicate");
					} else {
						mav.setViewName(sessionChk);
					}
				}
			}
		}catch( Exception e ) {
			logger.error(e.toString());
			mav.setViewName("error/405");
		}
		logger.info("filterCommandList End");
		return mav;
	}
	
	@RequestMapping(value={"/protocol/command"}, method= {RequestMethod.POST})
	public String menuListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("commandListInfo") CommandListVO vo, 
								RedirectAttributes redirectAttributes, HttpSession httpSession){
		logger.info("commandListInfo Redirect Start");
		redirectAttributes.addFlashAttribute("commandListInfo", vo);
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
		logger.info("commandListInfo Redirect End");
		return "redirect:/protocol/command?"+encdeSessionID;
	}
	
	/**
	 * filter_command insert
	 * @param req
	 * @param res
	 * @param filterCommand
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/filterCommandRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> filterCommandRegist (
	        HttpServletRequest req, HttpServletResponse res, 
	        @RequestBody Map<String, Object> filterCommand, HttpSession httpSession) {

	    String sourceIP = CommonUtil.getIp(req);
	    AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
	    String strResult = "fail";
	    String msg = filterCommand.get("msg").toString();
	    HashMap<String, String> retMap = new HashMap<>();

	    try {
	        logger.info("filterCommand Insert Start");

	        // 공통 파라미터
	        Integer versionIdx = (Integer) filterCommand.get("version_idx");
	        Integer division = (Integer) filterCommand.get("division");
	        Integer blocked = (Integer) filterCommand.get("blocked");

	        // command_list 꺼내기
	        List<Integer> commandIdxList = (List<Integer>) filterCommand.get("command_idx_list");

	        // 반복 insert
	        for (Integer commandIdx : commandIdxList) {
	            Map<String, Object> param = new HashMap<>();
	            param.put("command_idx", commandIdx);
	            param.put("version_idx", versionIdx);
	            param.put("division", division);
	            param.put("blocked", blocked);

	            filterCommandMapper.insFilterCommand(param);
	        }

	        strResult = "success";

	    } catch (Exception e) {
	        logger.error("filterCommand Insert Err " + e);
	        strResult = "error";
	        msg = e.getMessage();
	    }

	    try {
	        logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
	    } catch (Exception e) {
	        logger.error("insAdmActionLog err :" + e.getMessage());
	        strResult = "error";
	        msg = "insAdmActionLog err :" + e.getMessage();
	    }

	    retMap.put("result", strResult);
	    retMap.put("msg", msg);
	    logger.info("filterCommand Insert End");
	    return retMap;
	}

	
	/**
	 * filterCommand delete
	 * @param req
	 * @param res
	 * @param mimeType
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/filterCommandDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> filterCommandDelete (HttpServletRequest req, HttpServletResponse res, 
															@RequestBody Map<String, Object> filterCommand, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail", msg = filterCommand.get("msg").toString();
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("filterCommand Delete Start");
			 // 받아온 리스트
	        List<Integer> idxList = (List<Integer>) filterCommand.get("filtercomandIdxList");

	        for (Integer idx : idxList) {
	        	
	            Map<String, Object> param = new HashMap<>();
	            param.put("idx", idx); // 쿼리에서 #{idx}로 사용 가능
	            filterCommandMapper.delFilterCommand(param);
	        }

			strResult = "success";
		} catch (Exception e) {
			logger.error("filterCommand Delete Err " + e);
			strResult = "error";
			msg = e.getMessage();
		}
		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
		}catch (Exception e) {
			logger.error("insAdmActionLog err :"+e.getMessage());
			strResult = "error";
			msg = "insAdmActionLog err :"+e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("filterCommand Delete End");
		return retMap;
	}
}
