package com.secrab.na.controller.code;

import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.secrab.na.mapper.na.CodeMapper;
import com.secrab.na.vo.CodeVO;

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
	
}