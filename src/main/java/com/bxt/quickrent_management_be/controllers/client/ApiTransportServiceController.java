package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiTransportServiceController {
    @Autowired
    private TransportServiceService transportServiceService;

    @GetMapping("/transport-services/{id}")
    public ResponseEntity<?> getTransportServiceById(@PathVariable Long id) {
        TransportServiceResponse transportService = transportServiceService.getTransportServiceById(id);
        return ResponseEntity.ok(transportService);
    }

    @GetMapping("/transport-services")
    public ResponseEntity<?> getAllTransportServices() {
        return ResponseEntity.ok(transportServiceService.getAllTransportServices());
    }

    @PostMapping("/transport-services")
    public ResponseEntity<?> createTransportService(@ModelAttribute TransportServiceRequest transportService) {
        TransportServiceResponse created = transportServiceService.createTransportService(transportService);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @PostMapping("/transport-services/{id}/status")
    public ResponseEntity<TransportServiceResponse> updateTransportServiceStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        TransportServiceResponse updated = transportServiceService.updateTransportServiceStatus(id, status);
        return ResponseEntity.ok(updated);
    }
    @PatchMapping("/transport-services/{id}")
    public ResponseEntity<TransportServiceResponse> updateTransportService(
            @PathVariable Long id,
            @ModelAttribute TransportServiceRequest transportService) {
        TransportServiceResponse updated = transportServiceService.updateTransportService(id, transportService);
        return ResponseEntity.ok(updated);
    }
    @DeleteMapping("/transport-services/{id}")
    public ResponseEntity<?> deleteTransportService(@PathVariable Long id) {
        transportServiceService.deleteTransportService(id);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportService thành công"));
    }


}
