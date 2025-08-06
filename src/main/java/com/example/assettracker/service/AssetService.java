package com.example.assettracker.service;

import com.example.assettracker.model.Asset;
import com.example.assettracker.repository.AssetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssetService {

    @Autowired
    private AssetRepository assetRepository;

    public List<Asset> getAllAssets() {
        return assetRepository.findAll();
    }

    public Asset createAsset(Asset asset) {
        // Add any validation logic here
        return assetRepository.save(asset);
    }
}
