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
