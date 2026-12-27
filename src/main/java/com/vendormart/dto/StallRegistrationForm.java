package com.vendormart.dto;

import com.vendormart.model.StallSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StallRegistrationForm {

    @NotBlank(message = "Stall / Brand name is required")
    @Size(max = 150)
    private String stallName;

    @NotBlank(message = "Stall category is required")
    private String stallCategory;

    private String otherStallCategory;

    @NotNull(message = "Please select a stall size")
    private StallSize stallSize = StallSize.STANDARD_10x10;

    @NotBlank(message = "Please describe the Indian products you will showcase")
    @Size(min = 10, max = 1000)
    private String productsShowcase;

    @Size(max = 500)
    private String specialRequirements;

    public StallRegistrationForm() {}

    public String getStallName() { return stallName; }
    public void setStallName(String stallName) { this.stallName = stallName; }

    public String getStallCategory() { return stallCategory; }
    public void setStallCategory(String stallCategory) { this.stallCategory = stallCategory; }

    public String getOtherStallCategory() { return otherStallCategory; }
    public void setOtherStallCategory(String otherStallCategory) { this.otherStallCategory = otherStallCategory; }

    public StallSize getStallSize() { return stallSize; }
    public void setStallSize(StallSize stallSize) { this.stallSize = stallSize; }

    public String getProductsShowcase() { return productsShowcase; }
    public void setProductsShowcase(String productsShowcase) { this.productsShowcase = productsShowcase; }

    public String getSpecialRequirements() { return specialRequirements; }
    public void setSpecialRequirements(String specialRequirements) { this.specialRequirements = specialRequirements; }
}
