package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.services.TransportPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiTransportPackageController {
    @Autowired
    private TransportPackageService transportPackageService;

    @GetMapping("/transport-packages")
    public ResponseEntity<?> getAllTransportPackages() {
        List<TransportPackageResponse> transportPackages = transportPackageService.getAllTransportPackages();
        return ResponseEntity.ok(transportPackages);
    }

    @GetMapping("/transport-packages/{id}")
    public ResponseEntity<TransportPackageResponse> getTransportPackageById(Long id) {
        TransportPackageResponse transportPackage = transportPackageService.getTransportPackageById(id);
        return ResponseEntity.ok(transportPackage);
    }

    @PostMapping("/transport-packages")
    public ResponseEntity<TransportPackageResponse> createTransportPackage(TransportPackageRequest transportPackageRequest) {
        TransportPackageResponse createdTransportPackage = transportPackageService.createTransportPackage(transportPackageRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransportPackage);
    }

    @PatchMapping("/transport-packages/{id}")
    public ResponseEntity<TransportPackageResponse> updateTransportPackage(@PathVariable Long id, TransportPackageRequest transportPackageRequest) {
        TransportPackageResponse updatedTransportPackage = transportPackageService.updateTransportPackage(id, transportPackageRequest);
        return ResponseEntity.ok(updatedTransportPackage);
    }

    @PatchMapping("/transport-packages/{id}/status")
    public ResponseEntity<?> updateTransportPackageStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        TransportServiceResponse updated = transportPackageService.updateTransportPackageStatus(id, status);
        return ResponseEntity.ok(updated);
    }
    @DeleteMapping("/transport-packages/{id}")
    public ResponseEntity<?> deleteTransportPackage(@PathVariable Long id) {
        transportPackageService.deleteTransportPackage(id);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportPackage thành công"));
    }

}
