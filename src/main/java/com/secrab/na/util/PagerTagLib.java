package com.secrab.na.util;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.TagSupport;

public class PagerTagLib extends TagSupport {
	private static final long serialVersionUID = 8558089687545190568L;

	private String pg;					// 현재 페이지 정보(1 ~)
	private int totalCnt = 0;			// 전체 결과 개수
	private String jsFuncNm = "";		// 페이징 함수 이름
	private int groupSize = 0;			// 한 페이지에 보여줄 목록 수
	private int pagingSize = 0;		// 페이징 단위
	private String prevImg = "";
	private String nextImg = "";
	private int styleNo = 0;
	
	public int doStartTag() {
		return SKIP_BODY;
	}
	
	public int doEndTag() throws JspException {
		
		try{
			String prevLabel = "<" +  prevImg+ " />";
			String nextLabel = "<" + nextImg + " />";
			
			JspWriter out = this.pageContext.getOut();
			StringBuffer sb = new StringBuffer();
			
			int cpage = 0;				// 현재 페이지 정보(0~)
			int pageTotal = 0;			// 전체 페이지 수(0~)
			int pageGroupStart = 0;
			int pageGroupEnd = 0;
			int pageRemainder = 0;
			
			if( pg == null || pg.equals("")){
				cpage = 0;
			}else{
				cpage = Integer.parseInt(pg) - 1;
			}
			if ( totalCnt != 0 && groupSize != 0) {
				pageTotal = totalCnt / groupSize;	
				pageRemainder = (totalCnt % groupSize);
			}
			if( pageRemainder!= 0 ){
				pageTotal += 1;
			}
			
			pageGroupStart = (int)(cpage / pagingSize) * pagingSize;
			pageGroupEnd = pageGroupStart + pagingSize;
			
			if(pageGroupEnd >= pageTotal){
				pageGroupEnd = pageTotal;
			}
			
			boolean hasPreviousPage = false;
			boolean hasNextPage = false;
			
			if(cpage + 1 > groupSize)
				hasPreviousPage = true;
			
			if(pageGroupEnd + 1 < pageTotal)
				hasNextPage = true;

			if (hasPreviousPage) sb.append(makeLink(pageGroupStart, prevLabel, "pagingPrev"));
			else if (cpage > 0) sb.append(makeLink(cpage, prevLabel, "pagingPrev"));
			else sb.append(NoLink(prevLabel, "pagingPrev"));
			for (int i = pageGroupStart; i < pageGroupEnd; i++) {
				if (i == cpage) {
					sb.append("<span class=\"on\">").append(i+1).append("</span>");
				} else {
					sb.append(makeLink(i+1, String.valueOf(i+1), ""));
				}
			}
			if (hasNextPage) sb.append(makeLink(pageGroupEnd+1, nextLabel, "pagingNext"));
			else if (cpage+1 < pageTotal) sb.append(makeLink(cpage+2, nextLabel, "pagingNext"));
			else sb.append(NoLink(nextLabel, "pagingNext"));

			out.print(sb.toString());
			out.flush();

			this.release();
			
		}catch(Exception e){
			e.printStackTrace();
		}
		
		return EVAL_PAGE;
	}
	
	private String makeLink(int page, String label, String css) {
		String linkStr = "";
		if ("".equals(css)) {
			linkStr = "<a href=\"#nolink\" onclick=\""+getJsFuncNm()+"('" + page + "')\" onkeypress=\""+getJsFuncNm()+"('" + page + "')\">" + label + "</a>";
		} else {
			linkStr = "<a href=\"#nolink\" class=\"" + css + "\" onclick=\""+getJsFuncNm()+"('" + page + "')\" onkeypress=\""+getJsFuncNm()+"('" + page + "')\">" + label + "</a>";
		}
		
		return linkStr;
	}
	
	private String NoLink(String label, String css) {
		String linkStr = "";
		
		if ("".equals(css)) {
			linkStr = "<a href=\"#nolink\">" + label + "</a>";
		} else {
			linkStr = "<a href=\"#nolink\" class=\"" + css + "\">" + label + "</a>";
		}
		
		return linkStr;
	}
	
	public void release() {
		super.release();
	}
	
	//******************* Getter() & Setter() *****************//
	public String getPg() {
		return pg;
	}
	public void setPg(String pg) {
		this.pg = pg;
	}
	public int getTotalCnt() {
		return totalCnt;
	}
	public void setTotalCnt(int totalCnt) {
		this.totalCnt = totalCnt;
	}
	public String getJsFuncNm() {
		return jsFuncNm;
	}
	public void setJsFuncNm(String jsFuncNm) {
		this.jsFuncNm = jsFuncNm;
	}
	public int getGroupSize() {
		return groupSize;
	}
	public void setGroupSize(int groupSize) {
		this.groupSize = groupSize;
	}
	public int getPagingSize() {
		return pagingSize;
	}

	public void setPagingSize(int pagingSize) {
		this.pagingSize = pagingSize;
	}

	public String getPrevImg() {
		return prevImg;
	}

	public void setPrevImg(String prevImg) {
		this.prevImg = prevImg;
	}

	public String getNextImg() {
		return nextImg;
	}

	public void setNextImg(String nextImg) {
		this.nextImg = nextImg;
	}

	public int getStyleNo() {
		return styleNo;
	}

	public void setStyleNo(int styleNo) {
		this.styleNo = styleNo;
	}
}
