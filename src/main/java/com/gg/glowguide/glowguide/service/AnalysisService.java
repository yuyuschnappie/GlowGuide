package com.gg.glowguide.glowguide.service;

import com.gg.glowguide.glowguide.entity.Ingredient;
import com.gg.glowguide.glowguide.entity.OcrAnalysis;
import com.gg.glowguide.glowguide.repository.IngredientRepository;
import com.gg.glowguide.glowguide.repository.OcrAnalysisRepository;
import com.gg.glowguide.glowguide.vm.AnalysisVM;
import com.gg.glowguide.glowguide.vm.IngredientDetailVM;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
import java.util.stream.Collectors;

@Service
// 此service是提供給AnalysisResource處理業務邏輯使用
public class AnalysisService {

    @Autowired
    private OcrService ocrService;

     @Autowired
     private IngredientRepository ingredientRepository;

     @Autowired
     private OcrAnalysisRepository ocrAnalysisRepository;

    /**
     * 核心業務流程：拍照上傳後取得分析結果
     */
    @Transactional
    public AnalysisVM processAndAnalyze(MultipartFile file) throws Exception {
        String rawText = ocrService.detectTextFromImage(file);
        List<String> ingredientNames = parseRawText(rawText);
        List<IngredientDetailVM> matchedIngredients = new ArrayList<>();
        List<String> unmatchedIngredients = new ArrayList<>();
        Set<Ingredient> matchedIngredientEntities = new HashSet<>();

        for (String name : ingredientNames) {
            Optional<Ingredient> ingredient = ingredientRepository.findByNameEnIgnoreCase(name)
                    .or(() -> ingredientRepository.findFirstByNameEnContainingIgnoreCase(name));

            if (ingredient.isPresent()) {
                Ingredient matchedIngredient = ingredient.get();
                matchedIngredientEntities.add(matchedIngredient);
                matchedIngredients.add(toDetailVM(matchedIngredient));
            } else {
                unmatchedIngredients.add(name);
            }
        }

        OcrAnalysis analysis = saveAnalysis(file, rawText, ingredientNames, matchedIngredientEntities, unmatchedIngredients);

        return new AnalysisVM(analysis.getId(), rawText, ingredientNames, matchedIngredients, unmatchedIngredients, "SUCCESS");
    }

    private OcrAnalysis saveAnalysis(MultipartFile file, String rawText, List<String> parsedIngredients,
                                     Set<Ingredient> matchedIngredients, List<String> unmatchedIngredients) {
        OcrAnalysis analysis = new OcrAnalysis();
        analysis.setFileName(file.getOriginalFilename());
        analysis.setContentType(file.getContentType());
        analysis.setRawText(rawText == null ? "" : rawText);
        analysis.setParsedIngredients(new ArrayList<>(parsedIngredients));
        analysis.setMatchedIngredients(new HashSet<>(matchedIngredients));
        analysis.setUnmatchedIngredients(new ArrayList<>(unmatchedIngredients));
        return ocrAnalysisRepository.save(analysis);
    }

    private List<String> parseRawText(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return List.of();
        }

        return Arrays.stream(rawText
                        .replaceAll("(?i)\\b(ingredients?|inci|成分|全成分)\\b\\s*[:：]?", "\n")
                        .replaceAll("[\\[\\]{}]", " ")
                        .split("[,，、;；\\n\\r/｜|]+"))
                .map(this::normalizeIngredientName)
                .filter(this::isPossibleIngredientName)
                .distinct()
                .collect(Collectors.toList());
    }

    private String normalizeIngredientName(String value) {
        return value
                .replaceAll("\\(.*?\\)", " ")
                .replaceAll("（.*?）", " ")
                .replaceAll("\\b\\d+(\\.\\d+)?\\s*%\\b", " ")
                .replaceAll("[^A-Za-z0-9\\-\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private boolean isPossibleIngredientName(String value) {
        return value.length() >= 3
                && value.length() <= 80
                && value.matches(".*[A-Za-z].*")
                && !value.matches("(?i).*(warning|caution|directions|usage|made in|expiry|batch|website).*");
    }

    private IngredientDetailVM toDetailVM(Ingredient ingredient) {
        return new IngredientDetailVM(
                ingredient.getNameEn(),
                ingredient.getNameZh(),
                ingredient.getSafetyRating(),
                ingredient.getIsComedogenic(),
                ingredient.getFunctions().stream()
                        .map(function -> function.getName())
                        .sorted()
                        .collect(Collectors.toList()),
                ingredient.getTags().stream()
                        .map(tag -> tag.getName())
                        .sorted()
                        .collect(Collectors.toList()),
                ingredient.getSafetyRating() != null && ingredient.getSafetyRating() >= 7
        );
    }
}
