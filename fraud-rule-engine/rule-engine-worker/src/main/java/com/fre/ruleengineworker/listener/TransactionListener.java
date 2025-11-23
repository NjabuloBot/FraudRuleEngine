package com.fre.ruleengineworker.listener;

import com.fre.FraudCheckResult;
import com.fre.Transaction;
import com.fre.ruleengineworker.domain.Rule;
import com.fre.ruleengineworker.repository.FraudCheckResultRepository;
import com.fre.ruleengineworker.repository.RuleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class TransactionListener {

    private final RuleRepository ruleRepository;
    private final FraudCheckResultRepository resultRepository;
    private final ObjectMapper objectMapper;
    private final SpelExpressionParser expressionParser = new SpelExpressionParser();

    public TransactionListener(RuleRepository ruleRepository, FraudCheckResultRepository resultRepository, ObjectMapper objectMapper) {
        this.ruleRepository = ruleRepository;
        this.resultRepository = resultRepository;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleMessage(Map<String, Object> message) {
        Transaction transaction = objectMapper.convertValue(message.get("transaction"), Transaction.class);
        String checkId = (String) message.get("checkId");

        List<Rule> rules = ruleRepository.findByIsEnabledTrue();
        int totalFraudScore = 0;
        List<FraudCheckResult.TriggeredRule> triggeredRules = new ArrayList<>();

        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setVariable("transaction", transaction);

        // Register static methods for use in SpEL
        try {
            context.registerFunction("parse", Instant.class.getDeclaredMethod("parse", CharSequence.class));
            context.registerFunction("of", ZoneId.class.getDeclaredMethod("of", String.class));
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("Could not register SpEL functions", e);
        }

        for (Rule rule : rules) {
            try {
                boolean isTriggered = Boolean.TRUE.equals(expressionParser.parseExpression(rule.getCondition()).getValue(context, Boolean.class));
                if (isTriggered) {
                    totalFraudScore += rule.getScore();

                    FraudCheckResult.TriggeredRule triggeredRule = new FraudCheckResult.TriggeredRule();
                    triggeredRule.setRuleId(rule.getRuleId());
                    triggeredRule.setScore(rule.getScore());
                    triggeredRules.add(triggeredRule);
                }
            } catch (Exception e) {
                System.err.println("Could not evaluate rule " + rule.getRuleId() + ": " + e.getMessage());
            }
        }

        // Create and save the fraud check result
        FraudCheckResult result = new FraudCheckResult();
        result.setCheckId(checkId);
        result.setTransactionId(transaction.getTransactionId());
        result.setStatus("COMPLETED");
        result.setReceivedAt(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        result.setFraudScore(totalFraudScore);
        result.setTriggeredRules(triggeredRules);
        result.setOriginalTransaction(transaction);

        // Determine final decision based on fraud score
        if (totalFraudScore >= 100) {
            result.setFinalDecision("REJECT");
        } else if (totalFraudScore >= 50) {
            result.setFinalDecision("REVIEW");
        } else {
            result.setFinalDecision("APPROVE");
        }

        // Save the result to the database
        resultRepository.save(result);
    }
}
