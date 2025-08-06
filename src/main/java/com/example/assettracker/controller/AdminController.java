package com.example.assettracker.controller;

import com.example.assettracker.service.AssetRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AssetRequestService assetRequestService;

    @PostMapping("/requests/{id}/approve")
    public ResponseEntity<Void> approveRequest(@PathVariable Long id, Principal principal) {
        assetRequestService.approveRequest(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/requests/{id}/reject")
    public ResponseEntity<Void> rejectRequest(@PathVariable Long id, @RequestBody(required = false) String remarks, Principal principal) {
        assetRequestService.rejectRequest(id, remarks, principal.getName());
        return ResponseEntity.ok().build();
    }
}
