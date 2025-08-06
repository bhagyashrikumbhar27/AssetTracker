package com.example.assettracker.repository;

import com.example.assettracker.model.AssetRequest;
import com.example.assettracker.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AssetRequestRepository extends JpaRepository<AssetRequest, Long> {
    List<AssetRequest> findByRequesterUsername(String username);
    List<AssetRequest> findByStatusAndExpectedReturnDateBetween(RequestStatus status, LocalDate start, LocalDate end);
}
