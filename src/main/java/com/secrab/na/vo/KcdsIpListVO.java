package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("KcdsIpList")
public class KcdsIpListVO {
	private List<KcdsIpVO> kcdsIpList;
	/* 리스트 총 개수 */
	private int count = 0;

}
