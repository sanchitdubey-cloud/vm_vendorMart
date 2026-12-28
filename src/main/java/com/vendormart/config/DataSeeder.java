package com.vendormart.config;

import com.vendormart.dto.PassBookingForm;
import com.vendormart.dto.StallRegistrationForm;
import com.vendormart.model.*;
import com.vendormart.repository.FestivalEventRepository;
import com.vendormart.repository.UserRepository;
import com.vendormart.service.AdminAccessService;
import com.vendormart.service.EventService;
import com.vendormart.service.SiteSettingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final FestivalEventRepository eventRepository;
    private final EventService eventService;
    private final PasswordEncoder passwordEncoder;
    private final AdminAccessService adminAccessService;
    private final SiteSettingService siteSettingService;

    @Value("${ADMIN_EMAIL:admin@vendormart.in}")
    private String mainAdminEmail;

    @Value("${ADMIN_PASSWORD:Admin@2026}")
    private String mainAdminPassword;

    public DataSeeder(UserRepository userRepository,
                      FestivalEventRepository eventRepository,
                      EventService eventService,
                      PasswordEncoder passwordEncoder,
                      AdminAccessService adminAccessService,
                      SiteSettingService siteSettingService) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.eventService = eventService;
        this.passwordEncoder = passwordEncoder;
        this.adminAccessService = adminAccessService;
        this.siteSettingService = siteSettingService;
    }

    @Override
    public void run(String... args) {
        // Always ensure default UI settings & Main Admin exist idempotently (even on existing DBs)
        siteSettingService.ensureDefaults();
        ensureMainAdmin();

        if (userRepository.countByRole(Role.ORGANIZER) > 0 || eventRepository.count() > 0) {
            return;
        }

        log.info("Seeding initial Indian cultural heritage festivals & demo accounts...");

        // Demo Organizer
        User organizer = new User();
        organizer.setUniqueUserCode("VM-ORG-10001");
        organizer.setRole(Role.ORGANIZER);
        organizer.setFullName("Aarav Sharma");
        organizer.setEmail("organizer@vendormart.in");
        organizer.setPasswordHash(passwordEncoder.encode("Bharat@123"));
        organizer.setPhone("9810011223");
        organizer.setDateOfBirth(LocalDate.of(1988, 8, 15));
        organizer.setGender("Male");
        organizer.setAddressLine("14 Janpath Heritage Marg, Connaught Place");
        organizer.setCity("New Delhi");
        organizer.setState("Delhi (NCT)");
        organizer.setPincode("110001");
        organizer.setOrganizationName("Bharat Utsav & Shilp Collective");
        organizer.setOrganizationType("Cultural Festival Committee");
        organizer.setOrganizerLicense("MSME-DL-2026-4410");
        organizer.setGstOrUdyamNumber("07AABCB1234F1Z5");
        organizer.setWebsiteUrl("https://bharatutsav.in");
        organizer.setBio("Curating nationwide Make in India craft bazaars and regional brand carnivals since 2018.");
        organizer = userRepository.save(organizer);

        // Demo Vendor
        User vendor = new User();
        vendor.setUniqueUserCode("VM-VND-20001");
        vendor.setRole(Role.VENDOR);
        vendor.setFullName("Meera Devi Prajapati");
        vendor.setEmail("vendor@vendormart.in");
        vendor.setPasswordHash(passwordEncoder.encode("Bharat@123"));
        vendor.setPhone("9829044556");
        vendor.setDateOfBirth(LocalDate.of(1991, 3, 21));
        vendor.setGender("Female");
        vendor.setAddressLine("28 Johari Craft Lane, Bapu Nagar");
        vendor.setCity("Jaipur");
        vendor.setState("Rajasthan");
        vendor.setPincode("302015");
        vendor.setBusinessName("Mitti & Mor Heritage Crafts");
        vendor.setBusinessCategory("Terracotta, Pottery & Brassware");
        vendor.setCraftOriginState("Rajasthan");
        vendor.setYearsInBusiness(7);
        vendor.setGstOrUdyamNumber("UDYAM-RJ-17-0023891");
        vendor.setProductDescription("Hand-painted Jaipur blue pottery, festival terracotta diyas, and artisan brass homeware crafted by 18 rural women artisans.");
        vendor = userRepository.save(vendor);

        // Demo Customer
        User customer = new User();
        customer.setUniqueUserCode("VM-CUS-30001");
        customer.setRole(Role.CUSTOMER);
        customer.setFullName("Rohan Kulkarni");
        customer.setEmail("customer@vendormart.in");
        customer.setPasswordHash(passwordEncoder.encode("Bharat@123"));
        customer.setPhone("9820077889");
        customer.setDateOfBirth(LocalDate.of(1996, 11, 4));
        customer.setGender("Male");
        customer.setAddressLine("702 Prabhat Road, Deccan Gymkhana");
        customer.setCity("Pune");
        customer.setState("Maharashtra");
        customer.setPincode("411004");
        customer.setInterests("Handloom, Handicrafts, Organic Spices, Tribal Jewellery");
        customer.setIdProofType("Aadhaar");
        customer.setIdProofLast4("4821");
        customer = userRepository.save(customer);

        LocalDate today = LocalDate.now();

        FestivalEvent e1 = buildEvent("BHF-2026-SRJK",
                "Surajkund Swadeshi Haat & Shilp Utsav",
                "India's grandest open-air celebration of master weavers, potters & homegrown brands.",
                "Step beneath towering marigold-draped arches into a vibrant village of over 120 small businesses from 28 Indian states. Witness live charkha spinning, folk dances from Rajasthan and Punjab, regional street delicacies, and direct-from-artisan shopping designed to champion Make in India and Vocal for Local.",
                "Grand Brand Festival", "Pan-India",
                "Surajkund Heritage Amphitheatre", "Surajkund Mela Ground, Sector 42",
                "Faridabad", "Haryana", "121009",
                today.plusDays(12), today.plusDays(20), "10:00 AM – 9:30 PM",
                120, new BigDecimal("4500"), 1500, new BigDecimal("199"),
                "/images/hero-bazaar.jpg",
                "Live Pottery Wheel,Folk Dance Evenings,120+ Artisan Stalls,Regional Food Court,Kids Craft Corner",
                organizer);

        FestivalEvent e2 = buildEvent("BHF-2026-KSHS",
                "Kashi Silk & Khadi Handloom Carnival",
                "Celebrating Banarasi brocades, Chanderi drapes, and India's timeless weaving clusters.",
                "A curated textile festival connecting master weaver cooperatives directly with conscious Indian shoppers and boutique buyers. Explore GI-tagged silks, naturally dyed khadi kurtas, block-printed dupattas, and live loom demonstrations under warm sandstone pavilions.",
                "Handloom & Textiles", "Uttar Pradesh",
                "Sanskriti Kala Courtyard", "Nadesar Heritage Lawn, Cantonment",
                "Varanasi", "Uttar Pradesh", "221002",
                today.plusDays(25), today.plusDays(30), "10:30 AM – 8:30 PM",
                75, new BigDecimal("3800"), 800, new BigDecimal("149"),
                "/images/event-handloom.jpg",
                "GI-Tagged Weaves,Live Loom Demo,Designer Talks,Khadi Fashion Walk",
                organizer);

        FestivalEvent e3 = buildEvent("BHF-2026-RJPT",
                "Royal Rajputana Pottery & Brass Mela",
                "Blue pottery, terracotta lamps, Dhokra brass & heritage home decor from across Bharat.",
                "An evocative evening bazaar celebrating India's earthen and metallic artistry. Meet award-winning potters from Jaipur, Khurja, and Bankura alongside Moradabad brass artisans showcasing heirloom diyas, urulis, vases, and contemporary Swadeshi interiors.",
                "Handicrafts & Pottery", "Rajasthan",
                "Hawa Mahal Heritage Pavilion", "JLN Marg Exhibition Grounds",
                "Jaipur", "Rajasthan", "302004",
                today.plusDays(38), today.plusDays(43), "11:00 AM – 9:30 PM",
                90, new BigDecimal("3200"), 1000, new BigDecimal("129"),
                "/images/event-pottery.jpg",
                "Blue Pottery Workshop,Brass Casting Demo,Rajasthani Puppet Show,Diya Painting",
                organizer);

        FestivalEvent e4 = buildEvent("BHF-2026-DKSH",
                "Dakshin Bharat Spices & Organic Expo",
                "Farm-fresh Malabar spices, filter coffee, cold-pressed oils & artisanal foods.",
                "Taste the richness of Southern India's fertile estates! Independent spice growers, women-led pickle collectives, millet bakers, and Ayurvedic wellness founders gather for four aromatic days of tastings, heritage recipe showcases, and direct farm-to-home shopping.",
                "Regional Cuisine & Spices", "Tamil Nadu",
                "Valluvar Heritage Hall", "Nungambakkam Cultural Grounds",
                "Chennai", "Tamil Nadu", "600034",
                today.plusDays(50), today.plusDays(54), "9:30 AM – 9:00 PM",
                80, new BigDecimal("2900"), 1200, new BigDecimal("159"),
                "/images/event-spices.jpg",
                "Spice Tasting Trail,Millet Bakery,Cold-Pressed Oils,Filter Coffee Bar",
                organizer);

        FestivalEvent e5 = buildEvent("BHF-2026-PRVT",
                "Purvottar Bamboo & Swadeshi Startup Fest",
                "Sustainable bamboo design, Assam teas & green D2C innovations from Northeast India.",
                "Discover the extraordinary eco-craftsmanship and entrepreneurial spirit of the Seven Sisters. From sculpted bamboo pendant lamps and handwoven cane furniture to single-origin organic teas and plastic-free home essentials — proudly Made in India.",
                "Eco Bamboo & Organic", "Assam",
                "Brahmaputra Craft Arena", "Khanapara Trade Fair Complex",
                "Guwahati", "Assam", "781022",
                today.plusDays(62), today.plusDays(67), "10:00 AM – 8:30 PM",
                65, new BigDecimal("2500"), 900, new BigDecimal("99"),
                "/images/event-bamboo.jpg",
                "Bamboo Architecture,Organic Tea Lounge,Bihu Performance,D2C Founder Pitch",
                organizer);

        FestivalEvent e6 = buildEvent("BHF-2026-JWLK",
                "Swarna & Tribal Jewellery Heritage Bazaar",
                "Oxidized silver, Kundan, Bidriware & terracotta adornments by master karigars.",
                "From royal Kundan craftsmanship to rustic Odisha filigree and Dokra tribal neckpieces, this intimate lantern-lit showcase honours centuries-old Indian adornment traditions. Every piece is sourced directly from independent karigars and small family studios.",
                "Tribal Art & Jewellery", "Gujarat",
                "Sabarmati Riverfront Haat", "Ashram Road Cultural Promenade",
                "Ahmedabad", "Gujarat", "380009",
                today.plusDays(74), today.plusDays(78), "11:00 AM – 10:00 PM",
                70, new BigDecimal("4200"), 1100, new BigDecimal("179"),
                "/images/event-jewellery.jpg",
                "Live Filigree Craft,Custom Silver Engraving,Garba Night,Heritage Appraisal",
                organizer);

        e1 = eventRepository.save(e1);
        e2 = eventRepository.save(e2);
        e3 = eventRepository.save(e3);
        eventRepository.save(e4);
        eventRepository.save(e5);
        eventRepository.save(e6);

        // Seed sample vendor registration
        StallRegistrationForm stallForm = new StallRegistrationForm();
        stallForm.setStallName("Mitti & Mor Heritage Crafts");
        stallForm.setStallCategory("Terracotta, Pottery & Brassware");
        stallForm.setStallSize(StallSize.CORNER_12x12);
        stallForm.setProductsShowcase("Jaipur blue pottery vases, festive terracotta diya sets, hand-engraved brass urulis and artisanal planters.");
        stallForm.setSpecialRequirements("2 spotlight sockets and wooden display plinth");
        eventService.registerVendorStall(e1, vendor, stallForm);

        StallRegistrationForm stallForm2 = new StallRegistrationForm();
        stallForm2.setStallName("Mitti & Mor Studio — Jaipur");
        stallForm2.setStallCategory("Terracotta, Pottery & Brassware");
        stallForm2.setStallSize(StallSize.STANDARD_10x10);
        stallForm2.setProductsShowcase("Signature blue pottery coasters, tea sets, wall plates, and hand-painted terracotta kulhads.");
        eventService.registerVendorStall(e3, vendor, stallForm2);

        // Seed sample customer pass (for immediate QR ID Card preview)
        PassBookingForm passForm = new PassBookingForm();
        passForm.setHolderName(customer.getFullName());
        passForm.setHolderEmail(customer.getEmail());
        passForm.setHolderPhone(customer.getPhone());
        passForm.setHolderCity(customer.getCity());
        passForm.setPassType(PassType.VIP_ARTISAN);
        eventService.issueCustomerPass(e1, customer, passForm);

        log.info("Seeded 6 festivals, 3 demo users, 2 vendor stalls, and 1 QR visitor pass.");
    }

    private void ensureMainAdmin() {
        String cleanEmail = mainAdminEmail.trim().toLowerCase();
        String rawEnvEmail = System.getenv("ADMIN_EMAIL");
        String rawEnvPassword = System.getenv("ADMIN_PASSWORD");
        boolean hasExplicitEmail = rawEnvEmail != null && !rawEnvEmail.isBlank();
        boolean hasExplicitPassword = rawEnvPassword != null && !rawEnvPassword.isBlank();

        User currentMain = userRepository.findFirstByMainAdminTrue().orElse(null);
        if (currentMain != null) {
            boolean changed = false;
            if (hasExplicitEmail && !cleanEmail.equalsIgnoreCase(currentMain.getEmail())) {
                if (!userRepository.existsByEmailIgnoreCase(cleanEmail)) {
                    currentMain.setEmail(cleanEmail);
                    changed = true;
                } else {
                    log.warn("Cannot rename Main Admin to {} because another user already uses that email.", cleanEmail);
                }
            }
            if (hasExplicitPassword && !passwordEncoder.matches(mainAdminPassword, currentMain.getPasswordHash())) {
                currentMain.setPasswordHash(passwordEncoder.encode(mainAdminPassword));
                changed = true;
            }
            if (!currentMain.isEnabled()) {
                currentMain.setEnabled(true);
                changed = true;
            }
            if (changed) {
                userRepository.save(currentMain);
                log.info("Synced Main Admin credentials from ADMIN_EMAIL / ADMIN_PASSWORD environment variables (email={}).",
                        currentMain.getEmail());
            }
            return;
        }
        User existing = userRepository.findByEmailIgnoreCase(cleanEmail).orElse(null);
        if (existing != null) {
            existing.setRole(Role.ADMIN);
            existing.setMainAdmin(true);
            existing.setEnabled(true);
            existing = userRepository.save(existing);
            adminAccessService.replacePermissionsInternal(existing, EnumSet.allOf(AdminPermission.class), null);
            log.info("Promoted existing account {} to Main Admin with full DB permissions.", cleanEmail);
            return;
        }

        User mainAdmin = new User();
        mainAdmin.setUniqueUserCode("VM-ADM-00001");
        mainAdmin.setRole(Role.ADMIN);
        mainAdmin.setMainAdmin(true);
        mainAdmin.setFullName("Sanchit Dubey (Main Admin)");
        mainAdmin.setEmail(cleanEmail);
        mainAdmin.setPasswordHash(passwordEncoder.encode(mainAdminPassword));
        mainAdmin.setPhone("9999900001");
        mainAdmin.setAddressLine("MelaMitra National Headquarters");
        mainAdmin.setCity("New Delhi");
        mainAdmin.setState("Delhi (NCT)");
        mainAdmin.setPincode("110001");
        mainAdmin.setOrganizationName("MelaMitra Platform Administration");
        mainAdmin.setOrganizationType("Central Platform Authority");
        mainAdmin.setMakeInIndiaPledge(true);
        mainAdmin.setEnabled(true);
        mainAdmin = userRepository.save(mainAdmin);

        adminAccessService.replacePermissionsInternal(mainAdmin, EnumSet.allOf(AdminPermission.class), null);
        log.info("Seeded Main Admin account ({}) with all DB-backed permissions.", cleanEmail);
    }

    private FestivalEvent buildEvent(String code, String title, String tagline, String desc,
                                     String category, String themeState,
                                     String venue, String address, String city, String state, String pin,
                                     LocalDate start, LocalDate end, String timings,
                                     int totalStalls, BigDecimal stallFee,
                                     int totalPasses, BigDecimal passPrice,
                                     String banner, String highlights, User organizer) {
        FestivalEvent e = new FestivalEvent();
        e.setEventCode(code);
        e.setTitle(title);
        e.setTagline(tagline);
        e.setDescription(desc);
        e.setCategory(category);
        e.setThemeState(themeState);
        e.setVenueName(venue);
        e.setAddress(address);
        e.setCity(city);
        e.setState(state);
        e.setPincode(pin);
        e.setStartDate(start);
        e.setEndDate(end);
        e.setDailyTimings(timings);
        e.setTotalStalls(totalStalls);
        e.setAvailableStalls(totalStalls);
        e.setStallFee(stallFee);
        e.setTotalPasses(totalPasses);
        e.setAvailablePasses(totalPasses);
        e.setPassPrice(passPrice);
        e.setBannerImage(banner);
        e.setHighlights(highlights);
        e.setMakeInIndiaCertified(true);
        e.setStatus(EventStatus.OPEN);
        e.setOrganizer(organizer);
        return e;
    }
}
