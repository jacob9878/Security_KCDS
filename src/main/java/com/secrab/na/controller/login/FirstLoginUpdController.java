package com.secrab.na.controller.login;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.elastic.ElasticService;
import com.secrab.na.elastic.ElasticUtil;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MessageMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.MessagesVO;
import com.secrab.na.vo.AdmPolicyVO;
import com.secrab.na.vo.ReturnVO;

@Controller
@RequiredArgsConstructor
public class FirstLoginUpdController {
	
	private static Logger logger = LoggerFactory.getLogger(FirstLoginUpdController.class);
	private final ElasticService elasticService;
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MessageMapper")
	MessageMapper msgMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	//리턴 메시지
	ReturnVO retVO = new ReturnVO();
	
	@RequestMapping(value= {"/firstLoginUpd"}, method = RequestMethod.GET) 
	public String firestLoginUpdError() { return "error/405"; }
	
	@RequestMapping(value= "/firstLoginUpd", method = RequestMethod.POST)
	public ModelAndView firestLoginUpd(AdmUserVO  reqUser, HttpServletRequest req, RedirectAttributes redirectAttributes) {
		ModelAndView mav = new ModelAndView( "redirect:/login" );
		
		try {
			//메시지 가져오기
			List<MessagesVO> msgList = msgMapper.getMessageAll();
			MsgUtil.setMsg(msgList.stream().collect(Collectors.toMap(MessagesVO::getCode, MessagesVO->MessagesVO)));
			String pswd = "";
			
			//Id 빈값은 경우 오류 페이지 호출
			if ( reqUser.getId() == null || reqUser.getId().equals("")) {
				mav.setViewName("redirect:/error/error5");
				return mav;
			}
			
			//Id2 빈값인 경우 ID 미입력 오류 출력
			if ( reqUser.getId2() == null || reqUser.getId2().equals("")) {
				retVO.setError(MsgUtil.getCodeMsg("LO007", 1, "TX001"));
				mav.setViewName("/firstLogin");
				redirectAttributes.addFlashAttribute("ret", retVO);
				return mav;
			}
			
			//password 빈값인 경우 미입력 오류 출력
			if ( reqUser.getPswd() == null || reqUser.getPswd().equals("")) {
				retVO.setError(MsgUtil.getCodeMsg("LO007", 1, "TX002"));
				retVO.setId(reqUser.getId());
				mav.setViewName("/firstLogin");
				redirectAttributes.addFlashAttribute("ret", retVO);
				return mav;
			} else {
				String passwordHashed = "";
				try {
					passwordHashed = Pbkdf2PasswordEncoderUtil.encode(reqUser.getPswd());
				} catch (Exception e) {
					try {
						elasticService.insertElsLogs(ConstUtil.ES_SYSTEM, ConstUtil.NA, 
								ElasticLogVO.builder().level(ConstUtil.ERROR).node(1).location(ConstUtil.LOC_H)
								.type(ConstUtil.GENERAL).message("Pbkdf2PasswordEncoder Could not create hash")
								.module("kcds_web").build());
					} catch (IOException ioe) {
						logger.error(ioe.getMessage());
					}
				}
				pswd = reqUser.getPswd();
				reqUser.setPswd(passwordHashed);
			}
			
			//비밀번호 정책 가져오기
			List<AdmPolicyVO> pswdPolicyList = userMapper.selAdmPolicy(new AdmPolicyVO());
			Map<String, String> pswdPolicy = pswdPolicyList.stream().collect(Collectors.toMap(AdmPolicyVO::getPkey, AdmPolicyVO::getValue));
			reqUser.setAdm_history(Integer.parseInt(pswdPolicy.get("pswd_history")));
			
			//ID 중복 체크
			AdmUserVO admUser = new AdmUserVO();
			admUser.setId(reqUser.getId2());
			admUser = userMapper.selAdmin(admUser);
			
			if ( admUser != null ) {
				retVO.setError(MsgUtil.getCodeMsg("LO009", 1, "TX001"));
				retVO.setId(reqUser.getId());
				mav.setViewName("redirect:/firstLogin");
				redirectAttributes.addFlashAttribute("ret", retVO);
				return mav;
			}
			
			boolean isValidPassword = false;
			
			//비밀번호 정책 설정이 0이 아닌경우에 체크한다.
			if (reqUser.getAdm_history() > 0) {
				//비밀번호 변경 이력 확인
				List<String> pswdHistoryList = logMapper.selAdminPswdHistoryChk(reqUser);
				for (String pswdHash : pswdHistoryList) {
					try {
						isValidPassword = Pbkdf2PasswordEncoderUtil.matches(pswd, pswdHash);
					} catch (Exception e) {
						try {
							elasticService.insertElsLogs(ConstUtil.ES_SYSTEM, ConstUtil.NA, 
									ElasticLogVO.builder().level(ConstUtil.ERROR).node(1).location(ConstUtil.LOC_H)
									.type(ConstUtil.GENERAL).message("Pbkdf2PasswordEncoder Could not create hash")
									.module("kcds_web").build());
						} catch (IOException ioe) {
							logger.error(ioe.getMessage());
						}
					}
					if (isValidPassword) {
						retVO.setError(MsgUtil.getCodeMsg("LO010", 1, "TX002"));
						retVO.setId(reqUser.getId());
						mav.setViewName("redirect:/firstLogin");
						redirectAttributes.addFlashAttribute("ret", retVO);
						return mav;
					}
				}
			}
			
			//ID, 비밀번호 변경
			userMapper.updAdmIpId(reqUser);
			userMapper.updAdmIdPswd(reqUser);
			//비밀번호 변경 이력 기록
			logMapper.updAdmPswdHistory(reqUser);
			logMapper.insAdmPswdHistory(reqUser);
			String msg = MsgUtil.getCodeMsg("LO015", 1, "TX001","TX002");
			msg = msg.replace("[id]", reqUser.getId()).replace("[id2]", reqUser.getId2());
			logMapper.insAdmActionLog(new AdmActionLogVO(reqUser.getId(), CommonUtil.getIp(req), "Login", msg));
		}catch (Exception e) {
			e.printStackTrace();
		}
		
		logger.info("FirstLoginUpdController End!");
		return mav;
	}

}