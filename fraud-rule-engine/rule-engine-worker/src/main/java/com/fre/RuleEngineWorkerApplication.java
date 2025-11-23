package com.fre;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {"com.fre", "com.fre.ruleengineworker"})
@EntityScan(basePackages = {"com.fre", "com.fre.ruleengineworker.domain"})
@EnableJpaRepositories(basePackages = "com.fre.ruleengineworker.repository")
@EnableMongoRepositories(basePackages = "com.fre.ruleengineworker.repository")
public class RuleEngineWorkerApplication {

    public static void main(String[] args) {
        SpringApplication.run(RuleEngineWorkerApplication.class, args);
    }

}
