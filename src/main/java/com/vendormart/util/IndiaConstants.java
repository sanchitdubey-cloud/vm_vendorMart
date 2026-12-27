package com.vendormart.util;

import java.util.List;

public final class IndiaConstants {

    private IndiaConstants() {}

    public static final List<String> STATES_AND_UTS = List.of(
            "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh",
            "Goa", "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand",
            "Karnataka", "Kerala", "Madhya Pradesh", "Maharashtra", "Manipur",
            "Meghalaya", "Mizoram", "Nagaland", "Odisha", "Punjab",
            "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura",
            "Uttar Pradesh", "Uttarakhand", "West Bengal",
            "Andaman & Nicobar Islands", "Chandigarh", "Dadra & Nagar Haveli and Daman & Diu",
            "Delhi (NCT)", "Jammu & Kashmir", "Ladakh", "Lakshadweep", "Puducherry",
            "Pan-India"
    );

    public static final List<String> EVENT_CATEGORIES = List.of(
            "Handloom & Textiles",
            "Handicrafts & Pottery",
            "Regional Cuisine & Spices",
            "Swadeshi Tech & Startups",
            "Tribal Art & Jewellery",
            "Eco Bamboo & Organic",
            "Grand Brand Festival",
            "Other"
    );

    public static final List<String> BUSINESS_CATEGORIES = List.of(
            "Handloom, Sarees & Khadi",
            "Terracotta, Pottery & Brassware",
            "Organic Spices, Honey & Food",
            "Handcrafted Jewellery & Silver",
            "Bamboo, Cane & Sustainable Goods",
            "Ayurveda, Skincare & Wellness",
            "Folk Paintings & Home Decor",
            "Leather, Footwear & Accessories",
            "Swadeshi D2C / Startup Brand",
            "Toys, Wooden Craft & Games",
            "Other"
    );

    public static final List<String> ORGANIZATION_TYPES = List.of(
            "Cultural Festival Committee",
            "MSME / Trade Association",
            "Private Event Management",
            "Artisan Self-Help Cooperative",
            "State Tourism / Heritage Trust",
            "University / Startup Incubator",
            "Other"
    );

    public static final List<String> BANNER_OPTIONS = List.of(
            "/images/hero-bazaar.jpg",
            "/images/event-handloom.jpg",
            "/images/event-pottery.jpg",
            "/images/event-spices.jpg",
            "/images/event-bamboo.jpg",
            "/images/event-jewellery.jpg"
    );
}
