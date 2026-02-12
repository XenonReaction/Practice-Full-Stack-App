package com.practice.bioservice.controller;

import com.practice.bioservice.dto.CreateBioRequest;
import com.practice.bioservice.model.Bio;
import com.practice.bioservice.service.BioService;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bios")
public class BioController {
    private final BioService bioService;

    public BioController(BioService bioService) {
        this.bioService = bioService;
    }

    @PostMapping
    public ResponseEntity<Bio> createOrUpdateBio(@RequestBody CreateBioRequest request) {
        String userId = request.getUserId();
        String content = request.getContent();

        if (userId == null || content == null) {
            return ResponseEntity.badRequest().build();
        }

        Bio bio = bioService.createOrUpdateBio(userId, content);
        return ResponseEntity.ok(bio);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Bio> getByUserId(@PathVariable @NonNull String userId) {
        return bioService.getBioByUserId(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
