package com.practice.bioservice.service;

import com.practice.bioservice.model.Bio;
import org.springframework.lang.NonNull;

import java.util.Optional;

public interface BioService {
    Bio createOrUpdateBio(@NonNull String userId, @NonNull String content);
    Optional<Bio> getBioByUserId(@NonNull String userId);
}
