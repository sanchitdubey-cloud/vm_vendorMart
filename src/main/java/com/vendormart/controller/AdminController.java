package com.vendormart.controller;

import com.vendormart.dto.EventForm;
import com.vendormart.model.*;
import com.vendormart.repository.CustomerPassRepository;
import com.vendormart.repository.FestivalEventRepository;
import com.vendormart.repository.UserRepository;
import com.vendormart.repository.VendorRegistrationRepository;
import com.vendormart.service.*;
import com.vendormart.util.IndiaConstants;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminAccessService adminAccessService;
    private final SiteSettingService siteSettingService;
    private final BannerStorageService bannerStorageService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final EventService eventService;
    private final FestivalEventRepository eventRepository;
    private final VendorRegistrationRepository vendorRegistrationRepository;
    private final CustomerPassRepository customerPassRepository;
    private final CsvExportService csvExportService;

    public AdminController(AdminAccessService adminAccessService,
                           SiteSettingService siteSettingService,
                           BannerStorageService bannerStorageService,
                           UserService userService,
                           UserRepository userRepository,
                           EventService eventService,
                           FestivalEventRepository eventRepository,
                           VendorRegistrationRepository vendorRegistrationRepository,
                           CustomerPassRepository customerPassRepository,
                           CsvExportService csvExportService) {
        this.adminAccessService = adminAccessService;
        this.siteSettingService = siteSettingService;
        this.bannerStorageService = bannerStorageService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.eventService = eventService;
        this.eventRepository = eventRepository;
        this.vendorRegistrationRepository = vendorRegistrationRepository;
        this.customerPassRepository = customerPassRepository;
        this.csvExportService = csvExportService;
    }

    private User getActor(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new SecurityException("Authenticated user not found."));
    }

    private boolean requirePermission(User actor, AdminPermission permission, RedirectAttributes ra) {
        if (!adminAccessService.hasPermission(actor, permission)) {
            ra.addFlashAttribute("errorMessage",
                    "Access Denied: Your admin account does not have the '" + permission.getDisplayName() + "' permission.");
            return false;
        }
        return true;
    }

    private String firstPermittedRoute(User actor) {
        if (adminAccessService.hasPermission(actor, AdminPermission.MANAGE_BANNERS)) return "redirect:/admin/banners";
        if (adminAccessService.hasPermission(actor, AdminPermission.MANAGE_EVENTS)) return "redirect:/admin/events";
        if (adminAccessService.hasPermission(actor, AdminPermission.MANAGE_USERS)) return "redirect:/admin/users";
        if (adminAccessService.hasPermission(actor, AdminPermission.MANAGE_STALLS_PASSES)) return "redirect:/admin/registrations";
        if (adminAccessService.hasPermission(actor, AdminPermission.MANAGE_UI_SETTINGS)) return "redirect:/admin/ui-settings";
        if (adminAccessService.hasPermission(actor, AdminPermission.MANAGE_ADMINS)) return "redirect:/admin/admins";
        if (adminAccessService.hasPermission(actor, AdminPermission.VIEW_AUDIT_LOGS)) return "redirect:/admin/audit";
        return "redirect:/error?code=403";
    }

    // =========================================================================
    // DASHBOARD
    // =========================================================================
    @GetMapping
    public String dashboard(Authentication auth, Model model) {
        User actor = getActor(auth);
        if (!adminAccessService.hasPermission(actor, AdminPermission.VIEW_OVERVIEW)) {
            return firstPermittedRoute(actor);
        }

        model.addAttribute("activeTab", "dashboard");
        model.addAttribute("totalEvents", eventRepository.count());
        model.addAttribute("totalOrganizers", userRepository.countByRole(Role.ORGANIZER));
        model.addAttribute("totalVendors", userRepository.countByRole(Role.VENDOR));
        model.addAttribute("totalCustomers", userRepository.countByRole(Role.CUSTOMER));
        model.addAttribute("totalAdmins", userRepository.countByRole(Role.ADMIN));
        model.addAttribute("totalStalls", vendorRegistrationRepository.count());
        model.addAttribute("totalPasses", customerPassRepository.count());
        model.addAttribute("totalBanners", bannerStorageService.listAll().size());
        model.addAttribute("actorAccessLevel", adminAccessService.getAccessLevel(actor));
        model.addAttribute("recentLogs", adminAccessService.getRecentAuditLogs());
        model.addAttribute("recentEvents", eventService.getAllEvents().stream().limit(5).toList());
        return "admin/dashboard";
    }

    // =========================================================================
    // BANNER & PHOTO STUDIO
    // =========================================================================
    @GetMapping("/banners")
    public String banners(Authentication auth, Model model, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_BANNERS, ra)) return "redirect:/admin";

        model.addAttribute("activeTab", "banners");
        model.addAttribute("events", eventService.getAllEvents());
        model.addAttribute("bannerAssets", bannerStorageService.listAll());
        model.addAttribute("heroBannerUrl", siteSettingService.getValue("hero_banner_url", "/images/hero-bazaar.jpg"));
        return "admin/banners";
    }

    @PostMapping("/banners/hero")
    public String updateHeroBanner(@RequestParam(required = false) MultipartFile bannerFile,
                                   @RequestParam(required = false) String bannerUrl,
                                   Authentication auth,
                                   RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_BANNERS, ra)) return "redirect:/admin";

        try {
            String newUrl;
            if (bannerFile != null && !bannerFile.isEmpty()) {
                BannerAsset asset = bannerStorageService.storeBanner(bannerFile);
                newUrl = "/banners/" + asset.getId();
            } else if (bannerUrl != null && !bannerUrl.isBlank()) {
                newUrl = bannerUrl.trim();
            } else {
                throw new IllegalArgumentException("Upload an image file or provide a valid image URL.");
            }
            siteSettingService.updateSetting("hero_banner_url", newUrl, actor.getEmail());
            adminAccessService.logAction(actor, "UPDATE_HERO_BANNER", "BANNER", "hero_banner_url",
                    "Changed homepage hero banner to " + newUrl);
            ra.addFlashAttribute("successMessage", "Homepage hero banner updated successfully!");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/banners";
    }

    @PostMapping("/banners/upload")
    public String uploadBannerAsset(@RequestParam("bannerFile") MultipartFile bannerFile,
                                    Authentication auth,
                                    RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_BANNERS, ra)) return "redirect:/admin";

        try {
            BannerAsset asset = bannerStorageService.storeBanner(bannerFile);
            adminAccessService.logAction(actor, "UPLOAD_BANNER", "BANNER", "/banners/" + asset.getId(),
                    "Uploaded banner asset '" + asset.getOriginalFilename() + "'");
            ra.addFlashAttribute("successMessage",
                    "Banner uploaded! Reusable URL: /banners/" + asset.getId());
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/banners";
    }

    @PostMapping("/banners/events/{id}")
    public String updateEventBanner(@PathVariable Long id,
                                    @RequestParam(required = false) MultipartFile bannerFile,
                                    @RequestParam(required = false) String bannerUrl,
                                    Authentication auth,
                                    RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_BANNERS, ra)) return "redirect:/admin";

        try {
            FestivalEvent event = eventService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Event not found."));
            String newUrl;
            if (bannerFile != null && !bannerFile.isEmpty()) {
                BannerAsset asset = bannerStorageService.storeBanner(bannerFile);
                newUrl = "/banners/" + asset.getId();
            } else if (bannerUrl != null && !bannerUrl.isBlank()) {
                newUrl = bannerUrl.trim();
            } else {
                throw new IllegalArgumentException("Upload an image file or select a banner URL.");
            }
            event.setBannerImage(newUrl);
            eventRepository.save(event);
            adminAccessService.logAction(actor, "UPDATE_EVENT_BANNER", "EVENT", event.getEventCode(),
                    "Updated banner for '" + event.getTitle() + "' to " + newUrl);
            ra.addFlashAttribute("successMessage", "Banner updated for " + event.getTitle() + "!");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/banners";
    }

    @PostMapping("/banners/assets/{id}/delete")
    public String deleteBannerAsset(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_BANNERS, ra)) return "redirect:/admin";

        try {
            bannerStorageService.deleteById(id);
            adminAccessService.logAction(actor, "DELETE_BANNER", "BANNER", "/banners/" + id,
                    "Deleted uploaded banner asset ID " + id);
            ra.addFlashAttribute("successMessage", "Uploaded banner asset deleted.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/banners";
    }

    // =========================================================================
    // EVENT LISTING MANAGEMENT
    // =========================================================================
    @GetMapping("/events")
    public String events(@RequestParam(required = false) String q,
                         Authentication auth, Model model, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_EVENTS, ra)) return "redirect:/admin";

        List<FestivalEvent> events = (q == null || q.isBlank())
                ? eventService.getAllEvents()
                : eventService.searchEvents(q, "", "");

        model.addAttribute("activeTab", "events");
        model.addAttribute("events", events);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("statuses", EventStatus.values());
        return "admin/events";
    }

    @GetMapping("/events/{id}/edit")
    public String editEventForm(@PathVariable Long id, Authentication auth, Model model, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_EVENTS, ra)) return "redirect:/admin";

        FestivalEvent event = eventService.findById(id).orElse(null);
        if (event == null) {
            ra.addFlashAttribute("errorMessage", "Event listing not found.");
            return "redirect:/admin/events";
        }
        model.addAttribute("activeTab", "events");
        model.addAttribute("event", event);
        model.addAttribute("states", IndiaConstants.STATES_AND_UTS);
        model.addAttribute("categories", IndiaConstants.EVENT_CATEGORIES);
        model.addAttribute("statuses", EventStatus.values());
        return "admin/event-edit";
    }

    @PostMapping("/events/{id}/edit")
    public String saveEventEdit(@PathVariable Long id,
                                @RequestParam String title,
                                @RequestParam String tagline,
                                @RequestParam String description,
                                @RequestParam String category,
                                @RequestParam String themeState,
                                @RequestParam String venueName,
                                @RequestParam String address,
                                @RequestParam String city,
                                @RequestParam String state,
                                @RequestParam String pincode,
                                @RequestParam LocalDate startDate,
                                @RequestParam LocalDate endDate,
                                @RequestParam String dailyTimings,
                                @RequestParam Integer totalStalls,
                                @RequestParam BigDecimal stallFee,
                                @RequestParam Integer totalPasses,
                                @RequestParam BigDecimal passPrice,
                                @RequestParam(required = false) String bannerImage,
                                @RequestParam(required = false) MultipartFile bannerFile,
                                @RequestParam(required = false) String highlights,
                                @RequestParam(defaultValue = "false") boolean makeInIndiaCertified,
                                @RequestParam EventStatus status,
                                Authentication auth,
                                RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_EVENTS, ra)) return "redirect:/admin";

        try {
            FestivalEvent event = eventService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Event listing not found."));

            String resolvedBanner = bannerImage == null || bannerImage.isBlank()
                    ? event.getBannerImage() : bannerImage.trim();
            if (bannerFile != null && !bannerFile.isEmpty()) {
                BannerAsset asset = bannerStorageService.storeBanner(bannerFile);
                resolvedBanner = "/banners/" + asset.getId();
            }

            EventForm form = new EventForm();
            form.setTitle(title);
            form.setTagline(tagline);
            form.setDescription(description);
            form.setCategory(category);
            form.setThemeState(themeState);
            form.setVenueName(venueName);
            form.setAddress(address);
            form.setCity(city);
            form.setState(state);
            form.setPincode(pincode);
            form.setStartDate(startDate);
            form.setEndDate(endDate);
            form.setDailyTimings(dailyTimings);
            form.setTotalStalls(totalStalls);
            form.setStallFee(stallFee);
            form.setTotalPasses(totalPasses);
            form.setPassPrice(passPrice);
            form.setBannerImage(resolvedBanner);
            form.setHighlights(highlights);
            form.setMakeInIndiaCertified(makeInIndiaCertified);
            form.setStatus(status);

            eventService.updateEvent(event, form);
            adminAccessService.logAction(actor, "EDIT_EVENT", "EVENT", event.getEventCode(),
                    "Edited festival listing '" + event.getTitle() + "' (status=" + status + ")");
            ra.addFlashAttribute("successMessage", "Event listing '" + title + "' updated!");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/events/" + id + "/edit";
        }
        return "redirect:/admin/events";
    }

    @PostMapping("/events/{id}/status")
    public String updateEventStatus(@PathVariable Long id,
                                    @RequestParam EventStatus status,
                                    Authentication auth,
                                    RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_EVENTS, ra)) return "redirect:/admin";

        try {
            FestivalEvent event = eventService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Event listing not found."));
            event.setStatus(status);
            eventRepository.save(event);
            adminAccessService.logAction(actor, "CHANGE_EVENT_STATUS", "EVENT", event.getEventCode(),
                    "Changed status of '" + event.getTitle() + "' to " + status);
            ra.addFlashAttribute("successMessage", "Updated status for " + event.getTitle() + " → " + status);
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/events";
    }

    @PostMapping("/events/{id}/delete")
    public String deleteEvent(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_EVENTS, ra)) return "redirect:/admin";

        try {
            FestivalEvent event = eventService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Event listing not found."));
            String code = event.getEventCode();
            String title = event.getTitle();
            eventRepository.delete(event);
            adminAccessService.logAction(actor, "DELETE_EVENT", "EVENT", code,
                    "Deleted festival listing '" + title + "'");
            ra.addFlashAttribute("successMessage", "Deleted festival listing: " + title);
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/events";
    }

    // =========================================================================
    // USER MANAGEMENT (CUSTOMERS, VENDORS, ORGANIZERS)
    // =========================================================================
    @GetMapping("/users")
    public String users(@RequestParam(required = false) String role,
                        @RequestParam(required = false) String q,
                        Authentication auth, Model model, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_USERS, ra)) return "redirect:/admin";

        List<User> list = userRepository.findAllByOrderByCreatedAtDesc();
        if (role != null && !role.isBlank()) {
            try {
                Role r = Role.valueOf(role.toUpperCase());
                list = list.stream().filter(u -> u.getRole() == r).toList();
            } catch (IllegalArgumentException ignored) {}
        }
        if (q != null && !q.isBlank()) {
            String needle = q.trim().toLowerCase();
            list = list.stream().filter(u ->
                    (u.getFullName() != null && u.getFullName().toLowerCase().contains(needle))
                            || (u.getEmail() != null && u.getEmail().toLowerCase().contains(needle))
                            || (u.getUniqueUserCode() != null && u.getUniqueUserCode().toLowerCase().contains(needle))
                            || (u.getCity() != null && u.getCity().toLowerCase().contains(needle))
                            || (u.getBusinessName() != null && u.getBusinessName().toLowerCase().contains(needle))
                            || (u.getOrganizationName() != null && u.getOrganizationName().toLowerCase().contains(needle))
            ).toList();
        }

        model.addAttribute("activeTab", "users");
        model.addAttribute("users", list);
        model.addAttribute("selectedRole", role == null ? "" : role.toUpperCase());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("customerCount", userRepository.countByRole(Role.CUSTOMER));
        model.addAttribute("vendorCount", userRepository.countByRole(Role.VENDOR));
        model.addAttribute("organizerCount", userRepository.countByRole(Role.ORGANIZER));
        model.addAttribute("adminCount", userRepository.countByRole(Role.ADMIN));
        return "admin/users";
    }

    @GetMapping("/users/{id}/edit")
    public String editUserForm(@PathVariable Long id, Authentication auth, Model model, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_USERS, ra)) return "redirect:/admin";

        User target = userRepository.findById(id).orElse(null);
        if (target == null) {
            ra.addFlashAttribute("errorMessage", "User not found.");
            return "redirect:/admin/users";
        }
        model.addAttribute("activeTab", "users");
        model.addAttribute("targetUser", target);
        model.addAttribute("states", IndiaConstants.STATES_AND_UTS);
        return "admin/user-edit";
    }

    @PostMapping("/users/{id}/edit")
    public String saveUserEdit(@PathVariable Long id,
                               @RequestParam String fullName,
                               @RequestParam String phone,
                               @RequestParam String addressLine,
                               @RequestParam String city,
                               @RequestParam String state,
                               @RequestParam String pincode,
                               @RequestParam(required = false) String organizationName,
                               @RequestParam(required = false) String businessName,
                               @RequestParam(required = false) String businessCategory,
                               @RequestParam(required = false) String gstOrUdyamNumber,
                               @RequestParam(required = false) String bio,
                               @RequestParam(defaultValue = "false") boolean enabled,
                               Authentication auth,
                               RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_USERS, ra)) return "redirect:/admin";

        try {
            User target = userRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("User not found."));
            if (target.isMainAdmin() && !enabled) {
                throw new IllegalArgumentException("The Main Admin account cannot be disabled.");
            }
            target.setFullName(fullName.trim());
            target.setPhone(phone.trim());
            target.setAddressLine(addressLine.trim());
            target.setCity(city.trim());
            target.setState(state.trim());
            target.setPincode(pincode.trim());
            if (organizationName != null) target.setOrganizationName(organizationName.trim());
            if (businessName != null) target.setBusinessName(businessName.trim());
            if (businessCategory != null) target.setBusinessCategory(businessCategory.trim());
            if (gstOrUdyamNumber != null) target.setGstOrUdyamNumber(gstOrUdyamNumber.trim());
            if (bio != null) target.setBio(bio.trim());
            target.setEnabled(enabled);
            userRepository.save(target);

            adminAccessService.logAction(actor, "EDIT_USER", target.getRole().name(), target.getEmail(),
                    "Updated profile details for " + target.getFullName() + " (enabled=" + enabled + ")");
            ra.addFlashAttribute("successMessage", "User '" + target.getFullName() + "' updated.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUserEnabled(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_USERS, ra)) return "redirect:/admin";

        try {
            User target = userRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("User not found."));
            if (target.isMainAdmin()) {
                throw new IllegalArgumentException("The Main Admin account cannot be disabled.");
            }
            if (target.getId().equals(actor.getId())) {
                throw new IllegalArgumentException("You cannot disable your own active account.");
            }
            target.setEnabled(!target.isEnabled());
            userRepository.save(target);
            adminAccessService.logAction(actor, target.isEnabled() ? "ENABLE_USER" : "DISABLE_USER",
                    target.getRole().name(), target.getEmail(),
                    (target.isEnabled() ? "Enabled" : "Disabled") + " account " + target.getFullName());
            ra.addFlashAttribute("successMessage",
                    target.getFullName() + " is now " + (target.isEnabled() ? "ACTIVE." : "DISABLED."));
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_USERS, ra)) return "redirect:/admin";

        try {
            User target = userRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("User not found."));
            if (target.getRole() == Role.ADMIN) {
                throw new IllegalArgumentException("Use the Admin Access tab to delete admin accounts.");
            }
            String email = target.getEmail();
            String name = target.getFullName();
            userRepository.delete(target);
            adminAccessService.logAction(actor, "DELETE_USER", target.getRole().name(), email,
                    "Deleted account " + name);
            ra.addFlashAttribute("successMessage", "Deleted user account: " + name);
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", "Could not delete user (they may own active events/bookings): " + ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    // =========================================================================
    // STALL REGISTRATIONS & CUSTOMER PASSES MODERATION
    // =========================================================================
    @GetMapping("/registrations")
    public String registrations(Authentication auth, Model model, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_STALLS_PASSES, ra)) return "redirect:/admin";

        model.addAttribute("activeTab", "registrations");
        model.addAttribute("stalls", vendorRegistrationRepository.findAll());
        model.addAttribute("passes", customerPassRepository.findAll());
        return "admin/registrations";
    }

    @PostMapping("/stalls/{id}/status")
    public String updateStallStatus(@PathVariable Long id,
                                    @RequestParam String status,
                                    Authentication auth,
                                    RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_STALLS_PASSES, ra)) return "redirect:/admin";

        try {
            VendorRegistration reg = vendorRegistrationRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Stall registration not found."));
            reg.setStatus(status.trim().toUpperCase());
            vendorRegistrationRepository.save(reg);
            adminAccessService.logAction(actor, "UPDATE_STALL_STATUS", "STALL", reg.getRegistrationCode(),
                    "Set stall '" + reg.getStallName() + "' status to " + reg.getStatus());
            ra.addFlashAttribute("successMessage", "Stall " + reg.getRegistrationCode() + " updated to " + reg.getStatus());
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/registrations";
    }

    @PostMapping("/passes/{id}/status")
    public String updatePassStatus(@PathVariable Long id,
                                   @RequestParam String status,
                                   Authentication auth,
                                   RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_STALLS_PASSES, ra)) return "redirect:/admin";

        try {
            CustomerPass pass = customerPassRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Customer pass not found."));
            pass.setStatus(status.trim().toUpperCase());
            customerPassRepository.save(pass);
            adminAccessService.logAction(actor, "UPDATE_PASS_STATUS", "PASS", pass.getUniquePassId(),
                    "Set pass " + pass.getUniquePassId() + " status to " + pass.getStatus());
            ra.addFlashAttribute("successMessage", "Pass " + pass.getUniquePassId() + " updated to " + pass.getStatus());
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/registrations";
    }

    // =========================================================================
    // WEBSITE UI & THEME CONTROLS
    // =========================================================================
    @GetMapping("/ui-settings")
    public String uiSettings(Authentication auth, Model model, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_UI_SETTINGS, ra)) return "redirect:/admin";

        model.addAttribute("activeTab", "ui-settings");
        model.addAttribute("groupedSettings", siteSettingService.getGroupedSettings());
        return "admin/ui-settings";
    }

    @PostMapping("/ui-settings")
    public String saveUiSettings(@RequestParam Map<String, String> allParams,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_UI_SETTINGS, ra)) return "redirect:/admin";

        try {
            siteSettingService.bulkUpdate(allParams, actor.getEmail());
            adminAccessService.logAction(actor, "UPDATE_UI_SETTINGS", "UI_SETTINGS", "global",
                    "Updated website UI controls, visibility toggles, copy, and theme settings");
            ra.addFlashAttribute("successMessage", "All website UI settings saved and applied live!");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/ui-settings";
    }

    @PostMapping("/ui-settings/reset")
    public String resetUiSettings(Authentication auth, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_UI_SETTINGS, ra)) return "redirect:/admin";

        siteSettingService.resetToDefaults(actor.getEmail());
        adminAccessService.logAction(actor, "RESET_UI_SETTINGS", "UI_SETTINGS", "global",
                "Reset all website UI settings back to default heritage values");
        ra.addFlashAttribute("successMessage", "Website UI settings have been reset to defaults.");
        return "redirect:/admin/ui-settings";
    }

    // =========================================================================
    // ADMIN ACCESS LEVELS & DB PERMISSIONS (MAIN ADMIN / MANAGE_ADMINS)
    // =========================================================================
    @GetMapping("/admins")
    public String admins(Authentication auth, Model model, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_ADMINS, ra)) return "redirect:/admin";

        List<User> adminUsers = adminAccessService.getAllAdmins();
        Map<Long, Set<String>> adminPermMap = new HashMap<>();
        Map<Long, AdminAccessLevel> adminLevelMap = new HashMap<>();
        Map<Long, List<AdminPermissionGrant>> grantDetailsMap = new HashMap<>();
        for (User adm : adminUsers) {
            Set<AdminPermission> perms = adminAccessService.getPermissions(adm);
            adminPermMap.put(adm.getId(), perms.stream().map(Enum::name).collect(Collectors.toSet()));
            adminLevelMap.put(adm.getId(), adminAccessService.getAccessLevel(adm));
            grantDetailsMap.put(adm.getId(), adminAccessService.getGrantDetails(adm));
        }

        List<User> nonAdminUsers = userRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(u -> u.getRole() != Role.ADMIN)
                .toList();

        model.addAttribute("activeTab", "admins");
        model.addAttribute("admins", adminUsers);
        model.addAttribute("adminPermMap", adminPermMap);
        model.addAttribute("adminLevelMap", adminLevelMap);
        model.addAttribute("grantDetailsMap", grantDetailsMap);
        model.addAttribute("nonAdminUsers", nonAdminUsers);
        model.addAttribute("allPermissions", AdminPermission.values());
        model.addAttribute("accessLevels", AdminAccessLevel.values());
        return "admin/admins";
    }

    @PostMapping("/admins/create")
    public String createAdmin(@RequestParam String fullName,
                              @RequestParam String email,
                              @RequestParam(required = false) String phone,
                              @RequestParam String password,
                              @RequestParam AdminAccessLevel accessLevel,
                              @RequestParam(required = false) List<String> permissions,
                              Authentication auth,
                              RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_ADMINS, ra)) return "redirect:/admin";

        try {
            Set<AdminPermission> permSet = parsePermissions(permissions);
            User created = adminAccessService.createAdmin(fullName, email, phone, password, accessLevel, permSet, actor);
            ra.addFlashAttribute("successMessage",
                    "Admin account created for " + created.getFullName() + " (" + created.getEmail() + ")!");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/admins";
    }

    @PostMapping("/admins/{id}/permissions")
    public String updateAdminPermissions(@PathVariable Long id,
                                         @RequestParam AdminAccessLevel accessLevel,
                                         @RequestParam(required = false) List<String> permissions,
                                         @RequestParam(defaultValue = "false") boolean enabled,
                                         Authentication auth,
                                         RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_ADMINS, ra)) return "redirect:/admin";

        try {
            Set<AdminPermission> permSet = parsePermissions(permissions);
            adminAccessService.updateAdminPermissions(id, accessLevel, permSet, enabled, actor);
            ra.addFlashAttribute("successMessage", "Admin access level and DB permissions saved immediately!");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/admins";
    }

    @PostMapping("/admins/promote")
    public String promoteToAdmin(@RequestParam Long userId,
                                 @RequestParam AdminAccessLevel accessLevel,
                                 @RequestParam(required = false) List<String> permissions,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_ADMINS, ra)) return "redirect:/admin";

        try {
            Set<AdminPermission> permSet = parsePermissions(permissions);
            adminAccessService.promoteExistingUserToAdmin(userId, accessLevel, permSet, actor);
            ra.addFlashAttribute("successMessage", "User promoted to Admin with the selected DB permissions!");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/admins";
    }

    @PostMapping("/admins/{id}/delete")
    public String deleteAdmin(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.MANAGE_ADMINS, ra)) return "redirect:/admin";

        try {
            adminAccessService.deleteAdmin(id, actor);
            ra.addFlashAttribute("successMessage", "Admin account deleted.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/admins";
    }

    // =========================================================================
    // CSV EXPORTS
    // =========================================================================
    @GetMapping("/export/events.csv")
    public org.springframework.http.ResponseEntity<byte[]> exportEventsCsv(Authentication auth) {
        User actor = getActor(auth);
        if (!adminAccessService.hasPermission(actor, AdminPermission.MANAGE_EVENTS)) {
            return org.springframework.http.ResponseEntity.status(403).build();
        }
        byte[] csv = csvExportService.exportEvents(eventService.getAllEvents());
        adminAccessService.logAction(actor, "EXPORT_CSV", "EVENT", "events.csv", "Exported festival events CSV");
        return csvResponse("melamitra-events.csv", csv);
    }

    @GetMapping("/export/users.csv")
    public org.springframework.http.ResponseEntity<byte[]> exportUsersCsv(Authentication auth) {
        User actor = getActor(auth);
        if (!adminAccessService.hasPermission(actor, AdminPermission.MANAGE_USERS)) {
            return org.springframework.http.ResponseEntity.status(403).build();
        }
        byte[] csv = csvExportService.exportUsers(userRepository.findAllByOrderByCreatedAtDesc());
        adminAccessService.logAction(actor, "EXPORT_CSV", "USER", "users.csv", "Exported users CSV");
        return csvResponse("melamitra-users.csv", csv);
    }

    @GetMapping("/export/stalls.csv")
    public org.springframework.http.ResponseEntity<byte[]> exportStallsCsv(Authentication auth) {
        User actor = getActor(auth);
        if (!adminAccessService.hasPermission(actor, AdminPermission.MANAGE_STALLS_PASSES)) {
            return org.springframework.http.ResponseEntity.status(403).build();
        }
        byte[] csv = csvExportService.exportStalls(vendorRegistrationRepository.findAll());
        adminAccessService.logAction(actor, "EXPORT_CSV", "STALL", "stalls.csv", "Exported vendor stalls CSV");
        return csvResponse("melamitra-stalls.csv", csv);
    }

    @GetMapping("/export/passes.csv")
    public org.springframework.http.ResponseEntity<byte[]> exportPassesCsv(Authentication auth) {
        User actor = getActor(auth);
        if (!adminAccessService.hasPermission(actor, AdminPermission.MANAGE_STALLS_PASSES)) {
            return org.springframework.http.ResponseEntity.status(403).build();
        }
        byte[] csv = csvExportService.exportPasses(customerPassRepository.findAll());
        adminAccessService.logAction(actor, "EXPORT_CSV", "PASS", "passes.csv", "Exported customer passes CSV");
        return csvResponse("melamitra-passes.csv", csv);
    }

    private org.springframework.http.ResponseEntity<byte[]> csvResponse(String filename, byte[] body) {
        return org.springframework.http.ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(org.springframework.http.MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(body);
    }

    // =========================================================================
    // AUDIT LOGS
    // =========================================================================
    @GetMapping("/audit")
    public String audit(Authentication auth, Model model, RedirectAttributes ra) {
        User actor = getActor(auth);
        if (!requirePermission(actor, AdminPermission.VIEW_AUDIT_LOGS, ra)) return "redirect:/admin";

        model.addAttribute("activeTab", "audit");
        model.addAttribute("auditLogs", adminAccessService.getAllAuditLogs());
        return "admin/audit";
    }

    private Set<AdminPermission> parsePermissions(List<String> raw) {
        Set<AdminPermission> set = EnumSet.noneOf(AdminPermission.class);
        if (raw == null) return set;
        for (String s : raw) {
            try {
                set.add(AdminPermission.valueOf(s.trim().toUpperCase()));
            } catch (IllegalArgumentException ignored) {}
        }
        return set;
    }
}
