package com.vendormart.controller;

import com.vendormart.model.FestivalEvent;
import com.vendormart.model.Role;
import com.vendormart.model.User;
import com.vendormart.repository.CustomerPassRepository;
import com.vendormart.repository.UserRepository;
import com.vendormart.repository.VendorRegistrationRepository;
import com.vendormart.service.EventService;
import com.vendormart.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    private final EventService eventService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final VendorRegistrationRepository vendorRegistrationRepository;
    private final CustomerPassRepository customerPassRepository;

    public HomeController(EventService eventService,
                          UserService userService,
                          UserRepository userRepository,
                          VendorRegistrationRepository vendorRegistrationRepository,
                          CustomerPassRepository customerPassRepository) {
        this.eventService = eventService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.vendorRegistrationRepository = vendorRegistrationRepository;
        this.customerPassRepository = customerPassRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<FestivalEvent> allEvents = eventService.getAllEvents();
        model.addAttribute("featuredEvents", allEvents.stream().limit(6).toList());
        model.addAttribute("totalEvents", allEvents.size());
        model.addAttribute("totalOrganizers", userRepository.countByRole(Role.ORGANIZER));
        model.addAttribute("totalVendors", userRepository.countByRole(Role.VENDOR));
        model.addAttribute("totalStallsBooked", vendorRegistrationRepository.count());
        model.addAttribute("totalPassesIssued", customerPassRepository.count());
        return "index";
    }

    @GetMapping("/events")
    public String events(@RequestParam(required = false) String q,
                         @RequestParam(required = false) String category,
                         @RequestParam(required = false) String state,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "9") int size,
                         @RequestParam(defaultValue = "date_asc") String sort,
                         Model model) {
        var eventPage = eventService.searchEventsPaged(q, category, state, page, size, sort);
        model.addAttribute("events", eventPage.getContent());
        model.addAttribute("eventPage", eventPage);
        model.addAttribute("categories", eventService.getDistinctCategories());
        model.addAttribute("states", eventService.getDistinctStates());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("selectedCategory", category == null ? "" : category);
        model.addAttribute("selectedState", state == null ? "" : state);
        model.addAttribute("selectedSort", sort);
        return "events";
    }

    @GetMapping("/events/{id}")
    public String eventDetail(@PathVariable Long id, Authentication authentication, Model model) {
        FestivalEvent event = eventService.findById(id).orElse(null);
        if (event == null) {
            return "redirect:/events";
        }
        model.addAttribute("event", event);
        model.addAttribute("vendorRegistrations", eventService.getEventVendorRegistrations(event));

        boolean alreadyRegistered = false;
        if (authentication != null && authentication.isAuthenticated()) {
            User user = userService.findByEmail(authentication.getName()).orElse(null);
            if (user != null && user.getRole() == Role.VENDOR) {
                alreadyRegistered = eventService.isVendorRegisteredForEvent(event, user);
            }
        }
        model.addAttribute("alreadyRegistered", alreadyRegistered);
        return "event-detail";
    }

    @GetMapping("/dashboard")
    public String dashboardRedirect(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        return switch (user.getRole()) {
            case ADMIN -> "redirect:/admin";
            case ORGANIZER -> "redirect:/organizer/dashboard";
            case VENDOR -> "redirect:/vendor/dashboard";
            case CUSTOMER -> "redirect:/customer/dashboard";
        };
    }
}
