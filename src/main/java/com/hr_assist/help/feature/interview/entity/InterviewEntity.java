package com.hr_assist.help.feature.interview.entity;

import com.hr_assist.help.feature.user.entity.UserEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "interviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "candidate_id", nullable = false)
    private UserEntity candidate;

    @ManyToOne
    @JoinColumn(name = "hr_id")
    private UserEntity hr; 

    @Enumerated(EnumType.STRING)
    private InterviewStatus status;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "total_score")
    private Integer totalScore;

    private String feedback;

    public enum InterviewStatus {
        IN_PROGRESS, COMPLETED, EXPIRED, CANCELLED
    }

    @ManyToOne
    @JoinColumn(name = "template_id")
    private InterviewTemplateEntity template;
}
