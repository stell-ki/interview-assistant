package com.hr_assist.help.feature.interview.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "question_translations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuestionTranslationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private QuestionEntity question;

    @Column(name = "language_code", nullable = false)
    private String languageCode; // "ru" или "en"

    @Column(nullable = false, length = 1000)
    private String text;

    @Column(name = "expected_answer", length = 2000)
    private String expectedAnswer;
}
