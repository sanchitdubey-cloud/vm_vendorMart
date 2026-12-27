package com.vendormart.controller;

import com.vendormart.model.BannerAsset;
import com.vendormart.repository.BannerAssetRepository;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.concurrent.TimeUnit;

@Controller
public class BannerController {

    private final BannerAssetRepository bannerAssetRepository;

    public BannerController(BannerAssetRepository bannerAssetRepository) {
        this.bannerAssetRepository = bannerAssetRepository;
    }

    @GetMapping("/banners/{id}")
    public ResponseEntity<byte[]> serveBanner(@PathVariable Long id) {
        BannerAsset asset = bannerAssetRepository.findById(id).orElse(null);
        if (asset == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, asset.getContentType())
                .cacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic())
                .contentType(MediaType.parseMediaType(asset.getContentType()))
                .body(asset.getData());
    }
}
