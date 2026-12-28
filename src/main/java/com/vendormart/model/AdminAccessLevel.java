package com.vendormart.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Preset access levels for quickly assigning curated permission bundles to admins.
 * Individual permissions can still be customized and are always stored in MySQL.
 */
public enum AdminAccessLevel {
    SUPER_ADMIN("Super Admin (Full Access)",
            "Full operational & governance access, equal to Main Admin permissions.",
            EnumSet.allOf(AdminPermission.class)),
    CONTENT_MANAGER("Content & UI Manager",
            "Controls banners, event listings, and all website UI settings.",
            EnumSet.of(
                    AdminPermission.VIEW_OVERVIEW,
                    AdminPermission.MANAGE_BANNERS,
                    AdminPermission.MANAGE_EVENTS,
                    AdminPermission.MANAGE_UI_SETTINGS
            )),
    USER_MODERATOR("User & Booking Moderator",
            "Manages customers, vendors, organizers, stall bookings, and QR passes.",
            EnumSet.of(
                    AdminPermission.VIEW_OVERVIEW,
                    AdminPermission.MANAGE_USERS,
                    AdminPermission.MANAGE_STALLS_PASSES
            )),
    ANALYST("Read-Only Analyst",
            "Views dashboard KPIs and admin audit logs without making changes.",
            EnumSet.of(
                    AdminPermission.VIEW_OVERVIEW,
                    AdminPermission.VIEW_AUDIT_LOGS
            )),
    CUSTOM("Custom Permissions",
            "Individually tailored mix of database permissions.",
            EnumSet.noneOf(AdminPermission.class));

    private final String displayName;
    private final String description;
    private final Set<AdminPermission> defaultPermissions;

    AdminAccessLevel(String displayName, String description, Set<AdminPermission> defaultPermissions) {
        this.displayName = displayName;
        this.description = description;
        this.defaultPermissions = defaultPermissions;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public Set<AdminPermission> getDefaultPermissions() {
        return defaultPermissions.isEmpty()
                ? EnumSet.noneOf(AdminPermission.class)
                : EnumSet.copyOf(defaultPermissions);
    }

    public static AdminAccessLevel inferFrom(Set<AdminPermission> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return CUSTOM;
        }
        for (AdminAccessLevel level : values()) {
            if (level == CUSTOM) continue;
            if (level.defaultPermissions.equals(permissions)) {
                return level;
            }
        }
        return CUSTOM;
    }
}
