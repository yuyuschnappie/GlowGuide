package com.gg.glowguide.glowguide.rest;

import com.gg.glowguide.glowguide.service.AnalysisService;
import com.gg.glowguide.glowguide.vm.AnalysisVM;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/api")
public class AnalysisResource {
    @Autowired
    private AnalysisService analysisService;

    @PostMapping("/upload")
    public ResponseEntity<AnalysisVM> uploadIngredientImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body(new AnalysisVM(null, null, null, null, null, "FAILED: file is empty"));
            }

            return ResponseEntity.ok(analysisService.processAndAnalyze(file));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new AnalysisVM(null, null, null, null, null, "FAILED: " + e.getMessage()));
        }
    }

}
