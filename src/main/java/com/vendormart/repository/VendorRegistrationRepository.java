package com.vendormart.repository;

import com.vendormart.model.FestivalEvent;
import com.vendormart.model.User;
import com.vendormart.model.VendorRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VendorRegistrationRepository extends JpaRepository<VendorRegistration, Long> {
    List<VendorRegistration> findByVendorOrderByRegisteredAtDesc(User vendor);
    List<VendorRegistration> findByEventOrderByRegisteredAtDesc(FestivalEvent event);
    Optional<VendorRegistration> findByEventAndVendor(FestivalEvent event, User vendor);
    boolean existsByEventAndVendor(FestivalEvent event, User vendor);
    long countByEvent(FestivalEvent event);
}
