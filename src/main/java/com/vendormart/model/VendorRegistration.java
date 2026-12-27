package com.vendormart.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vendor_registrations", uniqueConstraints = {
        @UniqueConstraint(columnNames = "registration_code")
})
public class VendorRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_code", nullable = false, unique = true, length = 32)
    private String registrationCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private FestivalEvent event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private User vendor;

    @Column(name = "stall_name", nullable = false, length = 150)
    private String stallName;

    @Column(name = "stall_category", nullable = false, length = 100)
    private String stallCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "stall_size", nullable = false, length = 30)
    private StallSize stallSize = StallSize.STANDARD_10x10;

    @Column(name = "stall_number", nullable = false, length = 20)
    private String stallNumber;

    @Column(name = "products_showcase", nullable = false, length = 1000)
    private String productsShowcase;

    @Column(name = "special_requirements", length = 500)
    private String specialRequirements;

    @Column(name = "fee_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal feeAmount;

    @Column(nullable = false, length = 24)
    private String status = "CONFIRMED";

    @Column(name = "registered_at", nullable = false, updatable = false)
    private LocalDateTime registeredAt;

    @PrePersist
    protected void onCreate() {
        this.registeredAt = LocalDateTime.now();
    }

    public VendorRegistration() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRegistrationCode() { return registrationCode; }
    public void setRegistrationCode(String registrationCode) { this.registrationCode = registrationCode; }

    public FestivalEvent getEvent() { return event; }
    public void setEvent(FestivalEvent event) { this.event = event; }

    public User getVendor() { return vendor; }
    public void setVendor(User vendor) { this.vendor = vendor; }

    public String getStallName() { return stallName; }
    public void setStallName(String stallName) { this.stallName = stallName; }

    public String getStallCategory() { return stallCategory; }
    public void setStallCategory(String stallCategory) { this.stallCategory = stallCategory; }

    public StallSize getStallSize() { return stallSize; }
    public void setStallSize(StallSize stallSize) { this.stallSize = stallSize; }

    public String getStallNumber() { return stallNumber; }
    public void setStallNumber(String stallNumber) { this.stallNumber = stallNumber; }

    public String getProductsShowcase() { return productsShowcase; }
    public void setProductsShowcase(String productsShowcase) { this.productsShowcase = productsShowcase; }

    public String getSpecialRequirements() { return specialRequirements; }
    public void setSpecialRequirements(String specialRequirements) { this.specialRequirements = specialRequirements; }

    public BigDecimal getFeeAmount() { return feeAmount; }
    public void setFeeAmount(BigDecimal feeAmount) { this.feeAmount = feeAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
}
