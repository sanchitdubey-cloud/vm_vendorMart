package com.vendormart.service;

import com.vendormart.model.AdminAccessLevel;
import com.vendormart.model.AdminPermission;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AdminAccessLevelTest {

    @Test
    void superAdminIncludesAllPermissionsIncludingManageAdmins() {
        Set<AdminPermission> perms = AdminAccessLevel.SUPER_ADMIN.getDefaultPermissions();
        assertEquals(AdminPermission.values().length, perms.size());
        assertTrue(perms.contains(AdminPermission.MANAGE_ADMINS));
        assertTrue(perms.contains(AdminPermission.MANAGE_UI_SETTINGS));
        assertTrue(perms.contains(AdminPermission.MANAGE_BANNERS));
    }

    @Test
    void contentManagerMatchesOnlyContentAndUiPermissions() {
        Set<AdminPermission> perms = AdminAccessLevel.CONTENT_MANAGER.getDefaultPermissions();
        assertTrue(perms.contains(AdminPermission.MANAGE_BANNERS));
        assertTrue(perms.contains(AdminPermission.MANAGE_EVENTS));
        assertTrue(perms.contains(AdminPermission.MANAGE_UI_SETTINGS));
        assertFalse(perms.contains(AdminPermission.MANAGE_ADMINS));
        assertFalse(perms.contains(AdminPermission.MANAGE_USERS));
    }

    @Test
    void inferFromDetectsPresetAndCustomMixes() {
        assertEquals(AdminAccessLevel.SUPER_ADMIN,
                AdminAccessLevel.inferFrom(EnumSet.allOf(AdminPermission.class)));
        assertEquals(AdminAccessLevel.ANALYST,
                AdminAccessLevel.inferFrom(EnumSet.of(AdminPermission.VIEW_OVERVIEW, AdminPermission.VIEW_AUDIT_LOGS)));
        assertEquals(AdminAccessLevel.CUSTOM,
                AdminAccessLevel.inferFrom(EnumSet.of(AdminPermission.MANAGE_BANNERS, AdminPermission.VIEW_AUDIT_LOGS)));
    }
}
