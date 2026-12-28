package com.vendormart.service;

import com.vendormart.config.CacheConfig;
import com.vendormart.model.SiteSetting;
import com.vendormart.repository.SiteSettingRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SiteSettingService {

    private final SiteSettingRepository settingRepository;

    public SiteSettingService(SiteSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    private static List<SiteSetting> defaultDefinitions() {
        return List.of(
                // Branding & Hero
                new SiteSetting("site_brand_name", "MelaMitra", "Branding & Hero",
                        "Brand Name", "Displayed in the navbar logo, footer, and shop gate signboard.", "TEXT", 1),
                new SiteSetting("site_tagline", "Explore • Support • Celebrate", "Branding & Hero",
                        "Brand Tagline", "Small subtitle directly under the brand name.", "TEXT", 2),
                new SiteSetting("hero_eyebrow", "MAKE IN INDIA • VOCAL FOR LOCAL", "Branding & Hero",
                        "Hero Eyebrow Badge", "Pill text displayed above the hero headline.", "TEXT", 3),
                new SiteSetting("hero_motto", "भारत के छोटे व्यवसायों और हस्तशिल्प का महा-उत्सव", "Branding & Hero",
                        "Hero Motto (Devanagari / Tagline)", "Cultural motto displayed right below the eyebrow.", "TEXT", 4),
                new SiteSetting("hero_title", "Where India's Small Brands & Artisans Open Their Doors", "Branding & Hero",
                        "Hero Main Headline", "Primary heading on the homepage.", "TEXT", 5),
                new SiteSetting("hero_lead", "Discover vibrant brand festivals across Bharat. Organizers host grand cultural haats, small business & stall owners showcase authentic Made-in-India products, and visitors step in with instant QR-verified digital ID passes.", "Branding & Hero",
                        "Hero Description", "Supporting paragraph beneath the hero headline.", "TEXTAREA", 6),
                new SiteSetting("hero_banner_url", "/images/hero-bazaar.jpg", "Branding & Hero",
                        "Hero Background Banner URL", "Upload via Banner Studio or enter an image URL (recommended 1600×900 px).", "IMAGE", 7),

                // Announcement & Alerts
                new SiteSetting("announcement_enabled", "false", "Announcement & Alerts",
                        "Show Top Announcement Bar", "Display a promotional ribbon bar across the entire website.", "BOOLEAN", 1),
                new SiteSetting("announcement_text", "🎉 New Diwali & Winter Craft Festivals are now open for vendor stall bookings!", "Announcement & Alerts",
                        "Announcement Message", "Text displayed inside the top announcement bar.", "TEXT", 2),
                new SiteSetting("announcement_link", "/events", "Announcement & Alerts",
                        "Announcement Link URL", "Relative path (e.g. /events) or external URL when clicked.", "URL", 3),
                new SiteSetting("announcement_bg", "#8E141B", "Announcement & Alerts",
                        "Announcement Background Color", "Hex background color for the announcement bar.", "COLOR", 4),

                // Layout & Animations
                new SiteSetting("shop_gate_enabled", "true", "Layout & Animations",
                        "Enable Shop Gate Opening Animation", "Play the carved wooden bazaar door animation on homepage load.", "BOOLEAN", 1),
                new SiteSetting("marquee_enabled", "true", "Layout & Animations",
                        "Show Heritage Craft Marquee", "Display the scrolling strip of Indian crafts beneath the hero.", "BOOLEAN", 2),
                new SiteSetting("marquee_items", "Make in India,Vocal for Local,Banarasi Silk,Jaipur Blue Pottery,Malabar Spices,Assam Bamboo Craft,Kutch Bandhani,Moradabad Brassware,Kolhapuri Heritage,Dokra Tribal Art", "Layout & Animations",
                        "Marquee Craft Items", "Comma-separated list of heritage items shown in the marquee.", "TEXTAREA", 3),
                new SiteSetting("show_hero_stats", "true", "Layout & Animations",
                        "Show Hero Statistics Counters", "Display live counts for Festivals, Stalls, States & QR Passes.", "BOOLEAN", 4),
                new SiteSetting("show_featured_events", "true", "Layout & Animations",
                        "Show Featured Festivals Grid", "Show the upcoming brand festivals grid on the homepage.", "BOOLEAN", 5),
                new SiteSetting("show_how_it_works", "true", "Layout & Animations",
                        "Show 'How It Works' Section", "Display the 3-pillar guide for Organizers, Vendors & Customers.", "BOOLEAN", 6),
                new SiteSetting("show_heritage_section", "true", "Layout & Animations",
                        "Show Indian Heritage Diversity Section", "Display the state-wise craft tradition mosaic.", "BOOLEAN", 7),
                new SiteSetting("show_cta_banner", "true", "Layout & Animations",
                        "Show Bottom Call-to-Action Banner", "Display the final 'Ready to Host a Festival' CTA card.", "BOOLEAN", 8),

                // Theme Colors
                new SiteSetting("theme_primary_color", "#8E141B", "Theme Colors",
                        "Primary Crimson Color", "Main brand buttons, headers, and heritage accents.", "COLOR", 1),
                new SiteSetting("theme_accent_color", "#F3701A", "Theme Colors",
                        "Marigold Orange Accent", "Highlights, secondary CTAs, and festive borders.", "COLOR", 2),
                new SiteSetting("theme_indigo_color", "#231924", "Theme Colors",
                        "Warm Heritage Charcoal", "Hero backdrop, footer, and dark contrast bands.", "COLOR", 3),
                new SiteSetting("theme_emerald_color", "#146B5C", "Theme Colors",
                        "Emerald Green Color", "Success states, verified badges, and Make in India pills.", "COLOR", 4),

                // Access & Feature Toggles
                new SiteSetting("allow_organizer_signup", "true", "Feature Toggles",
                        "Allow Organizer Signups", "Enable new registrations for Event Organizer accounts.", "BOOLEAN", 1),
                new SiteSetting("allow_vendor_signup", "true", "Feature Toggles",
                        "Allow Vendor Signups", "Enable new registrations for Vendor / Stall Owner accounts.", "BOOLEAN", 2),
                new SiteSetting("allow_customer_signup", "true", "Feature Toggles",
                        "Allow Customer Signups", "Enable new registrations for Customer / Visitor accounts.", "BOOLEAN", 3),

                // Footer & Contact
                new SiteSetting("footer_about", "Connecting small business owners, master karigars, festival organizers, and conscious Indian shoppers across every state of Bharat.", "Footer & Contact",
                        "Footer About Copy", "Paragraph displayed in the left column of the footer.", "TEXTAREA", 1),
                new SiteSetting("footer_motto", "वसुधैव कुटुम्बकम् • आत्मनिर्भर भारत", "Footer & Contact",
                        "Footer Heritage Motto", "Bottom-right cultural motto shown in the footer.", "TEXT", 2),
                new SiteSetting("support_email", "support@vendormart.in", "Footer & Contact",
                        "Support Email", "Displayed in contact & admin communications.", "TEXT", 3),
                new SiteSetting("support_phone", "+91 1800-000-2026", "Footer & Contact",
                        "Support Phone / Helpline", "Helpline shown in contact details.", "TEXT", 4),
                new SiteSetting("social_facebook_url", "https://facebook.com", "Footer & Contact",
                        "Facebook URL", "Clickable Facebook icon link in the site footer.", "URL", 5),
                new SiteSetting("social_instagram_url", "https://instagram.com", "Footer & Contact",
                        "Instagram URL", "Clickable Instagram icon link in the site footer.", "URL", 6),
                new SiteSetting("social_whatsapp_url", "https://wa.me/9118000002026", "Footer & Contact",
                        "WhatsApp URL", "Clickable WhatsApp link (e.g. https://wa.me/91XXXXXXXXXX).", "URL", 7),
                new SiteSetting("social_x_url", "https://x.com", "Footer & Contact",
                        "X (Twitter) URL", "Clickable X icon link in the site footer.", "URL", 8)
        );
    }

    @Transactional
    public void ensureDefaults() {
        List<SiteSetting> defaults = defaultDefinitions();
        List<SiteSetting> missing = new ArrayList<>();
        for (SiteSetting def : defaults) {
            if (!settingRepository.existsById(def.getKey())) {
                missing.add(def);
            }
        }
        if (!missing.isEmpty()) {
            settingRepository.saveAll(missing);
        }
    }

    @Cacheable(CacheConfig.SITE_SETTINGS_CACHE)
    public Map<String, String> getSettingsMap() {
        Map<String, String> map = new LinkedHashMap<>();
        // Pre-populate defaults so templates never hit nulls
        for (SiteSetting def : defaultDefinitions()) {
            map.put(def.getKey(), def.getValue());
        }
        for (SiteSetting s : settingRepository.findAll()) {
            String val = s.getValue() == null ? "" : s.getValue().replace("🇮🇳", "").trim();
            map.put(s.getKey(), val);
        }
        return map;
    }

    public Map<String, List<SiteSetting>> getGroupedSettings() {
        ensureDefaults();
        return settingRepository.findAllByOrderByGroupAscDisplayOrderAsc().stream()
                .collect(Collectors.groupingBy(
                        SiteSetting::getGroup,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    public boolean getBoolean(String key, boolean fallback) {
        return settingRepository.findById(key)
                .map(SiteSetting::asBoolean)
                .orElse(fallback);
    }

    public String getValue(String key, String fallback) {
        return settingRepository.findById(key)
                .map(SiteSetting::getValue)
                .filter(v -> v != null && !v.isBlank())
                .orElse(fallback);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.SITE_SETTINGS_CACHE, allEntries = true)
    public void updateSetting(String key, String value, String updatedBy) {
        SiteSetting setting = settingRepository.findById(key).orElse(null);
        if (setting != null) {
            setting.setValue(value == null ? "" : value.trim());
            setting.setUpdatedBy(updatedBy);
            settingRepository.save(setting);
        }
    }

    @Transactional
    @CacheEvict(value = CacheConfig.SITE_SETTINGS_CACHE, allEntries = true)
    public void bulkUpdate(Map<String, String> incomingParams, String updatedBy) {
        ensureDefaults();
        List<SiteSetting> all = settingRepository.findAll();
        for (SiteSetting s : all) {
            if ("BOOLEAN".equalsIgnoreCase(s.getValueType())) {
                // Checkbox present => "true", absent => "false"
                boolean checked = incomingParams.containsKey("setting_" + s.getKey())
                        && ("true".equalsIgnoreCase(incomingParams.get("setting_" + s.getKey()))
                        || "on".equalsIgnoreCase(incomingParams.get("setting_" + s.getKey())));
                s.setValue(String.valueOf(checked));
                s.setUpdatedBy(updatedBy);
            } else if (incomingParams.containsKey("setting_" + s.getKey())) {
                String val = incomingParams.get("setting_" + s.getKey());
                s.setValue(val == null ? "" : val.trim());
                s.setUpdatedBy(updatedBy);
            }
        }
        settingRepository.saveAll(all);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.SITE_SETTINGS_CACHE, allEntries = true)
    public void resetToDefaults(String updatedBy) {
        List<SiteSetting> defaults = defaultDefinitions();
        for (SiteSetting def : defaults) {
            def.setUpdatedBy(updatedBy);
        }
        settingRepository.saveAll(defaults);
    }
}
