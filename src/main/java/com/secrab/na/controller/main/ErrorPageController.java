package com.secrab.na.controller.main;

import org.apache.http.HttpStatus;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;

public class ErrorPageController implements ErrorController{

	private String VIEW_PATH = "/error/";

    @RequestMapping(value = "/error")
    public String handleError(HttpServletRequest request) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        if(status != null){
            int statusCode = Integer.valueOf(status.toString());

            if(statusCode == HttpStatus.SC_NOT_FOUND){
                return VIEW_PATH + "404";
            }
            if(statusCode == HttpStatus.SC_INTERNAL_SERVER_ERROR){
                return VIEW_PATH + "500";
            }
            if(statusCode == HttpStatus.SC_FORBIDDEN){
                return VIEW_PATH + "403";
            }
            if(statusCode == HttpStatus.SC_BAD_REQUEST){
                return VIEW_PATH + "400";
            }
        }
        else {
        	return VIEW_PATH + "error";
        }
        return "error";
    }
}
