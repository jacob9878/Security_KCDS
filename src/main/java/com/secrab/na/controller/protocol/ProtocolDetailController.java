package com.secrab.na.controller.protocol;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProtocolDetailMapper;
import com.secrab.na.mapper.na.ProtocolVerMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ProtocolDetailListVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class ProtocolDetailController {
	private static Logger logger = LoggerFactory.getLogger(ProtocolDetailController.class);
	
	@Autowired
	UserSessionChk userSessionChk;

	@Resource(name="com.secrab.na.mapper.na.ProtocolVerMapper")
	ProtocolVerMapper protocolVerMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolDetailMapper")
	ProtocolDetailMapper protocolDetailMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	//페이지 호출 시 리스트
	@RequestMapping(value={"/protocolDetail"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView protocolDetailListView (HttpServletRequest req, HttpServletResponse res, 
														   @ModelAttribute("protocolDetailListInfo") ProtocolDetailListVO vo, HttpSession httpSession) {
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		menuVO.setUrl("/protocolDetail");
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		
		try {
			logger.info("protocolDetailList Start");
			//Security Check
			String sessionId = userMapper.selAdmSessionIp(userVO.getIp()).get(0).getAdm_session_id();
			int errCode = CommonUtil.checkSecurity(req, res, userVO, sessionId, menuMapper.chkUserAuth(menuVO));
			if (  errCode > 200 ) {
				mav.setViewName(CommonUtil.errorPage(errCode));
			}
			else {
				if(sessionChk.equals("OK")) {

					mav.setViewName("protocol/protocol_detail_list");
					
					List<CodeVO> l4ProtocolCodeList = codeMapper.selectPolicyCodeList("L4_PROTOCOL");
					HashMap<String, Object> codeMap = new HashMap<>();
					codeMap.put("grp", "protocol");
					codeMap.put("grp_name", vo.getSelectL4Protocol());
					vo.setL4ProtocolCodeList(l4ProtocolCodeList);
					List<CodeVO> l7ProtocolCodeList = codeMapper.selectCodeLists(codeMap);
					vo.setL7ProtocolCodeList(l7ProtocolCodeList);
					HashMap<String, Object> protocolMap = new HashMap<>();
					String Protocol="";
					if ( vo.getSelectL4Protocol() != null && vo.getSelectL4Protocol() != "" ) {
						Protocol = vo.getSelectL4Protocol();
						if ( vo.getSelectL7Protocol() != null && vo.getSelectL7Protocol() != "" ) {
							Protocol+="%"+vo.getSelectL7Protocol();
						}
						protocolMap.put("protocol", Protocol);
					}
					vo.setProtocolVerList(protocolVerMapper.selectPolicyProtocolVer(protocolMap));
					
					if ( vo.getSelectProtocolVer() > 0) {
						protocolMap.put("version_idx", vo.getSelectProtocolVer());
						List<ProtocolVersionVO> selectProtocolVer = protocolVerMapper.selectProtocolVerModifyView(protocolMap);
						codeMap.put("grp", "protocol_detail");
						codeMap.put("grp_name", "common");
						List<CodeVO> commonOptionList = getOptionList(selectProtocolVer.get(0).getCommon_options(), codeMapper.selectCodeLists(codeMap));
						vo.setCommonOptionList(commonOptionList);
						codeMap.put("grp", "protocol_detail");
						codeMap.put("grp_name", "detail");
						List<CodeVO> detailOptionList = getOptionList(selectProtocolVer.get(0).getDetail_options(), codeMapper.selectCodeLists(codeMap));
						vo.setDetailOptionList(detailOptionList);
					}
					mav.addObject("protocolDetailListInfo", vo);
					req.getSession().setAttribute("syncTag", vo.getSyncTag() == null ? true : vo.getSyncTag());
					
				} else {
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
		}catch (Exception e) {
			e.printStackTrace();
			logger.error("protocolDetailList select Error : "+e.getMessage());
			mav.setViewName("error/405");
		}
		logger.info("protocolDetailList End");
		return mav;
	}
	
	@RequestMapping(value={"/protocolDetail"}, method= {RequestMethod.POST})
	public String protocolVerListView (HttpServletRequest req, HttpServletResponse res, 
										@ModelAttribute("protocolDetailListInfo") ProtocolDetailListVO vo, RedirectAttributes redirectAttributes, HttpSession httpSession) {
		logger.info("protocolDetailList Redirect Start");
		redirectAttributes.addFlashAttribute("protocolDetailListInfo", vo);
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
		logger.info("protocolDetailList Redirect End");
		return "redirect:/protocolDetail?"+encdeSessionID;
	}
	
	private List<CodeVO> getOptionList(int options, List<CodeVO> optionList) {
		List<CodeVO> selectOptionList = new ArrayList<>();
		for (CodeVO codeVO : optionList) {
			String hex = codeVO.getKey_code();
			if (hex.startsWith("0x") || hex.startsWith("0X")) {
			    hex = hex.substring(2); // "0x" 제거
			}
			int flag = Integer.parseInt(hex, 16);;
			if ((options & flag) == flag) {
				selectOptionList.add(codeVO);
	        }
		}
		return selectOptionList;
	}
}
