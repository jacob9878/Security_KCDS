package com.secrab.na.vo;

import org.apache.ibatis.type.Alias;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter @Setter
@ToString
@Alias("PolicyVO")
public class PolicyVO {
	
	private int policy_no; //na
	private int idx; //cds
	private int copy_idx; //cds
	private int node=0; //cds
	private int is_copied;//복사 여부
	
	private int direct; //na
	private int connection_dir; //cds
	
	private int demand; //notused
	private int status; //notused
	
	private String name; //na
	private String label; //cds
	
	private int use_yn; //na
	private int enabled; //cds
	
	private int permission; //cds
	
	private String s_ip; //na
	private String src_ip; //cds
	
	private String b_ip; //na
	private String proxy_ip; // cds
	private String b_port;
	
	private String d_ip; //na
	private String d_port; //cds
	private String dst_ip; //cds
	private int dst_port; //cds
	
	private String proxy_port;
	private int log_mode;
	private int log_mask;
	private String log_mask_text; //add
	private String ins_date;
	private String upd_date;
	private int flow_in;
	private int flow_out;
	private String process;

	private String protocol; //add
	private int src_protocol; //add
	private int dst_protocol; //add
	private String protocol_text; //add
	private String src_protocol_name; //add
	private String dst_protocol_name; //add
	
	private String multicast_ip; //add
	
	
	private String flow_in_ver;
	private String flow_out_ver;
	private String flow_in_protocol;
	private String flow_out_protocol;
	
	private int src_options;
	private int dst_options;
	private int proxy_options;
	private String src_options_text;
	private String dst_options_text;
	private String proxy_options_text;
}
