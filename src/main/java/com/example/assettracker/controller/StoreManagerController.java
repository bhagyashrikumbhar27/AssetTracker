package com.example.assettracker.controller;

import com.example.assettracker.service.AssetRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/store")
public class StoreManagerController {

    @Autowired
    private AssetRequestService assetRequestService;

    @PostMapping("/requests/{id}/allocate/{assetId}")
    public ResponseEntity<Void> allocateAsset(@PathVariable Long id, @PathVariable Long assetId, Principal principal) {
        assetRequestService.allocateAsset(id, assetId, principal.getName());
        return ResponseEntity.ok().build();
    }
}
