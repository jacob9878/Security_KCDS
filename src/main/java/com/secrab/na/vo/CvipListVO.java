package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("CvipListVO")
public class CvipListVO {
	private List<CvipFrameVO> cvipFrameList;
	private List<CvipFrameMembVO> cvipFrameMemberList;
	private List<CvipTypeVO> cvipTypeList;
	private List<CvipTypeMembVO> cvipTypeMemberList;
	//private String filterLanguage;
	
	/* 리스트 총 개수 */
	private int frameCount = 0;
	private int frameMemCount = 0;
	private int typeCount = 0;
	private int typeMemCount = 0;
	
	private int version_idx = 0;
	private int frame_idx = 0;
	private int frame_member_idx = 0;
	private int type_idx = 0;
	private int type_member_idx = 0;
	private String protocol_version = "";
	private String type = "";
	private String protocol = "";
}
