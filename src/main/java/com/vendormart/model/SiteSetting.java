package com.vendormart.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "site_settings")
public class SiteSetting {

    @Id
    @Column(name = "setting_key", length = 80)
    private String key;

    @Column(name = "setting_value", length = 2000)
    private String value;

    @Column(name = "setting_group", nullable = false, length = 40)
    private String group;

    @Column(nullable = false, length = 120)
    private String label;

    @Column(length = 300)
    private String description;

    @Column(name = "value_type", nullable = false, length = 20)
    private String valueType; // TEXT, TEXTAREA, BOOLEAN, COLOR, IMAGE, URL

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "updated_by", length = 160)
    private String updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }

    public SiteSetting() {}

    public SiteSetting(String key, String value, String group, String label,
                       String description, String valueType, int displayOrder) {
        this.key = key;
        this.value = value;
        this.group = group;
        this.label = label;
        this.description = description;
        this.valueType = valueType;
        this.displayOrder = displayOrder;
    }

    public boolean asBoolean() {
        return "true".equalsIgnoreCase(value) || "1".equals(value) || "yes".equalsIgnoreCase(value);
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getValueType() { return valueType; }
    public void setValueType(String valueType) { this.valueType = valueType; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
