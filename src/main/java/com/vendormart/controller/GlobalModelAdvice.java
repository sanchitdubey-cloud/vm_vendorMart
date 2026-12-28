package com.vendormart.controller;

import com.vendormart.model.AdminPermission;
import com.vendormart.model.Role;
import com.vendormart.model.User;
import com.vendormart.service.AdminAccessService;
import com.vendormart.service.SiteSettingService;
import com.vendormart.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UserService userService;
    private final AdminAccessService adminAccessService;
    private final SiteSettingService siteSettingService;

    public GlobalModelAdvice(UserService userService,
                             AdminAccessService adminAccessService,
                             SiteSettingService siteSettingService) {
        this.userService = userService;
        this.adminAccessService = adminAccessService;
        this.siteSettingService = siteSettingService;
    }

    @ModelAttribute("currentUser")
    public User currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return userService.findByEmail(authentication.getName()).orElse(null);
    }

    @ModelAttribute("siteSettings")
    public Map<String, String> siteSettings() {
        return siteSettingService.getSettingsMap();
    }

    @ModelAttribute("themeCss")
    public String themeCss() {
        Map<String, String> s = siteSettingService.getSettingsMap();
        return String.format(":root { --maroon: %s; --saffron: %s; --indigo: %s; --emerald: %s; }",
                safeHex(s.get("theme_primary_color"), "#7A1E2C"),
                safeHex(s.get("theme_accent_color"), "#E07B20"),
                safeHex(s.get("theme_indigo_color"), "#152238"),
                safeHex(s.get("theme_emerald_color"), "#146B5C"));
    }

    private String safeHex(String value, String fallback) {
        if (value != null && value.trim().matches("^#[0-9a-fA-F]{3,8}$")) {
            return value.trim();
        }
        return fallback;
    }

    @ModelAttribute("adminPermissions")
    public Set<String> adminPermissions(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return Set.of();
        }
        User user = userService.findByEmail(authentication.getName()).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            return Set.of();
        }
        Set<AdminPermission> perms = adminAccessService.getPermissions(user);
        return perms.stream().map(Enum::name).collect(java.util.stream.Collectors.toSet());
    }
}
