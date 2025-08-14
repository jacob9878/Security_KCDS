package com.secrab.na.vo;

import java.util.List;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
@ToString
@Getter@Setter
@Alias("DpiLogListVO")
public class DpiLogListVO {
   private List<DpiLogVO> dpiLogList;
   private List<CodeVO> codeList;
   private List<CodeVO> typeList;
   private List<CodeVO> levelList;
   private List<CodeVO> protocolList;
   private int selectServer = 2;
   private int selectLocation = -1;
   private String selectLevel = "";
   private String selectType = "";
   private String selectDate;
   private String selectCode = "";
   private String selectSessionId = "";
   private String selectProtocol = "";
   private String selectVersion = "";
   private String selectFilename = "";
   private String selectDetail = "";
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
   private Boolean exportTag = false;
}