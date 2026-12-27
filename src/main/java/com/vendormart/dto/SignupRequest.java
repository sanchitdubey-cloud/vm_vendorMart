package com.vendormart.dto;

import com.vendormart.model.Role;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class SignupRequest {

    @NotNull(message = "Please choose your account role")
    private Role role = Role.CUSTOMER;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
    private String fullName;

    @NotBlank(message = "Email address is required")
    @Email(message = "Please enter a valid email address")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String phone;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    private String gender;

    @NotBlank(message = "Street address is required")
    @Size(max = 255)
    private String addressLine;

    @NotBlank(message = "City is required")
    @Size(max = 80)
    private String city;

    @NotBlank(message = "State / UT is required")
    @Size(max = 80)
    private String state;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[1-9]\\d{5}$", message = "Enter a valid 6-digit Indian pincode")
    private String pincode;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 64, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank(message = "Please confirm your password")
    private String confirmPassword;

    // Organizer-specific fields
    private String organizationName;
    private String organizationType;
    private String otherOrganizationType;
    private String organizerLicense;

    // Vendor-specific fields
    private String businessName;
    private String businessCategory;
    private String otherBusinessCategory;
    private String craftOriginState;
    private Integer yearsInBusiness;
    private String productDescription;

    // Shared Org / Vendor field
    private String gstOrUdyamNumber;
    private String websiteUrl;

    // Customer-specific fields
    private String interests;
    private String idProofType;
    private String otherIdProofType;
    private String idProofLast4;

    private String bio;

    @AssertTrue(message = "Please accept the Make in India & community guidelines pledge")
    private boolean makeInIndiaPledge = false;

    public SignupRequest() {}

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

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

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public String getOrganizationType() { return organizationType; }
    public void setOrganizationType(String organizationType) { this.organizationType = organizationType; }

    public String getOtherOrganizationType() { return otherOrganizationType; }
    public void setOtherOrganizationType(String otherOrganizationType) { this.otherOrganizationType = otherOrganizationType; }

    public String getOrganizerLicense() { return organizerLicense; }
    public void setOrganizerLicense(String organizerLicense) { this.organizerLicense = organizerLicense; }

    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }

    public String getBusinessCategory() { return businessCategory; }
    public void setBusinessCategory(String businessCategory) { this.businessCategory = businessCategory; }

    public String getOtherBusinessCategory() { return otherBusinessCategory; }
    public void setOtherBusinessCategory(String otherBusinessCategory) { this.otherBusinessCategory = otherBusinessCategory; }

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

    public String getOtherIdProofType() { return otherIdProofType; }
    public void setOtherIdProofType(String otherIdProofType) { this.otherIdProofType = otherIdProofType; }

    public String getIdProofLast4() { return idProofLast4; }
    public void setIdProofLast4(String idProofLast4) { this.idProofLast4 = idProofLast4; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public boolean isMakeInIndiaPledge() { return makeInIndiaPledge; }
    public void setMakeInIndiaPledge(boolean makeInIndiaPledge) { this.makeInIndiaPledge = makeInIndiaPledge; }
}
