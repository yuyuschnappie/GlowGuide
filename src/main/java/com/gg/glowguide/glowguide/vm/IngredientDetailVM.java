package com.gg.glowguide.glowguide.vm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
public class IngredientDetailVM {
    private String nameEn;          // 英文名
    private String nameZh;          // 中文名
    private Integer safetyRating;   // 安全等級
    private Boolean isComedogenic;  // 是否致粉刺
    private List<String> functions; // 功效清單: ["保濕", "抗氧化"]
    private List<String> tags;      // 標籤清單: ["酸類", "酒精"]
    private Boolean isDanger;       // 是否為該使用者的地雷

}
