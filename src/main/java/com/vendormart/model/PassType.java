package com.vendormart.model;

public enum PassType {
    GENERAL("General Entry", 1.0, "Gate A — Main Heritage Arch"),
    FAMILY("Family Pass (4 Members)", 3.0, "Gate B — Swadeshi Family Lane"),
    VIP_ARTISAN("VIP Artisan Lounge Pass", 4.5, "Gate C — Royal Mehrab Priority");

    private final String label;
    private final double priceMultiplier;
    private final String entryGate;

    PassType(String label, double priceMultiplier, String entryGate) {
        this.label = label;
        this.priceMultiplier = priceMultiplier;
        this.entryGate = entryGate;
    }

    public String getLabel() {
        return label;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    public String getEntryGate() {
        return entryGate;
    }
}
