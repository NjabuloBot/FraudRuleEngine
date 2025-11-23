package com.fre.ruleengineworker.repository;

import com.fre.FraudCheckResult;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FraudCheckResultRepository extends MongoRepository<FraudCheckResult,String> {
}
