package com.example.assettracker.service;

import com.example.assettracker.model.*;
import com.example.assettracker.repository.AssetRepository;
import com.example.assettracker.repository.AssetRequestRepository;
import com.example.assettracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;


@Service
public class AssetRequestService {

    @Autowired
    private AssetRequestRepository assetRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AuditService auditService;

    public AssetRequest createRequest(AssetRequest request, String username) {
        User requester = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        request.setRequester(requester);
        request.setRequestDate(LocalDate.now());
        request.setStatus(RequestStatus.PENDING);
        AssetRequest savedRequest = assetRequestRepository.save(request);

        emailService.sendSimpleMessage("admin@example.com", "New Asset Request Submitted",
                "A new asset request with ID " + savedRequest.getId() + " has been submitted by " + username + ".");

        auditService.logAction("CREATE_REQUEST", requester, "User " + username + " created request " + savedRequest.getId());

        return savedRequest;
    }

    public List<AssetRequest> getRequestsByUsername(String username) {
        return assetRequestRepository.findByRequesterUsername(username);
    }

    public AssetRequest approveRequest(Long requestId, String username) {
        User admin = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        AssetRequest request = assetRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        request.setStatus(RequestStatus.APPROVED);
        request.setApprovalDate(LocalDate.now());
        AssetRequest savedRequest = assetRequestRepository.save(request);

        emailService.sendSimpleMessage(savedRequest.getRequester().getEmail(), "Your Asset Request has been Approved",
                "Your asset request with ID " + savedRequest.getId() + " has been approved.");

        auditService.logAction("APPROVE_REQUEST", admin, "Admin " + username + " approved request " + savedRequest.getId());

        return savedRequest;
    }

    public AssetRequest rejectRequest(Long requestId, String remarks, String username) {
        User admin = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        AssetRequest request = assetRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        request.setStatus(RequestStatus.REJECTED);
        request.setRemarks(remarks);
        AssetRequest savedRequest = assetRequestRepository.save(request);

        emailService.sendSimpleMessage(savedRequest.getRequester().getEmail(), "Your Asset Request has been Rejected",
                "Your asset request with ID " + savedRequest.getId() + " has been rejected. Reason: " + remarks);

        auditService.logAction("REJECTE_REQUEST", admin, "Admin " + username + " rejected request " + savedRequest.getId());

        return savedRequest;
    }

    public AssetRequest allocateAsset(Long requestId, Long assetId, String username) {
        User storeManager = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        AssetRequest request = assetRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new RuntimeException("Request is not approved");
        }

        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        if (asset.getStatus() != AssetStatus.AVAILABLE) {
            throw new RuntimeException("Asset is not available");
        }

        request.setAsset(asset);
        request.setStatus(RequestStatus.ALLOCATED);
        request.setAllocationDate(LocalDate.now());
        request.setExpectedReturnDate(LocalDate.now().plusDays(30));

        asset.setStatus(AssetStatus.ALLOCATED);
        assetRepository.save(asset);

        AssetRequest savedRequest = assetRequestRepository.save(request);

        emailService.sendSimpleMessage(savedRequest.getRequester().getEmail(), "Your Asset has been Allocated",
                "The asset '" + asset.getName() + "' has been allocated to you for your request with ID " + savedRequest.getId() + ".");

        auditService.logAction("ALLOCATE_ASSET", storeManager, "Manager " + username + " allocated asset " + assetId + " to request " + savedRequest.getId());

        return savedRequest;
    }
}
