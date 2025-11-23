package com.fre;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document(collection = "results")
public class FraudCheckResult {
    @Id 
    private String id;
    private String checkId;
    private String transactionId;
    private String status;
    private String receivedAt;
    private String finalDecision;
    private int fraudScore;
    private List<TriggeredRule> triggeredRules;
    private Transaction originalTransaction;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCheckId() { return checkId; }
    public void setCheckId(String checkId) { this.checkId = checkId; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReceivedAt() { return receivedAt; }
    public void setReceivedAt(String receivedAt) { this.receivedAt = receivedAt; }

    public String getFinalDecision() { return finalDecision; }
    public void setFinalDecision(String finalDecision) { this.finalDecision = finalDecision; }

    public int getFraudScore() { return fraudScore; }
    public void setFraudScore(int fraudScore) { this.fraudScore = fraudScore; }

    public List<TriggeredRule> getTriggeredRules() { return triggeredRules; }
    public void setTriggeredRules(List<TriggeredRule> triggeredRules) { this.triggeredRules = triggeredRules; }

    public Transaction getOriginalTransaction() { return originalTransaction; }
    public void setOriginalTransaction(Transaction originalTransaction) { this.originalTransaction = originalTransaction; }

    public static class TriggeredRule {
        private String ruleId;
        private int score;

        public String getRuleId() { return ruleId; }
        public void setRuleId(String ruleId) { this.ruleId = ruleId; }

        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }
    }
}
