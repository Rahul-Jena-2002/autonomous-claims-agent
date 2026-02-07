package com.fnol.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClaimResult {

    // 1. Stores raw data like "Policy Number", "Date", etc.
    // Using a Map allows us to be flexible with field names.
    private Map<String, String> extractedFields = new HashMap<>();

    // 2. Stores a list of any required fields we couldn't find.
    private List<String> missingFields = new ArrayList<>();

    // 3. The final decision (e.g., "FAST_TRACK", "MANUAL_REVIEW").
    private String recommendedRoute;

    // 4. A human-readable explanation of why we made that decision.
    private String reasoning;

    // --- Getters and Setters (Required for Spring to create JSON) ---

    public Map<String, String> getExtractedFields() {
        return extractedFields;
    }

    public void setExtractedFields(Map<String, String> extractedFields) {
        this.extractedFields = extractedFields;
    }

    public List<String> getMissingFields() {
        return missingFields;
    }

    public void setMissingFields(List<String> missingFields) {
        this.missingFields = missingFields;
    }

    public String getRecommendedRoute() {
        return recommendedRoute;
    }

    public void setRecommendedRoute(String recommendedRoute) {
        this.recommendedRoute = recommendedRoute;
    }

    public String getReasoning() {
        return reasoning;
    }

    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }

    // A helper method to make adding fields easier later
    public void addField(String key, String value) {
        this.extractedFields.put(key, value);
    }
}