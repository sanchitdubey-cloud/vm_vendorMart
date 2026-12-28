package com.vendormart.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email"),
        @UniqueConstraint(columnNames = "unique_user_code")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "unique_user_code", nullable = false, unique = true, length = 32)
    private String uniqueUserCode;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 120)
    private String passwordHash;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(length = 24)
    private String gender;

    @Column(name = "address_line", nullable = false, length = 255)
    private String addressLine;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(nullable = false, length = 80)
    private String state;

    @Column(nullable = false, length = 12)
    private String pincode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    // Organizer-specific fields
    @Column(name = "organization_name", length = 150)
    private String organizationName;

    @Column(name = "organization_type", length = 80)
    private String organizationType;

    @Column(name = "organizer_license", length = 80)
    private String organizerLicense;

    // Vendor-specific fields
    @Column(name = "business_name", length = 150)
    private String businessName;

    @Column(name = "business_category", length = 100)
    private String businessCategory;

    @Column(name = "craft_origin_state", length = 80)
    private String craftOriginState;

    @Column(name = "years_in_business")
    private Integer yearsInBusiness;

    @Column(name = "product_description", length = 1000)
    private String productDescription;

    // Shared business/organizer identifier
    @Column(name = "gst_or_udyam_number", length = 60)
    private String gstOrUdyamNumber;

    @Column(name = "website_url", length = 255)
    private String websiteUrl;

    // Customer-specific fields
    @Column(name = "interests", length = 300)
    private String interests;

    @Column(name = "id_proof_type", length = 60)
    private String idProofType;

    @Column(name = "id_proof_last4", length = 12)
    private String idProofLast4;

    @Column(length = 600)
    private String bio;

    @Column(name = "make_in_india_pledge", nullable = false)
    private boolean makeInIndiaPledge = true;

    @Column(name = "is_main_admin", nullable = false)
    private boolean mainAdmin = false;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Constructors
    public User() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUniqueUserCode() { return uniqueUserCode; }
    public void setUniqueUserCode(String uniqueUserCode) { this.uniqueUserCode = uniqueUserCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public String getOrganizationType() { return organizationType; }
    public void setOrganizationType(String organizationType) { this.organizationType = organizationType; }

    public String getOrganizerLicense() { return organizerLicense; }
    public void setOrganizerLicense(String organizerLicense) { this.organizerLicense = organizerLicense; }

    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }

    public String getBusinessCategory() { return businessCategory; }
    public void setBusinessCategory(String businessCategory) { this.businessCategory = businessCategory; }

    public String getCraftOriginState() { return craftOriginState; }
    public void setCraftOriginState(String craftOriginState) { this.craftOriginState = craftOriginState; }

    public Integer getYearsInBusiness() { return yearsInBusiness; }
    public void setYearsInBusiness(Integer yearsInBusiness) { this.yearsInBusiness = yearsInBusiness; }

    public String getProductDescription() { return productDescription; }
    public void setProductDescription(String productDescription) { this.productDescription = productDescription; }

    public String getGstOrUdyamNumber() { return gstOrUdyamNumber; }
    public void setGstOrUdyamNumber(String gstOrUdyamNumber) { this.gstOrUdyamNumber = gstOrUdyamNumber; }

    public String getWebsiteUrl() { return websiteUrl; }
    public void setWebsiteUrl(String websiteUrl) { this.websiteUrl = websiteUrl; }

    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }

    public String getIdProofType() { return idProofType; }
    public void setIdProofType(String idProofType) { this.idProofType = idProofType; }

    public String getIdProofLast4() { return idProofLast4; }
    public void setIdProofLast4(String idProofLast4) { this.idProofLast4 = idProofLast4; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public boolean isMakeInIndiaPledge() { return makeInIndiaPledge; }
    public void setMakeInIndiaPledge(boolean makeInIndiaPledge) { this.makeInIndiaPledge = makeInIndiaPledge; }

    public boolean isMainAdmin() { return mainAdmin; }
    public void setMainAdmin(boolean mainAdmin) { this.mainAdmin = mainAdmin; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
