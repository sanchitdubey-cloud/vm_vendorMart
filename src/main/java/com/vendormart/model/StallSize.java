package com.vendormart.model;

public enum StallSize {
    STANDARD_10x10("Standard Stall (10×10 ft)", 1.0),
    CORNER_12x12("Corner Display Stall (12×12 ft)", 1.4),
    PAVILION_15x15("Heritage Pavilion (15×15 ft)", 2.0);

    private final String label;
    private final double feeMultiplier;

    StallSize(String label, double feeMultiplier) {
        this.label = label;
        this.feeMultiplier = feeMultiplier;
    }

    public String getLabel() {
        return label;
    }

    public double getFeeMultiplier() {
        return feeMultiplier;
    }
}
