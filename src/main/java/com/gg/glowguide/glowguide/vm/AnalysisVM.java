package com.gg.glowguide.glowguide.vm;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AnalysisVM {
    private Long analysisId;
    private String rawText;
    private List<String> parsedIngredients;
    private List<IngredientDetailVM> matchedIngredients;
    private List<String> unmatchedIngredients;
    private String status;

}
