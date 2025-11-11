package com.example.partner.web;

import com.example.partner.dto.CreateRunbookRequest;
import com.example.partner.dto.CreateServiceRequest;
import com.example.partner.service.KnowledgeClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/partner")
@RequiredArgsConstructor
public class PartnerController {

    private final KnowledgeClient kc;

    @PostMapping("/create-service")
    public ResponseEntity<?> createService(@Valid @RequestBody CreateServiceRequest req) {
        var resp = kc.createService(req);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/create-runbook")
    public ResponseEntity<?> createRunbook(@Valid @RequestBody CreateRunbookRequest req) {
        var resp = kc.createRunbook(req);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/services")
    public ResponseEntity<?> services() {
        var resp = kc.listServices();
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/service/{id}")
    public ResponseEntity<?> deleteService(@PathVariable("id") Long id) {
        kc.deleteService(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/runbook/{id}")
    public ResponseEntity<?> deleteRunbook(@PathVariable("id") Long id) {
        kc.deleteRunbook(id);
        return ResponseEntity.noContent().build();
    }
}
