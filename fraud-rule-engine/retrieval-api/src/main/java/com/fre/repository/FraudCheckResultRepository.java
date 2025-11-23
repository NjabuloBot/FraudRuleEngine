package com.fre.repository;

import com.fre.FraudCheckResult;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface FraudCheckResultRepository extends MongoRepository<FraudCheckResult, String> {
    Optional<FraudCheckResult> findByCheckId(String checkId);
}
