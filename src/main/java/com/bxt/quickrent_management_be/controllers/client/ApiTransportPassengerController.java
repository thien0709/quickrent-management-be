package com.bxt.quickrent_management_be.controllers.client;


import com.bxt.quickrent_management_be.dto.reponse.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.services.TransportPassengerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiTransportPassengerController {

    @Autowired
    private TransportPassengerService transportPassengerService;

    @PostMapping("/transport-passengers")
    public ResponseEntity<?> createTransportPassenger(@ModelAttribute TransportPassengerRequest transportPassenger) {
        TransportPassengerResponse createdTransportPassenger = transportPassengerService.createTransportPassenger(transportPassenger);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransportPassenger);
    }

    @PostMapping("/transport-passengers/{id}")
    public ResponseEntity<?> updateTransportPassenger(@PathVariable Long id, @ModelAttribute TransportPassengerRequest transportPassenger) {
        TransportPassengerResponse updatedTransportPassenger = transportPassengerService.updateTransportPassenger(id, transportPassenger);
        return ResponseEntity.ok(updatedTransportPassenger);
    }
    @PatchMapping("/transport-passengers/{id}/status")
    public ResponseEntity<?> updateTransportPassengerStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        TransportServiceResponse updated = transportPassengerService.updateTransportPassengerStatus(id, status);
        return ResponseEntity.ok(updated);
    }
    @GetMapping("/transport-passengers/{id}")
    public ResponseEntity<TransportPassengerResponse> getTransportPassengerById(@PathVariable Long id) {
        TransportPassengerResponse transportPassenger = transportPassengerService.getTransportPassengerById(id);
        return ResponseEntity.ok(transportPassenger);
    }
    @DeleteMapping("/transport-passengers/{id}")
    public ResponseEntity<?> deleteTransportPassenger(@PathVariable Long id) {
        transportPassengerService.deleteTransportPassenger(id);
        return ResponseEntity.ok(Map.of("message", "Xóa TransportPassenger thành công"));
    }
}
