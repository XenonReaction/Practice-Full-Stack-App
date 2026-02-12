package com.practice.bioservice.repository;

import com.practice.bioservice.model.Bio;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface BioRepository extends MongoRepository<Bio, String> {
    Optional<Bio> findByUserId(String userId);
}
