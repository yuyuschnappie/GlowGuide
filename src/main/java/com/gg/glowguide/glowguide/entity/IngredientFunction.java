package com.gg.glowguide.glowguide.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "functions")
@Getter @Setter
@NoArgsConstructor
public class IngredientFunction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, nullable = false)
    private String name; // 例如：保濕、控油

    public String getName() {
        return name;
    }
}
