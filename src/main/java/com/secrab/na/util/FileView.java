package com.secrab.na.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URLEncoder;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.servlet.view.AbstractView;

public class FileView extends AbstractView {
	private static Logger logger = LoggerFactory.getLogger(FileView.class);

	public FileView() {
		this.setContentType("application/octet-stream; charset=utf-8");
	}

	@Override
	protected void renderMergedOutputModel(Map<String, Object> param, HttpServletRequest request, HttpServletResponse response) throws Exception {
		String sv_name = (String)param.get("sv_name");
		String dw_name = (String)param.get("dw_name");
		String dw_type = (String)param.get("dw_type");

		String fileName = URLEncoder.encode(dw_name, "UTF-8").replace("+", " ");

		File file = new File(sv_name);
		response.setContentType(getContentType());
		response.setContentLength((int)file.length());
		response.setHeader("Content-Length", "" + file.length());
		response.setHeader("Content-Transfer-Encoding", "binary;");
		if ("inline".equals(dw_type)) {
			response.setHeader("Content-Disposition", "inline;fileName=\"" + fileName + "\";");
		} else {
			response.setHeader("Content-Disposition", "attachment;fileName=\"" + fileName + "\";");
		}

		BufferedInputStream input = null;
		BufferedOutputStream output = null;
		try {
			input = new BufferedInputStream(new FileInputStream(file));
			output = new BufferedOutputStream(response.getOutputStream());
			FileCopyUtils.copy(input, output);
		} catch(Exception e) {
			logger.error("Err " + e);
		} finally{
			response.flushBuffer();
			if(input != null) try{input.close();}catch(Exception e){}
			if(output != null) try{output.close();}catch(Exception e){}
		}
	}

}
