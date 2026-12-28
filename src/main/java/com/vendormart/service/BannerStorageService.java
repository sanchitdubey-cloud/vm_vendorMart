package com.vendormart.service;

import com.vendormart.model.BannerAsset;
import com.vendormart.repository.BannerAssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Service
public class BannerStorageService {

    private static final long MAX_BYTES = 5L * 1024L * 1024L; // 5 MB
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    private final BannerAssetRepository bannerAssetRepository;

    public BannerStorageService(BannerAssetRepository bannerAssetRepository) {
        this.bannerAssetRepository = bannerAssetRepository;
    }

    @Transactional
    public BannerAsset storeBanner(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please choose an image file to upload.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("Banner image must be 5 MB or smaller.");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Unsupported image format. Upload JPG, PNG, or WebP.");
        }
        try {
            String normalizedType = "image/jpg".equals(contentType) ? "image/jpeg" : contentType;
            String originalName = file.getOriginalFilename() == null ? "banner.jpg" : file.getOriginalFilename();
            BannerAsset asset = new BannerAsset(normalizedType, file.getBytes(), originalName);
            return bannerAssetRepository.save(asset);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read uploaded banner file: " + ex.getMessage(), ex);
        }
    }

    public List<BannerAsset> listAll() {
        return bannerAssetRepository.findAll();
    }

    @Transactional
    public void deleteById(Long id) {
        bannerAssetRepository.deleteById(id);
    }
}
