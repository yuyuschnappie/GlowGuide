package com.gg.glowguide.glowguide.repository;

import com.gg.glowguide.glowguide.entity.Ingredient;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    /**
     * 核心搜尋方法：使用 IgnoreCase 並包含字串比對，提高 OCR 容錯率。
     * 使用 EntityGraph 確保 tags 和 functions 被一併載入 (避免 LazyInitializationException)。
     */
    @EntityGraph(attributePaths = {"tags", "functions"})
    Optional<Ingredient> findFirstByNameEnContainingIgnoreCase(String nameEn);
    
    // 如果想要完全匹配，可以使用此方法
    @EntityGraph(attributePaths = {"tags", "functions"})
    Optional<Ingredient> findByNameEnIgnoreCase(String nameEn);
}