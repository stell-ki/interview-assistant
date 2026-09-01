package com.hr_assist.help.feature.interview.repository;

import com.hr_assist.help.feature.interview.entity.InterviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewRepository extends JpaRepository<InterviewEntity, Long> {
    List<InterviewEntity> findByCandidateId(Long candidateId);
    List<InterviewEntity> findByStatus(InterviewEntity.InterviewStatus status);
}
