package com.vendormart.dto;

import com.vendormart.model.PassType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class PassBookingForm {

    @NotBlank(message = "Pass holder name is required")
    private String holderName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String holderEmail;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String holderPhone;

    @NotBlank(message = "City is required")
    private String holderCity;

    @NotNull(message = "Choose a pass tier")
    private PassType passType = PassType.GENERAL;

    public PassBookingForm() {}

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
}
