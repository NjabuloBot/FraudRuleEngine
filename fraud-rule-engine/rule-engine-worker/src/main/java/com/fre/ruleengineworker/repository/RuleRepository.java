package com.fre.ruleengineworker.repository;

import com.fre.ruleengineworker.domain.Rule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RuleRepository extends JpaRepository<Rule,String> {
    List<Rule> findByIsEnabledTrue();
}
