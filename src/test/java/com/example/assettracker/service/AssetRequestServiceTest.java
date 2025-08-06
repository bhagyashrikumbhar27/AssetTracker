package com.example.assettracker.service;

import com.example.assettracker.model.AssetRequest;
import com.example.assettracker.model.User;
import com.example.assettracker.model.Role;
import com.example.assettracker.repository.AssetRequestRepository;
import com.example.assettracker.repository.UserRepository;
import com.example.assettracker.repository.AssetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AssetRequestServiceTest {

    @Mock
    private AssetRequestRepository assetRequestRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AssetRequestService assetRequestService;

    private User employee;

    @BeforeEach
    void setUp() {
        employee = new User();
        employee.setId(1L);
        employee.setUsername("employee");
        employee.setRole(Role.EMPLOYEE);
    }

    @Test
    void testCreateRequest() {
        AssetRequest request = new AssetRequest();
        when(userRepository.findByUsername("employee")).thenReturn(Optional.of(employee));
        when(assetRequestRepository.save(any(AssetRequest.class))).thenReturn(request);

        AssetRequest result = assetRequestService.createRequest(request, "employee");

        assertNotNull(result);
        verify(assetRequestRepository, times(1)).save(request);
        verify(emailService, times(1)).sendSimpleMessage(anyString(), anyString(), anyString());
        verify(auditService, times(1)).logAction(anyString(), any(User.class), anyString());
    }
}
