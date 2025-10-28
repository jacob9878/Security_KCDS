package com.secrab.na.controller.protocol;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.ProtocolVerMapper;
import com.secrab.na.mapper.na.UserMapper;
import com.secrab.na.session.SessionConfig;
import com.secrab.na.session.UserSessionChk;
import com.secrab.na.util.CommonUtil;
import com.secrab.na.util.ConstUtil;
import com.secrab.na.util.FileView;
import com.secrab.na.util.MsgUtil;
import com.secrab.na.util.Pbkdf2PasswordEncoderUtil;
import com.secrab.na.vo.AdmActionLogVO;
import com.secrab.na.vo.AdmSessionVO;
import com.secrab.na.vo.AdmUserVO;
import com.secrab.na.vo.CodeVO;
import com.secrab.na.vo.ElasticLogVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.ProtocolVerListVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class ProtocolVerController {
	private static Logger logger = LoggerFactory.getLogger(ProtocolVerController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolVerMapper")
	ProtocolVerMapper protocolVerMapper;
	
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
	@RequestMapping(value={"/protocolVer"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView protocolVerListView (HttpServletRequest req, HttpServletResponse res, 
														   @ModelAttribute("protocolVerListInfo") ProtocolVerListVO vo, HttpSession httpSession) {
		int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		//referer Check
		String refererURL = req.getHeader("referer");
		String urlStr[] = refererURL.split("\\?");
		
		AdmUserVO userVO2 = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String sessonIp = (userVO2.getIp());
		
		try {
			if(req.getHeader("referer") != "") {
				logger.info("protocolVerList Session ID Check Start");
				
				List<AdmSessionVO> sessionList = userMapper.selAdmSessionIp(sessonIp);
				String sessionId = sessionList.get(0).getAdm_session_id();
				
				boolean isValidSessionID = false;
				try {
					isValidSessionID = Pbkdf2PasswordEncoderUtil.matches(sessionId, urlStr[1]);
				} catch (Exception e) {
					try {
						elasticUtils.insertElsLogs(ElasticLogVO.builder().indexs(ConstUtil.ES_SYSTEM).level(ConstUtil.ERROR).node(1).location(1).type(ConstUtil.GENERAL).code(0)
						         .message("Pbkdf2PasswordEncoder Could not create hash").module("kcds_web").build(), "");
					} catch (IOException ioe) {
						logger.error(ioe.getMessage());
					}
				}
				
				if(isValidSessionID == false) {
					mav.setViewName("error/405");
				} else {
					logger.info("protocolVerList Session ID Check End");
			
					if(sessionChk.equals("OK")) {
						AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
						
						menuVO.setUrl("/protocolVer");
						menuLevel = menuMapper.chkUserAuth(menuVO);
						
						if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
							logger.info("protocolVerList Start");
							
							mav.setViewName("protocol/protocol_ver_list");
							
							int nTotalCount = protocolVerMapper.selectProtocolVerCnt(vo);
							int nTotalPages = (nTotalCount%vo.getListCount()) > 0 ? (nTotalCount/vo.getListCount()) + 1 : (nTotalCount/vo.getListCount());
							
							if ( nTotalPages < vo.getPage() ) {
								vo.setPage(1);
							}
							
							// 현재 페이지 시작점
							vo.setPageIndex((vo.getPage() - 1) * vo.getListCount());
							
							List<ProtocolVersionVO> protocolVerList =  protocolVerMapper.selectProtocolVer(vo);
							List<CodeVO> l4ProtocolCodeList = codeMapper.selectPolicyCodeList("L4_PROTOCOL");
							HashMap<String, Object> codeMap = new HashMap<>();
							codeMap.put("grp", "protocol");
							codeMap.put("grp_name", vo.getSelectL4Protocol());
							vo.setL4ProtocolCodeList(l4ProtocolCodeList);
							List<CodeVO> l7ProtocolCodeList = codeMapper.selectCodeLists(codeMap);
							codeMap.put("grp", "protocol_ver_options");
							codeMap.put("grp_name", "common");
							vo.setL7ProtocolCodeList(l7ProtocolCodeList);
							List<CodeVO> commonOptions = codeMapper.selectCodeLists(codeMap);
							codeMap.put("grp_name", "detail");
							vo.setCommonOptions(commonOptions);
							List<CodeVO> detailOptions = codeMapper.selectCodeLists(codeMap);
							vo.setDetailOptions(detailOptions);

							for (ProtocolVersionVO retVo : protocolVerList) {
								retVo.setCommon_options_text(getOptionText(retVo.getCommon_options(), commonOptions));
								retVo.setDetail_options_text(getOptionText(retVo.getDetail_options(), detailOptions));
							}
							vo.setProtocolVerList(protocolVerList);
							vo.setCount(nTotalCount);
							vo.setPages(nTotalPages);
							vo.setProtocol_version("0");
							mav.addObject("protocolVerListInfo", vo);
							req.getSession().setAttribute("syncTag", vo.getSyncTag() == null ? true : vo.getSyncTag());
							
							logger.info("protocolVerList End");
						} else {
							mav.setViewName("error/405");
						}
					} else {
						if(sessionChk.equals("duplicate")) {
							//사용자 세션 삭제
					    	userMapper.delAdmSession(userVO2.getId());
					    	
					    	ReturnVO retVO = new ReturnVO();
							SessionConfig.removeSession(req.getSession().getId());
			    			retVO.setError(MsgUtil.getCodeMsg("LO021"));
			    			req.getSession().setAttribute("ret", retVO);
			    			logMapper.insAdmActionLog(new AdmActionLogVO(userVO2.getId(), userVO2.getIp(), "Logout", MsgUtil.getCodeMsg("LO021")));
							req.getSession().removeAttribute("user");
							mav.setViewName("login/duplicate");
						} else {
							mav.setViewName(sessionChk);
						}
					}
				}
			} else {
				mav.setViewName("error/405");
			}
		}catch (Exception e) {
			e.printStackTrace();
			logger.error("protocolverList select Error : "+e.getMessage());
			mav.setViewName("error/405");
		}
		
		return mav;
	}
	
	@RequestMapping(value={"/protocolVer"}, method= {RequestMethod.POST})
	public String protocolVerListView (HttpServletRequest req, HttpServletResponse res, 
										@ModelAttribute("protocolVerListInfo") ProtocolVerListVO vo, RedirectAttributes redirectAttributes, HttpSession httpSession) {
		logger.info("protocolVerList Redirect Start");
		redirectAttributes.addFlashAttribute("protocolVerListInfo", vo);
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
		logger.info("protocolVerList Redirect End");
		return "redirect:/protocolVer?"+encdeSessionID;
	}
	
	private String getOptionText(int options, List<CodeVO> optionList) {
		StringBuilder str = new StringBuilder();
		for (CodeVO codeVO : optionList) {
			String hex = codeVO.getKey_code();
			if (hex.startsWith("0x") || hex.startsWith("0X")) {
			    hex = hex.substring(2); // "0x" 제거
			}
			int flag = Integer.parseInt(hex, 16);;
			if ((options & flag) == flag) {
				str.append(codeVO.getMsg_code()).append(",");
	        }
		}
		return str.toString().endsWith(",")? str.toString().substring(0, str.length() - 1) : str.toString();
	}
	
	//프로토콜 선택 Select Box
	@RequestMapping(value={"/protocolSelectList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res) throws Exception {
		List<CodeVO> protocolSelectList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("protocolSelectList Start");
			
			protocolSelectList = codeMapper.selectPolicyCode();
			
			map.put("protocolSelectList", protocolSelectList);

		} catch (Exception e) {
			logger.error("protocolSelectList Err " + e);
		}
		
		logger.info("protocolSelectList End");
		
		return map;
	}
	
	@RequestMapping(value={"/protocolVerChk"}, method=RequestMethod.POST)
	public @ResponseBody int protocolVerChkAjax (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolVer) throws Exception {
		int chkValue = 0;
		
		try {
			logger.info("protocolVerChk Start");
			
			chkValue = protocolVerMapper.chkProcotolVer(protocolVer);
			
		} catch (Exception e) {
			logger.error("protocolVerChk Err " + e);
		} 
		
		logger.info("protocolVerChk End");
		
		return chkValue;
	}
	
	@RequestMapping(value={"/protocolVerRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> protocolVerRegistProcess (HttpServletRequest req, HttpServletResponse res, 
												 @RequestBody Map<String, Object> protocolVer, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) protocolVer.get("msg");
		String strResult = "fail";
		try {
			logger.info("Protocol Version Insert Start");
			protocolVerMapper.insProtocolVer(protocolVer);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Protocol Version Insert Err " + e);
			msg = e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Protocol Version Insert End");
		return retMap;
	}
	
	@RequestMapping(value={"/protocolVerModifyView"}, method=RequestMethod.POST)
	public @ResponseBody List<ProtocolVersionVO> protocolVerModifyView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> protocolVer) throws Exception {
		List<ProtocolVersionVO> protocolVerList = new ArrayList<ProtocolVersionVO>();
		
		try {
			logger.info("policyModifyView Start");
			
			protocolVerList = protocolVerMapper.selectProtocolVerModifyView(protocolVer);
			
		} catch (Exception e) {
			logger.error("policyModifyView Err " + e);
		} 
		
		logger.info("policyModifyView End");
		
		return protocolVerList;
	}
	
	@RequestMapping(value={"/protocolVerModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> protocolVerModify (HttpServletRequest req, HttpServletResponse res, 
												 @RequestBody Map<String, Object> protocolVer, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) protocolVer.get("msg");
		String strResult = "fail";
		try {
			logger.info("Protocol Version Modify Start");
			protocolVerMapper.uptProtocolVer(protocolVer);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Protocol Version Modify Err " + e);
			msg = e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Protocol Version Modify End");
		return retMap;
	}
	
	@RequestMapping(value={"/protocolVerDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> protocolVerDelete (HttpServletRequest req, HttpServletResponse res, 
												 @RequestBody Map<String, Object> protocolVer, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		HashMap<String, String> retMap = new HashMap<>();
		String msg = (String) protocolVer.get("msg");
		String strResult = "fail";
		try {
			logger.info("Protocol Version Delete Start");
			String protocol = protocolVer.get("protocol").toString();
			protocol = protocol.substring(protocol.indexOf("_")+1);
			switch (protocol){
			case "CVIP": {
				protocolVerMapper.delCvipTypeMember(protocolVer);
				protocolVerMapper.delCvipType(protocolVer);
				protocolVerMapper.delCvipFrameMember(protocolVer);
				protocolVerMapper.delCvipFrame(protocolVer);
				break;
			}
			case "DSCMS": {
				break;
			}
			case "HTTP": {
				protocolVerMapper.delDomain(protocolVer);
				protocolVerMapper.delMimeType(protocolVer);
				protocolVerMapper.delResCode(protocolVer);
				protocolVerMapper.delMethod(protocolVer);
				break;
			}
			case "JSON": {
				protocolVerMapper.delJsonSchema(protocolVer);
				protocolVerMapper.delJsonUri(protocolVer);
				break;
			}
			case "KMTF": {
				protocolVerMapper.delKmtfHeader(protocolVer);
				break;
			}
			case "LDAP": {
				break;
			}
			case "SMTP": {
				protocolVerMapper.delDomain(protocolVer);
				protocolVerMapper.delBlockWord(protocolVer);
				break;
			}
			default:
				msg = "Unkown Protocol!";
				logger.warn("Protocol Version Delete : "+msg);
			}
			protocolVerMapper.delProtocolVer(protocolVer);
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			strResult = "success";
		} catch (Exception e) {
			logger.error("Protocol Version Delete Err " + e);
			msg = e.getMessage();
		}
		retMap.put("result", strResult);
		retMap.put("msg", msg);
		logger.info("Protocol Version Delete End");
		return retMap;
	}
	
	@RequestMapping(value = "/protocolVerExcel", method = RequestMethod.POST)
	public ModelAndView admLogExcelProcess(HttpServletRequest request, HttpServletResponse response, ProtocolVerListVO vo) throws Exception {
		ModelAndView mav = new ModelAndView("protocol/protocol_ver_list");

		List<ProtocolVersionVO> protocolVerList = protocolVerMapper.selectProtocolVerExcel(vo);
		
		try {
			String realName = "protocolVer.xls";
			SaveExcel(protocolVerList, realName);
			File fileContext = new File(realName);
			if (fileContext.exists()) {
				mav = new ModelAndView(new FileView());
				mav.addObject("sv_name", realName);
				mav.addObject("dw_name", "protocolVer.xls");
				mav.addObject("dw_type", "attachment");
				return mav;
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		vo.setProtocolVerList(protocolVerList);
		mav.addObject("protocolVerListInfo", vo);
		return mav;
	}
	
	private void SaveExcel(List<ProtocolVersionVO> listVO, String filePath) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("프토코롤 버전 관리");

			for (int i=0;i<100;i++) { // 너비를 자동으로 맞춰줌 
				sheet.autoSizeColumn(i);
				sheet.setColumnWidth(i, (sheet.getColumnWidth(i))+1500 );
		    }

		    //기본 설정
			CellStyle cellStyle = workbook.createCellStyle();
			cellStyle.setAlignment(HorizontalAlignment.CENTER);
			cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
			cellStyle.setBorderTop(BorderStyle.THIN);
			cellStyle.setBorderBottom(BorderStyle.THIN);
			cellStyle.setBorderLeft(BorderStyle.THIN);
			cellStyle.setBorderRight(BorderStyle.THIN);
		    cellStyle.setWrapText(true);
		    
		    //타이틀 설정
		    XSSFCellStyle titleCellStyle = (XSSFCellStyle) workbook.createCellStyle();
		    titleCellStyle.setAlignment(HorizontalAlignment.CENTER);
		    titleCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		    titleCellStyle.setBorderTop(BorderStyle.THIN);
		    titleCellStyle.setBorderBottom(BorderStyle.THIN);
		    titleCellStyle.setBorderLeft(BorderStyle.THIN);
		    titleCellStyle.setBorderRight(BorderStyle.THIN);
		    titleCellStyle.setWrapText(true);
		    
		    //font 설정
		    XSSFFont font = (XSSFFont) workbook.createFont();
		    font.setFontName("맑은 고딕");
		    titleCellStyle.setFont(font);
		    titleCellStyle.setFillForegroundColor(new XSSFColor(new byte[] {(byte) 234,(byte) 234,(byte) 234}, null));
		    titleCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		    
		    sheet.setDisplayGridlines(false);

			// Column 너비 지정
			sheet.setColumnWidth(0, 5000); //프로토콜
			sheet.setColumnWidth(1, 7000); //프로토콜 버전
			sheet.setColumnWidth(2, 3500); //사용여부
			sheet.setColumnWidth(3, 10000); //비고
			sheet.setColumnWidth(4, 7000); //등록일시
			sheet.setColumnWidth(5, 7000); //수정일시
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			String [] colNames = { "프로토콜", "프로토콜 버전", "사용여부", "비고", "등록일시", "수정일시"};
			for (int i = 0; i < colNames.length; i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colNames[i]);
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (ProtocolVersionVO vo : listVO) {
				row = sheet.createRow(i+1);

				Cell cell = row.createCell(0);
				cell.setCellValue(vo.getProtocol());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(1);
				cell.setCellValue(vo.getVersion());
				cell.setCellStyle(cellStyle);

				cell = row.createCell(4);
				cell.setCellValue(vo.getIns_date());
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(5);
				cell.setCellValue(vo.getUpd_date());
				cell.setCellStyle(cellStyle);
				
				i++;
			}

			File file = new File(filePath);
			FileOutputStream fileOutput = new FileOutputStream(file);
			workbook.write(fileOutput);
			fileOutput.close();

			workbook.close();
		} catch(Exception ex) {
			ex.printStackTrace();
		}
	}
}
