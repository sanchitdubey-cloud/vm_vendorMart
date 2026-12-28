package com.vendormart.service;

import com.vendormart.model.BannerAsset;
import com.vendormart.repository.BannerAssetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class BannerStorageService {

    private final BannerAssetRepository bannerAssetRepository;
    private final FileUploadValidator fileUploadValidator;

    public BannerStorageService(BannerAssetRepository bannerAssetRepository,
                                FileUploadValidator fileUploadValidator) {
        this.bannerAssetRepository = bannerAssetRepository;
        this.fileUploadValidator = fileUploadValidator;
    }

    @Transactional
    public BannerAsset storeBanner(MultipartFile file) {
        FileUploadValidator.ValidatedUpload validated = fileUploadValidator.validateImage(file);
        BannerAsset asset = new BannerAsset(
                validated.contentType(),
                validated.data(),
                validated.safeFilename()
        );
        return bannerAssetRepository.save(asset);
    }

    public List<BannerAsset> listAll() {
        return bannerAssetRepository.findAll();
    }

    @Transactional
    public void deleteById(Long id) {
        bannerAssetRepository.deleteById(id);
    }
}
