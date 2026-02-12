package com.practice.bioservice.controller;

import com.practice.bioservice.model.Bio;
import com.practice.bioservice.repository.BioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/bios")
public class BioController {
    private final BioRepository bioRepository;

    public BioController(BioRepository bioRepository) {
        this.bioRepository = bioRepository;
    }

    @PostMapping
    public ResponseEntity<Bio> createOrUpdateBio(@RequestBody Bio bio) {
        if (bio.getCreatedAt() == null) bio.setCreatedAt(Instant.now());
        bio.setUpdatedAt(Instant.now());
        Bio saved = bioRepository.save(bio);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Bio> getByUserId(@PathVariable String userId) {
        return bioRepository.findByUserId(userId).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
