package com.gg.glowguide.glowguide.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "ingredients")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name_en", unique = true, nullable = false)
    private String nameEn; // OCR 比對的核心欄位

    @Column(name = "name_zh")
    private String nameZh;

    @Column(name = "safety_rating")
    private Integer safetyRating;

    @Column(name = "is_comedogenic")
    private Boolean isComedogenic;

    // 多對多：一個成分有多個標籤
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "ingredient_tags",
        joinColumns = @JoinColumn(name = "ingredient_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    // 多對多：一個成分有多個功效
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "ingredient_functions",
        joinColumns = @JoinColumn(name = "ingredient_id"),
        inverseJoinColumns = @JoinColumn(name = "function_id")
    )
    private Set<IngredientFunction> functions = new HashSet<>();

    public Long getId() {
        return id;
    }

    public String getNameEn() {
        return nameEn;
    }

    public String getNameZh() {
        return nameZh;
    }

    public Integer getSafetyRating() {
        return safetyRating;
    }

    public Boolean getIsComedogenic() {
        return isComedogenic;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public Set<IngredientFunction> getFunctions() {
        return functions;
    }
}
