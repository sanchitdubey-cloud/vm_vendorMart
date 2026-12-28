package com.vendormart.model;

/**
 * Granular permissions persisted in the database (admin_permission_grants table)
 * to control exactly what each Admin account can do inside the Admin Console.
 */
public enum AdminPermission {
    VIEW_OVERVIEW("View Overview & KPIs", "Access the admin dashboard, stats summary, and quick actions.", "Core"),
    MANAGE_BANNERS("Manage Banners & Photos", "Upload, replace, or delete hero and festival banner images.", "Content"),
    MANAGE_EVENTS("Manage Event Listings", "Create, edit, publish, pause, and delete festival listings.", "Content"),
    MANAGE_USERS("Manage Users", "View, edit, enable/disable, or delete Customers, Vendors, and Organizers.", "Community"),
    MANAGE_STALLS_PASSES("Manage Stalls & Passes", "Moderate vendor stall registrations and customer QR ID passes.", "Community"),
    MANAGE_UI_SETTINGS("Control Website UI & Theme", "Toggle site sections, shop gate animation, hero copy, banners, and colors.", "Appearance"),
    MANAGE_ADMINS("Manage Admins & Permissions", "Create admins and grant/revoke DB permissions including same-level access.", "Governance"),
    VIEW_AUDIT_LOGS("View Audit Logs", "Inspect the timestamped trail of all admin actions.", "Governance");

    private final String displayName;
    private final String description;
    private final String group;

    AdminPermission(String displayName, String description, String group) {
        this.displayName = displayName;
        this.description = description;
        this.group = group;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getGroup() {
        return group;
    }
}
