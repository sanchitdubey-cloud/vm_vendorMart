package com.vendormart.controller;

import com.vendormart.dto.EventForm;
import com.vendormart.model.BannerAsset;
import com.vendormart.model.EventStatus;
import com.vendormart.model.FestivalEvent;
import com.vendormart.model.User;
import com.vendormart.repository.BannerAssetRepository;
import com.vendormart.service.EventService;
import com.vendormart.service.UserService;
import com.vendormart.util.IndiaConstants;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/organizer")
public class OrganizerController {

    private static final Set<String> ALLOWED_BANNER_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_BANNER_BYTES = 5L * 1024L * 1024L;

    private final EventService eventService;
    private final UserService userService;
    private final BannerAssetRepository bannerAssetRepository;

    public OrganizerController(EventService eventService,
                               UserService userService,
                               BannerAssetRepository bannerAssetRepository) {
        this.eventService = eventService;
        this.userService = userService;
        this.bannerAssetRepository = bannerAssetRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User organizer = userService.findByEmail(authentication.getName()).orElseThrow();
        List<FestivalEvent> events = eventService.findByOrganizer(organizer);

        int totalStallsBooked = events.stream().mapToInt(FestivalEvent::getBookedStallsCount).sum();
        int totalPassesIssued = events.stream().mapToInt(FestivalEvent::getSoldPassesCount).sum();
        int openEvents = (int) events.stream().filter(e -> e.getStatus() == EventStatus.OPEN).count();

        model.addAttribute("organizer", organizer);
        model.addAttribute("events", events);
        model.addAttribute("totalStallsBooked", totalStallsBooked);
        model.addAttribute("totalPassesIssued", totalPassesIssued);
        model.addAttribute("openEvents", openEvents);
        return "organizer/dashboard";
    }

    @GetMapping("/events/new")
    public String newEventForm(Model model) {
        EventForm form = new EventForm();
        form.setStartDate(LocalDate.now().plusDays(15));
        form.setEndDate(LocalDate.now().plusDays(19));
        populateFormLookups(model);
        model.addAttribute("eventForm", form);
        model.addAttribute("isEdit", false);
        return "organizer/event-form";
    }

    @PostMapping("/events/new")
    public String createEvent(@Valid @ModelAttribute("eventForm") EventForm form,
                              BindingResult bindingResult,
                              @RequestParam(value = "customBannerFile", required = false) MultipartFile customBannerFile,
                              Authentication authentication,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormLookups(model);
            model.addAttribute("isEdit", false);
            return "organizer/event-form";
        }
        User organizer = userService.findByEmail(authentication.getName()).orElseThrow();
        try {
            applyOtherCategoryAndBanner(form, customBannerFile);
            FestivalEvent created = eventService.createEvent(form, organizer);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Event \"" + created.getTitle() + "\" (" + created.getEventCode() + ") is now live for Vendors & Visitors!");
            return "redirect:/organizer/dashboard";
        } catch (IllegalArgumentException ex) {
            populateFormLookups(model);
            model.addAttribute("isEdit", false);
            model.addAttribute("errorMessage", ex.getMessage());
            return "organizer/event-form";
        }
    }

    @GetMapping("/events/{id}/edit")
    public String editEventForm(@PathVariable Long id, Authentication authentication, Model model,
                                RedirectAttributes redirectAttributes) {
        User organizer = userService.findByEmail(authentication.getName()).orElseThrow();
        FestivalEvent event = eventService.findById(id).orElse(null);
        if (event == null || !event.getOrganizer().getId().equals(organizer.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Event not found or access denied.");
            return "redirect:/organizer/dashboard";
        }

        EventForm form = new EventForm();
        form.setTitle(event.getTitle());
        form.setTagline(event.getTagline());
        form.setDescription(event.getDescription());
        form.setCategory(event.getCategory());
        form.setThemeState(event.getThemeState());
        form.setVenueName(event.getVenueName());
        form.setAddress(event.getAddress());
        form.setCity(event.getCity());
        form.setState(event.getState());
        form.setPincode(event.getPincode());
        form.setStartDate(event.getStartDate());
        form.setEndDate(event.getEndDate());
        form.setDailyTimings(event.getDailyTimings());
        form.setTotalStalls(event.getTotalStalls());
        form.setStallFee(event.getStallFee());
        form.setTotalPasses(event.getTotalPasses());
        form.setPassPrice(event.getPassPrice());
        form.setBannerImage(event.getBannerImage());
        form.setHighlights(event.getHighlights());
        form.setMakeInIndiaCertified(event.isMakeInIndiaCertified());
        form.setStatus(event.getStatus());

        populateFormLookups(model);
        model.addAttribute("eventForm", form);
        model.addAttribute("event", event);
        model.addAttribute("isEdit", true);
        return "organizer/event-form";
    }

    @PostMapping("/events/{id}/edit")
    public String updateEvent(@PathVariable Long id,
                              @Valid @ModelAttribute("eventForm") EventForm form,
                              BindingResult bindingResult,
                              @RequestParam(value = "customBannerFile", required = false) MultipartFile customBannerFile,
                              Authentication authentication,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        User organizer = userService.findByEmail(authentication.getName()).orElseThrow();
        FestivalEvent event = eventService.findById(id).orElse(null);
        if (event == null || !event.getOrganizer().getId().equals(organizer.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Event not found or access denied.");
            return "redirect:/organizer/dashboard";
        }
        if (bindingResult.hasErrors()) {
            populateFormLookups(model);
            model.addAttribute("event", event);
            model.addAttribute("isEdit", true);
            return "organizer/event-form";
        }
        try {
            applyOtherCategoryAndBanner(form, customBannerFile);
            eventService.updateEvent(event, form);
            redirectAttributes.addFlashAttribute("successMessage", "Event updated successfully!");
            return "redirect:/organizer/dashboard";
        } catch (IllegalArgumentException ex) {
            populateFormLookups(model);
            model.addAttribute("event", event);
            model.addAttribute("isEdit", true);
            model.addAttribute("errorMessage", ex.getMessage());
            return "organizer/event-form";
        }
    }

    @GetMapping("/events/{id}/registrations")
    public String viewRegistrations(@PathVariable Long id, Authentication authentication,
                                    Model model, RedirectAttributes redirectAttributes) {
        User organizer = userService.findByEmail(authentication.getName()).orElseThrow();
        FestivalEvent event = eventService.findById(id).orElse(null);
        if (event == null || !event.getOrganizer().getId().equals(organizer.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Event not found or access denied.");
            return "redirect:/organizer/dashboard";
        }
        model.addAttribute("event", event);
        model.addAttribute("vendorRegistrations", eventService.getEventVendorRegistrations(event));
        model.addAttribute("customerPasses", eventService.getEventCustomerPasses(event));
        return "organizer/event-registrations";
    }

    private void applyOtherCategoryAndBanner(EventForm form, MultipartFile customBannerFile) {
        if ("Other".equalsIgnoreCase(form.getCategory() != null ? form.getCategory().trim() : "")) {
            if (form.getOtherCategory() == null || form.getOtherCategory().isBlank()) {
                throw new IllegalArgumentException("Please enter your custom festival category in the 'Other' field.");
            }
            form.setCategory(form.getOtherCategory().trim());
        }

        if (customBannerFile != null && !customBannerFile.isEmpty()) {
            String ct = customBannerFile.getContentType();
            if (ct == null || !ALLOWED_BANNER_TYPES.contains(ct.toLowerCase())) {
                throw new IllegalArgumentException("Custom banner must be a JPG, PNG, or WebP image (recommended 1600×900 px).");
            }
            if (customBannerFile.getSize() > MAX_BANNER_BYTES) {
                throw new IllegalArgumentException("Custom banner image must be 5 MB or smaller. Please resize it using the free tool linked below.");
            }
            try {
                BannerAsset asset = bannerAssetRepository.save(
                        new BannerAsset(ct.toLowerCase(), customBannerFile.getBytes(), customBannerFile.getOriginalFilename())
                );
                form.setBannerImage("/banners/" + asset.getId());
            } catch (IOException ex) {
                throw new IllegalArgumentException("Could not read uploaded banner image. Please try another file.");
            }
        }
    }

    private void populateFormLookups(Model model) {
        model.addAttribute("states", IndiaConstants.STATES_AND_UTS);
        model.addAttribute("categories", IndiaConstants.EVENT_CATEGORIES);
        model.addAttribute("bannerOptions", IndiaConstants.BANNER_OPTIONS);
        model.addAttribute("statuses", EventStatus.values());
    }
}
