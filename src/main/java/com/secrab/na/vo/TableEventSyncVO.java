package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter@Setter
@ToString
@Alias("TableEventSyncVO")
public class TableEventSyncVO {
	int idx;
	String event;
	int demand;
	int status;
	String note;
	String ins_date;
	String ins_date2;	
	String upd_date;
	String upd_date2;	
	
	public TableEventSyncVO() {
	}
	

	/**
	 * 
	 * @param event
	 * @param demand
	 * @param status
	 * @param note 
	 */
	public TableEventSyncVO(String event, int demand, int status, String note) {
		this.event = event;
		this.demand = demand;
		this.status = status;
		this.note = note;
	}
}
