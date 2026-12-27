package com.vendormart.util;

import java.util.Map;

/**
 * Provides accurate projected coordinates (on a 200x230 India silhouette viewBox)
 * for every Indian State & Union Territory so event passes display a small map
 * pinpointing the state where the festival is held.
 */
public final class IndiaStateMapUtil {

    private static final double MIN_LON = 68.0;
    private static final double MAX_LON = 97.5;
    private static final double MIN_LAT = 6.5;
    private static final double MAX_LAT = 37.2;

    // Clean simplified India outline projected with the exact same bounds (200 x 230)
    public static final String INDIA_SVG_PATH =
            "M 56,16 L 65,12 L 73,20 L 68,30 L 73,41 L 80,50 L 92,59 L 106,66 " +
            "L 124,72 L 138,76 L 146,72 L 154,75 L 166,68 L 180,62 L 188,68 " +
            "L 184,78 L 176,84 L 178,94 L 169,106 L 163,103 L 160,92 L 154,96 " +
            "L 148,88 L 140,86 L 133,96 L 136,106 L 130,115 L 122,120 L 114,132 " +
            "L 98,144 L 88,158 L 80,174 L 74,191 L 68,204 L 61,208 L 54,198 " +
            "L 50,180 L 46,162 L 42,144 L 38,128 L 28,122 L 18,116 L 16,106 " +
            "L 26,99 L 19,92 L 26,86 L 34,79 L 40,68 L 46,56 L 45,42 L 49,30 Z";

    // Approximate geographic centers (lat, lon) for Indian States & UTs
    private static final Map<String, double[]> STATE_COORDS = Map.ofEntries(
            Map.entry("Andhra Pradesh", new double[]{15.9, 79.7}),
            Map.entry("Arunachal Pradesh", new double[]{28.2, 94.7}),
            Map.entry("Assam", new double[]{26.2, 92.9}),
            Map.entry("Bihar", new double[]{25.6, 85.8}),
            Map.entry("Chhattisgarh", new double[]{21.3, 81.9}),
            Map.entry("Goa", new double[]{15.3, 74.0}),
            Map.entry("Gujarat", new double[]{22.6, 71.6}),
            Map.entry("Haryana", new double[]{29.1, 76.1}),
            Map.entry("Himachal Pradesh", new double[]{31.8, 77.2}),
            Map.entry("Jharkhand", new double[]{23.6, 85.3}),
            Map.entry("Karnataka", new double[]{15.3, 75.7}),
            Map.entry("Kerala", new double[]{10.5, 76.3}),
            Map.entry("Madhya Pradesh", new double[]{23.5, 78.6}),
            Map.entry("Maharashtra", new double[]{19.5, 75.3}),
            Map.entry("Manipur", new double[]{24.7, 93.9}),
            Map.entry("Meghalaya", new double[]{25.5, 91.4}),
            Map.entry("Mizoram", new double[]{23.2, 92.9}),
            Map.entry("Nagaland", new double[]{26.1, 94.5}),
            Map.entry("Odisha", new double[]{20.5, 84.4}),
            Map.entry("Punjab", new double[]{31.1, 75.3}),
            Map.entry("Rajasthan", new double[]{26.9, 73.8}),
            Map.entry("Sikkim", new double[]{27.5, 88.5}),
            Map.entry("Tamil Nadu", new double[]{11.1, 78.7}),
            Map.entry("Telangana", new double[]{17.8, 79.1}),
            Map.entry("Tripura", new double[]{23.8, 91.3}),
            Map.entry("Uttar Pradesh", new double[]{26.8, 80.9}),
            Map.entry("Uttarakhand", new double[]{30.1, 79.0}),
            Map.entry("West Bengal", new double[]{23.2, 87.9}),
            Map.entry("Andaman & Nicobar Islands", new double[]{11.7, 92.7}),
            Map.entry("Chandigarh", new double[]{30.7, 76.8}),
            Map.entry("Dadra & Nagar Haveli and Daman & Diu", new double[]{20.3, 73.0}),
            Map.entry("Delhi (NCT)", new double[]{28.6, 77.2}),
            Map.entry("Delhi", new double[]{28.6, 77.2}),
            Map.entry("Jammu & Kashmir", new double[]{33.8, 75.2}),
            Map.entry("Ladakh", new double[]{34.2, 77.6}),
            Map.entry("Lakshadweep", new double[]{10.6, 72.6}),
            Map.entry("Puducherry", new double[]{11.9, 79.8}),
            Map.entry("Pan-India", new double[]{22.5, 79.0})
    );

    private IndiaStateMapUtil() {}

    public static MapPin getPinForState(String stateName) {
        double[] latLon = STATE_COORDS.getOrDefault(
                stateName == null ? "" : stateName.trim(),
                new double[]{22.5, 79.0}
        );
        double x = 12.0 + ((latLon[1] - MIN_LON) / (MAX_LON - MIN_LON)) * 176.0;
        double y = 10.0 + ((MAX_LAT - latLon[0]) / (MAX_LAT - MIN_LAT)) * 208.0;
        return new MapPin(Math.round(x * 10.0) / 10.0, Math.round(y * 10.0) / 10.0, stateName);
    }

    public record MapPin(double x, double y, String stateName) {}
}
