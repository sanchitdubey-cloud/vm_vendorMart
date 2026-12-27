package com.vendormart.dto;

import com.vendormart.model.EventStatus;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EventForm {

    @NotBlank(message = "Event title is required")
    @Size(min = 5, max = 160)
    private String title;

    @NotBlank(message = "Short tagline is required")
    @Size(max = 240)
    private String tagline;

    @NotBlank(message = "Event description is required")
    @Size(min = 20, max = 2500)
    private String description;

    @NotBlank(message = "Please select a category")
    private String category;

    private String otherCategory;

    @NotBlank(message = "Cultural theme state/region is required")
    private String themeState;

    @NotBlank(message = "Venue name is required")
    private String venueName;

    @NotBlank(message = "Venue address is required")
    private String address;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[1-9]\\d{5}$", message = "Enter a valid 6-digit Indian pincode")
    private String pincode;

    @NotNull(message = "Start date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @NotBlank(message = "Daily timings are required")
    private String dailyTimings = "10:00 AM – 9:30 PM";

    @NotNull(message = "Total stalls count is required")
    @Min(value = 5, message = "At least 5 stalls required")
    @Max(value = 2000)
    private Integer totalStalls = 60;

    @NotNull(message = "Stall fee is required")
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal stallFee = new BigDecimal("3500");

    @NotNull(message = "Total visitor passes count is required")
    @Min(value = 10)
    @Max(value = 100000)
    private Integer totalPasses = 500;

    @NotNull(message = "General pass price is required")
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal passPrice = new BigDecimal("199");

    private String bannerImage = "/images/hero-bazaar.jpg";

    private String highlights;

    private boolean makeInIndiaCertified = true;

    private EventStatus status = EventStatus.OPEN;

    public EventForm() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getOtherCategory() { return otherCategory; }
    public void setOtherCategory(String otherCategory) { this.otherCategory = otherCategory; }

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

    public BigDecimal getStallFee() { return stallFee; }
    public void setStallFee(BigDecimal stallFee) { this.stallFee = stallFee; }

    public Integer getTotalPasses() { return totalPasses; }
    public void setTotalPasses(Integer totalPasses) { this.totalPasses = totalPasses; }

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
}
