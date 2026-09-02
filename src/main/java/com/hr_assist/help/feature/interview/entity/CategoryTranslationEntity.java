package com.hr_assist.help.feature.interview.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "category_translations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryTranslationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @Column(name = "language_code", nullable = false)
    private String languageCode; // "ru" или "en"

    @Column(nullable = false)
    private String name;

    private String description;
}