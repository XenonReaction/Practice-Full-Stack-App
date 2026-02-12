package com.practice.bioservice.service;

import com.practice.bioservice.model.Bio;
import com.practice.bioservice.repository.BioRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class BioServiceImpl implements BioService {
    private final BioRepository bioRepository;

    public BioServiceImpl(BioRepository bioRepository) {
        this.bioRepository = bioRepository;
    }

    @Override
    public Bio createOrUpdateBio(@NonNull String userId, @NonNull String content) {
        Optional<Bio> existingBio = bioRepository.findByUserId(userId);

        Bio bio;
        if (existingBio.isPresent()) {
            bio = existingBio.get();
            bio.setContent(content);
            bio.setUpdatedAt(Instant.now());
        } else {
            bio = new Bio();
            bio.setUserId(userId);
            bio.setContent(content);
            bio.setCreatedAt(Instant.now());
            bio.setUpdatedAt(Instant.now());
        }

        return bioRepository.save(bio);
    }

    @Override
    public Optional<Bio> getBioByUserId(@NonNull String userId) {
        return bioRepository.findByUserId(userId);
    }
}
