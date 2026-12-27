package com.vendormart.repository;

import com.vendormart.model.CustomerPass;
import com.vendormart.model.FestivalEvent;
import com.vendormart.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerPassRepository extends JpaRepository<CustomerPass, Long> {
    List<CustomerPass> findByCustomerOrderByIssuedAtDesc(User customer);
    List<CustomerPass> findByEventOrderByIssuedAtDesc(FestivalEvent event);
    Optional<CustomerPass> findByUniquePassId(String uniquePassId);
    long countByEvent(FestivalEvent event);
}
