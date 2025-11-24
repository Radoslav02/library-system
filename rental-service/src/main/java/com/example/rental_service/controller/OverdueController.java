package com.example.rental_service.controller;

import com.example.rental_service.service.OverdueWorker;
import com.example.rental_service.dto.SendOverdueRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/email")
@RequiredArgsConstructor
public class OverdueController {

    private final OverdueWorker overdueWorker;

    @PostMapping("/run-overdue")
    public ResponseEntity<?> runOverdueNow() {
        OverdueWorker.OverdueResult result = overdueWorker.processOverdue();
        return ResponseEntity.ok(result);
    }

    @PostMapping("/send-overdue")
    public ResponseEntity<?> sendSingle(@Valid @RequestBody SendOverdueRequest request) {
        OverdueWorker.SendStatus status = overdueWorker.sendSingleOverdue(request.getRentalId(), request.getEmail());
        return switch (status) {
            case OK -> ResponseEntity.ok("Email sent");
            case EMAIL_DISABLED -> ResponseEntity.status(503).body("Email sending is disabled");
            case NOT_FOUND -> ResponseEntity.status(404).body("Rental not found");
            case FAILED -> ResponseEntity.status(502).body("Email provider failed");
        };
    }
}
