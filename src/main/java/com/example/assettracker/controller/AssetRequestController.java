package com.example.assettracker.controller;

import com.example.assettracker.model.AssetRequest;
import com.example.assettracker.service.AssetRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class AssetRequestController {

    @Autowired
    private AssetRequestService assetRequestService;

    @PostMapping
    public ResponseEntity<AssetRequest> createAssetRequest(@RequestBody AssetRequest request, Principal principal) {
        AssetRequest createdRequest = assetRequestService.createRequest(request, principal.getName());
        return ResponseEntity.ok(createdRequest);
    }

    @GetMapping
    public ResponseEntity<List<AssetRequest>> getMyRequests(Principal principal) {
        List<AssetRequest> requests = assetRequestService.getRequestsByUsername(principal.getName());
        return ResponseEntity.ok(requests);
    }
}
