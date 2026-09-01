package com.hr_assist.help.feature.interview.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String text;

    @Column(name = "expected_answer", length = 2000)
    private String expectedAnswer;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private CategoryEntity category; 
    
    private Integer difficulty; 
}