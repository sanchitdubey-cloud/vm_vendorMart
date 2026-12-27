package com.vendormart.controller;

import com.vendormart.model.CustomerPass;
import com.vendormart.model.Role;
import com.vendormart.model.User;
import com.vendormart.service.EventService;
import com.vendormart.service.QrCodeService;
import com.vendormart.service.UserService;
import com.vendormart.util.IndiaStateMapUtil;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.concurrent.TimeUnit;

@Controller
public class PassController {

    private final EventService eventService;
    private final UserService userService;
    private final QrCodeService qrCodeService;

    public PassController(EventService eventService, UserService userService, QrCodeService qrCodeService) {
        this.eventService = eventService;
        this.userService = userService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/passes/{uniquePassId}")
    public String viewPassIdCard(@PathVariable String uniquePassId,
                                 Authentication authentication,
                                 Model model) {
        CustomerPass pass = eventService.findPassByUniqueId(uniquePassId).orElse(null);
        if (pass == null) {
            return "redirect:/error?code=404";
        }
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        boolean isOwner = user != null && pass.getCustomer().getId().equals(user.getId());
        boolean isEventOrganizer = user != null && user.getRole() == Role.ORGANIZER
                && pass.getEvent().getOrganizer().getId().equals(user.getId());

        if (!isOwner && !isEventOrganizer) {
            return "redirect:/error?code=403";
        }

        model.addAttribute("pass", pass);
        model.addAttribute("event", pass.getEvent());
        model.addAttribute("indiaMapPath", IndiaStateMapUtil.INDIA_SVG_PATH);
        model.addAttribute("statePin", IndiaStateMapUtil.getPinForState(pass.getEvent().getState()));
        return "pass/id-card";
    }

    @GetMapping(value = "/passes/{uniquePassId}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getPassQrCode(@PathVariable String uniquePassId) {
        CustomerPass pass = eventService.findPassByUniqueId(uniquePassId).orElse(null);
        if (pass == null) {
            return ResponseEntity.notFound().build();
        }
        byte[] qrBytes = qrCodeService.generateQrPng(pass.getQrPayload(), 340);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePublic())
                .body(qrBytes);
    }

    @GetMapping("/verify/{uniquePassId}")
    public String verifyPass(@PathVariable String uniquePassId, Model model) {
        CustomerPass pass = eventService.findPassByUniqueId(uniquePassId).orElse(null);
        model.addAttribute("pass", pass);
        model.addAttribute("valid", pass != null && "ACTIVE".equalsIgnoreCase(pass.getStatus()));
        model.addAttribute("searchedId", uniquePassId);
        return "pass/verify";
    }
}
