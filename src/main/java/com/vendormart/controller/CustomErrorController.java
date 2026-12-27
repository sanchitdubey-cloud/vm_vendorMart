package com.vendormart.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request,
                              @RequestParam(required = false) Integer code,
                              Model model) {
        Object statusAttr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = code != null ? code : (statusAttr != null ? Integer.parseInt(statusAttr.toString()) : 500);

        String title = switch (statusCode) {
            case 404 -> "Stall or Page Not Found";
            case 403 -> "Restricted Pavilion Access";
            default -> "Something Went Unexpectedly Wrong";
        };
        String message = switch (statusCode) {
            case 404 -> "The bazaar lane or festival page you're looking for could not be located.";
            case 403 -> "Your current account role does not have permission to enter this section.";
            default -> "Our artisans are tidying up the courtyard. Please return home and try again.";
        };

        model.addAttribute("statusCode", statusCode);
        model.addAttribute("title", title);
        model.addAttribute("message", message);
        return "error";
    }
}
