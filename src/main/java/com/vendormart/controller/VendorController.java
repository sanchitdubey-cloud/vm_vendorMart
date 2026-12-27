package com.vendormart.controller;

import com.vendormart.dto.StallRegistrationForm;
import com.vendormart.model.FestivalEvent;
import com.vendormart.model.StallSize;
import com.vendormart.model.User;
import com.vendormart.model.VendorRegistration;
import com.vendormart.service.EventService;
import com.vendormart.service.UserService;
import com.vendormart.util.IndiaConstants;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vendor")
public class VendorController {

    private final EventService eventService;
    private final UserService userService;

    public VendorController(EventService eventService, UserService userService) {
        this.eventService = eventService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User vendor = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("vendor", vendor);
        model.addAttribute("registrations", eventService.getVendorRegistrations(vendor));
        model.addAttribute("openEvents", eventService.getAllEvents());
        return "vendor/dashboard";
    }

    @GetMapping("/events/{eventId}/register")
    public String registerStallForm(@PathVariable Long eventId, Authentication authentication,
                                    Model model, RedirectAttributes redirectAttributes) {
        FestivalEvent event = eventService.findById(eventId).orElse(null);
        if (event == null) {
            return "redirect:/events";
        }
        User vendor = userService.findByEmail(authentication.getName()).orElseThrow();
        if (eventService.isVendorRegisteredForEvent(event, vendor)) {
            redirectAttributes.addFlashAttribute("infoMessage", "You already have a confirmed stall at this event.");
            return "redirect:/vendor/dashboard";
        }

        StallRegistrationForm form = new StallRegistrationForm();
        form.setStallName(vendor.getBusinessName() != null ? vendor.getBusinessName() : vendor.getFullName() + " Stall");
        form.setStallCategory(vendor.getBusinessCategory() != null ? vendor.getBusinessCategory() : IndiaConstants.BUSINESS_CATEGORIES.get(0));
        form.setProductsShowcase(vendor.getProductDescription() != null ? vendor.getProductDescription() : "");

        model.addAttribute("event", event);
        model.addAttribute("stallForm", form);
        model.addAttribute("stallSizes", StallSize.values());
        model.addAttribute("businessCategories", IndiaConstants.BUSINESS_CATEGORIES);
        return "vendor/register-stall";
    }

    @PostMapping("/events/{eventId}/register")
    public String submitStallRegistration(@PathVariable Long eventId,
                                          @Valid @ModelAttribute("stallForm") StallRegistrationForm form,
                                          BindingResult bindingResult,
                                          Authentication authentication,
                                          Model model,
                                          RedirectAttributes redirectAttributes) {
        FestivalEvent event = eventService.findById(eventId).orElse(null);
        if (event == null) {
            return "redirect:/events";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("event", event);
            model.addAttribute("stallSizes", StallSize.values());
            model.addAttribute("businessCategories", IndiaConstants.BUSINESS_CATEGORIES);
            return "vendor/register-stall";
        }
        User vendor = userService.findByEmail(authentication.getName()).orElseThrow();
        try {
            if ("Other".equalsIgnoreCase(form.getStallCategory() != null ? form.getStallCategory().trim() : "")) {
                if (form.getOtherStallCategory() == null || form.getOtherStallCategory().isBlank()) {
                    throw new IllegalArgumentException("Please enter your custom product category in the 'Other' field.");
                }
                form.setStallCategory(form.getOtherStallCategory().trim());
            }
            VendorRegistration reg = eventService.registerVendorStall(event, vendor, form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Stall confirmed! Stall No. " + reg.getStallNumber() + " (" + reg.getRegistrationCode()
                            + ") booked for \"" + event.getTitle() + "\".");
            return "redirect:/vendor/dashboard";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("event", event);
            model.addAttribute("stallSizes", StallSize.values());
            model.addAttribute("businessCategories", IndiaConstants.BUSINESS_CATEGORIES);
            model.addAttribute("errorMessage", ex.getMessage());
            return "vendor/register-stall";
        }
    }
}
