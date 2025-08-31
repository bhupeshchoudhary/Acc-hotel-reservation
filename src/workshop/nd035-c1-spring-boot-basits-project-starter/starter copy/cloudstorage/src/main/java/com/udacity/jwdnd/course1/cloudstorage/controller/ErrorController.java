package com.udacity.jwdnd.course1.cloudstorage.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;

@Controller
public class ErrorController implements org.springframework.boot.web.servlet.error.ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        
        if (status != null) {
            Integer statusCode = Integer.valueOf(status.toString());
            
            if (statusCode == 404) {
                model.addAttribute("error", "Page not found. The requested page does not exist.");
            } else if (statusCode == 403) {
                model.addAttribute("error", "Access forbidden. You don't have permission to access this resource.");
            } else if (statusCode == 500) {
                model.addAttribute("error", "Internal server error. Please try again later.");
            } else {
                model.addAttribute("error", "An error occurred. Please try again.");
            }
        } else {
            model.addAttribute("error", "An unexpected error occurred. Please try again.");
        }
        
        return "result";
    }
}
