package com.vendormart.service;

import com.vendormart.model.*;
import com.vendormart.repository.AdminAuditLogRepository;
import com.vendormart.repository.AdminPermissionGrantRepository;
import com.vendormart.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminAccessService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final AdminPermissionGrantRepository grantRepository;
    private final AdminAuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAccessService(UserRepository userRepository,
                              AdminPermissionGrantRepository grantRepository,
                              AdminAuditLogRepository auditLogRepository,
                              PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.grantRepository = grantRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Returns the live effective set of permissions for an admin user from MySQL.
     * The Main Admin always retains every permission.
     */
    public Set<AdminPermission> getPermissions(User user) {
        if (user == null || user.getRole() != Role.ADMIN) {
            return EnumSet.noneOf(AdminPermission.class);
        }
        if (user.isMainAdmin()) {
            return EnumSet.allOf(AdminPermission.class);
        }
        List<AdminPermissionGrant> grants = grantRepository.findByUser(user);
        Set<AdminPermission> set = EnumSet.noneOf(AdminPermission.class);
        for (AdminPermissionGrant grant : grants) {
            set.add(grant.getPermission());
        }
        return set;
    }

    public boolean hasPermission(User user, AdminPermission permission) {
        if (user == null || !user.isEnabled() || user.getRole() != Role.ADMIN) {
            return false;
        }
        if (user.isMainAdmin()) {
            return true;
        }
        return grantRepository.existsByUserAndPermission(user, permission);
    }

    public AdminAccessLevel getAccessLevel(User user) {
        if (user != null && user.isMainAdmin()) {
            return AdminAccessLevel.SUPER_ADMIN;
        }
        return AdminAccessLevel.inferFrom(getPermissions(user));
    }

    public List<User> getAllAdmins() {
        return userRepository.findByRoleOrderByCreatedAtDesc(Role.ADMIN).stream()
                .sorted(Comparator.comparing(User::isMainAdmin).reversed()
                        .thenComparing(User::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    @Transactional
    public User createAdmin(String fullName, String email, String phone, String password,
                            AdminAccessLevel level, Set<AdminPermission> customPermissions,
                            User actor) {
        ensureCanManageAdmins(actor);

        String cleanEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new IllegalArgumentException("An account with email '" + cleanEmail + "' already exists.");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Admin password must be at least 8 characters long.");
        }

        Set<AdminPermission> resolvedPerms = resolvePermissions(level, customPermissions);
        // Only Main Admin or an admin with MANAGE_ADMINS can assign MANAGE_ADMINS
        if (resolvedPerms.contains(AdminPermission.MANAGE_ADMINS) && !hasPermission(actor, AdminPermission.MANAGE_ADMINS)) {
            throw new IllegalArgumentException("You do not have permission to grant Admin Management access.");
        }

        User admin = new User();
        admin.setUniqueUserCode("VM-ADM-" + (10000 + RANDOM.nextInt(89999)));
        admin.setRole(Role.ADMIN);
        admin.setMainAdmin(false);
        admin.setFullName(fullName.trim());
        admin.setEmail(cleanEmail);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setPhone(phone == null || phone.isBlank() ? "0000000000" : phone.trim());
        admin.setAddressLine("VendorMart Admin HQ");
        admin.setCity("New Delhi");
        admin.setState("Delhi (NCT)");
        admin.setPincode("110001");
        admin.setOrganizationName("VendorMart Platform Administration");
        admin.setMakeInIndiaPledge(true);
        admin.setEnabled(true);
        admin = userRepository.save(admin);

        replacePermissionsInternal(admin, resolvedPerms, actor);

        logAction(actor, "CREATE_ADMIN", "ADMIN", admin.getEmail(),
                "Created admin " + admin.getFullName() + " with level "
                        + AdminAccessLevel.inferFrom(resolvedPerms).getDisplayName()
                        + " (" + formatPermissions(resolvedPerms) + ")");
        return admin;
    }

    @Transactional
    public void updateAdminPermissions(Long targetAdminId, AdminAccessLevel level,
                                       Set<AdminPermission> customPermissions,
                                       boolean enabled, User actor) {
        ensureCanManageAdmins(actor);

        User target = userRepository.findById(targetAdminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin account not found."));
        if (target.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Selected user is not an Admin account.");
        }
        if (target.isMainAdmin()) {
            throw new IllegalArgumentException("The Main Admin retains full immutable access and cannot be restricted or disabled.");
        }
        if (target.getId().equals(actor.getId()) && !enabled) {
            throw new IllegalArgumentException("You cannot disable your own active admin account.");
        }

        Set<AdminPermission> resolvedPerms = resolvePermissions(level, customPermissions);
        // Prevent a non-main admin from accidentally stripping their own MANAGE_ADMINS permission
        if (target.getId().equals(actor.getId()) && !resolvedPerms.contains(AdminPermission.MANAGE_ADMINS)) {
            resolvedPerms.add(AdminPermission.MANAGE_ADMINS);
        }

        target.setEnabled(enabled);
        userRepository.save(target);

        replacePermissionsInternal(target, resolvedPerms, actor);

        logAction(actor, "UPDATE_ADMIN_ACCESS", "ADMIN", target.getEmail(),
                "Updated access for " + target.getFullName()
                        + " | Enabled=" + enabled
                        + " | Level=" + AdminAccessLevel.inferFrom(resolvedPerms).getDisplayName()
                        + " | Permissions=[" + formatPermissions(resolvedPerms) + "]");
    }

    @Transactional
    public void promoteExistingUserToAdmin(Long userId, AdminAccessLevel level,
                                           Set<AdminPermission> customPermissions, User actor) {
        ensureCanManageAdmins(actor);

        User target = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found."));
        if (target.isMainAdmin()) {
            throw new IllegalArgumentException("User is already the Main Admin.");
        }

        Set<AdminPermission> resolvedPerms = resolvePermissions(level, customPermissions);
        target.setRole(Role.ADMIN);
        target.setMainAdmin(false);
        target.setEnabled(true);
        userRepository.save(target);

        replacePermissionsInternal(target, resolvedPerms, actor);

        logAction(actor, "PROMOTE_ADMIN", "ADMIN", target.getEmail(),
                "Promoted " + target.getFullName() + " to Admin with permissions ["
                        + formatPermissions(resolvedPerms) + "]");
    }

    @Transactional
    public void deleteAdmin(Long targetAdminId, User actor) {
        ensureCanManageAdmins(actor);

        User target = userRepository.findById(targetAdminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin account not found."));
        if (target.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Target user is not an Admin.");
        }
        if (target.isMainAdmin()) {
            throw new IllegalArgumentException("The Main Admin account cannot be deleted.");
        }
        if (target.getId().equals(actor.getId())) {
            throw new IllegalArgumentException("You cannot delete your own active admin account.");
        }

        grantRepository.deleteByUser(target);
        userRepository.delete(target);

        logAction(actor, "DELETE_ADMIN", "ADMIN", target.getEmail(),
                "Deleted admin account " + target.getFullName());
    }

    @Transactional
    public void replacePermissionsInternal(User targetAdmin, Set<AdminPermission> permissions, User actor) {
        grantRepository.deleteByUser(targetAdmin);
        grantRepository.flush();

        String granterEmail = actor != null ? actor.getEmail() : "system@vendormart.in";
        String granterName = actor != null ? actor.getFullName() : "System Bootstrap";

        List<AdminPermissionGrant> newGrants = new ArrayList<>();
        for (AdminPermission perm : permissions) {
            newGrants.add(new AdminPermissionGrant(targetAdmin, perm, granterEmail, granterName));
        }
        grantRepository.saveAll(newGrants);
    }

    public List<AdminPermissionGrant> getGrantDetails(User admin) {
        return grantRepository.findByUser(admin);
    }

    public void logAction(User actor, String actionType, String targetType, String targetRef, String details) {
        String email = actor != null ? actor.getEmail() : "system@vendormart.in";
        String name = actor != null ? actor.getFullName() : "System";
        auditLogRepository.save(new AdminAuditLog(email, name, actionType, targetType, targetRef, details));
    }

    public List<AdminAuditLog> getRecentAuditLogs() {
        return auditLogRepository.findTop15ByOrderByCreatedAtDesc();
    }

    public List<AdminAuditLog> getAllAuditLogs() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc();
    }

    private void ensureCanManageAdmins(User actor) {
        if (!hasPermission(actor, AdminPermission.MANAGE_ADMINS)) {
            throw new SecurityException("Access denied: MANAGE_ADMINS permission is required.");
        }
    }

    private Set<AdminPermission> resolvePermissions(AdminAccessLevel level, Set<AdminPermission> customPermissions) {
        Set<AdminPermission> result = EnumSet.noneOf(AdminPermission.class);
        if (level != null && level != AdminAccessLevel.CUSTOM) {
            result.addAll(level.getDefaultPermissions());
        }
        if (customPermissions != null && !customPermissions.isEmpty()) {
            if (level == null || level == AdminAccessLevel.CUSTOM) {
                result.addAll(customPermissions);
            }
        }
        if (result.isEmpty()) {
            result.add(AdminPermission.VIEW_OVERVIEW);
        }
        return result;
    }

    private String formatPermissions(Set<AdminPermission> perms) {
        return perms.stream().map(Enum::name).sorted().collect(Collectors.joining(", "));
    }
}
