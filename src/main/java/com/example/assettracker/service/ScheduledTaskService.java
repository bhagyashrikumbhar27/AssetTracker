package com.example.assettracker.service;

import com.example.assettracker.model.AssetRequest;
import com.example.assettracker.model.RequestStatus;
import com.example.assettracker.repository.AssetRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ScheduledTaskService {

    @Autowired
    private AssetRequestRepository assetRequestRepository;

    @Autowired
    private EmailService emailService;

    // Run every day at 9 AM
    @Scheduled(cron = "0 0 9 * * ?")
    public void sendReturnReminders() {
        LocalDate today = LocalDate.now();
        LocalDate sevenDaysFromNow = today.plusDays(7);

        List<AssetRequest> dueRequests = assetRequestRepository.findByStatusAndExpectedReturnDateBetween(
                RequestStatus.ALLOCATED, today, sevenDaysFromNow);

        for (AssetRequest request : dueRequests) {
            emailService.sendSimpleMessage(
                    request.getRequester().getEmail(),
                    "Asset Return Reminder",
                    "This is a reminder that the asset '" + request.getAsset().getName() +
                            "' is due for return on " + request.getExpectedReturnDate() + "."
            );
        }
    }
}
