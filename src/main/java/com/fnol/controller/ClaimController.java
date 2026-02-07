package com.fnol.controller;

import com.fnol.model.ClaimResult;
import com.fnol.service.ClaimRouter;
import com.fnol.service.FnolExtractor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    // Inject our services
    private final FnolExtractor extractor;
    private final ClaimRouter router;

    public ClaimController(FnolExtractor extractor, ClaimRouter router) {
        this.extractor = extractor;
        this.router = router;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadClaim(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please upload a file!");
        }

        try {
            // 1. EXTRACT DATA (The Eyes)
            ClaimResult result = extractor.extractData(file);

            // 2. ROUTE CLAIM (The Brain)
            router.route(result);

            // 3. RETURN JSON (The Mouth)
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error processing claim: " + e.getMessage());
        }
    }
}