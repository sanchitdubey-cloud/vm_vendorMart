package com.vendormart.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "admin_permission_grants", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "permission"})
})
public class AdminPermissionGrant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AdminPermission permission;

    @Column(name = "granted_by_email", length = 160)
    private String grantedByEmail;

    @Column(name = "granted_by_name", length = 120)
    private String grantedByName;

    @Column(name = "granted_at", nullable = false, updatable = false)
    private LocalDateTime grantedAt;

    @PrePersist
    protected void onCreate() {
        this.grantedAt = LocalDateTime.now();
    }

    public AdminPermissionGrant() {}

    public AdminPermissionGrant(User user, AdminPermission permission, String grantedByEmail, String grantedByName) {
        this.user = user;
        this.permission = permission;
        this.grantedByEmail = grantedByEmail;
        this.grantedByName = grantedByName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public AdminPermission getPermission() { return permission; }
    public void setPermission(AdminPermission permission) { this.permission = permission; }

    public String getGrantedByEmail() { return grantedByEmail; }
    public void setGrantedByEmail(String grantedByEmail) { this.grantedByEmail = grantedByEmail; }

    public String getGrantedByName() { return grantedByName; }
    public void setGrantedByName(String grantedByName) { this.grantedByName = grantedByName; }

    public LocalDateTime getGrantedAt() { return grantedAt; }
    public void setGrantedAt(LocalDateTime grantedAt) { this.grantedAt = grantedAt; }
}
