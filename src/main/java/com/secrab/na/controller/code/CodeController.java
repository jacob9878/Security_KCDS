package com.secrab.na.controller.code;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.vo.CodeVO;

import jakarta.annotation.Resource;

@Controller
public class CodeController {

	@Resource(name="com.secrab.na.mapper.na.CodeMapper")
	CodeMapper codeMapper;
	List<CodeVO> codeList = new ArrayList<CodeVO>();

	/**
	 * code 리스트 
	 * @param codeGrp
	 * @return
	 */
	@RequestMapping(value="/code/getCodeList")
	public List<CodeVO> getCodeList(String codeGrp) {
		try {
			codeList=codeMapper.selectAllCodeList();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return codeList;
	}
	
	/**
	 * code 리스트의 code 정보 전달
	 * @param codeGrp
	 * @param code
	 * @return
	 */
	@RequestMapping(value="/code/getCode")
	public CodeVO getCode(String codeGrp, String code) {
		
		try {
			codeList=codeMapper.selectAllCodeList();
			for (CodeVO codeVO : codeList) {
				if (codeVO.getKey_code().equals(code)) {
					return codeVO;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	@RequestMapping(value={"/getCodeLists"}, method= {RequestMethod.POST})
	public @ResponseBody Map<String, Object> policyProtocolList (@RequestBody Map<String, Object> code) throws Exception {
		List<CodeVO> codeList = new ArrayList<CodeVO>();
		Map<String, Object> retMap = new HashMap<>();
		try {
			codeList = codeMapper.selectCodeLists(code);
			retMap.put("codeList", codeList);
		} catch (Exception e) {
			retMap.put("msg", e.getMessage());
		}
		return retMap;
	}
	
}