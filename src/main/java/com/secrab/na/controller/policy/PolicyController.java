package com.secrab.na.controller.policy;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
import com.secrab.na.mapper.cds.CdsCodeMapper;
import com.secrab.na.mapper.cds.CdsPolicyMapper;
import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.mapper.na.LogMapper;
import com.secrab.na.mapper.na.MenuMapper;
import com.secrab.na.mapper.na.NaIpmacMapper;
import com.secrab.na.mapper.na.PolicyMapper;
import com.secrab.na.mapper.na.ProtocolVerMapper;
import com.secrab.na.mapper.na.ProxyConfigMapper;
import com.secrab.na.mapper.na.ServerInfoMapper;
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
import com.secrab.na.vo.IpmacVO;
import com.secrab.na.vo.MenuVO;
import com.secrab.na.vo.PolicyListVO;
import com.secrab.na.vo.PolicyVO;
import com.secrab.na.vo.ProtocolVersionVO;
import com.secrab.na.vo.ReturnVO;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Controller
public class PolicyController {
	private static Logger logger = LoggerFactory.getLogger(PolicyController.class);
	
	@Autowired
	UserSessionChk userSessionChk;
	
	@Resource(name="com.secrab.na.mapper.na.PolicyMapper")
	PolicyMapper policyMapper;
	
	@Resource(name="com.secrab.na.mapper.na.MenuMapper")
	MenuMapper menuMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProtocolVerMapper")
	ProtocolVerMapper protocolVerMapper;
	
	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	
	@Resource(name="com.secrab.na.mapper.na.LogMapper")
	LogMapper logMapper;
	
	@Resource(name="com.secrab.na.mapper.na.UserMapper")
	UserMapper userMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ProxyConfigMapper")
	ProxyConfigMapper proxyConfigMapper;
	
	@Resource(name="com.secrab.na.mapper.na.ServerInfoMapper")
	ServerInfoMapper serverInfoMapper;

	@Resource(name="com.secrab.na.mapper.na.NaIpmacMapper")
	NaIpmacMapper naIpmacMapper;
	
	@Autowired
	private CdsPolicyMapper cdsPolicyMapper;
	
	@Autowired
	private CdsCodeMapper cdsCodeMapper;
	
	@Resource(name="com.secrab.na.elastic.ElasticUtil")
	ElasticUtil elasticUtils = new ElasticUtil();
	
	/**
	 * 정책 조회
	 * @param req
	 * @param res
	 * @param vo
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policy"}, method= {RequestMethod.GET})
	public @ResponseBody ModelAndView policyListView (HttpServletRequest req, HttpServletResponse res, 
													  @ModelAttribute("policyListInfo") PolicyListVO vo,
													  HttpSession httpSession){
		int menuLevel = 0;
		MenuVO menuVO = new MenuVO();
		ModelAndView mav = new ModelAndView();
		
		String sessionChk = userSessionChk.getUserSessionInfo(req, res, httpSession);
		
		//referer Check
		String refererURL = req.getHeader("referer");
		String urlStr[] = refererURL.split("\\?");
		
		AdmUserVO userVO2 = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String sessonIp = (userVO2.getIp());
		
		if(req.getHeader("referer") != "") {
			logger.info("policyList Session ID Check Start");
			
			List<AdmSessionVO> sessionList;
			String sessionId = "";
			try {
				sessionList = userMapper.selAdmSessionIp(sessonIp);
				sessionId = sessionList.get(0).getAdm_session_id();
			} catch (Exception e1) {
				e1.printStackTrace();
			}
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
				logger.info("policyList Session ID Check End");
				
				if(sessionChk.equals("OK")) {
					AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
					
					menuVO.setUrl("/policy");
					try {
						menuLevel = menuMapper.chkUserAuth(menuVO);
					} catch (Exception e1) {
						e1.printStackTrace();
					}
					
					if((999 > menuLevel && menuLevel >= userVO.getLevel()) || userVO.getLevel() == 999) {
						logger.info("policyList Start");
						mav.setViewName("policy/policy_list");
						try {
							boolean searchFlag = false;
							if ( (vo.getSelectPolicySrcIp() != null && vo.getSelectPolicySrcIp() != "")  
									|| (vo.getSelectPolicySrcPort() != null && vo.getSelectPolicySrcPort() != "")
									|| (vo.getSelectPolicyDstIp() != null && vo.getSelectPolicyDstIp() != "")
									|| (vo.getSelectPolicyDstPort() != null && vo.getSelectPolicyDstPort() != "")){
								searchFlag = true;
							}
							
							//common
							int nTotalCount = 0, nTotalPages=0,listCount = vo.getListCount();
							if ( vo.getExportTag() ) { //export 버튼 클릭시 페이징 처리하지 않기 위함.
								vo.setPageIndex(0);
								vo.setListCount(listCount*100);
							}
							else {
								if ( !(userVO2.getNa_pairmode() == ConstUtil.SINGLE_MODE && searchFlag) ) {
									nTotalCount = policyMapper.selectPolicyCnt(vo);
								}
								nTotalPages = (nTotalCount%listCount) > 0 ? (nTotalCount/listCount) + 1 : (nTotalCount/listCount);
								if ( nTotalPages < vo.getPage() ) {
									vo.setPage(1);
								}
								vo.setPageIndex((vo.getPage() - 1) * listCount);
							}
							List<PolicyVO> commonPolicyList = new ArrayList<>();
							if (userVO2.getNa_pairmode() == ConstUtil.SINGLE_MODE && searchFlag) {
								List<PolicyVO> naList = policyMapper.selectUnionPolicy(vo);
								
								try {
									List<PolicyVO> cdsList= cdsPolicyMapper.selectUnionPolicy(vo);
									if ( (vo.getSelectPolicySrcIp() != "" || vo.getSelectPolicySrcPort() != "")
											&& (vo.getSelectPolicyDstIp() != "" || vo.getSelectPolicyDstPort() != "") ) {
										for (PolicyVO naVo : naList) {
											for (PolicyVO cdsVo : cdsList) {
												if ( naVo.getPolicy_no() == cdsVo.getIdx() ) {
													commonPolicyList.add(naVo);
												}
											}
										}
									}
									else {
										Set<Integer> idxSet = new HashSet<>();
										for (PolicyVO naVo : naList) {
										    idxSet.add(naVo.getPolicy_no());
											if( ((vo.getSelectPolicySrcIp() != "" || vo.getSelectPolicySrcPort() != "") && naVo.getDirect() == 1) 
												|| ((vo.getSelectPolicyDstIp() != "" || vo.getSelectPolicyDstPort() != "") && naVo.getDirect() == 2)) {
												commonPolicyList.add(naVo);
											}
										}
		
										for (PolicyVO cdsVo : cdsList) {
											if( ((vo.getSelectPolicySrcIp() != "" || vo.getSelectPolicySrcPort() != "") && cdsVo.getConnection_dir() == 2) 
												|| ((vo.getSelectPolicyDstIp() != "" || vo.getSelectPolicyDstPort() != "") && cdsVo.getConnection_dir() == 1)) {
									    		List<PolicyVO> na = policyMapper.selectPolicyModifyView(new HashMap<String, Object>() {
										    		private static final long serialVersionUID = 1L;
										    		{put("idx", cdsVo.getIdx());}
										    	});
									    		if ( na.size() > 0 ) {
									    			commonPolicyList.add(na.get(0));
									    		}
											}
										}
									}
								}catch (Exception e) {
									logger.error("CDS DB Connect Fail! (1)");
									e.printStackTrace();
								}
								
								// single Mode page
								nTotalCount = commonPolicyList.size();
								nTotalPages = (nTotalCount%listCount) > 0 ? (nTotalCount/listCount) + 1 : (nTotalCount/listCount);
								if ( nTotalPages < vo.getPage() ) {
									vo.setPage(1);
								}
								
								if ( vo.getPage() > 1 ) {
									for (int i = 0; i < listCount*vo.getPage(); i++) {
										commonPolicyList.remove(i);
									}
								}
							}
							
							// 검색 조건이 없는경우(searchflag란것은 검색이 있나 없나의 여부를 따짐.)
							else {
								commonPolicyList = policyMapper.selectPolicy(vo);
								// isBlocked(송수신권한없음) NH 방향 정책은 CDS에만 저장되므로
								// CDS에서 별도 조회하여 공용탭 목록에 합산
								if (userVO2.getNa_pairmode() == ConstUtil.SINGLE_MODE) {
									try {
										
										// 추가된 이유 : 기존에는 검색 조건이 없을때 Na에서만 조회해오고 있어 cds db에 있는 데이터가 조회되지 않고 있었음
										List<PolicyVO> cdsBlockedList = cdsPolicyMapper.selectBlockedOnlyPolicy();
										Set<Integer> naIdxSet = new HashSet<>();
										for (PolicyVO pvo : commonPolicyList) {
											naIdxSet.add(pvo.getPolicy_no());
										}
										int addedCount = 0;
										for (PolicyVO cdsVo : cdsBlockedList) {
											if (!naIdxSet.contains(cdsVo.getIdx())) {
												commonPolicyList.add(cdsVo);
												addedCount++;
											}
										}
										
										// addedCount > 0 일 때만 정렬하는 이유
										//CDS에서 추가된 항목이 없으면, commonPolicyList는 이미 NA DB에서 정렬되어 온 상태 그대로이므로 불필요한 정렬 연산을 하지 않도록 조건을 걸었습니다.
										if (addedCount > 0) {		
											//방향이 N->H 고 송수신 권한이 flow_in=2, flow_out=2 (Block) 정책은 CDS 테이블에만 저장됩니다.
											// is_copied=1 이면 0, is_copied=0 이면 1로 변환하여 복사된 정책이 앞에 오도록 정렬 (DESC 효과)
											commonPolicyList.sort(Comparator
												.comparingInt((PolicyVO p) -> p.getIs_copied() == 1 ? 0 : 1)
												.thenComparingInt(PolicyVO::getPolicy_no));
											nTotalCount += addedCount;
											nTotalPages = (nTotalCount % listCount) > 0
													? (nTotalCount / listCount) + 1
													: (nTotalCount / listCount);
										}
									} catch (Exception e) {
										logger.error("CDS DB Connect Fail! (blocked policy fetch)");
										e.printStackTrace();
									}
								}
							}
						
							//NA
							int naTotalCount =0, naTotalPages=0, nalistCount = vo.getNaListCount();
							if ( vo.getExportTag() ) { //export 버튼 클릭시 페이징 처리하지 않기 위함.
								vo.setPageIndex(0);
								vo.setListCount(nalistCount*100);
							}
							else {
								naTotalCount = policyMapper.selectPolicyCnt(vo);
								naTotalPages = (naTotalCount%nalistCount) > 0 ? (naTotalCount/nalistCount) + 1 : (naTotalCount/nalistCount);
								if ( naTotalPages < vo.getNaPage() ) {
									vo.setNaPage(1);
								}
								vo.setPageIndex((vo.getNaPage() - 1) * vo.getNaListCount());
								vo.setListCount(nalistCount);
							}
							
							List<PolicyVO> naPolicyList =  policyMapper.selectPolicy(vo);
							vo.setListCount(listCount);
	
							//CDS
							int cdsTotalCount = 0, cdsTotalPages=0, cdsListCount = vo.getCdsListCount();
							if ( vo.getExportTag() ) { //export 버튼 클릭시 페이징 처리하지 않기 위함.
								vo.setCdsPageIndex(0);
								vo.setCdsListCount(cdsListCount*100);
							}
							else {
								try {
									cdsTotalCount = cdsPolicyMapper.selectPolicyCnt(vo);
								}catch (Exception e) {
									logger.error("CDS DB Connect Fail!(2)");
								}
								cdsTotalPages = (cdsTotalCount%vo.getCdsListCount()) > 0 ? (cdsTotalCount/vo.getCdsListCount()) + 1 : (cdsTotalCount/vo.getCdsListCount());
								if ( cdsTotalPages < vo.getCdsPage() ) {
									vo.setCdsPage(1);
								}
								// 현재 페이지 시작점
								vo.setCdsPageIndex((vo.getCdsPage() - 1) * vo.getCdsListCount());
								vo.setCdsListCount(cdsListCount);
							}
							
							List<PolicyVO> cdsPolicyList = new ArrayList<>();
							try {
								cdsPolicyList =  cdsPolicyMapper.selectPolicy(vo);
							}catch (Exception e) {
								logger.error("CDS DB Connect Fail!(3)");
							}
							//공통 정책 리스트 생성
							for (int i = 0; i < commonPolicyList.size(); i++) {
								PolicyVO pVO = commonPolicyList.get(i);
								//싱글 모드일때 CDS DB정보 불러와서 리스트 조합
								if (userVO2.getNa_pairmode() == ConstUtil.SINGLE_MODE) {
										HashMap<String, Object> cdsVO = new HashMap<>();
										cdsVO.put("idx", pVO.getPolicy_no());
										try {
											List<PolicyVO> cdsPolicy =  cdsPolicyMapper.selectPolicyModifyView(cdsVO);
											if ( cdsPolicy.size() > 0) {
												//접속 방향에 따라 넣어야할 데이터가 달라짐
												if ( pVO.getDirect() == ConstUtil.CONN_HN) {
													pVO.setD_ip(cdsPolicy.get(0).getDst_ip());
													pVO.setD_port( String.valueOf(cdsPolicy.get(0).getDst_port()));
													pVO.setDst_options(cdsPolicy.get(0).getDst_options());
												}
												else {
													pVO.setS_ip(cdsPolicy.get(0).getSrc_ip());
													pVO.setSrc_options(cdsPolicy.get(0).getSrc_options());
													pVO.setB_ip(cdsPolicy.get(0).getProxy_ip());
													pVO.setB_port(cdsPolicy.get(0).getProxy_port());
													// isBlocked NH(CDS-only): dst_ip='localhost' → d_ip, d_port 표시
													// dst_port=0은 dstPortCheckbox 체크 상태(b_port와 동일)이며
													// JSP의 "d_port eq '0' → b_port 표시" 로직이 자동 처리
													if ("localhost".equals(cdsPolicy.get(0).getDst_ip())) {
														pVO.setD_ip(cdsPolicy.get(0).getDst_ip());
														pVO.setD_port(String.valueOf(cdsPolicy.get(0).getDst_port()));
													}
												}
											}
										}catch (Exception e) {
											logger.error("CDS DB Connect Fail!(4)");
										}
								}
								//출발지 , 목적지 Option 텍스트 생성
								pVO.setSrc_options_text(getEndPointOptionText(pVO.getSrc_options(), "SRC_OPTIONS"));
								pVO.setDst_options_text(getEndPointOptionText(pVO.getDst_options(), "DST_OPTIONS"));
								commonPolicyList.set(i, pVO);
							}
							
							//NA Option 설정
							for (int i = 0; i < naPolicyList.size(); i++) {
								//출발지 , 목적지 Option 텍스트 생성
								naPolicyList.get(i).setSrc_options_text(getEndPointOptionText(naPolicyList.get(i).getSrc_options(), "SRC_OPTIONS"));
								naPolicyList.get(i).setDst_options_text(getEndPointOptionText(naPolicyList.get(i).getDst_options(), "DST_OPTIONS"));
							}
							//CDS Option 설정
							for (int i = 0; i < cdsPolicyList.size(); i++) {
								//출발지 , 목적지 Option 텍스트 생성
								cdsPolicyList.get(i).setSrc_options_text(getEndPointOptionText(cdsPolicyList.get(i).getSrc_options(), "SRC_OPTIONS"));
								cdsPolicyList.get(i).setDst_options_text(getEndPointOptionText(cdsPolicyList.get(i).getDst_options(), "DST_OPTIONS"));
								//logger.info("cdsPolicyList : " + cdsPolicyList.get(i).);
							}
							
							vo.setPolicyList(commonPolicyList);
							vo.setCount(nTotalCount);
							vo.setPages(nTotalPages);
							vo.setNaPolicyList(naPolicyList);
							vo.setNaCount(naTotalCount);
							vo.setNaPages(naTotalPages);
							vo.setCdsPolicyList(cdsPolicyList);
							vo.setCdsCount(cdsTotalCount);
							vo.setCdsPages(cdsTotalPages);
							vo.setSrcOptions(codeMapper.selectPolicyCodeList("SRC_OPTIONS"));
							vo.setDstOptions(codeMapper.selectPolicyCodeList("DST_OPTIONS"));
							vo.setL4ProtocolList(codeMapper.selectPolicyCodeList("L4_PROTOCOL"));
							Map<String, Object> l7Code = new HashMap<>();
							l7Code.put("grp", "protocol");
							if ( CommonUtil.getStringDefault(vo.getSelectL4Protocol(), "") != "" ) {
								l7Code.put("grp_name", vo.getSelectL4Protocol());
								vo.setL7ProtocolList(codeMapper.selectCodeLists(l7Code));
							}
							try {
								vo.setSrcProtocolList(cdsCodeMapper.selectPolicyCodeList("SRC_PROTOCOL"));
								vo.setDstProtocolList(cdsCodeMapper.selectPolicyCodeList("DST_PROTOCOL"));
							}catch (Exception e) {
								logger.error("CDS DB Connect Fail! (5)");
							}
							vo.setLogList(codeMapper.selectPolicyCodeList("LOG_MASK"));
						}
						catch( Exception e) {
							logger.error("policyListInfo ERROR");
							e.printStackTrace();
							mav.setViewName("error/405");
						}
						mav.addObject("policyListInfo", vo);
						logger.info("policyList End");
						String tabId = vo.getTabId() == null ? "#commonPolicy" : vo.getTabId();
						req.getSession().setAttribute("tabId", tabId);
						req.getSession().setAttribute("syncTag", vo.getSyncTag() == null ? true : vo.getSyncTag());
						req.getSession().setAttribute("exportTag", false);
						
						//엑셀 다운로드
						if (vo.getExportTag()) {
							try {
								String realName = tabId.replace("#", "")+".xls";
								if ( tabId.equals("#naPolicy") ) {
									SaveExcel(vo.getNaPolicyList(), realName);
								}
								else if ( tabId.equals("#cdsPolicy") ) {
									SaveExcel(vo.getCdsPolicyList(), realName, ConstUtil.CDS);
								}
								else {
									SaveExcel(vo.getPolicyList(), realName);
								}
								File fileContext = new File(realName);
								if (fileContext.exists()) {
									mav = new ModelAndView(new FileView());
									mav.addObject("sv_name", realName);
									mav.addObject("dw_name", realName);
									mav.addObject("dw_type", "attachment");
								}
							} catch (Exception ex) {
								ex.printStackTrace();
							}
						}
					} else {
						mav.setViewName("error/405");
					}
				} else {
					try {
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
					catch (Exception e) {
						logger.error(e.getMessage());
					}
				}
			}
		} else {
			mav.setViewName("error/405");
		}
		return mav;
	}
	
	/**
	 * 비트 연산 키값 출력
	 * @param options
	 * @param grpName
	 * @return
	 */
	private String getOptionKey( int options, String grpName) {
		StringBuilder str = new StringBuilder();
		try {
			List<CodeVO> optionCodeList = codeMapper.selectPolicyCodeList(grpName);
			for (CodeVO codeVO : optionCodeList) {
				int flag = Integer.parseInt(codeVO.getKey_code());
				if ((options & flag) == flag) {
					str.append(codeVO.getKey_code()).append("/");
		        }
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return str.toString();
	}
	
	/**
	 * 비트 연산 텍스트 출력
	 * 내부 옵션 제외
	 * @param options
	 * @param grpName
	 * @return
	 */
	private String getEndPointOptionText( int options, String grpName) {
		StringBuilder str = new StringBuilder();
		try {
			List<CodeVO> optionCodeList = codeMapper.selectPolicyCodeList(grpName);
			for (CodeVO codeVO : optionCodeList) {
				int flag = Integer.parseInt(codeVO.getKey_code());
				if ( flag != ConstUtil.SRC_OPTION_KCDS && flag!= ConstUtil.SRC_OPTION_IN_TLS && flag != ConstUtil.SRC_OPTION_LABEL ) {
					if ((options & flag) == flag) {
						str.append(codeVO.getMsg_code()).append("<br/>");
			        }
				}
			}
		} catch (Exception e) {
			logger.error("getEndPointOptionText error "+e.getMessage());
			e.printStackTrace();
		}
		return str.toString();
	}

	/**
	 * POST 조회 redirect
	 * @param req
	 * @param res
	 * @param vo
	 * @param params
	 * @param redirectAttributes
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policy"}, method= {RequestMethod.POST})
	public String policyListView (HttpServletRequest req, HttpServletResponse res, @ModelAttribute("policyListInfo") PolicyListVO vo, Map<String, Object> params, 
								  RedirectAttributes redirectAttributes, HttpSession httpSession) {
		logger.info("policyList Redirect Start");
		if(null != params) {
			vo = (PolicyListVO) params.get("policyListInfo");
		}
		redirectAttributes.addFlashAttribute("policyListInfo", vo);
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
		logger.info("policyList Redirect End");
		return "redirect:/policy?"+encdeSessionID;
	}
	
	/**
	 * 프로토콜 버전 조회
	 * @param req
	 * @param res
	 * @param policy
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policyProtocolVerList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> selectAjaxView (HttpServletRequest req, HttpServletResponse res, @RequestBody Map<String, Object> policy){
		List<ProtocolVersionVO> protocolVerList = new ArrayList<ProtocolVersionVO>();
		List<CodeVO> policyProtocolList = new ArrayList<CodeVO>();
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("policyProtocolVerList Start");
			protocolVerList = protocolVerMapper.selectPolicyFilter(policy);
			policyProtocolList = codeMapper.selectPolicyCode();
			map.put("protocolVerList", protocolVerList);
			map.put("policyProtocolList", policyProtocolList);
		} catch (Exception e) {
			logger.error("policyProtocolVerList Err " + e);
		}
		logger.info("policyProtocolVerList End");
		return map;
	}
	
	/**
	 * 출발지 IP 리스트 조회
	 * @param policy
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/getSrcIpList"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> getSrcIpList (@RequestBody Map<String, Object> policy) {
		Map<String, Object> map = new HashMap<>();
		
		try {
			logger.info("getSrcIpList Start");
			List<IpmacVO> ipLists= naIpmacMapper.selectPolicyIpMacModifyView(policy);
			map.put("getSrcIpList", ipLists);
		} catch (Exception e) {
			logger.error("getSrcIpList Err " + e);
		}
		logger.info("getSrcIpList End");
		return map;
	}
	
	/**
	 * 등록 / 수정
	 * @param req
	 * @param res
	 * @param policy
	 * @param httpSession
	 * @return
	 */
	@RequestMapping(value={"/policyRegist"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyRegistProcess (HttpServletRequest req, HttpServletResponse res, 
																  @RequestBody Map<String, Object> policy, HttpSession httpSession){
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String msg = (String) policy.get("msg");
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		boolean blockedOnNa = false; // isBlocked 시 naMap에 localhost 적용 여부 (false면 cdsMap에 적용)
		boolean isBlocked = "2".equals(policy.get("flow_in").toString()) && "2".equals(policy.get("flow_out").toString());
		policy.replace("msg", "");
		Map<String, Object> naMap = new HashMap<>(policy);
//		Map<String, Object> duplicateMap = new HashMap<>(policy);
		Map<String, Object> cdsMap = new HashMap<>(policy);
		try {
			logger.info("Policy Insert Start");
			if ( (int)policy.get("idx") == 0 ){
				int node = CommonUtil.getStringtoIntDefault(proxyConfigMapper.selectProxyConfigValue("node"), 1) ;
				policy.put("node", node);
				int naIdx = CommonUtil.getIntToIntDefault(policyMapper.selectPolicyNo(policy), 1);
				int cdsIdx = CommonUtil.getIntToIntDefault(cdsPolicyMapper.selectCdsNodePolicyNo(policy), 1);
				int idx = (naIdx > cdsIdx ? ++naIdx : ++cdsIdx);
				logger.debug("node : "+node+" naIdx:"+naIdx+" cdsIdx:"+cdsIdx);
				naMap.replace("idx", idx);
				cdsMap.replace("idx", idx);
//				duplicateMap.replace("idx", idx);
			}

			logger.info("Policy Insert Start ("+naMap.get("idx")+")");
			//Source-IP 전체 허용 문구 임시 예외처리
//			if ( !policy.get("src_ip").toString().equals("1.1.1.1-255.255.255.255")) {
//				duplicateMap.put("src_ip", parseList(policy.get("src_ip").toString()));
//				duplicateMap.put("b_port", parseList(policy.get("b_port").toString(),2));
//			}
			//cds protocol 설정
			if ( !policy.get("tabId").toString().equals("#cdsPolicy") ) {
				cdsMap.put("src_protocol", policy.get("cds_protocol"));
				cdsMap.put("dst_protocol", policy.get("cds_protocol"));
			}
			
			if ( policy.get("tabId").toString().equals("#commonPolicy") ) {
				if (userVO.getNa_pairmode() == ConstUtil.SINGLE_MODE) {
					if ( (int)policy.get("connection_dir") == ConstUtil.CONN_HN ) {
						//* NA DATA
						//목적지가 CDS이므로 KCDS_IP 볼 수 있도록 빈값 전달 
						naMap.replace("dst_ip", "");
						//proxy port가 설정된 경우 목적지 port 변경하여 전달
						naMap.replace("dst_port",  Integer.parseInt(policy.get("proxy_port").toString()));
						//목적지가 CDS 이므로 내부 프록시 옵션 전달
						naMap.replace("dst_options", policy.get("proxy_options"));
						
						//* CDS DATA
						//출발지가 NA이므로 KCDS_IP 볼 수 있도록 빈값 전달
						cdsMap.replace("src_ip", "");
						// multicast ip는 출발지에서만 사용하기 때문에 빈값으로 초기화
						cdsMap.replace("multicast_ip", "");
						//출발지가 NA 이므로 Bind IP(cds proxy_ip)는 빈값
						cdsMap.replace("b_ip", "");
						//내부 중계 port가 있는 경우 bind port (CDS policy의 proxy_port)변경
						cdsMap.replace("b_port", (policy.get("proxy_port").toString().equals("0")? policy.get("b_port") : policy.get("proxy_port")));
						//출발지가 NA 이므로 proxy_option 설정
						cdsMap.replace("src_options", changeCdsOptions(policy.get("proxy_options"), ConstUtil.SRC_OPTION_IN_TLS, ConstUtil.SRC_OPTION_TLS));
						//프록시 옵션에 KCDS 옵션이 있다면 SRC_PROTOCL을 KCDSPROTOCOL로 변경
						if ( CommonUtil.checkBitData((int)policy.get("proxy_options"), ConstUtil.SRC_OPTION_KCDS) ) {
							cdsMap.put("src_protocol", ConstUtil.CDS_PROTOCOL_KCDS);
						}
						// UDP인경우 src PROTOCOL TCP 로 변경
						else if ( (int)policy.get("cds_protocol") == ConstUtil.CDS_PROTOCOL_UDP ) {
							cdsMap.put("src_protocol", ConstUtil.CDS_PROTOCOL_TCP);
						}
						//Single H > N인 경우 CDS SRC PROTOCOL은 TCP 설정
						//proxy port는 설정되었으나 목적지 port가 b_port와 동일인 경우 설정
						if (!policy.get("proxy_port").toString().equals("0") && policy.get("dst_port").toString().equals("0") ) {
							cdsMap.replace("dst_port",  Integer.parseInt(policy.get("b_port").toString()));
						}
						
						// 송수신 권한이 미체크인 경우 목적지 ip를 localhost로 변경
						if (isBlocked) { naMap.replace("dst_ip", "localhost"); blockedOnNa = true; }

					}
					else { // Singel / N > H
						//* NA DATA
						//출발지가 CDS이므로 KCDS_IP 볼 수 있도록 빈값 전달
						naMap.replace("src_ip", "");
						//출발지가 CDS 이므로 Bind IP는 빈값
						naMap.replace("b_ip", "");
						//내부 중계 port가 있는 경우 bind port변경
						naMap.replace("b_port", (policy.get("proxy_port").toString().equals("0") ? policy.get("b_port") : policy.get("proxy_port")));
						//출발지가 CDS 이므로 proxy_option 설정
						naMap.replace("src_options", policy.get("proxy_options"));
						//proxy port는 설정되었으나 목적지 port가 b_port와 동일인 경우 설정
						if (!policy.get("proxy_port").toString().equals("0") && policy.get("dst_port").toString().equals("0") ) {
							naMap.replace("dst_port",  Integer.parseInt(policy.get("b_port").toString()));
						}
						
						//* CDS DATA
						//목적지가 NA이므로 KCDS_IP 볼 수 있도록 빈값 전달
						cdsMap.replace("dst_ip", "");
						// 송수신 권한이 미체크인 경우 목적지 ip를 localhost로 변경
						if (isBlocked) cdsMap.replace("dst_ip", "localhost");
						//proxy port가 설정된 경우 목적지 port 변경하여 전달
						cdsMap.replace("dst_port", (policy.get("proxy_port").toString().equals("0") ? 0 : Integer.parseInt(policy.get("proxy_port").toString())));
						//목적지가 NA 이므로 내부 프록시 옵션 전달
						cdsMap.replace("dst_options", changeCdsOptions(policy.get("proxy_options"), ConstUtil.SRC_OPTION_IN_TLS, ConstUtil.SRC_OPTION_TLS));
						//프록시 옵션에 KCDS 옵션이 있다면 DST_PROTOCL을 KCDSPROTOCOL로 변경
						if ( CommonUtil.checkBitData((int)policy.get("proxy_options"), ConstUtil.SRC_OPTION_KCDS) ) {
							cdsMap.put("dst_protocol", ConstUtil.CDS_PROTOCOL_KCDS);
						}// UDP인경우 PROTOCOL TCP 로 변경
						else if ( (int)policy.get("cds_protocol") == ConstUtil.CDS_PROTOCOL_UDP ) {
							cdsMap.put("dst_protocol", ConstUtil.CDS_PROTOCOL_TCP);
						}
					}
				}
				else { // PAIR
					//* NA DATA
					naMap.replace("src_options", ((int)policy.get("src_options")+(int)policy.get("proxy_options")));
					naMap.replace("dst_options", ((int)policy.get("dst_options")+(int)policy.get("proxy_options")));
					//* CDS DATA
					cdsMap.replace("src_ip", "");
					cdsMap.replace("b_ip", "");
					cdsMap.replace("b_port", (policy.get("proxy_port").toString().equals("0") ? policy.get("b_port").toString() : policy.get("proxy_port").toString()));
					// multicast ip는 출발지에서만 사용하기 때문에 빈값으로 초기화
					cdsMap.replace("multicast_ip", "");
					// 목적지 IP는 NA기 때문에 빈값으로 초기화
					cdsMap.replace("dst_ip", "");
					// 송수신 권한이 미체크인 경우 목적지 ip를 localhost로 변경
					if (isBlocked) { naMap.replace("dst_ip", "localhost"); blockedOnNa = true; }
					cdsMap.replace("dst_port", (policy.get("proxy_port").toString().equals("0") ? 0 : Integer.parseInt(policy.get("proxy_port").toString())));
					cdsMap.replace("src_options", changeCdsOptions(policy.get("proxy_options"), ConstUtil.SRC_OPTION_IN_TLS, ConstUtil.SRC_OPTION_TLS));
					cdsMap.replace("dst_options", changeCdsOptions(policy.get("proxy_options"), ConstUtil.SRC_OPTION_IN_TLS, ConstUtil.SRC_OPTION_TLS));
					//프록시 옵션에 KCDS 옵션이 있다면 DST_PROTOCL을 KCDSPROTOCOL로 변경
					if ( CommonUtil.checkBitData((int)policy.get("proxy_options"), ConstUtil.SRC_OPTION_KCDS) ) {
						cdsMap.put("src_protocol", ConstUtil.CDS_PROTOCOL_KCDS);
						cdsMap.put("dst_protocol", ConstUtil.CDS_PROTOCOL_KCDS);
					}else if ( (int)policy.get("cds_protocol") == ConstUtil.CDS_PROTOCOL_UDP ) {
						cdsMap.put("src_protocol", ConstUtil.CDS_PROTOCOL_TCP);
						cdsMap.put("dst_protocol", ConstUtil.CDS_PROTOCOL_TCP);
					}
				}
			}
			else { // 개별 등록 시 옵션 값
				if (userVO.getNa_pairmode() == ConstUtil.SINGLE_MODE) {
					if ( (int)policy.get("connection_dir") == ConstUtil.CONN_HN ) {
						naMap.replace("dst_options", ((int)policy.get("dst_options")+(int)policy.get("proxy_options")));
						cdsMap.replace("src_options", ((int)policy.get("src_options")+changeCdsOptions(policy.get("proxy_options"), ConstUtil.SRC_OPTION_IN_TLS, ConstUtil.SRC_OPTION_TLS)));
					}
					else {
						naMap.replace("src_options", ((int)policy.get("src_options")+(int)policy.get("proxy_options")));
						cdsMap.replace("dst_options", ((int)policy.get("dst_options")+changeCdsOptions(policy.get("proxy_options"), ConstUtil.SRC_OPTION_IN_TLS, ConstUtil.SRC_OPTION_TLS)));
					}
				}
				else {
					naMap.replace("src_options", ((int)policy.get("src_options")+(int)policy.get("proxy_options")));
					naMap.replace("dst_options", ((int)policy.get("dst_options")+(int)policy.get("proxy_options")));
					cdsMap.replace("src_options", ((int)policy.get("src_options")+changeCdsOptions(policy.get("proxy_options"), ConstUtil.SRC_OPTION_IN_TLS, ConstUtil.SRC_OPTION_TLS)));
					cdsMap.replace("dst_options", ((int)policy.get("dst_options")+changeCdsOptions(policy.get("proxy_options"), ConstUtil.SRC_OPTION_IN_TLS, ConstUtil.SRC_OPTION_TLS)));
				}
			}
			logger.debug("NA MAP :: "+naMap.toString());
			logger.debug("CDS MAP :: "+cdsMap.toString());
		} catch (Exception e) {
			logger.error("Policy Insert Err " + e);
			retMap.put("msg", e.getMessage());
			e.printStackTrace();
		}

		try {
			//CDS 정책 등록 (isBlocked 시 naMap에 저장하는 케이스라면 cds는 skip)
			if ( !policy.get("tabId").toString().equals("#naPolicy") && !(isBlocked && blockedOnNa)){
				logger.info("Insert Cds policy");
				cdsPolicyMapper.insUpdPolicy(cdsMap);
			}
			strResult = "success";
		} catch (Exception e) {
			logger.error("insert cds policy err : "+e.getMessage());
			e.printStackTrace();
		}

		if ( strResult == "success" ) {
			try {
				// NA 정책 등록 (isBlocked 시 cdsMap에 저장하는 케이스라면 na는 skip)
				boolean isCommonBlocked = isBlocked && policy.get("tabId").toString().equals("#commonPolicy");
				if ( !policy.get("tabId").toString().equals("#cdsPolicy") && !(isCommonBlocked && !blockedOnNa)) {
					logger.info("Insert Na policy");
					policyMapper.insUpdPolicy(naMap);
					//Source-IP 전체 허용 문구 임시 예외처리
//					if ( !policy.get("src_ip").toString().equals("1.1.1.1-255.255.255.255")) {
//						policyMapper.delDuplicatePolicy(Integer.parseInt(duplicateMap.get("idx").toString()));
//						policyMapper.insDuplicatePolicy(duplicateMap);
//					}
					strResult = "success";
				}
			} catch (Exception e) {
				logger.error("insert na policy err : "+e.getMessage());
				e.printStackTrace();
				try {
					cdsPolicyMapper.delPolicy((Integer)cdsMap.get("idx"));
				} catch (Exception e1) {
					e1.printStackTrace();
				}
				strResult = "fail";
			}
		}
		else {
			strResult = "fail";
		}

		// isBlocked 수정(update) 시, 저장 대상 외 서버에 기존 정책이 남아있으면 삭제
		if (strResult.equals("success") && isBlocked && policy.get("tabId").toString().equals("#commonPolicy") && (int)policy.get("idx") != 0) {
			try {
				if (blockedOnNa) {
					// NA만 저장 -> CDS 기존 정책 삭제
					cdsPolicyMapper.delPolicy((Integer)naMap.get("idx"));
				} else {
					// CDS만 저장 -> NA 기존 정책 삭제
					policyMapper.delPolicy((Integer)cdsMap.get("idx"));
				}
			} catch (Exception e) {
				logger.error("isBlocked policy cleanup err : " + e.getMessage());
				e.printStackTrace();
			}
		}

		try {
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Ins", msg));
		}catch (Exception e) {
			logger.error("insAdmActionLog err :"+e.getMessage());
		}
		retMap.put("result", strResult);
		logger.info("Policy Insert End");
		
		return retMap;
	}
	
	/**
	 * 옵션 값 치환
	 * @param data
	 * @param before
	 * @param after
	 * @return
	 */
	private int changeCdsOptions( Object data, int before, int after ) {
		int options = Integer.parseInt(data.toString());
		if ( CommonUtil.checkBitData(options, before)) {
			options = (options - before) + after;
		}
		return options;
	}
	
	/**
	 * 수정 팝업 데이터 조회
	 * @param httpSession
	 * @param reqMap
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policyModifyView"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, Object> policyModifyView ( HttpSession httpSession, @RequestBody Map<String, Object> reqMap){
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		Map<String, Object> map = new HashMap<>();
		PolicyVO pVO = new PolicyVO();
		try {
			logger.info("policyModifyView Start");
			if ( !reqMap.get("tabId").toString().equals("#cdsPolicy") ) {
				List<PolicyVO> naPolicyList = policyMapper.selectPolicyModifyView(reqMap);
				pVO = naPolicyList.get(0);
				pVO.setProxy_options(pVO.getDst_options());
				//싱글 모드일때 CDS DB정보 불러와서 리스트 조합
				if (userVO.getNa_pairmode() == ConstUtil.SINGLE_MODE && reqMap.get("tabId").toString().equals("#commonPolicy")) {
						List<PolicyVO> cdsPolicyList = new ArrayList<>();  
						try{
							cdsPolicyList = cdsPolicyMapper.selectPolicyModifyView(reqMap);
						}catch(Exception e) {
							logger.error("CDS DB Connect error"+e.getMessage());
						}
						if ( cdsPolicyList.size() > 0) {
							//접속 방향에 따라 넣어야할 데이터가 달라짐
							if ( pVO.getDirect() == ConstUtil.CONN_HN) {
								pVO.setDst_ip(cdsPolicyList.get(0).getDst_ip());
								pVO.setDst_port(cdsPolicyList.get(0).getDst_port());
								pVO.setProxy_options(pVO.getDst_options());
								pVO.setDst_options(cdsPolicyList.get(0).getDst_options());
							}
							else {
								pVO.setSrc_ip(cdsPolicyList.get(0).getSrc_ip());
								pVO.setProxy_port(Integer.toString(cdsPolicyList.get(0).getDst_port()));
								pVO.setB_port(cdsPolicyList.get(0).getProxy_port());
								pVO.setProxy_options(pVO.getSrc_options());
								pVO.setSrc_options(cdsPolicyList.get(0).getSrc_options());
								pVO.setB_ip(cdsPolicyList.get(0).getProxy_ip());
							}
						}
				}
			}
			else {
				List<PolicyVO> cdsPolicyList =  cdsPolicyMapper.selectPolicyModifyView(reqMap);
				pVO = cdsPolicyList.get(0);
				pVO.setProxy_options(pVO.getSrc_options());
			}
			//출발지 , 목적지 Option 텍스트 생성
			pVO.setSrc_options_text(getOptionKey(pVO.getSrc_options(), "SRC_OPTIONS"));
			pVO.setDst_options_text(getOptionKey(pVO.getDst_options(), "DST_OPTIONS"));
			pVO.setProxy_options_text(getOptionKey(pVO.getProxy_options(), "DST_OPTIONS"));
			pVO.setLog_mask_text(getOptionKey(pVO.getLog_mask(), "LOG_MASK"));
			

			reqMap.put("grp", "protocol");
			reqMap.put("grp_name", (pVO.getProtocol_text() != null ? pVO.getProtocol_text().split("_")[0] : ""));
			map.put("l7List", codeMapper.selectCodeLists(reqMap));
			reqMap.put("protocol", (pVO.getProtocol_text() != null ? pVO.getProtocol_text() : ""));
			map.put("protocolVerList", protocolVerMapper.selectPolicyFilter(reqMap));
			map.put("policyList", pVO);
		} catch (Exception e) {
			logger.error("policyModifyView Err " + e);
		} 
		
		logger.info("policyModifyView End");
		return map;
	}

	/**
	 * 정책 삭제
	 * @param req
	 * @param res
	 * @param policy
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policyDelete"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyDeleteProcess (HttpServletRequest req, HttpServletResponse res,  @RequestBody Map<String, Object> policy, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		ArrayList<Integer> idxList = (ArrayList<Integer>) policy.get("idx");
		
		try {
			logger.info("Policy Delete Start");
			
			String msg = policy.get("msg").toString();
			for (int idx : idxList) {
				
				//상세 정책 삭제
				if ( !policy.get("tabId").toString().equals("cdsPolicy") ) {
					policyMapper.delPolicy(idx);
//					policyMapper.delDuplicatePolicy(idx);
				}
				if ( !policy.get("tabId").toString().equals("naPolicy") ) {
					cdsPolicyMapper.delPolicy(idx);
				}
			}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Del", msg));
			
			strResult = "success";
		} catch (Exception e) {
			logger.error("Policy Delete Err " + e);
			retMap.put("msg", e.getMessage());
		}
		logger.info("Policy Delete End");
		retMap.put("result", strResult);
		return retMap;
	}
	/**
	 * 출발지 ip, 중계 port, 방향, 중계 ip가 완전히 동일한게 있는지 체크
	 * @param req
	 * @param res
	 * @param policy
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
//	@RequestMapping(value={"/checkPolicyInfo"}, method=RequestMethod.POST)
//	public @ResponseBody Map<String, String> checkPolicyInfoProcess(HttpServletRequest req, HttpServletResponse res,  @RequestBody Map<String, Object> policy, HttpSession httpSession) {
//		HashMap<String, String> retMap = new HashMap<>();
//		logger.info("Policy checkPolicyInfo Start");
//		try {
//			//임시 전역 아이피 예외처리
//			if ( policy.get("src_ip").toString().equals("1.1.1.1-255.255.255.255")) {
//				retMap.put("result", "ok");
//				return retMap;
//			}
//			int policy_exist = 0;
//			if ( policy.get("proxy_port").toString().equals("0")) {
//				policy.replace("proxy_port", parseList(policy.get("b_port").toString()));
//			}
//			else {
//				policy.replace("proxy_port", parseList(policy.get("proxy_port").toString()));
//			}
//			policy.replace("b_port", parseList(policy.get("b_port").toString()));
//			policy.replace("src_ip", parseList(policy.get("src_ip").toString()));
//			//정책 중복여부 체크
//			if ( !policy.get("tabId").toString().equals("cdsPolicy") ) {
//				policy_exist = policyMapper.checkPolicyInfo(policy);
//			}
//			else {
//				policy_exist = cdsPolicyMapper.checkPolicyInfo(policy);
////				if ( policy_exist > 0 ) {
////					policy_exist = policyMapper.checkPolicyProxyport(policy);
////				}
//			}
//	        if (policy_exist > 0) {
//	            retMap.put("result", "fail");
//        		retMap.put("msg", "sip");
//	        } else {
//	        	policy_exist = policyMapper.checkPolicyProxyport(policy);
//	        	logger.debug("policy_exist>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>"+policy_exist);
//	        	if ( policy_exist > 0 ) {
//	        		retMap.put("result", "fail");
//	        		retMap.put("msg", "proxy_port");
//	        	}
//	        	else{
//	        		retMap.put("result", "ok");
//	        	}
//	        }
//		} catch(Exception e) {
//			e.printStackTrace();
//    		retMap.put("result", "fail");
//    		retMap.put("msg", e.getMessage());
//		}
//		logger.info("Policy checkPolicyInfo End");
//		return retMap;
//	}
	
	/**
	 * 정책 복사
	 * @param req
	 * @param res
	 * @param policy
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policyCopy"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyCopyProcess(HttpServletRequest req, HttpServletResponse res,  @RequestBody Map<String, Object> policy, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		ArrayList<Integer> idxList = (ArrayList<Integer>) policy.get("idx");
		try {
			logger.info("Policy Copy Start");
			
			String msg = policy.get("msg").toString();
			for (int idx : idxList) {
				int node = CommonUtil.getStringtoIntDefault(proxyConfigMapper.selectProxyConfigValue("node"), 1) ;
				policy.put("node", node);
				int naIdx = CommonUtil.getIntToIntDefault(policyMapper.selectPolicyNo(policy), 1);
				int cdsIdx = CommonUtil.getIntToIntDefault(cdsPolicyMapper.selectCdsNodePolicyNo(policy), 1);
				int copyIdx = (naIdx > cdsIdx ? ++naIdx : ++cdsIdx);
				logger.debug("copyIdx:"+copyIdx);
				PolicyVO policyCopy = new PolicyVO(); 
				policyCopy.setIdx(idx);
				policyCopy.setCopy_idx(copyIdx);
				//상세 정책 복사
				if ( !policy.get("tabId").toString().equals("cdsPolicy") ) {
					policyMapper.insCopyPolicy(policyCopy);
				}
				if ( !policy.get("tabId").toString().equals("naPolicy") ) {
					cdsPolicyMapper.insCopyPolicy(policyCopy);
				}
			}
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Copy", msg));
			
			strResult = "success";
		} catch (Exception e) {
			logger.error("Policy Copy Err " + e);
			retMap.put("msg", e.getMessage());
		}
		logger.info("Policy Copy End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	/**
	 * 정책 사용여부 변경
	 * @param req
	 * @param res
	 * @param policy
	 * @param httpSession
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value={"/policyUseYnModify"}, method=RequestMethod.POST)
	public @ResponseBody Map<String, String> policyUseYnModifyProcess(HttpServletRequest req, HttpServletResponse res,  @RequestBody Map<String, Object> policy, HttpSession httpSession) {
		String sourceIP = CommonUtil.getIp(req);
		AdmUserVO userVO = (AdmUserVO) httpSession.getAttribute(SessionConfig.USER_INFO_KEY);
		String strResult = "fail";
		HashMap<String, String> retMap = new HashMap<>();
		try {
			logger.info("Policy UseYn Modify Start");
			
			String msg = policy.get("msg").toString();
				//상세 정책 사용여부 변경
				if ( !policy.get("tabId").toString().equals("cdsPolicy") ) {
					
					policyMapper.policyUseYnModify(policy);
					
				}
				// cds
				if ( !policy.get("tabId").toString().equals("naPolicy") ) {
					
					cdsPolicyMapper.policyUseYnModify(policy);
			
				}
			
			logMapper.insAdmActionLog(new AdmActionLogVO(userVO.getId(), sourceIP, "Upd", msg));
			
			strResult = "success";
		} catch (Exception e) {
			logger.error("Policy UseYn Modify Err " + e);
			retMap.put("msg", e.getMessage());
		}
		logger.info("Policy UseYn Modify End");
		retMap.put("result", strResult);
		return retMap;
	}
	
	/**
	 * excel 저장
	 * @param listVO
	 * @param filePath
	 * @return 
	 */
	private void SaveExcel(List<PolicyVO> listVO, String filePath) {
		SaveExcel(listVO, filePath, ConstUtil.NA);
	}
	private void SaveExcel(List<PolicyVO> listVO, String filePath, int flag) {
		try {
			Workbook workbook = new XSSFWorkbook();
			Sheet sheet = workbook.createSheet("정책 관리");
			int tempDataInt=0;
			String tempDataStr = "";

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
		    int colNo = 0;
			sheet.setColumnWidth(colNo++, 2000); 
			sheet.setColumnWidth(colNo++, 2500); 
			sheet.setColumnWidth(colNo++, (flag == ConstUtil.NA ? 3000 : 6000)); 
			sheet.setColumnWidth(colNo++, (flag == ConstUtil.NA ? 6000 : 3000));
			sheet.setColumnWidth(colNo++, 3000); 
			sheet.setColumnWidth(colNo++, 5000); 
			if(flag== ConstUtil.NA) {
				sheet.setColumnWidth(colNo++, 3000);
				sheet.setColumnWidth(colNo++, 3000);
			}
			sheet.setColumnWidth(colNo++, 4500); 
			sheet.setColumnWidth(colNo++, 4500); 
			sheet.setColumnWidth(colNo++, 4000); 
			sheet.setColumnWidth(colNo++, 5000); 
			sheet.setColumnWidth(colNo++, 4500);
			sheet.setColumnWidth(colNo++, 4000);
			sheet.setColumnWidth(colNo++, 5000);
			
			//Row 생성
			Row row = sheet.createRow(0);

			// Cell 생성
			ArrayList<String> colList;
			if ( flag == ConstUtil.NA){
				String[] naList = { "서비스 번호", "접속방향", "사용 여부", "정책이름", "권한", "프로토콜", "송신 필터","수신 필터","출발지 IP", "중계 IP", "중계 PORT", "출발지 옵션", "목적지 IP", "목적지 PORT", "목적지 옵션"};
				colList = new ArrayList<>(Arrays.asList(naList));
			}
			else{
				String[] cdsList = { "접속방향", "사용 여부", "정책이름", "권한", "출발지 프로토콜", "출발지 IP", "중계 IP", "중계 PORT", "출발지 옵션", "목적지 프로토콜", "목적지 IP", "목적지 PORT", "목적지 옵션"};
				colList = new ArrayList<>(Arrays.asList(cdsList));
			}
			for (int i = 0; i < colList.size(); i++) {
				Cell cell = row.createCell(i);
				cell.setCellValue(colList.get(i));
				cell.setCellStyle(titleCellStyle);
			}

			int i = 0;
			for (PolicyVO vo : listVO) {
				colNo = 0;
				row = sheet.createRow(i+1);
				Cell cell;
				if ( flag == ConstUtil.NA) {
					cell = row.createCell(colNo++);
					cell.setCellValue(vo.getPolicy_no());
					cell.setCellStyle(cellStyle);
				}

				cell = row.createCell(colNo++);
				tempDataInt = (flag == ConstUtil.NA ? vo.getDirect() : vo.getConnection_dir());
				if (tempDataInt == 1 ) {
					cell.setCellValue("H>N");
		        } else {
		        	cell.setCellValue("N>H");
		        }
				cell.setCellStyle(cellStyle);

				cell = row.createCell(colNo++);
				tempDataInt = (flag == ConstUtil.NA ? vo.getUse_yn() : vo.getEnabled());
				if (tempDataInt == 1 ) {
		        	cell.setCellValue("사용");
		        } else {
		        	cell.setCellValue("미사용");
		        }
				cell.setCellStyle(cellStyle);

				cell = row.createCell(colNo++);
				tempDataStr = (flag == ConstUtil.NA ? vo.getName() : vo.getLabel());
	        	cell.setCellValue(tempDataStr);
				cell.setCellStyle(cellStyle);

				cell = row.createCell(colNo++);
				if ( flag == ConstUtil.NA ) {
					if ( vo.getFlow_in() != 2 && vo.getFlow_out() != 2 ) {
						cell.setCellValue("송수신");
					}
					else if ( vo.getFlow_in() != 2 && vo.getFlow_out() == 2 ) {
						cell.setCellValue("수신");				
					}
					else if ( vo.getFlow_in() == 2 && vo.getFlow_out() != 2 ) {
						cell.setCellValue("송신");			
					}
					else {
						cell.setCellValue("권한 없음");			
					}
				}
				else {
					if ( vo.getPermission() == 3 ) {
						cell.setCellValue("송수신");
					}
					else if ( vo.getPermission() == 2 ) {
						cell.setCellValue("수신");				
					}
					else if ( vo.getPermission() == 1 ) {
						cell.setCellValue("송신");			
					}
					else {
						cell.setCellValue("권한없음");
					}
				}
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(colNo++);
				tempDataStr = (flag == ConstUtil.NA ? vo.getProtocol_text() : vo.getSrc_protocol_name());
				cell.setCellValue(tempDataStr);
				cell.setCellStyle(cellStyle);
				
				if ( flag == ConstUtil.NA ) {
					cell = row.createCell(colNo++);
					cell.setCellValue(vo.getFlow_in_ver());
					cell.setCellStyle(cellStyle);
					
					cell = row.createCell(colNo++);
					cell.setCellValue(vo.getFlow_out_ver());
					cell.setCellStyle(cellStyle);
				}
				
				cell = row.createCell(colNo++);
				tempDataStr = (flag == ConstUtil.NA ? vo.getS_ip() : vo.getSrc_ip());
				cell.setCellValue(tempDataStr);
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(colNo++);
				tempDataStr = (flag == ConstUtil.NA ? vo.getB_ip() : vo.getProxy_ip());
				cell.setCellValue(tempDataStr);
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(colNo++);
				tempDataStr = (flag == ConstUtil.NA ? vo.getB_port() : vo.getProxy_port());
				cell.setCellValue(tempDataStr);
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(colNo++);
				tempDataStr =  vo.getSrc_options_text().replace("<br/>", ",");
				cell.setCellValue((tempDataStr.length() > 0 ? tempDataStr.substring(0, tempDataStr.length() - 1): tempDataStr));
				cell.setCellStyle(cellStyle);
				
				if ( flag == ConstUtil.CDS ) {
					cell = row.createCell(colNo++);
					cell.setCellValue(vo.getDst_protocol_name());
					cell.setCellStyle(cellStyle);
				}
				
				cell = row.createCell(colNo++);
				tempDataStr = (flag == ConstUtil.NA ? vo.getD_ip() : vo.getDst_ip());
				cell.setCellValue(tempDataStr);
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(colNo++);
				tempDataStr = (flag == ConstUtil.NA ? vo.getD_port() : Integer.toString(vo.getDst_port()));
				cell.setCellValue(tempDataStr);
				cell.setCellStyle(cellStyle);
				
				cell = row.createCell(colNo++);
				tempDataStr =  vo.getDst_options_text().replace("<br/>", ",");
				cell.setCellValue((tempDataStr.length() > 0 ? tempDataStr.substring(0, tempDataStr.length() - 1): tempDataStr));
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
	
	public static List<String> parseList(String input) {
		return parseList(input, 1);
	}
	/**
	 * 
	 * @param input
	 * @param type 1: ip, 2: port
	 * @return
	 */
	public static List<String> parseList(String input, int type) {
        List<String> list = new ArrayList<>();

        String[] parts = input.split(",");
        for (String part : parts) {
            part = part.trim();
            if (part.contains("-")) {  // 범위
                String[] range = part.split("-");
                list.addAll(type== 1 ? expandIpRange(range[0].trim(), range[1].trim()) : expandRange(range[0].trim(), range[1].trim()));
            } else { // 단일
                list.add(part);
            }
        }
        return list;
    }

    /**
     * 
     * @param start
     * @param end
     * @param type 1: IP, 2: PORT
     * @return
     */
    private static List<String> expandIpRange(String start, String end) {
        List<String> ips = new ArrayList<>();

        BigInteger startNum = ipToBigInt(start);
        BigInteger endNum   = ipToBigInt(end);

        if (startNum.compareTo(endNum) > 0) {
            throw new IllegalArgumentException("IP range invalid: start > end");
        }

        for (BigInteger i = startNum; i.compareTo(endNum) <= 0; i = i.add(BigInteger.ONE)) {
            ips.add(bigIntToIp(i, isIPv6(start)));
        }
        return ips;
    }
    
    private static List<String> expandRange(String start, String end) {
        List<String> ips = new ArrayList<>();
        int startNum = Integer.parseInt(start);
        int endNum = Integer.parseInt(end);

        if ( startNum > endNum ) {
            throw new IllegalArgumentException("IP range invalid: start > end");
        }

        for (int i = startNum; i <= endNum; i++) {
            ips.add(Integer.toString(i));
        }
        return ips;
    }

    /** 문자열 IP → BigInteger */
    private static BigInteger ipToBigInt(String ip) {
        try {
            InetAddress inet = InetAddress.getByName(ip);
            byte[] bytes = inet.getAddress();
            return new BigInteger(1, bytes);
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException("Invalid IP: " + ip);
        }
    }

    /** BigInteger → IP 문자열 */
    private static String bigIntToIp(BigInteger value, boolean ipv6) {
        try {
            byte[] bytes = ipv6 ? toBytes(value, 16) : toBytes(value, 4);
            return InetAddress.getByAddress(bytes).getHostAddress();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** IP 버전 판별 */
    private static boolean isIPv6(String ip) {
        return ip.contains(":");
    }

    /** BigInteger → 고정 길이 byte 배열 */
    private static byte[] toBytes(BigInteger value, int size) {
        byte[] bytes = value.toByteArray();
        byte[] result = new byte[size];

        int srcPos = Math.max(0, bytes.length - size);
        int length = Math.min(bytes.length, size);

        System.arraycopy(bytes, srcPos, result, size - length, length);
        return result;
    }
}