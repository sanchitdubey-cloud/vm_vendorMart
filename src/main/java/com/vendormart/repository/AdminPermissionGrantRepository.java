package com.vendormart.repository;

import com.vendormart.model.AdminPermission;
import com.vendormart.model.AdminPermissionGrant;
import com.vendormart.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdminPermissionGrantRepository extends JpaRepository<AdminPermissionGrant, Long> {
    List<AdminPermissionGrant> findByUser(User user);
    List<AdminPermissionGrant> findByUserId(Long userId);
    boolean existsByUserAndPermission(User user, AdminPermission permission);
    void deleteByUser(User user);
}
