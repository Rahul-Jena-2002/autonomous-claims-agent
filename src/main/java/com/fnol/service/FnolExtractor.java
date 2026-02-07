package com.fnol.service;

import com.fnol.model.ClaimResult;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FnolExtractor {

    public ClaimResult extractData(MultipartFile file) throws IOException {
        ClaimResult result = new ClaimResult();

        // 1. Convert MultipartFile to a temporary File
        Path tempDir = Files.createTempDirectory("fnol_temp");
        File tempFile = tempDir.resolve(file.getOriginalFilename()).toFile();
        file.transferTo(tempFile);

        try (PDDocument document = PDDocument.load(tempFile)) {
            // 2. Extract Text
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            // DEBUG: Print the raw text to console so you can see what PDFBox sees
            System.out.println("--- DEBUG RAW TEXT ---");
            System.out.println(text);
            System.out.println("----------------------");

            // 3. Parse the text
            parseText(text, result);

        } finally {
            // Clean up: delete the temp file
            tempFile.delete();
        }

        return result;
    }

    private void parseText(String text, ClaimResult result) {
        String[] lines = text.split("\\r?\\n");

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String cleanLine = line.trim();
            if (cleanLine.isEmpty()) continue;

            String lowerLine = cleanLine.toLowerCase();

            // 1. Policy Number
            if (lowerLine.contains("policy number") || lowerLine.contains("policy #")) {
                result.addField("policyNumber", extractValue(cleanLine, "policy number"));
            }
            // 2. Incident Date
            else if (lowerLine.contains("date of loss") || lowerLine.contains("incident date")) {
                result.addField("incidentDate", extractValue(cleanLine, "date of loss"));
            }
            // 3. Claim Type
            else if (lowerLine.contains("claim type") || lowerLine.contains("type of loss")) {
                result.addField("claimType", extractValue(cleanLine, "claim type"));
            }
            // 4. Description (CLEANER FIX)
            else if (lowerLine.startsWith("description") || lowerLine.startsWith("descrip")) {
                // Determine the keyword to cut by
                String keyword = "description";
                if (!lowerLine.contains("description")) {
                    keyword = "descrip"; // Fallback for "Descrip on"
                }

                String val = extractValue(cleanLine, keyword);

                // Clean up artifacts (e.g. if we cut by "descrip", "tion" or " on" might remain)
                if (val.toLowerCase().startsWith("tion")) val = val.substring(4).trim();
                if (val.toLowerCase().startsWith("on")) val = val.substring(2).trim();
                if (val.startsWith(":")) val = val.substring(1).trim();

                // Multi-line grab (same as before)
                if (i + 1 < lines.length && !lines[i+1].contains(":")) {
                    val += " " + lines[i+1].trim();
                }
                result.addField("description", val);
            }
            // 5. Estimated Damage
            else if (lowerLine.contains("estimate amount") || lowerLine.contains("amount")) {
                result.addField("estimatedDamage", extractValue(cleanLine, "amount"));
            }
        }
    }

    // Helper to safely extract value after a keyword
    private String extractValue(String line, String keyword) {
        // Find index ignoring case
        int index = line.toLowerCase().indexOf(keyword.toLowerCase());

        if (index != -1) {
            // Get everything AFTER the keyword
            String raw = line.substring(index + keyword.length());

            // Remove colons and trim whitespace
            // Example: " : $1,500.00 " -> "$1,500.00"
            return raw.replace(":", "").trim();
        }
        return "";
    }
}