package com.vendormart.repository;

import com.vendormart.model.AdminAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdminAuditLogRepository extends JpaRepository<AdminAuditLog, Long> {
    List<AdminAuditLog> findTop100ByOrderByCreatedAtDesc();
    List<AdminAuditLog> findTop15ByOrderByCreatedAtDesc();
}
