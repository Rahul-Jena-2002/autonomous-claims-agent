package com.fnol.service;

import com.fnol.model.ClaimResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ClaimRouter {

    public void route(ClaimResult result) {
        Map<String, String> fields = result.getExtractedFields();
        List<String> missing = result.getMissingFields();

        // 1. CHECK FOR MISSING FIELDS (Rule: Manual Review)
        checkMandatory(fields, missing, "policyNumber");
        checkMandatory(fields, missing, "incidentDate");
        checkMandatory(fields, missing, "description");
        checkMandatory(fields, missing, "estimatedDamage");
        checkMandatory(fields, missing, "claimType");

        // If anything is missing, we stop here and flag for manual review.
        if (!missing.isEmpty()) {
            result.setRecommendedRoute("MANUAL_REVIEW");
            result.setReasoning("Missing mandatory fields: " + missing);
            return;
        }

        // 2. PARSE DATA FOR LOGIC
        String description = fields.get("description").toLowerCase();
        String type = fields.getOrDefault("claimType", "").toLowerCase();
        double damage = parseDamage(fields.get("estimatedDamage"));

        // 3. APPLY ROUTING RULES (Order is important!)

        // Rule: Fraud Keywords -> Investigation Flag [cite: 99]
        if (description.contains("fraud") || description.contains("staged") || description.contains("inconsistent")) {
            result.setRecommendedRoute("INVESTIGATION_FLAG");
            result.setReasoning("Description contains suspicious keywords.");
        }
        // Rule: Injury -> Specialist Queue [cite: 100]
        else if (type.contains("injury")) {
            result.setRecommendedRoute("SPECIALIST_QUEUE");
            result.setReasoning("Claim involves personal injury.");
        }
        // Rule: Damage < 25,000 -> Fast-track [cite: 97]
        else if (damage < 25000) {
            result.setRecommendedRoute("FAST_TRACK");
            result.setReasoning("Estimated damage ($" + damage + ") is under the $25,000 threshold.");
        }
        // Default: Manual Review
        else {
            result.setRecommendedRoute("MANUAL_REVIEW");
            result.setReasoning("High value claim or standard review required.");
        }
    }

    // --- HELPER METHODS ---

    private void checkMandatory(Map<String, String> fields, List<String> missing, String key) {
        if (!fields.containsKey(key) || fields.get(key).trim().isEmpty()) {
            missing.add(key);
        }
    }

    private double parseDamage(String damageStr) {
        try {
            // Remove "$" and "," so we can parse " $12,500.00 "
            String clean = damageStr.replaceAll("[^\\d.]", "");
            return Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            return 0.0; // Default to 0 if we can't read the number
        }
    }
}