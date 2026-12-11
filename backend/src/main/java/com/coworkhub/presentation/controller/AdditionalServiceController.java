package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.AdditionalServiceService;
import com.coworkhub.presentation.dto.catalog.AdditionalServiceRequest;
import com.coworkhub.presentation.dto.catalog.AdditionalServiceResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicios-adicionales")
public class AdditionalServiceController {

    private final AdditionalServiceService serviceService;

    public AdditionalServiceController(AdditionalServiceService serviceService) {
        this.serviceService = serviceService;
    }

    @GetMapping
    public List<AdditionalServiceResponse> findAll() {
        return serviceService.findAll();
    }

    @GetMapping("/{id}")
    public AdditionalServiceResponse findById(@PathVariable Long id) {
        return serviceService.findById(id);
    }

    @PostMapping
    public ResponseEntity<AdditionalServiceResponse> create(@Valid @RequestBody AdditionalServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceService.create(request));
    }

    @PutMapping("/{id}")
    public AdditionalServiceResponse update(@PathVariable Long id,
                                            @Valid @RequestBody AdditionalServiceRequest request) {
        return serviceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        serviceService.delete(id);
        return ResponseEntity.ok().build();
    }
}