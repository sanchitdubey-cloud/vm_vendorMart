package com.vendormart.controller;

import com.vendormart.dto.PassBookingForm;
import com.vendormart.model.CustomerPass;
import com.vendormart.model.FestivalEvent;
import com.vendormart.model.PassType;
import com.vendormart.model.User;
import com.vendormart.service.EventService;
import com.vendormart.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final EventService eventService;
    private final UserService userService;

    public CustomerController(EventService eventService, UserService userService) {
        this.eventService = eventService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User customer = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("customer", customer);
        model.addAttribute("passes", eventService.getCustomerPasses(customer));
        model.addAttribute("upcomingEvents", eventService.getAllEvents());
        return "customer/dashboard";
    }

    @GetMapping("/events/{eventId}/buy-pass")
    public String buyPassForm(@PathVariable Long eventId, Authentication authentication, Model model) {
        FestivalEvent event = eventService.findById(eventId).orElse(null);
        if (event == null) {
            return "redirect:/events";
        }
        User customer = userService.findByEmail(authentication.getName()).orElseThrow();
        PassBookingForm form = new PassBookingForm();
        form.setHolderName(customer.getFullName());
        form.setHolderEmail(customer.getEmail());
        form.setHolderPhone(customer.getPhone());
        form.setHolderCity(customer.getCity());
        form.setPassType(PassType.GENERAL);

        model.addAttribute("event", event);
        model.addAttribute("passForm", form);
        model.addAttribute("passTypes", PassType.values());
        return "customer/buy-pass";
    }

    @PostMapping("/events/{eventId}/buy-pass")
    public String submitPassBooking(@PathVariable Long eventId,
                                    @Valid @ModelAttribute("passForm") PassBookingForm form,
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
            model.addAttribute("passTypes", PassType.values());
            return "customer/buy-pass";
        }
        User customer = userService.findByEmail(authentication.getName()).orElseThrow();
        try {
            CustomerPass issued = eventService.issueCustomerPass(event, customer, form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your official Festival ID Pass (" + issued.getUniquePassId() + ") is ready!");
            return "redirect:/passes/" + issued.getUniquePassId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("event", event);
            model.addAttribute("passTypes", PassType.values());
            model.addAttribute("errorMessage", ex.getMessage());
            return "customer/buy-pass";
        }
    }
}
