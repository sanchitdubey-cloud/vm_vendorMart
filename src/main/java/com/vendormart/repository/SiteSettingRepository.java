package com.vendormart.repository;

import com.vendormart.model.SiteSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SiteSettingRepository extends JpaRepository<SiteSetting, String> {
    List<SiteSetting> findAllByOrderByGroupAscDisplayOrderAsc();
}
