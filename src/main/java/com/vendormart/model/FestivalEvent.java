package com.vendormart.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "festival_events", uniqueConstraints = {
        @UniqueConstraint(columnNames = "event_code")
})
public class FestivalEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_code", nullable = false, unique = true, length = 32)
    private String eventCode;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 240)
    private String tagline;

    @Column(nullable = false, length = 2500)
    private String description;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(name = "theme_state", nullable = false, length = 80)
    private String themeState;

    @Column(name = "venue_name", nullable = false, length = 160)
    private String venueName;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(nullable = false, length = 80)
    private String state;

    @Column(nullable = false, length = 12)
    private String pincode;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "daily_timings", nullable = false, length = 80)
    private String dailyTimings = "10:00 AM – 9:30 PM";

    @Column(name = "total_stalls", nullable = false)
    private Integer totalStalls;

    @Column(name = "available_stalls", nullable = false)
    private Integer availableStalls;

    @Column(name = "stall_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal stallFee;

    @Column(name = "total_passes", nullable = false)
    private Integer totalPasses;

    @Column(name = "available_passes", nullable = false)
    private Integer availablePasses;

    @Column(name = "pass_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal passPrice;

    @Column(name = "banner_image", length = 255)
    private String bannerImage;

    @Column(length = 500)
    private String highlights;

    @Column(name = "make_in_india_certified", nullable = false)
    private boolean makeInIndiaCertified = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status = EventStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizer_id", nullable = false)
    private User organizer;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VendorRegistration> vendorRegistrations = new ArrayList<>();

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerPass> customerPasses = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.availableStalls == null) {
            this.availableStalls = this.totalStalls;
        }
        if (this.availablePasses == null) {
            this.availablePasses = this.totalPasses;
        }
        if (this.bannerImage == null || this.bannerImage.isBlank()) {
            this.bannerImage = "/images/hero-bazaar.png";
        }
    }

    public FestivalEvent() {}

    public int getBookedStallsCount() {
        if (totalStalls == null || availableStalls == null) return 0;
        return Math.max(0, totalStalls - availableStalls);
    }

    public int getSoldPassesCount() {
        if (totalPasses == null || availablePasses == null) return 0;
        return Math.max(0, totalPasses - availablePasses);
    }

    public List<String> getHighlightList() {
        if (highlights == null || highlights.isBlank()) return List.of();
        List<String> list = new ArrayList<>();
        for (String h : highlights.split(",")) {
            if (!h.trim().isEmpty()) {
                list.add(h.trim());
            }
        }
        return list;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEventCode() { return eventCode; }
    public void setEventCode(String eventCode) { this.eventCode = eventCode; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getThemeState() { return themeState; }
    public void setThemeState(String themeState) { this.themeState = themeState; }

    public String getVenueName() { return venueName; }
    public void setVenueName(String venueName) { this.venueName = venueName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getDailyTimings() { return dailyTimings; }
    public void setDailyTimings(String dailyTimings) { this.dailyTimings = dailyTimings; }

    public Integer getTotalStalls() { return totalStalls; }
    public void setTotalStalls(Integer totalStalls) { this.totalStalls = totalStalls; }

    public Integer getAvailableStalls() { return availableStalls; }
    public void setAvailableStalls(Integer availableStalls) { this.availableStalls = availableStalls; }

    public BigDecimal getStallFee() { return stallFee; }
    public void setStallFee(BigDecimal stallFee) { this.stallFee = stallFee; }

    public Integer getTotalPasses() { return totalPasses; }
    public void setTotalPasses(Integer totalPasses) { this.totalPasses = totalPasses; }

    public Integer getAvailablePasses() { return availablePasses; }
    public void setAvailablePasses(Integer availablePasses) { this.availablePasses = availablePasses; }

    public BigDecimal getPassPrice() { return passPrice; }
    public void setPassPrice(BigDecimal passPrice) { this.passPrice = passPrice; }

    public String getBannerImage() { return bannerImage; }
    public void setBannerImage(String bannerImage) { this.bannerImage = bannerImage; }

    public String getHighlights() { return highlights; }
    public void setHighlights(String highlights) { this.highlights = highlights; }

    public boolean isMakeInIndiaCertified() { return makeInIndiaCertified; }
    public void setMakeInIndiaCertified(boolean makeInIndiaCertified) { this.makeInIndiaCertified = makeInIndiaCertified; }

    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }

    public User getOrganizer() { return organizer; }
    public void setOrganizer(User organizer) { this.organizer = organizer; }

    public List<VendorRegistration> getVendorRegistrations() { return vendorRegistrations; }
    public void setVendorRegistrations(List<VendorRegistration> vendorRegistrations) { this.vendorRegistrations = vendorRegistrations; }

    public List<CustomerPass> getCustomerPasses() { return customerPasses; }
    public void setCustomerPasses(List<CustomerPass> customerPasses) { this.customerPasses = customerPasses; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
