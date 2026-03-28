package com.foodlink.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Random;

@Service
public class AiSimulationService {

    private final Random random = new Random();

    /**
     * Simulates AI analysis of the food image and description.
     */
    public AiAnalysisResult analyzeFood(String foodName, String originalQuantity) {
        // Dummy logic to generate a freshness score between 40 and 100
        int freshnessScore = 40 + random.nextInt(61);
        
        // Dummy logic to calculate expiry time - between 2 and 48 hours from now
        int hoursToExpiry = 2 + random.nextInt(47);
        LocalDateTime expiryTime = LocalDateTime.now().plusHours(hoursToExpiry);
        
        // Return original quantity or simulated unit size
        String estimatedQuantity = originalQuantity != null && !originalQuantity.isEmpty() 
            ? originalQuantity 
            : (10 + random.nextInt(90)) + " portions";

        return new AiAnalysisResult(estimatedQuantity, freshnessScore, expiryTime);
    }

    public static class AiAnalysisResult {
        private String estimatedQuantity;
        private int freshnessScore;
        private LocalDateTime expiryTime;

        public AiAnalysisResult(String estimatedQuantity, int freshnessScore, LocalDateTime expiryTime) {
            this.estimatedQuantity = estimatedQuantity;
            this.freshnessScore = freshnessScore;
            this.expiryTime = expiryTime;
        }

        public String getEstimatedQuantity() { return estimatedQuantity; }
        public int getFreshnessScore() { return freshnessScore; }
        public LocalDateTime getExpiryTime() { return expiryTime; }
    }
}
