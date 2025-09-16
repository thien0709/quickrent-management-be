package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.configs.AppConstants;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/transport-services") // Gom chung mapping cho gọn
public class ApiTransportServiceController {
    @Autowired
    private TransportServiceService transportServiceService;

    @GetMapping("/{id}")
    public ResponseEntity<TransportServiceResponse> getTransportServiceById(@PathVariable Long id) {
        TransportServiceResponse transportService = transportServiceService.getTransportServiceById(id);
        return ResponseEntity.ok(transportService);
    }

    @GetMapping
    public ResponseEntity<?> getAllTransportServices() {
        return ResponseEntity.ok(transportServiceService.getAllTransportServices());
    }

    @PostMapping
    public ResponseEntity<TransportServiceResponse> createTransportService(@RequestBody TransportServiceRequest transportService) {
        TransportServiceResponse created = transportServiceService.createTransportService(transportService);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @PostMapping("/{id}/status")
    public ResponseEntity<TransportServiceResponse> updateTransportServiceStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        TransportStatus statusEnum = TransportStatus.valueOf(status.toUpperCase());
        TransportServiceResponse updated = transportServiceService.updateTransportServiceStatus(id, statusEnum);

        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransportServiceResponse> updateTransportService(
            @PathVariable Long id,
            @RequestBody TransportServiceRequest transportService) {
        TransportServiceResponse updated = transportServiceService.updateTransportService(id, transportService);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransportService(@PathVariable Long id) {
        transportServiceService.deleteTransportService(id);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportService thành công"));
    }


    @GetMapping("/driver")
    public ResponseEntity<Page<TransportServiceResponse>> getServicesByDriver(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        Page<TransportServiceResponse> result = transportServiceService.getServicesByDriver(
                principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/participant")
    public ResponseEntity<Page<TransportServiceResponse>> getServicesByParticipant(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        Page<TransportServiceResponse> result = transportServiceService.getServicesByParticipant(
                principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/sender")
    public ResponseEntity<Page<TransportServiceResponse>> getServicesBySender(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        Page<TransportServiceResponse> result = transportServiceService.getServicesBySender(
                principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/receiver")
    public ResponseEntity<Page<TransportServiceResponse>> getServicesByReceiver(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        Page<TransportServiceResponse> result = transportServiceService.getServicesByReceiver(
                principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/passenger")
    public ResponseEntity<Page<TransportServiceResponse>> getServicesAsPassenger(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page) {
        Page<TransportServiceResponse> result = transportServiceService.getServicesAsPassenger(
                principal.userId(), page, AppConstants.DEFAULT_PAGE_SIZE
        );
        return ResponseEntity.ok(result);
    }
}