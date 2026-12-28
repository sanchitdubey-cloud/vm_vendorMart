package com.vendormart.model;

public enum Role {
    ADMIN("Admin", "Platform Administrator"),
    ORGANIZER("Organizer", "Event Host & Festival Curator"),
    VENDOR("Vendor", "Small Business & Stall Owner"),
    CUSTOMER("Customer", "Festival Visitor & Pass Holder");

    private final String displayName;
    private final String subtitle;

    Role(String displayName, String subtitle) {
        this.displayName = displayName;
        this.subtitle = subtitle;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSubtitle() {
        return subtitle;
    }
}
