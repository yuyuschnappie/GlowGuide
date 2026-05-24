package com.gg.glowguide.glowguide.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "ocr_analyses")
@Getter
@Setter
@NoArgsConstructor
public class OcrAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "content_type")
    private String contentType;

    @Lob
    @Column(name = "raw_text", nullable = false)
    private String rawText;

    @ElementCollection
    @CollectionTable(name = "ocr_analysis_parsed_ingredients", joinColumns = @JoinColumn(name = "analysis_id"))
    @Column(name = "ingredient_name", nullable = false)
    private List<String> parsedIngredients = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "ocr_analysis_matched_ingredients",
            joinColumns = @JoinColumn(name = "analysis_id"),
            inverseJoinColumns = @JoinColumn(name = "ingredient_id")
    )
    private Set<Ingredient> matchedIngredients = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "ocr_analysis_unmatched_ingredients", joinColumns = @JoinColumn(name = "analysis_id"))
    @Column(name = "ingredient_name", nullable = false)
    private List<String> unmatchedIngredients = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
