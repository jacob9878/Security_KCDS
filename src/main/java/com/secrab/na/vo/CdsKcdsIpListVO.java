package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("CdsKcdsIpList")
public class CdsKcdsIpListVO {
	private List<CdsKcdsIpVO> cdsKcdsIpList;
	//private String filterLanguage;
	
	private String inputAdmIp;
	private String LocalIp;

	/* 현재 페이지 */
	private int page = 1;
	
	/* 리스트 총 개수 */
	private int count = 0;

}
