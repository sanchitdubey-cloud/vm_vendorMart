package com.vendormart.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_passes", uniqueConstraints = {
        @UniqueConstraint(columnNames = "unique_pass_id")
})
public class CustomerPass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "unique_pass_id", nullable = false, unique = true, length = 40)
    private String uniquePassId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private FestivalEvent event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(name = "holder_name", nullable = false, length = 120)
    private String holderName;

    @Column(name = "holder_email", nullable = false, length = 160)
    private String holderEmail;

    @Column(name = "holder_phone", nullable = false, length = 20)
    private String holderPhone;

    @Column(name = "holder_city", nullable = false, length = 80)
    private String holderCity;

    @Enumerated(EnumType.STRING)
    @Column(name = "pass_type", nullable = false, length = 24)
    private PassType passType = PassType.GENERAL;

    @Column(name = "amount_paid", nullable = false, precision = 10, scale = 2)
    private BigDecimal amountPaid;

    @Column(name = "entry_gate", nullable = false, length = 100)
    private String entryGate;

    @Column(name = "qr_payload", nullable = false, length = 600)
    private String qrPayload;

    @Column(nullable = false, length = 24)
    private String status = "ACTIVE";

    @Column(name = "issued_at", nullable = false, updatable = false)
    private LocalDateTime issuedAt;

    @PrePersist
    protected void onCreate() {
        this.issuedAt = LocalDateTime.now();
    }

    public CustomerPass() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUniquePassId() { return uniquePassId; }
    public void setUniquePassId(String uniquePassId) { this.uniquePassId = uniquePassId; }

    public FestivalEvent getEvent() { return event; }
    public void setEvent(FestivalEvent event) { this.event = event; }

    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }

    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }

    public String getHolderEmail() { return holderEmail; }
    public void setHolderEmail(String holderEmail) { this.holderEmail = holderEmail; }

    public String getHolderPhone() { return holderPhone; }
    public void setHolderPhone(String holderPhone) { this.holderPhone = holderPhone; }

    public String getHolderCity() { return holderCity; }
    public void setHolderCity(String holderCity) { this.holderCity = holderCity; }

    public PassType getPassType() { return passType; }
    public void setPassType(PassType passType) { this.passType = passType; }

    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }

    public String getEntryGate() { return entryGate; }
    public void setEntryGate(String entryGate) { this.entryGate = entryGate; }

    public String getQrPayload() { return qrPayload; }
    public void setQrPayload(String qrPayload) { this.qrPayload = qrPayload; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }
}
