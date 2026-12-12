package com.medcore.hms.billing;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Invoice create(@Valid @RequestBody InvoiceRequest request) {
        return billingService.create(request);
    }

    @GetMapping
    public List<Invoice> getByPatient(
            @RequestParam Long hospitalId,
            @RequestParam Long patientId) {
        return billingService.getByPatient(hospitalId, patientId);
    }

    @GetMapping("/{id}")
    public Invoice getById(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        return billingService.getById(id, hospitalId);
    }

    @PatchMapping("/{id}/pay")
    public Invoice markAsPaid(
            @PathVariable Long id,
            @RequestParam Long hospitalId) {
        return billingService.markAsPaid(id, hospitalId);
    }
}
