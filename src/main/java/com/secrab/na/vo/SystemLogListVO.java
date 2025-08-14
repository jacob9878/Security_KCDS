package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
@ToString
@Getter@Setter
@Alias("SystemLogListVO")
public class SystemLogListVO {
   private List<SystemLogVO> systemLogList;
   private List<CodeVO> levelList;
   //private String filterLanguage;
   
   /*  서버의 종류 
      체계 연동 통제 서버 :1
      범용 보안 통제 서버 :2
    */
   private int selectSystemLogServer = 2;
   private int selectSystemLogLocation = -1;
   
	/* 
	  서버 로그 레벨 
		전체 : 0
		Info : 1
		Debug : 2
		Warning : 4
		Error : 8
		Packet : 16
	*/
   private String selectSystemLogLevel = "";
   private String selectSystemLogType = "";
   private String selectSystemLogDate;
   private String selectSystemLogModule = "";
   private String filterStartDate;
   private String filterEndDate;
   private int selectHideBtn;

   /* 현재 페이지 */
   private int page = 1;
   /* 한페이지에 보여줄 목록수 */
   private int listCount = 10;
   /* 리스트 총 개수 */
   private int count = 0;
   /* 페이지 총 개수 */
   private int pages = 0;
   /* 현재 페이지 시작점 */
   private int pageIndex = 0;
   
   private int errCode = 0;
}