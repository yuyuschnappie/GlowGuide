package com.gg.glowguide.glowguide.repository;

import com.gg.glowguide.glowguide.entity.OcrAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OcrAnalysisRepository extends JpaRepository<OcrAnalysis, Long> {
}
