package com.secrab.na.controller.policy;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.json.simple.JSONObject;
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

import com.secrab.na.mapper.AntivirusMapper;
import com.secrab.na.mapper.LogMapper;
import com.secrab.na.mapper.MenuMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.AntivirusListVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.VirusVO;


@Controller
public class AntivirusController {
	private static Logger logger = LoggerFactory.getLogger(AntivirusController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.AntivirusMapper")
	AntivirusMapper antivirusMapper;
	
	@Resource(name="com.secrab.na.mapper.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.LogMapper")
	LogMapper logMapper;
	
	@RequestMapping(value={"/antivirus"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView antivirusListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("antivirusListInfo") AntivirusListVO vo, HttpSession httpSession) throws Exception {
		int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		if(sessionChk.equals("OK")) {
			AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
			
			menuVO.setUrl("/adm");
			menuLevel = menuMapper.chkUserAuth(menuVO);
			
			if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
				logger.info("antivirusList Start");
				
				mav.setViewName("policy/antivirus_list");
				
				String antivirusDate = vo.getSelectAntivirusDate();
				
				if(antivirusDate != null && antivirusDate != "") {
					String antivirusDateArr[] = antivirusDate.split("-");
					
					vo.setFilterStartDate(antivirusDateArr[0].trim());
					vo.setFilterEndDate(antivirusDateArr[1].trim());
				}
				
				int nTotalCount = antivirusMapper.selectAntivirusCnt(vo);
				int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
				
				if ( nTotalPages < vo.getPages() ) {
					vo.setPage(1);
				}
				
				// 현재 페이지 시작점
				vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
				
				List<VirusVO> antivirusList =  antivirusMapper.selectAntivirus(vo);
				vo.setAntivirusList(antivirusList);
				vo.setCount(nTotalCount);
				vo.setPages(nTotalPages);
				
				mav.addObject("antivirusListInfo", vo);
				
				logger.info("antivirusList End");
			} else {
				mav.setViewName("error/405");
			}
		} else {
			mav.setViewName(sessionChk);
		}
		
		return mav;
	}
	
	@RequestMapping(value={"/antivirus"}, method= {RequestMethod.POST})
	public String antivirusListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("antivirusListInfo") AntivirusListVO vo, Map<String, Object> params, RedirectAttributes redirectAttributes) throws Exception {
		logger.info("antivirusList Redirect Start");
		
		if(null != params) {
			vo = (AntivirusListVO) params.get("antivirusListInfo");
		}
		
		redirectAttributes.addFlashAttribute("antivirusListInfo", vo);
		
		logger.info("antivirusList Redirect End");
		
		return "redirect:/antivirus";
	}
	
	@RequestMapping(value={"/AntivirusRegist"}, method=RequestMethod.POST)
	public ModelAndView AntivirusRegistProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> antivirus, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) antivirus.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Antivirus Insert Start");
			
			antivirusMapper.insAntivirus(antivirus);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
			
		} catch (Exception e) {
			logger.error("Antivirus Insert Err " + e);
		}
		
		logger.info("Antivirus Insert End");
		
		return new ModelAndView("policy/antivirus_list");
	}
	
	@RequestMapping(value={"/antivirusModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<VirusVO> antivirusModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> antivirus) throws Exception {
		List<VirusVO> antivirusList = new ArrayList<VirusVO>();
		
		try {
			logger.info("antivirusModifyView Start");
			
			antivirusList = antivirusMapper.selectAntivirusModifyView(antivirus);
			
		} catch (Exception e) {
			logger.error("antivirusModifyView Err " + e);
		} 
		
		logger.info("antivirusModifyView End");
		
		return antivirusList;
	}
	
	@RequestMapping(value={"/antivirusModify"}, method=RequestMethod.POST)
	public ModelAndView antivirusModifyProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> antivirus, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) antivirus.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Antivirus Modify Start");
			
			antivirusMapper.uptAntivirus(antivirus);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Antivirus Modify Err " + e);
		}
		
		logger.info("Antivirus Modify End");
		
		return new ModelAndView("policy/antivirus_list");
	}
	
	@RequestMapping(value={"/antivirusDelete"}, method=RequestMethod.POST)
	public ModelAndView antivirusDeleteProcess (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> antivirus, HttpSession httpSession) throws Exception {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) antivirus.get("msg");
		String strResult = "fail";
		
		try {
			logger.info("Antivirus Delete Start");
			
			antivirusMapper.delAntivirus(antivirus);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
			
			JSONObject jsonObj = new JSONObject();
			jsonObj.put("result", strResult);
			
			PrintWriter out = res.getWriter(); 
			out.print(jsonObj.toJSONString());
			out.flush();
			out.close();
		} catch (Exception e) {
			logger.error("Antivirus Delete Err " + e);
		}
		
		logger.info("Antivirus Delete End");
		
		return new ModelAndView("policy/antivirus_list");
	}
}
